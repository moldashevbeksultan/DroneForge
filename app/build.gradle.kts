plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.droneforge"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.droneforge"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.core:core:1.19.1")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("androidx.fragment:fragment:1.9.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
}
