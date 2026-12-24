package com.sonic.`super`.fast.ai.data.remote

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SonicGuideTest {
    private val docs = linkedMapOf(
        "references/app.md" to "## Chat\nChoose a model in the composer.",
        "references/settings.md" to """
            ## Settings → Agents → Claude Code → Permission rules
            - Allowed commands
            ## Settings → Agents → Codex → Permissions
            - Permission mode (search terms: sandbox ask auto)
        """.trimIndent(),
        "SKILL.md" to "# Sonic"
    )

    @Test fun onlyALeadingCommandLoadsTheGuideAndPreservesTheDraft() {
        val typed = "  /Sonic How do I use /compact?\nKeep \"this\" & <that>."
        assertEquals("How do I use /compact?\nKeep \"this\" & <that>.", SonicGuide.question(typed))
        val outgoing = PromptExpansion.withGuide(typed, "Read ~/guide/SKILL.md")
        assertTrue(outgoing.contains("Read ~/guide/SKILL.md"))
        assertTrue(outgoing.contains("How do I use /compact?"))
        assertEquals(typed, PromptExpansion.collapse(outgoing))
        assertEquals(listOf(2..9), PromptExpansion.commandRanges(typed))
        assertEquals("", SonicGuide.question("/sonic"))
        for (other in listOf("What is /sonic", "/sonic-test", "/sonic/project", "x/sonic", "/sonic:other")) {
            assertNull(SonicGuide.question(other))
        }
    }

    @Test fun aPreexistingCustomCommandStillWins() {
        val old = CustomSlashCommand("sonic", expansion = "old command")
        CustomSlashCommands.commands.add(old)
        try {
            assertNull(SonicGuide.question("/sonic hello"))
            assertTrue(PromptExpansion.expand("/sonic hello").contains(old.expansion))
        } finally {
            CustomSlashCommands.commands.remove(old)
        }
    }

    @Test fun offlineAnswerIncludesTheCorrectAgentPathWithinBudget() {
        val excerpt = SonicGuide.excerpts(docs, "Where is the Codex sandbox?", 275)
        assertTrue(excerpt.contains("Settings → Agents → Codex → Permissions"))
        assertTrue(excerpt.contains("Permission mode"))
        assertFalse(excerpt.contains("Claude Code"))
        assertTrue(excerpt.length <= 275)
    }

    @Test fun documentsAndVerifiedPathsLastOnlyForThisProcessAndHost() = runBlocking {
        val cache = SonicGuide.ProcessCache()
        assertSame(docs, cache.files { docs })
        assertSame(docs, cache.files { error("assets already loaded") })
        assertEquals("phone", cache.path("phone") { "phone" })
        assertEquals("pc", cache.path("pc") { "pc" })
        assertEquals("phone", cache.path("phone") { error("already published") })
        val restarted = SonicGuide.ProcessCache()
        assertEquals("updated", restarted.path("phone") { "updated" })
    }

    @Test fun overlappingRequestsShareTheFirstSuccessfulSync() = runBlocking {
        val cache = SonicGuide.ProcessCache()
        val ready = CompletableDeferred<String>()
        val first = async(start = CoroutineStart.UNDISPATCHED) { cache.path("pc") { ready.await() } }
        val second = async(start = CoroutineStart.UNDISPATCHED) { cache.path("pc") { error("duplicate sync") } }
        ready.complete("verified")
        assertEquals("verified", first.await())
        assertEquals("verified", second.await())
    }

    @Test fun failedAndCancelledSyncsCanBeRetried() = runBlocking {
        val cache = SonicGuide.ProcessCache()
        assertNull(cache.path("pc") { null })
        val pending = async(start = CoroutineStart.UNDISPATCHED) {
            cache.path("pc") { kotlinx.coroutines.awaitCancellation() }
        }
        pending.cancelAndJoin()
        assertEquals("ready", cache.path("pc") { "ready" })
    }

    @Test fun publishReusesFilesRepairsMissingReferencesAndIsolatesVersions() = runBlocking {
        val disk = mutableMapOf<String, String>()
        var writes = 0
        suspend fun sync() = SonicGuide.publish(docs, { path, _ -> disk[path] }) { path, text ->
            writes++
            disk[path] = text
            true
        }
        val skill = requireNotNull(sync())
        assertTrue(skill.startsWith("~/.sonic/guides/") && skill.endsWith("/sonic/SKILL.md"))
        assertEquals(skill, sync())
        assertEquals(3, writes)
        disk.remove(skill.substringBeforeLast('/') + "/references/app.md")
        assertEquals(skill, sync())
        assertEquals(4, writes)
        docs["references/settings.md"] = "A new setting"
        assertNotEquals(skill, requireNotNull(sync()))
        assertEquals(6, disk.size)
    }

    @Test fun neverAdvertiseAnUnreadableOrConflictingPath() = runBlocking {
        assertNull(SonicGuide.publish(docs, { _, _ -> null }) { _, _ -> true })
        assertNull(SonicGuide.publish(docs, { _, _ -> null }) { _, _ -> false })
        assertNull(SonicGuide.publish(docs, { _, _ -> "other data" }) { _, _ -> error("must not overwrite") })
    }
}
