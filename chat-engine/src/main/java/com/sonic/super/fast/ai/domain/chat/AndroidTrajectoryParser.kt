package com.sonic.`super`.fast.ai.domain.chat

import com.sonic.`super`.fast.ai.data.media.InlineMediaStore
import android.util.Log

/** Keep the original Android entry point and its application-owned media cache. */
object TrajectoryParser : JsonTrajectoryParser(InlineMediaStore, { operation, error ->
    Log.e("TrajectoryParser", "$operation error: ${error.message}")
})
