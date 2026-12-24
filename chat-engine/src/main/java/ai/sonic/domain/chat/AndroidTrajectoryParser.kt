package ai.sonic.domain.chat

import ai.sonic.data.media.InlineMediaStore
import android.util.Log

/** Keep the original Android entry point and its application-owned media cache. */
object TrajectoryParser : JsonTrajectoryParser(InlineMediaStore, { operation, error ->
    Log.e("TrajectoryParser", "$operation error: ${error.message}")
})
