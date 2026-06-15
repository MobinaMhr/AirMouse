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
            val width = 50f
            val height = 50f

            val coveredWidth = size.width - width
            val coveredHeight = size.height - height

            val offsetX = coveredWidth / 2
            val offsetY =  coveredHeight / 2

            val x = cursorX.coerceIn(-offsetX, offsetX) + offsetX
            val y = cursorY.coerceIn(-offsetY, offsetY) + offsetY

            drawRect(
                color = PrimaryColor,
                topLeft = Offset(x , y),
                size = Size(width, height)
            )
        }
    }
}