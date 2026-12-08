plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val apiBaseUrl = providers.gradleProperty("TENNIS_DUELS_API_URL").orElse("").get()

val reverbUrl = providers.gradleProperty("TENNIS_DUELS_REVERB_URL").orElse("").get()

android {
    namespace = "com.mednologyapps.tennisduels"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mednologyapps.tennisduels"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        val escapedUrl = apiBaseUrl.replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "API_BASE_URL", "\"$escapedUrl\"")
        val escapedReverb = reverbUrl.replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "REVERB_URL", "\"$escapedReverb\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
