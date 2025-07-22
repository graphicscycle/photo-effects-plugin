//import com.android.build.api.dsl.Packaging

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.photoandvideoeditor"
    compileSdk = 36
    ndkVersion = "27.2.12479018"

    defaultConfig {
        applicationId = "com.photoandvideoeditor"
        minSdk = 24
        targetSdk = 36
        versionCode = 23
        versionName = "1.0.15"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        multiDexEnabled = true

//        useLibrary("org.apache.http.legacy")
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("x86", "armeabi-v7a", "arm64-v8a", "x86_64", "armeabi", "mips", "mips64")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    /* configurations {
         configureEach {
             exclude("androidx.lifecycle", "lifecycle-viewmodel-ktx")
             exclude("com.android.support", "support-v4")
         }
     }*/
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        jvmToolchain(17)
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    buildFeatures {
        buildConfig = true
    }

    packagingOptions {
        jniLibs {
            useLegacyPackaging = true
//            excludes += ['lib/arm64-v8a/libcardioDecider.so', 'lib/arm64-v8a/libcardioRecognizer.so', 'lib/arm64-v8a/libcardioRecognizer_tegra2.so', 'lib/arm64-v8a/libopencv_core.so', 'lib/arm64-v8a/libopencv_imgproc.so', 'lib/armeabi/libcardioDecider.so', 'lib/armeabi-v7a/libcardioDecider.so', 'lib/armeabi-v7a/libcardioRecognizer.so', 'lib/armeabi-v7a/libcardioRecognizer_tegra2.so', 'lib/armeabi-v7a/libopencv_core.so', 'lib/armeabi-v7a/libopencv_imgproc.so', 'lib/mips/libcardioDecider.so', 'lib/x86/libcardioDecider.so', 'lib/x86/libcardioRecognizer.so', 'lib/x86/libcardioRecognizer_tegra2.so', 'lib/x86/libopencv_core.so', 'lib/x86/libopencv_imgproc.so', 'lib/x86_64/libcardioDecider.so', 'lib/x86_64/libcardioRecognizer.so', 'lib/x86_64/libcardioRecognizer_tegra2.so', 'lib/x86_64/libopencv_core.so', 'lib/x86_64/libopencv_imgproc.so']
        }
        resources {
//            excludes += ['AndroidManifest.xml']
        }
//        exclude "META-INF/services/org.xmlpull.v1.XmlPullParserFactory"
    }

//    fun Packaging.() {
//        dex {
//            // Force 16KB alignment for better performance
//            // alignment = 16
//        }
//    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    //Firebase & ads
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)
    implementation(libs.firebase.config.ktx)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.database)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.ads)

    //google
    implementation(libs.review)
    implementation(libs.play.services.ads)

    implementation(libs.androidx.palette)
    implementation(libs.androidx.exifinterface)

    // animation
    implementation(libs.androidx.vectordrawable.animated)
    //
    implementation(libs.androidx.multidex)
    //work_manager
    implementation(libs.androidx.work.runtime)
    //viewpager
    implementation(libs.androidx.viewpager2)

    implementation(libs.androidx.interpolator)

    implementation(libs.material.ripple)
    implementation(libs.gpuimage.plus)

    //permission
    implementation(libs.dexter)
    //glide
    implementation(libs.glide)
    annotationProcessor(libs.compiler)
    implementation(libs.picasso)
    //exoplayer
    implementation(libs.exoplayer)
//    implementation(libs.exoplayer.core)
//    implementation(libs.exoplayer.dash)
    implementation(libs.exoplayer.ui)

    //lottie animation
    implementation(libs.lottie)
    //image views
//    implementation(libs.circleview)
    implementation(libs.circleimageview)
    implementation(libs.android.shape.imageview)
    implementation(libs.roundedimageview)
    //keyboard height
    implementation(libs.keyboardheightprovider)
    implementation(libs.tensorflow.android)

    // Billing V3
    implementation(libs.billing)
    implementation(libs.library)

    //Shared Preference Alt
    implementation(libs.androidx.preference.ktx)

    //https & retrofit
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    //FFMPEG video maker
    implementation(files("libs/ffmpeg-kit-full-gpl-6.0-2.LTS.aar"))
    implementation(files("libs/smart-exception-common-0.2.1.jar"))
    implementation(files("libs/smart-exception-java-0.2.1.jar"))
    implementation(files("libs/commons-io-2.4.jar"))

    implementation(libs.android.image.slider)//updated

//    implementation project(":imageeditlibrary")
    implementation(project(":simplecropview"))

    implementation(libs.sdp.android)
    implementation(libs.ssp.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}