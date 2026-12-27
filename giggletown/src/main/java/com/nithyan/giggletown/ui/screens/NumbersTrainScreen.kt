package com.nithyan.giggletown.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.NumberRepository
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * Number Train Screen with 10-number chapters and interactive chugging train carriages up to 100.
 * Clean, non-overlapping design for Portrait and Landscape modes.
 */
@Composable
fun NumbersTrainScreen(
    audioEngine: AudioEngine,
    initialChapterId: Int = 1,
    onBackClick: () -> Unit
) {
    var selectedChapterId by remember { mutableIntStateOf(initialChapterId) }
    val currentChapter = NumberRepository.chapters.find { it.id == selectedChapterId } ?: NumberRepository.chapters.first()

    val infiniteTransition = rememberInfiniteTransition(label = "TrainChugging")
    val trainTilt by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(300), RepeatMode.Reverse),
        label = "TrainTilt"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFE082), Color(0xFFFFD54F))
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
            // Clean Top Bar with clear safe padding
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
                    text = "Number Train 🚂",
                    fontSize = if (isLandscape) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4FC3F7))
                        .border(2.dp, DarkNavyText, CircleShape)
                        .clickable {
                            val soundResId = currentChapter.animalSoundResId
                            if (soundResId != null) {
                                audioEngine.speakAndPlayAnimal("Choo Choo! ${currentChapter.title}! Chapter ${currentChapter.rangeText}!", soundResId)
                            } else {
                                audioEngine.playSoundEffect("train_whistle")
                                audioEngine.speak("Choo Choo! Chapter ${currentChapter.rangeText}!")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "📢", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chapter Tabs Selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(NumberRepository.chapters) { chapter ->
                    val isSelected = chapter.id == selectedChapterId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0xFFFF8F00) else chapter.cardColor)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                selectedChapterId = chapter.id
                                audioEngine.playSoundEffect("button_tap")
                                val soundResId = chapter.animalSoundResId
                                if (soundResId != null) {
                                    audioEngine.speakAndPlayAnimal("${chapter.title}! Chapter ${chapter.rangeText}", soundResId)
                                } else {
                                    audioEngine.speak("Chapter ${chapter.rangeText}")
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${chapter.iconEmoji} ${chapter.rangeText}",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else DarkNavyText,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Train Chugging Display Card
            val trainCardHeight = if (isLandscape) 180.dp else if (isTablet) 300.dp else 240.dp
            val carriageHeight = if (isLandscape) 140.dp else 170.dp
            val carriageWidth = if (isLandscape) 110.dp else 125.dp

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trainCardHeight)
                    .border(3.dp, Color.White, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Train Engine
                        Box(
                            modifier = Modifier
                                .rotate(trainTilt)
                                .size(width = carriageWidth, height = carriageHeight)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFE53935))
                                .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                                .clickable {
                                    audioEngine.playSoundEffect("train_whistle")
                                    audioEngine.speak("Choo Choo! Let's count!")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🚂", fontSize = if (isLandscape) 40.sp else 48.sp)
                                Text(
                                    text = "ENGINE",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Choo Choo!",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Yellow,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Carriages
                        (currentChapter.startNum..currentChapter.endNum).forEach { num ->
                            Text(text = "🔗", fontSize = 16.sp)

                            Box(
                                modifier = Modifier
                                    .size(width = carriageWidth, height = carriageHeight)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(NumberRepository.pastelColors[(num - 1) % NumberRepository.pastelColors.size])
                                    .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                                    .clickable {
                                        audioEngine.speakNumber(num)
                                        audioEngine.playSoundEffect("star_chime")
                                    }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$num",
                                        fontSize = if (isLandscape) 28.sp else 34.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkNavyText
                                    )

                                    val emoji = currentChapter.iconEmoji
                                    val countDisplay = if (num <= 10) num else (num % 10).let { if (it == 0) 10 else it }

                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        repeat(countDisplay.coerceAtMost(4)) {
                                            Text(text = emoji, fontSize = if (isLandscape) 14.sp else 16.sp)
                                        }
                                    }

                                    Text(
                                        text = "Carriage $num",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavyText.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Objects Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentChapter.iconEmoji} ${currentChapter.title}:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                (currentChapter.startNum..currentChapter.endNum).forEach { num ->
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.dp, Color(0xFFFFB74D), CircleShape)
                            .clickable {
                                audioEngine.speak("$num ${currentChapter.iconEmoji}")
                                audioEngine.playSoundEffect("button_tap")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$num",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = DarkNavyText
                        )
                    }
                }
            }
        }
    }
}