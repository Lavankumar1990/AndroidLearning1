package com.nithyan.animalsounds.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nithyan.animalsounds.R
import com.nithyan.animalsounds.data.SoundRepository
import com.nithyan.animalsounds.ui.MainViewModel
import com.nithyan.animalsounds.ui.components.CategoryChips
import com.nithyan.animalsounds.ui.components.QuizView
import com.nithyan.animalsounds.ui.components.SoundCard
import com.nithyan.animalsounds.ui.theme.BackgroundCream
import com.nithyan.animalsounds.ui.theme.BrightCoral
import com.nithyan.animalsounds.ui.theme.SunshineYellow
import com.nithyan.animalsounds.util.SoundPlayer

/**
 * Main Screen for WildEcho app.
 *
 * Combines:
 * - Top Bar with Quiz Mode toggle button.
 * - Category filter chips row.
 * - 2-column Sound Card Grid OR Quiz Mode View.
 * - Lifecycle-aware SoundPlayer management.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Initialize lifecycle-aware SoundPlayer helper
    val soundPlayer = remember { SoundPlayer() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val allSoundRes = SoundRepository.allSounds.map { it.soundRes }
        soundPlayer.preloadSounds(context, allSoundRes)
    }

    DisposableEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(soundPlayer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(soundPlayer)
            soundPlayer.release()
        }
    }

    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isQuizMode by viewModel.isQuizMode.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val currentlyPlayingId by soundPlayer.currentlyPlayingId.collectAsState()

    val categorySounds = remember(selectedCategory) {
        SoundRepository.getSoundsByCategory(selectedCategory)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrightCoral
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🐾",
                            fontSize = 24.sp
                        )
                    }
                },
                actions = {
                    // Quiz Mode Toggle Button
                    Surface(
                        shape = CircleShape,
                        color = if (isQuizMode) SunshineYellow else Color(0xFFF0F0F0),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        IconToggleButton(
                            checked = isQuizMode,
                            onCheckedChange = {
                                viewModel.toggleQuizMode(soundPlayer, context)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isQuizMode) Icons.Rounded.Psychology else Icons.Rounded.GridView,
                                    contentDescription = "Quiz Mode Toggle",
                                    tint = if (isQuizMode) Color(0xFFE65100) else Color(0xFF666666)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isQuizMode) "Quiz" else "Explore",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isQuizMode) Color(0xFFE65100) else Color(0xFF666666)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundCream
                )
            )
        },
        containerColor = BackgroundCream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundCream)
        ) {
            // Category Filter Chips (Farm, Wild, Birds, More)
            CategoryChips(
                selectedCategory = selectedCategory,
                onCategorySelected = { category ->
                    viewModel.selectCategory(category, soundPlayer)
                }
            )

            // Main Content Area: Grid View vs. Quiz View
            AnimatedContent(
                targetState = isQuizMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mode_transition"
            ) { quizActive ->
                if (quizActive) {
                    quizState?.let { qState ->
                        QuizView(
                            quizState = qState,
                            isPlayingSound = currentlyPlayingId == qState.targetSound.id,
                            onReplaySound = {
                                viewModel.playTargetQuizSound(soundPlayer, context)
                            },
                            onOptionSelected = { chosen ->
                                viewModel.submitQuizAnswer(chosen, soundPlayer, context)
                            },
                            onNextQuestion = {
                                viewModel.startNewQuiz(soundPlayer, context, keepStreak = true)
                            }
                        )
                    } ?: Box(modifier = Modifier.fillMaxSize())
                } else {
                    // 2-Column LazyVerticalGrid of SoundCards
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = categorySounds,
                            key = { it.id }
                        ) { item ->
                            SoundCard(
                                item = item,
                                isPlaying = currentlyPlayingId == item.id,
                                onSoundClick = { clickedItem ->
                                    soundPlayer.playSound(
                                        context = context,
                                        soundItemId = clickedItem.id,
                                        soundRes = clickedItem.soundRes
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
