// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.PvotGlassIconButton
import com.prauga.pvot.designsystem.components.PvotMenu
import com.prauga.pvot.designsystem.components.PvotMenuItem
import com.prauga.pvot.designsystem.components.PvotMenuSeparator
import com.prauga.pvot.designsystem.theme.PvotSpacing

@Composable
internal fun ReaderBottomBar(
    isFlagged: Boolean,
    canMove: Boolean,
    actions: ReaderBarActions,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.S),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        BarButton(R.drawable.reader_ic_trash, R.string.reader_delete, actions.onDelete)
        BarButton(R.drawable.reader_ic_archive, R.string.reader_archive, actions.onArchive)
        if (canMove) BarButton(R.drawable.reader_ic_folder, R.string.reader_move, actions.onMove)
        Spacer(Modifier.weight(1f))
        ReplyMenu(isFlagged = isFlagged, actions = actions)
    }
}

@Composable
private fun ReplyMenu(isFlagged: Boolean, actions: ReaderBarActions) {
    PvotMenu(
        entries = listOf(
            PvotMenuItem(
                stringResource(R.string.reader_reply),
                { actions.onReply(ReplyKind.REPLY) },
                R.drawable.reader_ic_arrow_back_up,
            ),
            PvotMenuItem(
                stringResource(R.string.reader_reply_all),
                { actions.onReply(ReplyKind.REPLY_ALL) },
                R.drawable.reader_ic_arrow_back_up_double,
            ),
            PvotMenuItem(
                stringResource(R.string.reader_forward),
                { actions.onReply(ReplyKind.FORWARD) },
                R.drawable.reader_ic_arrow_forward_up,
            ),
            PvotMenuSeparator,
            PvotMenuItem(
                stringResource(if (isFlagged) R.string.reader_unflag else R.string.reader_flag),
                actions.onToggleFlag,
                R.drawable.reader_ic_flag,
            ),
            PvotMenuItem(stringResource(R.string.reader_mark_unread), actions.onMarkUnread, R.drawable.reader_ic_mail),
        ),
        contentDescription = stringResource(R.string.reader_reply),
        icon = R.drawable.reader_ic_arrow_back_up,
        backdrop = null,
    )
}

@Composable
private fun BarButton(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit) {
    PvotGlassIconButton(onClick = onClick, backdrop = null) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}
