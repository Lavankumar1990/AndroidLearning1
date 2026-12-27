package com.nithyan.animalsounds.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.animalsounds.data.SoundCategory
import com.nithyan.animalsounds.data.SoundItem
import com.nithyan.animalsounds.ui.theme.BirdsCardBg
import com.nithyan.animalsounds.ui.theme.BrightCoral
import com.nithyan.animalsounds.ui.theme.FarmCardBg
import com.nithyan.animalsounds.ui.theme.InstrumentsCardBg
import com.nithyan.animalsounds.ui.theme.MoreCardBg
import com.nithyan.animalsounds.ui.theme.WildCardBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Big, rounded card item for a sound in the 2-column grid.
 *
 * Displays the animal emoji / illustration clearly with high-contrast toddler typography.
 */
@Composable
fun SoundCard(
    item: SoundItem,
    isPlaying: Boolean,
    onSoundClick: (SoundItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.92f
            isPlaying -> 1.03f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_bounce"
    )

    val cardBgColor = when (item.category) {
        SoundCategory.FARM -> FarmCardBg
        SoundCategory.WILD -> WildCardBg
        SoundCategory.BIRDS -> BirdsCardBg
        SoundCategory.INSTRUMENTS -> InstrumentsCardBg
        SoundCategory.MORE -> MoreCardBg
    }

    val highlightBorderColor = animateColorAsState(
        targetValue = if (isPlaying) BrightCoral else Color.Transparent,
        label = "border_color"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(185.dp)
            .clickable {
                scope.launch {
                    isPressed = true
                    delay(120)
                    isPressed = false
                }
                onSoundClick(item)
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPlaying) 8.dp else 3.dp
        ),
        border = if (isPlaying) BorderStroke(4.dp, highlightBorderColor.value) else null
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Big Main Image Display (Custom Drawable Illustration or Emoji)
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.useDrawable) {
                        Image(
                            painter = painterResource(id = item.imageRes),
                            contentDescription = item.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                        )
                    } else {
                        Text(
                            text = item.emoji,
                            fontSize = 52.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sound Item Name
                Text(
                    text = item.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Onomatopoeia Sound Text (e.g., "Shankh-naad!")
                Surface(
                    shape = CircleShape,
                    color = if (isPlaying) BrightCoral else Color.White.copy(alpha = 0.9f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.soundText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPlaying) Color.White else BrightCoral
                        )
                    }
                }
            }
        }
    }
}
