import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Updated by release-please; the first stable version is 1.0.0.
val appVersion = rootProject.file("version.txt").readText().trim()
val versionParts = Regex("""(\d+)\.(\d+)\.(\d+)""").matchEntire(appVersion)
    ?.destructured?.toList()?.map(String::toInt) ?: error("version.txt must contain X.Y.Z")
require(versionParts[1] < 1000 && versionParts[2] < 1000) { "minor and patch must be below 1000" }
val appVersionCode = Math.addExact(Math.multiplyExact(versionParts[0], 1_000_000),
    versionParts[1] * 1000 + versionParts[2])

// Release signing: the keystore lives outside the repo; paths/passwords come from local.properties.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val releaseStoreFile: String? = localProps.getProperty("release.storeFile")

android {
    namespace = "dev.dkarski.diceroller"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.dkarski.diceroller"
        minSdk = 31 // Mudita Kompakt: MuditaOS K, AOSP 12 (API 31)
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersion
        resourceConfigurations += listOf(
            "en", "it", "pl", "cs", "pt", "es", "de", "fr", "nl",
            "in", "ms", "ca", "da", "et", "b+fil", "tl", "gl", "hr", "is", "sw", "lv", "lt", "hu", "nb", "ro", "rm",
            "sk", "sl", "fi", "sv", "vi", "tr", "el", "be", "bg", "kk", "ky", "mk", "mn", "ru", "sr", "uk",
            "ka", "iw", "ur", "fa", "ne", "mr", "hi", "pa", "gu", "ta", "te", "kn", "ml", "si",
            "th", "lo", "my", "km", "zh", "b+zh+Hans", "b+zh+Hant", "ja", "ko",
        )
    }

    bundle { language { enableSplit = false } }

    lint {
        // Every language must stay complete; scripts/i18n_check.py checks the same plus placeholders.
        error += listOf("MissingTranslation", "ExtraTranslation")
    }


    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = localProps.getProperty("release.storePassword")
                keyAlias = localProps.getProperty("release.keyAlias")
                keyPassword = localProps.getProperty("release.keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Separate package: the ADB debug build and the InkApps release build can coexist
            // even though they are signed with different keys.
            // -PtestInstall: a separate app for UI tests on the phone, so the data in .debug stays untouched.
            applicationIdSuffix = if (project.hasProperty("testInstall")) ".test" else ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            vcsInfo.include = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
        // Local release-mode validation: always the disposable .test app, never a production signing choice.
        create("minifiedTest") {
            initWith(getByName("release"))
            applicationIdSuffix = ".test"
            versionNameSuffix = "-minified-test"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }

    // minifiedTest is release-like, so it gets the production dice (src/release), not the scriptable debug ones.
    sourceSets.getByName("minifiedTest").java.srcDir("src/release/java")

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures {
        compose = true
        buildConfig = false
        aidl = false
        renderScript = false
        shaders = false
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "DebugProbesKt.bin",
            "kotlin-tooling-metadata.json",
        )
    }
}

base { archivesName = "diceroller-${android.defaultConfig.versionName}" }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.mudita.mmd)
    implementation(libs.ink.ui)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.zxing.core)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
