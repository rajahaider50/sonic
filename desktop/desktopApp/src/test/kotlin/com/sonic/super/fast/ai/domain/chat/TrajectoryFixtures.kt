package com.sonic.`super`.fast.ai.domain.chat

import com.sonic.`super`.fast.ai.data.media.DesktopInlineMediaCache

/** Same uninitialized disk state as Android local tests before Application.onCreate. */
internal fun TrajectoryEngine(toolPreviews: Boolean = false) = TrajectoryEngine(
    cache = DesktopInlineMediaCache(null),
    modelForName = { null },
    sizeLabel = { "$it B" },
    files = { _, _ -> emptyList() },
    toolPreviews = toolPreviews,
)
