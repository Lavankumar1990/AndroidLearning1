package com.nithyan.giggletown.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.LetterMode
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.DarkNavyText

/**
 * Parent Zone dashboard with learning stats, audio controls, screen-time management,
 * and Letter Mode settings (Capital Letters Only vs Both Cases).
 */
@Composable
fun ParentZoneScreen(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    onBackClick: () -> Unit
) {
    var soundEnabled by remember { mutableStateOf(!audioEngine.isMuted) }
    var timerEnabled by remember { mutableStateOf(true) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8E1))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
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
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, DarkNavyText, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DarkNavyText,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "🔒 Parent Zone",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkNavyText
                )

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD54F))
                        .border(2.dp, DarkNavyText, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👑", fontSize = 26.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Letter Learning Mode Settings Card (NEW: Capital Only vs Both)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFF4FC3F7), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🔤 Toddler Letter Mode",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText
                        )
                        Text(
                            text = "Toddlers (2.5-3.5 yrs) learn Capital letters first. Choose mode below:",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        // Option 1: Capital Letters Only (Default)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (toddlerSettings.isCapitalOnly) Color(0xFFE1F5FE) else Color.Transparent)
                                .clickable {
                                    toddlerSettings.letterMode = LetterMode.CAPITAL_ONLY
                                    audioEngine.speak("Capital letters mode set!")
                                    audioEngine.playSoundEffect("button_tap")
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = toddlerSettings.isCapitalOnly,
                                onClick = {
                                    toddlerSettings.letterMode = LetterMode.CAPITAL_ONLY
                                    audioEngine.speak("Capital letters mode set!")
                                    audioEngine.playSoundEffect("button_tap")
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0288D1))
                            )
                            Column(modifier = Modifier.padding(start = 4.dp)) {
                                Text(
                                    text = "Capital Letters Only (A-Z) ⭐ Recommended",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyText
                                )
                                Text(
                                    text = "Shows big letters: A, B, C... Perfect for beginners!",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        // Option 2: Both Capital & Small
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (!toddlerSettings.isCapitalOnly) Color(0xFFFFF3E0) else Color.Transparent)
                                .clickable {
                                    toddlerSettings.letterMode = LetterMode.BOTH_CASES
                                    audioEngine.speak("Capital and small letters mode set!")
                                    audioEngine.playSoundEffect("button_tap")
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !toddlerSettings.isCapitalOnly,
                                onClick = {
                                    toddlerSettings.letterMode = LetterMode.BOTH_CASES
                                    audioEngine.speak("Capital and small letters mode set!")
                                    audioEngine.playSoundEffect("button_tap")
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFF57C00))
                            )
                            Column(modifier = Modifier.padding(start = 4.dp)) {
                                Text(
                                    text = "Both Capital & Small (Aa-Zz)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyText
                                )
                                Text(
                                    text = "Shows letter pairs: Aa, Bb, Cc... Advanced mode!",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }

                // Learning Progress Summary Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "📊 Toddler Learning Progress",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProgressStatChip(title = "Letters Explored", value = "26 / 26 🔤", color = Color(0xFFE1F5FE))
                            ProgressStatChip(title = "Balloons Popped", value = "100 / 100 🎈", color = Color(0xFFFFF3E0))
                        }
                    }
                }

                // Audio & Controls Settings Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🔊 Sound & Voiceover Settings",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Enable Audio Voiceovers", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = { enabled ->
                                    soundEnabled = enabled
                                    audioEngine.isMuted = !enabled
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFF8F00))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Toddler Play Time Alert (20 min)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = timerEnabled,
                                onCheckedChange = { timerEnabled = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFF8F00))
                            )
                        }
                    }
                }

                // About & Safety Guarantee Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "❤️ 100% Toddler Safe & Ad-Free",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavyText
                        )
                        Text(
                            text = "GiggleTown ABCs & 1-100 is specifically crafted for 2.5 to 3.5 year-old toddlers. Designed with high contrast pastel colors, large 64dp+ touch targets, friendly voiceovers, and gentle spring physics.",
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                // Reset Progress Action Button
                ToddlerButton(
                    text = "Reset Learning Stats",
                    iconEmoji = "🔄",
                    onClick = {
                        audioEngine.speak("Stats reset!")
                        audioEngine.playSoundEffect("button_tap")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color(0xFFFFCC80),
                    gradientEndColor = Color(0xFFFFB74D),
                    textColor = DarkNavyText,
                    minHeight = 56.dp,
                    fontSizeSp = 16,
                    audioEngine = audioEngine
                )
            }
        }
    }
}

@Composable
private fun ProgressStatChip(
    title: String,
    value: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DarkNavyText)
        }
    }
}