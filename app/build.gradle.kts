plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
}

// A fixed key lets a new test build install over the old one. See docs/testing.md.
val testKey = providers.environmentVariable("CARSIM_TEST_KEYSTORE")
val testKeyPassword = providers.environmentVariable("CARSIM_TEST_KEYSTORE_PASSWORD")
// The signing key for published releases. The release workflow provides it.
val releaseKey = providers.environmentVariable("RELEASE_KEYSTORE_PATH")

// VERSION is the one place the version number is written.
val appVersion = rootProject.file("VERSION").readText().trim()
val (major, minor, patch) = appVersion.split(".").map { it.toInt() }

android {
    namespace = "com.tortugas12.carsim.app"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "com.tortugas12.carsim"
        minSdk = 29
        targetSdk = 37
        versionCode = major * 10_000 + minor * 100 + patch
        versionName = appVersion
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // A test that hangs fails after three minutes, instead of holding up the whole run.
        testInstrumentationRunnerArguments["timeout_msec"] = "180000"
    }
    if (testKey.isPresent) {
        signingConfigs.getByName("debug") {
            storeFile = file(testKey.get())
            storePassword = testKeyPassword.get()
            keyAlias = "carsim"
            keyPassword = testKeyPassword.get()
        }
    }
    if (releaseKey.isPresent) {
        signingConfigs.create("release") {
            storeFile = file(releaseKey.get())
            storePassword = providers.environmentVariable("RELEASE_KEYSTORE_PASSWORD").get()
            keyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").get()
            keyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").get()
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    lint {
        warningsAsErrors = true
        // New library releases must not turn an unchanged build red.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            // Robolectric downloads Android itself. Use the same mirror as settings.gradle.kts.
            it.systemProperty(
                "robolectric.dependency.repo.url",
                "https://maven-central.storage-download.googleapis.com/maven2/",
            )
        }
    }
}

roborazzi { outputDir.set(file("src/test/screenshots")) }

dependencies {
    implementation(project(":render"))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    debugImplementation(libs.compose.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.compose.test.junit4)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
}
