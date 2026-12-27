package com.nithyan.giggletown

import com.nithyan.giggletown.data.AbcRepository
import com.nithyan.giggletown.data.NumberRepository
import com.nithyan.giggletown.navigation.GiggleTownRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AbcAndNumberTest {

    @Test
    fun alphabetList_hasAll26Letters() {
        val alphabet = AbcRepository.alphabetList
        assertEquals(26, alphabet.size)
        assertEquals("A", alphabet.first().uppercase)
        assertEquals("a", alphabet.first().lowercase)
        assertEquals("Z", alphabet.last().uppercase)
        assertEquals("z", alphabet.last().lowercase)
    }

    @Test
    fun alphabetList_everyLetterHasValidWordAndEmoji() {
        AbcRepository.alphabetList.forEach { letter ->
            assertTrue("Uppercase should not be blank", letter.uppercase.isNotBlank())
            assertTrue("Lowercase should not be blank", letter.lowercase.isNotBlank())
            assertTrue("Word should not be blank for ${letter.uppercase}", letter.word.isNotBlank())
            assertTrue("Emoji should not be blank for ${letter.uppercase}", letter.emoji.isNotBlank())
            assertTrue("Sentence should not be blank for ${letter.uppercase}", letter.sentence.isNotBlank())
        }
    }

    @Test
    fun alphabetList_expectedAnimalsHaveRealSoundResources() {
        val expectedLetters = setOf("C", "D", "E", "F", "H", "L", "M", "O", "Q", "Z")
        val lettersWithSounds = AbcRepository.alphabetList
            .filter { it.animalSoundResId != null }
            .map { it.uppercase }
            .toSet()

        assertTrue("Expected all mapped animal letters to have sound resources", lettersWithSounds.containsAll(expectedLetters))
        assertEquals(expectedLetters, lettersWithSounds)
    }

    @Test
    fun numberChapters_animalChaptersHaveRealSoundResources() {
        val duckChapter = NumberRepository.chapters.first { it.id == 2 }
        val puppyChapter = NumberRepository.chapters.first { it.id == 9 }

        assertNotNull("Little Ducks chapter should have a duck sound", duckChapter.animalSoundResId)
        assertNotNull("Happy Puppies chapter should have a dog sound", puppyChapter.animalSoundResId)
    }

    @Test
    fun numberChapters_has10ChaptersCovering1To100() {
        val chapters = NumberRepository.chapters
        assertEquals(10, chapters.size)
        assertEquals(1, chapters.first().startNum)
        assertEquals(10, chapters.first().endNum)
        assertEquals(91, chapters.last().startNum)
        assertEquals(100, chapters.last().endNum)
    }

    @Test
    fun numberBalloons_generatesBalloonsCorrectly() {
        val balloons = NumberRepository.getBalloonsForRange(1, 20)
        assertEquals(20, balloons.size)
        assertEquals(1, balloons.first().number)
        assertEquals(20, balloons.last().number)
        assertNotNull(balloons.first().color)
        assertTrue(balloons.first().emoji.isNotEmpty())
    }

    @Test
    fun numberTrainCarriages_milestonesAreIncrementsOf10UpTo100() {
        val milestones = NumberRepository.trainCarriageMilestones
        assertEquals(10, milestones.size)
        assertEquals(10, milestones.first())
        assertEquals(100, milestones.last())
        assertEquals(listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100), milestones)
    }

    @Test
    fun giggleTownRoutes_formatCorrectly() {
        assertEquals("home", GiggleTownRoutes.HOME)
        assertEquals("abc_learning", GiggleTownRoutes.ABC_LEARNING)
        assertEquals("abc_tracing", GiggleTownRoutes.ABC_TRACING)
        assertEquals("abc_matching", GiggleTownRoutes.ABC_MATCHING)
        assertEquals("number_pop", GiggleTownRoutes.NUMBER_POP)
        assertEquals("parent_zone", GiggleTownRoutes.PARENT_ZONE)
        assertEquals("numbers_train/1", GiggleTownRoutes.numbersTrainRoute(1))
        assertEquals("numbers_train/10", GiggleTownRoutes.numbersTrainRoute(10))
    }
}