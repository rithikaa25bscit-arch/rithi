package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaOutlinedButton
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.components.FlashaStatusBanner
import com.flasha.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentenceBuilderScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val savedSentences by homeViewModel.completedSentences.collectAsStateWithLifecycle()
    val words = state.allWords

    var wordIndex by rememberSaveable { mutableIntStateOf(0) }
    var sentenceInput by rememberSaveable { mutableStateOf("") }
    var showExampleHint by rememberSaveable { mutableStateOf(true) }
    var feedbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var feedbackIsError by rememberSaveable { mutableStateOf(false) }

    val safeIndex = if (words.isEmpty()) 0 else wordIndex % words.size
    val currentWord = words.getOrNull(safeIndex)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Sentence Builder", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${savedSentences.size} sentences saved",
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
            FlashaResponsiveContainer(maxWidth = 640.dp) {
                if (currentWord == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Loading vocabulary...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Target Word Hero Card
                        FlashaHeroBanner {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            text = "WORD ${safeIndex + 1} OF ${words.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = currentWord.partOfSpeech,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = currentWord.word,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                                Text(
                                    text = currentWord.meaning,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }

                        // Example hint card
                        FlashaGlassCard(contentPadding = 16.dp, cornerRadius = 20.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Example hint",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    TextButton(onClick = { showExampleHint = !showExampleHint }) {
                                        Text(if (showExampleHint) "Hide" else "Show")
                                    }
                                }
                                AnimatedVisibility(
                                    visible = showExampleHint,
                                    enter = fadeIn() + expandVertically()
                                ) {
                                    Text(
                                        text = "\"${currentWord.exampleSentence}\"",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Input & actions card
                        FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Write your own sentence using \"${currentWord.word}\"",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                                OutlinedTextField(
                                    value = sentenceInput,
                                    onValueChange = {
                                        sentenceInput = it
                                        feedbackMessage = null
                                    },
                                    placeholder = {
                                        Text("Type a complete sentence here...")
                                    },
                                    minLines = 3,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                FlashaStatusBanner(
                                    message = feedbackMessage,
                                    isError = feedbackIsError
                                )

                                FlashaGradientButton(
                                    text = "Submit & Save",
                                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                                    onClick = {
                                        val validation = validateSentence(sentenceInput, currentWord.word)
                                        if (validation.isValid) {
                                            homeViewModel.saveCompletedSentence(currentWord, sentenceInput)
                                            feedbackIsError = false
                                            feedbackMessage = validation.message
                                        } else {
                                            feedbackIsError = true
                                            feedbackMessage = validation.message
                                        }
                                    }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FlashaOutlinedButton(
                                        text = "Reset",
                                        leadingIcon = Icons.Rounded.Refresh,
                                        onClick = {
                                            sentenceInput = ""
                                            feedbackMessage = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FlashaOutlinedButton(
                                        text = "Next Word",
                                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                        onClick = {
                                            wordIndex = (safeIndex + 1) % words.size
                                            sentenceInput = ""
                                            feedbackMessage = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Saved sentences list
                        if (savedSentences.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Saved Sentences",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                savedSentences.take(10).forEach { item ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = item.word,
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = item.sentence,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            IconButton(
                                                onClick = { homeViewModel.deleteCompletedSentence(item.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete sentence",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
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
}

private data class SentenceValidation(val isValid: Boolean, val message: String)

private fun validateSentence(raw: String, targetWord: String): SentenceValidation {
    val clean = raw.trim()
    if (clean.isEmpty()) {
        return SentenceValidation(false, "Write a sentence first before submitting.")
    }
    val wordTokens = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
    if (wordTokens.size < 4) {
        return SentenceValidation(false, "Aim for at least 4 words so your sentence shows clear context.")
    }
    if (!clean.contains(targetWord, ignoreCase = true)) {
        return SentenceValidation(false, "Include the target word \"$targetWord\" in your sentence.")
    }
    val hasEndingPunctuation = clean.endsWith(".") || clean.endsWith("!") || clean.endsWith("?")
    val startsWithCapital = clean.first().isUpperCase()
    val tip = when {
        !startsWithCapital && !hasEndingPunctuation -> " Tip: capitalize the start and add ending punctuation."
        !startsWithCapital -> " Tip: start your sentence with a capital letter."
        !hasEndingPunctuation -> " Tip: finish with a period, exclamation mark, or question mark."
        else -> ""
    }
    return SentenceValidation(
        isValid = true,
        message = "Great sentence! Saved to your Room notebook and marked \"$targetWord\" learned.$tip"
    )
}
