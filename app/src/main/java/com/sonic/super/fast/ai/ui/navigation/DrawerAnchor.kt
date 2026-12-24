package com.sonic.`super`.fast.ai.ui.navigation

import com.sonic.`super`.fast.ai.ui.drawer.HistoryPaneState

/** In-memory position only. Do not keep list snapshots or save history search text in the Bundle. */
internal class DrawerAnchor(pane: HistoryPaneState) {
    private val anchor = HistoryListAnchor(pane.history, pane.search)

    fun restore(pane: HistoryPaneState) {
        anchor.restore(pane.history, pane.search) { pane.search = it }
    }
}
