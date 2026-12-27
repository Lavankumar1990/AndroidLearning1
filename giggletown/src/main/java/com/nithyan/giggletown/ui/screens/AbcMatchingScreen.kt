package com.nithyan.giggletown.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.AbcRepository
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.DarkNavyText
import kotlin.math.roundToInt

/**
 * Match Game: Matching capital letters to pictures/objects (Capital Mode) or Mama to Baby letters (Both Mode).
 */
@Composable
fun AbcMatchingScreen(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    onBackClick: () -> Unit
) {
    var roundIndex by remember { mutableIntStateOf(0) }
    val targetItem = AbcRepository.alphabetList[roundIndex % AbcRepository.alphabetList.size]
    val isCapitalOnly = toddlerSettings.isCapitalOnly

    val choices = remember(roundIndex) {
        val wrongChoices = AbcRepository.alphabetList.filter { it.uppercase != targetItem.uppercase }.shuffled().take(2)
        (wrongChoices + targetItem).shuffled()
    }

    var isMatched by remember { mutableStateOf(false) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val mamaScale by animateFloatAsState(
        targetValue = if (isMatched) 1.2f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "MamaScale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2F0CB), Color(0xFFB5EAD7), Color.White)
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Clean Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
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
                    text = "Letter Matching",
                    fontSize = if (isLandscape) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD54F))
                        .border(2.dp, DarkNavyText, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🧩", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isMatched) "🎉 MATCHED! ${targetItem.uppercase} is for ${targetItem.word}!"
                       else if (isCapitalOnly) "Match Letter ${targetItem.uppercase} to the correct Picture!"
                       else "Drag Mama ${targetItem.uppercase} to Baby ${targetItem.lowercase}!",
                fontSize = if (isLandscape) 17.sp else if (isTablet) 22.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkNavyText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLandscape) {
                // Landscape split layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Target Card Left
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .size(130.dp)
                                .scale(mamaScale)
                                .border(4.dp, if (isMatched) Color(0xFF4CAF50) else Color(0xFFFFB74D), CircleShape)
                                .clickable {
                                    val soundResId = targetItem.animalSoundResId
                                    val prompt = "Letter ${targetItem.uppercase}! ${targetItem.uppercase} is for ${targetItem.word}!"
                                    if (soundResId != null) {
                                        audioEngine.speakAndPlayAnimal(prompt, soundResId)
                                    } else {
                                        audioEngine.speak(prompt)
                                    }
                                },
                            shape = CircleShape,
                            colors = CardDefaults.cardColors(containerColor = if (isMatched) Color(0xFFC8E6C9) else Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = targetItem.uppercase, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0288D1))
                                Text(text = targetItem.word, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkNavyText)
                            }
                        }

                        if (isMatched) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ToddlerButton(
                                text = "Next Match ▶",
                                iconEmoji = "🌟",
                                onClick = {
                                    isMatched = false
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    roundIndex++
                                },
                                modifier = Modifier.fillMaxWidth(0.9f),
                                backgroundColor = Color(0xFF81C784),
                                gradientEndColor = Color(0xFF388E3C),
                                textColor = Color.White,
                                minHeight = 48.dp,
                                fontSizeSp = 16,
                                audioEngine = audioEngine
                            )
                        }
                    }

                    // Choices Right
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            choices.forEach { choice ->
                                val isTargetChoice = choice.uppercase == targetItem.uppercase

                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(choice.color)
                                        .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                                        .clickable {
                                            if (!isMatched) {
                                                if (isTargetChoice) {
                                                    isMatched = true
                                                    val soundResId = targetItem.animalSoundResId
                                                    val praise = "Awesome job! ${targetItem.uppercase} is for ${targetItem.word}!"
                                                    if (soundResId != null) {
                                                        audioEngine.speakAndPlayAnimal(praise, soundResId)
                                                    } else {
                                                        audioEngine.playSoundEffect("success")
                                                        audioEngine.speak(praise)
                                                    }
                                                } else {
                                                    audioEngine.playSoundEffect("button_tap")
                                                    audioEngine.speak("That's ${choice.word}! Try again!")
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = choice.emoji, fontSize = 32.sp)
                                        Text(
                                            text = if (isCapitalOnly) choice.word else choice.lowercase,
                                            fontSize = if (isCapitalOnly) 12.sp else 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DarkNavyText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout
                val mamaSize = if (isTablet) 180.dp else 140.dp
                val babySize = if (isTablet) 110.dp else 90.dp

                Card(
                    modifier = Modifier
                        .size(mamaSize)
                        .scale(mamaScale)
                        .border(4.dp, if (isMatched) Color(0xFF4CAF50) else Color(0xFFFFB74D), CircleShape)
                        .clickable {
                            val soundResId = targetItem.animalSoundResId
                            val prompt = "Letter ${targetItem.uppercase}! ${targetItem.uppercase} is for ${targetItem.word}!"
                            if (soundResId != null) {
                                audioEngine.speakAndPlayAnimal(prompt, soundResId)
                            } else {
                                audioEngine.speak(prompt)
                            }
                        },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = if (isMatched) Color(0xFFC8E6C9) else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = targetItem.uppercase, fontSize = if (isTablet) 64.sp else 48.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0288D1))
                        Text(text = targetItem.word, fontSize = if (isTablet) 20.sp else 16.sp, fontWeight = FontWeight.Bold, color = DarkNavyText)
                        if (isMatched) {
                            Text(text = "🌟 ${targetItem.emoji} 🌟", fontSize = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (isCapitalOnly) "Tap or drag the matching Picture:" else "Tap or drag the correct Baby Letter:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    choices.forEach { choice ->
                        val isTargetChoice = choice.uppercase == targetItem.uppercase

                        Box(
                            modifier = Modifier
                                .offset {
                                    if (isTargetChoice && !isMatched) {
                                        IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt())
                                    } else {
                                        IntOffset.Zero
                                    }
                                }
                                .size(babySize)
                                .clip(RoundedCornerShape(24.dp))
                                .background(choice.color)
                                .border(3.dp, Color.White, RoundedCornerShape(24.dp))
                                .pointerInput(choice, isMatched) {
                                    if (!isMatched) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                if (isTargetChoice && (dragOffsetY < -80f)) {
                                                    isMatched = true
                                                    audioEngine.playSoundEffect("success")
                                                    audioEngine.speak("Awesome job! ${targetItem.uppercase} is for ${targetItem.word}!")
                                                } else {
                                                    dragOffsetX = 0f
                                                    dragOffsetY = 0f
                                                }
                                            },
                                            onDrag = { _, dragAmount ->
                                                if (isTargetChoice) {
                                                    dragOffsetX += dragAmount.x
                                                    dragOffsetY += dragAmount.y
                                                }
                                            }
                                        )
                                    }
                                }
                                .clickable {
                                    if (!isMatched) {
                                        if (isTargetChoice) {
                                            isMatched = true
                                            val soundResId = targetItem.animalSoundResId
                                            val praise = "Awesome job! ${targetItem.uppercase} is for ${targetItem.word}!"
                                            if (soundResId != null) {
                                                audioEngine.speakAndPlayAnimal(praise, soundResId)
                                            } else {
                                                audioEngine.playSoundEffect("success")
                                                audioEngine.speak(praise)
                                            }
                                        } else {
                                            audioEngine.playSoundEffect("button_tap")
                                            audioEngine.speak("That's ${choice.word}! Try again!")
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = choice.emoji, fontSize = if (isTablet) 32.sp else 28.sp)
                                Text(
                                    text = if (isCapitalOnly) choice.word else choice.lowercase,
                                    fontSize = if (isCapitalOnly) 12.sp else 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (isMatched) {
                    ToddlerButton(
                        text = "Next Match ▶",
                        iconEmoji = "🌟",
                        onClick = {
                            isMatched = false
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            roundIndex++
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        backgroundColor = Color(0xFF81C784),
                        gradientEndColor = Color(0xFF388E3C),
                        textColor = Color.White,
                        minHeight = 56.dp,
                        fontSizeSp = 18,
                        audioEngine = audioEngine
                    )
                }
            }
        }
    }
}