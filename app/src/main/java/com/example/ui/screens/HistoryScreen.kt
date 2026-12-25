package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavingsTransaction
import com.example.data.TransactionType
import com.example.domain.SavingsCalculator
import com.example.ui.theme.EarbudsTheme
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.HistoryFilter
import com.example.ui.viewmodel.SavingsUiState
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: SavingsUiState,
    onFilterChange: (HistoryFilter) -> Unit,
    onRequestDelete: (SavingsTransaction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = EarbudsTheme.colors

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "summary_header") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HistoryStatColumn(
                            label = stringResource(R.string.history_total_deposits),
                            value = SavingsCalculator.formatBdt(uiState.balance.totalDeposited),
                            valueColor = semantic.oraimoAccent,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                        HistoryStatColumn(
                            label = stringResource(R.string.history_total_withdrawn),
                            value = SavingsCalculator.formatBdt(uiState.balance.totalWithdrawn),
                            valueColor = semantic.fridayOffAccent,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant),
                        )
                        HistoryStatColumn(
                            label = "Entries",
                            value = uiState.transactions.size.toString(),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(0.75f),
                        )
                    }
                }
            }

            item(key = "filter_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = uiState.historyFilter == HistoryFilter.ALL,
                        onClick = { onFilterChange(HistoryFilter.ALL) },
                        label = { Text(stringResource(R.string.history_filter_all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier.testTag("filter_all_chip"),
                    )
                    FilterChip(
                        selected = uiState.historyFilter == HistoryFilter.DEPOSITS,
                        onClick = { onFilterChange(HistoryFilter.DEPOSITS) },
                        label = { Text(stringResource(R.string.history_filter_deposits)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = semantic.oraimoContainer,
                            selectedLabelColor = semantic.oraimoOnContainer,
                        ),
                        modifier = Modifier.testTag("filter_deposits_chip"),
                    )
                    FilterChip(
                        selected = uiState.historyFilter == HistoryFilter.WITHDRAWALS,
                        onClick = { onFilterChange(HistoryFilter.WITHDRAWALS) },
                        label = { Text(stringResource(R.string.history_filter_withdrawals)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = semantic.fridayOffContainer,
                            selectedLabelColor = semantic.fridayOffAccent,
                        ),
                        modifier = Modifier.testTag("filter_withdrawals_chip"),
                    )
                }
            }

            if (uiState.filteredTransactions.isEmpty()) {
                item(key = "empty_state") {
                    EmptyHistoryState(modifier = Modifier.padding(top = 40.dp))
                }
            } else {
                items(
                    items = uiState.filteredTransactions,
                    key = { it.id },
                ) { transaction ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { targetValue ->
                            if (targetValue == SwipeToDismissBoxValue.EndToStart) {
                                onRequestDelete(transaction)
                            }
                            false // Wait for confirmation dialog before removing
                        },
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(semantic.fridayOffContainer)
                                    .padding(end = 20.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.history_delete_desc),
                                    tint = semantic.fridayOffAccent,
                                )
                            }
                        },
                    ) {
                        TransactionHistoryCard(
                            transaction = transaction,
                            onDeleteClick = { onRequestDelete(transaction) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = valueColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun TransactionHistoryCard(
    transaction: SavingsTransaction,
    onDeleteClick: () -> Unit,
) {
    val semantic = EarbudsTheme.colors
    val isDeposit = transaction.type == TransactionType.DEPOSIT
    val localDate = SavingsCalculator.toLocalDate(transaction.timestamp)
    val isFridayBonus = isDeposit && localDate.dayOfWeek == DayOfWeek.FRIDAY
    val formattedDate = SavingsCalculator.formatTransactionDate(transaction.timestamp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_${transaction.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.5.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDeposit) semantic.oraimoContainer else semantic.fridayOffContainer,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isDeposit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = if (isDeposit) semantic.oraimoAccent else semantic.fridayOffAccent,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (isDeposit) "Deposit" else "Withdraw",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isFridayBonus) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = semantic.streakContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.history_friday_bonus),
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.streakAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${transaction.dayOfWeek} • $formattedDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (transaction.note.isNotBlank()) {
                    Text(
                        text = transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${if (isDeposit) "+" else "-"}${SavingsCalculator.formatBdt(transaction.amount)}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (isDeposit) semantic.oraimoAccent else semantic.fridayOffAccent,
                maxLines = 1,
            )

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.testTag("delete_tx_${transaction.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.history_delete_desc),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.history_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
