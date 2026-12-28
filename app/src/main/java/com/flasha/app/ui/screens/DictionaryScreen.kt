package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.components.FlashaTextField
import com.flasha.app.ui.viewmodel.DictionaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    dictionaryViewModel: DictionaryViewModel,
    onNavigateBack: () -> Unit,
    onOpenWordDetail: (Long) -> Unit = {}
) {
    val state by dictionaryViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Dictionary", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${state.totalResults} words • A–Z",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = "Expand or import vocabulary dataset",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add word")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            FlashaResponsiveContainer(maxWidth = 680.dp) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Search bar with Clear button
                    OutlinedTextField(
                        value = state.query,
                        onValueChange = dictionaryViewModel::onQueryChange,
                        placeholder = { Text("Search word, meaning, synonym, or antonym...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (state.query.isNotBlank()) {
                                IconButton(onClick = dictionaryViewModel::clearQuery) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { dictionaryViewModel.submitSearch() }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    )

                    // Status banner for custom word add / API lookup
                    state.statusMessage?.let { msg ->
                        FlashaStatusBanner(
                            message = msg,
                            isError = false,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                        )
                    }

                    // Live suggestions while typing
                    AnimatedVisibility(visible = state.query.isNotBlank() && state.suggestions.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.suggestions, key = { "sug_${it.id}" }) { suggestion ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.clickable {
                                        dictionaryViewModel.submitSearch(suggestion.word)
                                        dictionaryViewModel.selectWord(suggestion)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = suggestion.word,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Recent search history when search bar is empty
                    AnimatedVisibility(visible = state.query.isBlank() && state.searchHistory.isNotEmpty()) {
                        Column(modifier = Modifier.padding(top = 2.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Recent searches",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = dictionaryViewModel::clearHistory) {
                                    Text("Clear all", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(state.searchHistory, key = { "hist_$it" }) { entry ->
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                        modifier = Modifier.clickable {
                                            dictionaryViewModel.submitSearch(entry)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = entry,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove $entry",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { dictionaryViewModel.removeHistoryEntry(entry) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Category chips
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.categories) { category ->
                            FilterChip(
                                selected = state.selectedCategory == category,
                                onClick = { dictionaryViewModel.selectCategory(category) },
                                label = { Text(category) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Alphabetical word list
                    if (state.groupedWords.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FlashaGlassCard {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "No local match for \"${state.query}\"",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Try looking it up via the Dictionary API or add it manually to expand your local dataset.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlashaGradientButton(
                                        text = "Fetch from Dictionary API",
                                        onClick = { dictionaryViewModel.lookupOnlineAndSave(state.query) },
                                        isLoading = state.isApiSearching,
                                        leadingIcon = Icons.Rounded.CloudDownload
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            state.groupedWords.forEach { (letter, wordsInGroup) ->
                                item(key = "header_$letter") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(FlashaGradients.badge),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letter.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = "${wordsInGroup.size} ${if (wordsInGroup.size == 1) "word" else "words"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                items(wordsInGroup, key = { it.id }) { word ->
                                    DictionaryWordCard(
                                        word = word,
                                        onClick = {
                                            dictionaryViewModel.submitSearch(word.word)
                                            onOpenWordDetail(word.id)
                                        },
                                        onToggleFavorite = { dictionaryViewModel.toggleFavorite(word) },
                                        onToggleLearned = { dictionaryViewModel.toggleLearned(word) }
                                    )
                                }
                            }

                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }

    // Word detail bottom sheet
    state.selectedWord?.let { word ->
        ModalBottomSheet(
            onDismissRequest = { dictionaryViewModel.selectWord(null) },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            WordDetailSheetContent(
                word = word,
                onToggleFavorite = { dictionaryViewModel.toggleFavorite(word) },
                onToggleLearned = { dictionaryViewModel.toggleLearned(word) },
                onSynonymTap = { syn ->
                    dictionaryViewModel.selectWord(null)
                    dictionaryViewModel.submitSearch(syn)
                }
            )
        }
    }

    if (showAddDialog) {
        AddCustomWordDialog(
            onDismiss = { showAddDialog = false },
            onSave = { word, pos, meaning, definition, synonyms, antonyms, example, category ->
                dictionaryViewModel.addCustomWord(
                    word = word,
                    partOfSpeech = pos,
                    meaning = meaning,
                    definition = definition,
                    synonyms = synonyms,
                    antonyms = antonyms,
                    example = example,
                    category = category
                )
                showAddDialog = false
            }
        )
    }

    if (showImportDialog) {
        ImportDatasetDialog(
            isLoading = state.isApiSearching,
            onDismiss = { showImportDialog = false },
            onImportOfflinePack = {
                dictionaryViewModel.importBundledExpansionPack(context)
                showImportDialog = false
            },
            onImportJson = { rawJson ->
                dictionaryViewModel.importFromJson(rawJson)
                showImportDialog = false
            }
        )
    }
}

@Composable
private fun DictionaryWordCard(
    word: VocabWord,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = word.word,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = listOf(word.phonetic, word.partOfSpeech, word.category)
                            .filter { it.isNotBlank() }
                            .joinToString("  •  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (word.isFavorite) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = "Save word",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onToggleLearned) {
                        Icon(
                            imageVector = if (word.isLearned) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = "Mark learned",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                text = word.meaning,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (word.synonymList.isNotEmpty()) {
                Text(
                    text = "Synonyms: ${word.synonymList.take(3).joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordDetailSheetContent(
    word: VocabWord,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    onSynonymTap: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 10.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = listOf(word.phonetic, word.partOfSpeech, word.category)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (word.isFavorite) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Rounded.BookmarkBorder
                        },
                        contentDescription = "Save word",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(onClick = onToggleLearned) {
                    Icon(
                        imageVector = if (word.isLearned) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = "Mark learned",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        DetailSection(label = "Meaning", body = word.meaning)
        DetailSection(label = "Definition", body = word.definition)
        DetailSection(
            label = "Example",
            body = "\"${word.exampleSentence}\"",
            italic = true
        )

        if (word.synonymList.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Synonyms",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    word.synonymList.forEach { syn ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.clickable { onSynonymTap(syn) }
                        ) {
                            Text(
                                text = syn,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (word.antonymList.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Antonyms",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.error
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    word.antonymList.forEach { ant ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = ant,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        FlashaGradientButton(
            text = if (word.isLearned) "Learned" else "Mark as Learned",
            onClick = onToggleLearned,
            leadingIcon = Icons.Rounded.CheckCircle
        )
    }
}

@Composable
private fun DetailSection(
    label: String,
    body: String,
    italic: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = body,
            style = if (italic) {
                MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AddCustomWordDialog(
    onDismiss: () -> Unit,
    onSave: (
        word: String,
        pos: String,
        meaning: String,
        definition: String,
        synonyms: String,
        antonyms: String,
        example: String,
        category: String
    ) -> Unit
) {
    var word by rememberSaveable { mutableStateOf("") }
    var pos by rememberSaveable { mutableStateOf("Noun") }
    var meaning by rememberSaveable { mutableStateOf("") }
    var definition by rememberSaveable { mutableStateOf("") }
    var synonyms by rememberSaveable { mutableStateOf("") }
    var antonyms by rememberSaveable { mutableStateOf("") }
    var example by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Custom") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Add to dictionary") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlashaTextField(value = word, onValueChange = { word = it }, label = "Word")
                FlashaTextField(value = pos, onValueChange = { pos = it }, label = "Part of speech")
                FlashaTextField(value = meaning, onValueChange = { meaning = it }, label = "Short meaning")
                FlashaTextField(
                    value = definition,
                    onValueChange = { definition = it },
                    label = "Full definition",
                    singleLine = false,
                    maxLines = 3
                )
                FlashaTextField(
                    value = synonyms,
                    onValueChange = { synonyms = it },
                    label = "Synonyms (comma-separated)"
                )
                FlashaTextField(
                    value = antonyms,
                    onValueChange = { antonyms = it },
                    label = "Antonyms (comma-separated)"
                )
                FlashaTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = "Example sentence",
                    singleLine = false,
                    maxLines = 2
                )
                FlashaTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = "Category"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(word, pos, meaning, definition, synonyms, antonyms, example, category) },
                enabled = word.isNotBlank() && meaning.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save word")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ImportDatasetDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onImportOfflinePack: () -> Unit,
    onImportJson: (String) -> Unit
) {
    var jsonInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Expand Vocabulary Dataset") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Load the bundled offline expansion pack (12 extra words across all categories) or paste a JSON array.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlashaGradientButton(
                    text = "Load Offline Expansion Pack",
                    onClick = onImportOfflinePack,
                    isLoading = isLoading,
                    leadingIcon = Icons.Rounded.CloudDownload
                )

                FlashaTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = "Paste JSON dataset (optional)",
                    placeholder = "[{\"word\":\"...\",\"meaning\":\"...\"}]",
                    singleLine = false,
                    maxLines = 5
                )

                Text(
                    text = "Missing optional fields stay blank — FLASHA never invents definitions or examples.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImportJson(jsonInput) },
                enabled = jsonInput.isNotBlank() && !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Import JSON")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
