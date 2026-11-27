// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.onboarding

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureOnboardingModule = module {
    viewModel {
        OnboardingViewModel(
            getAutoDiscovery = get(),
            validateServerSettings = get(),
            createAccount = get(),
        )
    }
}
