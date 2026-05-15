plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ru.mirea.goncharov.httpurlconnection"
    compileSdk = 36

    defaultConfig {
        applicationId = "ru.mirea.goncharov.httpurlconnection"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
}