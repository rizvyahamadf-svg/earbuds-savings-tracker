package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavingsTransaction
import com.example.data.ThemeMode
import com.example.data.TransactionType
import com.example.data.UserSettings
import com.example.domain.SavingsCalculator
import com.example.ui.theme.EarbudsTheme
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CustomTransactionDialog(
    currentTotalSaved: Int,
    onDismiss: () -> Unit,
    onConfirm: (amount: Int, type: TransactionType, note: String) -> Unit,
) {
    var selectedType by remember { mutableStateOf(TransactionType.DEPOSIT) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val invalidAmountErr = stringResource(R.string.error_invalid_amount)
    val insufficientErr = stringResource(
        R.string.error_insufficient_balance,
        SavingsCalculator.formatBdt(currentTotalSaved),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_custom_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Deposit / Withdraw segmented toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val isDeposit = selectedType == TransactionType.DEPOSIT
                        TransactionTypePill(
                            label = stringResource(R.string.dialog_deposit_tab),
                            selected = isDeposit,
                            activeColor = EarbudsTheme.colors.oraimoContainer,
                            activeTextColor = EarbudsTheme.colors.oraimoOnContainer,
                            onClick = {
                                selectedType = TransactionType.DEPOSIT
                                errorMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_type_deposit"),
                        )
                        TransactionTypePill(
                            label = stringResource(R.string.dialog_withdraw_tab),
                            selected = !isDeposit,
                            activeColor = EarbudsTheme.colors.fridayOffContainer,
                            activeTextColor = EarbudsTheme.colors.fridayOffAccent,
                            onClick = {
                                selectedType = TransactionType.WITHDRAW
                                errorMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_type_withdraw"),
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() } && raw.length <= 7) {
                            amountText = raw
                            errorMessage = null
                        }
                    },
                    label = { Text(stringResource(R.string.dialog_amount_label)) },
                    prefix = {
                        Text(
                            text = "৳ ",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_amount_input"),
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 60) noteText = it },
                    label = { Text(stringResource(R.string.dialog_note_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_note_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_note_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull()
                    when {
                        amount == null || amount <= 0 -> errorMessage = invalidAmountErr
                        selectedType == TransactionType.WITHDRAW && amount > currentTotalSaved -> {
                            errorMessage = insufficientErr
                        }
                        else -> onConfirm(amount, selectedType, noteText.trim())
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedType == TransactionType.DEPOSIT) {
                        EarbudsTheme.colors.oraimoAccent
                    } else {
                        EarbudsTheme.colors.fridayOffAccent
                    },
                ),
                modifier = Modifier.testTag("custom_transaction_save_button"),
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
private fun TransactionTypePill(
    label: String,
    selected: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    activeTextColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) activeColor else androidx.compose.ui.graphics.Color.Transparent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) activeTextColor else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun EditTargetDialog(
    earbudName: String,
    currentTarget: Int,
    defaultTarget: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var targetText by remember(currentTarget) { mutableStateOf(currentTarget.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = stringResource(R.string.dialog_edit_target_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = earbudName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() } && raw.length <= 7) {
                            targetText = raw
                            errorMessage = null
                        }
                    },
                    label = { Text(stringResource(R.string.dialog_target_label)) },
                    prefix = {
                        Text(
                            text = "৳ ",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_target_input"),
                )

                TextButton(
                    onClick = {
                        targetText = defaultTarget.toString()
                        errorMessage = null
                    },
                ) {
                    Text(
                        text = "${stringResource(R.string.dialog_reset_default)} (${
                            SavingsCalculator.formatBdt(defaultTarget)
                        })",
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = targetText.toIntOrNull()
                    if (value == null || value < 100) {
                        errorMessage = "Enter a target of at least ৳100"
                    } else {
                        onSave(value)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("edit_target_save_button"),
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
fun DeleteTransactionDialog(
    transaction: SavingsTransaction,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dateFormatted = SavingsCalculator.formatTransactionDate(transaction.timestamp)
    val amountFormatted = SavingsCalculator.formatBdt(transaction.amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.dialog_delete_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_delete_body, amountFormatted, dateFormatted),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EarbudsTheme.colors.fridayOffAccent,
                ),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Text(stringResource(R.string.dialog_delete_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
fun SettingsDialog(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onEditOraimo: () -> Unit,
    onEditQcy: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
) {
    val semantic = EarbudsTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.settings_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsTargetRow(
                    title = stringResource(R.string.earbud_oraimo_name),
                    price = SavingsCalculator.formatBdt(settings.oraimoTarget),
                    accent = semantic.oraimoAccent,
                    onClick = {
                        onDismiss()
                        onEditOraimo()
                    },
                )
                SettingsTargetRow(
                    title = stringResource(R.string.earbud_qcy_name),
                    price = SavingsCalculator.formatBdt(settings.qcyTarget),
                    accent = semantic.qcyAccent,
                    onClick = {
                        onDismiss()
                        onEditQcy()
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                    ).forEach { (mode, label) ->
                        val selected = settings.themeMode == mode
                        Surface(
                            onClick = { onSelectTheme(mode) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (selected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Done")
            }
        },
    )
}

@Composable
private fun SettingsTargetRow(
    title: String,
    price: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Tap to edit",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = price,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = accent,
            )
        }
    }
}
