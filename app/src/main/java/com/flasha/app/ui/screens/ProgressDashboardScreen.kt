package com.flasha.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.theme.FlashaBlue
import com.flasha.app.ui.theme.FlashaPurple
import com.flasha.app.ui.theme.FlashaViolet
import com.flasha.app.ui.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressDashboardScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val challengeHistory by homeViewModel.dailyChallengeHistory.collectAsStateWithLifecycle()
    val completedSentences by homeViewModel.completedSentences.collectAsStateWithLifecycle()

    val totalWords = state.totalCount
    val learnedWords = state.learnedCount
    val quizAttempts = challengeHistory.size
    val totalQuizQuestions = challengeHistory.sumOf { it.totalQuestions }
    val totalQuizCorrect = challengeHistory.sumOf { it.score }
    val accuracyPercent = if (totalQuizQuestions == 0) 0 else (totalQuizCorrect * 100) / totalQuizQuestions
    val completedSessions = quizAttempts + completedSentences.size
    val animatedGoal by animateFloatAsState(
        targetValue = state.dailyGoalProgress,
        animationSpec = tween(550),
        label = "dashboardGoal"
    )

    // Real 7-day activity counts from Room timestamps
    val weeklyActivity = remember(state.allWords, challengeHistory, completedSentences) {
        val todayDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val allTimestamps = buildList {
            addAll(state.allWords.map { it.lastStudiedAt }.filter { it > 0L })
            addAll(challengeHistory.map { it.completedAt }.filter { it > 0L })
            addAll(completedSentences.map { it.createdAt }.filter { it > 0L })
        }
        val dayFormat = SimpleDateFormat("EEE", Locale.US)
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val targetDay = todayDay - offset
            val count = allTimestamps.count { TimeUnit.MILLISECONDS.toDays(it) == targetDay }
            dayFormat.format(cal.time).take(1) to count
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Progress Dashboard", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Real-time database insights",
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
            FlashaResponsiveContainer(maxWidth = 680.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero summary banner
                    FlashaHeroBanner {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "OVERALL MASTERY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = "${state.masteryPercent}% Complete",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "$learnedWords of $totalWords vocabulary words mastered",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }

                            Box(
                                modifier = Modifier.size(66.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    progress = { (state.masteryPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxSize(),
                                    strokeWidth = 6.dp,
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                                Text(
                                    text = "${state.streakDays}d",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Key Metrics Grid (2 rows x 2 cols)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Words Studied",
                            value = "$totalWords",
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            tint = FlashaBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Learned Words",
                            value = "$learnedWords",
                            icon = Icons.Rounded.CheckCircle,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Quiz Attempts",
                            value = "$quizAttempts",
                            icon = Icons.Rounded.Quiz,
                            tint = FlashaPurple,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Accuracy",
                            value = if (totalQuizQuestions == 0) "—" else "$accuracyPercent%",
                            icon = Icons.Rounded.EmojiEvents,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Completed Sessions",
                            value = "$completedSessions",
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            tint = FlashaViolet,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Active Streak",
                            value = "${state.streakDays} days",
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Daily Goals card
                    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrackChanges,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Daily Goal",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    text = "$learnedWords / ${state.dailyGoalTarget} words",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedGoal },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }

                    // Weekly Activity Bar Chart
                    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                        val maxActivity = (weeklyActivity.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Weekly Activity",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${weeklyActivity.sumOf { it.second }} actions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                weeklyActivity.forEach { (dayLabel, count) ->
                                    val fraction = if (count == 0) 0.08f else (count.toFloat() / maxActivity.toFloat()).coerceIn(0.14f, 1f)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height((82 * fraction).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(
                                                    if (count > 0) {
                                                        Brush.verticalGradient(listOf(FlashaViolet, FlashaBlue))
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                MaterialTheme.colorScheme.surfaceVariant,
                                                                MaterialTheme.colorScheme.surfaceVariant
                                                            )
                                                        )
                                                    }
                                                )
                                        )
                                        Text(
                                            text = dayLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category Progress Bars
                    FlashaGlassCard(contentPadding = 18.dp, cornerRadius = 20.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Category Progress",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            state.categories.forEach { cat ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = "${cat.learnedCount}/${cat.totalCount} (${(cat.progressFraction * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { cat.progressFraction },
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

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
