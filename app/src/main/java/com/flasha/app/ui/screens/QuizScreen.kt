package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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

private enum class QuizType(val label: String) {
    MIXED("Mixed"),
    MEANINGS("Meanings"),
    CORRECT_WORD("Word Match"),
    SYNONYMS("Synonyms"),
    ANTONYMS("Antonyms"),
    SENTENCE("Sentence")
}

private data class QuizQuestion(
    val type: QuizType,
    val promptLabel: String,
    val promptText: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val sourceWord: VocabWord
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val words = state.allWords

    var selectedTypeName by rememberSaveable { mutableStateOf(QuizType.MIXED.name) }
    val selectedType = QuizType.entries.find { it.name == selectedTypeName } ?: QuizType.MIXED
    var quizSeed by rememberSaveable { mutableIntStateOf(1) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<String?>(null) }
    var isSubmissionLocked by rememberSaveable { mutableStateOf(false) }

    val questions = remember(words, selectedType, quizSeed) {
        generateQuizQuestions(
            words = words,
            requestedType = selectedType,
            seed = quizSeed,
            maxQuestions = 8
        )
    }

    val totalQuestions = questions.size
    val finished = totalQuestions > 0 && questionIndex >= totalQuestions
    val currentQuestion = questions.getOrNull(questionIndex)
    val progress = if (totalQuestions == 0) 0f else (questionIndex + if (selectedOption != null) 1 else 0).toFloat() / totalQuestions.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(380),
        label = "quizProgress"
    )

    val restartQuiz: (QuizType, Boolean) -> Unit = { type, newSeed ->
        selectedTypeName = type.name
        if (newSeed) quizSeed++
        questionIndex = 0
        score = 0
        selectedOption = null
        isSubmissionLocked = false
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Vocabulary Quiz", fontWeight = FontWeight.Bold)
                        if (totalQuestions > 0 && !finished) {
                            Text(
                                text = "Score: $score / $totalQuestions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
            FlashaResponsiveContainer(maxWidth = 600.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Quiz type selector chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(QuizType.entries) { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { restartQuiz(type, true) },
                                label = { Text(type.label) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    if (totalQuestions == 0) {
                        FlashaGlassCard {
                            Text(
                                text = "Add at least 4 vocabulary words to start a quiz.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else if (finished) {
                        QuizResultsCard(
                            score = score,
                            total = totalQuestions,
                            quizType = selectedType,
                            onNewQuiz = { restartQuiz(selectedType, true) },
                            onRetrySame = { restartQuiz(selectedType, false) }
                        )
                    } else if (currentQuestion != null) {
                        // Question counter + progress bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Question ${questionIndex + 1} of $totalQuestions",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = currentQuestion.type.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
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

                        // Prompt Card
                        FlashaHeroBanner {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentQuestion.promptLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = currentQuestion.promptText,
                                    style = if (currentQuestion.promptText.length > 26) {
                                        MaterialTheme.typography.titleLarge
                                    } else {
                                        MaterialTheme.typography.displaySmall
                                    },
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Four Options
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val labels = listOf("A", "B", "C", "D")
                            currentQuestion.options.forEachIndexed { idx, option ->
                                val isSelected = selectedOption == option
                                val isCorrectOption = option == currentQuestion.correctAnswer
                                val answered = selectedOption != null

                                val bg = when {
                                    answered && isCorrectOption -> Color(0xFFDCFCE7)
                                    answered && isSelected && !isCorrectOption ->
                                        MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val fg = when {
                                    answered && isCorrectOption -> Color(0xFF166534)
                                    answered && isSelected && !isCorrectOption ->
                                        MaterialTheme.colorScheme.onErrorContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val borderColor = when {
                                    answered && isCorrectOption -> Color(0xFF22C55E)
                                    answered && isSelected && !isCorrectOption ->
                                        MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isSubmissionLocked) {
                                            if (isSubmissionLocked) return@clickable
                                            isSubmissionLocked = true
                                            selectedOption = option
                                            if (option == currentQuestion.correctAnswer) {
                                                score++
                                                if (!currentQuestion.sourceWord.isLearned) {
                                                    homeViewModel.toggleLearned(currentQuestion.sourceWord)
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = bg),
                                    border = BorderStroke(1.2.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (answered && isCorrectOption) {
                                                Color(0xFF16A34A)
                                            } else if (answered && isSelected && !isCorrectOption) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = labels.getOrElse(idx) { "${idx + 1}" },
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = if (answered && (isCorrectOption || isSelected)) {
                                                        Color.White
                                                    } else {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    }
                                                )
                                            }
                                        }
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = fg,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answered && isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Correct",
                                                tint = Color(0xFF16A34A),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (answered && isSelected && !isCorrectOption) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = "Incorrect",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Instant Feedback + Explanation
                        AnimatedVisibility(
                            visible = selectedOption != null,
                            enter = fadeIn() + expandVertically()
                        ) {
                            val isRight = selectedOption == currentQuestion.correctAnswer
                            FlashaGlassCard(contentPadding = 16.dp, cornerRadius = 18.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = if (isRight) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (isRight) "Correct!" else "Explanation",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isRight) Color(0xFF15803D) else MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Text(
                                        text = currentQuestion.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (selectedOption != null) {
                            FlashaGradientButton(
                                text = if (questionIndex + 1 == totalQuestions) "See Results" else "Next Question",
                                onClick = {
                                    questionIndex++
                                    selectedOption = null
                                    isSubmissionLocked = false
                                },
                                leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun QuizResultsCard(
    score: Int,
    total: Int,
    quizType: QuizType,
    onNewQuiz: () -> Unit,
    onRetrySame: () -> Unit
) {
    val percent = if (total == 0) 0 else (score * 100) / total
    val headline = when {
        percent >= 90 -> "Outstanding!"
        percent >= 70 -> "Great job!"
        percent >= 50 -> "Good progress!"
        else -> "Keep practicing!"
    }

    FlashaGlassCard(contentPadding = 24.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(FlashaGradients.badge),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = headline,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${quizType.label} Quiz • $score of $total correct ($percent%)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            FlashaGradientButton(
                text = "Start New Quiz",
                onClick = onNewQuiz,
                leadingIcon = Icons.Rounded.Refresh
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRetrySame)
            ) {
                Text(
                    text = "Retry Same Questions",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}

private fun generateQuizQuestions(
    words: List<VocabWord>,
    requestedType: QuizType,
    seed: Int,
    maxQuestions: Int
): List<QuizQuestion> {
    if (words.size < 4) return emptyList()
    val rng = Random(seed * 997 + requestedType.ordinal * 31)
    val shuffledWords = words.shuffled(rng)
    val poolTypes = listOf(
        QuizType.MEANINGS,
        QuizType.CORRECT_WORD,
        QuizType.SYNONYMS,
        QuizType.ANTONYMS,
        QuizType.SENTENCE
    )

    return shuffledWords.take(maxQuestions).mapIndexed { idx, target ->
        val rawType = if (requestedType == QuizType.MIXED) poolTypes[idx % poolTypes.size] else requestedType
        val effectiveType = when (rawType) {
            QuizType.SYNONYMS -> if (target.synonymList.isNotEmpty()) rawType else QuizType.MEANINGS
            QuizType.ANTONYMS -> if (target.antonymList.isNotEmpty()) rawType else QuizType.MEANINGS
            QuizType.SENTENCE -> if (target.exampleSentence.contains(target.word, ignoreCase = true)) rawType else QuizType.CORRECT_WORD
            else -> rawType
        }

        val others = words.filter { it.id != target.id }.shuffled(rng)

        when (effectiveType) {
            QuizType.MEANINGS, QuizType.MIXED -> {
                val distractors = others.take(3).map { it.meaning }
                QuizQuestion(
                    type = QuizType.MEANINGS,
                    promptLabel = "Choose the correct meaning",
                    promptText = target.word,
                    options = (distractors + target.meaning).shuffled(rng),
                    correctAnswer = target.meaning,
                    explanation = "\"${target.word}\" (${target.partOfSpeech}) means: ${target.meaning}",
                    sourceWord = target
                )
            }
            QuizType.CORRECT_WORD -> {
                val distractors = others.take(3).map { it.word }
                QuizQuestion(
                    type = QuizType.CORRECT_WORD,
                    promptLabel = "Which word matches this meaning?",
                    promptText = target.meaning,
                    options = (distractors + target.word).shuffled(rng),
                    correctAnswer = target.word,
                    explanation = "The correct word is \"${target.word}\" (${target.phonetic}).",
                    sourceWord = target
                )
            }
            QuizType.SYNONYMS -> {
                val answer = target.synonymList.first()
                val distractorPool = others.flatMap { it.synonymList }
                    .filter { it.lowercase() != answer.lowercase() }
                    .distinct()
                    .shuffled(rng)
                val distractors = (distractorPool.take(3) + others.map { it.word }).distinct().take(3)
                QuizQuestion(
                    type = QuizType.SYNONYMS,
                    promptLabel = "Pick a synonym for",
                    promptText = target.word,
                    options = (distractors + answer).shuffled(rng),
                    correctAnswer = answer,
                    explanation = "\"$answer\" is a synonym for \"${target.word}\" (${target.meaning}).",
                    sourceWord = target
                )
            }
            QuizType.ANTONYMS -> {
                val answer = target.antonymList.first()
                val distractorPool = others.flatMap { it.antonymList }
                    .filter { it.lowercase() != answer.lowercase() }
                    .distinct()
                    .shuffled(rng)
                val distractors = (distractorPool.take(3) + others.map { it.word }).distinct().take(3)
                QuizQuestion(
                    type = QuizType.ANTONYMS,
                    promptLabel = "Pick an antonym for",
                    promptText = target.word,
                    options = (distractors + answer).shuffled(rng),
                    correctAnswer = answer,
                    explanation = "\"$answer\" is the opposite of \"${target.word}\" (${target.meaning}).",
                    sourceWord = target
                )
            }
            QuizType.SENTENCE -> {
                val blanked = target.exampleSentence.replace(
                    regex = Regex(Regex.escape(target.word), RegexOption.IGNORE_CASE),
                    replacement = "______"
                )
                val distractors = others.take(3).map { it.word }
                QuizQuestion(
                    type = QuizType.SENTENCE,
                    promptLabel = "Complete the sentence",
                    promptText = blanked,
                    options = (distractors + target.word).shuffled(rng),
                    correctAnswer = target.word,
                    explanation = "Complete sentence: \"${target.exampleSentence}\"",
                    sourceWord = target
                )
            }
        }
    }
}
