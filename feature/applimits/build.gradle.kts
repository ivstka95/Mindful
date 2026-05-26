plugins {
    alias(libs.plugins.mindful.android.feature)
    alias(libs.plugins.mindful.android.library.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ivan.karpiuk.mindful.applimits"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.designsystem)

    testImplementation(projects.core.testing)
}
