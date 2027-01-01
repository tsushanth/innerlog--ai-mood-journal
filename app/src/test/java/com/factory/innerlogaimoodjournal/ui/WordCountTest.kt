package com.factory.innerlogaimoodjournal.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class WordCountTest {

    @Test
    fun `empty and blank text have zero words`() {
        assertEquals(0, wordCount(""))
        assertEquals(0, wordCount("   \n\t  "))
        assertEquals("0 words", wordCountLabel(""))
    }

    @Test
    fun `extra whitespace is ignored`() {
        assertEquals(3, wordCount("  one   two\t three  "))
    }

    @Test
    fun `line breaks separate words`() {
        assertEquals(4, wordCount("first line\nsecond\r\n\nline"))
    }

    @Test
    fun `label uses singular for exactly one word`() {
        assertEquals("1 word", wordCountLabel("  hello "))
        assertEquals("2 words", wordCountLabel("hello world"))
    }
}
