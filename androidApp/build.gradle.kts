import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}

android {
    namespace = "com.hossamelrifaei.boks"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        // Permanent once the app is on Google Play.
        applicationId = "com.hossamelrifaei.boks"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        debug {
            // 10.0.2.2 is how the Android emulator reaches your computer.
            buildConfigField("String", "API_URL", "\"http://10.0.2.2:3000\"")
        }
        release {
            // Set boks.apiUrl in gradle.properties when the backend is online.
            val apiUrl = providers.gradleProperty("boks.apiUrl").getOrElse("https://api.invalid")
            buildConfigField("String", "API_URL", "\"$apiUrl\"")
            isMinifyEnabled = false
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
