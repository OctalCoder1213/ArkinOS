plugins {
    id("com.android.application") version "9.2.1"
}

android {
    namespace = "dev.arkinos.home"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.arkinos.home"
        minSdk = 28
        targetSdk = 36
        versionCode = 7
        versionName = "0.7"
    }

    // Preserve the existing emulator install and preferences on the original Mac.
    val legacyKey = rootProject.file(".build/debug.jks")
    if (legacyKey.isFile) {
        signingConfigs.getByName("debug") {
            storeFile = legacyKey
            storePassword = "android"
            keyAlias = "debug"
            keyPassword = "android"
        }
    }
}
