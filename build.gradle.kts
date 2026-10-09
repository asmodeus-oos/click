// Top-level build file. Plugin versions live in gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

// AGP 9.4 embeds Kotlin 2.2.10 (see its POM): do NOT apply
// org.jetbrains.kotlin.android — AGP rejects it ("no longer required").
// Only the Compose compiler plugin rides the classpath (app module).

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}
