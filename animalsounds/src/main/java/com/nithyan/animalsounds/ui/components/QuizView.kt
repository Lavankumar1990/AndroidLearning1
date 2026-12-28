package com.nithyan.animalsounds.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.animalsounds.data.SoundItem
import com.nithyan.animalsounds.ui.QuizState
import com.nithyan.animalsounds.ui.theme.BrightCoral
import com.nithyan.animalsounds.ui.theme.MintGreen
import com.nithyan.animalsounds.ui.theme.QuizSuccessBg
import com.nithyan.animalsounds.ui.theme.QuizSuccessBgDark
import com.nithyan.animalsounds.ui.theme.QuizSuccessText
import com.nithyan.animalsounds.ui.theme.QuizSuccessTextDark
import com.nithyan.animalsounds.ui.theme.QuizTryAgainBg
import com.nithyan.animalsounds.ui.theme.QuizTryAgainBgDark
import com.nithyan.animalsounds.ui.theme.QuizTryAgainText
import com.nithyan.animalsounds.ui.theme.QuizTryAgainTextDark
import com.nithyan.animalsounds.ui.theme.SunshineYellow

/**
 * Toddler-friendly Quiz Mode view: "Guess the Sound!".
 *
 * Designed with responsive Landscape mode support & Light/Dark theme support.
 */
@Composable
fun QuizView(
    quizState: QuizState,
    isPlayingSound: Boolean,
    onReplaySound: () -> Unit,
    onOptionSelected: (SoundItem) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        QuizViewLandscape(
            quizState = quizState,
            isPlayingSound = isPlayingSound,
            onReplaySound = onReplaySound,
            onOptionSelected = onOptionSelected,
            onNextQuestion = onNextQuestion,
            modifier = modifier
        )
    } else {
        QuizViewPortrait(
            quizState = quizState,
            isPlayingSound = isPlayingSound,
            onReplaySound = onReplaySound,
            onOptionSelected = onOptionSelected,
            onNextQuestion = onNextQuestion,
            modifier = modifier
        )
    }
}

@Composable
private fun QuizViewPortrait(
    quizState: QuizState,
    isPlayingSound: Boolean,
    onReplaySound: () -> Unit,
    onOptionSelected: (SoundItem) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MysterySoundCard(
            quizState = quizState,
            isPlayingSound = isPlayingSound,
            onReplaySound = onReplaySound,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        FeedbackBanner(
            quizState = quizState,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Which animal or sound is it?",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quizState.options.forEach { option ->
                Box(modifier = Modifier.weight(1f)) {
                    OptionCard(
                        option = option,
                        quizState = quizState,
                        onOptionSelected = onOptionSelected
                    )
                }
            }
        }

        QuizActionButtons(
            quizState = quizState,
            onNextQuestion = onNextQuestion,
            onReplaySound = onReplaySound
        )
    }
}

@Composable
private fun QuizViewLandscape(
    quizState: QuizState,
    isPlayingSound: Boolean,
    onReplaySound: () -> Unit,
    onOptionSelected: (SoundItem) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Column: Mystery Card + Feedback Banner + Buttons
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MysterySoundCard(
                quizState = quizState,
                isPlayingSound = isPlayingSound,
                onReplaySound = onReplaySound,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            FeedbackBanner(
                quizState = quizState,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            QuizActionButtons(
                quizState = quizState,
                onNextQuestion = onNextQuestion,
                onReplaySound = onReplaySound
            )
        }

        // Right Column: Prompt + 3 Options Grid
        Column(
            modifier = Modifier.weight(1.2f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Which animal or sound is it?",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quizState.options.forEach { option ->
                    Box(modifier = Modifier.weight(1f)) {
                        OptionCard(
                            option = option,
                            quizState = quizState,
                            onOptionSelected = onOptionSelected
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MysterySoundCard(
    quizState: QuizState,
    isPlayingSound: Boolean,
    onReplaySound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val cardBg = if (isDark) Color(0xFF23201A) else Color(0xFFFFF8E1)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SunshineYellow
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Streak",
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Streak: ${quizState.streakCount}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }
                }

                Text(
                    text = "Guess the Sound! ❓",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrightCoral
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val infiniteTransition = rememberInfiniteTransition(label = "speaker_pulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse_scale"
            )

            Surface(
                modifier = Modifier
                    .scale(if (isPlayingSound) pulseScale else 1.0f)
                    .size(80.dp)
                    .clip(CircleShape)
                    .clickable { onReplaySound() },
                shape = CircleShape,
                color = BrightCoral,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to sound",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isPlayingSound) "Playing sound... 🔊" else "Tap speaker to hear! 👂",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeedbackBanner(
    quizState: QuizState,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = quizState.isAnswered,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        val isCorrect = quizState.isCorrect == true
        val isDark = isSystemInDarkTheme()

        val bannerBg = if (isCorrect) {
            if (isDark) QuizSuccessBgDark else QuizSuccessBg
        } else {
            if (isDark) QuizTryAgainBgDark else QuizTryAgainBg
        }

        val bannerTextColor = if (isCorrect) {
            if (isDark) QuizSuccessTextDark else QuizSuccessText
        } else {
            if (isDark) QuizTryAgainTextDark else QuizTryAgainText
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = bannerBg)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = bannerTextColor,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isCorrect) "Hooray! Super Job! 🎉 ⭐" else "Oops! Try again! 🐶",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = bannerTextColor
                )
            }
        }
    }
}

@Composable
private fun OptionCard(
    option: SoundItem,
    quizState: QuizState,
    onOptionSelected: (SoundItem) -> Unit
) {
    val isSelected = quizState.selectedOptionId == option.id
    val isTarget = option.id == quizState.targetSound.id
    val isDark = isSystemInDarkTheme()

    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "option_scale"
    )

    val optionBorder = when {
        quizState.isAnswered && isTarget -> BorderStroke(4.dp, MintGreen)
        isSelected && quizState.isCorrect == false -> BorderStroke(4.dp, Color.Red)
        else -> null
    }

    val cardBg = when {
        quizState.isAnswered && isTarget -> if (isDark) QuizSuccessBgDark else QuizSuccessBg
        isSelected && quizState.isCorrect == false -> if (isDark) QuizTryAgainBgDark else QuizTryAgainBg
        else -> if (isDark) Color(0xFF222222) else MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            .height(135.dp)
            .clickable { onOptionSelected(option) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = optionBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF161616) else Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                if (option.useDrawable) {
                    Image(
                        painter = painterResource(id = option.imageRes),
                        contentDescription = option.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                } else {
                    Text(
                        text = option.emoji,
                        fontSize = 32.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = option.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuizActionButtons(
    quizState: QuizState,
    onNextQuestion: () -> Unit,
    onReplaySound: () -> Unit
) {
    if (quizState.isAnswered) {
        Button(
            onClick = onNextQuestion,
            colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Next Question ➡️",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Next Question",
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onReplaySound,
            colors = ButtonDefaults.buttonColors(containerColor = SunshineYellow),
            shape = CircleShape,
            modifier = Modifier.height(42.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Replay",
                tint = Color(0xFFE65100)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Replay Sound 🔊",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )
        }
    } else {
        Button(
            onClick = onReplaySound,
            colors = ButtonDefaults.buttonColors(containerColor = BrightCoral),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Replay",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Replay Sound 🔊",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
