package com.lianglliu.hermoodbarometer

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.TestExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinBaseExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Configure base Kotlin with Android options */
internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    val sdkMinor = libs.findVersion("androidCompileSdkMinor").get().toString().toInt()
    commonExtension.apply {
        compileSdk = libs.findVersion("androidCompileSdk").get().toString().toInt()
        when (this) {
            is ApplicationExtension -> {
                compileSdkMinor = sdkMinor
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_25
                    targetCompatibility = JavaVersion.VERSION_25
                }
            }
            is LibraryExtension -> {
                compileSdkMinor = sdkMinor
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_25
                    targetCompatibility = JavaVersion.VERSION_25
                }
            }
            is TestExtension -> {
                compileSdkMinor = sdkMinor
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_25
                    targetCompatibility = JavaVersion.VERSION_25
                }
            }
        }
        defaultConfig.minSdk = libs.findVersion("androidMinSdk").get().toString().toInt()
    }

    configureKotlin<KotlinAndroidProjectExtension>()
}

/** Configure base Kotlin options */
internal inline fun <reified T : KotlinBaseExtension> Project.configureKotlin() =
    configure<T> {
        // Treat all Kotlin warnings as errors (disabled by default)
        // Override by setting warningsAsErrors=true in your ~/.gradle/gradle.properties
        val warningsAsErrors = project.findProperty("warningsAsErrors")?.toString()
        when (this) {
            is KotlinAndroidProjectExtension -> compilerOptions
            is KotlinJvmProjectExtension -> compilerOptions
            else -> TODO("Unsupported project extension $this ${T::class}")
        }.apply {
            jvmToolchain(25)
            allWarningsAsErrors = warningsAsErrors.toBoolean()
            freeCompilerArgs.addAll(
                "-opt-in=kotlin.uuid.ExperimentalUuidApi",
                "-opt-in=kotlin.time.ExperimentalTime",
            )
            if (this@configure is KotlinAndroidProjectExtension) {
                freeCompilerArgs.add("-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi")
            }
        }
    }
