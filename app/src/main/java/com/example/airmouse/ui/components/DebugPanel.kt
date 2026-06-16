package com.example.airmouse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.airmouse.ui.theme.BackgroundColor

@Composable
fun DebugPanel(accelerometerSamples : String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor, RoundedCornerShape(4.dp))
            .padding(16.dp)
    ) {
//        Text(text = "some text", color = Color.Gray)
//        Text(text = "some text", color = Color.Gray)
//        Text(text = "some text", color = Color.Gray)
        Text(
            text = accelerometerSamples,
            color = Color.Gray
        )
    }
}