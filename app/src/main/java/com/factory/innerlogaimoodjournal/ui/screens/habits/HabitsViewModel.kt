package com.factory.innerlogaimoodjournal.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.factory.innerlogaimoodjournal.data.local.entity.HabitEntity
import com.factory.innerlogaimoodjournal.data.repository.HabitRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class HabitUiState(
    val habit: HabitEntity,
    val completedToday: Boolean,
    val completedThisWeek: Int = 0
)

/** Monday of the week containing [date]; the week runs Monday to [date]. */
internal fun startOfWeek(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

@OptIn(ExperimentalCoroutinesApi::class)
class HabitsViewModel(
    private val habitRepository: HabitRepository,
    private val dateProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val today = MutableStateFlow(dateProvider())

    val habitStates: StateFlow<List<HabitUiState>> = combine(
        habitRepository.getAllHabits(),
        today.flatMapLatest { habitRepository.getCompletionsForDate(it) },
        today.flatMapLatest { habitRepository.getCompletionsBetween(startOfWeek(it), it) }
    ) { habits, todaysCompletions, weekCompletions ->
        habits.map { habit ->
            HabitUiState(
                habit = habit,
                completedToday = todaysCompletions.any { it.habitId == habit.id },
                completedThisWeek = weekCompletions.filter { it.habitId == habit.id }.distinctBy { it.date }.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Re-reads the current date so the list and check-offs follow the day after midnight. */
    fun refreshDate() {
        today.value = dateProvider()
    }

    private fun currentDate(): LocalDate {
        refreshDate()
        return today.value
    }

    fun addHabit(name: String, icon: String, targetDaysPerWeek: Int) {
        val date = currentDate()
        viewModelScope.launch {
            habitRepository.addHabit(
                HabitEntity(name = name, icon = icon, targetDaysPerWeek = targetDaysPerWeek, createdAt = date)
            )
        }
    }

    fun toggleToday(habitId: Long) {
        val date = currentDate()
        viewModelScope.launch {
            habitRepository.toggleCompletion(habitId, date)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
        }
    }
}
