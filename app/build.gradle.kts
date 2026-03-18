plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.ledsleo.myapplication"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ledsleo.myapplication"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildToolsVersion = "34.0.0"
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.common)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation (libs.firebase.auth)
    implementation (libs.firebase.firestore)
    implementation (libs.journeyapps.zxing.android.embedded)

    implementation ("androidx.recyclerview:recyclerview:1.3.2")

    implementation (libs.core) // Para leitura de QRCode
    implementation (libs.journeyapps.zxing.android.embedded) // Scanner QRCode

    implementation ("com.google.mlkit:barcode-scanning:17.3.0")


}
