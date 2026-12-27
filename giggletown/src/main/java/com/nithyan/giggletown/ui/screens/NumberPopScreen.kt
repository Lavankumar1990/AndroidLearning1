package com.nithyan.giggletown.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.NumberBalloon
import com.nithyan.giggletown.data.NumberRepository
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * "Pop to 100!" Mode: Floating balloons with numbers 1 to 100.
 * Clean, non-overlapping spacing for Portrait and Landscape orientations.
 */
@Composable
fun NumberPopScreen(
    audioEngine: AudioEngine,
    onBackClick: () -> Unit
) {
    var maxRange by remember { mutableIntStateOf(20) }
    var nextTargetNumber by remember { mutableIntStateOf(1) }
    var poppedCount by remember { mutableIntStateOf(0) }

    val poppedNumbers = remember { mutableStateListOf<Int>() }

    val currentBalloons = remember(maxRange) {
        NumberRepository.getBalloonsForRange(1, maxRange)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE1F5FE),
                        Color(0xFFFFF3E0),
                        Color(0xFFF3E5F5)
                    )
                )
            )
    ) {
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth > 600.dp
        val balloonSize = if (isLandscape) 56.dp else if (isTablet) 84.dp else 66.dp
        val gridColumns = if (isLandscape) 7 else if (isTablet) 5 else 4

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
                    text = "Pop to 100! 🎈",
                    fontSize = if (isLandscape) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                // Score / Star counter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFF176))
                        .border(2.dp, DarkNavyText, RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⭐ ", fontSize = 14.sp)
                        Text(
                            text = "$poppedCount / $maxRange",
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkNavyText,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Range Selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mode:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DarkNavyText
                )

                listOf(10, 20, 50, 100).forEach { rangeVal ->
                    val isSelected = maxRange == rangeVal
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFFBA68C8) else Color.White)
                            .border(2.dp, if (isSelected) Color.White else Color.Gray, CircleShape)
                            .clickable {
                                maxRange = rangeVal
                                poppedNumbers.clear()
                                nextTargetNumber = 1
                                poppedCount = 0
                                audioEngine.playSoundEffect("button_tap")
                                audioEngine.speak("Pop to $rangeVal!")
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "1-$rangeVal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else DarkNavyText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap number $nextTargetNumber to pop! 🎈",
                fontSize = if (isLandscape) 15.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFC2185B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Balloon Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(currentBalloons) { balloon ->
                    val isPopped = poppedNumbers.contains(balloon.number)
                    val isNextTarget = balloon.number == nextTargetNumber

                    val scale by animateFloatAsState(
                        targetValue = if (isPopped) 0.0f else if (isNextTarget) 1.15f else 1.0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "BalloonScale"
                    )

                    if (!isPopped) {
                        BalloonItemView(
                            balloon = balloon,
                            balloonSize = balloonSize,
                            scale = scale,
                            isNextTarget = isNextTarget,
                            onClick = {
                                if (balloon.number == nextTargetNumber) {
                                    poppedNumbers.add(balloon.number)
                                    poppedCount++
                                    nextTargetNumber++

                                    audioEngine.playSoundEffect("pop")
                                    audioEngine.speakNumber(balloon.number)

                                    if (poppedCount >= maxRange) {
                                        audioEngine.playSoundEffect("success")
                                        audioEngine.speak("Hooray! You popped all $maxRange balloons!")
                                    }
                                } else {
                                    audioEngine.playSoundEffect("button_tap")
                                    audioEngine.speak("Find number $nextTargetNumber!")
                                }
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier.size(balloonSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "✨", fontSize = 22.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalloonItemView(
    balloon: NumberBalloon,
    balloonSize: androidx.compose.ui.unit.Dp,
    scale: Float,
    isNextTarget: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .scale(scale)
            .size(balloonSize)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(width = balloonSize * 0.85f, height = balloonSize * 0.95f)
                    .clip(CircleShape)
                    .background(balloon.color)
                    .border(
                        width = if (isNextTarget) 3.dp else 1.dp,
                        color = if (isNextTarget) Color(0xFFC2185B) else Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${balloon.number}",
                        fontSize = (balloonSize.value * 0.32).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkNavyText
                    )
                    Text(
                        text = balloon.emoji,
                        fontSize = (balloonSize.value * 0.25).sp
                    )
                }
            }

            Canvas(modifier = Modifier.size(width = 2.dp, height = 8.dp)) {
                drawLine(
                    color = Color.Gray,
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}