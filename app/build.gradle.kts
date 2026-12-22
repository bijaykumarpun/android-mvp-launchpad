plugins {
    alias(libs.plugins.android.application)
//    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
//    Hilt
    alias(libs.plugins.dagger.hilt)
//     Firebase
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    // Ksp
    alias(libs.plugins.ksp)

}

android {
    namespace = "rs.android.launchpad"
//    compileSdk = 37
//    val appName = "MVP Launchpad"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }


    defaultConfig {
        applicationId = "rs.android.launchpad"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["appName"] = "MVP Launchpad"
    }

    signingConfigs {
        create("release") {
            storePassword = ""
            keyAlias = ""
            keyPassword = ""
            storeFile = file("${rootDir}/keystore/keystore")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
//            resValue("string", "app_name", appName)
        }
        debug {
            isDebuggable = true
            isShrinkResources = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-DEBUG"
//            name = "ddd"
//            resValue("string", "app_name", "$appName Debug")
            manifestPlaceholders["appName"] = "MVP Launchpad Debug"

        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
//    kotlin {
//        compilerOptions {
//            jvmTarget.set(
//                org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
//            )
//        }
//    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics) // Analytics
    implementation(libs.firebase.crashlytics) // Crashlytics
    implementation(libs.firebase.config) // Remote Config

    // Json
    implementation(libs.kotlinx.serialization.json)

    // Billing
    implementation(libs.billing.ktx)

    // In app ratings
    implementation(libs.review)

    ksp(libs.kotlin.metadata.jvm)

    // Icons
    implementation(libs.androidx.compose.material.icons.extended)



}