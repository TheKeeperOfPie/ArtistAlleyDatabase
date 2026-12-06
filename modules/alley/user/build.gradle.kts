plugins {
    id("library-android")
    id("library-compose")
    id("library-desktop")
    id("library-inject")
    id("library-web")
    id("app.cash.sqldelight")
}

kotlin {
    sourceSets {
        val jvmMain = create("jvmMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.whyoleg.cryptography.core)
                implementation(libs.whyoleg.cryptography.provider.optimal)
            }
        }
        commonMain.dependencies {
            api(projects.modules.alley.data)
            implementation(libs.sqldelight.coroutines.extensions)
            implementation(libs.kotlinx.io.core)
            implementation(libs.ktor.client.core)
            implementation(projects.modules.utils)
            implementation(projects.modules.utilsCompose)
            implementation(projects.modules.utilsScrollbars)
        }
        androidMain{
            dependsOn(jvmMain)
            dependencies {
                implementation(libs.androidx.sqlite)
                implementation(libs.androidx.sqlite.bundled)
                implementation(libs.sqldelight.androidx.driver)
            }
        }
        getByName("desktopMain"){
            dependsOn(jvmMain)
            dependencies {
                implementation(libs.sqldelight.sqlite.driver)
            }
        }
        jsMain.dependencies {
            implementation(libs.sqldelight.web.worker.driver.js)
        }
        wasmJsMain.dependencies {
            implementation(libs.sqldelight.web.worker.driver.wasm.js)
        }
        webMain.dependencies {
            implementation(libs.kotlin.browser)
            implementation(libs.kotlin.js)
            npm("@sqlite.org/sqlite-wasm", "3.49.1-build2")
        }
    }
}

sqldelight {
    databases {
        create("AlleySqlDatabase") {
            packageName.set("com.thekeeperofpie.artistalleydatabase.alley.user")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.2.1")
            generateAsync = true

            // :modules:alley:user:generateCommonMainAlleySqlDatabaseSchema
            schemaOutputDirectory =
                project.layout.projectDirectory.dir("src/commonMain/sqldelight/databases")
            verifyMigrations = true
        }
    }
}

compose.resources {
    publicResClass = true
}
