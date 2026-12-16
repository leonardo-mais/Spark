import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.BuiltArtifactsLoader
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties().apply {
    if (versionPropsFile.exists()) {
        load(versionPropsFile.inputStream())
    }
}

val propAppName = versionProps.getProperty("appName", "Spark")
val propVersionMajor = versionProps.getProperty("versionMajor", "1")
val propVersionMinor = versionProps.getProperty("versionMinor", "0")
val propVersionPatch = versionProps.getProperty("versionPatch", "0")
val propVersionCode = versionProps.getProperty("versionCode", "1").toInt()
val computedSemVer = "$propVersionMajor.$propVersionMinor.$propVersionPatch"
val rawVersionName = versionProps.getProperty("versionName")?.takeIf { it.isNotBlank() }
val propVersionName = when {
    rawVersionName != null && rawVersionName != "1.0.0" -> rawVersionName
    computedSemVer != "1.0.0" -> computedSemVer
    propVersionCode > 1 -> "$propVersionMajor.$propVersionMinor.${propVersionCode - 1}"
    else -> computedSemVer
}

// Release signing: the keystore comes from KEYSTORE_PATH or app/release-key.jks.
// Release tasks fail fast when the keystore or its passwords are missing. There is no fallback to the debug key.
val releaseKeystore = listOf(System.getenv("KEYSTORE_PATH")?.let { file(it) }, file("release-key.jks"))
    .firstOrNull { it?.exists() == true }
val isReleaseBuildRequested = gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }
if (isReleaseBuildRequested) {
    requireNotNull(releaseKeystore) {
        "Release keystore not found. Set KEYSTORE_PATH or place release-key.jks in app/."
    }
    requireNotNull(System.getenv("KEYSTORE_PASSWORD")) { "KEYSTORE_PASSWORD must be set to sign release builds" }
    requireNotNull(System.getenv("KEY_PASSWORD")) { "KEY_PASSWORD must be set to sign release builds" }
}

android {
    namespace = "it.spark.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "it.spark.app"
        minSdk = 26
        targetSdk = 35
        versionCode = propVersionCode
        versionName = propVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            releaseKeystore?.let { storeFile = it }
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS") ?: "sparkkey"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"
        )
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3) {
        version {
            strictly(libs.versions.material3.get())
        }
    }
    implementation(libs.compose.material.icons.extended)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}

abstract class CopyApkToRootTask : DefaultTask() {
    @get:InputDirectory
    abstract val apkFolder: DirectoryProperty

    @get:Internal
    abstract val builtArtifactsLoader: Property<BuiltArtifactsLoader>

    @get:Input
    abstract val targetFileName: Property<String>

    @get:Input
    abstract val outputDirPath: Property<String>

    @TaskAction
    fun copyApk() {
        val builtArtifacts = builtArtifactsLoader.get().load(apkFolder.get())
            ?: throw GradleException("Cannot load built artifacts from ${apkFolder.get().asFile}")
        val apkFile = builtArtifacts.elements.firstOrNull()?.outputFile?.let(::File)
            ?: throw GradleException("No APK artifact found in ${apkFolder.get().asFile}")
        val targetDir = File(outputDirPath.get()).apply { mkdirs() }
        val targetFile = File(targetDir, targetFileName.get())
        apkFile.copyTo(targetFile, overwrite = true)
        println("[copyApkToRoot] Placed APK: ${targetFile.absolutePath} (${targetFile.length()} bytes)")
    }
}

androidComponents {
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar { it.uppercase() }
        val buildTypeName = variant.buildType ?: variant.name
        val copyTask = tasks.register<CopyApkToRootTask>("copy${variantName}ApkToRoot") {
            apkFolder.set(variant.artifacts.get(SingleArtifact.APK))
            builtArtifactsLoader.set(variant.artifacts.getBuiltArtifactsLoader())
            targetFileName.set("$propAppName-v$propVersionName-b$propVersionCode-$buildTypeName.apk")
            outputDirPath.set(rootProject.file("apk").absolutePath)
        }
        afterEvaluate {
            tasks.findByName("assemble$variantName")?.finalizedBy(copyTask)
        }
    }
}
