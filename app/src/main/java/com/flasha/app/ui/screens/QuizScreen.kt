package com.flasha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val words = state.allWords
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<String?>(null) }

    val totalQuestions = minOf(5, words.size)
    val finished = totalQuestions > 0 && questionIndex >= totalQuestions
    val currentWord = if (words.size >= 4 && !finished) words[questionIndex % words.size] else null

    val options = remember(currentWord?.id, words.size) {
        if (currentWord == null) {
            emptyList()
        } else {
            val distractors = words
                .filter { it.id != currentWord.id }
                .sortedBy { (it.id * 17 + questionIndex) % 53 }
                .take(3)
                .map { it.meaning }
            (distractors + currentWord.meaning).sortedBy { it.hashCode() xor questionIndex }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("Vocabulary Quiz", fontWeight = FontWeight.Bold) },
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
            FlashaResponsiveContainer(maxWidth = 520.dp, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (finished) {
                        FlashaGlassCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Quiz Complete!",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "You scored $score / $totalQuestions",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlashaGradientButton(
                                    text = "Try again",
                                    onClick = {
                                        questionIndex = 0
                                        score = 0
                                        selectedOption = null
                                    },
                                    leadingIcon = Icons.Rounded.Refresh
                                )
                            }
                        }
                    } else if (currentWord != null) {
                        Text(
                            text = "Question ${questionIndex + 1} of $totalQuestions  •  Score: $score",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlashaGlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = currentWord.word,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Choose the best definition:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                options.forEach { option ->
                                    val isSelected = selectedOption == option
                                    val isCorrect = option == currentWord.meaning
                                    val bg = when {
                                        selectedOption != null && isCorrect -> Color(0xFFDCFCE7)
                                        selectedOption != null && isSelected && !isCorrect ->
                                            MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                    val fg = when {
                                        selectedOption != null && isCorrect -> Color(0xFF166534)
                                        selectedOption != null && isSelected && !isCorrect ->
                                            MaterialTheme.colorScheme.onErrorContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = selectedOption == null) {
                                                selectedOption = option
                                                if (isCorrect) {
                                                    score++
                                                    if (!currentWord.isLearned) {
                                                        homeViewModel.toggleLearned(currentWord)
                                                    }
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = fg,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }

                                if (selectedOption != null) {
                                    FlashaGradientButton(
                                        text = if (questionIndex + 1 == totalQuestions) "See score" else "Next question",
                                        onClick = {
                                            questionIndex++
                                            selectedOption = null
                                        },
                                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward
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
