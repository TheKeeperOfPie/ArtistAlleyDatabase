plugins {
    id("library-compose")
    id("library-desktop")
    id("library-inject")
    id("library-kotlin")
    id("library-web")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.jetBrainsAndroidX.navigation3.ui)

            implementation(libs.jetBrainsAndroidX.navigationevent.compose)
            implementation(libs.jetBrainsCompose.components.resources)
            implementation(libs.jetBrainsCompose.foundation)
            implementation(libs.jetBrainsCompose.material3)
            implementation(libs.jetBrainsCompose.material3.adaptive.navigation.suite)
            implementation(libs.jetBrainsCompose.runtime)
            implementation(libs.jetBrainsCompose.ui)
            implementation(libs.jetBrainsCompose.ui.tooling.preview)

            implementation(libs.coil3.coil.compose)
            implementation(libs.concurrent.priority.queue)
            implementation(libs.filekit.coil)
            implementation(libs.filekit.dialogs.compose)
            implementation(libs.fuzzykot)
            implementation(libs.human.readable)
            implementation(libs.jetBrainsAndroidX.lifecycle.viewmodel.navigation3)
            implementation(libs.jetBrainsCompose.material3.windowSizeClass)
            implementation(libs.kermit)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.serialization.json.io)
            implementation(libs.ksoup)
            implementation(libs.ktor.client.websockets)
            implementation(libs.material.kolor)
            implementation(libs.stately.concurrent.collections)

            implementation(projects.modules.alley)
            implementation(projects.modules.icons)
            implementation(projects.modules.utils)
            implementation(projects.modules.utilsBuildConfig)
            implementation(projects.modules.utilsCompose)
            implementation(projects.modules.utilsInject)
            implementation(projects.modules.utilsNetwork)
            implementation(projects.modules.utilsScrollbars)
        }
    }
}

compose {
    resources {
        publicResClass = true
    }
}
