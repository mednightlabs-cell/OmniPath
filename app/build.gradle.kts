plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.pathogenguide.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pathogenguide.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 123
        versionName = "9.23.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // v61 gate adjustment (2026-12-23): development mode is the default —
        // the calculator keeps working with an unverified warning. Build with
        // -PclinicalReviewMode=true for review mode (strict R-D1/R-D2 refusal)
        // when Ahmed prompts stop for clinical review.
        buildConfigField(
            "boolean", "CLINICAL_REVIEW_MODE",
            (project.findProperty("clinicalReviewMode") as String? ?: "false")
        )
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures { buildConfig = true }

    // Robolectric needs the merged resources and manifest to inflate real views off-device.
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    // One shared debug keystore, committed in the repo: every CI run signs the
    // debug APK with the same key, so an update installs over the previous build
    // instead of failing as "package invalid" with a signature mismatch.
    // A debug key is not a secret (the default Android debug key is public).
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storeType = "pkcs12"
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            // Shrink and optimize: R8 removes unused code/resources and obfuscates.
            // No reflection-dependent code ships, so the default keep rules are sufficient.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

// Native Android Views are used deliberately: no WebView, no HTML/CSS runtime.
dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.6.1")
}
