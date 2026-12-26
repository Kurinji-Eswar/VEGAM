buildscript {
    repositories { google(); mavenCentral(); maven(url = "https://maven.mappls.com/repository/mappls/") }
    if (!gradle.startParameter.projectProperties.containsKey("vegamOfflineOnly")) {
        dependencies { classpath("com.mappls.services:mappls-services:1.0.0") }
    }
}
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.jvm") version "1.9.24" apply false
}
