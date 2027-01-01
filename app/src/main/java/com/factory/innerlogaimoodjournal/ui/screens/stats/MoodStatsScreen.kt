package com.factory.innerlogaimoodjournal.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.factory.innerlogaimoodjournal.data.model.MoodLevel
import com.factory.innerlogaimoodjournal.ui.currentApp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** Spoken description of one weekly chart bar, e.g. "Monday, Good" or "Monday, no mood logged". */
internal fun barDescription(date: LocalDate, score: Int, locale: Locale = Locale.getDefault()): String {
    val day = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    val mood = if (score > 0) MoodLevel.fromScore(score).label else "no mood logged"
    return "$day, $mood"
}

/** Spoken description of one 30-day breakdown row, e.g. "Good, 8 days". */
internal fun moodCountDescription(mood: MoodLevel, count: Int): String =
    "${mood.label}, $count ${if (count == 1) "day" else "days"}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodStatsScreen() {
    val app = currentApp()
    val viewModel: MoodStatsViewModel = viewModel(factory = viewModelFactory {
        initializer { MoodStatsViewModel(app.moodRepository) }
    })
    val entries by viewModel.weeklyEntries.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val streak by viewModel.streak.collectAsState()
    val monthlyCounts by viewModel.monthlyCounts.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Insights") }) }) { padding ->
        if (entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.Insights,
                    contentDescription = null,
                    modifier = Modifier.height(48.dp).width(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Not enough data yet",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Log a few moods to see your stats",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (streak > 0) "$streak-day streak" else "Start a streak today",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(24.dp))

            Text("This week", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val byDate = entries.associateBy { it.date }
                val today = LocalDate.now()
                for (i in 6 downTo 0) {
                    val date = today.minusDays(i.toLong())
                    val moodEntry = byDate[date]
                    val score = moodEntry?.moodScore ?: 0
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clearAndSetSemantics {
                            contentDescription = barDescription(date, score)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height((score * 22).dp.coerceAtLeast(6.dp))
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (score > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(summary, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Last 30 days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val total = monthlyCounts.values.sum()
                    MoodLevel.entries.reversed().forEach { mood ->
                        val count = monthlyCounts[mood] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clearAndSetSemantics { contentDescription = moodCountDescription(mood, count) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(mood.emoji, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(8.dp))
                            Text(mood.label, modifier = Modifier.width(56.dp), style = MaterialTheme.typography.bodyMedium)
                            LinearProgressIndicator(
                                progress = { if (total > 0) count.toFloat() / total else 0f },
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            )
                            Text("$count", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Recent moods", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            entries.sortedByDescending { it.date }.forEach { entry ->
                val mood = MoodLevel.fromScore(entry.moodScore)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mood.emoji, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(entry.date.format(DateTimeFormatter.ofPattern("EEEE, MMM d")), style = MaterialTheme.typography.bodyLarge)
                        if (entry.note.isNotBlank()) {
                            Text(entry.note, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
