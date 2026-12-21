plugins {
    id("com.freeletics.gradle.multiplatform")
}

freeletics {
    optIn(
        "com.freeletics.khonshu.navigation.internal.InternalNavigationCodegenApi",
        "com.freeletics.khonshu.codegen.internal.InternalCodegenApi",
    )

    useCompose()
    enableOssPublishing()

    multiplatform {
        addJvmTarget()
        addAndroidTarget()
        addIosTargets()
    }
}

@OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class)
kotlin {
    abiValidation {
        filters {
            exclude {
                annotatedWith.addAll(
                    "com.freeletics.khonshu.codegen.internal.InternalCodegenApi",
                )
            }
        }
    }
}

dependencies {
    "commonMainApi"(projects.navigation)
    "commonMainApi"(libs.androidx.compose.runtime)
    "commonMainApi"(libs.jetbrains.compose.ui)
    "commonMainApi"(libs.metro)
    "commonMainApi"(libs.androidx.viewmodel)
    "commonMainApi"(libs.androidx.viewmodel.savedstate)

    "androidMainImplementation"(libs.androidx.compose.ui)

    "jvmMainApi"(projects.navigation)
}
