package io.github.usltd.a2p.core.update

/** Minimal display model for A2P-generated release notes, not a general Markdown renderer. */
internal data class ReleaseNoteLine(val text: String, val heading: Boolean = false, val bullet: Boolean = false)

internal object ReleaseNotes {
    private val githubLink = Regex("""\[([^\]\n]+)]\(https://github\.com/USLTD/A2P/[^)\n]+\)""")
    private val commitSuffix = Regex("""\s+\(\[\x60?[0-9a-f]{7,40}\x60?]\(https://github\.com/USLTD/A2P/commit/[0-9a-f]{40}\)\)$""")
    fun display(raw: String): List<ReleaseNoteLine> = raw.lineSequence().mapNotNull { source ->
        val line = source.trim()
        if (line.isBlank()) return@mapNotNull null
        val heading = line.startsWith("## ")
        val bullet = line.startsWith("- ")
        val content = line.removePrefix("## ").removePrefix("- ")
        val plain = githubLink.replace(commitSuffix.replace(content, "")) { it.groupValues[1] }
            .replace("**", "").replace("`", "")
            .replace("\\[", "[").replace("\\]", "]")
            .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
            .replace("&#x27;", "'").replace("&amp;", "&")
        ReleaseNoteLine(plain, heading, bullet)
    }.toList()
}
