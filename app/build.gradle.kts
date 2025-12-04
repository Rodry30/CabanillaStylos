plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.services)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.navigation.safeargs.kotlin)
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
    id("kotlin-parcelize")

}

android {
    namespace = "com.cabanillastylos.ecommerce"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.cabanillastylos.ecommerce"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // ====== ACTIVITY & FRAGMENT (YA EN LA BASE) ======
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // ====== NAVIGATION (YA EN LA BASE) ======
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

    // ====== VIEWMODELS (YA EN LA BASE) ======
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")

    // ====== FIREBASE (YA EN LA BASE) ======
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    // ====== DEPENDENCY INJECTION (YA EN LA BASE) ======
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-android-compiler:2.51.1")

    // ====== ROOM DATABASE (YA EN LA BASE) ======
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // ====== NETWORKING (YA EN LA BASE) ======
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // ====== IMAGE LOADING (YA EN LA BASE + MEJORAS) ======
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.github.bumptech.glide:okhttp3-integration:4.16.0")
    implementation("jp.wasabeef:glide-transformations:4.3.0") // ← NUEVO

    // ====== UI COMPONENTS (YA EN LA BASE + MEJORAS) ======
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.0.0")  // ← NUEVO
    implementation("androidx.cardview:cardview:1.0.0")      // ← NUEVO
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0") // ← NUEVO


    // ====== ANIMATIONS (OPCIONAL) ======
    implementation("com.airbnb.android:lottie:6.1.0")      // ← NUEVO

    // ====== PAGINACIÓN (OPCIONAL AVANZADO) ======
    implementation("androidx.paging:paging-runtime-ktx:3.2.1") // ← NUEVO

    // ====== COROUTINES (YA EN LA BASE) ======
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // ====== TESTING (YA EN LA BASE) ======
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")


}