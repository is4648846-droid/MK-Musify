package com.mkmusify.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DesignArtwork(seed: Int, modifier: Modifier = Modifier) {
    val design = LocalMusifyPalette.current.id
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = size.minDimension
        val variation = (seed and 7) / 7f
        when (design) {
            "vinyl" -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFFF1D6AC), Color(0xFFC88D62))))
                val center = Offset(w * .5f, h * .5f)
                val radius = unit * .45f
                drawCircle(Color(0xFF25201E), radius, center)
                for (i in 1..32) {
                    drawCircle(Color(0xFFBCA695).copy(alpha = .18f), radius * (.27f + i * .021f),
                        center, style = Stroke(width = unit * .002f))
                }
                drawCircle(Color(0xFFAA4F35), radius * .25f, center)
                drawCircle(Color(0xFFF1D6AC), radius * .045f, center)
            }
            "glass" -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF072D3E), Color(0xFF087F83), Color(0xFF69D5BF))))
                drawCircle(Color(0xFFB9FFF1).copy(alpha = .32f), unit * .21f,
                    Offset(w * (.69f + variation * .1f), h * .24f))
                for (i in 0..11) {
                    val y = h * (.35f + i * .055f)
                    val wave = Path().apply {
                        moveTo(-w * .1f, y)
                        cubicTo(w * .25f, y - h * .4f, w * .59f, y + h * .38f, w * 1.1f, y - h * .15f)
                    }
                    drawPath(wave, Color(0xFFB8FFF2).copy(alpha = .22f), style = Stroke(unit * .008f))
                }
            }
            else -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF160C35), Color(0xFF542276), Color(0xFF201044))))
                val center = Offset(w * (.55f + variation * .15f), h * .39f)
                drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFCB79), Color(0xFFFF4B9B))), unit * .24f, center)
                val horizon = h * .62f
                drawRect(Color(0xFF241043), Offset(0f, horizon), androidx.compose.ui.geometry.Size(w, h - horizon))
                for (i in -8..8) {
                    drawLine(Color(0xFFCB58F7).copy(alpha = .65f), Offset(w * .65f, horizon),
                        Offset(w * .65f + i * w * .15f, h), unit * .003f)
                }
                for (i in 1..7) {
                    val y = horizon + (h - horizon) * (i * i / 49f)
                    drawLine(Color(0xFFCB58F7).copy(alpha = .65f), Offset(0f, y), Offset(w, y), unit * .003f)
                }
            }
        }
    }
}

@Composable
fun DesignBanner(songCount: Int) {
    val palette = LocalMusifyPalette.current
    val shape = RoundedCornerShape(26.dp)
    when (palette.id) {
        "vinyl" -> Row(
            Modifier.fillMaxWidth().height(176.dp).clip(shape).background(Color(0xFFF0D8B5)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("THE RECORD ROOM", color = Color(0xFF82442F), fontSize = 10.sp, letterSpacing = 2.sp)
                Text("Velvet\nVinyl", color = Color(0xFF35241D), fontFamily = FontFamily.Serif,
                    fontSize = 30.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                Text("$songCount songs", color = Color(0xFF73513D), fontSize = 12.sp)
            }
            DesignArtwork(0, Modifier.size(122.dp).clip(CircleShape))
        }
        "glass" -> Box(Modifier.fillMaxWidth().height(176.dp).clip(shape)) {
            DesignArtwork(2, Modifier.matchParentSize())
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Color(0xFF063441).copy(alpha = .68f)).padding(16.dp)) {
                Column {
                    Text("AQUA GLASS", color = Color(0xFFACFFEE), fontSize = 10.sp, letterSpacing = 2.sp)
                    Text("Your soundscape", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("$songCount songs on device", color = Color(0xFFCDF4EC), fontSize = 12.sp)
                }
            }
        }
        else -> Box(Modifier.fillMaxWidth().height(190.dp).clip(shape)) {
            DesignArtwork(1, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                listOf(Color(0xFF160C35).copy(alpha = .85f), Color.Transparent))))
            Column(Modifier.align(Alignment.CenterStart).padding(20.dp)) {
                Text("NEON PULSE", color = Color(0xFFFFA6E1), fontSize = 11.sp, letterSpacing = 2.sp)
                Text("Night\nMix", color = Color.White, fontSize = 36.sp, lineHeight = 38.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("$songCount songs", color = Color(0xFFE2C7F7), fontSize = 12.sp)
            }
        }
    }
}
