package com.example.ui.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrewCutSheet
import com.example.model.SavedProject
import com.example.ui.components.LegalLinksRow
import com.example.ui.theme.MastermindColors
import com.example.ui.components.tr

data class CloudSyncUiState(
    val signedInUid: String? = null,
    val signedInEmail: String? = null,
    val cloudProjects: List<SavedProject> = emptyList(),
    val cloudCutSheets: List<CrewCutSheet> = emptyList(),
    val isSigningIn: Boolean = false,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudCrewSyncCard(
    cloudState: CloudSyncUiState,
    localProjectCount: Int,
    localCutSheetCount: Int,
    onSignInClicked: (android.content.Context) -> Unit,
    onSignOutClicked: (android.content.Context) -> Unit,
    onDeleteAccountClicked: (android.content.Context) -> Unit = {},
    onPushToCloud: () -> Unit,
    onMergeCloudToLocal: () -> Unit,
    onDismissMessages: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MastermindColors.Card,
        border = BorderStroke(1.dp, MastermindColors.BlueprintBlue.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = tr("☁️ Opt-In Cloud Crew Backup & Device Sync"),
                color = MastermindColors.BlueprintBlue,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr("Calculators, cut sheets, and saved jobs work offline with zero login. AI, weather, cloud sync, billing, and speech recognition depend on network or device support. Sign in with Google only if you want your saved jobs, expense logs, and cut sheets backed up or synced."),
                color = MastermindColors.Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            if (!cloudState.statusMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MastermindColors.Accent2.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cloudState.statusMessage,
                            color = MastermindColors.Accent2,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onDismissMessages,
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                            border = BorderStroke(1.dp, MastermindColors.Accent2)
                        ) {
                            Text("OK", color = MastermindColors.Accent2, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (!cloudState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MastermindColors.CoralError.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, MastermindColors.CoralError),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = cloudState.errorMessage,
                        color = MastermindColors.CoralError,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cloudState.signedInUid == null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Ready on this device: $localProjectCount job${if (localProjectCount == 1) "" else "s"} · $localCutSheetCount cut sheet${if (localCutSheetCount == 1) "" else "s"}",
                            color = MastermindColors.Ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onSignInClicked(context) },
                            enabled = !cloudState.isSigningIn,
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MastermindColors.BlueprintBlue,
                                contentColor = MastermindColors.AccentDarkInk
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cloud_google_signin_btn")
                        ) {
                            if (cloudState.isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MastermindColors.AccentDarkInk,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = tr("Sign in with Google for Cloud Sync"),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MastermindColors.InputBg,
                    border = BorderStroke(1.dp, MastermindColors.Accent2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "✓ Connected as ${cloudState.signedInEmail ?: "Google Account"}",
                                    color = MastermindColors.Accent2,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Local: $localProjectCount jobs / $localCutSheetCount sheets · Cloud: ${cloudState.cloudProjects.size} jobs / ${cloudState.cloudCutSheets.size} sheets",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                            OutlinedButton(
                                onClick = { onSignOutClicked(context) },
                                enabled = !cloudState.isSyncing,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("cloud_signout_btn"),
                                border = BorderStroke(1.dp, MastermindColors.Line)
                            ) {
                                Text(tr("Sign Out"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onPushToCloud,
                                enabled = !cloudState.isSyncing,
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MastermindColors.Accent,
                                    contentColor = MastermindColors.AccentDarkInk
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("cloud_push_btn")
                            ) {
                                Text(
                                    text = if (cloudState.isSyncing) "Syncing…" else "⬆️ Push Local → Cloud",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }

                            OutlinedButton(
                                onClick = onMergeCloudToLocal,
                                enabled = !cloudState.isSyncing && (cloudState.cloudProjects.isNotEmpty() || cloudState.cloudCutSheets.isNotEmpty()),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, MastermindColors.BlueprintBlue),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("cloud_pull_btn")
                            ) {
                                Text(
                                    text = tr("⬇️ Merge Cloud → Device"),
                                    color = MastermindColors.BlueprintBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        if (cloudState.cloudProjects.isNotEmpty() || cloudState.cloudCutSheets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MastermindColors.Line)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tr("Synced in Your Cloud Vault"),
                                color = MastermindColors.Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            cloudState.cloudProjects.take(4).forEach { proj ->
                                Text(
                                    text = "• Job: ${proj.name} (${proj.items.size} items, ${proj.expenses.size} receipts)",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                            cloudState.cloudCutSheets.take(4).forEach { sheet ->
                                Text(
                                    text = "• Cut Sheet: ${sheet.title} (${sheet.cuts.size} cuts)",
                                    color = MastermindColors.Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MastermindColors.Line)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            enabled = !cloudState.isSyncing,
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, MastermindColors.CoralError.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cloud_delete_account_btn")
                        ) {
                            Text(
                                text = tr("Delete Account & Cloud Data"),
                                color = MastermindColors.CoralError,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MastermindColors.Line)
            Spacer(modifier = Modifier.height(8.dp))
            LegalLinksRow(testTagPrefix = "cloud_legal")
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MastermindColors.Card,
            title = {
                Text(
                    text = tr("Delete Cloud Account & Data?"),
                    color = MastermindColors.CoralError,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = tr("This permanently deletes your Google-linked cloud account profile and all backed-up jobs and cut sheets stored in Firebase Firestore.\n\nCopies saved locally on this device will remain untouched offline."),
                    color = MastermindColors.Ink,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountClicked(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MastermindColors.CoralError,
                        contentColor = MastermindColors.AccentDarkInk
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cloud_delete_confirm_btn")
                ) {
                    Text(tr("Delete Permanently"), fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirm = false },
                    border = BorderStroke(1.dp, MastermindColors.Line),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(tr("Cancel"), color = MastermindColors.Ink, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
