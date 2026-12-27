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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * Animated "Tap & Sing Along!" banner with audio waves graphics.
 */
@Composable
fun AudioWavesBanner(
    audioEngine: AudioEngine,
    modifier: Modifier = Modifier,
    onSingAlongClick: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AudioWaves")

    // Bouncing wave bars animations
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = 8f, targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(350), RepeatMode.Reverse), label = "Bar1"
    )
    val bar2Height by infiniteTransition.animateFloat(
        initialValue = 20f, targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse), label = "Bar2"
    )
    val bar3Height by infiniteTransition.animateFloat(
        initialValue = 12f, targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "Bar3"
    )

    val shape = RoundedCornerShape(24.dp)
    val gradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFFFF80AB), Color(0xFFFF4081), Color(0xFFBA68C8))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gradient)
            .border(2.dp, Color.White, shape)
            .clickable {
                audioEngine.speak("A B C D E F G! Sing along with me!")
                audioEngine.playSoundEffect("success")
                onSingAlongClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "🎵", fontSize = 22.sp, modifier = Modifier.padding(end = 8.dp))

            // Audio Wave Graphic Bars
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Box(modifier = Modifier.width(4.dp).height(bar1Height.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.width(4.dp).height(bar2Height.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.width(4.dp).height(bar3Height.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.width(4.dp).height(bar1Height.dp).background(Color.White, RoundedCornerShape(2.dp)))
            }

            Text(
                text = "Tap & Sing Along!",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(text = "🎶", fontSize = 22.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}