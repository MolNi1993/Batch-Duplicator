import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ------------------------------------------------------------------ Ausgabe
// Diese Werte unterscheiden die Ausgaben der App. Alles andere ist identisch.
val appId = "app.duplicator"
val appLabel = "Duplicator"
val defaultLanguage = "en"          // Sprache beim ersten Start
val askLanguageOnFirstStart = true        // Sprachwahl-Bildschirm beim ersten Start

// ------------------------------------------------------------------ Signatur
// Optional: Datei "signing.properties" im Projektordner (wird nicht mitgeliefert, siehe README).
// Ohne diese Datei wird mit dem Debug-Schlüssel von Android Studio signiert.
val signing = Properties().apply {
    val f = rootProject.file("signing.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val hasSigning = listOf("storeFile", "storePassword", "keyAlias", "keyPassword").all { signing.containsKey(it) }

android {
    namespace = "app.multicopy"
    compileSdk = 35

    defaultConfig {
        applicationId = appId
        minSdk = 24
        targetSdk = 35
        versionCode = 4
        versionName = "4.0"
        resValue("string", "app_name", appLabel)
        buildConfigField("String", "DEFAULT_LANGUAGE", "\"$defaultLanguage\"")
        buildConfigField("boolean", "ASK_LANGUAGE_ON_FIRST_START", askLanguageOnFirstStart.toString())
        resourceConfigurations += listOf("en", "de", "zh-rCN", "hi", "es", "fr", "ar", "bn", "pt", "ru", "ur")
    }

    signingConfigs {
        if (hasSigning) {
            create("release") {
                storeFile = rootProject.file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (hasSigning) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            vcsInfo { include = false }
        }
    }

    // Keine Abhängigkeits- und Versionsverwaltungs-Infos in der APK.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
    packaging {
        resources {
            excludes += setOf("DebugProbesKt.bin", "kotlin-tooling-metadata.json", "META-INF/*.version")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        buildConfig = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    lint {
        abortOnError = false
        disable += setOf("MissingTranslation")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core-ktx:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
}
