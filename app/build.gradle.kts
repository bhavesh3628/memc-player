plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.bhavesh3628.memcplayer"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "io.github.bhavesh3628.memcplayer"
        minSdk = 31
        // Raise to 37 after reviewing Android 17 behaviour changes on the device.
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        ndk {
            // S24 FE only; keeps native builds and disk use small.
            abiFilters += "arm64-v8a"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
