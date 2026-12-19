package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.model.AvailabilityFilter
import com.example.model.CategoryFilter
import com.example.model.MoodTag
import com.example.model.PriceFilter
import com.example.model.ReactionFace
import com.example.model.SortOption
import com.example.ui.theme.HandwrittenNoteStyle
import com.example.ui.theme.StoreTheme

@Composable
fun FilterSortBar(
    sortOption: SortOption,
    priceFilter: PriceFilter,
    availabilityFilter: AvailabilityFilter,
    moodFilter: MoodTag,
    categoryFilter: CategoryFilter,
    visibleCount: Int,
    confusionPulse: Int,
    dropdownFlipRight: Boolean,
    onSelectSort: (SortOption) -> Unit,
    onSelectPrice: (PriceFilter) -> Unit,
    onSelectAvailability: (AvailabilityFilter) -> Unit,
    onSelectMood: (MoodTag) -> Unit,
    onSelectCategory: (CategoryFilter) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StoreTheme.colors
    val wobble = remember { Animatable(0f) }

    // Brief playful confused wobble whenever a filter or sort changes
    LaunchedEffect(confusionPulse) {
        if (confusionPulse > 0) {
            wobble.snapTo(-2.8f)
            wobble.animateTo(2.4f, spring(dampingRatio = 0.35f, stiffness = 500f))
            wobble.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 320f))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = wobble.value }
    ) {
        // Hard brutalist offset shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(start = 6.dp, top = 6.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.espresso)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.lavenderWash,
            border = BorderStroke(2.5.dp, colors.espresso),
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 6.dp, bottom = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONFUSED SORT & FILTERS",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.tomatoRed
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sortOption.helper,
                            style = HandwrittenNoteStyle,
                            color = colors.espresso
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReactionSticker(
                            face = if (confusionPulse > 0) ReactionFace.CONFUSED else ReactionFace.SIDE_EYE,
                            size = 40.dp,
                            modifier = Modifier.rotate(8f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.butterYellow,
                            border = BorderStroke(1.8.dp, colors.espresso)
                        ) {
                            Text(
                                text = "$visibleCount / 6",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.espresso,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Color-coded dropdown row with awkward alternating menu offsets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AbsurdDropdownChip(
                        title = "SORT BY",
                        value = sortOption.label,
                        accentColor = colors.mintTeal,
                        tiltDegrees = -1.2f,
                        menuOffset = DpOffset(if (dropdownFlipRight) 42.dp else (-18).dp, 8.dp),
                        options = SortOption.entries,
                        optionLabel = { it.label },
                        onSelect = onSelectSort,
                        testTag = "sort_dropdown",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    AbsurdDropdownChip(
                        title = "PRICE",
                        value = when (priceFilter) {
                            PriceFilter.ALL -> "Cheap-ish to Expensive"
                            PriceFilter.MILD_REGRET -> "Under ₹399"
                            PriceFilter.SERIOUS_COMMITMENT -> "₹399–₹599"
                            PriceFilter.FINANCIAL_DRAMA -> "Over ₹599"
                        },
                        accentColor = colors.butterYellow,
                        tiltDegrees = 1.4f,
                        menuOffset = DpOffset(if (dropdownFlipRight) (-24).dp else 36.dp, 12.dp),
                        options = PriceFilter.entries,
                        optionLabel = { it.label },
                        onSelect = onSelectPrice,
                        testTag = "price_filter_dropdown"
                    )

                    AbsurdDropdownChip(
                        title = "AVAILABILITY",
                        value = availabilityFilter.label,
                        accentColor = colors.peachyCoral,
                        tiltDegrees = -0.9f,
                        menuOffset = DpOffset(28.dp, 6.dp),
                        options = AvailabilityFilter.entries,
                        optionLabel = { it.label },
                        onSelect = onSelectAvailability,
                        testTag = "availability_filter_dropdown"
                    )

                    AbsurdDropdownChip(
                        title = "MOOD",
                        value = moodFilter.label,
                        accentColor = colors.lavender,
                        tiltDegrees = 1.2f,
                        menuOffset = DpOffset((-14).dp, 10.dp),
                        options = MoodTag.entries,
                        optionLabel = { it.label },
                        onSelect = onSelectMood,
                        testTag = "mood_filter_dropdown"
                    )

                    AbsurdDropdownChip(
                        title = "CATEGORY",
                        value = categoryFilter.label,
                        accentColor = colors.pistachio,
                        tiltDegrees = -1.3f,
                        menuOffset = DpOffset(20.dp, 10.dp),
                        options = CategoryFilter.entries,
                        optionLabel = { it.label },
                        onSelect = onSelectCategory,
                        testTag = "category_filter_dropdown"
                    )

                    if (priceFilter != PriceFilter.ALL ||
                        availabilityFilter != AvailabilityFilter.PROBABLY ||
                        moodFilter != MoodTag.ALL ||
                        categoryFilter != CategoryFilter.ALL
                    ) {
                        Surface(
                            onClick = onResetFilters,
                            shape = RoundedCornerShape(14.dp),
                            color = colors.skyBlue,
                            contentColor = colors.darkBrown,
                            border = BorderStroke(2.dp, colors.darkBrown),
                            modifier = Modifier
                                .height(54.dp)
                                .rotate(1.5f)
                                .testTag("reset_filters_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset filters",
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Undo chaos",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> AbsurdDropdownChip(
    title: String,
    value: String,
    accentColor: Color,
    tiltDegrees: Float,
    menuOffset: DpOffset,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    testTag: String,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val colors = StoreTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = accentColor,
            contentColor = colors.espresso,
            border = BorderStroke(2.dp, colors.espresso),
            shadowElevation = 2.dp,
            modifier = Modifier
                .height(54.dp)
                .rotate(if (expanded) -tiltDegrees * 1.8f else tiltDegrees)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.espresso.copy(alpha = 0.72f)
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = "Open $title menu",
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            offset = menuOffset,
            modifier = Modifier.background(colors.softPaper)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.espresso
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}
