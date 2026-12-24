package com.sonic.`super`.fast.ai.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

/** The user-message marker counts the context blocks Sonic added to a sent prompt (a plain search, no regex). */
class ContextBlocksTest {

    @Test
    fun countsWholeExpansionTagsOnly() {
        assertEquals(0, countContextBlocks("just a prompt"))
        assertEquals(1, countContextBlocks("<sonic-expansion command=\"\">ctx</sonic-expansion>\nhi"))
        assertEquals(2, countContextBlocks("<sonic-expansion>a</sonic-expansion><sonic-expansion>b</sonic-expansion>"))
        // a longer tag name is another tag (as the old `\b` pattern had it); the closing tag is not counted
        assertEquals(0, countContextBlocks("<sonic-expansions>x</sonic-expansions>"))
        // at the very end, and before a non-word character
        assertEquals(1, countContextBlocks("text <sonic-expansion"))
        assertEquals(1, countContextBlocks("<sonic-expansion-v2>"))
    }
}
