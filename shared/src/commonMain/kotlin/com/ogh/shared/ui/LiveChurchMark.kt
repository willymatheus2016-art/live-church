package com.ogh.shared.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.ogh.shared.resources.Res
import com.ogh.shared.resources.live_church_mark
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun LiveChurchMark(modifier: Modifier, description: String? = "Live Church") {
    Image(
        painter = painterResource(Res.drawable.live_church_mark),
        contentDescription = description,
        modifier = modifier.clip(RoundedCornerShape(22)).background(Color.White),
    )
}
