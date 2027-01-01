import com.lianglliu.hermoodbarometer.AppBuildType
import java.util.Properties

plugins {
    alias(libs.plugins.app.android.application)
    alias(libs.plugins.app.android.application.compose)
    //    alias(libs.plugins.app.android.application.firebase)
    alias(libs.plugins.app.android.application.flavors)
    alias(libs.plugins.app.hilt)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.kotlin.serialization)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

val storeFilePath: String? =
    keystoreProperties.getProperty("storeFile") ?: System.getenv("KEYSTORE_PATH")
val storePasswordVal: String? =
    keystoreProperties.getProperty("storePassword") ?: System.getenv("KEYSTORE_PASSWORD")
val keyAliasVal: String? =
    keystoreProperties.getProperty("keyAlias") ?: System.getenv("KEY_ALIAS")
val keyPasswordVal: String? =
    keystoreProperties.getProperty("keyPassword") ?: System.getenv("KEY_PASSWORD")

val hasCompleteSigningConfig =
    !storeFilePath.isNullOrBlank() &&
        rootProject.file(storeFilePath).exists() &&
        !storePasswordVal.isNullOrBlank() &&
        !keyAliasVal.isNullOrBlank() &&
        !keyPasswordVal.isNullOrBlank()

val requireSigning =
    (project.findProperty("app.requireSigning") as String?)?.toBooleanStrictOrNull() == true
if (requireSigning && !hasCompleteSigningConfig) {
    error(
        "Release signing is required (-Papp.requireSigning=true), but keystore file or signing credentials are missing."
    )
}

val resolvedVersionCode: Int =
    project.findProperty("app.versionCode")?.let { raw ->
        val parsed = raw.toString().toIntOrNull()
        if (parsed == null || parsed <= 0) {
            error("Invalid -Papp.versionCode='$raw': must be a positive integer.")
        }
        parsed
    } ?: 1

val resolvedVersionName: String =
    project.findProperty("app.versionName")?.toString()?.trim()?.also { name ->
        if (name.isEmpty()) error("Invalid -Papp.versionName: must not be blank.")
    } ?: "1.0.0"

android {
    namespace = "com.lianglliu.hermoodbarometer"

    defaultConfig {
        applicationId = "com.lianglliu.hermoodbarometer"
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasCompleteSigningConfig) {
            create("release") {
                storeFile = rootProject.file(storeFilePath!!)
                storePassword = storePasswordVal
                keyAlias = keyAliasVal
                keyPassword = keyPasswordVal
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            applicationIdSuffix = AppBuildType.DEBUG.applicationIdSuffix
            versionNameSuffix = "-debug"
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            applicationIdSuffix = AppBuildType.RELEASE.applicationIdSuffix
            signingConfig =
                signingConfigs.findByName("release") ?: signingConfigs.named("debug").get()
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    androidResources { generateLocaleConfig = true }
    packaging { resources { excludes.add("/META-INF/{AL2.0,LGPL2.1}") } }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

baselineProfile {
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}

dependencies {
    implementation(projects.feature.record)
    implementation(projects.feature.diary)
    implementation(projects.feature.calendar)
    implementation(projects.feature.statistics)
    implementation(projects.feature.settings)

    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.domain)
    implementation(projects.core.model)
    implementation(projects.core.ui)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.navigation)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.tracing)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)

    debugImplementation(libs.androidx.compose.ui.testManifest)
    debugImplementation(libs.leakcanary)

    testImplementation(kotlin("test-junit"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)

    //    baselineProfile(projects.baselineprofile)
}
