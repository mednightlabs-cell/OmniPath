import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ── production (release) signing, kept fully separate from debug ──
// The release keystore and its passwords are never committed. They come from
// environment variables (CI secrets) or from an untracked keystore.properties
// at the repo root (see keystore.properties.example and
// docs/RELEASE_SIGNING.md). When neither is present the release build stays
// unsigned, exactly as before; a partial configuration fails loudly instead
// of silently falling back to the debug key.
val releaseSigningKeys = listOf(
    "OMNIPATH_RELEASE_STORE_FILE",
    "OMNIPATH_RELEASE_STORE_PASSWORD",
    "OMNIPATH_RELEASE_KEY_ALIAS",
    "OMNIPATH_RELEASE_KEY_PASSWORD",
)
val keystoreProperties = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val releaseSigning: Map<String, String> = releaseSigningKeys.associateWith { key ->
    System.getenv(key)?.takeIf { it.isNotBlank() }
        ?: keystoreProperties.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: ""
}
val releaseSigningConfigured = releaseSigning.values.all { it.isNotBlank() }
if (!releaseSigningConfigured && releaseSigning.values.any { it.isNotBlank() }) {
    val missing = releaseSigning.filterValues { it.isBlank() }.keys
    throw GradleException(
        "Partial release signing configuration: missing ${missing.joinToString(", ")}. " +
            "Set all four OMNIPATH_RELEASE_* values (environment or keystore.properties), " +
            "or none for an unsigned release build. See docs/RELEASE_SIGNING.md."
    )
}

android {
    namespace = "com.omnipath.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.omnipath.app"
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
        // Production signing: created only when the release credentials are
        // supplied out-of-band (see the top of this file). Never the debug key.
        if (releaseSigningConfigured) {
            create("release") {
                storeFile = file(releaseSigning.getValue("OMNIPATH_RELEASE_STORE_FILE"))
                storePassword = releaseSigning.getValue("OMNIPATH_RELEASE_STORE_PASSWORD")
                keyAlias = releaseSigning.getValue("OMNIPATH_RELEASE_KEY_ALIAS")
                keyPassword = releaseSigning.getValue("OMNIPATH_RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // Shrink and optimize: R8 removes unused code/resources and obfuscates.
            // No reflection-dependent code ships, so the default keep rules are sufficient.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed only with the production key when configured; otherwise
            // unsigned. The debug signing config is never used here.
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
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

// v61 Phase 5 (Soi Fon QA): CI runs :app:testDebugUnitTest but never
// compiled the instrumented tests, so androidTest could rot silently.
// Make the unit-test task depend on androidTest compilation; this proves
// compilation in CI without needing an emulator/device.
tasks.matching { it.name == "testDebugUnitTest" }.configureEach {
    dependsOn("compileDebugAndroidTestKotlin")
}
