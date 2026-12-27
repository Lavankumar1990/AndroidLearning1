package com.nithyan.giggletown.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.R
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * Top bar header with waving puppy mascot, GiggleTown ABCs & 1-100 banner, and audio toggle button.
 */
@Composable
fun MascotHeader(
    audioEngine: AudioEngine,
    modifier: Modifier = Modifier,
    titleSizeSp: Int = 26,
    mascotSizeDp: Dp = 64.dp
) {
    // Waving puppy mascot animation
    val infiniteTransition = rememberInfiniteTransition(label = "PuppyWave")
    val waveRotation by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PuppyWaveRotation"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BuntingFlagsHeader(height = 28.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Puppy Mascot Avatar
            Box(
                modifier = Modifier
                    .size(mascotSizeDp)
                    .rotate(waveRotation)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF176))
                    .border(3.dp, Color.White, CircleShape)
                    .clickable {
                        audioEngine.speakAndPlayAnimal(
                            text = "Woof woof! Welcome to Giggle Town!",
                            soundResId = R.raw.animal_dog,
                            maxDurationMs = 3500L
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🐶",
                    fontSize = (mascotSizeDp.value * 0.55).sp
                )
            }

            // Title Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .border(2.dp, Color(0xFF4FC3F7), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "GiggleTown",
                        fontSize = titleSizeSp.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0288D1)
                    )
                }

                Text(
                    text = "ABCs & 1-100",
                    fontSize = (titleSizeSp * 0.6).sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Sound Toggle Button
            IconButton(
                onClick = {
                    audioEngine.isMuted = !audioEngine.isMuted
                    if (!audioEngine.isMuted) {
                        audioEngine.playSoundEffect("button_tap")
                    }
                },
                modifier = Modifier
                    .size(mascotSizeDp)
                    .clip(CircleShape)
                    .background(if (audioEngine.isMutedState.value) Color(0xFFFFCDD2) else Color(0xFFC8E6C9))
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = if (audioEngine.isMutedState.value) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Toggle Audio",
                    tint = if (audioEngine.isMutedState.value) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                    modifier = Modifier.size((mascotSizeDp.value * 0.5).dp)
                )
            }
        }
    }
}