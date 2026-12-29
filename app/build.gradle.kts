plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.aira.autoclicker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aira.autoclicker"
        minSdk = 24
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
