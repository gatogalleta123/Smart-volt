import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // agregar
    alias(libs.plugins.room) // aplicar aquí el alias del plugin
}

// Lee local.properties (no se sube a Git) para obtener el token de Mapbox
val localProps = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val apiBaseUrl = localProps.getProperty(
    "SMARTVOLT_API_BASE_URL",
    "https://smart-volt-api.onrender.com/"
)
    .trim()
    .let { if (it.endsWith("/")) it else "$it/" }

android {
    namespace = "com.example.smartvolt"
    compileSdk {
        version = release(36)
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    // --- BLOQUE OBLIGATORIO PARA EL PLUGIN DE ROOM ---
    room {
        schemaDirectory("$projectDir/schemas")
    }
    defaultConfig {
        applicationId = "com.example.smartvolt"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Token público de Mapbox (pk.) disponible como BuildConfig.MAPBOX_TOKEN
        buildConfigField(
            "String",
            "MAPBOX_TOKEN",
            "\"${localProps.getProperty("MAPBOX_TOKEN", "")}\""
        )
        buildConfigField(
            "String",
            "SMARTVOLT_API_BASE_URL",
            "\"${apiBaseUrl.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        )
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
        buildConfig = true
    }
}

dependencies {

    // Retrofit y convertidor Gson para API REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.google.zxing:core:3.5.3")

    implementation("androidx.preference:preference-ktx:1.2.1")
    //Librería de mapas OpenStreetMap para Android
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    // Servicios de goggle para la Ubicación
    implementation("com.google.android.gms:play-services-location:21.3.0")

    //API de acompañamiento oficial de Google para permisos en compose
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")

    // Rutas
    val nav_version = "2.8.8"
    implementation("androidx.navigation:navigation-compose:${nav_version}")

    // CameraX (cámara frontal)
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)

    // Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Iconos de Material
    implementation(libs.compose.icons.extended)

    // ViewModel para Compose
    implementation(libs.compose.viewmodel)

    // Room: base de datos local
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Pruebas unitarias
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)

    // Pruebas de Android
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Herramientas de desarrollo
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // DataStore (preferencias / sesión)
    implementation("androidx.datastore:datastore-preferences:1.1.2")
}