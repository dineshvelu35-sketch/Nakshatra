plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing: set RAASI_KEYSTORE (path), RAASI_STORE_PASSWORD, RAASI_KEY_ALIAS, RAASI_KEY_PASSWORD.
// If they are not set, the release APK is signed with the debug key (installable, but not for the Play Store).
val ksPath: String? = System.getenv("RAASI_KEYSTORE")
val hasReleaseKey = ksPath != null && file(ksPath).exists()

android {
    namespace = "com.raasipalan.app"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.raasipalan.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "2.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        if (hasReleaseKey) create("release") {
            storeFile = file(ksPath!!)
            storePassword = System.getenv("RAASI_STORE_PASSWORD")
            keyAlias = System.getenv("RAASI_KEY_ALIAS")
            keyPassword = System.getenv("RAASI_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (hasReleaseKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    // Targeted instrumented tests (emulator, run through CI) -- nav/dropdown/keyboard/persistence
    // and the share-card renderer, which both need the real Android framework (Compose, Canvas).
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
