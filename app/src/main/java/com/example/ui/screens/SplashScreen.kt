package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.IslamicEightPointStar
import com.example.ui.components.OrnateGoldCornerOverlay
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.ChampagneMuted
import com.example.ui.theme.CreamGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldGlowFill
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalEmeraldDeep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.92f) }
    val ayahAlpha = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            onFinished()
        }
    }

    // Fast, calm parallel entrance strictly under 1 second (never blocks app loading)
    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            contentScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
            )
        }
        launch {
            delay(100L)
            ayahAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        delay(750L)
        finishOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_screen")
            .background(
                Brush.verticalGradient(
                    listOf(EmeraldMid, EmeraldDeep, RoyalEmeraldDeep)
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            ),
        contentAlignment = Alignment.Center
    ) {
        OrnateGoldCornerOverlay(
            color = GoldPrimary.copy(alpha = 0.42f),
            inset = 18.dp,
            armLength = 34.dp,
            strokeWidth = 1.6.dp,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 32.dp)
                .scale(contentScale.value)
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Simple calm gold logo emblem
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .background(GoldGlowFill, CircleShape)
                    .border(1.4.dp, GoldPrimary.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IslamicEightPointStar(
                    size = 92.dp,
                    color = GoldBright.copy(alpha = 0.85f),
                    filled = true,
                    strokeWidth = 2.2f
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = "شعار تدبر",
                    tint = GoldBright,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "تدبر",
                fontFamily = AmiriFontFamily,
                fontSize = 62.sp,
                fontWeight = FontWeight.Bold,
                color = GoldBright
            )

            Text(
                text = "خالٍ تمامًا من الإعلانات",
                fontFamily = CairoFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GoldPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.alpha(ayahAlpha.value)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OrnamentalDivider(
                        color = GoldHairline,
                        modifier = Modifier.widthIn(max = 200.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "﴿ كِتَٰبٌ أَنزَلْنَٰهُ إِلَيْكَ مُبَٰرَكٌۭ لِّيَدَّبَّرُوٓا۟ ءَايَٰتِهِۦ وَلِيَتَذَكَّرَ أُو۟لُوا۟ ٱلْأَلْبَٰبِ ﴾",
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                        color = CreamGoldText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "سورة ص • ٢٩",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = ChampagneMuted
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
                .alpha(ayahAlpha.value)
        ) {
            Text(
                text = "إعداد وتطوير: حسام عباس",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CreamGoldText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "اضغط للتخطي",
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = ChampagneMuted.copy(alpha = 0.65f)
            )
        }
    }
}
