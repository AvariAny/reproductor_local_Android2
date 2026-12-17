package mx.musicalesdoris.soniq.library

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryHeaderPageTest {
    @Test fun headerFollowsTheVisiblePageWithHysteresisInBothDirections() {
        assertEquals(0, libraryHeaderPage(0, 1, -0.48f, 0, scrolling = true))
        assertEquals(1, libraryHeaderPage(0, 1, -0.43f, 0, scrolling = true))
        assertEquals(1, libraryHeaderPage(1, 0, 0.48f, 0, scrolling = true))
        assertEquals(0, libraryHeaderPage(1, 0, 0.43f, 0, scrolling = true))
    }

    @Test fun cancellationAndDirectSelectionFollowTheConfirmedPage() {
        assertEquals(0, libraryHeaderPage(1, 0, 0f, 0, scrolling = false))
        assertEquals(6, libraryHeaderPage(0, 6, 0f, 6, scrolling = false))
    }
}
