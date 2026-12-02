plugins {
    alias(libs.plugins.feelo.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Features depend only on core modules, never on each other.
            implementation(projects.core.designsystem)
            implementation(projects.core.domain)
            implementation(libs.koin.core)
            // ViewModel base class for every screen (built in shared, the composition root).
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            // System back inside the intro pager (Android back, iOS swipe-back).
            implementation(libs.androidx.navigationevent.compose)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
        }
        // Compose UI tests run on the iOS simulator only: on the Android host (JVM) they would
        // also need Robolectric.
        getByName("iosSimulatorArm64Test").dependencies {
            implementation(libs.compose.uiTest)
        }
    }
}
