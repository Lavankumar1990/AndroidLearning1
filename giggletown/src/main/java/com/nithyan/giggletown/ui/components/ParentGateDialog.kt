package com.nithyan.giggletown.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.ui.theme.DarkNavyText
import kotlinx.coroutines.delay

/**
 * Parent Gate requiring holding a button for 3 seconds OR solving a simple math equation.
 * Fail-safe state handling for opening/closing dialogs.
 */
@Composable
fun ParentGateDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit,
    audioEngine: AudioEngine? = null
) {
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }

    // Math equation challenge option
    val num1 by remember { mutableIntStateOf((3..6).random()) }
    val num2 by remember { mutableIntStateOf((2..4).random()) }
    val correctAnswer = num1 + num2
    val options = remember(correctAnswer) {
        listOf(correctAnswer - 1, correctAnswer, correctAnswer + 2).shuffled()
    }

    LaunchedEffect(isHolding) {
        if (isHolding) {
            val startTime = System.currentTimeMillis()
            val duration = 3000L
            while (isHolding && holdProgress < 1.0f) {
                val elapsed = System.currentTimeMillis() - startTime
                holdProgress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                if (holdProgress >= 1.0f) {
                    isHolding = false
                    audioEngine?.playSoundEffect("success")
                    audioEngine?.speak("Parent Zone Unlocked!")
                    onSuccess()
                    break
                }
                delay(30)
            }
        } else {
            holdProgress = 0f
        }
    }

    val animatedProgress by animateFloatAsState(targetValue = holdProgress, label = "GateProgress")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFFFF8E1),
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, Color(0xFFFFD54F), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔒 Grown-Ups Gate",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkNavyText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Hold for 3 seconds OR answer below to enter Parent Zone:",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 3-Second Hold Circle Button
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD54F))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isHolding = true
                                    audioEngine?.playSoundEffect("button_tap")
                                    tryAwaitRelease()
                                    isHolding = false
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(110.dp),
                        color = Color(0xFFFF8F00),
                        strokeWidth = 8.dp,
                        trackColor = Color.White.copy(alpha = 0.5f)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "⭐", fontSize = 28.sp)
                        Text(
                            text = if (isHolding) "${(3 - (animatedProgress * 3)).toInt() + 1}s..." else "HOLD 3s",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkNavyText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "— OR Solve Equation —",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "What is $num1 + $num2 ?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    options.forEach { option ->
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF81C784))
                                .border(2.dp, Color.White, CircleShape)
                                .pointerInput(option) {
                                    detectTapGestures {
                                        if (option == correctAnswer) {
                                            audioEngine?.playSoundEffect("success")
                                            audioEngine?.speak("Correct!")
                                            onSuccess()
                                        } else {
                                            audioEngine?.playSoundEffect("button_tap")
                                            audioEngine?.speak("Try again!")
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$option",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onDismiss) {
                    Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                }
            }
        }
    }
}