// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotLoadingContent
import com.prauga.pvot.designsystem.components.PvotOnboardingSheet
import com.prauga.pvot.designsystem.components.PvotOnboardingSheetDefaults
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import net.thunderbird.feature.account.AccountId
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OnboardingScreen(
    appIcon: Painter,
    onDone: (AccountId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is OnboardingEffect.Finished -> onDone(effect.accountId)
            }
        }
    }
    BackHandler(enabled = state.step.previous() != null) { viewModel.onEvent(OnboardingEvent.Back) }
    Box(modifier.fillMaxSize()) {
        PvotOnboardingSheet(
            visible = true,
            title = state.step.title(),
            message = state.step.message(state),
            icon = {
                Image(
                    appIcon,
                    contentDescription = null,
                    modifier = Modifier.size(PvotOnboardingSheetDefaults.IconSize),
                )
            },
            primaryActionLabel = stringResource(
                if (state.step ==
                    OnboardingStep.WELCOME
                ) {
                    R.string.onboarding_get_started
                } else {
                    R.string.onboarding_continue
                },
            ),
            onPrimaryAction = { viewModel.onEvent(OnboardingEvent.Next) },
            primaryActionEnabled = state.canContinue,
            secondaryActionLabel = state.step.previous()?.let { stringResource(R.string.onboarding_back) },
            onSecondaryAction = { viewModel.onEvent(OnboardingEvent.Back) },
            dismissible = false,
        ) {
            StepContent(state = state, onEvent = viewModel::onEvent)
        }
    }
}

@Composable
private fun ColumnScope.StepContent(state: OnboardingUiState, onEvent: (OnboardingEvent) -> Unit) {
    when (state.step) {
        OnboardingStep.WELCOME -> Unit

        OnboardingStep.EMAIL -> PvotTextField(
            value = state.email,
            onValueChange = { onEvent(OnboardingEvent.ChangeEmail(it)) },
            label = stringResource(R.string.onboarding_email_label),
            singleLine = true,
            enabled = !state.isBusy,
            isError = state.error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )

        OnboardingStep.PASSWORD -> PvotTextField(
            value = state.password,
            onValueChange = { onEvent(OnboardingEvent.ChangePassword(it)) },
            label = stringResource(R.string.onboarding_password_label),
            supportingText = stringResource(R.string.onboarding_password_hint),
            singleLine = true,
            enabled = !state.isBusy,
            isError = state.error != null,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )

        OnboardingStep.NAME -> PvotTextField(
            value = state.name,
            onValueChange = { onEvent(OnboardingEvent.ChangeName(it)) },
            label = stringResource(R.string.onboarding_name_label),
            singleLine = true,
            enabled = !state.isBusy,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
    state.error?.let { error ->
        Text(
            text = error.text(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
    if (state.isBusy) PvotLoadingContent()
}

@Composable
private fun OnboardingStep.title(): String = stringResource(
    when (this) {
        OnboardingStep.WELCOME -> R.string.onboarding_welcome_title
        OnboardingStep.EMAIL -> R.string.onboarding_email_title
        OnboardingStep.PASSWORD -> R.string.onboarding_password_title
        OnboardingStep.NAME -> R.string.onboarding_name_title
    },
)

@Composable
private fun OnboardingStep.message(state: OnboardingUiState): String = when (this) {
    OnboardingStep.WELCOME -> stringResource(R.string.onboarding_welcome_message)

    OnboardingStep.EMAIL -> stringResource(R.string.onboarding_email_message)

    OnboardingStep.PASSWORD -> stringResource(
        R.string.onboarding_servers,
        state.incomingHost.orEmpty(),
        state.outgoingHost.orEmpty(),
    )

    OnboardingStep.NAME -> stringResource(R.string.onboarding_name_message)
}

@Composable
private fun OnboardingError.text(): String = when (this) {
    OnboardingError.InvalidEmail -> stringResource(R.string.onboarding_error_email)
    OnboardingError.SettingsNotFound -> stringResource(R.string.onboarding_error_not_found)
    OnboardingError.Network -> stringResource(R.string.onboarding_error_network)
    OnboardingError.Authentication -> stringResource(R.string.onboarding_error_authentication)
    OnboardingError.Certificate -> stringResource(R.string.onboarding_error_certificate)
    is OnboardingError.Server -> stringResource(R.string.onboarding_error_server, message)
    OnboardingError.Unknown -> stringResource(R.string.onboarding_error_unknown)
}
