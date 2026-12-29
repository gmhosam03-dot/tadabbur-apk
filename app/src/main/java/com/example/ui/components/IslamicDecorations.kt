package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.domain.ArabicNormalizer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldPrimary
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMedallionFill
import com.example.ui.theme.GoldMedallionStroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicEightPointStar(
    size: Dp,
    color: Color = GoldPrimary,
    filled: Boolean = false,
    strokeWidth: Float = 2.4f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension / 2f - strokeWidth
        val innerR = outerR * 0.72f
        val points = 16
        val path = Path()
        for (i in 0 until points) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = (i * 2.0 * PI / points) - PI / 2.0
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path = path, color = color.copy(alpha = 0.16f))
        }
        drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
    }
}

@Composable
fun AyahNumberBadge(
    number: Int,
    accentColor: Color = GoldPrimary,
    textColor: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        IslamicEightPointStar(size = size, color = accentColor, filled = true, strokeWidth = 2.2f)
        Text(
            text = ArabicNormalizer.toArabicDigits(number),
            fontFamily = AmiriFontFamily,
            fontSize = if (number >= 100) 11.sp else 13.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun OrnamentalDivider(
    color: Color = GoldPrimary.copy(alpha = 0.55f),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.45f))
        )
        IslamicEightPointStar(
            size = 18.dp,
            color = color,
            filled = true,
            strokeWidth = 2f,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.45f))
        )
    }
}

@Composable
fun SubtleIslamicBackground(
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    if (!darkTheme) {
        val context = LocalContext.current
        val bgRequest = remember(context) {
            ImageRequest.Builder(context)
                .data(R.drawable.img_islamic_pattern_bg)
                .size(720, 1280)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_islamic_pattern_bg)
        } else null
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.5f,
            modifier = modifier
        )
    } else {
        // Subtle geometric lattice lines on dark emerald background #071F18
        Canvas(modifier = modifier) {
            val step = 64.dp.toPx()
            val lineColor = GoldPrimary.copy(alpha = 0.045f)
            var x = 0f
            while (x < size.width + step) {
                var y = 0f
                while (y < size.height + step) {
                    drawCircle(
                        color = lineColor,
                        radius = step * 0.34f,
                        center = Offset(x, y),
                        style = Stroke(width = 1f)
                    )
                    y += step
                }
                x += step
            }
        }
    }
}

@Composable
fun SurahArchHeader(
    surahName: String,
    revelationType: String,
    ayahCount: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
    ) {
        val context = LocalContext.current
        val bannerRequest = remember(context) {
            ImageRequest.Builder(context)
                .data(R.drawable.img_emerald_arch_banner)
                .size(720, 260)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_emerald_arch_banner)
        } else null
        AsyncImage(
            model = bannerRequest,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Color(0x66071F18)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary)
                )
                androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = surahName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFBF6E9)
                    )
                    Text(
                        text = "$revelationType • ${ArabicNormalizer.toArabicDigits(ayahCount)} آية",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFEBD694)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary)
                )
            }
        }
    }
}

/**
 * Draws classical illuminated gold L-shaped corner brackets with tiny diamond finials
 * inside a card or hero frame. Uses DrawScope dimensions so it scales fluidly.
 */
@Composable
fun OrnateGoldCornerOverlay(
    color: Color = GoldBright.copy(alpha = 0.78f),
    inset: Dp = 7.dp,
    armLength: Dp = 18.dp,
    strokeWidth: Dp = 1.4.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val pad = inset.toPx()
        val arm = armLength.toPx()
        val sw = strokeWidth.toPx()
        val dotR = sw * 1.4f
        val w = size.width
        val h = size.height

        fun drawCorner(cx: Float, cy: Float, dx: Float, dy: Float) {
            drawLine(
                color = color,
                start = Offset(cx, cy),
                end = Offset(cx + dx * arm, cy),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx, cy),
                end = Offset(cx, cy + dy * arm),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            // Inner accent diamond/dot at the corner elbow
            drawCircle(
                color = color,
                radius = dotR,
                center = Offset(cx + dx * (sw * 2.2f), cy + dy * (sw * 2.2f))
            )
        }

        drawCorner(pad, pad, 1f, 1f)
        drawCorner(w - pad, pad, -1f, 1f)
        drawCorner(pad, h - pad, 1f, -1f)
        drawCorner(w - pad, h - pad, -1f, -1f)
    }
}

/**
 * Rounded jewel-toned gold icon medallion used across the ornate dark emerald home screen.
 */
@Composable
fun GoldIconMedallion(
    icon: ImageVector,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(GoldMedallionFill)
            .border(1.dp, GoldMedallionStroke, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GoldBright,
            modifier = Modifier.size(iconSize)
        )
    }
}

