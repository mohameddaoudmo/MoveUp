import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "11"
            }
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "MoveUp"
            isStatic = true
        }
    }

    sourceSets {
        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting
        val iosMain by creating {
            dependsOn(commonMain.get())
            iosX64Main.dependsOn(this)
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)
        }

        commonMain.dependencies {
            // Compose Multiplatform
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.ui)
            implementation(compose.material3)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(compose.materialIconsExtended)

            // JetBrains Navigation & Lifecycle
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)

            // Koin
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.annotations.lib)

            // Ktor (networking)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)

            // Coil 3 (image loading)
            implementation(libs.coil3.compose)
            implementation(libs.coil3.network.ktor)
            implementation(libs.coil3.svg)

            // Compottie (Lottie for KMP)
            implementation(libs.compottie)
            implementation(libs.compottie.resources)

            // Kotlinx extras
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)

            // DataStore
            implementation(libs.datastore.preferences)
        }

        androidMain.dependencies {
            // Android entry point
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.runtime.ktx)
            implementation(libs.androidx.activity.compose)

            // Koin Android
            implementation(libs.koin.android)
            implementation(libs.koin.androidx.compose)

            // Ktor engine for Android
            implementation(libs.ktor.client.okhttp)

            // Coroutines Android
            implementation(libs.kotlinx.coroutines.android)

            // Room (Android only — no SQLDelight migration for now)
            implementation(libs.room.runtime)
            implementation(libs.room.ktx)

            // DataStore
            // Moved to commonMain

            // Google Maps (Android only)
            implementation(libs.maps.compose)
            implementation(libs.play.services.maps)
            implementation("com.google.android.libraries.places:places:3.5.0")
            implementation("com.google.android.gms:play-services-location:21.0.1")
            implementation("com.google.android.gms:play-services-wallet:19.4.0")

            // Firebase (Android only)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.messaging)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

            // Stripe (Android only)
            implementation("com.stripe:stripe-android:21.3.0")

            // ExoPlayer / Media3 (Android only)
            implementation("androidx.media3:media3-exoplayer:1.5.0")
            implementation("androidx.media3:media3-ui:1.5.0")
            implementation("androidx.media3:media3-common:1.5.0")

            // Accompanist Permissions (Android only)
            implementation("com.google.accompanist:accompanist-permissions:0.34.0")

            // Browser
            implementation("androidx.browser:browser:1.8.0")

            // ConstraintLayout (Android only)
            implementation("androidx.constraintlayout:constraintlayout-compose:1.1.0")
        }

        iosMain.dependencies {
            // Ktor engine for iOS
            implementation(libs.ktor.client.darwin)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

android {
    namespace = "com.moveup.semicolonltd"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.moveup.semicolonltd"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    sourceSets {
        getByName("main") {
            manifest.srcFile("src/androidMain/AndroidManifest.xml")
            java.srcDirs("src/androidMain/kotlin")
            res.srcDirs("src/androidMain/res")
        }
    }
}

// KSP for Koin annotations
dependencies {
    // Room KSP (androidMain only)
    add("kspAndroid", libs.room.compiler)
    // Koin KSP processor
    add("kspCommonMainMetadata", libs.koin.ksp.compiler)
    add("kspAndroid", libs.koin.ksp.compiler)
    add("kspIosX64", libs.koin.ksp.compiler)
    add("kspIosArm64", libs.koin.ksp.compiler)
    add("kspIosSimulatorArm64", libs.koin.ksp.compiler)

    // Test
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.moveup.semicolonltd.generated.resources"
    generateResClass = always
}

configurations.all {
    resolutionStrategy.force("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    resolutionStrategy.force("org.jetbrains.kotlinx:kotlinx-serialization-core:1.6.3")
}

ksp {
    arg("KOIN_USE_COMPOSE_VIEWMODEL", "true")
}
