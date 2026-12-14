
plugins {
    // Android
    alias(libs.plugins.android.application)

    // Kotlin
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)

    // Code generation & DI
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.oss.licenses)
}

android {
    namespace = "io.github.usltd.a2p"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.usltd.a2p"

        minSdk = 36
        targetSdk = 37

        versionCode = providers.gradleProperty("a2pVersionCode").orNull?.toInt()
            ?: libs.versions.appVersionCode.get().toInt()
        versionName = libs.versions.appVersionName.get()

        buildConfigField("String", "YUKIHOOK_VERSION", "\"${libs.versions.yukihookBom.get()}\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            versionNameSuffix = "-${providers.gradleProperty("a2pGitHash").orElse("local").get()}"
        }
        release {
            optimization {
                enable = true
                packageScope = setOf(
                    "androidx.**",
                    "kotlin.**",
                    "kotlinx.**"
                )
            }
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
}

dependencies {
    // Bill of Materials
    val composeBom = platform(libs.androidx.compose.bom)
    val yukihookBom = platform(libs.yukihook.bom)

    implementation(composeBom)
    implementation(yukihookBom)

    androidTestImplementation(composeBom)
    ksp(yukihookBom)

    // AndroidX
    implementation(libs.bundles.androidx)
    implementation(libs.bundles.lifecycle)

    // UI
    implementation(libs.bundles.compose)
    implementation(libs.bundles.navigation3)
    implementation(libs.reorderable)

    // Dependency injection
    implementation(libs.bundles.hilt)
    ksp(libs.hilt.compiler)
    ksp(libs.kotlin.metadata.jvm)

    // Kotlinx
    implementation(libs.bundles.serialization)
    implementation(libs.bundles.coroutines)

    // Xposed
    implementation(libs.bundles.yukihook)
    compileOnly(libs.libxposed.api)
    ksp(libs.yukihook.compiler)

    // Root
    implementation(libs.bundles.libsu)

    // Open source licenses
    implementation(libs.google.oss.licenses)

    // Testing
    testImplementation(libs.bundles.test.unit)
    androidTestImplementation(libs.bundles.test.instrumentation)

    // Debug tooling
    debugImplementation(libs.bundles.compose.debug)
}
