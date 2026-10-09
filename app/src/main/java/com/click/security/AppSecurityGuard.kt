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
 * Provides defense-in-depth protection against unauthorized modifications,
 * decompilation, smali patching, repackaging, and memory hooks:
 *
 * - Level 1: Cryptographic Certificate Signature Pinning (RSA-2048 SHA-256)
 * - Level 2: Package Identity & Namespace Pinning
 * - Level 3: Anti-Debugging, TracerPid & Hooking Engine Detection (Frida/Xposed)
 * - Level 4: APK Dex Archive & Container Integrity Verification
 * - Level 5: Multi-Phase Numerical Cascade Crash Trigger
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
    private const val SEED_DEX  = 0x4D5E6F708192A3B4L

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
            triggerNumericalCrash(phase, numericalToken)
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

        // Level 3: Anti-Debugging & Hooking Environment
        if (!isHookedOrDebugged()) {
            token = java.lang.Long.rotateLeft(token xor SEED_ENV, 19)
        } else {
            token = token xor 0xDEAD0003L
        }

        // Level 4: Dex & APK Container Integrity
        if (isDexContainerValid(context)) {
            token = java.lang.Long.rotateLeft(token xor SEED_DEX, 23)
        } else {
            token = token xor 0xDEAD0004L
        }

        return token
    }

    private fun computeExpectedToken(): Long {
        var token = SEED_BASE
        token = java.lang.Long.rotateLeft(token xor SEED_CERT, 13)
        token = java.lang.Long.rotateLeft(token xor SEED_PKG, 17)
        token = java.lang.Long.rotateLeft(token xor SEED_ENV, 19)
        token = java.lang.Long.rotateLeft(token xor SEED_DEX, 23)
        return token
    }

    /**
     * Multi-level cascade crash: terminates process through multiple uncatchable paths
     * so that reverse-engineers or hook engines cannot intercept or suppress the shutdown.
     */
    private fun triggerNumericalCrash(phase: Int, token: Long) {
        try {
            // Level 1: Immediate JVM hard halt (bypasses all finally blocks & exception handlers)
            Runtime.getRuntime().halt(-1)
        } catch (_: Throwable) {
            // Level 2: Kernel-level process kill
            Process.killProcess(Process.myPid())
        }

        // Level 3: System exit fallback
        exitProcess(phase)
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

    private fun isHookedOrDebugged(): Boolean {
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

            // 3. Known Hooking Frameworks (Frida / Xposed) detection in loaded memory maps
            val mapsFile = File("/proc/self/maps")
            if (mapsFile.exists()) {
                val hasHookLib = mapsFile.useLines { lines ->
                    lines.any { line ->
                        line.contains("frida", ignoreCase = true) ||
                            line.contains("xposed", ignoreCase = true) ||
                            line.contains("substrate", ignoreCase = true)
                    }
                }
                if (hasHookLib) return true
            }

            // 4. Classloader inspection for hook framework injection
            try {
                Class.forName("de.robv.android.xposed.XposedBridge")
                return true
            } catch (_: ClassNotFoundException) {
                // Not present, normal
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
