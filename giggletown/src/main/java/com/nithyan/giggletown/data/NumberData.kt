package com.nithyan.giggletown.data

import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color
import com.nithyan.giggletown.R

data class NumberChapter(
    val id: Int,
    val title: String,
    val rangeText: String,
    val startNum: Int,
    val endNum: Int,
    val iconEmoji: String,
    val cardColor: Color,
    @RawRes val animalSoundResId: Int? = null
)

data class NumberBalloon(
    val number: Int,
    val color: Color,
    val emoji: String,
    val isPopped: Boolean = false
)

object NumberRepository {
    val pastelColors = listOf(
        Color(0xFFFFB7B2), // Soft Pink
        Color(0xFFFFDAC1), // Peach
        Color(0xFFE2F0CB), // Soft Green
        Color(0xFFB5EAD7), // Mint
        Color(0xFFC7CEEA), // Periwinkle
        Color(0xFFFFEE93), // Sunny Yellow
        Color(0xFFD4F0F0), // Sky Blue
        Color(0xFFFFC6FF)  // Lavender
    )

    val countingEmojis = listOf(
        "🎈", "🌟", "🍎", "🧸", "🦆", "🍓", "🚗", "🌸", "⭐", "🎉",
        "🧁", "🍬", "🐥", "🐠", "🚀", "🐶", "🐱", "🍦", "🎁", "🦋"
    )

    val chapters = listOf(
        NumberChapter(1, "Counting Stars", "1 - 10", 1, 10, "🌟", Color(0xFFFFB7B2)),
        NumberChapter(2, "Little Ducks", "11 - 20", 11, 20, "🦆", Color(0xFFFFDAC1), animalSoundResId = R.raw.animal_duck),
        NumberChapter(3, "Bouncing Balls", "21 - 30", 21, 30, "⚽", Color(0xFFE2F0CB)),
        NumberChapter(4, "Sweet Treats", "31 - 40", 31, 40, "🍦", Color(0xFFB5EAD7)),
        NumberChapter(5, "Teddy Friends", "41 - 50", 41, 50, "🧸", Color(0xFFC7CEEA)),
        NumberChapter(6, "Bright Sunshine", "51 - 60", 51, 60, "☀️", Color(0xFFFFEE93)),
        NumberChapter(7, "Floating Clouds", "61 - 70", 61, 70, "☁️", Color(0xFFD4F0F0)),
        NumberChapter(8, "Magic Flowers", "71 - 80", 71, 80, "🌸", Color(0xFFFFC6FF)),
        NumberChapter(9, "Happy Puppies", "81 - 90", 81, 90, "🐶", Color(0xFFFFDAC1), animalSoundResId = R.raw.animal_dog),
        NumberChapter(10, "Big 100 Train!", "91 - 100", 91, 100, "🚂", Color(0xFFB5EAD7))
    )

    fun getBalloonsForRange(startNum: Int, endNum: Int): List<NumberBalloon> {
        return (startNum..endNum).map { num ->
            val colorIndex = (num - 1) % pastelColors.size
            val emojiIndex = (num - 1) % countingEmojis.size
            NumberBalloon(
                number = num,
                color = pastelColors[colorIndex],
                emoji = countingEmojis[emojiIndex]
            )
        }
    }

    val trainCarriageMilestones = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100)
}