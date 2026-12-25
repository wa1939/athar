plugins {
    alias(libs.plugins.athar.android.library)
    alias(libs.plugins.athar.android.compose)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.athar.core.designsystem"
}

dependencies {
    api(project(":core:common"))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.kotlinx.collections.immutable)

    // Headless Compose snapshots of the design system (AurumSnapshotTest) — `./gradlew :core:design-system:recordPaparazziDebug`
    testImplementation(libs.paparazzi.test)
    testImplementation(libs.junit4)
    // Paparazzi's rule is JUnit 4; this module's tests run on the JUnit 5 platform.
    testRuntimeOnly(libs.junit.vintage.engine)
}
