package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CompanyProfile
import com.example.model.ProOfferPlan
import com.example.ui.theme.MastermindColors
import com.example.ui.components.tr

data class ProAppAccess(
    val isProUnlocked: Boolean = false,
    val planLabel: String = "",
    val companyProfile: CompanyProfile = CompanyProfile(),
    val onRequirePro: () -> Unit = {}
)

val LocalProAccess = compositionLocalOf { ProAppAccess() }

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun ProUpgradeDialog(
    isProUnlocked: Boolean,
    planLabel: String,
    plans: List<ProOfferPlan>,
    billingReady: Boolean,
    statusMessage: String?,
    onSelectPlan: (Activity?, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(18.dp),
            color = MastermindColors.Card,
            border = BorderStroke(1.5.dp, MastermindColors.Accent)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isProUnlocked) "⭐ MY MASTERMIND PRO ACTIVE" else "⭐ UPGRADE TO MASTERMIND PRO",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isProUnlocked) {
                                "Active license: ${planLabel.ifBlank { "Pro" }} — calculators & saved jobs work offline; AI, weather, cloud sync, billing & speech depend on network or device support."
                            } else {
                                "All 64 trade & school tools, Digital Level & Crew QR Scan stay free forever. Pro unlocks the complete contractor kit:"
                            },
                            color = MastermindColors.Muted,
                            fontSize = 13.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("pro_dialog_close"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("Close ✕"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProBenefitRow(
                            icon = "🔊",
                            title = "Hands-Free \"Read Next Cut\" Voice Mode",
                            desc = "At the miter saw with gloves or safety gear on? Hear each cut length, fraction & miter angle read aloud automatically as you check off pieces."
                        )
                        ProBenefitRow(
                            icon = "📏",
                            title = "Stock-Length Cut Optimizer",
                            desc = "Packs cuts into 8', 10', 12' & 16' lumber with blade kerf and waste %, then pushes the shopping plan right to Crew QR."
                        )
                        ProBenefitRow(
                            icon = "🏢",
                            title = "Client Quote, Change Order & Photo Proof PDFs + Letterhead",
                            desc = "Export polished Proposals, Change Orders, Inspection Sign-Offs, Pre-Cover Photo Proofs & Blueprint Studio PDFs stamped with your company name, phone & license #."
                        )
                        ProBenefitRow(
                            icon = "🔍",
                            title = "Pinch-to-Zoom & Pan Blueprint Inspector",
                            desc = "Open any House, Pole Building, or Landscaping drawing fullscreen and pinch from 1× to 6× to inspect tight framing details."
                        )
                        ProBenefitRow(
                            icon = "🗂️",
                            title = "Unlimited Jobs, Cut Sheets, Photo Proofs & Receipts",
                            desc = "Save unlimited active jobs, foreman cut sheets, timestamped proof photos, and supply-house receipt tracking instead of free starter limits."
                        )
                        ProBenefitRow(
                            icon = "🎓",
                            title = "Trade School, CTE & Workforce Instructor Exports",
                            desc = "Print clean Student Shop Worksheets + Instructor Answer Keys stamped with your school/program header and scannable Crew QR practice sheets."
                        )
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MastermindColors.Accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MastermindColors.Accent)
                    ) {
                        Text(
                            text = statusMessage,
                            color = MastermindColors.Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (!isProUnlocked) {
                    Spacer(modifier = Modifier.height(14.dp))
                    plans.forEach { plan ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MastermindColors.InputBg,
                            border = BorderStroke(
                                1.2.dp,
                                if (plan.isReadyForPlayBilling) MastermindColors.Accent2 else MastermindColors.Accent.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = plan.badge,
                                        color = MastermindColors.Accent2,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = plan.title,
                                        color = MastermindColors.Ink,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (plan.trialText.isNotBlank()) {
                                        Text(
                                            text = plan.trialText,
                                            color = MastermindColors.Muted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onSelectPlan(activity, plan.productId) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("buy_plan_${plan.productId}"),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MastermindColors.Accent,
                                        contentColor = MastermindColors.AccentDarkInk
                                    )
                                ) {
                                    Text(plan.priceText, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (billingReady) {
                            "Billed in your local currency through Google Play. Subscriptions auto-renew unless canceled at least 24 hrs before renewal in Google Play → Subscriptions. Lifetime is a single payment. Calculators & saved jobs work offline; AI, weather, cloud sync, billing & speech depend on network or device support."
                        } else {
                            "Connect via Google Play to view local-currency pricing, complete checkout, or restore an existing license. Subscriptions auto-renew unless canceled anytime in Google Play → Subscriptions."
                        },
                        color = MastermindColors.Muted,
                        fontSize = 11.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("restore_pro_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MastermindColors.Line)
                ) {
                    Text(tr("🔄 Restore Google Play Purchase"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LegalLinksRow(testTagPrefix = "paywall_legal")
            }
        }
    }
}

@Composable
private fun ProBenefitRow(icon: String, title: String, desc: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Text(icon, fontSize = 20.sp)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MastermindColors.Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(desc, color = MastermindColors.Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
fun BlueprintZoomDialog(
    title: String,
    aspectRatio: Float,
    drawBlock: (Canvas) -> Unit,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MastermindColors.Bg),
            color = MastermindColors.Bg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🔍 $title",
                            color = MastermindColors.Accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Pinch with 2 fingers to zoom (${"%.1f".format(scale)}×) · Drag to pan · Double-tap to reset",
                            color = MastermindColors.Muted,
                            fontSize = 12.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("blueprint_zoom_close"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("Close ✕"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MastermindColors.InputBg)
                        .clipToBounds()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextScale = (scale * zoom).coerceIn(1f, 6f)
                                scale = nextScale
                                if (nextScale <= 1.02f) {
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.2f) {
                                        scale = 1f
                                        offsetX = 0f
                                        offsetY = 0f
                                    } else {
                                        scale = 2.5f
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspectRatio)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offsetX
                                translationY = offsetY
                            }
                    ) {
                        drawIntoCanvas { canvas ->
                            val nc = canvas.nativeCanvas
                            nc.save()
                            val sc = size.width / 760f
                            nc.scale(sc, sc)
                            drawBlock(nc)
                            nc.restore()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scale = (scale - 0.6f).coerceIn(1f, 6f)
                            if (scale <= 1.02f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Line)
                    ) {
                        Text(tr("− Zoom Out"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        modifier = Modifier.weight(0.9f).defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, MastermindColors.Accent)
                    ) {
                        Text(tr("Reset 1×"), color = MastermindColors.Accent, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { scale = (scale + 0.6f).coerceIn(1f, 6f) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MastermindColors.Accent2,
                            contentColor = MastermindColors.Accent2DarkInk
                        )
                    ) {
                        Text(tr("+ Zoom In"), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
