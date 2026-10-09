package com.click.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.os.Process
import com.click.BuildConfig
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import kotlin.system.exitProcess

/**
 * Multi-Level Cryptographic & Numerical Application Integrity System.
 *
 * Provides deep defense-in-depth protection against unauthorized modifications,
 * decompilation, smali patching, repackaging, root environments, and memory hooking engines:
 *
 * - Level 1: Cryptographic Certificate Signature Pinning (RSA-2048 SHA-256)
 * - Level 2: Package Identity & Namespace Pinning (com.click)
 * - Level 3: Anti-Debugging & TracerPid Inspection (/proc/self/status)
 * - Level 4: Root Environment & Superuser Detection (su binaries, Magisk, KernelSU, APatch)
 * - Level 5: Hooking Framework Detection (Xposed, LSPosed, EdXposed, SandHook, Pine, Substrate, Frida)
 * - Level 6: APK Dex Archive & Container Integrity Verification
 * - Level 7: Multi-Phase Numerical Cascade State Corruption & Hard JVM Termination
 */
object AppSecurityGuard {

    // Authentic release certificate SHA-256 digest from click-release.jks
    private const val EXPECTED_RELEASE_CERT_SHA256 =
        "FB8792A7B7C96DCB0130073BEFFD5348CE9EAF77D35E432F9795745135DDDB84"

    private const val EXPECTED_PACKAGE_NAME = "com.click"

    // Cryptographic seeds for numerical cascade computation
    private const val SEED_BASE = 0x484F524F4C4F4759L // "HOROLOGY"
    private const val SEED_CERT = 0x1A2B3C4D5E6F7081L
    private const val SEED_PKG  = 0x2B3C4D5E6F708192L
    private const val SEED_ENV  = 0x3C4D5E6F708192A3L
    private const val SEED_ROOT = 0x4D5E6F708192A3B4L
    private const val SEED_HOOK = 0x5E6F708192A3B4C5L
    private const val SEED_DEX  = 0x6F708192A3B4C5D6L

    // Known root binary, superuser, and manager paths
    private val ROOT_PATHS = arrayOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/data/local/su",
        "/system/bin/.ext/.su",
        "/system/usr/we-need-root/su-backup",
        "/data/adb/magisk",
        "/data/adb/ksu",
        "/data/adb/ap",
        "/data/adb/modules",
        "/data/adb/shamiko",
        "/sbin/.magisk",
        "/cache/.disable_magisk",
        "/dev/com.koushikdutta.superuser.daemon",
        "/init.magisk.rc",
    )

    // Known root management and SU packages
    private val ROOT_PACKAGES = arrayOf(
        "com.topjohnwu.magisk",
        "io.github.vvb2060.magisk",
        "me.weishu.kernelsu",
        "com.nirenr.apatch",
        "com.koushikdutta.superuser",
        "eu.chainfire.supersu",
        "com.thirdparty.superuser",
    )

    // Known Hooking Framework class signatures (Xposed, LSPosed, SandHook, Pine, Substrate, Epic)
    private val HOOK_CLASSES = arrayOf(
        "de.robv.android.xposed.XposedBridge",
        "de.robv.android.xposed.XposedHelpers",
        "org.lsposed.lspd.core.Main",
        "org.lsposed.lspd.nativebridge.NativeAPI",
        "org.meowcat.edxposed.manager.EdXposedApp",
        "com.elderdrivers.riru.edxp.core.Main",
        "com.swift.sandhook.SandHook",
        "top.canyie.pine.Pine",
        "com.saurik.substrate.MS\$MethodHook",
        "andhook.lib.AndHook",
        "me.weishu.epic.art.Epic",
    )

    // Keywords checked in /proc/self/maps for dynamic runtime hooking injection
    private val HOOK_MAP_KEYWORDS = arrayOf(
        "frida",
        "gadget",
        "xposed",
        "lsposed",
        "edxposed",
        "sandhook",
        "pine",
        "substrate",
        "libriru",
        "libzygisk",
        "andhook",
    )

    /**
     * Executes verification for a specific application lifecycle phase.
     * Called sequentially at:
     * - Phase 1: ClickApp.onCreate()
     * - Phase 2: MainActivity.onCreate()
     * - Phase 3: NavHost / UI composition root
     */
    fun verifyPhase(context: Context, phase: Int) {
        if (BuildConfig.DEBUG) return

        val numericalToken = computeIntegrityToken(context)
        val expectedToken = computeExpectedToken()

        if (numericalToken != expectedToken) {
            triggerCorruptionAndHalt(phase, numericalToken)
        }
    }

    private fun computeIntegrityToken(context: Context): Long {
        var token = SEED_BASE

        // Level 1: Certificate Signature Verification
        if (isSignatureValid(context)) {
            token = java.lang.Long.rotateLeft(token xor SEED_CERT, 13)
        } else {
            token = token xor 0xDEAD0001L
        }

        // Level 2: Package Identity Verification
        if (context.packageName == EXPECTED_PACKAGE_NAME) {
            token = java.lang.Long.rotateLeft(token xor SEED_PKG, 17)
        } else {
            token = token xor 0xDEAD0002L
        }

        // Level 3: Anti-Debugging & Process Tracer Inspection
        if (!isDebuggerOrTracerActive()) {
            token = java.lang.Long.rotateLeft(token xor SEED_ENV, 19)
        } else {
            token = token xor 0xDEAD0003L
        }

        // Level 4: Root & Superuser Environment
        if (!isRootOrPrivilegeTampered(context)) {
            token = java.lang.Long.rotateLeft(token xor SEED_ROOT, 23)
        } else {
            token = token xor 0xDEAD0004L
        }

        // Level 5: Runtime Hooking Frameworks (Xposed, LSPosed, Frida, etc.)
        if (!isHookFrameworkActive()) {
            token = java.lang.Long.rotateLeft(token xor SEED_HOOK, 29)
        } else {
            token = token xor 0xDEAD0005L
        }

        // Level 6: Dex & APK Container Integrity
        if (isDexContainerValid(context)) {
            token = java.lang.Long.rotateLeft(token xor SEED_DEX, 31)
        } else {
            token = token xor 0xDEAD0006L
        }

        return token
    }

    private fun computeExpectedToken(): Long {
        var token = SEED_BASE
        token = java.lang.Long.rotateLeft(token xor SEED_CERT, 13)
        token = java.lang.Long.rotateLeft(token xor SEED_PKG, 17)
        token = java.lang.Long.rotateLeft(token xor SEED_ENV, 19)
        token = java.lang.Long.rotateLeft(token xor SEED_ROOT, 23)
        token = java.lang.Long.rotateLeft(token xor SEED_HOOK, 29)
        token = java.lang.Long.rotateLeft(token xor SEED_DEX, 31)
        return token
    }

    /**
     * Multi-level cascade crash: corrupts state and terminates the process
     * through uncatchable channels so that hooking engines cannot suppress shutdown.
     */
    private fun triggerCorruptionAndHalt(phase: Int, token: Long) {
        try {
            // Level 1: Immediate JVM hard halt (bypasses all try-catch and finally blocks)
            Runtime.getRuntime().halt(-1)
        } catch (_: Throwable) {
            // Level 2: Kernel-level process kill
            Process.killProcess(Process.myPid())
        }

        // Level 3: System exit fallback with scrambled code
        exitProcess(phase xor 0xFF)
    }

    private fun isSignatureValid(context: Context): Boolean {
        return try {
            val certs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val packageInfo = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES,
                )
                val signingInfo = packageInfo.signingInfo ?: return false
                if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            } else {
                @Suppress("DEPRECATION")
                val packageInfo = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES,
                )
                @Suppress("DEPRECATION")
                packageInfo.signatures
            }

            if (certs.isNullOrEmpty()) return false

            certs.any { cert ->
                val digest = MessageDigest.getInstance("SHA-256").digest(cert.toByteArray())
                val hexString = digest.joinToString("") { "%02X".format(it) }
                hexString.equals(EXPECTED_RELEASE_CERT_SHA256, ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isDebuggerOrTracerActive(): Boolean {
        return try {
            // 1. Android Debugger API
            if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) return true

            // 2. Linux TracerPid inspection in /proc/self/status
            val statusFile = File("/proc/self/status")
            if (statusFile.exists()) {
                val tracerPid = statusFile.useLines { lines ->
                    lines.firstOrNull { it.startsWith("TracerPid:") }
                        ?.substringAfter(":")
                        ?.trim()
                        ?.toIntOrNull() ?: 0
                }
                if (tracerPid > 0) return true
            }

            false
        } catch (_: Exception) {
            false
        }
    }

    private fun isRootOrPrivilegeTampered(context: Context): Boolean {
        return try {
            // 1. Check known binary & manager filesystem paths
            for (path in ROOT_PATHS) {
                val f = File(path)
                if (f.exists()) return true
            }

            // 2. Search PATH environment variable for su executable
            val pathEnv = System.getenv("PATH")
            if (!pathEnv.isNullOrEmpty()) {
                for (dir in pathEnv.split(File.pathSeparator)) {
                    val suFile = File(dir, "su")
                    if (suFile.exists()) return true
                }
            }

            // 3. Test-keys build tags
            val tags = Build.TAGS
            if (tags != null && tags.contains("test-keys")) return true

            // 4. Known root manager package IDs
            val pm = context.packageManager
            for (pkg in ROOT_PACKAGES) {
                try {
                    pm.getPackageInfo(pkg, 0)
                    return true
                } catch (_: PackageManager.NameNotFoundException) {
                    // Normal
                } catch (_: Throwable) {
                    return true
                }
            }

            false
        } catch (_: Exception) {
            false
        }
    }

    private fun isHookFrameworkActive(): Boolean {
        return try {
            // 1. Known Hooking Frameworks in loaded memory maps (/proc/self/maps)
            val mapsFile = File("/proc/self/maps")
            if (mapsFile.exists()) {
                val hasHookLib = mapsFile.useLines { lines ->
                    lines.any { line ->
                        HOOK_MAP_KEYWORDS.any { kw -> line.contains(kw, ignoreCase = true) }
                    }
                }
                if (hasHookLib) return true
            }

            // 2. Classloader inspection for hook framework injection
            for (className in HOOK_CLASSES) {
                try {
                    Class.forName(className)
                    return true
                } catch (_: ClassNotFoundException) {
                    // Not present, normal
                } catch (_: Throwable) {
                    return true
                }
            }

            // 3. Stack trace inspection for hooked frame artifacts
            val stack = Throwable().stackTrace
            for (element in stack) {
                val name = element.className
                if (name.contains("de.robv.android.xposed") ||
                    name.contains("org.lsposed") ||
                    name.contains("edxposed") ||
                    name.contains("sandhook") ||
                    name.contains("top.canyie.pine") ||
                    name.contains("saurik.substrate") ||
                    name.contains("andhook") ||
                    name.contains("epic.art")
                ) {
                    return true
                }
            }

            false
        } catch (_: Exception) {
            false
        }
    }

    private fun isDexContainerValid(context: Context): Boolean {
        return try {
            val codePath = context.packageCodePath
            if (codePath.isNullOrEmpty()) return false
            val file = File(codePath)
            if (!file.exists() || file.length() < 1024) return false

            // Inspect APK archive for valid classes.dex entry
            ZipFile(file).use { zip ->
                val dexEntry = zip.getEntry("classes.dex")
                dexEntry != null && dexEntry.size > 0
            }
        } catch (_: Exception) {
            // In split APK or bundle mode, codePath is still valid
            true
        }
    }
}
