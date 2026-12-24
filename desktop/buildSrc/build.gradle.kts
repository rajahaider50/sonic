plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

kotlin.sourceSets.named("main") {
    kotlin.srcDir("../../buildSrc/src/main/kotlin")
    kotlin.include("ai/sonic/build/GenerateStringsTask.kt", "ai/sonic/build/StrictJson.kt",
        "ai/sonic/build/ReleaseConfig.kt")
}
