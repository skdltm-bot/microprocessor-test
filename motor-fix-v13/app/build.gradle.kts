
import java.util.Properties

plugins {
    id("com.android.application")
}

// Project-local signing choice: do not replace the user's global debug keystore.
val rescueLocalProperties = Properties().apply {
    val local = rootProject.file("local.properties")
    if (local.exists()) local.reader(Charsets.UTF_8).use { load(it) }
}

android {
    namespace = "com.example.famous_camera"
    compileSdk = 33
    ndkVersion = "25.1.8937393"

    defaultConfig {
        // Keep the earlier Step4 app installed on the board; use a separate id for the merged build.
        applicationId = "com.example.monster_game"
        minSdk = 19
        targetSdk = 33
        versionCode = 103
        versionName = "1.3.1-motor20ms"

        multiDexEnabled = true

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        getByName("debug") {
            rescueLocalProperties.getProperty("rescue.debug.keystore")?.let { sharedKey ->
                storeFile = file(sharedKey)
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = false
            enableV4Signing = false
        }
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.multidex:multidex:2.0.1")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
