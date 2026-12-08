package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.NevtaEntry
import com.example.data.model.SyncStatus
import com.example.ui.DuplicateDialogState
import com.example.ui.i18n.LocalAppStrings

@Composable
fun DuplicateEntryDialog(
    state: DuplicateDialogState,
    onConfirmForce: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = strings.duplicateWarningContentDesc,
                tint = MaterialTheme.colorScheme.secondary
            )
        },
        title = {
            Text(
                text = strings.duplicateFoundTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.duplicateFoundMessage(
                        state.existing.naam,
                        state.existing.pata,
                        formatRupees(state.existing.rakam)
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = strings.newEntryLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${state.naam} • ${state.pata} • ${formatRupees(state.rakam)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmForce,
                modifier = Modifier.testTag("duplicate_confirm_yes")
            ) {
                Text(strings.yes)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("duplicate_confirm_no")
            ) {
                Text(strings.no)
            }
        }
    )
}

@Composable
fun EditDeleteEntryDialog(
    entry: NevtaEntry,
    isMutating: Boolean,
    onUpdate: (naam: String, pata: String, rakamStr: String) -> Unit,
    onDelete: () -> Unit,
    onForceSyncConflict: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var naam by remember(entry) { mutableStateOf(entry.naam) }
    var pata by remember(entry) { mutableStateOf(entry.pata) }
    var rakam by remember(entry) { mutableStateOf(entry.rakam.toString()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!isMutating) showDeleteConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = strings.deleteConfirmContentDesc,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(strings.deleteEntryTitle, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    text = strings.deleteEntryConfirmMessage(entry.naam, formatRupees(entry.rakam)),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = onDelete,
                    enabled = !isMutating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_yes")
                ) {
                    Text(strings.yesDeleteButton)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirm = false },
                    enabled = !isMutating,
                    modifier = Modifier.testTag("confirm_delete_cancel")
                ) {
                    Text(strings.cancelButton)
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!isMutating) onDismiss() },
        title = {
            Text(
                text = strings.editEntryTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = naam,
                    onValueChange = { naam = it },
                    label = { Text(strings.fieldName) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_naam_input")
                )
                OutlinedTextField(
                    value = pata,
                    onValueChange = { pata = it },
                    label = { Text(strings.fieldPlace) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_pata_input")
                )
                OutlinedTextField(
                    value = rakam,
                    onValueChange = { input -> rakam = input.filter { it.isDigit() } },
                    label = { Text(strings.fieldAmount) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_rakam_input")
                )

                if (entry.addedBy.isNotBlank()) {
                    Text(
                        text = strings.addedByLine(entry.addedBy),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (entry.syncStatus == SyncStatus.DUPLICATE_CONFLICT) {
                    OutlinedButton(
                        onClick = onForceSyncConflict,
                        enabled = !isMutating,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.forceSyncDuplicateButton)
                    }
                }

                if (isMutating) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.height(24.dp).width(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.processingText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onUpdate(naam, pata, rakam) },
                enabled = !isMutating,
                modifier = Modifier.testTag("edit_save_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.updateButton)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    enabled = !isMutating,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("edit_delete_button")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.deleteButton)
                }
                TextButton(
                    onClick = onDismiss,
                    enabled = !isMutating,
                    modifier = Modifier.testTag("edit_cancel_button")
                ) {
                    Text(strings.closeButton)
                }
            }
        }
    )
}
