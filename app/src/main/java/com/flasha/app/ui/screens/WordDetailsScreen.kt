package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaOutlinedButton
import com.flasha.app.ui.components.FlashaPronunciationControls
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.rememberFlashaTtsWithState
import com.flasha.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordDetailsScreen(
    wordId: Long,
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onSearchRelatedWord: (String) -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val word = state.allWords.find { it.id == wordId }
    val (tts, ttsState) = rememberFlashaTtsWithState()
    val isSpeaking = ttsState.isSpeaking

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("Word Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (word != null) {
                        IconButton(onClick = { homeViewModel.toggleFavorite(word) }) {
                            Icon(
                                imageVector = if (word.isFavorite) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = if (word.isFavorite) {
                                    "Remove from favorites"
                                } else {
                                    "Add to favorites"
                                },
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            if (word == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Word not found.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                FlashaResponsiveContainer(maxWidth = 640.dp) {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 16 }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Hero word header with phonetic & TextToSpeech buttons
                            FlashaHeroBanner {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = word.partOfSpeech.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = word.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = word.word,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White
                                        )
                                        if (word.phonetic.isNotBlank()) {
                                            Text(
                                                text = word.phonetic,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White.copy(alpha = 0.88f)
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White,
                                            modifier = Modifier.clickable {
                                                if (isSpeaking && ttsState.activeLabel == "Word") {
                                                    tts.stop()
                                                } else {
                                                    tts.speak(word.word, speechRate = ttsState.speechRate, label = "Word")
                                                }
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isSpeaking && ttsState.activeLabel == "Word") {
                                                        Icons.Rounded.GraphicEq
                                                    } else {
                                                        Icons.AutoMirrored.Rounded.VolumeUp
                                                    },
                                                    contentDescription = "Pronounce word",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = if (isSpeaking && ttsState.activeLabel == "Word") "Stop" else "Listen",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier.clickable {
                                                tts.speak(word.word, speechRate = 0.65f, label = "Word")
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.SlowMotionVideo,
                                                    contentDescription = "Pronounce slowly",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Slow",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Pronunciation studio card: Play/Stop + Speech speed for Word, Definition, Example
                            FlashaGlassCard(contentPadding = 16.dp, cornerRadius = 20.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Pronunciation Controls",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    FlashaPronunciationControls(
                                        ttsController = tts,
                                        ttsState = ttsState,
                                        wordText = word.word,
                                        definitionText = word.definition.ifBlank { word.meaning },
                                        exampleText = word.exampleSentence
                                    )
                                }
                            }

                            // Multiple Meanings & Definitions
                            val meanings = remember(word.id, word.meaning, word.definition) {
                                buildMeaningsList(word)
                            }
                            FlashaGlassCard(contentPadding = 20.dp, cornerRadius = 22.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Meanings & Definitions",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    meanings.forEachIndexed { index, entry ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = entry.first,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = entry.second,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Example sentence card with listen button
                            FlashaGlassCard(contentPadding = 20.dp, cornerRadius = 22.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Example Usage",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        IconButton(
                                            onClick = {
                                                if (isSpeaking && ttsState.activeLabel == "Example") {
                                                    tts.stop()
                                                } else {
                                                    tts.speak(
                                                        text = word.exampleSentence,
                                                        speechRate = ttsState.speechRate,
                                                        label = "Example"
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking && ttsState.activeLabel == "Example") {
                                                    Icons.Rounded.GraphicEq
                                                } else {
                                                    Icons.AutoMirrored.Rounded.VolumeUp
                                                },
                                                contentDescription = "Read example",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "\"${word.exampleSentence}\"",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Synonyms & Antonyms
                            if (word.synonymList.isNotEmpty() || word.antonymList.isNotEmpty()) {
                                FlashaGlassCard(contentPadding = 20.dp, cornerRadius = 22.dp) {
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        if (word.synonymList.isNotEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "Synonyms",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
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
                                                            modifier = Modifier.clickable {
                                                                onSearchRelatedWord(syn)
                                                            }
                                                        ) {
                                                            Text(
                                                                text = syn,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                modifier = Modifier.padding(
                                                                    horizontal = 12.dp,
                                                                    vertical = 6.dp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (word.antonymList.isNotEmpty()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "Antonyms",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    word.antonymList.forEach { ant ->
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                                                            border = BorderStroke(
                                                                1.dp,
                                                                MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                                            ),
                                                            modifier = Modifier.clickable {
                                                                onSearchRelatedWord(ant)
                                                            }
                                                        ) {
                                                            Text(
                                                                text = ant,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                                modifier = Modifier.padding(
                                                                    horizontal = 12.dp,
                                                                    vertical = 6.dp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FlashaOutlinedButton(
                                    text = if (word.isFavorite) "Saved" else "Favorite",
                                    onClick = { homeViewModel.toggleFavorite(word) },
                                    leadingIcon = if (word.isFavorite) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                    contentColor = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                FlashaGradientButton(
                                    text = if (word.isLearned) "Learned" else "Mark Learned",
                                    onClick = { homeViewModel.toggleLearned(word) },
                                    leadingIcon = Icons.Rounded.CheckCircle,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun buildMeaningsList(word: VocabWord): List<Pair<String, String>> {
    val list = mutableListOf<Pair<String, String>>()
    list.add("Core meaning (${word.partOfSpeech})" to word.meaning)
    if (word.definition.isNotBlank() && word.definition != word.meaning) {
        list.add("Detailed definition" to word.definition)
    }
    return list
}
