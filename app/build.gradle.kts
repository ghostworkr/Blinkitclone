import com.android.build.api.dsl.ViewBinding

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
}

val razorpayKeyId = providers.gradleProperty("RAZORPAY_KEY_ID")
    .orElse(providers.environmentVariable("RAZORPAY_KEY_ID"))
    .getOrElse("")

android {
    namespace = "com.sachin.blinkitclone"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sachin.blinkitclone"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.1.0"
        buildConfigField("String", "RAZORPAY_KEY_ID", "\"$razorpayKeyId\"")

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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

// Firebase is enabled only when the project owner supplies the matching config file.

dependencies {
    // Legacy Firebase/payment source files remain compileable, but these APIs are not packaged or initialized by the offline demo.
    compileOnly(platform("com.google.firebase:firebase-bom:32.7.0"))
    compileOnly(libs.firebase.database)
    compileOnly("com.google.firebase:firebase-analytics")
    compileOnly("com.google.firebase:firebase-auth-ktx")
    compileOnly("com.google.firebase:firebase-storage-ktx")
    compileOnly("com.google.firebase:firebase-database-ktx")
    compileOnly("com.google.firebase:firebase-messaging-ktx:23.4.0")
    compileOnly("com.razorpay:checkout:1.6.40")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.intuit.sdp:sdp-android:1.1.0")
    implementation("com.intuit.ssp:ssp-android:1.1.0")
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.6")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    implementation("androidx.lifecycle:lifecycle-common-java8:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("com.google.android.gms:play-services-auth-api-phone:18.0.1")
    implementation ("com.google.android.gms:play-services-auth:20.7.0")
    //image slider
    implementation("com.github.denzcoskun:ImageSlideshow:0.1.2")
    //shimmer effect
    implementation("com.facebook.shimmer:shimmer:0.5.0@aar")
    //room database
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    annotationProcessor("androidx.room:room-compiler:$room_version")
    // To use Kotlin annotation processing tool (kapt)
    kapt("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.15.0")
    //retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    //razorpay
}