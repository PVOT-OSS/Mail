// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.mail.feature.composer

import android.content.Context
import com.fsck.k9.mailstore.AttachmentViewInfo
import com.fsck.k9.message.Attachment
import java.io.File
import java.io.IOException
import net.thunderbird.components.core.logging.Logger

private const val TAG = "ForwardedAttachments"
private const val FILE_PREFIX = "forward"
private const val DEFAULT_MIME_TYPE = "application/octet-stream"

data class ForwardedAttachment(
    override val fileName: String,
    override val contentType: String,
    override val name: String,
    override val size: Long,
) : Attachment {
    override val state: Attachment.LoadingState = Attachment.LoadingState.COMPLETE
    override val isInternalAttachment: Boolean = true
}

class ForwardedAttachments(
    private val context: Context,
    private val logger: Logger,
) {
    internal fun copy(attachments: List<AttachmentViewInfo>): List<ForwardedAttachment> =
        attachments.filter { !it.inlineAttachment && it.isContentAvailable }.mapNotNull(::copyOne)

    private fun copyOne(attachment: AttachmentViewInfo): ForwardedAttachment? = try {
        val file = File.createTempFile(FILE_PREFIX, null, context.cacheDir).apply { deleteOnExit() }
        val input = context.contentResolver.openInputStream(attachment.internalUri)
            ?: throw IOException("No content")
        input.use { source -> file.outputStream().use { source.copyTo(it) } }
        ForwardedAttachment(
            fileName = file.absolutePath,
            contentType = attachment.mimeType ?: DEFAULT_MIME_TYPE,
            name = attachment.displayName.orEmpty(),
            size = file.length(),
        )
    } catch (e: IOException) {
        logger.error(tag = TAG, throwable = e) { "Couldn't copy an attachment to forward" }
        null
    }
}
