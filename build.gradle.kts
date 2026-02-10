plugins {
    alias(libs.plugins.android.application) apply false
    // Kotlin ve KSP sürümlerini 2.1.0 seviyesine yükseltiyoruz
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("com.google.devtools.ksp") version "2.1.0-1.0.29" apply false
}