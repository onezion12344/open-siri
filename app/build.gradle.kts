import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val bootstrapZip = layout.projectDirectory.file("src/main/assets/bootstrap-aarch64.zip")
val bootstrapSha = "ea2aeba8819e517db711f8c32369e89e7c52cee73e07930ff91185e1ab93f4f3"

android {
    namespace = "com.opensiri.agent.bootstrap"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.opensiri.agent.bootstrap"
        minSdk = 26
        // Keep the existing package compatibility contract. This preview executes no binaries.
        targetSdk = 28
        versionCode = 3
        versionName = "1.0.0-preview"
        buildConfigField("String", "BOOTSTRAP_SHA", "\"$bootstrapSha\"")
    }

    flavorDimensions += "edition"
    productFlavors {
        create("bootstrap") {
            dimension = "edition"
            applicationIdSuffix = ".bootstrap"
            versionNameSuffix = "-bootstrap"
        }
        create("complete") {
            dimension = "edition"
            applicationIdSuffix = ".complete"
            versionNameSuffix = "-complete"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources { noCompress += "zip" }
}

// Both editions are non-executing previews. A missing, corrupt, or substituted bootstrap
// prevents packaging instead of producing an APK that falsely claims to have a payload.
val previewOptIn = providers.gradleProperty("openSiriPreview")
val verifyBootstrapAsset by tasks.registering {
    inputs.property("previewOptIn", previewOptIn.orElse("false"))
    inputs.file(bootstrapZip).optional()
    doLast {
        check(previewOptIn.orNull == "true") {
            "Preview packaging requires -PopenSiriPreview=true. Do not publish this preview."
        }
        val file = bootstrapZip.asFile
        check(file.isFile) { "Missing ARM64 preview archive. Run scripts/download-bootstrap.sh." }
        val sha = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buf = ByteArray(64 * 1024)
            var n = input.read(buf)
            while (n != -1) {
                sha.update(buf, 0, n)
                n = input.read(buf)
            }
        }
        val actual = sha.digest().joinToString("") { "%02x".format(it) }
        check(actual == bootstrapSha) { "ARM64 preview archive SHA-256 mismatch; no APK packaged." }
    }
}
tasks.configureEach {
    if (name.startsWith("merge") && name.endsWith("Assets")) dependsOn(verifyBootstrapAsset)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.01.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.9.3")
    testImplementation("junit:junit:4.13.2")
}
