plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android) // Kotlin Android plugin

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
    // Core Android y otras librerías (esto está bien)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.11")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("io.coil-kt:coil-compose:2.4.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("com.google.accompanist:accompanist-navigation-animation:0.34.0")

    // --- CORRECCIÓN 1: Dejar una sola BOM (la más nueva) ---
    // implementation(platform("androidx.compose:compose-bom:2024.04.00")) // <-- ELIMINAR ESTA LÍNEA
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))

    // --- CORRECCIÓN 2: Dejar una sola versión de Navigation ---
    // implementation("androidx.navigation:navigation-compose:2.7.0") // <-- ELIMINAR ESTA LÍNEA
    implementation("androidx.navigation:navigation-compose:2.7.5")

    // --- CORRECCIÓN 3: Usar las dependencias de Compose SIN versión explícita ---
    // La BOM se encargará de poner la versión correcta y compatible.

    // Jetpack Compose (sin versiones)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose")
    implementation("androidx.compose.foundation:foundation-layout")
    implementation("androidx.compose.animation:animation")

    // ¡ESTA ES LA CLAVE PARA `collectAsState`!
    // Reemplaza 'runtime-ktx' y 'runtime-livedata' por 'runtime' sin versión.
    implementation("androidx.compose.runtime:runtime")
    // implementation("androidx.compose.runtime:runtime-livedata:1.x.x") // <-- ELIMINAR
    // implementation("androidx.compose.runtime:runtime-ktx:1.x.x")       // <-- ELIMINAR

    // Para la función viewModel() en Compose
    // Esta librería SÍ necesita su versión porque no está en la BOM de Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2") // Usar una versión específica
    // implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.x.x") // <-- ELIMINAR

    // Testing (esto está bien)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

