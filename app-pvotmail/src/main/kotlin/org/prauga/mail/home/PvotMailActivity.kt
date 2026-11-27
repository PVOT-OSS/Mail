// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.home

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import com.fsck.k9.ui.settings.SettingsActivity
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import net.thunderbird.core.android.account.LegacyAccountManager
import org.koin.android.ext.android.inject
import org.prauga.mail.R
import org.prauga.mail.feature.onboarding.OnboardingScreen
import org.prauga.mail.navigation.PvotMailNavDisplay

class PvotMailActivity : ComponentActivity() {
    private val accountManager: LegacyAccountManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val needsAccount = accountManager.findAll().none { it.isFinishedSetup }
        setContent {
            PvotAppTheme {
                var onboarding by rememberSaveable { mutableStateOf(needsAccount) }
                if (onboarding) {
                    OnboardingScreen(
                        appIcon = painterResource(R.drawable.ic_app_logo),
                        onDone = { onboarding = false },
                    )
                } else {
                    PvotMailNavDisplay(onOpenSettings = { SettingsActivity.launch(this) })
                }
            }
        }
    }

    companion object {
        fun launch(context: Context) {
            val intent = Intent(context, PvotMailActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
