package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.AuthSession
import com.flasha.app.domain.model.CategoryProgress
import com.flasha.app.domain.model.DailyChallenge
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.theme.FlashaBlue
import com.flasha.app.ui.theme.FlashaPurple
import com.flasha.app.ui.theme.FlashaViolet
import com.flasha.app.ui.viewmodel.HomeViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    session: AuthSession,
    homeViewModel: HomeViewModel,
    onOpenProfile: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenWordDetail: (Long) -> Unit = {},
    onOpenCategories: () -> Unit = {},
    onOpenModes: () -> Unit = {},
    onOpenSentenceBuilder: () -> Unit = {},
    onOpenDailyChallenge: () -> Unit = {},
    onOpenFavorites: () -> Unit = {}
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

    val displayName = session.fullName
        .trim()
        .split(" ")
        .firstOrNull()
        .orEmpty()
        .ifBlank { "Learner" }

    val initials = session.fullName
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "F" }

    val animatedGoal by animateFloatAsState(
        targetValue = state.dailyGoalProgress,
        animationSpec = tween(durationMillis = 550),
        label = "dailyGoalProgress"
    )

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            FlashaResponsiveContainer(maxWidth = 680.dp) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header: Greeting + Avatar
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "$greeting,",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(FlashaGradients.badge)
                                    .clickable(onClick = onOpenProfile),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Dictionary search bar
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = homeViewModel::onSearchQueryChange,
                                placeholder = { Text("Search dictionary, meaning, or category...") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                trailingIcon = {
                                    if (state.searchQuery.isNotBlank()) {
                                        IconButton(onClick = { homeViewModel.onSearchQueryChange("") }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear search"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            AnimatedVisibility(visible = state.searchQuery.isNotBlank()) {
                                FlashaGlassCard(contentPadding = 12.dp, cornerRadius = 18.dp) {
                                    if (state.searchResults.isEmpty()) {
                                        Text(
                                            text = "No matching words found for \"${state.searchQuery}\".",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            state.searchResults.take(5).forEach { word ->
                                                CompactWordRow(
                                                    word = word,
                                                    onClick = { onOpenWordDetail(word.id) },
                                                    onToggleLearned = { homeViewModel.toggleLearned(word) },
                                                    onToggleFavorite = { homeViewModel.toggleFavorite(word) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Word of the Day
                    state.wordOfDay?.let { word ->
                        item {
                            Box(modifier = Modifier.clickable { onOpenWordDetail(word.id) }) {
                                WordOfDayCard(
                                    word = word,
                                    onToggleLearned = { homeViewModel.toggleLearned(word) },
                                    onToggleFavorite = { homeViewModel.toggleFavorite(word) }
                                )
                            }
                        }
                    }

                    // Quick shortcuts: Flashcards, Dictionary, Quiz
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitle(
                                title = "Quick shortcuts",
                                actionText = "Modes",
                                onAction = onOpenModes
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShortcutCard(
                                    title = "Flashcards",
                                    subtitle = "${state.totalCount - state.learnedCount} due",
                                    icon = Icons.Rounded.Style,
                                    gradientColors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5)),
                                    onClick = onOpenFlashcards,
                                    modifier = Modifier.weight(1f)
                                )
                                ShortcutCard(
                                    title = "Dictionary",
                                    subtitle = "${state.totalCount} words",
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)),
                                    onClick = onOpenDictionary,
                                    modifier = Modifier.weight(1f)
                                )
                                ShortcutCard(
                                    title = "Quiz",
                                    subtitle = "Practice",
                                    icon = Icons.Rounded.Quiz,
                                    gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF9333EA)),
                                    onClick = onOpenQuiz,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Daily Goal
                    item {
                        DailyGoalCard(
                            learned = state.learnedCount,
                            target = state.dailyGoalTarget,
                            progress = animatedGoal
                        )
                    }

                    // Statistics Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitle(
                                title = "Your statistics",
                                actionText = "Favorites",
                                onAction = onOpenFavorites
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatCard(
                                    label = "Learned",
                                    value = "${state.learnedCount}",
                                    icon = Icons.Rounded.CheckCircle,
                                    tint = FlashaBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = "Saved",
                                    value = "${state.favoriteCount}",
                                    icon = Icons.Rounded.Bookmark,
                                    tint = FlashaPurple,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = "Streak",
                                    value = "${state.streakDays}d",
                                    icon = Icons.Rounded.LocalFireDepartment,
                                    tint = Color(0xFFEA580C),
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = "Mastery",
                                    value = "${state.masteryPercent}%",
                                    icon = Icons.Rounded.EmojiEvents,
                                    tint = FlashaViolet,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Daily Challenge
                    state.dailyChallenge?.let { challenge ->
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionTitle(
                                    title = "Daily Challenge",
                                    actionText = "Full 5-question set",
                                    onAction = onOpenDailyChallenge
                                )
                                DailyChallengeCard(
                                    challenge = challenge,
                                    selectedOption = state.selectedChallengeOption,
                                    isCorrect = state.challengeAnsweredCorrectly,
                                    onSelect = homeViewModel::submitDailyChallenge,
                                    onRetry = homeViewModel::resetDailyChallenge
                                )
                            }
                        }
                    }

                    // Categories
                    if (state.categories.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionTitle(
                                    title = "Categories",
                                    actionText = "See all",
                                    onAction = onOpenCategories
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(state.categories, key = { it.name }) { category ->
                                        CategoryCard(
                                            category = category,
                                            onClick = onOpenCategories
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Continue Learning
                    if (state.continueLearning.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionTitle(
                                    title = "Continue learning",
                                    actionText = "Sentence Builder",
                                    onAction = onOpenSentenceBuilder
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    state.continueLearning.forEach { word ->
                                        CompactWordRow(
                                            word = word,
                                            onClick = { onOpenWordDetail(word.id) },
                                            onToggleLearned = { homeViewModel.toggleLearned(word) },
                                            onToggleFavorite = { homeViewModel.toggleFavorite(word) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WordOfDayCard(
    word: VocabWord,
    onToggleLearned: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    FlashaHeroBanner {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "WORD OF THE DAY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (word.isFavorite) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Rounded.BookmarkBorder
                        },
                        contentDescription = "Save word",
                        tint = Color.White
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text(
                    text = "${word.phonetic}  •  ${word.partOfSpeech}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Text(
                text = word.meaning,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )

            Text(
                text = "\"${word.exampleSentence}\"",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = Color.White.copy(alpha = 0.86f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                Surface(
                    shape = CircleShape,
                    color = if (word.isLearned) Color.White else Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.clickable(onClick = onToggleLearned)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (word.isLearned) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = if (word.isLearned) FlashaBlue else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (word.isLearned) "Learned" else "Mark learned",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (word.isLearned) FlashaBlue else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(gradientColors))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyGoalCard(
    learned: Int,
    target: Int,
    progress: Float
) {
    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 6.dp,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Daily Goal",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "$learned of $target words mastered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyChallengeCard(
    challenge: DailyChallenge,
    selectedOption: String?,
    isCorrect: Boolean?,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit
) {
    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Daily Challenge",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (selectedOption != null) {
                    TextButton(onClick = onRetry) {
                        Text("Reset")
                    }
                }
            }

            Text(
                text = "What does \"${challenge.word.word}\" mean?",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            challenge.options.forEach { option ->
                val isSelected = selectedOption == option
                val isRightAnswer = option == challenge.correctMeaning

                val bgColor = when {
                    selectedOption != null && isSelected && isCorrect == true ->
                        Color(0xFFDCFCE7)
                    selectedOption != null && isSelected && isCorrect == false ->
                        MaterialTheme.colorScheme.errorContainer
                    selectedOption != null && isRightAnswer ->
                        Color(0xFFDCFCE7)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                }
                val textColor = when {
                    selectedOption != null && (isRightAnswer || (isSelected && isCorrect == true)) ->
                        Color(0xFF166534)
                    selectedOption != null && isSelected && isCorrect == false ->
                        MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = selectedOption == null) { onSelect(option) }
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            if (isCorrect != null) {
                Text(
                    text = if (isCorrect) {
                        "Spot on! \"${challenge.word.word}\" is now marked learned."
                    } else {
                        "Not quite — try again or explore it in Flashcards."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCorrect) Color(0xFF15803D) else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: CategoryProgress,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(152.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${category.learnedCount}/${category.totalCount} learned",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { category.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
private fun CompactWordRow(
    word: VocabWord,
    onToggleLearned: () -> Unit,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleLearned) {
                Icon(
                    imageVector = if (word.isLearned) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = "Toggle learned",
                    tint = if (word.isLearned) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word.word,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = word.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = word.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (word.isFavorite) {
                        Icons.Rounded.Bookmark
                    } else {
                        Icons.Rounded.BookmarkBorder
                    },
                    contentDescription = "Toggle bookmark",
                    tint = if (word.isFavorite) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
