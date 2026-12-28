package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.flasha.app.ui.components.FlashaGlassCard
import com.flasha.app.ui.components.FlashaGradientButton
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.theme.FlashaBlue
import com.flasha.app.ui.theme.FlashaPurple
import com.flasha.app.ui.theme.FlashaViolet
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val badge: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val illustrationType: OnboardingIllustration
)

private enum class OnboardingIllustration {
    VOCABULARY,
    FLASHCARDS,
    PROGRESS
}

private val onboardingPages = listOf(
    OnboardingPageData(
        badge = "Vocabulary Learning",
        title = "Build a stronger vocabulary every day",
        description = "Discover curated words with clear meanings, pronunciation guides, and real-world sentences tailored to help you communicate naturally.",
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        gradientColors = listOf(Color(0xFF1D4ED8), Color(0xFF4F46E5)),
        illustrationType = OnboardingIllustration.VOCABULARY
    ),
    OnboardingPageData(
        badge = "Interactive Flashcards",
        title = "Master words faster with flashcards",
        description = "Flip, recall, and reinforce vocabulary with engaging interactive cards and smart repetition that locks new words into memory.",
        icon = Icons.Rounded.Style,
        gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)),
        illustrationType = OnboardingIllustration.FLASHCARDS
    ),
    OnboardingPageData(
        badge = "Progress Tracking",
        title = "Track streaks and watch confidence grow",
        description = "Stay motivated with daily goals, learning streaks, and visual mastery progress so every study session counts.",
        icon = Icons.AutoMirrored.Rounded.TrendingUp,
        gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF2563EB)),
        illustrationType = OnboardingIllustration.PROGRESS
    )
)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlashaGradients.screenBackground())
                .padding(innerPadding)
        ) {
            FlashaResponsiveContainer(
                maxWidth = 520.dp,
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top bar with brand label and Skip button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(FlashaGradients.badge),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "FLASHA",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        AnimatedVisibility(
                            visible = !isLastPage,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            TextButton(onClick = onGetStarted) {
                                Text(
                                    text = "Skip",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Swipeable pages
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { pageIndex ->
                        OnboardingPageContent(page = onboardingPages[pageIndex])
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Animated pill page indicators
                    PageIndicatorRow(
                        pageCount = onboardingPages.size,
                        currentPage = pagerState.currentPage
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Next / Get started button
                    FlashaGradientButton(
                        text = if (isLastPage) "Get started" else "Next",
                        onClick = {
                            if (isLastPage) {
                                onGetStarted()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = pagerState.currentPage + 1,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        },
                        leadingIcon = if (isLastPage) {
                            Icons.Rounded.RocketLaunch
                        } else {
                            Icons.AutoMirrored.Rounded.ArrowForward
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPageData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Illustration card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(page.gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 46.dp, y = (-46).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            )
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-32).dp, y = 32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )

            when (page.illustrationType) {
                OnboardingIllustration.VOCABULARY -> VocabularyPreviewCard()
                OnboardingIllustration.FLASHCARDS -> FlashcardPreviewStack()
                OnboardingIllustration.PROGRESS -> ProgressPreviewCard()
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        FlashaGlassCard(contentPadding = 22.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = page.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = page.badge,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun VocabularyPreviewCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.82f),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEDE9FE)
                ) {
                    Text(
                        text = "ADJECTIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = FlashaPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = FlashaBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Eloquent",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF0F172A)
            )
            Text(
                text = "/ˈel.ə.kwənt/",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
            Text(
                text = "Fluent or persuasive in speaking or writing.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF334155)
            )
        }
    }
}

@Composable
private fun FlashcardPreviewStack() {
    Box(contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .width(215.dp)
                .height(145.dp)
                .rotate(-8f)
                .offset(x = (-14).dp, y = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.30f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
        ) {}

        Surface(
            modifier = Modifier
                .width(225.dp)
                .height(152.dp)
                .rotate(4f),
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.97f),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = FlashaPurple,
                    modifier = Modifier.size(22.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Lucid",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Tap to flip card",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFDBEAFE)
                ) {
                    Text(
                        text = "Active Recall",
                        style = MaterialTheme.typography.labelMedium,
                        color = FlashaBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressPreviewCard() {
    val barHeights = listOf(0.45f, 0.72f, 0.58f, 0.85f, 0.95f)
    val days = listOf("M", "T", "W", "T", "F")

    Surface(
        modifier = Modifier.fillMaxWidth(0.84f),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly Streak",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF0F172A)
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFEDD5)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "12 days",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF9A3412)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                barHeights.forEachIndexed { idx, fraction ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((58 * fraction).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(FlashaViolet, FlashaBlue)
                                    )
                                )
                        )
                        Text(
                            text = days[idx],
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PageIndicatorRow(
    pageCount: Int,
    currentPage: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "indicatorWidth"
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(FlashaBlue, FlashaPurple))
                        } else {
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                            )
                        }
                    )
            )
        }
    }
}
