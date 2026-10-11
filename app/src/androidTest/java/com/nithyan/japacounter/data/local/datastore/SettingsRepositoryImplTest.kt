package com.nithyan.japacounter.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.japacounter.domain.model.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryImplTest {

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SettingsRepositoryImpl
    private lateinit var testFile: File

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        testFile = File(context.filesDir, "test_settings.preferences_pb")
        
        dataStore = PreferenceDataStoreFactory.create(
            produceFile = { testFile }
        )
        repository = SettingsRepositoryImpl(dataStore)
    }

    @After
    fun teardown() {
        testFile.delete()
    }

    @Test
    fun defaultValuesAreCorrect() = runTest {
        val settings = repository.userSettings.first()

        assertTrue(settings.hapticEnabled)
        assertFalse(settings.soundEnabled)
        assertTrue(settings.malaCompletionSoundEnabled)
        assertEquals(108, settings.defaultMalaSize)
        assertEquals(10800, settings.dailyGoal)
        assertEquals(-1L, settings.selectedMantraId)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
    }

    @Test
    fun updateHapticEnabled_updatesValueCorrectly() = runTest {
        repository.updateHapticEnabled(false)
        val settings = repository.userSettings.first()
        assertFalse(settings.hapticEnabled)
    }

    @Test
    fun updateSoundEnabled_updatesValueCorrectly() = runTest {
        repository.updateSoundEnabled(true)
        val settings = repository.userSettings.first()
        assertTrue(settings.soundEnabled)
    }

    @Test
    fun updateMalaCompletionSoundEnabled_updatesValueCorrectly() = runTest {
        repository.updateMalaCompletionSoundEnabled(false)
        val settings = repository.userSettings.first()
        assertFalse(settings.malaCompletionSoundEnabled)
    }

    @Test
    fun updateDefaultMalaSize_updatesValueCorrectly() = runTest {
        repository.updateDefaultMalaSize(27)
        val settings = repository.userSettings.first()
        assertEquals(27, settings.defaultMalaSize)
    }

    @Test
    fun updateDailyGoal_updatesValueCorrectly() = runTest {
        repository.updateDailyGoal(1000)
        val settings = repository.userSettings.first()
        assertEquals(1000, settings.dailyGoal)
    }

    @Test
    fun updateSelectedMantraId_updatesValueCorrectly() = runTest {
        repository.updateSelectedMantraId(123L)
        val settings = repository.userSettings.first()
        assertEquals(123L, settings.selectedMantraId)
    }

    @Test
    fun updateThemeMode_updatesValueCorrectly() = runTest {
        repository.updateThemeMode(ThemeMode.DARK)
        val settings = repository.userSettings.first()
        assertEquals(ThemeMode.DARK, settings.themeMode)
    }
}
