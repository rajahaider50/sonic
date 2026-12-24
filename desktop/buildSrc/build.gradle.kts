plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

kotlin.sourceSets.named("main") {
    kotlin.srcDir("../../buildSrc/src/main/kotlin")
    kotlin.include("com/sonic/super/fast/ai/build/GenerateStringsTask.kt", "com/sonic/super/fast/ai/build/StrictJson.kt",
        "com/sonic/super/fast/ai/build/ReleaseConfig.kt")
}
