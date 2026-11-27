// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.k9mail.autodiscovery.api.AutoDiscoveryResult
import app.k9mail.feature.account.common.domain.entity.AccountDisplayOptions
import app.k9mail.feature.account.common.domain.entity.AccountState
import app.k9mail.feature.account.common.domain.entity.AccountSyncOptions
import app.k9mail.feature.account.server.validation.domain.ServerValidationDomainContract.UseCase.ValidateServerSettings
import app.k9mail.feature.account.setup.AccountSetupExternalContract.AccountCreator.AccountCreatorResult
import app.k9mail.feature.account.setup.domain.DomainContract.UseCase.CreateAccount
import app.k9mail.feature.account.setup.domain.DomainContract.UseCase.GetAutoDiscovery
import app.k9mail.feature.account.setup.domain.entity.EmailCheckFrequency
import app.k9mail.feature.account.setup.domain.entity.EmailDisplayCount
import app.k9mail.feature.account.setup.domain.toServerSettings
import com.fsck.k9.mail.server.ServerSettingsValidationResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val getAutoDiscovery: GetAutoDiscovery,
    private val validateServerSettings: ValidateServerSettings,
    private val createAccount: CreateAccount,
) : ViewModel() {

    private val mutableState = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = mutableState.asStateFlow()

    private val effectChannel = Channel<OnboardingEffect>(Channel.BUFFERED)
    val effects: Flow<OnboardingEffect> = effectChannel.receiveAsFlow()

    private var discovered: AutoDiscoveryResult.Settings? = null

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.ChangeEmail -> mutableState.update { it.copy(email = event.text, error = null) }

            is OnboardingEvent.ChangePassword -> mutableState.update { it.copy(password = event.text, error = null) }

            is OnboardingEvent.ChangeName -> mutableState.update { it.copy(name = event.text, error = null) }

            OnboardingEvent.Back -> mutableState.update { state ->
                state.step.previous()?.let { state.copy(step = it, error = null) } ?: state
            }

            OnboardingEvent.Next -> next()
        }
    }

    private fun next() {
        val state = mutableState.value
        if (!state.canContinue) return
        when (state.step) {
            OnboardingStep.WELCOME -> mutableState.update { it.copy(step = OnboardingStep.EMAIL) }
            OnboardingStep.EMAIL -> discover(state.email.trim())
            OnboardingStep.PASSWORD -> validate(state.password)
            OnboardingStep.NAME -> create(state)
        }
    }

    private fun discover(email: String) {
        if (!isPlausibleEmail(email)) {
            mutableState.update { it.copy(error = OnboardingError.InvalidEmail) }
            return
        }
        runBusy {
            when (val result = getAutoDiscovery.execute(email)) {
                is AutoDiscoveryResult.Settings -> {
                    discovered = result
                    val incoming = result.incomingServerSettings.toServerSettings(null)
                    val outgoing = result.outgoingServerSettings.toServerSettings(null)
                    mutableState.update {
                        it.copy(
                            step = OnboardingStep.PASSWORD,
                            incomingHost = incoming.host,
                            outgoingHost = outgoing.host,
                        )
                    }
                }

                AutoDiscoveryResult.NoUsableSettingsFound -> fail(OnboardingError.SettingsNotFound)

                is AutoDiscoveryResult.NetworkError -> fail(OnboardingError.Network)

                is AutoDiscoveryResult.UnexpectedException -> fail(OnboardingError.Unknown)
            }
        }
    }

    private fun validate(password: String) {
        val settings = discovered ?: return
        runBusy {
            val incoming = settings.incomingServerSettings.toServerSettings(password)
            val outgoing = settings.outgoingServerSettings.toServerSettings(password)
            val result = validateServerSettings.execute(incoming).takeIf {
                it !is ServerSettingsValidationResult.Success
            } ?: validateServerSettings.execute(outgoing)
            val error = result.toOnboardingError()
            if (error == null) {
                mutableState.update { it.copy(step = OnboardingStep.NAME) }
            } else {
                fail(error)
            }
        }
    }

    private fun create(state: OnboardingUiState) {
        val settings = discovered ?: return
        runBusy {
            val accountState = AccountState(
                emailAddress = state.email.trim(),
                incomingServerSettings = settings.incomingServerSettings.toServerSettings(state.password),
                outgoingServerSettings = settings.outgoingServerSettings.toServerSettings(state.password),
                displayOptions = AccountDisplayOptions(
                    accountName = state.email.trim(),
                    displayName = state.name.trim(),
                    emailSignature = null,
                ),
                syncOptions = AccountSyncOptions(
                    checkFrequencyInMinutes = EmailCheckFrequency.DEFAULT.minutes,
                    messageDisplayCount = EmailDisplayCount.DEFAULT.count,
                    showNotification = true,
                ),
            )
            when (val result = createAccount.execute(accountState)) {
                is AccountCreatorResult.Success -> effectChannel.send(OnboardingEffect.Finished(result.accountId))
                is AccountCreatorResult.Error -> fail(OnboardingError.Unknown)
            }
        }
    }

    private fun runBusy(block: suspend () -> Unit) {
        mutableState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            try {
                block()
            } finally {
                mutableState.update { it.copy(isBusy = false) }
            }
        }
    }

    private fun fail(error: OnboardingError) {
        mutableState.update { it.copy(error = error) }
    }
}

internal fun ServerSettingsValidationResult.toOnboardingError(): OnboardingError? = when (this) {
    ServerSettingsValidationResult.Success -> null

    is ServerSettingsValidationResult.AuthenticationError -> OnboardingError.Authentication

    is ServerSettingsValidationResult.CertificateError -> OnboardingError.Certificate

    is ServerSettingsValidationResult.NetworkError -> OnboardingError.Network

    is ServerSettingsValidationResult.ServerError -> serverMessage?.let { OnboardingError.Server(it) }
        ?: OnboardingError.Unknown

    else -> OnboardingError.Unknown
}
