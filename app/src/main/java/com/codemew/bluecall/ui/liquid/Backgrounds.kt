package com.codemew.bluecall.ui.liquid

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.remember
import androidx.compose.ui.FrameRateCategory
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.preferredFrameRate
import androidx.compose.ui.unit.dp
import com.codemew.bluecall.ui.theme.BackgroundKind
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * The background of the current style. Only LIQUID and AURORA move, and only
 * while [animate] is true; every other background is a single still drawing.
 */
@Composable
fun StyleBackground(
    kind: BackgroundKind,
    liquid: List<Color>,
    speed: Float,
    animate: Boolean,
    modifier: Modifier = Modifier,
    resolutionScale: Float = 1f,
) {
    when (kind) {
        BackgroundKind.LIQUID -> LiquidBackground(liquid, speed, animate, modifier, resolutionScale)
        BackgroundKind.AURORA -> AuroraBackground(liquid, rememberLiquidTime(speed, animate), animate, modifier)
        BackgroundKind.TONAL -> TonalBackground(modifier)
        BackgroundKind.SHAPES -> ShapesBackground(modifier)
        BackgroundKind.PAPER -> PaperBackground(modifier)
        BackgroundKind.MONO -> MonoBackground(modifier)
        BackgroundKind.NEON -> NeonBackground(liquid, modifier)
        BackgroundKind.BLACK -> Box(modifier.background(Color.Black))
    }
}

/** Soft blobs of the palette's colours drifting slowly: cheap radial gradients, no shader. */
@Composable
private fun AuroraBackground(colors: List<Color>, time: FloatState, animate: Boolean, modifier: Modifier) {
    val base = MaterialTheme.colorScheme.background
    val frameRate = if (animate) Modifier.preferredFrameRate(FrameRateCategory.Normal) else Modifier
    Canvas(modifier.then(frameRate)) {
        drawRect(base)
        val t = time.floatValue
        val r = max(size.width, size.height) * 0.62f
        colors.forEachIndexed { i, c ->
            val center = Offset(
                size.width * (0.5f + 0.38f * sin(t * (0.10f + i * 0.03f) + i * 1.7f)),
                size.height * (0.5f + 0.40f * cos(t * (0.08f + i * 0.025f) + i * 2.3f)),
            )
            drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.78f), c.copy(alpha = 0f)), center, r), r, center)
        }
    }
}

/** Minimal: the background colour easing into the surface colour, with a faint glow of the accent. */
@Composable
private fun TonalBackground(modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(c.surfaceContainerLow, c.background)))
        val r = size.width * 0.9f
        val center = Offset(size.width * 0.85f, 0f)
        drawCircle(Brush.radialGradient(listOf(c.primary.copy(alpha = 0.10f), Color.Transparent), center, r), r, center)
    }
}

/** Bold: big solid colour shapes in the palette's container colours. */
@Composable
private fun ShapesBackground(modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Canvas(modifier) {
        drawRect(c.background)
        val w = size.width
        val h = size.height
        drawCircle(c.primaryContainer, radius = w * 0.55f, center = Offset(w * 1.0f, h * 0.06f))
        drawCircle(c.tertiaryContainer, radius = w * 0.42f, center = Offset(-w * 0.08f, h * 0.62f))
        drawRoundRect(
            c.secondaryContainer,
            topLeft = Offset(w * 0.55f, h * 0.82f),
            size = Size(w * 0.7f, w * 0.7f),
            cornerRadius = CornerRadius(w * 0.18f),
        )
        drawCircle(c.primary.copy(alpha = 0.18f), radius = w * 0.09f, center = Offset(w * 0.22f, h * 0.18f))
    }
}

/** Paper: a warm tone with a fine, still grain. */
@Composable
private fun PaperBackground(modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val dark = c.background.red + c.background.green + c.background.blue < 1.5f
    val grain = remember(dark) { ShaderBrush(ImageShader(grainBitmap(dark), TileMode.Repeated, TileMode.Repeated)) }
    Canvas(modifier) {
        drawRect(c.background)
        drawRect(grain)
        // A soft light from the top, like a page under a lamp.
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.03f else 0.25f), Color.Transparent)))
    }
}

/** Mono: a quiet greyscale gradient. */
@Composable
private fun MonoBackground(modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Box(modifier.background(Brush.verticalGradient(listOf(c.surfaceContainerHigh, c.background, c.surfaceContainerLow))))
}

/** Neon: near-black, a dim haze of the palette's colours, and a faint grid. */
@Composable
private fun NeonBackground(colors: List<Color>, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Canvas(modifier) {
        drawRect(c.background)
        val spots = listOf(Offset(0.1f, 0.12f), Offset(0.95f, 0.45f), Offset(0.3f, 0.95f))
        spots.forEachIndexed { i, p ->
            val color = colors.getOrElse(i) { c.primary }
            val center = Offset(size.width * p.x, size.height * p.y)
            val r = max(size.width, size.height) * 0.45f
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent), center, r), r, center)
        }
        val step = 36.dp.toPx()
        val line = c.primary.copy(alpha = 0.06f)
        var x = 0f
        while (x < size.width) {
            drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
}

/** A small tile of random specks, repeated across the paper. */
private fun grainBitmap(dark: Boolean): ImageBitmap {
    val size = 96
    val random = Random(7)
    val pixels = IntArray(size * size) {
        val alpha = random.nextInt(0, if (dark) 10 else 14)
        val shade = if (dark) 0xFFFFFF else 0x3A2A10
        (alpha shl 24) or shade
    }
    return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
}
