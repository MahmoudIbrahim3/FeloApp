import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
}

android {
    namespace = "com.mahmoud.feelo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.mahmoud.feelo"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 3
        versionName = "1.2"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            // Compliance F1: R8 shrinking and obfuscation. Keep rules: proguard-rules.pro.
            isMinifyEnabled = true
            isShrinkResources = true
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
}

// Compliance F4: a release never ships without the backend or billing keys. Without them the app
// would quietly fall back to the fake catalog (DataModule) or to no billing (BillingModule).
// Same lookup as core:data and core:billing: env var first, then local.properties. Debug builds
// and `check` are not affected. Messages name the setting, never its value.
val releaseKeyProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun releaseSetting(property: String, env: String): String =
    providers.environmentVariable(env).orNull?.takeIf { it.isNotBlank() }
        ?: releaseKeyProperties.getProperty(property)?.trim().orEmpty()

val releaseKeyProblems: List<String> = listOf(
    Triple("supabase.url", "FEELO_SUPABASE_URL", "https://"),
    Triple("supabase.publishableKey", "FEELO_SUPABASE_PUBLISHABLE_KEY", "sb_publishable_"),
    Triple("revenuecat.androidApiKey", "FEELO_RC_ANDROID_KEY", "goog_"),
).mapNotNull { (property, env, prefix) ->
    val value = releaseSetting(property, env)
    when {
        value.isEmpty() -> "$property (or $env) is missing"
        !value.startsWith(prefix) -> "$property (or $env) must start with \"$prefix\""
        else -> null
    }
}

val verifyReleaseKeys by tasks.registering {
    group = "verification"
    description = "Fails a release build when the Supabase or RevenueCat key is missing."
    val problems = releaseKeyProblems
    doLast {
        if (problems.isNotEmpty()) {
            throw GradleException(
                "Feelo release build stopped: set these in local.properties or the environment:\n" +
                    problems.joinToString("\n") { "  - $it" },
            )
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyReleaseKeys) }
