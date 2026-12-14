plugins {
    id("library-android")
    id("library-compose")
    id("library-desktop")
    id("library-web")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.composeunstyled.scrollbars)
            implementation(libs.jetBrainsCompose.material3.adaptive)
            implementation(libs.jetBrainsCompose.material3.windowSizeClass)
            implementation(projects.modules.icons)
        }
    }
}
