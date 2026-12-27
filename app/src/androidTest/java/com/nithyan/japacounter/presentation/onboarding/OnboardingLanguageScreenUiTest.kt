package com.nithyan.japacounter.presentation.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.japacounter.domain.model.AppLanguage
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Rule
import org.junit.Test

@Composable
fun LanguageCardItem(
    language: AppLanguage,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(85.dp)
            .clickable { onSelect() },
        colors = if (isSelected)
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        else
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = language.nativeName,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = language.displayName,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

class OnboardingLanguageScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun languageCardItem_displaysNativeAndDisplayName() {
        val language = AppLanguage.TELUGU

        composeTestRule.setContent {
            JapaCounterTheme {
                LanguageCardItem(
                    language = language,
                    isSelected = false,
                    onSelect = {}
                )
            }
        }

        // Verify Telugu native name and display name are rendered
        composeTestRule.onNodeWithText(language.nativeName).assertIsDisplayed()
        composeTestRule.onNodeWithText(language.displayName).assertIsDisplayed()
    }
}
