package com.dualspace.app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.presentation.ui.theme.StatusActive
import com.dualspace.app.presentation.ui.theme.StatusAttention
import com.dualspace.app.presentation.ui.theme.StatusStopped

/**
 * Status Badge composable matching design spec
 * Pill shape with uppercase text, color-coded by runtime state
 */
@Composable
fun StatusBadge(
    status: RuntimeState,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, text) = when (status) {
        RuntimeState.RUNNING -> StatusActive to "RUNNING"
        RuntimeState.STOPPED -> StatusStopped to "STOPPED"
        RuntimeState.CORRUPTED -> StatusAttention to "CORRUPTED"
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = "Status: $text" }
    ) {
        Text(
            text = text.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

/**
 * Status Badge with custom text
 */
@Composable
fun StatusBadge(
    text: String,
    status: RuntimeState,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (status) {
        RuntimeState.RUNNING -> StatusActive
        RuntimeState.STOPPED -> StatusStopped
        RuntimeState.CORRUPTED -> StatusAttention
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = "Status: ${text.uppercase()}" }
    ) {
        Text(
            text = text.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}
