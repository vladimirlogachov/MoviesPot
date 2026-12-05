plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.mokkery)
    alias(libs.plugins.detekt)
}

detekt {
    source.setFrom(
        "src/commonMain/kotlin",
        "src/commonTest/kotlin",
    )
}

kotlin {
    explicitApi()
    applyDefaultHierarchyTemplate()
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    wasmJs {
        browser()
    }
    android {
        namespace = "com.vlohachov.shared.domain"
        compileSdk {
            version = release(version = libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = 1
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        withJava()
        withHostTestBuilder {}
            .configure {}
    }
    jvm("desktop")

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { target ->
        target.binaries.framework {
            baseName = "shared-domain"
            freeCompilerArgs += listOf("-Xbinary=bundleId=com.vlohachov.moviespot.shared.domain")
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlin.corutiens.core)
        }
        commonTest.dependencies {
            implementation(libs.bundles.test)
        }
    }
}
