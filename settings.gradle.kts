@file:Suppress("UnstableApiUsage")

buildCache {
    local {
        directory = File(rootDir, "build-cache")
    }
}

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

gradle.beforeProject {
    buildscript {
        configurations.all {
            resolutionStrategy.dependencySubstitution {
                // Fix sync error where embedded Kotlin forces 13.0
                substitute(module("org.jetbrains:annotations"))
                    .using(module("org.jetbrains:annotations:23.0.0"))
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        maven("https://jitpack.io/")
        maven("https://oss.sonatype.org/content/repositories/snapshots")
        maven("https://s01.oss.sonatype.org/content/repositories/snapshots")

        // https://youtrack.jetbrains.com/issue/KT-68533/Kotlin-2.0-WasmJs-error-when-using-RepositoriesMode.FAILONPROJECTREPOS#focus=Comments-27-10172670.0-0
        mavenCentral {
            content {
                excludeGroup("com.yarnpkg")
                excludeGroup("com.github.webassembly")
                excludeGroup("org.nodejs")
            }
        }
        google {
            content {
                excludeGroup("com.yarnpkg")
                excludeGroup("com.github.webassembly")
                excludeGroup("org.nodejs")
            }
        }
        exclusiveContent {
            forRepository {
                ivy("https://nodejs.org/dist/") {
                    name = "Node Distributions at $url"
                    patternLayout { artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]") }
                    metadataSources { artifact() }
                    content { includeModule("org.nodejs", "node") }
                }
            }
            filter { includeGroup("org.nodejs") }
        }
        exclusiveContent {
            forRepository {
                ivy("https://github.com/yarnpkg/yarn/releases/download") {
                    name = "Yarn Distributions at $url"
                    patternLayout { artifact("v[revision]/[artifact](-v[revision]).[ext]") }
                    metadataSources { artifact() }
                    content { includeModule("com.yarnpkg", "yarn") }
                }
            }
            filter { includeGroup("com.yarnpkg") }
        }
        exclusiveContent {
            forRepository {
                ivy("https://github.com/WebAssembly/binaryen/releases/download") {
                    name = "Binaryen Distributions at $url"
                    patternLayout { artifact("version_[revision]/[module]-version_[revision]-[classifier].[ext]") }
                    metadataSources { artifact() }
                    content { includeModule("com.github.webassembly", "binaryen") }
                }
            }
            filter { includeGroup("com.github.webassembly") }
        }

        flatDir { dirs = setOf(rootProject.projectDir.resolve("/libs")) }
    }
}

plugins {
    id("com.autonomousapps.build-health").version("3.16.1")
    id("com.android.application").version("9.5.3").apply(false)
    id("org.jetbrains.kotlin.android").version("2.5.0").apply(false)
    id("org.jetbrains.kotlin.jvm").version("2.5.0").apply(false)
    id("com.apollographql.apollo.external").version("4.4.3").apply(false)
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "ArtistAlleyDatabase"
includeBuild("build-logic")
includeBuild("shared")
include(
    ":alley-desktop",
    ":alley-web",
    ":modules:alley",
    ":modules:alley:backend:data",
    ":modules:alley:data",
    ":modules:alley:database",
    ":modules:alley:edit",
    ":modules:alley:form",
    ":modules:alley:form:data",
    ":modules:alley:models",
    ":modules:alley:service-worker",
    ":modules:alley:sqldelight-worker",
    ":modules:alley:sync",
    ":modules:alley:user",
    ":modules:alley-discord",
    ":modules:alley-durableobject",
    ":modules:alley-edit",
    ":modules:alley-form",
    ":modules:alley-forum",
    ":modules:alley-functions",
    ":modules:alley-functions:middleware",
    ":modules:anilist:data",
    ":modules:apollo",
    ":modules:apollo:utils",
    ":modules:cloudflare",
    ":modules:discord",
    ":modules:entry",
    ":modules:icons",
    ":modules:image",
    ":modules:markdown",
    ":modules:settings:ui",
    ":modules:test-utils",
    ":modules:test-utils-compose",
    ":modules:utils",
    ":modules:utils-app-state",
    ":modules:utils-build-config",
    ":modules:utils-compose",
    ":modules:utils-inject",
    ":modules:utils-network",
    ":modules:utils-preview",
    ":modules:utils-roborazzi",
    ":modules:utils-scrollbars",
    ":modules:utils-theme",
)
