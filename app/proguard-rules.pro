# R8 full mode is on (enableR8.fullMode via AGP default in 9.x + minify).
# These keeps are load-bearing; do not remove without a release-build test.

# --- AGSL / RuntimeShader (glass engine, Phase 2) ---
# Shaders compile from strings at runtime; keep the shader helper entry points
# referenced by name from Kotlin (no reflection today, but R8 must not strip
# the uniform setters used across the glass package).
-keep class com.click.glass.** { *; }

# --- Room (Phase 5 entities; the empty database in Phase 1 still generates code) ---
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.PrimaryKey <fields>;
}
-dontwarn androidx.room.**

# --- Hilt ---
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.internal.GeneratedComponent { *; }
-keep class com.click.di.** { *; }
-keepclasseswithmembernames class * {
    @dagger.Provides <methods>;
    @dagger.Binds <methods>;
}

# --- kotlinx-serialization (only if adopted later; harmless today) ---
-if class kotlinx.serialization.Serializable
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# ============================================================================
# Deep Code Obfuscation, Anti-Reverse Engineering & Hardened Protection
# ============================================================================

# Multi-pass aggressive optimization & member inlining
-optimizationpasses 5
-allowaccessmodification
-mergeinterfacesaggressively

# Package Flattening & Repackaging (collapses package architecture into obscure internal namespace)
-repackageclasses 'com.click.internal'
-flattenpackagehierarchy 'com.click.internal'

# Overload method names aggressively to thwart decompilers (JADX, CFR, Fernflower)
-overloadaggressively
-useuniqueclassmembernames

# Strip source files, line numbers, variable tables, parameter metadata
-renamesourcefileattribute ""
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepattributes !SourceFile,!LineNumberTable,!LocalVariableTable,!LocalVariableTypeTable,!MethodParameters

# Strip all Android log traces from release bytecode
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
}

