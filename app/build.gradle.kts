plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
}

// Emulador do Firebase: desligado por padrão. Para ligar no build de debug, coloque
// wellness.firebaseEmulator=true em ~/.gradle/gradle.properties (fora do repositório)
// ou passe -Pwellness.firebaseEmulator=true. O host padrão 10.0.2.2 é o PC visto de
// dentro do emulador do Android Studio.
val useFirebaseEmulator = providers.gradleProperty("wellness.firebaseEmulator")
    .orNull?.toBoolean() ?: false
val firebaseEmulatorHost = providers.gradleProperty("wellness.firebaseEmulatorHost")
    .orNull ?: "10.0.2.2"

android {
    namespace = "ifsp.project.welnessmind"
    compileSdk = 34

    defaultConfig {
        applicationId = "ifsp.project.welnessmind"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
    }

    buildTypes {
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            // Valores calculados em tempo de execução, e não constantes: se fossem constantes, o Kotlin
            // copiaria o valor para quem usa o campo, e a compilação incremental não recompilaria
            // esse código quando a propriedade mudasse (ver docs/DECISOES.md)
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "Boolean.parseBoolean(\"$useFirebaseEmulator\")")
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", "String.valueOf(\"$firebaseEmulatorHost\")")
        }
        release {
            // Release nunca usa o emulador, independente da propriedade
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
            buildConfigField("String", "FIREBASE_EMULATOR_HOST", "\"\"")
            isMinifyEnabled = true  // "minificação": reduzir o tamanho do código, resultando em um arquivo final mais compacto, para melhorar o desempenho do aplicativo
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true // gera ifsp.project.welnessmind.BuildConfig (desligado por padrão no AGP 8)
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.firestore)
    // Authentication
    implementation(libs.play.services.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    // Navigation Compose
    implementation(libs.androidx.navigation.compose)
    // Dagger / Hilt -> Injeção de Dependência
    implementation(libs.hilt.android.v2511)
    kapt(libs.hilt.android.compiler.v2511)
    implementation(libs.androidx.hilt.navigation.compose)

    // Default Libs
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation("androidx.multidex:multidex:2.0.1")
    debugImplementation("com.google.firebase:firebase-auth:22.3.1")
    debugImplementation("com.google.firebase:firebase-firestore:24.10.1")
}

kapt {
    correctErrorTypes = true
}

