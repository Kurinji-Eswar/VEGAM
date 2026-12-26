plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
apply(plugin = "com.mappls.services.android")
android {
 namespace = "com.vegam.pilot"
 compileSdk = 35
 defaultConfig { applicationId = "in.vegam.demo.pilot"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.2-pilot" }
 buildFeatures { compose = true }
 composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation(project(":core"))
 implementation(platform("com.mappls.sdk:mappls-bom:2.0.0"))
 implementation("com.mappls.sdk:mappls-android-sdk")
 implementation("com.mappls.services:mappls-services:1.0.0")
 implementation(platform("androidx.compose:compose-bom:2024.06.00"))
 implementation("androidx.activity:activity-compose:1.9.0")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.core:core-ktx:1.13.1")
}
