package com.openminis.app.tools

import com.openminis.app.data.model.AgentToolDefinition
import com.openminis.app.data.model.AgentToolParam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolDescriptionTrimmerTest {
    @Test fun keepsSchemaTrimsProse() {
        val tool = AgentToolDefinition(
            name = "shell_execute",
            description = "Run a shell command.\n\n" + "Long essay. ".repeat(200),
            parameters = mapOf(
                "command" to AgentToolParam("string", "The command to run. " + "Detail. ".repeat(100)),
                "action" to AgentToolParam("string", "What to do.", enumValues = listOf("a", "b")),
            ),
            required = listOf("command"),
        )
        val trimmed = ToolDescriptionTrimmer.trim(listOf(tool)).single()
        assertEquals("Run a shell command.", trimmed.description)
        assertEquals("The command to run.", trimmed.parameters.getValue("command").description)
        assertEquals(listOf("a", "b"), trimmed.parameters.getValue("action").enumValues)
        assertEquals(listOf("command"), trimmed.required)
        assertEquals(setOf("command", "action"), trimmed.parameters.keys)
    }

    @Test fun capWithMarkerNeverSilent() {
        val text = (1..100).joinToString("\n") { "line $it with some content" }
        val capped = ToolDescriptionTrimmer.capWithMarker(text, 200, "use memory_get")
        assertTrue(capped.length < text.length)
        assertTrue(capped.contains("folded for context"))
        assertEquals("short", ToolDescriptionTrimmer.capWithMarker("short", 200, "x"))
    }
}
