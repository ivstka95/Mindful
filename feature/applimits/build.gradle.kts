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
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.compose.material.icons.core)

    testImplementation(projects.core.testing)
}
