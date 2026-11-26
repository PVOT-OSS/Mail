// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import app.k9mail.legacy.message.controller.MessageReference
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import kotlin.test.Test
import net.thunderbird.feature.account.AccountIdFactory
import net.thunderbird.feature.mail.folder.FolderType

class MoveTargetsTest {
    private val account = AccountIdFactory.create()

    @Test
    fun `targets list special folders first, then the rest by name, without the outbox`() {
        val targets = listOf(
            MoveTarget(1, "zeta", FolderType.REGULAR),
            MoveTarget(2, "Trash", FolderType.TRASH),
            MoveTarget(3, "Outbox", FolderType.OUTBOX),
            MoveTarget(4, "Alpha", FolderType.REGULAR),
            MoveTarget(5, "Inbox", FolderType.INBOX),
        )

        val testSubject = targets.forMoving()

        assertThat(testSubject.map { it.folderId }).containsExactly(5L, 2L, 4L, 1L)
    }

    @Test
    fun `a thread is moved per source folder and skips messages already there`() {
        val references = listOf(reference(10, "a"), reference(11, "b"), reference(10, "c"), reference(12, "d"))

        val testSubject = references.bySourceFolder(destinationFolderId = 12)

        assertThat(testSubject.keys.toList()).containsExactly(10L, 11L)
        assertThat(testSubject.getValue(10).map { it.uid }).isEqualTo(listOf("a", "c"))
    }

    private fun reference(folderId: Long, uid: String) = MessageReference(account, folderId, uid)
}
