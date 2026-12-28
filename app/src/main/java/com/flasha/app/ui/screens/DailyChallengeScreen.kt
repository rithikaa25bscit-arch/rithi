package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.viewmodel.HomeViewModel
import kotlin.random.Random

private data class DailyChallengeItem(
    val categoryLabel: String,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val sourceWord: VocabWord
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val todayCompletion by homeViewModel.todayChallengeCompletion.collectAsStateWithLifecycle()
    val history by homeViewModel.dailyChallengeHistory.collectAsStateWithLifecycle()
    val dateKey = homeViewModel.todayDateKey

    val questions = remember(state.allWords, dateKey) {
        buildDailyChallengeSet(state.allWords, dateKey)
    }

    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<String?>(null) }
    var locked by rememberSaveable { mutableStateOf(false) }

    val total = questions.size
    val current = questions.getOrNull(questionIndex)
    val progress = if (total == 0) 0f else (questionIndex + if (selectedOption != null) 1 else 0).toFloat() / total.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(380),
        label = "dailyChallengeProgress"
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Daily Challenge", fontWeight = FontWeight.Bold)
                        Text(
                            text = dateKey,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
            FlashaResponsiveContainer(maxWidth = 620.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (todayCompletion != null) {
                        // Locked completed state preventing accidental repetition
                        val completed = todayCompletion!!
                        val percent = if (completed.totalQuestions == 0) 0 else (completed.score * 100) / completed.totalQuestions
                        FlashaHeroBanner {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "COMPLETED TODAY",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(44.dp)
                                )

                                Text(
                                    text = "${completed.score} / ${completed.totalQuestions} Correct",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "$percent% accuracy • Come back tomorrow for a fresh set!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (current != null) {
                        // Active 5-question daily challenge
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${questionIndex + 1} of $total  •  Score: $score",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = current.categoryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }

                        FlashaHeroBanner {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = current.categoryLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = current.prompt,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            current.options.forEach { option ->
                                val isSelected = selectedOption == option
                                val isCorrect = option == current.correctAnswer
                                val answered = selectedOption != null

                                val bg = when {
                                    answered && isCorrect -> Color(0xFFDCFCE7)
                                    answered && isSelected && !isCorrect ->
                                        MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val fg = when {
                                    answered && isCorrect -> Color(0xFF166534)
                                    answered && isSelected && !isCorrect ->
                                        MaterialTheme.colorScheme.onErrorContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !locked) {
                                            if (locked) return@clickable
                                            locked = true
                                            selectedOption = option
                                            if (isCorrect) {
                                                score++
                                                if (!current.sourceWord.isLearned) {
                                                    homeViewModel.toggleLearned(current.sourceWord)
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = bg),
                                    border = BorderStroke(
                                        1.dp,
                                        if (answered && isCorrect) Color(0xFF22C55E)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = fg,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answered && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Correct",
                                                tint = Color(0xFF16A34A),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (answered && isSelected && !isCorrect) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = "Wrong",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = selectedOption != null,
                            enter = fadeIn() + expandVertically()
                        ) {
                            FlashaGlassCard(contentPadding = 16.dp, cornerRadius = 18.dp) {
                                Text(
                                    text = current.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (selectedOption != null) {
                            FlashaGradientButton(
                                text = if (questionIndex + 1 == total) "Finish Challenge" else "Next Question",
                                leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = {
                                    if (questionIndex + 1 == total) {
                                        homeViewModel.saveDailyChallengeResult(score, total)
                                    } else {
                                        questionIndex++
                                        selectedOption = null
                                        locked = false
                                    }
                                }
                            )
                        }
                    }

                    // Challenge History
                    if (history.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Challenge History",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            history.forEach { entry ->
                                val pct = if (entry.totalQuestions == 0) 0 else (entry.score * 100) / entry.totalQuestions
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, FlashaGradients.cardBorder())
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarToday,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = entry.dateKey,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                                Text(
                                                    text = "Completed • $pct%",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = "${entry.score}/${entry.totalQuestions}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color(0xFF166534),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

private fun buildDailyChallengeSet(
    words: List<VocabWord>,
    dateKey: String
): List<DailyChallengeItem> {
    if (words.size < 4) return emptyList()
    val seed = dateKey.hashCode()
    val rng = Random(seed)
    val picked = words.shuffled(rng).take(5)

    return picked.mapIndexed { idx, target ->
        val others = words.filter { it.id != target.id }.shuffled(rng)
        when (idx % 3) {
            0 -> {
                val distractors = others.take(3).map { it.meaning }
                DailyChallengeItem(
                    categoryLabel = "Meaning",
                    prompt = "What does \"${target.word}\" mean?",
                    options = (distractors + target.meaning).shuffled(rng),
                    correctAnswer = target.meaning,
                    explanation = "\"${target.word}\" (${target.partOfSpeech}) means: ${target.meaning}",
                    sourceWord = target
                )
            }
            1 -> {
                val synonym = target.synonymList.firstOrNull()
                if (synonym != null) {
                    val distractors = (others.flatMap { it.synonymList }
                        .filter { it.lowercase() != synonym.lowercase() }
                        .distinct()
                        .shuffled(rng)
                        .take(3) + others.map { it.word })
                        .distinct()
                        .take(3)
                    DailyChallengeItem(
                        categoryLabel = "Synonym",
                        prompt = "Choose a synonym for \"${target.word}\"",
                        options = (distractors + synonym).shuffled(rng),
                        correctAnswer = synonym,
                        explanation = "\"$synonym\" is a synonym for \"${target.word}\".",
                        sourceWord = target
                    )
                } else {
                    val distractors = others.take(3).map { it.meaning }
                    DailyChallengeItem(
                        categoryLabel = "Meaning",
                        prompt = "What does \"${target.word}\" mean?",
                        options = (distractors + target.meaning).shuffled(rng),
                        correctAnswer = target.meaning,
                        explanation = "\"${target.word}\" means: ${target.meaning}",
                        sourceWord = target
                    )
                }
            }
            else -> {
                val blanked = target.exampleSentence.replace(
                    Regex(Regex.escape(target.word), RegexOption.IGNORE_CASE),
                    "______"
                )
                val distractors = others.take(3).map { it.word }
                DailyChallengeItem(
                    categoryLabel = "Sentence Completion",
                    prompt = blanked,
                    options = (distractors + target.word).shuffled(rng),
                    correctAnswer = target.word,
                    explanation = "Complete sentence: \"${target.exampleSentence}\"",
                    sourceWord = target
                )
            }
        }
    }
}
