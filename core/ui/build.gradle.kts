plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.libraryMultiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.detekt)
}

kotlin {
    jvmToolchain(25)

    android {
        namespace = "com.imashnake.animite.core.ui"
        androidResources.enable = true
        withHostTest {  }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.compose)
            implementation(libs.compose.animation.graphics)
            implementation(libs.compose.material.icons.core)
            implementation(libs.compose.ui.toolingPreview)
            implementation(libs.compose.components.resources)
            implementation(libs.reorderable)

            // Coil
            implementation(libs.bundles.coil)
            implementation(libs.saket.telephoto.zoomableImage)

            // Kotlin
            implementation(libs.kotlinx.collectionsImmutable)
            implementation(libs.kotlinx.datetime)

            implementation(libs.materialKolor)
        }
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("$rootDir/config/detekt/detekt.yml")
    basePath = rootDir.absolutePath
}
