// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.onboarding

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.fsck.k9.mail.server.ServerSettingsValidationResult
import kotlin.test.Test

class OnboardingUiStateTest {
    @Test
    fun `email addresses are checked loosely`() {
        assertThat(isPlausibleEmail("user@example.com")).isTrue()
        assertThat(isPlausibleEmail(" user@mail.example.org ")).isTrue()
        assertThat(isPlausibleEmail("user@example")).isFalse()
        assertThat(isPlausibleEmail("user example@x.com")).isFalse()
    }

    @Test
    fun `continue needs the current step's field`() {
        assertThat(OnboardingUiState(step = OnboardingStep.EMAIL).canContinue).isFalse()
        assertThat(OnboardingUiState(step = OnboardingStep.EMAIL, email = "a@b.c").canContinue).isTrue()
        assertThat(OnboardingUiState(step = OnboardingStep.PASSWORD, isBusy = true, password = "x").canContinue)
            .isFalse()
    }

    @Test
    fun `back walks the steps in reverse and stops at the welcome`() {
        assertThat(OnboardingStep.NAME.previous()).isEqualTo(OnboardingStep.PASSWORD)
        assertThat(OnboardingStep.EMAIL.previous()).isEqualTo(OnboardingStep.WELCOME)
        assertThat(OnboardingStep.WELCOME.previous()).isNull()
    }

    @Test
    fun `validation results map to what the user is told`() {
        assertThat(ServerSettingsValidationResult.Success.toOnboardingError()).isNull()
        assertThat(ServerSettingsValidationResult.AuthenticationError("no").toOnboardingError())
            .isEqualTo(OnboardingError.Authentication)
        assertThat(ServerSettingsValidationResult.ServerError("busy").toOnboardingError())
            .isEqualTo(OnboardingError.Server("busy"))
        assertThat(ServerSettingsValidationResult.ServerError(null).toOnboardingError())
            .isEqualTo(OnboardingError.Unknown)
    }
}
