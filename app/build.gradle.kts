import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val secretsExampleFile = rootProject.file("secrets.properties.example")
val secretsFile = rootProject.file("secrets.properties")
if (!secretsFile.exists() && secretsExampleFile.exists()) {
    secretsExampleFile.copyTo(secretsFile)
    logger.warn(
        "secrets.properties belum ada — disalin otomatis dari secrets.properties.example. " +
            "Isi MAPS_API_KEY dan kredensial login sebelum menjalankan fitur peta/login."
    )
}

val secrets = Properties().apply {
    if (secretsFile.exists()) {
        secretsFile.inputStream().use { load(it) }
    }
}

fun secret(name: String, fallback: String = ""): String =
    (secrets.getProperty(name) ?: fallback).trim()

fun escapeForBuildConfig(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.example.zonaabsensi"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.zonaabsensi"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Jangan gagalkan sync saat clone: placeholder tetap diizinkan agar Gradle bisa sync.
        // Peta baru berfungsi setelah MAPS_API_KEY diganti key asli di secrets.properties.
        val mapsApiKey = secret("MAPS_API_KEY", "MISSING_MAPS_API_KEY")
        val mapsKeyReady = mapsApiKey.isNotBlank() &&
            !mapsApiKey.startsWith("YOUR_") &&
            mapsApiKey != "MISSING_MAPS_API_KEY"
        if (!mapsKeyReady) {
            logger.warn(
                "MAPS_API_KEY belum diisi di secrets.properties. " +
                    "Sync tetap lanjut, tetapi Google Maps tidak akan berfungsi sampai key diisi."
            )
        }
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey

        buildConfigField("String", "AUTH_NAMA", "\"${escapeForBuildConfig(secret("AUTH_NAMA"))}\"")
        buildConfigField("String", "AUTH_NIM", "\"${escapeForBuildConfig(secret("AUTH_NIM"))}\"")
        buildConfigField("String", "AUTH_PASSWORD", "\"${escapeForBuildConfig(secret("AUTH_PASSWORD"))}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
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

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)
    implementation(libs.maps.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
