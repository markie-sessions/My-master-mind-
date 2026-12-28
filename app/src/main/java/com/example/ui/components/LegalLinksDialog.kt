package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MastermindColors
import com.example.util.PrintAndShare
import com.example.ui.components.tr

enum class LegalDocType {
    PRIVACY,
    TERMS
}

fun openLegalUrlOrShowFallback(
    context: Context,
    docType: LegalDocType,
    onShowFallback: (LegalDocType) -> Unit
) {
    val resId = when (docType) {
        LegalDocType.PRIVACY -> R.string.privacy_policy_url
        LegalDocType.TERMS -> R.string.terms_of_service_url
    }
    val rawUrl = context.getString(resId).trim()
    val parsed = if (rawUrl.startsWith("https://", ignoreCase = true) || rawUrl.startsWith("http://", ignoreCase = true)) {
        runCatching { Uri.parse(rawUrl) }.getOrNull()
    } else {
        null
    }
    if (parsed != null) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, parsed))
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open browser for policy link.", Toast.LENGTH_SHORT).show()
            onShowFallback(docType)
        }
    } else {
        onShowFallback(docType)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalLinksRow(
    modifier: Modifier = Modifier,
    testTagPrefix: String = "legal"
) {
    val context = LocalContext.current
    var fallbackDoc by remember { mutableStateOf<LegalDocType?>(null) }
    val supportEmail = remember(context) { context.getString(R.string.support_email).trim() }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(
            onClick = {
                openLegalUrlOrShowFallback(context, LegalDocType.PRIVACY) { fallbackDoc = it }
            },
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, MastermindColors.Line),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("${testTagPrefix}_privacy_policy_btn")
        ) {
            Text(tr("Privacy Policy"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        OutlinedButton(
            onClick = {
                openLegalUrlOrShowFallback(context, LegalDocType.TERMS) { fallbackDoc = it }
            },
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, MastermindColors.Line),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("${testTagPrefix}_terms_btn")
        ) {
            Text(tr("Terms of Service"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }

        if (supportEmail.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$supportEmail")
                        putExtra(Intent.EXTRA_SUBJECT, "My Mastermind Support")
                    }
                    try {
                        context.startActivity(mailIntent)
                    } catch (_: Exception) {
                        PrintAndShare.copyToClipboard(
                            context,
                            "Support Email",
                            supportEmail,
                            "Support email copied: $supportEmail"
                        )
                    }
                },
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, MastermindColors.Line),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("${testTagPrefix}_support_btn")
            ) {
                Text(tr("✉️ Support"), color = MastermindColors.Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }

    val activeFallback = fallbackDoc
    if (activeFallback != null) {
        val isPrivacy = activeFallback == LegalDocType.PRIVACY
        AlertDialog(
            onDismissRequest = { fallbackDoc = null },
            containerColor = MastermindColors.Card,
            title = {
                Text(
                    text = if (isPrivacy) "Privacy & Data Summary" else "Terms & Planning Notice",
                    color = MastermindColors.Ink,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (isPrivacy) {
                        Text(
                            text = tr("My Mastermind stores your saved jobs, checklists, cut sheets, and local preferences on your device by default."),
                            color = MastermindColors.Ink,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("• Optional Cloud Sync (Google Sign-In / Firebase): Only when you sign in are your saved jobs and cut sheets stored in Firebase Firestore under your account. You can permanently delete your cloud account and synced data anytime via \"Delete Account & Cloud Data\" in the Cloud Sync panel.\n") +
                                "• Camera & Photos: Used only when you scan QR codes, capture job photos, or request AI receipt/pre-inspection reviews.\n" +
                                "• AI Features: Photos or prompts sent to AI tools are processed securely online through Firebase AI Logic.\n" +
                                "• Weather Lookups: City/ZIP queries are sent to Open-Meteo to fetch local jobsite forecasts.\n" +
                                "• Notifications: Used solely for cure-timer reminders you schedule locally.\n" +
                                "• Purchases: Subscriptions and lifetime unlocks are processed directly by Google Play Billing; the app never sees your card details.",
                            color = MastermindColors.Muted,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    } else {
                        Text(
                            text = tr("My Mastermind provides field planning calculators, reference notes, educational labs, and AI-assisted estimates for convenience only."),
                            color = MastermindColors.Ink,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr("• Verify Codes & Engineering: Always confirm structural spans, electrical loads, plumbing/mechanical sizing, permits, and safety procedures with licensed professionals and your local building authority (AHJ).\n") +
                                "• Subscriptions: Auto-renew through Google Play unless canceled at least 24 hours before renewal in Google Play → Subscriptions.\n" +
                                "• No Warranty: Material counts, costs, and AI photo reviews are estimates and should be field-verified before ordering or construction.",
                            color = MastermindColors.Muted,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                    if (supportEmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Contact: $supportEmail",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { fallbackDoc = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.Accent,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(tr("Close"), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
