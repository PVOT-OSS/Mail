// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

sealed interface ReaderEvent {
    data class Toggle(val entry: ThreadEntry) : ReaderEvent
    data object ShowAllMessages : ReaderEvent
    data class LoadRemoteImages(val entry: ThreadEntry) : ReaderEvent
    data class OpenAttachment(val entry: ThreadEntry, val attachment: ReaderAttachment) : ReaderEvent
    data object Archive : ReaderEvent
    data object Delete : ReaderEvent
    data object MarkUnread : ReaderEvent
    data object ToggleFlag : ReaderEvent
    data object OpenMove : ReaderEvent
    data object DismissMove : ReaderEvent
    data class MoveTo(val target: MoveTarget) : ReaderEvent
}
