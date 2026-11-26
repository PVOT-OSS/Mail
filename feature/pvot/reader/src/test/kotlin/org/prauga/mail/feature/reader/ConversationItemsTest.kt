// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

import app.k9mail.legacy.message.controller.MessageReference
import assertk.assertThat
import assertk.assertions.containsExactly
import kotlin.test.Test
import net.thunderbird.feature.account.AccountIdFactory

class ConversationItemsTest {
    private val accountId = AccountIdFactory.create()

    @Test
    fun `short threads show every message`() {
        val entries = entries(4)

        val testSubject = entries.conversationItems(expanded = setOf(4), showAll = false)

        assertThat(testSubject.describe()).containsExactly("1", "2", "3", "4")
    }

    @Test
    fun `long threads fold the middle into one item`() {
        val entries = entries(6)

        val testSubject = entries.conversationItems(expanded = setOf(6), showAll = false)

        assertThat(testSubject.describe()).containsExactly("1", "+3", "5", "6")
    }

    @Test
    fun `an expanded message in the middle stays visible`() {
        val entries = entries(8)

        val testSubject = entries.conversationItems(expanded = setOf(4, 8), showAll = false)

        assertThat(testSubject.describe()).containsExactly("1", "+2", "4", "+2", "7", "8")
    }

    @Test
    fun `a single hidden message is shown instead of folded`() {
        val entries = entries(5)

        val testSubject = entries.conversationItems(expanded = setOf(3), showAll = false)

        assertThat(testSubject.describe()).containsExactly("1", "2", "3", "4", "5")
    }

    @Test
    fun `show all unfolds everything`() {
        val entries = entries(6)

        val testSubject = entries.conversationItems(expanded = emptySet(), showAll = true)

        assertThat(testSubject.describe()).containsExactly("1", "2", "3", "4", "5", "6")
    }

    private fun entries(count: Int) = (1L..count).map { key ->
        ThreadEntry(
            key = key,
            reference = MessageReference(accountId, 1, "uid-$key"),
            senderName = "Sender",
            senderAddress = "sender@example.com",
            sentAt = key,
            preview = "",
            isUnread = false,
        )
    }

    private fun List<ConversationItem>.describe() = map { item ->
        when (item) {
            is ConversationItem.Message -> item.entry.key.toString()
            is ConversationItem.Folded -> "+${item.count}"
        }
    }
}
