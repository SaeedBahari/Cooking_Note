import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import com.google.protobuf.gradle.GenerateProtoTask

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.protobuf)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
}

android {
    namespace = libs.versions.namespace.get()+".core"
    compileSdk {
        version = release(libs.versions.compileSDK.get().toInt())
    }

    defaultConfig {
        minSdk = libs.versions.minSDK.get().toInt()
        multiDexEnabled = true
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin{
        compilerOptions {
            optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
            listOf("-XXLanguage:+PropertyParamAnnotationDefaultTargetMode")
            jvmTarget = JvmTarget.JVM_11
        }
        composeOptions {
            kotlinCompilerExtensionVersion = libs.versions.kotlinCompilerExtensionVersion.get()
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

protobuf {
    protoc {
        artifact = libs.protobuf.protoc.get().toString()
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                register("java") {
                    option("lite")
                }
                register("kotlin") {
                    option("lite")
                }
            }
        }
    }
}
androidComponents {
    onVariants(selector().all()) { variant ->
        afterEvaluate {
            val protoTask =
                project.tasks.getByName("generate" + variant.name.replaceFirstChar { it.uppercaseChar() } + "Proto")

            project.tasks.getByName("ksp" + variant.name.replaceFirstChar { it.uppercaseChar() } + "Kotlin") {
                dependsOn(protoTask)
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    implementation(libs.androidx.compose.material.iconsExtended)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.activity.compose)
//    implementation(libs.androidx.activity)
    implementation(libs.androidx.hilt.navigation.compose)
    {
        exclude(group = "androidx.activity", module = "activity-compose")
    }
    implementation(libs.androidx.navigation.compose)
    implementation(libs.bundles.androidx.lifecycle)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)

    implementation(libs.rxbus) {//.get().let { it.module.toString()+":"+it.versionConstraint.requiredVersion }) {
        exclude(libs.timber.get().module.group, libs.timber.get().module.name)
    }
    implementation(libs.timber)
    implementation(libs.bundles.coil.v3)
    implementation(libs.androidx.dataStore.core)
    implementation(libs.androidx.dataStore.preferences)
    implementation(libs.protobuf.kotlin.lite)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.datetime)
    implementation(libs.dots.loading)
    implementation(libs.persian.date)
    coreLibraryDesugaring(libs.desugar)
//    implementation(libs.multidex)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.wheel.picker)




//    testImplementation(libs.junit)
//    androidTestImplementation(libs.androidx.junit)
//    androidTestImplementation(libs.androidx.espresso.core)
}