plugins {
    id("com.android.application")
    // El compilador Compose va aparte porque AGP 9 ya trae Kotlin incorporado.
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10"
}

// AGP 9 pide compose-group-mapping en la versión del Kotlin embebido (2.2.10),
// que no existe publicada; se fuerza a la versión del plugin Compose.
configurations.configureEach {
    if (name.startsWith("composeMappingProducer")) {
        resolutionStrategy.force("org.jetbrains.kotlin:compose-group-mapping:2.4.10")
    }
}

android {
    namespace = "com.revisordiosas.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.revisordiosas.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"
    }

    // La firma de release vive en GitHub Secrets y se inyecta por entorno.
    // Sin esas variables, el APK release se genera sin firmar (útil para
    // verificar el proyecto en un equipo sin credenciales).
    val revisoraKeyStore = System.getenv("REVISORA_KEYSTORE")
    signingConfigs {
        if (!revisoraKeyStore.isNullOrBlank()) {
            create("release") {
                storeFile = file(revisoraKeyStore)
                storePassword = System.getenv("REVISORA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("REVISORA_KEY_ALIAS")
                keyPassword = System.getenv("REVISORA_KEY_PASSWORD")
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.19.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    implementation("androidx.compose.ui:ui:1.12.1")
    implementation("androidx.compose.ui:ui-graphics:1.12.1")
    implementation("androidx.compose.foundation:foundation:1.12.1")
    implementation("androidx.compose.animation:animation:1.12.1")
    implementation("androidx.compose.material3:material3:1.4.0")

    testImplementation("junit:junit:4.13.2")
}
