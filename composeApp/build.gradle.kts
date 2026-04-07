import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
    alias(libs.plugins.kotlinx.serialization)
}

@Suppress("DEPRECATION")
kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    // TODO: sprint 4 implement ios xcode module build
    val iosLinkingEnabled = findProperty("ios.linking")?.toString()?.toBoolean()
        ?: (System.getenv("XCODE_AVAILABLE")?.toBoolean() ?: false)

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        if (iosLinkingEnabled) {
            iosTarget.binaries.framework {
                baseName = "ComposeApp"
                isStatic = true
                export("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
            }
        } else {
            iosTarget.binaries.all {
                linkTaskProvider.configure { enabled = false }
            }
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.appcompat)
            // Specific Ktor engine for Android
            implementation(libs.ktor.client.android)
            // Coil for async image loading (Android-only)
            implementation("io.coil-kt:coil-compose:2.6.0")
        }

        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation("org.jetbrains.androidx.navigation:navigation-compose:2.8.0-alpha10")

            // Supabase Dependencies
            implementation(project.dependencies.platform("io.github.jan-tennert.supabase:bom:3.3.0"))
            implementation("io.github.jan-tennert.supabase:auth-kt")
            implementation("io.github.jan-tennert.supabase:postgrest-kt")
            implementation("io.github.jan-tennert.supabase:storage-kt")

            // Required by Supabase for datetime serialization on all platforms
            api("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")

            // Ktor HTTP Client
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.serialization.json)

            implementation("com.squareup.okio:okio:3.17.0")
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }

        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.ktor.client.java)
            implementation("com.github.librepdf:openpdf:1.3.30")
        }
    }
}

// Generate API config from local.properties
val generateApiConfig by tasks.registering {
    val propsFile = rootProject.file("local.properties")
    val outputDir = layout.buildDirectory.dir("generated/apiconfig/kotlin")

    inputs.file(propsFile).optional()
    outputs.dir(outputDir)

    doLast {
        val props = Properties()
        if (propsFile.exists()) props.load(propsFile.inputStream())
        val key = props.getProperty("GEMINI_API_KEY", "")
        val file = outputDir.get().file("ca/uwaterloo/data/GeneratedApiConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(buildString {
            appendLine("package ca.uwaterloo.data")
            appendLine()
            appendLine("object GeneratedApiConfig {")
            appendLine("    const val GEMINI_API_KEY = \"${key}\"")
            appendLine("}")
        })
    }
}

kotlin.sourceSets.commonMain {
    kotlin.srcDir(generateApiConfig.map { layout.buildDirectory.dir("generated/apiconfig/kotlin").get() })
}

android {
    namespace = "ca.uwaterloo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "ca.uwaterloo"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    debugImplementation(libs.compose.uiTooling)
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
    //add("kspIosX64", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspJvm", libs.androidx.room.compiler)
}

compose.desktop {
    application {
        mainClass = "ca.uwaterloo.MainKt"

        nativeDistributions {
            modules("java.net.http")
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ExpenseTracker"
            packageVersion = "1.0.0"

            macOS {
                iconFile.set(project.file("src/jvmMain/resources/icon.icns"))
            }
        }
    }
}