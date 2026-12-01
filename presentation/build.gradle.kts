import com.nisrulz.example.spacexapi.info.ApplicationInfo

plugins {
    alias(libs.plugins.spacexapi.android.library)
    alias(libs.plugins.spacexapi.android.lib.hilt)

    alias(libs.plugins.spacexapi.android.testing)
    alias(libs.plugins.spacexapi.android.jacoco)

    alias(libs.plugins.spacexapi.android.compose)
    alias(libs.plugins.kotlin.serialization)
}
android {
    namespace = "${ApplicationInfo.BASE_NAMESPACE}.presentation"
}

dependencies {
    // Module Dependency
    implementation(projects.core.common)
    implementation(projects.domain)

    // Material
    implementation(libs.bundles.material)
    implementation(libs.material3.adaptive.navigation.suite)

    // Kotlin Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Coil
    api(libs.bundles.coil)

    // Kotlin Extensions
    implementation(libs.bundles.lifecycle)
    implementation(libs.bundles.core)
    implementation(libs.bundles.ktx)
    implementation(libs.paging.compose)
    implementation(libs.paging.runtime)

    // Navigation 3
    implementation(libs.bundles.navigation3)
    implementation(libs.kotlinx.serialization.json)
}
