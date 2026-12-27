package com.nithyan.giggletown.data

import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color
import com.nithyan.giggletown.R

data class LetterItem(
    val uppercase: String,
    val lowercase: String,
    val word: String,
    val phonics: String,
    val emoji: String,
    val mamaCharacter: String,
    val babyCharacter: String,
    val color: Color,
    val sentence: String,
    @RawRes val animalSoundResId: Int? = null
)

object AbcRepository {
    val alphabetList = listOf(
        LetterItem("A", "a", "Apple", "Ah", "🍎", "Mama Bear 🐻", "Baby Bear 🧸", Color(0xFFFFB7B2), "A is for Apple, sweet and red!"),
        LetterItem("B", "b", "Butterfly", "Buh", "🦋", "Mama Bunny 🐰", "Baby Bunny 🐇", Color(0xFFFFDAC1), "B is for Butterfly, fluttering high!"),
        LetterItem("C", "c", "Cat", "Cuh", "🐱", "Mama Cat 🐱", "Baby Kitten 🐱", Color(0xFFE2F0CB), "C is for Cat, saying Meow!", animalSoundResId = R.raw.animal_cat),
        LetterItem("D", "d", "Duck", "Duh", "🦆", "Mama Duck 🦆", "Baby Duckling 🐥", Color(0xFFB5EAD7), "D is for Duck, quack quack quack!", animalSoundResId = R.raw.animal_duck),
        LetterItem("E", "e", "Elephant", "Eh", "🐘", "Mama Elephant 🐘", "Baby Elephant 🐘", Color(0xFFC7CEEA), "E is for Elephant with a big trunk!", animalSoundResId = R.raw.animal_elephant),
        LetterItem("F", "f", "Frog", "Fuh", "🐸", "Mama Frog 🐸", "Baby Tadpole 🐸", Color(0xFFA8E6CF), "F is for Frog, ribbit hop!", animalSoundResId = R.raw.animal_frog),
        LetterItem("G", "g", "Giraffe", "Guh", "🦒", "Mama Giraffe 🦒", "Baby Giraffe 🦒", Color(0xFFFFF5BA), "G is for Giraffe, tall and grand!"),
        LetterItem("H", "h", "Hippo", "Huh", "🦛", "Mama Hippo 🦛", "Baby Hippo 🦛", Color(0xFFE8D7F0), "H is for Hippo, splashing water!", animalSoundResId = R.raw.animal_hippo),
        LetterItem("I", "i", "Ice Cream", "Eye", "🍦", "Mama Penguin 🐧", "Baby Penguin 🐧", Color(0xFFFFD3B6), "I is for Ice Cream, yummy treat!"),
        LetterItem("J", "j", "Jellyfish", "Juh", "🪼", "Mama Whale 🐳", "Baby Whale 🐋", Color(0xFFD4F0F0), "J is for Jellyfish, floating around!"),
        LetterItem("K", "k", "Kangaroo", "Kuh", "🦘", "Mama Kangaroo 🦘", "Baby Joey 🦘", Color(0xFFFFC6FF), "K is for Kangaroo, jump and bound!"),
        LetterItem("L", "l", "Lion", "Luh", "🦁", "Mama Lion 🦁", "Baby Cub 🦁", Color(0xFFFFEE93), "L is for Lion, king of the jungle!", animalSoundResId = R.raw.animal_lion),
        LetterItem("M", "m", "Monkey", "Muh", "🐒", "Mama Monkey 🐒", "Baby Monkey 🐒", Color(0xFFB5EAD7), "M is for Monkey, swinging high!", animalSoundResId = R.raw.animal_monkey),
        LetterItem("N", "n", "Nest", "Nuh", "🪺", "Mama Bird 🐦", "Baby Birdie 🐣", Color(0xFFFFDAC1), "N is for Nest with cozy eggs!"),
        LetterItem("O", "o", "Owl", "Ah", "🦉", "Mama Owl 🦉", "Baby Owlet 🦉", Color(0xFFE2F0CB), "O is for Owl, wise and sweet!", animalSoundResId = R.raw.animal_owl),
        LetterItem("P", "p", "Panda", "Puh", "🐼", "Mama Panda 🐼", "Baby Panda 🐼", Color(0xFFC7CEEA), "P is for Panda, munching bamboo!"),
        LetterItem("Q", "q", "Queen Bee", "Kwuh", "🐝", "Mama Bee 🐝", "Baby Bee 🐝", Color(0xFFFFF5BA), "Q is for Queen Bee, buzzing by!", animalSoundResId = R.raw.animal_bee),
        LetterItem("R", "r", "Rainbow", "Erh", "🌈", "Mama Unicorn 🦄", "Baby Unicorn 🦄", Color(0xFFFFB7B2), "R is for Rainbow, bright in the sky!"),
        LetterItem("S", "s", "Sun", "Suh", "☀️", "Mama Sunflower 🌻", "Baby Sprout  🌱", Color(0xFFFFEE93), "S is for Sun, shining warm!"),
        LetterItem("T", "t", "Turtle", "Tuh", "🐢", "Mama Turtle 🐢", "Baby Turtle 🐢", Color(0xFFA8E6CF), "T is for Turtle, slow and happy!"),
        LetterItem("U", "u", "Umbrella", "Uh", "☂️", "Mama Cloud ☁️", "Baby Raindrop 💧", Color(0xFFD4F0F0), "U is for Umbrella, keeping dry!"),
        LetterItem("V", "v", "Violin", "Vuh", "🎻", "Mama Mouse 🐭", "Baby Mouse 🐭", Color(0xFFE8D7F0), "V is for Violin, musical tune!"),
        LetterItem("W", "w", "Watermelon", "Wuh", "🍉", "Mama Pig 🐖", "Baby Piglet 🐖", Color(0xFFFFDAC1), "W is for Watermelon, juicy sweet!"),
        LetterItem("X", "x", "Xylophone", "Ks", "🪗", "Mama Fox 🦊", "Baby Fox 🦊", Color(0xFFFFC6FF), "X is for Xylophone, ding dong ding!"),
        LetterItem("Y", "y", "Yo-Yo", "Yuh", "🪀", "Mama Yak 🦬", "Baby Yak 🦬", Color(0xFFE2F0CB), "Y is for Yo-Yo, up and down!"),
        LetterItem("Z", "z", "Zebra", "Zuh", "🦓", "Mama Zebra 🦓", "Baby Zebra 🦓", Color(0xFFB5EAD7), "Z is for Zebra with cool stripes!", animalSoundResId = R.raw.animal_zebra)
    )
}