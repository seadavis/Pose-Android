plugins {
   id("com.android.library")
}

android {
    namespace = "com.sdavis.androidposengine"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 34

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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}


dependencies {
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.appcompat)
    implementation(libs.camera.core)
    implementation(libs.camera.lifecycle)
    implementation(libs.material)
    implementation(libs.pose.detection)
    implementation(libs.pose.detection.common)
    implementation(libs.vision.common)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

}