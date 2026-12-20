import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

// Clé de signature des versions publiées : keystore.properties, jamais commité (voir docs/readme.md)
val fichierCle = rootProject.file("keystore.properties")
val proprietesCle = Properties()
if (fichierCle.exists()) {
    fichierCle.inputStream().use { proprietesCle.load(it) }
}

// Commit compilé (court), affiché dans À propos et écrit dans l'export JSON.
// Hors dépôt git (archive des sources) : « inconnu ».
val sortieGit = providers.exec {
    commandLine("git", "rev-parse", "--short", "HEAD")
    isIgnoreExitValue = true
}.standardOutput.asText.map { it.trim() }
val commitCompile = sortieGit.orElse("").get().ifEmpty { "inconnu" }

val versionAppli = "0.1.0"

// Nom des APK : app-courses_V<version>_<commit>-debug.apk (ou -release)
base.archivesName = "app-courses_V${versionAppli}_$commitCompile"

android {
    namespace = "fr.telec.courses"
    // Les bibliothèques AndroidX actuelles exigent l'API 37.1 au minimum
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "fr.telec.courses"
        minSdk = 26          // Android 8.0
        targetSdk = 36
        versionCode = 1
        versionName = versionAppli
        buildConfigField("String", "COMMIT", "\"$commitCompile\"")
    }

    signingConfigs {
        if (fichierCle.exists()) {
            create("release") {
                storeFile = file(proprietesCle.getProperty("storeFile"))
                storePassword = proprietesCle.getProperty("storePassword")
                keyAlias = proprietesCle.getProperty("keyAlias")
                keyPassword = proprietesCle.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Sans keystore.properties, l'APK release n'est pas signé (donc pas installable)
            signingConfig = signingConfigs.findByName("release")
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

room {
    // Schéma exporté en JSON à chaque version : sert à écrire les migrations
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
}
