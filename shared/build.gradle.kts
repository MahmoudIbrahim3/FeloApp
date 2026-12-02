import java.util.Properties

plugins {
    alias(libs.plugins.feelo.kmp.compose)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(projects.core.domain)
            implementation(projects.core.data)
            implementation(projects.core.designsystem)
            implementation(projects.core.player)
            implementation(projects.core.billing)
            implementation(projects.feature.onboarding)
            implementation(projects.feature.child)
            implementation(projects.feature.parent)

            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.serialization.core)
            implementation(libs.koin.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            // Fakes for the cross-feature test (dashboard change → child Home).
            implementation(projects.core.testing)
        }
    }
}

// Compliance F4 (iOS): the Release framework (Xcode Archive runs embedAndSignAppleFrameworkForXcode,
// which links it) never builds without the backend or billing keys. Without them the app would
// quietly use the fake catalog or no billing. Same lookup as core:data and core:billing: env var
// first, then local.properties. Debug frameworks and `check` are not affected.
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
    Triple("revenuecat.iosApiKey", "FEELO_RC_IOS_KEY", "appl_"),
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
    description = "Fails the iOS Release framework when the Supabase or RevenueCat key is missing."
    val problems = releaseKeyProblems
    doLast {
        if (problems.isNotEmpty()) {
            throw GradleException(
                "Feelo iOS release build stopped: set these in local.properties or the environment:\n" +
                    problems.joinToString("\n") { "  - $it" },
            )
        }
    }
}

tasks.matching { it.name.startsWith("linkReleaseFrameworkIos") }.configureEach { dependsOn(verifyReleaseKeys) }
