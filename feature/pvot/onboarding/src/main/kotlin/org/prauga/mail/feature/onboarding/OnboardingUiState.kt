// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.onboarding

import net.thunderbird.feature.account.AccountId

enum class OnboardingStep {
    WELCOME,
    EMAIL,
    PASSWORD,
    NAME,
}

sealed interface OnboardingError {
    data object InvalidEmail : OnboardingError
    data object SettingsNotFound : OnboardingError
    data object Network : OnboardingError
    data object Authentication : OnboardingError
    data object Certificate : OnboardingError
    data class Server(val message: String) : OnboardingError
    data object Unknown : OnboardingError
}

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val incomingHost: String? = null,
    val outgoingHost: String? = null,
    val isBusy: Boolean = false,
    val error: OnboardingError? = null,
) {
    val canContinue: Boolean
        get() = !isBusy && when (step) {
            OnboardingStep.WELCOME -> true
            OnboardingStep.EMAIL -> email.isNotBlank()
            OnboardingStep.PASSWORD -> password.isNotEmpty()
            OnboardingStep.NAME -> name.isNotBlank()
        }
}

sealed interface OnboardingEvent {
    data class ChangeEmail(val text: String) : OnboardingEvent
    data class ChangePassword(val text: String) : OnboardingEvent
    data class ChangeName(val text: String) : OnboardingEvent
    data object Next : OnboardingEvent
    data object Back : OnboardingEvent
}

sealed interface OnboardingEffect {
    data class Finished(val accountId: AccountId) : OnboardingEffect
}

private val plausibleEmail = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")

internal fun isPlausibleEmail(text: String): Boolean = plausibleEmail.matches(text.trim())

internal fun OnboardingStep.previous(): OnboardingStep? = when (this) {
    OnboardingStep.WELCOME -> null
    OnboardingStep.EMAIL -> OnboardingStep.WELCOME
    OnboardingStep.PASSWORD -> OnboardingStep.EMAIL
    OnboardingStep.NAME -> OnboardingStep.PASSWORD
}
