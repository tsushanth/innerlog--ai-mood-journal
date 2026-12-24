package com.factory.innerlogaimoodjournal.data.mood

import com.factory.innerlogaimoodjournal.data.local.entity.MoodEntryEntity
import com.factory.innerlogaimoodjournal.data.model.MoodLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class MoodAnalyzerTest {

    @Test
    fun `moodCounts counts a mixed list and reports zero for unused moods`() {
        val counts = MoodAnalyzer.moodCounts(listOf(4, 4, 5, 1, 4))
        assertEquals(
            mapOf(
                MoodLevel.AWFUL to 1,
                MoodLevel.LOW to 0,
                MoodLevel.OKAY to 0,
                MoodLevel.GOOD to 3,
                MoodLevel.GREAT to 1
            ),
            counts
        )
    }

    @Test
    fun `moodCounts of an empty list is zero for every mood`() {
        assertEquals(MoodLevel.entries.associateWith { 0 }, MoodAnalyzer.moodCounts(emptyList()))
    }

    @Test
    fun `dailyMoodCounts counts a day with two entries once using the latest`() {
        val day = LocalDate.of(2026, 12, 7)
        val morning = LocalDateTime.of(2026, 12, 7, 8, 0)
        val evening = LocalDateTime.of(2026, 12, 7, 21, 0)
        val entries = listOf(
            MoodEntryEntity(date = day, moodScore = 1, note = "", createdAt = morning),
            MoodEntryEntity(date = day, moodScore = 5, note = "", createdAt = evening),
            MoodEntryEntity(date = day.minusDays(1), moodScore = 4, note = "", createdAt = morning.minusDays(1))
        )
        val counts = MoodAnalyzer.dailyMoodCounts(entries)
        assertEquals(
            mapOf(
                MoodLevel.AWFUL to 0,
                MoodLevel.LOW to 0,
                MoodLevel.OKAY to 0,
                MoodLevel.GOOD to 1,
                MoodLevel.GREAT to 1
            ),
            counts
        )
        assertEquals(2, counts.values.sum())
    }

    @Test
    fun `suggestMood defaults to OKAY for blank text`() {
        assertEquals(MoodLevel.OKAY, MoodAnalyzer.suggestMood(""))
    }

    @Test
    fun `suggestMood detects strongly positive text as GREAT`() {
        val mood = MoodAnalyzer.suggestMood("I feel happy grateful and proud today")
        assertEquals(MoodLevel.GREAT, mood)
    }

    @Test
    fun `suggestMood detects mildly positive text as GOOD`() {
        val mood = MoodAnalyzer.suggestMood("Feeling happy today")
        assertEquals(MoodLevel.GOOD, mood)
    }

    @Test
    fun `suggestMood detects neutral text as OKAY`() {
        val mood = MoodAnalyzer.suggestMood("The weather was cloudy today")
        assertEquals(MoodLevel.OKAY, mood)
    }

    @Test
    fun `suggestMood detects mildly negative text as LOW`() {
        val mood = MoodAnalyzer.suggestMood("Feeling tired today")
        assertEquals(MoodLevel.LOW, mood)
    }

    @Test
    fun `suggestMood detects strongly negative text as AWFUL`() {
        val mood = MoodAnalyzer.suggestMood("I feel sad angry anxious and hopeless")
        assertEquals(MoodLevel.AWFUL, mood)
    }

    @Test
    fun `generateInsight references a matched positive word`() {
        val insight = MoodAnalyzer.generateInsight("I feel grateful today", MoodLevel.GOOD)
        assertTrue(insight.contains("grateful"))
    }

    @Test
    fun `generateInsight references a matched negative word`() {
        val insight = MoodAnalyzer.generateInsight("I feel anxious today", MoodLevel.LOW)
        assertTrue(insight.contains("anxious"))
    }

    @Test
    fun `weeklySummary prompts for more data when scores are empty`() {
        assertEquals("Log a few more days to see your weekly mood trend.", MoodAnalyzer.weeklySummary(emptyList()))
    }

    @Test
    fun `weeklySummary reports an upward trend`() {
        val summary = MoodAnalyzer.weeklySummary(listOf(2, 3, 5))
        assertTrue(summary.contains("trending upward"))
    }

    @Test
    fun `weeklySummary reports a downward trend`() {
        val summary = MoodAnalyzer.weeklySummary(listOf(5, 3, 1))
        assertTrue(summary.contains("dipped recently"))
    }

    private val today = LocalDate.of(2026, 12, 7)

    @Test
    fun `currentStreak is zero for an empty list`() {
        assertEquals(0, MoodAnalyzer.currentStreak(emptyList(), today))
    }

    @Test
    fun `currentStreak counts consecutive days ending today`() {
        val dates = listOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, MoodAnalyzer.currentStreak(dates, today))
    }

    @Test
    fun `currentStreak ends yesterday when today is missing`() {
        val dates = listOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, MoodAnalyzer.currentStreak(dates, today))
    }

    @Test
    fun `currentStreak resets at a gap`() {
        val dates = listOf(today, today.minusDays(1), today.minusDays(3), today.minusDays(4))
        assertEquals(2, MoodAnalyzer.currentStreak(dates, today))
    }

    @Test
    fun `currentStreak is zero when the last entry is older than yesterday`() {
        val dates = listOf(today.minusDays(2), today.minusDays(3))
        assertEquals(0, MoodAnalyzer.currentStreak(dates, today))
    }
}
