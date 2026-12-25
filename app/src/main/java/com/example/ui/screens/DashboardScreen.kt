package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EarbudsTheme
import com.example.ui.viewmodel.SavingsUiState

@Composable
fun DashboardScreen(
    uiState: SavingsUiState,
    onQuickAdd: (Int) -> Unit,
    onOpenCustomDialog: () -> Unit,
    onEditOraimoTarget: () -> Unit,
    onEditQcyTarget: () -> Unit,
    onSelectDailyRate: (Int) -> Unit,
    onOpenSettings: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero_total_saved") {
                TotalSavedHeroCard(
                    balance = uiState.balance,
                    streakDays = uiState.streakDays,
                    hasSavedToday = uiState.hasSavedToday,
                    isTodayFriday = uiState.isTodayFriday,
                )
            }

            if (uiState.isTodayFriday) {
                item(key = "friday_banner") {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(),
                    ) {
                        FridayOffBanner()
                    }
                }
            }

            item(key = "quick_deposit") {
                QuickDepositSection(
                    onQuickAdd = onQuickAdd,
                    onCustomClick = onOpenCustomDialog,
                )
            }

            item(key = "targets_header") {
                SectionHeader(
                    title = stringResource(R.string.target_goals_title),
                    actionLabel = "Targets",
                    onActionClick = onOpenSettings,
                )
            }

            item(key = "oraimo_card") {
                EarbudTargetCard(
                    name = stringResource(R.string.earbud_oraimo_name),
                    imageRes = R.drawable.img_earbuds_oraimo_1798182574131,
                    imageContentDesc = stringResource(R.string.earbud_oraimo_image_desc),
                    progress = uiState.oraimoProgress,
                    accentColor = semantic.oraimoAccent,
                    accentContainerColor = semantic.oraimoContainer,
                    accentOnContainerColor = semantic.oraimoOnContainer,
                    onEditTargetClick = onEditOraimoTarget,
                    editButtonTestTag = "edit_oraimo_target_button",
                    cardTestTag = "oraimo_target_card",
                )
            }

            item(key = "qcy_card") {
                EarbudTargetCard(
                    name = stringResource(R.string.earbud_qcy_name),
                    imageRes = R.drawable.img_earbuds_qcy_1798182412456,
                    imageContentDesc = stringResource(R.string.earbud_qcy_image_desc),
                    progress = uiState.qcyProgress,
                    accentColor = semantic.qcyAccent,
                    accentContainerColor = semantic.qcyContainer,
                    accentOnContainerColor = semantic.qcyOnContainer,
                    onEditTargetClick = onEditQcyTarget,
                    editButtonTestTag = "edit_qcy_target_button",
                    cardTestTag = "qcy_target_card",
                )
            }

            item(key = "weekly_strip") {
                WeeklyStripCard(days = uiState.weeklyStrip)
            }

            item(key = "smart_eta") {
                SmartEtaCard(
                    dailyRate = uiState.settings.dailySavingRate,
                    onSelectRate = onSelectDailyRate,
                    oraimoEta = uiState.oraimoEta,
                    qcyEta = uiState.qcyEta,
                )
            }
        }
    }
}
