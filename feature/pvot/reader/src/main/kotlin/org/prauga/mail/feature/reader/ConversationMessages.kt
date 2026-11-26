// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prauga.pvot.coreui.PvotLoadingContent
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotCardDefaults
import com.prauga.pvot.designsystem.components.list.PvotAvatar
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.text.DateFormat
import java.util.Date

private val AvatarSize = 40.dp
private val CompactAvatarSize = 32.dp
private val LoadingHeight = 96.dp

@Composable
internal fun ExpandedMessage(
    entry: ThreadEntry,
    message: ReaderMessage?,
    showRemoteImages: Boolean,
    canCollapse: Boolean,
    actions: ConversationActions,
) {
    MessageCard(inThread = canCollapse) {
        MessageHeaderRow(
            entry = entry,
            recipients = message?.recipients,
            modifier = if (canCollapse) Modifier.clickable { actions.onToggle(entry) } else Modifier,
        )
        if (message == null) {
            Box(Modifier.fillMaxWidth().height(LoadingHeight), contentAlignment = Alignment.Center) {
                PvotLoadingContent()
            }
        } else {
            if (message.hasRemoteImages && !showRemoteImages) {
                RemoteImagesBar(onLoad = { actions.onLoadRemoteImages(entry) })
            }
            ReaderBody(
                message = message,
                showRemoteImages = showRemoteImages,
                onSuspiciousLink = actions.onSuspiciousLink,
                modifier = Modifier.fillMaxWidth(),
            )
            ReaderAttachments(
                attachments = message.attachments,
                onOpen = { attachment -> actions.onOpenAttachment(entry, attachment) },
            )
        }
    }
}

@Composable
internal fun CollapsedMessage(entry: ThreadEntry, onClick: () -> Unit) {
    MessageCard(inThread = true, onClick = onClick) {
        Row(
            modifier = Modifier.padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.M),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PvotAvatar(name = entry.senderName, colorKey = entry.senderAddress, size = CompactAvatarSize)
            Column(Modifier.weight(1f)) {
                SenderLine(entry)
                Text(
                    text = entry.preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun FoldedMessages(count: Int, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(vertical = PvotSpacing.XS), contentAlignment = Alignment.Center) {
        PvotCard(onClick = onClick, shape = PvotShapes.Pill) {
            Text(
                text = pluralStringResource(R.plurals.reader_more_messages, count, count),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.S),
            )
        }
    }
}

@Composable
private fun MessageCard(inThread: Boolean, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    PvotCard(
        onClick = onClick,
        colors = if (inThread) PvotCardDefaults.colors() else PvotCardDefaults.colors(Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (inThread) PvotSpacing.M else 0.dp, vertical = PvotSpacing.XS),
    ) {
        content()
    }
}

@Composable
private fun MessageHeaderRow(entry: ThreadEntry, recipients: String?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.M),
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PvotAvatar(name = entry.senderName, colorKey = entry.senderAddress, size = AvatarSize)
        Column(Modifier.weight(1f)) {
            SenderLine(entry)
            if (!recipients.isNullOrEmpty()) {
                Text(
                    text = stringResource(R.string.reader_to, recipients),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SenderLine(entry: ThreadEntry) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = entry.senderName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (entry.isUnread) FontWeight.Bold else FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.sentAt)),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
