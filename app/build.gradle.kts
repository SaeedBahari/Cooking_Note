import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id("kotlin-parcelize")
}

android {
    namespace = libs.versions.namespace.get()+".app"
    compileSdk {
        version = release(libs.versions.compileSDK.get().toInt())
    }

    defaultConfig {
        applicationId = libs.versions.namespace.get()
        minSdk = libs.versions.minSDK.get().toInt()
        targetSdk = libs.versions.targetSDK.get().toInt()
        versionCode = 1
        versionName = "1.0"
        multiDexEnabled = true
        vectorDrawables {
            useSupportLibrary = true
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled =true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin{
        compilerOptions {
            optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
            listOf("-XXLanguage:+PropertyParamAnnotationDefaultTargetMode")
            jvmTarget = JvmTarget.JVM_17
        }
        composeOptions {
            kotlinCompilerExtensionVersion = libs.versions.kotlinCompilerExtensionVersion.get()
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    configurations.all {
        resolutionStrategy {
            force(libs.androidx.activity.compose)
        }
    }
    packaging {
        resources{
            excludes.add("META-INF/versions/9/OSGI-INF/MANIFEST.MF")}
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.bundles.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.bundles.androidx.lifecycle)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.dataStore.core)
    implementation(libs.androidx.dataStore.preferences)
    implementation(libs.protobuf.kotlin.lite)
    implementation(libs.rxbus){//.get().let { it.module.toString()+":"+it.versionConstraint.requiredVersion }) {
        exclude(libs.timber.get().module.group, libs.timber.get().module.name)
    }
    implementation(libs.timber)
    implementation(libs.persian.date)
    coreLibraryDesugaring(libs.desugar)
//    implementation(libs.multidex)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)




//    testImplementation(libs.junit)
//    androidTestImplementation(libs.androidx.junit)
//    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(platform(libs.androidx.compose.bom))
//    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
//    debugImplementation(libs.androidx.compose.ui.tooling)
//    debugImplementation(libs.androidx.compose.ui.test.manifest)
}