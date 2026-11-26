// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import com.fsck.k9.controller.MessagingControllerWrapper
import net.thunderbird.core.common.mail.Flag
import org.prauga.mail.core.mailactions.MailActionKind
import org.prauga.mail.core.mailactions.PendingMailActions

class ThreadActions(
    private val messagingController: MessagingControllerWrapper,
    private val pendingActions: PendingMailActions,
) {
    fun archive(entries: List<ThreadEntry>) {
        val references = entries.map(ThreadEntry::reference)
        pendingActions.add(MailActionKind.ARCHIVE, entries.keys()) { messagingController.archiveMessages(references) }
    }

    fun delete(entries: List<ThreadEntry>) {
        val references = entries.map(ThreadEntry::reference)
        pendingActions.add(MailActionKind.DELETE, entries.keys()) { messagingController.deleteMessages(references) }
    }

    fun setFlag(entry: ThreadEntry, flag: Flag, value: Boolean) {
        messagingController.setFlag(entry.reference.accountId, listOf(entry.key), flag, value)
    }

    private fun List<ThreadEntry>.keys(): Set<Long> = mapTo(HashSet(), ThreadEntry::key)
}
