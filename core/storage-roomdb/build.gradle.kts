import com.nisrulz.example.spacexapi.info.ApplicationInfo

plugins {
    alias(libs.plugins.spacexapi.android.library)
    alias(libs.plugins.spacexapi.android.lib.hilt)

    alias(libs.plugins.spacexapi.android.testing)
    alias(libs.plugins.spacexapi.android.jacoco)
}

android {
    namespace = "${ApplicationInfo.BASE_NAMESPACE}.storage.roomdb"
}

dependencies {
    // Shared storage interface
    api(projects.core.storage)

    // Room
    api(libs.bundles.room)
    ksp(libs.room.compiler)
    implementation(libs.kotlinx.serialization.json)
}
