package mx.musicalesdoris.soniq.library

import java.util.Locale
import mx.musicalesdoris.soniq.library.queries.groupGenres
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GenreGroupingTest {
    private data class Entry(val id: String, val genre: String?)

    private fun genres(entries: List<Entry>) = groupGenres(entries, Entry::genre) { value ->
        value?.trim()?.takeIf(String::isNotEmpty)?.lowercase(Locale.ROOT)
    }

    @Test fun missingTagsShareTheExistingUnknownGroupWithoutChangingMembers() {
        val entries = listOf(Entry("1", null), Entry("2", ""), Entry("3", " \t\n"),
            Entry("4", "desconocido"), Entry("5", "Rock"), Entry("6", "ROCK"))

        val unknown = genres(entries).single { it.first == "desconocido" }
        assertEquals("Desconocido", unknown.second)
        assertEquals(entries.take(4), unknown.third)

        val rock = genres(entries).single { it.first == "rock" }
        assertEquals("Rock", rock.second)
        assertEquals(entries.drop(4), rock.third)
    }

    @Test fun onlyActualMembersCreateAGenre() {
        assertEquals(emptyList<Any>(), genres(emptyList()))
        assertFalse(genres(listOf(Entry("1", "Jazz"))).any { it.first == "desconocido" })
        assertEquals("DESCONOCIDO", genres(listOf(Entry("1", "DESCONOCIDO"))).single().second)
    }
}
