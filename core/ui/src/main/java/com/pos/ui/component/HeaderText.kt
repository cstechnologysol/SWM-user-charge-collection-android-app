package com.pos.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pos.ui.theme.PosPrimary


@Composable
fun HeaderText(modifier: Modifier,text: String) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .background(PosPrimary)
            .padding(vertical = 8.dp),
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        textAlign = TextAlign.Center
    )
}