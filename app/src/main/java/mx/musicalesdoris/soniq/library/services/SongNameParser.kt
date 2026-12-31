package mx.musicalesdoris.soniq.library.services

import mx.musicalesdoris.soniq.library.models.MetadataSource

object SongNameParser {
    data class ParsedName(
        val title: String,
        val titleSource: MetadataSource,
        val artist: String?,
        val artistSource: MetadataSource?
    )

    private val removableParts = listOf(
        Regex("""(?i)^\s*(?:\d{1,3}[.\-_ ]+)+"""),
        Regex("""(?i)\[[^\]]*(?:\.com|\.org|\.net|freemp3|download)[^\]]*\]"""),
        Regex("""(?i)\bfreemp3download\.org\b"""),
        Regex("""(?i)[\[(]\s*(?:official\s+)?(?:music\s+)?(?:video|audio|visualizer|lyric\s+video|lyrics?)\s*[\])]"""),
        Regex("""\s+""")
    )
    private val punctuationAtEdges = Regex("""^[\s\p{P}]+|[\s\p{P}]+$""")

    fun parse(fileName: String, metadataTitle: String?, metadataArtist: String?): ParsedName {
        val fallback = clean(fileName)
        val title = metadataTitle?.let(::clean)?.takeIf(String::isNotBlank)
        val artist = metadataArtist?.let(::clean)?.takeIf(String::isNotBlank)
        val inferredArtist = fallback.substringBefore(" - ", "").let(::clean).takeIf(String::isNotBlank)
        val inferredTitle = clean(fallback.substringAfter(" - ")).ifBlank { fallback.ifBlank { fileName } }
        return ParsedName(
            title = title ?: inferredTitle,
            titleSource = if (title != null) MetadataSource.EMBEDDED else MetadataSource.FILE_NAME,
            artist = artist ?: inferredArtist,
            artistSource = when {
                artist != null -> MetadataSource.EMBEDDED
                inferredArtist != null -> MetadataSource.FILE_NAME
                else -> null
            }
        )
    }

    private fun clean(value: String): String =
        removableParts.fold(value) { current, pattern -> pattern.replace(current, " ") }
            .replace(punctuationAtEdges, "")
}
