// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import app.k9mail.legacy.ui.folder.DisplayFolderRepository
import com.fsck.k9.controller.MessagingControllerWrapper
import kotlinx.coroutines.flow.first
import net.thunderbird.core.common.mail.Flag
import net.thunderbird.feature.account.AccountId
import org.prauga.mail.core.mailactions.MailActionKind
import org.prauga.mail.core.mailactions.PendingMailActions

class ThreadActions(
    private val messagingController: MessagingControllerWrapper,
    private val pendingActions: PendingMailActions,
    private val displayFolderRepository: DisplayFolderRepository,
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

    suspend fun moveTargets(accountId: AccountId): List<MoveTarget> =
        displayFolderRepository.getDisplayFoldersFlow(accountId).first()
            .map { MoveTarget(it.folder.id, it.folder.name, it.folder.type) }
            .forMoving()

    fun canMove(accountId: AccountId): Boolean = messagingController.isMoveCapable(accountId)

    fun move(entries: List<ThreadEntry>, accountId: AccountId, destinationFolderId: Long) {
        val bySource = entries.map(ThreadEntry::reference).bySourceFolder(destinationFolderId)
        pendingActions.add(MailActionKind.MOVE, entries.keys()) {
            bySource.forEach { (folderId, references) ->
                messagingController.moveMessages(accountId, folderId, references, destinationFolderId)
            }
        }
    }

    private fun List<ThreadEntry>.keys(): Set<Long> = mapTo(HashSet(), ThreadEntry::key)
}
