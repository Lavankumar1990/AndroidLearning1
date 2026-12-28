package com.nithyan.animalsounds.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nithyan.animalsounds.data.SoundCategory
import com.nithyan.animalsounds.ui.theme.BirdsCategoryColor
import com.nithyan.animalsounds.ui.theme.BugsCategoryColor
import com.nithyan.animalsounds.ui.theme.FarmCategoryColor
import com.nithyan.animalsounds.ui.theme.InstrumentsCategoryColor
import com.nithyan.animalsounds.ui.theme.MoreCategoryColor
import com.nithyan.animalsounds.ui.theme.NatureCategoryColor
import com.nithyan.animalsounds.ui.theme.OceanCategoryColor
import com.nithyan.animalsounds.ui.theme.VehiclesCategoryColor
import com.nithyan.animalsounds.ui.theme.WildCategoryColor

/**
 * Category filter chips/tabs with a bright, rounded aesthetic.
 * Supports horizontal (portrait) and vertical (landscape) layouts.
 */
@Composable
fun CategoryChips(
    selectedCategory: SoundCategory,
    onCategorySelected: (SoundCategory) -> Unit,
    modifier: Modifier = Modifier,
    isVertical: Boolean = false
) {
    val inactiveBg = MaterialTheme.colorScheme.surfaceVariant
    val inactiveTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    if (isVertical) {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            items(SoundCategory.entries) { category ->
                CategoryChipItem(
                    category = category,
                    isSelected = category == selectedCategory,
                    inactiveBg = inactiveBg,
                    inactiveTextColor = inactiveTextColor,
                    onCategorySelected = onCategorySelected
                )
            }
        }
    } else {
        LazyRow(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(SoundCategory.entries) { category ->
                CategoryChipItem(
                    category = category,
                    isSelected = category == selectedCategory,
                    inactiveBg = inactiveBg,
                    inactiveTextColor = inactiveTextColor,
                    onCategorySelected = onCategorySelected
                )
            }
        }
    }
}

@Composable
private fun CategoryChipItem(
    category: SoundCategory,
    isSelected: Boolean,
    inactiveBg: Color,
    inactiveTextColor: Color,
    onCategorySelected: (SoundCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val targetScale = if (isSelected) 1.08f else 1.0f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "category_scale"
    )

    val activeColor = when (category) {
        SoundCategory.FARM -> FarmCategoryColor
        SoundCategory.WILD -> WildCategoryColor
        SoundCategory.OCEAN -> OceanCategoryColor
        SoundCategory.BIRDS -> BirdsCategoryColor
        SoundCategory.BUGS -> BugsCategoryColor
        SoundCategory.NATURE -> NatureCategoryColor
        SoundCategory.INSTRUMENTS -> InstrumentsCategoryColor
        SoundCategory.VEHICLES -> VehiclesCategoryColor
        SoundCategory.MORE -> MoreCategoryColor
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveBg,
        label = "category_bg"
    )

    val textColor = if (isSelected) Color.White else inactiveTextColor

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
            .background(backgroundColor)
            .clickable { onCategorySelected(category) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = category.emoji,
                fontSize = 22.sp
            )
            Text(
                text = category.displayName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
