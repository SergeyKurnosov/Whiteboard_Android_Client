plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.whiteboard_android_client"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.whiteboard_android_client"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("com.microsoft.signalr:signalr:10.0.14")
    implementation("org.slf4j:slf4j-jdk14:1.7.25")
    implementation("com.jaredrummler:colorpicker:1.1.0")

    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}