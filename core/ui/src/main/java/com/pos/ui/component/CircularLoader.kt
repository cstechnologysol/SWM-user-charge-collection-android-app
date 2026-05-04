package com.pos.ui.component

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview


@Preview(showSystemUi = true)
@Composable
fun CircularLoader(modifier: Modifier= Modifier) {
        CircularProgressIndicator(
            modifier = modifier,
            color = Color.Green
        )

}