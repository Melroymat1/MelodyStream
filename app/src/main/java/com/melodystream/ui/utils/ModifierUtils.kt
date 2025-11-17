package com.melodystream.ui.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable

@Composable
fun Modifier.placeholder(): Modifier {
    return this.then(
        background(
            color = MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(4.dp)
        )
    )
}
