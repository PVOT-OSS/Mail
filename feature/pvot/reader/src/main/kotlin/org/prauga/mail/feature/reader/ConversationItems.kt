// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.reader

private const val MAX_UNFOLDED_SIZE = 4
private const val SHOWN_AT_END = 2
private const val MIN_FOLDED_RUN = 2

internal sealed interface ConversationItem {
    val key: String

    data class Message(val entry: ThreadEntry) : ConversationItem {
        override val key: String = "message-${entry.key}"
    }

    data class Folded(val count: Int, val firstKey: Long) : ConversationItem {
        override val key: String = "folded-$firstKey"
    }
}

internal fun List<ThreadEntry>.conversationItems(expanded: Set<Long>, showAll: Boolean): List<ConversationItem> {
    if (showAll || size <= MAX_UNFOLDED_SIZE) return map { ConversationItem.Message(it) }
    val items = mutableListOf<ConversationItem>()
    val hidden = mutableListOf<ThreadEntry>()
    fun flush() {
        if (hidden.size >= MIN_FOLDED_RUN) {
            items += ConversationItem.Folded(hidden.size, hidden.first().key)
        } else {
            hidden.mapTo(items) { ConversationItem.Message(it) }
        }
        hidden.clear()
    }
    forEachIndexed { index, entry ->
        if (index == 0 || index >= size - SHOWN_AT_END || entry.key in expanded) {
            flush()
            items += ConversationItem.Message(entry)
        } else {
            hidden += entry
        }
    }
    flush()
    return items
}
