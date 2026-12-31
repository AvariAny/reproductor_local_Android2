package mx.musicalesdoris.soniq.library.models

internal enum class LyricsImportResult { SAVED, UNCHANGED, INVALID, TOO_LARGE, UNAVAILABLE, SONG_REMOVED }

enum class ImportNotice { DUPLICATE, FAILED, RECOVERED, RECOVERY_FAILED, REFRESH_FAILED, COLLECTION_FAILED }
