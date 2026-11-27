// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

plugins {
    id(ThunderbirdPlugins.Library.androidCompose)
}

android {
    namespace = "org.prauga.mail.feature.onboarding"
    resourcePrefix = "onboarding_"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        minSdk = 27
    }
}

dependencies {
    implementation(projects.feature.account.common)
    implementation(projects.feature.account.api)
    implementation(projects.feature.account.setup)
    implementation(projects.feature.account.server.validation)
    implementation(projects.feature.autodiscovery.api)
    implementation(projects.mail.common)

    implementation(libs.pvot.design.system)
    implementation(libs.pvot.core.ui)
}

codeCoverage {
    branchCoverage = 0
    lineCoverage = 0
}
