package com.taskmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taskmanager.ui.theme.PriorityHigh
import com.taskmanager.ui.theme.PriorityHighContainer
import com.taskmanager.ui.theme.PriorityLow
import com.taskmanager.ui.theme.PriorityLowContainer
import com.taskmanager.ui.theme.PriorityMedium
import com.taskmanager.ui.theme.PriorityMediumContainer

/**
 * Visual badge indicating task priority level with color coding.
 *
 * @param priority 0 = Low (green), 1 = Medium (amber), 2 = High (red)
 */
@Composable
fun PriorityBadge(
    priority: Int,
    modifier: Modifier = Modifier
) {
    val (label, contentColor, containerColor) = when (priority) {
        2 -> Triple("High", PriorityHigh, PriorityHighContainer)
        1 -> Triple("Medium", PriorityMedium, PriorityMediumContainer)
        else -> Triple("Low", PriorityLow, PriorityLowContainer)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

/**
 * Returns the color associated with a priority level.
 */
fun priorityColor(priority: Int): Color = when (priority) {
    2 -> PriorityHigh
    1 -> PriorityMedium
    else -> PriorityLow
}
