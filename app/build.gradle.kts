plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.testdoubles"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.testdoubles"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    // Lifecycle e ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // ========================================
    // TESTES UNITÁRIOS (JVM)
    // ========================================
    
    // JUnit
    implementation("junit:junit:4.13.2")
    implementation("org.jetbrains.kotlin:kotlin-test:1.9.20")
    
    // Mockito-Kotlin
    implementation("org.mockito.kotlin:mockito-kotlin:5.1.0")
    implementation("org.mockito:mockito-core:5.1.0")
    implementation("org.mockito:mockito-inline:5.1.0") // Para mockar classes final

    
    // Coroutines Testing
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    
    // Architecture Components Testing
    implementation("androidx.arch.core:core-testing:2.2.0") // InstantTaskExecutorRule
    
    // ========================================
    // TESTES INSTRUMENTADOS (Android)
    // ========================================
    
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
