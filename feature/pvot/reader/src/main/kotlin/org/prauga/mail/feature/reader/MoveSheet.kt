// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.PvotChoiceSheet
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun MoveSheet(
    targets: ImmutableList<MoveTarget>?,
    currentFolderId: Long,
    onDismiss: () -> Unit,
    onMove: (MoveTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = targets.orEmpty()
    PvotChoiceSheet(
        visible = targets != null,
        title = stringResource(R.string.reader_move_to),
        entries = entries.map { it.name },
        selected = entries.indexOfFirst { it.folderId == currentFolderId },
        onDismiss = onDismiss,
        onSelect = { index -> entries.getOrNull(index)?.let(onMove) },
        modifier = modifier,
    )
}
