package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.IslamicEightPointStar
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                }
                Text("عن تطبيق تدبر", fontFamily = AmiriFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(EmeraldMid, EmeraldDeep, EmeraldDarkBg)))
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IslamicEightPointStar(size = 64.dp, color = GoldBright, filled = true)
                    Text("تدبر", fontFamily = AmiriFontFamily, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                    Text("الإصدار ١.٠ • خالٍ من الإعلانات والتتبع", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDDE7E1))
                    OrnamentalDivider(color = GoldBright.copy(alpha = 0.6f))
                    Text("تطوير وإعداد", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                    Text(
                        text = "حسام عباس",
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("رسالة التطبيق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "صُمّم تطبيق «تدبر» ليكون رفيقًا سهلًا وسريعًا ومجانيًا لكل مسلم لقراءة القرآن الكريم وتدبره، والمحافظة على الأذكار، ومواقيت الصلاة، والقبلة، والسنن النبوية دون إعلانات أو تسجيل دخول.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 26.sp
                    )
                    OrnamentalDivider()
                    Text("المصادر المعتمدة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "• القرآن الكريم بالرسم العثماني — api.alquran.cloud\n" +
                            "• التفسير الميسر وتفسير ابن كثير والسراج في غريب القرآن\n" +
                            "• الأربعون النووية ورياض الصالحين من مصادر الحديث الموثقة\n" +
                            "• التلاوات الصوتية — شبكة الإسلامية الصوتية (cdn.islamic.network)\n" +
                            "• مواقيت الصلاة واتجاه القبلة — حسابات فلكية دقيقة دون إنترنت",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
