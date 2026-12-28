package com.flasha.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flasha.app.data.datastore.SessionPreferences
import com.flasha.app.data.local.dao.CompletedSentenceDao
import com.flasha.app.data.local.dao.DailyChallengeDao
import com.flasha.app.data.local.entity.CompletedSentenceEntity
import com.flasha.app.data.local.entity.DailyChallengeHistoryEntity
import com.flasha.app.domain.model.CategoryProgress
import com.flasha.app.domain.model.DailyChallenge
import com.flasha.app.domain.model.LearningMode
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.domain.repository.VocabRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class HomeDashboardUiState(
    val allWords: List<VocabWord> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<VocabWord> = emptyList(),
    val wordOfDay: VocabWord? = null,
    val dailyGoalTarget: Int = 8,
    val learnedCount: Int = 0,
    val favoriteCount: Int = 0,
    val totalCount: Int = 0,
    val streakDays: Int = 0,
    val categories: List<CategoryProgress> = emptyList(),
    val continueLearning: List<VocabWord> = emptyList(),
    val dailyChallenge: DailyChallenge? = null,
    val selectedChallengeOption: String? = null,
    val challengeAnsweredCorrectly: Boolean? = null
) {
    val dailyGoalProgress: Float
        get() = if (dailyGoalTarget == 0) 0f else (learnedCount.toFloat() / dailyGoalTarget.toFloat()).coerceIn(0f, 1f)

    val masteryPercent: Int
        get() = if (totalCount == 0) 0 else ((learnedCount * 100f) / totalCount).toInt()
}

class HomeViewModel(
    private val vocabRepository: VocabRepository,
    private val sessionPreferences: SessionPreferences,
    private val completedSentenceDao: CompletedSentenceDao,
    private val dailyChallengeDao: DailyChallengeDao
) : ViewModel() {

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val dailyChallengeHistory: StateFlow<List<DailyChallengeHistoryEntity>> =
        dailyChallengeDao.observeHistory()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayChallengeCompletion: StateFlow<DailyChallengeHistoryEntity?> =
        dailyChallengeDao.observeByDate(todayDateKey)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun saveDailyChallengeResult(score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            dailyChallengeDao.insertIfAbsent(
                DailyChallengeHistoryEntity(
                    dateKey = todayDateKey,
                    score = score,
                    totalQuestions = totalQuestions
                )
            )
        }
    }

    val completedSentences: StateFlow<List<CompletedSentenceEntity>> =
        completedSentenceDao.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveCompletedSentence(word: VocabWord, sentence: String) {
        val clean = sentence.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            completedSentenceDao.insert(
                CompletedSentenceEntity(
                    wordId = word.id,
                    word = word.word,
                    sentence = clean
                )
            )
            if (!word.isLearned) {
                vocabRepository.setLearned(word.id, true)
            }
        }
    }

    fun deleteCompletedSentence(id: Long) {
        viewModelScope.launch {
            completedSentenceDao.deleteById(id)
        }
    }

    private val _searchQuery = MutableStateFlow("")
    private val _selectedChallengeOption = MutableStateFlow<String?>(null)
    private val _challengeCorrect = MutableStateFlow<Boolean?>(null)

    val savedFlashcardIndex: StateFlow<Int> = sessionPreferences.flashcardIndexFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val savedFlashcardShuffled: StateFlow<Boolean> = sessionPreferences.flashcardShuffledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val savedLearningModeId: StateFlow<String> = sessionPreferences.learningModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningMode.ALL.id)

    val savedDifficultyFilter: StateFlow<Int> = sessionPreferences.difficultyFilterFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun saveFlashcardProgress(index: Int, shuffled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.saveFlashcardProgress(index, shuffled)
        }
    }

    fun selectLearningMode(mode: LearningMode, difficultyFilter: Int) {
        viewModelScope.launch {
            sessionPreferences.saveLearningMode(mode.id, difficultyFilter)
        }
    }

    fun filterWordsForMode(
        words: List<VocabWord>,
        mode: LearningMode,
        difficultyFilter: Int
    ): List<VocabWord> {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val byMode = when (mode) {
            LearningMode.ALL -> words
            LearningMode.BEGINNER -> words.filter { it.difficulty == 1 }
            LearningMode.INTERMEDIATE -> words.filter { it.difficulty == 2 }
            LearningMode.ADVANCED -> words.filter { it.difficulty == 3 }
            LearningMode.DAILY_VOCABULARY -> {
                if (words.isEmpty()) emptyList()
                else words.sortedBy { (it.id * 29 + dayOfYear) % 97 }.take(8)
            }
            LearningMode.REVISION -> words.filter { it.isLearned }
            LearningMode.RANDOM_WORD -> words.shuffled(java.util.Random(dayOfYear.toLong()))
        }
        return if (difficultyFilter in 1..3 &&
            mode !in setOf(LearningMode.BEGINNER, LearningMode.INTERMEDIATE, LearningMode.ADVANCED)
        ) {
            byMode.filter { it.difficulty == difficultyFilter }
        } else {
            byMode
        }
    }

    init {
        viewModelScope.launch {
            vocabRepository.ensureSeeded()
        }
    }

    val uiState: StateFlow<HomeDashboardUiState> = combine(
        vocabRepository.observeAllWords(),
        sessionPreferences.dailyGoalFlow,
        _searchQuery,
        _selectedChallengeOption,
        _challengeCorrect
    ) { words, dailyGoalTarget, query, selectedOption, isCorrect ->
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val wordOfDay = if (words.isNotEmpty()) words[dayOfYear % words.size] else null

        val cleanQuery = query.trim().lowercase()
        val searchResults = if (cleanQuery.isBlank()) {
            emptyList()
        } else {
            words.filter {
                it.word.lowercase().contains(cleanQuery) ||
                    it.meaning.lowercase().contains(cleanQuery) ||
                    it.category.lowercase().contains(cleanQuery)
            }
        }

        val learnedCount = words.count { it.isLearned }
        val favoriteCount = words.count { it.isFavorite }

        val categories = words
            .groupBy { it.category }
            .map { (name, list) ->
                CategoryProgress(
                    name = name,
                    totalCount = list.size,
                    learnedCount = list.count { it.isLearned }
                )
            }
            .sortedBy { it.name }

        val continueLearning = words
            .filter { !it.isLearned }
            .sortedWith(compareBy<VocabWord> { it.difficulty }.thenBy { it.word })
            .take(4)

        val streakDays = computeStreakDays(words)
        val dailyChallenge = buildDailyChallenge(words, dayOfYear)

        HomeDashboardUiState(
            allWords = words,
            searchQuery = query,
            searchResults = searchResults,
            wordOfDay = wordOfDay,
            dailyGoalTarget = dailyGoalTarget.coerceAtLeast(1),
            learnedCount = learnedCount,
            favoriteCount = favoriteCount,
            totalCount = words.size,
            streakDays = streakDays,
            categories = categories,
            continueLearning = continueLearning,
            dailyChallenge = dailyChallenge,
            selectedChallengeOption = selectedOption,
            challengeAnsweredCorrectly = isCorrect
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeDashboardUiState()
    )

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun toggleLearned(word: VocabWord) {
        viewModelScope.launch {
            vocabRepository.setLearned(word.id, !word.isLearned)
        }
    }

    fun toggleFavorite(word: VocabWord) {
        viewModelScope.launch {
            vocabRepository.setFavorite(word.id, !word.isFavorite)
        }
    }

    fun submitDailyChallenge(option: String) {
        val challenge = uiState.value.dailyChallenge ?: return
        val correct = option == challenge.correctMeaning
        _selectedChallengeOption.value = option
        _challengeCorrect.value = correct
        if (correct && !challenge.word.isLearned) {
            viewModelScope.launch {
                vocabRepository.setLearned(challenge.word.id, true)
            }
        }
    }

    fun resetDailyChallenge() {
        _selectedChallengeOption.value = null
        _challengeCorrect.value = null
    }

    private fun computeStreakDays(words: List<VocabWord>): Int {
        val studiedTimestamps = words.map { it.lastStudiedAt }.filter { it > 0L }
        if (studiedTimestamps.isEmpty()) return 0
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val uniqueDays = studiedTimestamps.map { TimeUnit.MILLISECONDS.toDays(it) }.toSet()
        var streak = 0
        var day = today
        while (uniqueDays.contains(day)) {
            streak++
            day--
        }
        return if (streak == 0 && uniqueDays.isNotEmpty()) 1 else streak
    }

    private fun buildDailyChallenge(words: List<VocabWord>, dayOfYear: Int): DailyChallenge? {
        if (words.size < 4) return null
        val candidates = words.filter { !it.isLearned }.ifEmpty { words }
        val target = candidates[dayOfYear % candidates.size]
        val distractors = words
            .filter { it.id != target.id }
            .sortedBy { (it.id * 31 + dayOfYear) % 97 }
            .take(3)
            .map { it.meaning }
        val options = (distractors + target.meaning).sortedBy { it.hashCode() xor dayOfYear }
        return DailyChallenge(
            word = target,
            options = options,
            correctMeaning = target.meaning
        )
    }
}
