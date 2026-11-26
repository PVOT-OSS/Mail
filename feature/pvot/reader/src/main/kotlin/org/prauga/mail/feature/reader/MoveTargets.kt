// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import app.k9mail.legacy.message.controller.MessageReference
import net.thunderbird.feature.mail.folder.FolderType

private val specialOrder = listOf(
    FolderType.INBOX,
    FolderType.DRAFTS,
    FolderType.SENT,
    FolderType.ARCHIVE,
    FolderType.SPAM,
    FolderType.TRASH,
)

data class MoveTarget(val folderId: Long, val name: String, val type: FolderType)

internal fun List<MoveTarget>.forMoving(): List<MoveTarget> =
    filterNot { it.type == FolderType.OUTBOX }.sortedWith(
        compareBy<MoveTarget> { target ->
            specialOrder.indexOf(target.type).takeIf { it >= 0 } ?: specialOrder.size
        }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name },
    )

internal fun List<MessageReference>.bySourceFolder(destinationFolderId: Long): Map<Long, List<MessageReference>> =
    filterNot { it.folderId == destinationFolderId }.groupBy { it.folderId }
