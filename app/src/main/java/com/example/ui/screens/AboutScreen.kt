package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

private const val PRIVACY_POLICY_URL = "https://hosamabbas.github.io/tadabbur-apk/privacy-policy.html"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showPrivacySheet by remember { mutableStateOf(false) }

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
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(EmeraldDeep)
                            .border(1.2.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tadabbor_logo),
                            contentDescription = "أيقونة تطبيق تدبر",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(68.dp)
                        )
                    }
                    Text("تدبر", fontFamily = AmiriFontFamily, fontSize = 46.sp, fontWeight = FontWeight.Bold, color = GoldBright)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text("خالٍ تمامًا من الإعلانات والتتبع", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = GoldBright)
                    }
                    Text("الإصدار ١.٠", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDDE7E1))
                    OrnamentalDivider(color = GoldBright.copy(alpha = 0.6f))
                    Text("إعداد وتطوير", style = MaterialTheme.typography.labelLarge, color = GoldBright)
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
                        "صُمّم تطبيق «تدبر» ليكون رفيقًا سهلًا وسريعًا ومجانيًا لكل مسلم لقراءة القرآن الكريم وتدبره، والمحافظة على الأذكار، ومواقيت الصلاة، والقبلة، والسنن النبوية، وقصص الأنبياء دون إعلانات أو تسجيل دخول.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 26.sp
                    )
                    OrnamentalDivider()
                    Text("الخصوصية والأذونات", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "• الموقع الجغرافي (GPS): يُستخدم فقط على جهازك لحساب مواقيت الصلاة واتجاه القبلة بدقة، ولا يُرسل أو يُخزَّن على أي خادم.\n" +
                            "• الإشعارات والمنبهات الدقيقة: فقط لتشغيل الأذان وتذكير الصلاة على النبي ﷺ في موعدهما.\n" +
                            "• بدون أي إعلانات أو تحليلات أو جمع بيانات شخصية.\n" +
                            "• الملفات المحمّلة للاستماع والمشاهدة بدون نت تُحفظ داخل مساحة التطبيق الخاصة فقط.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showPrivacySheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = GoldBright),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("about_privacy_policy_button")
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("عرض سياسة الخصوصية الكاملة (بدون نت)", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
                            }
                        },
                        border = BorderStroke(1.dp, GoldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("about_privacy_web_button")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فتح رابط سياسة الخصوصية", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("المصادر المعتمدة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "• القرآن الكريم بالرسم العثماني والتفاسير الموثقة\n" +
                            "• الأربعون النووية ورياض الصالحين وقصص الأنبياء\n" +
                            "• التلاوات الصوتية — كل صوت بشري حقيقي (بدون صوت AI)\n" +
                            "• مواقيت الصلاة واتجاه القبلة — حسابات فلكية دقيقة دون إنترنت",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showPrivacySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPrivacySheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "سياسة الخصوصية — تطبيق تدبر",
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "إعداد وتطوير: حسام عباس • تواصل: gmhosam03@gmail.com",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "١. عدم جمع البيانات الشخصية:\n" +
                        "لا يتطلب تطبيق «تدبر» إنشاء حساب أو تسجيل دخول، ولا يجمع أو يبيع أو يشارك أي بيانات شخصية عن المستخدمين.\n\n" +
                        "٢. خلوّ التطبيق من الإعلانات:\n" +
                        "التطبيق خالٍ تمامًا من الإعلانات ومن أي شبكات إعلانية أو أدوات تتبّع.\n\n" +
                        "٣. استخدام الموقع الجغرافي (GPS):\n" +
                        "يُستخدم إذن الموقع الجغرافي داخل الجهاز فقط لحساب مواقيت الصلاة واتجاه القبلة بدقة، مع إمكانية اختيار المدينة يدويًا دون منح الإذن.\n\n" +
                        "٤. الإشعارات والمنبهات:\n" +
                        "تُستخدم فقط لتشغيل الأذان وتذكير الصلاة على النبي ﷺ في الأوقات التي يختارها المستخدم.\n\n" +
                        "٥. التحميل للاستخدام بدون إنترنت:\n" +
                        "تُحفظ السور والفيديوهات التي يختار المستخدم تحميلها داخل مساحة التطبيق الخاصة فقط ويمكن حذفها في أي وقت.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 25.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
