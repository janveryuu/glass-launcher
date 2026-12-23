import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.androidx.baselineprofile)
}

// Release signing comes from keystore.properties in the repo root (never committed):
// storeFile, storePassword, keyAlias, keyPassword. Without it, release builds use the debug key,
// which is fine on your own TV but not for published APKs (they could not be upgraded later).
val keystoreProps = rootProject.file("keystore.properties").takeIf { it.isFile }?.let { file ->
    Properties().apply { file.inputStream().use(::load) }
}

android {
    namespace = "com.kevin.glasslauncher"
    compileSdk = 36

    val studio = providers.gradleProperty("studioWallpaper").orNull == "true"
    if (studio) {
        require(file("private-assets/wallpapers/911-studio.jpg").isFile) { "Missing personal 4K wallpaper" }
        sourceSets.getByName("main").assets.srcDir("private-assets")
    }
    defaultConfig {
        buildConfigField("boolean", "STUDIO_WALLPAPER", studio.toString())
        // Placeholder id: final name and package id are still open (spec, Open questions).
        applicationId = "com.kevin.glasslauncher"
        val twoAppHome = providers.gradleProperty("twoAppHome").orNull == "true"
        buildConfigField("boolean", "TWO_APP_HOME", twoAppHome.toString())
        if (twoAppHome) applicationIdSuffix = ".duo"
        minSdk = 28
        targetSdk = 36
        versionCode = 4
        versionName = "0.3.1"
    }

    signingConfigs {
        if (keystoreProps != null) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName(if (keystoreProps != null) "release" else "debug")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    testOptions {
        // Robolectric Compose layout tests (home geometry) need merged resources.
        unitTests.isIncludeAndroidResources = true
        // Robolectric loads both Android 9 and 15 for the dock geometry tests.
        unitTests.all {
            it.maxHeapSize = "1536m"
            it.forkEvery = 15
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.datastore.preferences)
    implementation(libs.profileinstaller)
    baselineProfile(project(":benchmark"))
    testImplementation(libs.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.robolectric)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
