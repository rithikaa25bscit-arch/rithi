package com.flasha.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flasha.app.data.local.VocabularyImporter
import com.flasha.app.data.remote.DictionaryApiService
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.domain.repository.VocabRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DictionaryUiState(
    val query: String = "",
    val selectedCategory: String = "All",
    val categories: List<String> = listOf("All"),
    val groupedWords: Map<Char, List<VocabWord>> = emptyMap(),
    val suggestions: List<VocabWord> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val totalResults: Int = 0,
    val selectedWord: VocabWord? = null,
    val isApiSearching: Boolean = false,
    val statusMessage: String? = null
)

class DictionaryViewModel(
    private val vocabRepository: VocabRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _selectedWordId = MutableStateFlow<Long?>(null)
    private val _apiState = MutableStateFlow(Pair(false, null as String?))

    val uiState: StateFlow<DictionaryUiState> = combine(
        vocabRepository.observeAllWords(),
        vocabRepository.observeSearchHistory(),
        _query,
        _selectedCategory,
        combine(_selectedWordId, _apiState) { wordId, api -> wordId to api }
    ) { allWords, history, query, category, extra ->
        val (selectedWordId, api) = extra
        val categories = listOf("All") + allWords.map { it.category }.distinct().sorted()
        val cleanQuery = query.trim().lowercase()

        val filtered = allWords.filter { word ->
            val matchesCategory = category == "All" || word.category == category
            val matchesQuery = cleanQuery.isBlank() ||
                word.word.lowercase().contains(cleanQuery) ||
                word.meaning.lowercase().contains(cleanQuery) ||
                word.definition.lowercase().contains(cleanQuery) ||
                word.synonyms.lowercase().contains(cleanQuery) ||
                word.antonyms.lowercase().contains(cleanQuery) ||
                word.category.lowercase().contains(cleanQuery)
            matchesCategory && matchesQuery
        }.sortedBy { it.word.lowercase() }

        val suggestions = if (cleanQuery.isBlank()) {
            emptyList()
        } else {
            allWords
                .filter { it.word.lowercase().startsWith(cleanQuery) || it.word.lowercase().contains(cleanQuery) }
                .take(5)
        }

        val grouped = filtered.groupBy { it.word.firstOrNull()?.uppercaseChar() ?: '#' }
            .toSortedMap()

        DictionaryUiState(
            query = query,
            selectedCategory = category,
            categories = categories,
            groupedWords = grouped,
            suggestions = suggestions,
            searchHistory = history,
            totalResults = filtered.size,
            selectedWord = allWords.find { it.id == selectedWordId },
            isApiSearching = api.first,
            statusMessage = api.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DictionaryUiState()
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        _apiState.update { it.copy(second = null) }
    }

    fun submitSearch(query: String = _query.value) {
        val clean = query.trim()
        if (clean.isBlank()) return
        _query.value = clean
        viewModelScope.launch {
            vocabRepository.recordSearch(clean)
        }
    }

    fun clearQuery() {
        _query.value = ""
        _apiState.update { it.copy(second = null) }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectWord(word: VocabWord?) {
        _selectedWordId.value = word?.id
        if (word != null) {
            viewModelScope.launch {
                vocabRepository.recordSearch(word.word)
            }
        }
    }

    fun removeHistoryEntry(entry: String) {
        viewModelScope.launch {
            vocabRepository.deleteSearchEntry(entry)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            vocabRepository.clearSearchHistory()
        }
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

    fun addCustomWord(
        word: String,
        partOfSpeech: String,
        meaning: String,
        definition: String,
        synonyms: String,
        antonyms: String,
        example: String,
        category: String,
        phonetic: String = "",
        difficulty: Int = 2
    ) {
        val cleanWord = word.trim().replaceFirstChar { it.uppercase() }
        if (cleanWord.isBlank() || meaning.isBlank()) return
        viewModelScope.launch {
            vocabRepository.addWord(
                VocabWord(
                    id = 0L,
                    word = cleanWord,
                    phonetic = phonetic.trim(),
                    partOfSpeech = partOfSpeech.trim(),
                    meaning = meaning.trim(),
                    definition = definition.trim().ifBlank { meaning.trim() },
                    synonyms = synonyms.trim(),
                    antonyms = antonyms.trim(),
                    exampleSentence = example.trim(),
                    category = category.trim().ifBlank { "Custom" },
                    difficulty = difficulty.coerceIn(1, 3),
                    isLearned = false,
                    isFavorite = false,
                    lastStudiedAt = 0L
                )
            )
            _apiState.value = false to "Added \"$cleanWord\" to your local dictionary."
        }
    }

    fun importBundledExpansionPack(context: Context) {
        viewModelScope.launch {
            _apiState.value = true to null
            val result = VocabularyImporter.loadBundledExpansionPack(context)
            if (result.errorMessage != null) {
                _apiState.value = false to result.errorMessage
            } else {
                vocabRepository.importWords(result.words)
                val skippedNote = if (result.skippedCount > 0) " (${result.skippedCount} skipped)" else ""
                _apiState.value = false to "Offline pack imported: ${result.words.size} words ready$skippedNote."
            }
        }
    }

    fun importFromJson(rawJson: String) {
        viewModelScope.launch {
            _apiState.value = true to null
            val result = VocabularyImporter.parseJsonDataset(rawJson)
            if (result.errorMessage != null) {
                _apiState.value = false to result.errorMessage
            } else if (result.words.isEmpty()) {
                _apiState.value = false to "No valid entries found (each item needs a word and meaning/definition)."
            } else {
                vocabRepository.importWords(result.words)
                val skippedNote = if (result.skippedCount > 0) " (${result.skippedCount} skipped)" else ""
                _apiState.value = false to "Imported ${result.words.size} words into Room$skippedNote."
            }
        }
    }

    fun lookupOnlineAndSave(rawWord: String) {
        val clean = rawWord.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _apiState.value = true to null
            val result = DictionaryApiService.fetchWordDefinition(clean)
            result.fold(
                onSuccess = { fetched ->
                    vocabRepository.addWord(fetched)
                    vocabRepository.recordSearch(fetched.word)
                    _apiState.value = false to "Imported \"${fetched.word}\" from dictionary API."
                },
                onFailure = { error ->
                    _apiState.value = false to (error.message ?: "Offline or word unavailable online. Add it manually using +.")
                }
            )
        }
    }
}
