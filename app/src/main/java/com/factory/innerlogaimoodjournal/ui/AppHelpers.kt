package com.factory.innerlogaimoodjournal.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.factory.innerlogaimoodjournal.InnerLogApplication

@Composable
fun currentApp(): InnerLogApplication {
    val context = LocalContext.current
    return context.applicationContext as InnerLogApplication
}

private val whitespace = Regex("\\s+")

/** Counts words separated by any whitespace, ignoring blank segments. */
fun wordCount(text: String): Int = text.split(whitespace).count { it.isNotBlank() }

/** "1 word" for exactly one word, otherwise "N words". */
fun wordCountLabel(text: String): String {
    val count = wordCount(text)
    return if (count == 1) "1 word" else "$count words"
}
