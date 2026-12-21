pluginManagement {
    includeBuild("../..")

    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("com.freeletics.gradle.settings").version("0.43.0")
}

rootProject.name = "simple-sample"

// TODO replace with `freeletics { includeKhonshu("../..") }` once the plugin no longer substitutes state-machine
includeBuild("../..") {
    dependencySubstitution {
        substitute(module("com.freeletics.khonshu:text-resource")).using(project(":text-resource"))
        substitute(module("com.freeletics.khonshu:navigation")).using(project(":navigation"))
        substitute(module("com.freeletics.khonshu:navigation-testing")).using(project(":navigation-testing"))
        substitute(module("com.freeletics.khonshu:codegen-runtime")).using(project(":codegen"))
        substitute(module("com.freeletics.khonshu:codegen-compiler")).using(project(":codegen-compiler"))
    }
}
