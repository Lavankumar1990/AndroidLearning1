package com.nithyan.giggletown.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.AbcRepository
import com.nithyan.giggletown.data.NumberRepository
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.components.AudioWavesBanner
import com.nithyan.giggletown.ui.components.MascotHeader
import com.nithyan.giggletown.ui.components.ParentGateDialog
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.CardOrange
import com.nithyan.giggletown.ui.theme.CardSkyBlue
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * HomeScreen matching the visual portrait UI with Module 1 (ABCs) and Module 2 (Numbers 1-100).
 * Dynamic capital/small letter display mode from ToddlerSettings.
 */
@Composable
fun HomeScreen(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    onNavigateToAbcLearning: () -> Unit,
    onNavigateToAbcTracing: () -> Unit,
    onNavigateToAbcMatching: () -> Unit,
    onNavigateToNumberPop: () -> Unit,
    onNavigateToNumberTrain: (startChapter: Int) -> Unit,
    onNavigateToParentZone: () -> Unit
) {
    var showParentGate by remember { mutableStateOf(false) }

    if (showParentGate) {
        ParentGateDialog(
            onSuccess = {
                showParentGate = false
                onNavigateToParentZone()
            },
            onDismiss = { showParentGate = false },
            audioEngine = audioEngine
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE0F7FA), // Soft Sky Blue top
                        Color(0xFFFFF9C4), // Sunny Yellow middle
                        Color(0xFFFFECB3)  // Warm Peach bottom
                    )
                )
            )
    ) {
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth > 600.dp
        val showSideBySide = isTablet || isLandscape
        val buttonMinHeight = if (showSideBySide) 56.dp else 64.dp
        val textFontSize = 17

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                BottomNavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    audioEngine = audioEngine,
                    onPlayNowClick = {
                        audioEngine.speak("Let's Play!")
                        onNavigateToAbcLearning()
                    },
                    onDailyFunClick = {
                        audioEngine.speak("Pop to 100!")
                        onNavigateToNumberPop()
                    },
                    onParentZoneClick = {
                        showParentGate = true
                    },
                    isTablet = isTablet
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Mascot Header
                MascotHeader(
                    modifier = Modifier.statusBarsPadding(),
                    audioEngine = audioEngine,
                    titleSizeSp = if (isTablet) 32 else 26,
                    mascotSizeDp = if (isTablet) 76.dp else 64.dp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (showSideBySide) 20.dp else 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (showSideBySide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AbcModuleCard(
                                modifier = Modifier.weight(1f),
                                audioEngine = audioEngine,
                                toddlerSettings = toddlerSettings,
                                buttonMinHeight = buttonMinHeight,
                                fontSizeSp = textFontSize,
                                onNavigateToAbcMatching = onNavigateToAbcMatching,
                                onNavigateToAbcTracing = onNavigateToAbcTracing,
                                onNavigateToAbcLearning = onNavigateToAbcLearning
                            )

                            NumbersModuleCard(
                                modifier = Modifier.weight(1f),
                                audioEngine = audioEngine,
                                buttonMinHeight = buttonMinHeight,
                                fontSizeSp = textFontSize,
                                onNavigateToNumberPop = onNavigateToNumberPop,
                                onNavigateToNumberTrain = onNavigateToNumberTrain
                            )
                        }
                    } else {
                        AbcModuleCard(
                            modifier = Modifier.fillMaxWidth(),
                            audioEngine = audioEngine,
                            toddlerSettings = toddlerSettings,
                            buttonMinHeight = buttonMinHeight,
                            fontSizeSp = textFontSize,
                            onNavigateToAbcMatching = onNavigateToAbcMatching,
                            onNavigateToAbcTracing = onNavigateToAbcTracing,
                            onNavigateToAbcLearning = onNavigateToAbcLearning
                        )

                        NumbersModuleCard(
                            modifier = Modifier.fillMaxWidth(),
                            audioEngine = audioEngine,
                            buttonMinHeight = buttonMinHeight,
                            fontSizeSp = textFontSize,
                            onNavigateToNumberPop = onNavigateToNumberPop,
                            onNavigateToNumberTrain = onNavigateToNumberTrain
                        )
                    }

                    // Audio Waves Banner
                    AudioWavesBanner(
                        audioEngine = audioEngine,
                        onSingAlongClick = { onNavigateToAbcLearning() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

/**
 * Module 1: BIG & small ABCs Card (Sky Blue Card)
 */
@Composable
private fun AbcModuleCard(
    modifier: Modifier = Modifier,
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    buttonMinHeight: Dp,
    fontSizeSp: Int,
    onNavigateToAbcMatching: () -> Unit,
    onNavigateToAbcTracing: () -> Unit,
    onNavigateToAbcLearning: () -> Unit
) {
    val isCapitalOnly = toddlerSettings.isCapitalOnly

    Card(
        modifier = modifier
            .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardSkyBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🔤", fontSize = 28.sp, modifier = Modifier.padding(end = 8.dp))
                    Column {
                        Text(
                            text = if (isCapitalOnly) "CAPITAL ABCs" else "BIG & small ABCs",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0277BD)
                        )
                        Text(
                            text = "Letter sounds & tracing",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText.copy(alpha = 0.7f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF81D4FA))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isCapitalOnly) "A-Z (Capital)" else "Aa-Zz",
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkNavyText,
                        fontSize = 12.sp
                    )
                }
            }

            // Swipeable Horizontal Carousel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AbcRepository.alphabetList.take(8).forEach { item ->
                    CarouselLetterCard(
                        uppercase = item.uppercase,
                        lowercase = item.lowercase,
                        word = item.word,
                        emoji = item.emoji,
                        bgColor = item.color,
                        isCapitalOnly = isCapitalOnly,
                        hasAnimalSound = item.animalSoundResId != null,
                        onClick = {
                            val speechText = if (isCapitalOnly) {
                                "Letter ${item.uppercase}! ${item.uppercase} is for ${item.word}!"
                            } else {
                                "Big ${item.uppercase}, little ${item.lowercase}! ${item.uppercase} is for ${item.word}!"
                            }
                            val soundResId = item.animalSoundResId
                            if (soundResId != null) {
                                audioEngine.speakAndPlayAnimal(speechText, soundResId)
                            } else {
                                audioEngine.speak(speechText)
                                audioEngine.playSoundEffect("star_chime")
                            }
                        }
                    )
                }
            }

            // 3 Large Toddler Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ToddlerButton(
                    text = "Letter Matching",
                    iconEmoji = "🧩",
                    onClick = onNavigateToAbcMatching,
                    backgroundColor = Color(0xFF4FC3F7),
                    gradientEndColor = Color(0xFF0288D1),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )

                ToddlerButton(
                    text = if (isCapitalOnly) "Tracing A-Z" else "Tracing Aa-Zz",
                    iconEmoji = "✏️",
                    onClick = onNavigateToAbcTracing,
                    backgroundColor = Color(0xFFFF80AB),
                    gradientEndColor = Color(0xFFC2185B),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )

                ToddlerButton(
                    text = "Phonics Songs",
                    iconEmoji = "🎶",
                    onClick = onNavigateToAbcLearning,
                    backgroundColor = Color(0xFF81C784),
                    gradientEndColor = Color(0xFF388E3C),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )
            }
        }
    }
}

/**
 * Module 2: NUMBERS 1 to 100 Card (Warm Orange/Yellow Card)
 */
@Composable
private fun NumbersModuleCard(
    modifier: Modifier = Modifier,
    audioEngine: AudioEngine,
    buttonMinHeight: Dp,
    fontSizeSp: Int,
    onNavigateToNumberPop: () -> Unit,
    onNavigateToNumberTrain: (startChapter: Int) -> Unit
) {
    Card(
        modifier = modifier
            .border(3.dp, Color(0xFFFFB74D), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardOrange),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🚂", fontSize = 28.sp, modifier = Modifier.padding(end = 8.dp))
                    Column {
                        Text(
                            text = "NUMBERS 1 to 100",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = "Count, pop & ride the train",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText.copy(alpha = 0.7f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFFFCC80))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "1-100", fontWeight = FontWeight.ExtraBold, color = DarkNavyText, fontSize = 13.sp)
                }
            }

            // Playful Stepping Stone Visual Path leading to Number Train
            SteppingStoneTrainPath(audioEngine = audioEngine)

            // 3 Large Toddler Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ToddlerButton(
                    text = "1-10 Count",
                    iconEmoji = "🔢",
                    onClick = { onNavigateToNumberTrain(1) },
                    backgroundColor = Color(0xFFFFB74D),
                    gradientEndColor = Color(0xFFF57C00),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )

                ToddlerButton(
                    text = "Pop to 100!",
                    iconEmoji = "🎈",
                    onClick = onNavigateToNumberPop,
                    backgroundColor = Color(0xFFBA68C8),
                    gradientEndColor = Color(0xFF7B1FA2),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )

                ToddlerButton(
                    text = "Number Train Ride",
                    iconEmoji = "🚂",
                    onClick = { onNavigateToNumberTrain(10) },
                    backgroundColor = Color(0xFF4DB6AC),
                    gradientEndColor = Color(0xFF00796B),
                    textColor = Color.White,
                    minHeight = buttonMinHeight,
                    fontSizeSp = fontSizeSp,
                    audioEngine = audioEngine
                )
            }
        }
    }
}

@Composable
private fun CarouselLetterCard(
    uppercase: String,
    lowercase: String,
    word: String,
    emoji: String,
    bgColor: Color,
    isCapitalOnly: Boolean,
    hasAnimalSound: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 100.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(2.dp, Color.White, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (hasAnimalSound) {
            Text(
                text = "🔊",
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 0.dp, end = 0.dp)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isCapitalOnly) uppercase else "$uppercase $lowercase",
                fontSize = if (isCapitalOnly) 28.sp else 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkNavyText
            )
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = word,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkNavyText
            )
        }
    }
}

/**
 * Playful stepping-stone visual path "1, 2, 3..." leading to a colorful cute Number Train with carriages labeled "10, 20... 100".
 */
@Composable
private fun SteppingStoneTrainPath(
    audioEngine: AudioEngine
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.8f))
            .border(2.dp, Color(0xFFFFCC80), RoundedCornerShape(20.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1", "2", "3", "4", "5").forEach { num ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF176))
                        .border(2.dp, Color(0xFFFBC02D), CircleShape)
                        .clickable {
                            audioEngine.speak(num)
                            audioEngine.playSoundEffect("button_tap")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = num, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = DarkNavyText)
                }

                Text(text = "🐾", fontSize = 14.sp)
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE53935))
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                    .clickable {
                        audioEngine.speak("Choo Choo! Number Train!")
                        audioEngine.playSoundEffect("train_whistle")
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🚂", fontSize = 24.sp)
                    Text(text = "Choo!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            NumberRepository.trainCarriageMilestones.take(5).forEach { milestone ->
                Text(text = "🔗", fontSize = 12.sp)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF4FC3F7))
                        .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                        .clickable {
                            audioEngine.speak("$milestone")
                            audioEngine.playSoundEffect("star_chime")
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🚃 $milestone", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DarkNavyText)
                        Text(text = "⭐", fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp))
                    }
                }
            }
        }
    }
}

/**
 * Bottom Nav Bar with large rounded buttons for Play Now (large blue), Daily Fun (green), Parent Zone (gold with padlock).
 */
@Composable
private fun BottomNavigationBar(
    audioEngine: AudioEngine,
    onPlayNowClick: () -> Unit,
    onDailyFunClick: () -> Unit,
    onParentZoneClick: () -> Unit,
    isTablet: Boolean,
    modifier: Modifier = Modifier
) {
    val navHeight = if (isTablet) 84.dp else 74.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(navHeight)
            .background(Color.White)
            .border(width = 2.dp, color = Color(0xFFE0E0E0))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF81C784))
                .clickable {
                    audioEngine.playSoundEffect("button_tap")
                    onDailyFunClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🎈", fontSize = 18.sp, modifier = Modifier.padding(end = 4.dp))
                Text(text = "Daily Fun", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1.3f)
                .height(62.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF29B6F6), Color(0xFF0288D1))
                    )
                )
                .border(2.dp, Color.White, RoundedCornerShape(24.dp))
                .clickable {
                    audioEngine.playSoundEffect("button_tap")
                    onPlayNowClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "▶️", fontSize = 22.sp, modifier = Modifier.padding(end = 4.dp))
                Text(text = "PLAY NOW", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 17.sp)
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFFFD54F))
                .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(20.dp))
                .clickable {
                    audioEngine.playSoundEffect("button_tap")
                    onParentZoneClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🔒", fontSize = 16.sp, modifier = Modifier.padding(end = 4.dp))
                Text(text = "Parents", fontWeight = FontWeight.Bold, color = DarkNavyText, fontSize = 14.sp)
            }
        }
    }
}