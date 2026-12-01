import com.nisrulz.example.spacexapi.info.ApplicationInfo

plugins {
    alias(libs.plugins.spacexapi.android.library)
    alias(libs.plugins.spacexapi.android.lib.hilt)
    alias(libs.plugins.spacexapi.android.testing)
}

android {
    namespace = "${ApplicationInfo.BASE_NAMESPACE}.data"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "API_BASE_URL",
            "\"${project.findProperty("API_BASE_URL") ?: "https://localhost:8443/"}\"")
    }

    sourceSets {
        named("test") {
            resources.directories.add("src/test/resources")
        }
    }
}

dependencies {
    // Module Dependency
    api(projects.domain)
    implementation(projects.core.network)
    implementation(projects.core.storage)
    implementation(projects.core.common)

    // Lifecycle
    implementation(libs.lifecycle.viewmodel.ktx)

    // Paging
    implementation(libs.paging.runtime)
}
