package com.openminis.app.tools

import com.openminis.app.data.model.AgentToolDefinition

/**
 * [T-smart-context] Progressive-disclosure-lite for tool schemas.
 *
 * Provider APIs require the full JSON schema of every callable tool, so
 * schemas, parameter names/types/enums/required stay byte-identical; only
 * prose is shortened: tool description -> first paragraph (capped), param
 * description -> first sentence (capped). The model keeps every ability
 * and every argument contract; it loses worked examples and edge-case
 * essays that cost thousands of fixed tokens per request on slow
 * providers. Pure logic, unit-tested.
 */
object ToolDescriptionTrimmer {
    const val TOOL_DESC_CAP = 420
    const val PARAM_DESC_CAP = 180

    fun trim(tools: List<AgentToolDefinition>): List<AgentToolDefinition> =
        tools.map { tool ->
            tool.copy(
                description = firstParagraph(tool.description, TOOL_DESC_CAP),
                parameters = tool.parameters.mapValues { (_, param) ->
                    param.copy(description = firstSentence(param.description, PARAM_DESC_CAP))
                },
            )
        }

    fun firstParagraph(text: String, cap: Int): String {
        val para = text.trim().substringBefore("\n\n").replace(Regex("\\s+"), " ").trim()
        return capAtWord(para, cap)
    }

    fun firstSentence(text: String, cap: Int): String {
        val flat = text.trim().replace(Regex("\\s+"), " ")
        val end = Regex("[.!?](?=\\s|$)").find(flat)?.range?.last
        val sentence = if (end != null && end + 1 >= 40) flat.substring(0, end + 1) else flat
        return capAtWord(sentence, cap)
    }

    private fun capAtWord(text: String, cap: Int): String {
        if (text.length <= cap) return text
        val cut = text.lastIndexOf(' ', cap).takeIf { it > cap / 2 } ?: cap
        return text.substring(0, cut).trimEnd() + "…"
    }

    /** Size-capped text with an explicit fold marker; never silent. */
    fun capWithMarker(text: String, capChars: Int, marker: String): String {
        if (text.length <= capChars) return text
        val cut = text.lastIndexOf('\n', capChars).takeIf { it > capChars / 2 } ?: capChars
        return text.substring(0, cut).trimEnd() +
            "\n… [${text.length - cut} more chars folded for context; $marker]"
    }
}
