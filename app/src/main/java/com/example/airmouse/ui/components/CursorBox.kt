package com.example.airmouse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.airmouse.ui.theme.BackgroundColor
import com.example.airmouse.ui.theme.PrimaryColor

@Composable
fun CursorBox(cursorX: Float, cursorY: Float) {
    Box(
        modifier = Modifier
            .size(280.dp)
            .background(BackgroundColor, RoundedCornerShape(4.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = 30f
            val height = 30f

            val x = cursorX.coerceIn(0f, size.width - width)
            val y = cursorY.coerceIn(0f, size.height - height)

            drawRect(
                color = PrimaryColor,
                topLeft = Offset(x , y),
                size = Size(width, height)
            )
        }
    }
}