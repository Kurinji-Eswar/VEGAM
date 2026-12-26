plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.kapt")
}
android {
 namespace = "com.vegam"
 compileSdk = 35
 defaultConfig { testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"; applicationId = "in.vegam.demo"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.2" }
 flavorDimensions += "mode"
 productFlavors {
  create("offlineDemo") { dimension = "mode"; applicationIdSuffix = ""; versionNameSuffix = "-offline" }
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")
 bundle { language { enableSplit = false } } // All language resources must be available offline.
 buildFeatures { compose = true }
 composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}
dependencies {
 implementation(project(":core"))
 implementation("androidx.room:room-runtime:2.6.1")
 implementation("androidx.room:room-ktx:2.6.1")
 kapt("androidx.room:room-compiler:2.6.1")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
 implementation(platform("androidx.compose:compose-bom:2024.06.00"))
 implementation("androidx.activity:activity-compose:1.9.0")
 implementation("androidx.compose.material3:material3")
 androidTestImplementation("androidx.room:room-testing:2.6.1")
 androidTestImplementation("androidx.test:runner:1.6.1")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 androidTestImplementation("androidx.test:core:1.6.1")
 testImplementation("junit:junit:4.13.2")
}

kapt { arguments { arg("room.schemaLocation", "$projectDir/schemas") } }
