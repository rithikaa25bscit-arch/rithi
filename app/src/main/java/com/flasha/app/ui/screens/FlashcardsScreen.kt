package com.flasha.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.LearningMode
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaOutlinedButton
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.rememberFlashaTts
import com.flasha.app.ui.viewmodel.HomeViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onOpenModes: () -> Unit = {}
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val savedIndex by homeViewModel.savedFlashcardIndex.collectAsStateWithLifecycle()
    val savedShuffled by homeViewModel.savedFlashcardShuffled.collectAsStateWithLifecycle()
    val savedModeId by homeViewModel.savedLearningModeId.collectAsStateWithLifecycle()
    val savedDifficulty by homeViewModel.savedDifficultyFilter.collectAsStateWithLifecycle()
    val (tts, _) = rememberFlashaTts()

    val activeMode = LearningMode.fromId(savedModeId)

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var isShuffled by rememberSaveable { mutableStateOf(false) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(1) }
    var restoredSession by rememberSaveable { mutableStateOf(false) }
    var flipped by rememberSaveable { mutableStateOf(false) }

    // Restore persisted DataStore session position once
    LaunchedEffect(savedIndex, savedShuffled) {
        if (!restoredSession) {
            currentIndex = savedIndex
            isShuffled = savedShuffled
            restoredSession = true
        }
    }

    val modeWords = remember(state.allWords, activeMode, savedDifficulty) {
        homeViewModel.filterWordsForMode(state.allWords, activeMode, savedDifficulty)
            .ifEmpty { state.allWords }
    }

    val orderedWords = remember(modeWords, isShuffled, shuffleSeed) {
        if (!isShuffled) {
            modeWords
        } else {
            modeWords.shuffled(Random(shuffleSeed))
        }
    }

    val safeIndex = if (orderedWords.isEmpty()) 0 else currentIndex.coerceIn(0, orderedWords.lastIndex)
    val currentWord = orderedWords.getOrNull(safeIndex)
    val learnedCount = state.learnedCount
    val totalCount = orderedWords.size
    val sessionProgress = if (totalCount == 0) 0f else (safeIndex + 1).toFloat() / totalCount.toFloat()
    val animatedSessionProgress by animateFloatAsState(
        targetValue = sessionProgress,
        animationSpec = tween(380),
        label = "flashcardSessionProgress"
    )

    val goToIndex: (Int) -> Unit = { target ->
        flipped = false
        val bounded = if (orderedWords.isEmpty()) 0 else ((target % orderedWords.size) + orderedWords.size) % orderedWords.size
        currentIndex = bounded
        homeViewModel.saveFlashcardProgress(bounded, isShuffled)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Flashcards", fontWeight = FontWeight.Bold)
                        Text(
                            text = "$learnedCount of $totalCount learned",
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
                    IconButton(
                        onClick = {
                            flipped = false
                            isShuffled = !isShuffled
                            if (isShuffled) {
                                shuffleSeed++
                            }
                            currentIndex = 0
                            homeViewModel.saveFlashcardProgress(0, isShuffled)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle deck",
                            tint = if (isShuffled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (currentWord != null) {
                        IconButton(onClick = { homeViewModel.toggleFavorite(currentWord) }) {
                            Icon(
                                imageVector = if (currentWord.isFavorite) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = if (currentWord.isFavorite) {
                                    "Remove from favorites"
                                } else {
                                    "Save to favorites"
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
            FlashaResponsiveContainer(maxWidth = 540.dp, contentAlignment = Alignment.Center) {
                if (currentWord == null) {
                    Text(
                        text = "Loading flashcards...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Session progress tracker
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Card ${safeIndex + 1} of $totalCount",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.clickable(onClick = onOpenModes)
                                ) {
                                    Text(
                                        text = if (isShuffled) "${activeMode.title} • Shuffled" else "${activeMode.title} • Change",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { animatedSessionProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        // 3D Flip Card
                        FlipFlashcard(
                            word = currentWord,
                            flipped = flipped,
                            onFlip = { flipped = !flipped },
                            onListen = { tts.speak(currentWord.word, 1.0f) }
                        )

                        // Mark as Learned + Favorite controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FlashaOutlinedButton(
                                text = if (currentWord.isFavorite) "Saved" else "Favorite",
                                onClick = { homeViewModel.toggleFavorite(currentWord) },
                                leadingIcon = if (currentWord.isFavorite) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            FlashaGradientButton(
                                text = if (currentWord.isLearned) "Learned" else "Mark Learned",
                                onClick = { homeViewModel.toggleLearned(currentWord) },
                                leadingIcon = Icons.Rounded.CheckCircle,
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        // Previous / Next navigation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FlashaOutlinedButton(
                                text = "Previous",
                                onClick = { goToIndex(safeIndex - 1) },
                                leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                                modifier = Modifier.weight(1f)
                            )
                            FlashaOutlinedButton(
                                text = "Next",
                                onClick = { goToIndex(safeIndex + 1) },
                                leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = "Session progress is saved automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlipFlashcard(
    word: VocabWord,
    flipped: Boolean,
    onFlip: () -> Unit,
    onListen: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "cardFlipRotation"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFlip
            )
    ) {
        if (rotation <= 90f) {
            // FRONT FACE
            FlashaHeroBanner(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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

                        IconButton(onClick = onListen) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen to pronunciation",
                                tint = Color.White
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        if (word.phonetic.isNotBlank()) {
                            Text(
                                text = word.phonetic,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Tap card to flip",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        } else {
            // BACK FACE (mirrored so text reads forward)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                FlashaGlassCard(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 26.dp,
                    contentPadding = 22.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = word.word,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = word.partOfSpeech,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Meaning",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = word.meaning,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (word.definition.isNotBlank() && word.definition != word.meaning) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Definition",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = word.definition,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "\"${word.exampleSentence}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        if (word.synonymList.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Synonyms",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    word.synonymList.forEach { syn ->
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = syn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
