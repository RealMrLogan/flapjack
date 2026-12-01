import java.util.Properties

plugins { id("com.android.application") }

// Release key lives outside the repo: CI passes it in env vars, a local build reads ~/.config/android-signing/flapjack.
// With neither, assembleRelease yields an unsigned APK rather than a debug-signed one.
val keyProps = Properties().apply {
    val ciStore = System.getenv("FLAPJACK_KEYSTORE_PATH")
    if (ciStore != null) {
        this["storeFile"] = ciStore
        this["storePassword"] = System.getenv("FLAPJACK_KEYSTORE_PASSWORD")
        this["keyAlias"] = System.getenv("FLAPJACK_KEY_ALIAS")
        this["keyPassword"] = System.getenv("FLAPJACK_KEY_PASSWORD")
    } else {
        val keyFile = File(System.getProperty("user.home"), ".config/android-signing/flapjack/keystore.properties")
        if (keyFile.exists()) keyFile.inputStream().use { load(it) }
    }
}

// CI sets -PversionCode=<1000 + run number>; it must only ever go up, or installed copies refuse the update.
val ciVersion = findProperty("versionCode")?.toString()?.toInt()

android {
    namespace = "io.github.realmrlogan.flapjack"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.realmrlogan.flapjack"
        minSdk = 33
        targetSdk = 37
        versionCode = ciVersion ?: 1
        versionName = if (ciVersion != null) "1.${ciVersion - 1000}" else "1.0"
        manifestPlaceholders["appLabel"] = "Flapjack"
    }
    signingConfigs {
        if (keyProps.getProperty("storeFile") != null) create("release") {
            storeFile = file(keyProps.getProperty("storeFile"))
            storePassword = keyProps.getProperty("storePassword")
            keyAlias = keyProps.getProperty("keyAlias")
            keyPassword = keyProps.getProperty("keyPassword")
        }
    }
    buildTypes {
        debug { // installs beside the release app instead of clashing with its signature
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Flapjack Dev"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies { testImplementation("junit:junit:4.13.2") }
