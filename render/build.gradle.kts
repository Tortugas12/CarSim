plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.tortugas12.carsim.render"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 29 }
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

dependencies {
    api(project(":game"))
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.foundation)

    testImplementation(testFixtures(project(":sim")))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
