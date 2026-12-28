package com.flasha.app.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.ui.components.FlashaGradients
import com.flasha.app.ui.components.FlashaHeroBanner
import com.flasha.app.ui.components.FlashaResponsiveContainer
import com.flasha.app.ui.viewmodel.HomeViewModel

private data class CategoryMeta(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

private val categoryCatalog = listOf(
    CategoryMeta(
        name = "Everyday English",
        description = "Clear words for daily life",
        icon = Icons.AutoMirrored.Rounded.Chat,
        gradient = listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
    ),
    CategoryMeta(
        name = "Education",
        description = "Study & academic essentials",
        icon = Icons.Rounded.School,
        gradient = listOf(Color(0xFF4F46E5), Color(0xFF6366F1))
    ),
    CategoryMeta(
        name = "Technology",
        description = "Digital & engineering terms",
        icon = Icons.Rounded.Computer,
        gradient = listOf(Color(0xFF0284C7), Color(0xFF2563EB))
    ),
    CategoryMeta(
        name = "Science",
        description = "Discovery & research words",
        icon = Icons.Rounded.Science,
        gradient = listOf(Color(0xFF0D9488), Color(0xFF2563EB))
    ),
    CategoryMeta(
        name = "Business",
        description = "Strategy & workplace fluency",
        icon = Icons.Rounded.BusinessCenter,
        gradient = listOf(Color(0xFF3730A3), Color(0xFF6D28D9))
    ),
    CategoryMeta(
        name = "Communication",
        description = "Speak with clarity & impact",
        icon = Icons.Rounded.Forum,
        gradient = listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED))
    ),
    CategoryMeta(
        name = "Travel",
        description = "Explore the world confidently",
        icon = Icons.Rounded.Flight,
        gradient = listOf(Color(0xFF0EA5E9), Color(0xFF4F46E5))
    ),
    CategoryMeta(
        name = "Health",
        description = "Wellness & vitality vocabulary",
        icon = Icons.Rounded.Favorite,
        gradient = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6))
    ),
    CategoryMeta(
        name = "Environment",
        description = "Nature & sustainability terms",
        icon = Icons.Rounded.Eco,
        gradient = listOf(Color(0xFF059669), Color(0xFF0284C7))
    ),
    CategoryMeta(
        name = "Emotions",
        description = "Express feelings with nuance",
        icon = Icons.Rounded.Mood,
        gradient = listOf(Color(0xFF8B5CF6), Color(0xFFD946EF))
    ),
    CategoryMeta(
        name = "Interview Vocabulary",
        description = "Stand out in job interviews",
        icon = Icons.Rounded.WorkOutline,
        gradient = listOf(Color(0xFF4338CA), Color(0xFF7E22CE))
    ),
    CategoryMeta(
        name = "Advanced English",
        description = "High-impact expressive mastery",
        icon = Icons.Rounded.AutoAwesome,
        gradient = listOf(Color(0xFF6D28D9), Color(0xFF1D4ED8))
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onOpenWordDetail: (Long) -> Unit
) {
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedMeta = categoryCatalog.find { it.name == selectedCategory }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text(
                            text = selectedCategory ?: "Vocabulary Categories",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (selectedCategory == null) {
                                "${categoryCatalog.size} topics • ${state.totalCount} words"
                            } else {
                                val count = state.allWords.count { it.category == selectedCategory }
                                "$count words in this topic"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedCategory != null) {
                                selectedCategory = null
                            } else {
                                onNavigateBack()
                            }
                        }
                    ) {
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
            FlashaResponsiveContainer(maxWidth = 720.dp) { isWideScreen ->
                AnimatedContent(
                    targetState = selectedCategory,
                    label = "categoryTransition"
                ) { activeCategory ->
                    if (activeCategory == null) {
                        CategoryGridContent(
                            allWords = state.allWords,
                            learnedCount = state.learnedCount,
                            searchQuery = searchQuery,
                            isWideScreen = isWideScreen,
                            onSearchChange = { searchQuery = it },
                            onSelectCategory = { selectedCategory = it }
                        )
                    } else {
                        val wordsInCategory = state.allWords.filter { it.category == activeCategory }
                        CategoryWordsListContent(
                            meta = selectedMeta ?: categoryCatalog.first(),
                            words = wordsInCategory,
                            onOpenWordDetail = onOpenWordDetail,
                            onToggleLearned = { homeViewModel.toggleLearned(it) },
                            onToggleFavorite = { homeViewModel.toggleFavorite(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridContent(
    allWords: List<VocabWord>,
    learnedCount: Int,
    searchQuery: String,
    isWideScreen: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit
) {
    val cleanQuery = searchQuery.trim().lowercase()
    val filteredCategories = categoryCatalog.filter {
        cleanQuery.isBlank() ||
            it.name.lowercase().contains(cleanQuery) ||
            it.description.lowercase().contains(cleanQuery)
    }

    val total = allWords.size
    val overallProgress = if (total == 0) 0f else learnedCount.toFloat() / total.toFloat()
    val animatedOverall by animateFloatAsState(
        targetValue = overallProgress,
        animationSpec = tween(500),
        label = "overallCategoryProgress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search categories...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        )

        // Overall progress summary
        Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
            FlashaHeroBanner {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Overall Mastery",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "$learnedCount of $total words learned",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "${(animatedOverall * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { animatedOverall },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.26f)
                    )
                }
            }
        }

        // Responsive category grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isWideScreen) 3 else 2),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredCategories, key = { it.name }) { meta ->
                val catWords = allWords.filter { it.category == meta.name }
                val catLearned = catWords.count { it.isLearned }
                val catProgress = if (catWords.isEmpty()) 0f else catLearned.toFloat() / catWords.size.toFloat()

                CategoryGridCard(
                    meta = meta,
                    wordCount = catWords.size,
                    learnedCount = catLearned,
                    progress = catProgress,
                    onClick = { onSelectCategory(meta.name) }
                )
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    meta: CategoryMeta,
    wordCount: Int,
    learnedCount: Int,
    progress: Float,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, FlashaGradients.cardBorder()),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(meta.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = meta.icon,
                        contentDescription = meta.name,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$wordCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = meta.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = meta.gradient.first(),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "$learnedCount/$wordCount learned",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CategoryWordsListContent(
    meta: CategoryMeta,
    words: List<VocabWord>,
    onOpenWordDetail: (Long) -> Unit,
    onToggleLearned: (VocabWord) -> Unit,
    onToggleFavorite: (VocabWord) -> Unit
) {
    val learnedCount = words.count { it.isLearned }
    val progress = if (words.isEmpty()) 0f else learnedCount.toFloat() / words.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(meta.gradient))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = meta.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = meta.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = meta.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Text(
                        text = "$learnedCount of ${words.size} words mastered (${(progress * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        items(words, key = { it.id }) { word ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenWordDetail(word.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, FlashaGradients.cardBorder())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onToggleLearned(word) }) {
                        Icon(
                            imageVector = if (word.isLearned) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = "Mark learned",
                            tint = if (word.isLearned) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${word.phonetic}  •  ${word.partOfSpeech}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = word.meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onToggleFavorite(word) }) {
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
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
