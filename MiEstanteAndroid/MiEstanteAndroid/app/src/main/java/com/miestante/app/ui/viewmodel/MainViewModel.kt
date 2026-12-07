package com.miestante.app.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miestante.app.data.local.AppDatabase
import com.miestante.app.data.local.BookEntity
import com.miestante.app.data.local.ReadingSessionEntity
import com.miestante.app.data.preferences.GoalsPreferences
import com.miestante.app.data.preferences.ReadingGoals
import com.miestante.app.data.repository.ReadingRepository
import com.miestante.app.util.BackupHelper
import com.miestante.app.util.ImageStorageHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class ShelfFilter { ALL, READING, COMPLETED }

data class DailyBarData(
    val label: String,
    val date: LocalDate,
    val pages: Int
)

data class StatsUiState(
    val weeklyPagesRead: Int = 0,
    val monthlyPagesRead: Int = 0,
    val weeklyGoal: Int = 150,
    val monthlyGoal: Int = 600,
    val streakDays: Int = 0,
    val completedBooksCount: Int = 0,
    val weeklyBars: List<DailyBarData> = emptyList(),
    val weekOffset: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = ReadingRepository(db.readingDao())
    private val goalsPrefs = GoalsPreferences(application)

    private val _filter = MutableStateFlow(ShelfFilter.ALL)
    val filter: StateFlow<ShelfFilter> = _filter.asStateFlow()

    private val _weekOffset = MutableStateFlow(0)
    val weekOffset: StateFlow<Int> = _weekOffset.asStateFlow()

    val books: StateFlow<List<BookEntity>> = combine(
        repository.observeAllBooks(),
        _filter
    ) { allBooks, currentFilter ->
        when (currentFilter) {
            ShelfFilter.ALL -> allBooks
            ShelfFilter.READING -> allBooks.filter { !it.isCompleted }
            ShelfFilter.COMPLETED -> allBooks.filter { it.isCompleted }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statsState: StateFlow<StatsUiState> = combine(
        repository.observeAllSessions(),
        repository.observeAllBooks(),
        goalsPrefs.goalsFlow,
        _weekOffset
    ) { sessions, allBooks, goals, offset ->
        computeStats(sessions, allBooks, goals, offset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun setFilter(newFilter: ShelfFilter) {
        _filter.value = newFilter
    }

    fun changeWeekOffset(delta: Int) {
        _weekOffset.value = (_weekOffset.value + delta).coerceAtMost(0)
    }

    fun observeBook(bookId: Long): Flow<BookEntity?> = repository.observeBookById(bookId)

    fun observeBookSessions(bookId: Long): Flow<List<ReadingSessionEntity>> =
        repository.observeSessionsForBook(bookId)

    fun addBook(title: String, totalPages: Int, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.addBook(title, totalPages)
            onCreated(id)
        }
    }

    fun assignCoverFromUri(bookId: Long, uri: Uri) {
        viewModelScope.launch {
            val localPath = ImageStorageHelper.saveCoverToInternalStorage(getApplication(), uri)
            if (localPath != null) {
                repository.updateCoverPath(bookId, localPath)
            }
        }
    }

    fun logReading(bookId: Long, value: Int, isAbsolutePage: Boolean) {
        viewModelScope.launch {
            repository.logPages(bookId, value, isAbsolutePage)
        }
    }

    fun updateNotes(bookId: Long, notes: String) {
        viewModelScope.launch {
            repository.updateNotes(bookId, notes)
        }
    }

    fun updateBookDetails(bookId: Long, title: String, totalPages: Int) {
        viewModelScope.launch {
            repository.updateBookDetails(bookId, title, totalPages)
        }
    }

    fun toggleCompleted(book: BookEntity) {
        viewModelScope.launch {
            repository.toggleCompleted(book)
        }
    }

    fun deleteBook(book: BookEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteBook(book)
            onDeleted()
        }
    }

    fun deleteSession(session: ReadingSessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }

    fun updateGoals(weekly: Int, monthly: Int) {
        viewModelScope.launch {
            goalsPrefs.updateGoals(weekly, monthly)
        }
    }

    suspend fun generateBackupJson(): String {
        val books = repository.getAllBooksOnce()
        val sessions = repository.getAllSessionsOnce()
        return BackupHelper.exportToJson(books, sessions)
    }

    fun restoreFromJson(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val (books, sessions) = BackupHelper.importFromJson(json)
                repository.restoreBackup(books, sessions)
                onResult(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }

    private fun computeStats(
        sessions: List<ReadingSessionEntity>,
        books: List<BookEntity>,
        goals: ReadingGoals,
        weekOffset: Int
    ): StatsUiState {
        val today = LocalDate.now()
        val currentMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val targetMonday = currentMonday.plusWeeks(weekOffset.toLong())
        val firstOfMonth = today.withDayOfMonth(1)

        val pagesByDate = sessions.groupBy { it.date }
            .mapValues { entry -> entry.value.sumOf { it.pagesRead } }

        val dayLabels = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
        val weeklyBars = (0..6).map { i ->
            val d = targetMonday.plusDays(i.toLong())
            DailyBarData(
                label = dayLabels[i],
                date = d,
                pages = pagesByDate[d.toString()] ?: 0
            )
        }

        val currentWeekTotal = (0..6).sumOf { i ->
            val d = currentMonday.plusDays(i.toLong())
            pagesByDate[d.toString()] ?: 0
        }

        val monthlyTotal = sessions
            .filter {
                val parsed = runCatching { LocalDate.parse(it.date) }.getOrNull()
                parsed != null && !parsed.isBefore(firstOfMonth) && !parsed.isAfter(today)
            }
            .sumOf { it.pagesRead }

        var streak = 0
        var checkDate = if ((pagesByDate[today.toString()] ?: 0) > 0) today else today.minusDays(1)
        while ((pagesByDate[checkDate.toString()] ?: 0) > 0) {
            streak++
            checkDate = checkDate.minusDays(1)
        }

        return StatsUiState(
            weeklyPagesRead = currentWeekTotal,
            monthlyPagesRead = monthlyTotal,
            weeklyGoal = goals.weeklyGoalPages,
            monthlyGoal = goals.monthlyGoalPages,
            streakDays = streak,
            completedBooksCount = books.count { it.isCompleted },
            weeklyBars = weeklyBars,
            weekOffset = weekOffset
        )
    }
}
