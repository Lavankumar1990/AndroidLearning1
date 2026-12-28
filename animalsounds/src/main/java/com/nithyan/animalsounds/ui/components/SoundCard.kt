package com.nithyan.animalsounds.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.animalsounds.data.SoundCategory
import com.nithyan.animalsounds.data.SoundItem
import com.nithyan.animalsounds.ui.theme.BirdsCardBg
import com.nithyan.animalsounds.ui.theme.BirdsCardBgDark
import com.nithyan.animalsounds.ui.theme.BrightCoral
import com.nithyan.animalsounds.ui.theme.BugsCardBg
import com.nithyan.animalsounds.ui.theme.BugsCardBgDark
import com.nithyan.animalsounds.ui.theme.FarmCardBg
import com.nithyan.animalsounds.ui.theme.FarmCardBgDark
import com.nithyan.animalsounds.ui.theme.InstrumentsCardBg
import com.nithyan.animalsounds.ui.theme.InstrumentsCardBgDark
import com.nithyan.animalsounds.ui.theme.MoreCardBg
import com.nithyan.animalsounds.ui.theme.MoreCardBgDark
import com.nithyan.animalsounds.ui.theme.NatureCardBg
import com.nithyan.animalsounds.ui.theme.NatureCardBgDark
import com.nithyan.animalsounds.ui.theme.OceanCardBg
import com.nithyan.animalsounds.ui.theme.OceanCardBgDark
import com.nithyan.animalsounds.ui.theme.VehiclesCardBg
import com.nithyan.animalsounds.ui.theme.VehiclesCardBgDark
import com.nithyan.animalsounds.ui.theme.WildCardBg
import com.nithyan.animalsounds.ui.theme.WildCardBgDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Big, rounded card item for a sound in the grid.
 *
 * Displays the animal emoji / illustration clearly with high-contrast toddler typography.
 * Supports Light & Dark themes.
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
    val isDark = isSystemInDarkTheme()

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
        SoundCategory.FARM -> if (isDark) FarmCardBgDark else FarmCardBg
        SoundCategory.WILD -> if (isDark) WildCardBgDark else WildCardBg
        SoundCategory.OCEAN -> if (isDark) OceanCardBgDark else OceanCardBg
        SoundCategory.BIRDS -> if (isDark) BirdsCardBgDark else BirdsCardBg
        SoundCategory.BUGS -> if (isDark) BugsCardBgDark else BugsCardBg
        SoundCategory.NATURE -> if (isDark) NatureCardBgDark else NatureCardBg
        SoundCategory.INSTRUMENTS -> if (isDark) InstrumentsCardBgDark else InstrumentsCardBg
        SoundCategory.VEHICLES -> if (isDark) VehiclesCardBgDark else VehiclesCardBg
        SoundCategory.MORE -> if (isDark) MoreCardBgDark else MoreCardBg
    }

    val highlightBorderColor = animateColorAsState(
        targetValue = if (isPlaying) BrightCoral else Color.Transparent,
        label = "border_color"
    )

    val imageBoxBg = if (isDark) Color(0xFF181818) else Color.White.copy(alpha = 0.9f)
    val soundTextBadgeBg = if (isPlaying) BrightCoral else (if (isDark) Color(0xFF181818) else Color.White.copy(alpha = 0.9f))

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
                        .background(imageBoxBg),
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
                    color = if (isDark) Color.White else Color(0xFF222222),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Onomatopoeia Sound Text (e.g., "Shankh-naad!")
                Surface(
                    shape = CircleShape,
                    color = soundTextBadgeBg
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
