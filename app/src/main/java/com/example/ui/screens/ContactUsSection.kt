package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.WhatsAppGreen

/**
 * Pure URL/intent helper for the Settings "تواصل معنا" section.
 */
object ContactLinksHelper {
    const val FACEBOOK_URL = "https://www.facebook.com/HosamAbbas25"
    const val WHATSAPP_NUMBER = "201211265650"
    const val WHATSAPP_URL = "https://wa.me/$WHATSAPP_NUMBER"
    const val COMPLAINT_HEADER = "شكوى من تطبيق قرية الإسلام:"
    const val EMPTY_COMPLAINT_ERROR = "اكتب الشكوى الأول"

    fun formatComplaintMessage(rawComplaint: String): String? {
        val cleaned = rawComplaint.trim()
        if (cleaned.isEmpty()) return null
        return "$COMPLAINT_HEADER\n$cleaned"
    }

    fun buildComplaintWhatsAppUrl(rawComplaint: String): String? {
        val message = formatComplaintMessage(rawComplaint) ?: return null
        return "$WHATSAPP_URL?text=${Uri.encode(message)}"
    }

    fun openFacebook(context: Context): Boolean {
        val uri = Uri.parse(FACEBOOK_URL)
        val launched = launchViewIntent(context, uri, packageName = null)
        if (!launched) {
            Toast.makeText(context, "تعذر فتح صفحة فيسبوك على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
        return launched
    }

    fun openWhatsApp(context: Context, url: String = WHATSAPP_URL): Boolean {
        val uri = Uri.parse(url)
        val launched = launchViewIntent(context, uri, packageName = "com.whatsapp") ||
            launchViewIntent(context, uri, packageName = "com.whatsapp.w4b") ||
            launchViewIntent(context, uri, packageName = null)
        if (!launched) {
            Toast.makeText(context, "تعذر فتح واتساب، تأكد من تثبيته أو وجود متصفح", Toast.LENGTH_SHORT).show()
        }
        return launched
    }

    private fun launchViewIntent(context: Context, uri: Uri, packageName: String?): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            if (!packageName.isNullOrBlank()) setPackage(packageName)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun ContactUsCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var complaintText by rememberSaveable { mutableStateOf("") }
    var complaintError by rememberSaveable { mutableStateOf<String?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_contact_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = GoldPrimary
                )
                Text(
                    text = "تواصل معنا",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { ContactLinksHelper.openFacebook(context) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FacebookBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("settings_contact_facebook_button")
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_facebook),
                        contentDescription = "فيسبوك",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "فيسبوك",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { ContactLinksHelper.openWhatsApp(context) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("settings_contact_whatsapp_button")
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_whatsapp),
                        contentDescription = "واتساب",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "واتساب",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "الشكاوى والاقتراحات",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary
            )

            OutlinedTextField(
                value = complaintText,
                onValueChange = {
                    complaintText = it
                    if (complaintError != null && it.isNotBlank()) {
                        complaintError = null
                    }
                },
                placeholder = {
                    Text(
                        text = "اكتب شكوتك أو اقتراحك هنا...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                isError = complaintError != null,
                supportingText = complaintError?.let { err ->
                    {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = GoldPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_complaint_input")
            )

            Button(
                onClick = {
                    val waUrl = ContactLinksHelper.buildComplaintWhatsAppUrl(complaintText)
                    if (waUrl == null) {
                        complaintError = ContactLinksHelper.EMPTY_COMPLAINT_ERROR
                        Toast.makeText(
                            context,
                            ContactLinksHelper.EMPTY_COMPLAINT_ERROR,
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        complaintError = null
                        val opened = ContactLinksHelper.openWhatsApp(context, waUrl)
                        if (opened) {
                            Toast.makeText(
                                context,
                                "جاري فتح واتساب لإرسال الشكوى...",
                                Toast.LENGTH_SHORT
                            ).show()
                            complaintText = ""
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = EmeraldDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("settings_complaint_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "إرسال الشكوى",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "إرسال الشكوى",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
