package com.example.airmouse.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ClickStatusBadge(clicked: Boolean) {
    Text(
        text = if (clicked) "CLICK" else "NO CLICK",
        color = Color.LightGray,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )
}