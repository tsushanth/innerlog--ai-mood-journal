package com.factory.innerlogaimoodjournal.ui.screens.stats

import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class BarDescriptionTest {

    private val monday = LocalDate.of(2026, 12, 14)

    @Test
    fun `logged day uses full weekday and mood label`() {
        assertEquals("Monday, Good", barDescription(monday, 4, Locale.ENGLISH))
        assertEquals("Tuesday, Awful", barDescription(monday.plusDays(1), 1, Locale.ENGLISH))
    }

    @Test
    fun `day without a record says no mood logged`() {
        assertEquals("Sunday, no mood logged", barDescription(monday.minusDays(1), 0, Locale.ENGLISH))
    }
}
