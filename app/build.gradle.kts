import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.flowerworld"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.flowerworld"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Personal Trefle access token (free, from trefle.io). Put TREFLE_TOKEN=... into local.properties
        // (not tracked by git), ~/.gradle/gradle.properties or the environment; never commit it.
        val localProperties = Properties().apply {
            val file = rootProject.file("local.properties")
            if (file.exists()) file.reader().use { load(it) }
        }
        val trefleToken = providers.gradleProperty("TREFLE_TOKEN")
            .orElse(providers.environmentVariable("TREFLE_TOKEN"))
            .orElse(localProperties.getProperty("TREFLE_TOKEN", ""))
            .get()
            .trim()
        buildConfigField("String", "TREFLE_TOKEN", "\"$trefleToken\"")
    }

    buildTypes {
        release {
            optimization {
                // the whole app: with packageScope only for the libraries R8 broke the access to package-private
                // Kotlin classes, and the release build crashed at start (IllegalAccessError on Android 10)
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    // exported schemas are committed so database migrations can be checked
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    // the real org.json: the one in the Android stubs only throws in unit tests
    testImplementation(libs.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}