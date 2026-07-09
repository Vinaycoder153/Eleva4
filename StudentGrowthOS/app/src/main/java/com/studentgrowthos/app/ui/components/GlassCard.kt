package com.studentgrowthos.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Frosted "glassmorphism" card: translucent surface + soft border + subtle gradient sheen.
 * Works on both light and dark themes because it blends toward the current surface color.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val surface = MaterialTheme.colorScheme.surface
    val alpha = if (isDark) 0.7f else 0.85f
    
    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(cornerRadius.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = cardModifier
            .background(
                brush = Brush.verticalGradient(
                    listOf(surface.copy(alpha = alpha), surface.copy(alpha = alpha * 0.7f))
                ),
                shape = RoundedCornerShape(cornerRadius.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    if (isDark) {
                        listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.4f), Color.White.copy(alpha = 0.1f))
                    }
                ),
                shape = RoundedCornerShape(cornerRadius.dp)
            )
            .padding(16.dp)
    ) {
        content()
    }
}
