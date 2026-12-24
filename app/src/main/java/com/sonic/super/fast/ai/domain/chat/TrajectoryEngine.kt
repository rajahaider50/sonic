package com.sonic.`super`.fast.ai.domain.chat

import com.sonic.`super`.fast.ai.data.files.AttachedFiles
import com.sonic.`super`.fast.ai.data.files.FileKinds
import com.sonic.`super`.fast.ai.data.media.InlineMediaStore
import com.sonic.`super`.fast.ai.data.remote.services.AgyModelService
import com.sonic.`super`.fast.ai.domain.model.ChatAttachment

/** Bind trajectory processing to the current bridge and the app's live model registry. */
class TrajectoryEngine(toolPreviews: Boolean = false) : TrajectoryProcessor(toolPreviews, InlineMediaStore) {
    override fun resolveCloudModel(name: String) = AgyModelService.modelEnumForCloudName(name)
    override fun formatSize(bytes: Long) = FileKinds.formatSize(bytes)
    override fun attachedFiles(text: String, idPrefix: String) = extractAttachedFiles(text, idPrefix)
}

internal fun extractAttachedFiles(text: String, idPrefix: String): List<ChatAttachment> =
    AttachedFiles.extract(text, idPrefix).second
