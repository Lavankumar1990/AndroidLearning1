package com.nithyan.giggletown.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.AbcRepository
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.DarkNavyText

data class TouchPoint(val offset: Offset, val isStart: Boolean = false)

/**
 * Tactile letter-tracing canvas with guided glowing stars following finger swipes.
 * Supports Capital Only (Default) and Both Cases modes.
 */
@Composable
fun AbcTracingScreen(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    onBackClick: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentLetter = AbcRepository.alphabetList[currentIndex]
    val isCapitalOnly = toddlerSettings.isCapitalOnly

    val touchPoints = remember { mutableStateListOf<TouchPoint>() }
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0F7FA))
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    text = if (isCapitalOnly) "Tracing ${currentLetter.uppercase}" else "Tracing ${currentLetter.uppercase}${currentLetter.lowercase}",
                    fontSize = if (isLandscape) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                // Clear canvas button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFCDD2))
                        .border(2.dp, Color(0xFFD32F2F), CircleShape)
                        .clickable {
                            touchPoints.clear()
                            audioEngine.playSoundEffect("pop")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🧹", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLandscape) {
                // Landscape Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gigantic Tracing Canvas Container
                    Box(
                        modifier = Modifier
                            .weight(1.8f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White)
                            .border(4.dp, currentLetter.color, RoundedCornerShape(28.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(currentIndex) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            touchPoints.add(TouchPoint(offset, isStart = true))
                                            audioEngine.playSoundEffect("button_tap")
                                        },
                                        onDrag = { change, _ ->
                                            touchPoints.add(TouchPoint(change.position, isStart = false))
                                        },
                                        onDragEnd = {
                                            val soundResId = currentLetter.animalSoundResId
                                            if (soundResId != null) {
                                                audioEngine.speakAndPlayAnimal("Great tracing!", soundResId)
                                            } else {
                                                audioEngine.playSoundEffect("star_chime")
                                                audioEngine.speak("Great tracing!")
                                            }
                                        }
                                    )
                                }
                        ) {
                            val w = size.width
                            val h = size.height

                            val lineY1 = h * 0.22f
                            val lineY2 = h * 0.50f
                            val lineY3 = h * 0.78f

                            drawLine(Color(0xFFFF8A80), Offset(0f, lineY1), Offset(w, lineY1), strokeWidth = 3.dp.toPx())
                            drawLine(Color(0xFF90CAF9), Offset(0f, lineY2), Offset(w, lineY2), strokeWidth = 2.dp.toPx())
                            drawLine(Color(0xFFFF8A80), Offset(0f, lineY3), Offset(w, lineY3), strokeWidth = 3.dp.toPx())

                            val displayText = if (isCapitalOnly) currentLetter.uppercase else "${currentLetter.uppercase} ${currentLetter.lowercase}"
                            val dynamicFontSize = (minOf(w, h) * if (isCapitalOnly) 0.60f else 0.48f).sp
                            val textLayoutResult = textMeasurer.measure(
                                text = displayText,
                                style = TextStyle(
                                    fontSize = dynamicFontSize,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.LightGray.copy(alpha = 0.5f)
                                )
                            )

                            drawText(
                                textLayoutResult = textLayoutResult,
                                topLeft = Offset(
                                    x = (w - textLayoutResult.size.width) / 2f,
                                    y = (h - textLayoutResult.size.height) / 2f
                                )
                            )

                            val pointsSnapshot = touchPoints.toList()
                            if (pointsSnapshot.isNotEmpty()) {
                                val path = Path()
                                var isFirst = true

                                pointsSnapshot.forEach { point ->
                                    if (point.isStart || isFirst) {
                                        path.moveTo(point.offset.x, point.offset.y)
                                        isFirst = false
                                    } else {
                                        path.lineTo(point.offset.x, point.offset.y)
                                    }
                                }

                                drawPath(
                                    path = path,
                                    color = Color(0xFFFF4081),
                                    style = Stroke(
                                        width = 44.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )

                                pointsSnapshot.takeLast(16).forEachIndexed { idx, pt ->
                                    val starSize = 24.dp.toPx() * (idx / 16f)
                                    drawCircle(
                                        color = Color(0xFFFFD54F),
                                        radius = starSize,
                                        center = pt.offset
                                    )
                                }
                            }
                        }
                    }

                    // Right Side Controls
                    Column(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Trace with finger! 👆",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkNavyText
                            )
                            Text(
                                text = currentLetter.word,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0288D1)
                            )
                            Text(
                                text = currentLetter.emoji,
                                fontSize = 48.sp,
                                modifier = Modifier.clickable {
                                    currentLetter.animalSoundResId?.let { audioEngine.playAnimalSound(it) }
                                }
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ToddlerButton(
                                text = "◀ Prev",
                                onClick = {
                                    touchPoints.clear()
                                    if (currentIndex > 0) currentIndex-- else currentIndex = AbcRepository.alphabetList.size - 1
                                },
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = Color(0xFFFFB74D),
                                gradientEndColor = Color(0xFFF57C00),
                                textColor = Color.White,
                                minHeight = 48.dp,
                                fontSizeSp = 16,
                                audioEngine = audioEngine
                            )

                            ToddlerButton(
                                text = "Next Letter ▶",
                                onClick = {
                                    touchPoints.clear()
                                    if (currentIndex < AbcRepository.alphabetList.size - 1) currentIndex++ else currentIndex = 0
                                },
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = Color(0xFF4FC3F7),
                                gradientEndColor = Color(0xFF0288D1),
                                textColor = Color.White,
                                minHeight = 48.dp,
                                fontSizeSp = 16,
                                audioEngine = audioEngine
                            )
                        }
                    }
                }
            } else {
                // Portrait Layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White)
                        .border(4.dp, currentLetter.color, RoundedCornerShape(32.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentIndex) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        touchPoints.add(TouchPoint(offset, isStart = true))
                                        audioEngine.playSoundEffect("button_tap")
                                    },
                                    onDrag = { change, _ ->
                                        touchPoints.add(TouchPoint(change.position, isStart = false))
                                    },
                                    onDragEnd = {
                                        val soundResId = currentLetter.animalSoundResId
                                        if (soundResId != null) {
                                            audioEngine.speakAndPlayAnimal("Great tracing!", soundResId)
                                        } else {
                                            audioEngine.playSoundEffect("star_chime")
                                            audioEngine.speak("Great tracing!")
                                        }
                                    }
                                )
                            }
                    ) {
                        val w = size.width
                        val h = size.height

                        val lineY1 = h * 0.22f
                        val lineY2 = h * 0.50f
                        val lineY3 = h * 0.78f

                        drawLine(Color(0xFFFF8A80), Offset(0f, lineY1), Offset(w, lineY1), strokeWidth = 3.dp.toPx())
                        drawLine(Color(0xFF90CAF9), Offset(0f, lineY2), Offset(w, lineY2), strokeWidth = 2.dp.toPx())
                        drawLine(Color(0xFFFF8A80), Offset(0f, lineY3), Offset(w, lineY3), strokeWidth = 3.dp.toPx())

                        val displayText = if (isCapitalOnly) currentLetter.uppercase else "${currentLetter.uppercase} ${currentLetter.lowercase}"
                        val dynamicFontSize = (minOf(w, h) * if (isCapitalOnly) 0.52f else 0.42f).sp

                        val textLayoutResult = textMeasurer.measure(
                            text = displayText,
                            style = TextStyle(
                                fontSize = dynamicFontSize,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.LightGray.copy(alpha = 0.5f)
                            )
                        )

                        drawText(
                            textLayoutResult = textLayoutResult,
                            topLeft = Offset(
                                x = (w - textLayoutResult.size.width) / 2f,
                                y = (h - textLayoutResult.size.height) / 2f
                            )
                        )

                        val pointsSnapshot = touchPoints.toList()
                        if (pointsSnapshot.isNotEmpty()) {
                            val path = Path()
                            var isFirst = true

                            pointsSnapshot.forEach { point ->
                                if (point.isStart || isFirst) {
                                    path.moveTo(point.offset.x, point.offset.y)
                                    isFirst = false
                                } else {
                                    path.lineTo(point.offset.x, point.offset.y)
                                }
                            }

                            drawPath(
                                path = path,
                                color = Color(0xFFFF4081),
                                style = Stroke(
                                    width = 44.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            pointsSnapshot.takeLast(16).forEachIndexed { idx, pt ->
                                val starSize = 24.dp.toPx() * (idx / 16f)
                                drawCircle(
                                    color = Color(0xFFFFD54F),
                                    radius = starSize,
                                    center = pt.offset
                                )
                            }
                        }
                    }

                    Text(
                        text = "Trace with your finger! 👆",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Gray,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ToddlerButton(
                        text = "◀ Prev",
                        onClick = {
                            touchPoints.clear()
                            if (currentIndex > 0) currentIndex-- else currentIndex = AbcRepository.alphabetList.size - 1
                        },
                        modifier = Modifier.weight(1f),
                        backgroundColor = Color(0xFFFFB74D),
                        gradientEndColor = Color(0xFFF57C00),
                        textColor = Color.White,
                        minHeight = 56.dp,
                        fontSizeSp = 18,
                        audioEngine = audioEngine
                    )

                    Spacer(modifier = Modifier.size(12.dp))

                    ToddlerButton(
                        text = "Next Letter ▶",
                        onClick = {
                            touchPoints.clear()
                            if (currentIndex < AbcRepository.alphabetList.size - 1) currentIndex++ else currentIndex = 0
                        },
                        modifier = Modifier.weight(1f),
                        backgroundColor = Color(0xFF4FC3F7),
                        gradientEndColor = Color(0xFF0288D1),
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