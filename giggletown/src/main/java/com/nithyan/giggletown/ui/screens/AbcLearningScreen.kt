package com.nithyan.giggletown.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.AbcRepository
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.components.BuntingFlagsHeader
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * ABCs Learning Screen supporting Capital Only (Default) and Both Cases modes.
 */
@Composable
fun AbcLearningScreen(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    onBackClick: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentLetter = AbcRepository.alphabetList[currentIndex]
    val isCapitalOnly = toddlerSettings.isCapitalOnly

    val letterSpeechText = if (isCapitalOnly) {
        "Letter ${currentLetter.uppercase}! ${currentLetter.uppercase} is for ${currentLetter.word}!"
    } else {
        "Big ${currentLetter.uppercase}, little ${currentLetter.lowercase}! ${currentLetter.uppercase} is for ${currentLetter.word}!"
    }

    // Stop any lingering animal sound when leaving this screen
    DisposableEffect(audioEngine) {
        onDispose {
            audioEngine.stopAnimalSound()
        }
    }

    // Voiceover (plus real animal sound) on letter change
    LaunchedEffect(currentIndex, isCapitalOnly) {
        val soundResId = currentLetter.animalSoundResId
        if (soundResId != null) {
            audioEngine.speakAndPlayAnimal(letterSpeechText, soundResId)
        } else {
            audioEngine.speak(letterSpeechText)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        currentLetter.color,
                        Color.White
                    )
                )
            )
    ) {
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isLandscape) {
                BuntingFlagsHeader(height = 20.dp)
            }

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        audioEngine.playSoundEffect("button_tap")
                        onBackClick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, DarkNavyText, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkNavyText,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = if (isCapitalOnly) "CAPITAL ABCs" else "BIG & small ABCs",
                    fontSize = if (isLandscape) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF176))
                        .border(2.dp, DarkNavyText, CircleShape)
                        .clickable {
                            val soundResId = currentLetter.animalSoundResId
                            if (soundResId != null) {
                                audioEngine.speakAndPlayAnimal(currentLetter.sentence, soundResId)
                            } else {
                                audioEngine.speak(currentLetter.sentence)
                                audioEngine.playSoundEffect("star_chime")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🔊", fontSize = 24.sp)
                }
            }

            if (isLandscape) {
                // Landscape split layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(3.dp, Color.White, RoundedCornerShape(24.dp))
                                .clickable {
                                    val soundResId = currentLetter.animalSoundResId
                                    if (soundResId != null) {
                                        audioEngine.speakAndPlayAnimal(letterSpeechText, soundResId)
                                    } else {
                                        audioEngine.speak(letterSpeechText)
                                        audioEngine.playSoundEffect("star_chime")
                                    }
                                },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = currentLetter.uppercase,
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF0288D1)
                                    )
                                    if (!isCapitalOnly) {
                                        Spacer(modifier = Modifier.size(10.dp))
                                        Text(
                                            text = currentLetter.lowercase,
                                            fontSize = 38.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE91E63)
                                        )
                                    }
                                    Text(text = " ${currentLetter.emoji}", fontSize = 38.sp)
                                }
                                Text(
                                    text = currentLetter.word,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyText
                                )
                                Text(
                                    text = "\"${currentLetter.sentence}\"",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                currentLetter.animalSoundResId?.let { soundResId ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(currentLetter.color)
                                            .border(2.dp, DarkNavyText, RoundedCornerShape(16.dp))
                                            .clickable { audioEngine.playAnimalSound(soundResId) }
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "🔊 Hear the ${currentLetter.word}!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DarkNavyText
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ToddlerButton(
                                text = "◀ Prev",
                                onClick = {
                                    if (currentIndex > 0) currentIndex-- else currentIndex = AbcRepository.alphabetList.size - 1
                                },
                                modifier = Modifier.weight(1f),
                                backgroundColor = Color(0xFFFFB74D),
                                gradientEndColor = Color(0xFFF57C00),
                                textColor = Color.White,
                                minHeight = 44.dp,
                                fontSizeSp = 15,
                                audioEngine = audioEngine
                            )

                            ToddlerButton(
                                text = "Next ▶",
                                onClick = {
                                    if (currentIndex < AbcRepository.alphabetList.size - 1) currentIndex++ else currentIndex = 0
                                },
                                modifier = Modifier.weight(1f),
                                backgroundColor = Color(0xFF4FC3F7),
                                gradientEndColor = Color(0xFF0288D1),
                                textColor = Color.White,
                                minHeight = 44.dp,
                                fontSizeSp = 15,
                                audioEngine = audioEngine
                            )
                        }
                    }

                    // Right column: Alphabet grid
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(6),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(AbcRepository.alphabetList.indices.toList()) { index ->
                                val item = AbcRepository.alphabetList[index]
                                val isSelected = index == currentIndex
                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.1f else 1.0f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "GridScale"
                                )

                                Box(
                                    modifier = Modifier
                                        .scale(scale)
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) Color(0xFFFFD54F) else item.color)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) DarkNavyText else Color.White,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            currentIndex = index
                                            audioEngine.playSoundEffect("button_tap")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isCapitalOnly) item.uppercase else "${item.uppercase}${item.lowercase}",
                                        fontSize = if (isCapitalOnly) 17.sp else 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkNavyText
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout
                val cardHeight = if (isTablet) 280.dp else 220.dp
                val letterFontSize = if (isTablet) 76.sp else 62.sp

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = cardHeight)
                        .border(4.dp, Color.White, RoundedCornerShape(32.dp))
                        .clickable {
                            val soundResId = currentLetter.animalSoundResId
                            if (soundResId != null) {
                                audioEngine.speakAndPlayAnimal(letterSpeechText, soundResId)
                            } else {
                                audioEngine.speak(letterSpeechText)
                                audioEngine.playSoundEffect("star_chime")
                            }
                        },
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = cardHeight)
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = currentLetter.uppercase,
                                fontSize = letterFontSize,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0288D1)
                            )
                            if (!isCapitalOnly) {
                                Spacer(modifier = Modifier.size(16.dp))
                                Text(
                                    text = currentLetter.lowercase,
                                    fontSize = (letterFontSize.value * 0.85).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE91E63)
                                )
                            }
                        }

                        Text(text = currentLetter.emoji, fontSize = if (isTablet) 64.sp else 48.sp)
                        Text(
                            text = currentLetter.word,
                            fontSize = if (isTablet) 30.sp else 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkNavyText
                        )
                        Text(
                            text = "\"${currentLetter.sentence}\"",
                            fontSize = if (isTablet) 16.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        currentLetter.animalSoundResId?.let { soundResId ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(currentLetter.color)
                                    .border(2.dp, DarkNavyText, RoundedCornerShape(18.dp))
                                    .clickable { audioEngine.playAnimalSound(soundResId) }
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "🔊 Hear the ${currentLetter.word}!",
                                    fontSize = if (isTablet) 15.sp else 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToddlerButton(
                        text = "◀ Prev",
                        onClick = {
                            if (currentIndex > 0) currentIndex-- else currentIndex = AbcRepository.alphabetList.size - 1
                        },
                        modifier = Modifier.weight(1f),
                        backgroundColor = Color(0xFFFFB74D),
                        gradientEndColor = Color(0xFFF57C00),
                        textColor = Color.White,
                        minHeight = 56.dp,
                        fontSizeSp = 17,
                        audioEngine = audioEngine
                    )

                    Spacer(modifier = Modifier.size(12.dp))

                    ToddlerButton(
                        text = "Next ▶",
                        onClick = {
                            if (currentIndex < AbcRepository.alphabetList.size - 1) currentIndex++ else currentIndex = 0
                        },
                        modifier = Modifier.weight(1f),
                        backgroundColor = Color(0xFF4FC3F7),
                        gradientEndColor = Color(0xFF0288D1),
                        textColor = Color.White,
                        minHeight = 56.dp,
                        fontSizeSp = 17,
                        audioEngine = audioEngine
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tap any letter to hear its sound:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isTablet) 7 else 5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(AbcRepository.alphabetList.indices.toList()) { index ->
                        val item = AbcRepository.alphabetList[index]
                        val isSelected = index == currentIndex
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.15f else 1.0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "GridScale"
                        )

                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) Color(0xFFFFD54F) else item.color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) DarkNavyText else Color.White,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    currentIndex = index
                                    audioEngine.playSoundEffect("button_tap")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isCapitalOnly) item.uppercase else "${item.uppercase}${item.lowercase}",
                                fontSize = if (isCapitalOnly) 18.sp else 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkNavyText
                            )
                        }
                    }
                }
            }
        }
    }
}