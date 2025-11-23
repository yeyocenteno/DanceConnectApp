plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android) // Kotlin Android plugin

    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")
    id("org.jetbrains.kotlin.plugin.compose")
}


android {
    namespace = "com.example.danceconnectapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.danceconnectapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }


    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs += listOf(
            "-Xopt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-Xopt-in=kotlin.RequiresOptIn"
        )
    }

}

dependencies {
// Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)

// ConstraintLayout
    implementation(libs.androidx.constraintlayout)

// Compose BOM para mantener versiones consistentes
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))

// Jetpack Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class") // opcional
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose")

// Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")

// Retrofit + Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

// OkHttp Logging (opcional para debug)
    implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.11")

// Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Coil para imágenes en Compose
    implementation("io.coil-kt:coil-compose:2.4.0")

// Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.0")

    implementation(platform("androidx.compose:compose-bom:2024.04.00"))
    implementation("androidx.compose.foundation:foundation-layout")
    implementation("androidx.compose.animation:animation")

    implementation("androidx.navigation:navigation-compose:2.7.5")
// O la versión más reciente
    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))
    // TODO: Add the dependencies for Firebase products you want to use
    // When using the BoM, don't specify versions in Firebase dependencies
    implementation("com.google.firebase:firebase-analytics")
    implementation("androidx.credentials:credentials:1.2.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.2.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.0")


    implementation("com.google.android.gms:play-services-auth:20.7.0") // O la versión más reciente
    implementation("com.google.accompanist:accompanist-navigation-animation:0.34.0")
// Necesaria para animaciones más avanzadas si usas Accompanist
// 1. Core DataStore API
    implementation("androidx.datastore:datastore-core:1.0.0") // O la última versión estable

    // 2. Preference DataStore Implementation
    implementation("androidx.datastore:datastore-preferences:1.0.0") // O la última versión estable

    // Si usas Kotlin Coroutines (como en tu código), asegúrate de tener estas también:
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3") // O la última
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3") // O la última
// Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

}
