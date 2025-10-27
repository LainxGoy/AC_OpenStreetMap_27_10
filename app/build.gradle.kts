plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.openstreetmap"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.openstreetmap"
        minSdk = 24
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // AndroidX / UI (usa el catálogo para evitar duplicados)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // OpenStreetMap
    implementation("org.osmdroid:osmdroid-android:6.1.18")

    // Google Location
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Retrofit + Gson + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Si 'libs.compilercommon' te genera conflictos, coméntalo o excluye Guava ahí:
    // implementation(libs.compilercommon) {
    //     exclude(group = "com.google.guava")
    // }
}
