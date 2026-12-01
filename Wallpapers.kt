package com.aurora.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class Wallpaper(
    val name: String,
    val top: Color,
    val bottom: Color,
    val glowA: Color,
    val glowB: Color,
) {
    constructor(name: String, top: Long, bottom: Long, glowA: Long, glowB: Long) :
        this(name, Color(top), Color(bottom), Color(glowA), Color(glowB))
}

object Wallpapers {
    val all: List<Wallpaper> = listOf(
        Wallpaper("Аврора", 0xFF05070DL, 0xFF0B1220L, 0x6612C2A5L, 0x667B4DFFL),
        Wallpaper("Північ", 0xFF03040AL, 0xFF0A0F24L, 0x663A5BFFL, 0x4400B3FFL),
        Wallpaper("Жар", 0xFF0D0507L, 0xFF1A0A0CL, 0x66FF5A36L, 0x55FFB020L),
        Wallpaper("Океан", 0xFF020A10L, 0xFF06202BL, 0x6600D1D1L, 0x550077FFL),
        Wallpaper("Ліс", 0xFF040A06L, 0xFF0A1A10L, 0x6636D17AL, 0x44A8E063L),
        Wallpaper("Графіт", 0xFF050505L, 0xFF121214L, 0x33FFFFFFL, 0x22A0A0B0L),
    )
}

@Composable
fun WallpaperBackground(wallpaper: Wallpaper, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(Brush.verticalGradient(listOf(wallpaper.top, wallpaper.bottom)))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(wallpaper.glowA, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.1f),
                        radius = size.width * 0.6f,
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(wallpaper.glowB, Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.9f),
                        radius = size.width * 0.5f,
                    )
                )
            }
    )
}
