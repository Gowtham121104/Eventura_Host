plugins {
    id("com.android.application") version "8.3.2" apply false
    id("com.android.library") version "8.3.2" apply false

    // use Kotlin 1.9.23 so it matches the Compose compiler requirements
    id("org.jetbrains.kotlin.android") version "1.9.23" apply false
    id("org.jetbrains.kotlin.kapt") version "1.9.23" apply false

    id("com.google.dagger.hilt.android") version "2.47" apply false
}



buildscript {
    repositories {
        google()
        mavenCentral()
    }
}
