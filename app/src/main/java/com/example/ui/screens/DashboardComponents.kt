package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserSettings
import com.example.domain.BalanceSummary
import com.example.domain.EarbudProgress
import com.example.domain.PurchaseEta
import com.example.domain.SavingsCalculator
import com.example.domain.WeekDayStatus
import com.example.ui.theme.EarbudsTheme
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun TotalSavedHeroCard(
    balance: BalanceSummary,
    streakDays: Int,
    hasSavedToday: Boolean,
    isTodayFriday: Boolean,
    modifier: Modifier = Modifier,
) {
    val semantic = EarbudsTheme.colors
    val gradient = Brush.linearGradient(
        colors = listOf(
            semantic.heroGradientStart,
            semantic.heroGradientMid,
            semantic.heroGradientEnd,
        ),
        start = Offset.Zero,
        end = Offset(1000f, 520f),
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("total_saved_card"),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(22.dp),
        ) {
            // Subtle acoustic arc motif in background
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.96f, size.height * 0.22f)
                val baseRadius = size.minDimension * 0.36f
                listOf(1f, 1.55f, 2.1f).forEachIndexed { idx, scale ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.055f - idx * 0.012f),
                        radius = baseRadius * scale,
                        center = center,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.total_saved_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.4.sp,
                    )

                    // Streak Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (streakDays > 0) {
                            Color(0xFFF59E0B).copy(alpha = 0.20f)
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (streakDays > 0) {
                                Color(0xFFFBBF24).copy(alpha = 0.45f)
                            } else {
                                Color.White.copy(alpha = 0.18f)
                            },
                        ),
                        modifier = Modifier.testTag("streak_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (streakDays > 0) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.65f),
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (streakDays > 0) {
                                    stringResource(R.string.streak_days_plural, streakDays)
                                } else {
                                    stringResource(R.string.streak_days_zero)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = SavingsCalculator.formatBdt(balance.totalSaved),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 44.sp,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.shared_pool_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroStatPill(
                        label = "Deposited",
                        value = SavingsCalculator.formatBdt(balance.totalDeposited),
                        accent = Color(0xFF4ADE80),
                        modifier = Modifier.weight(1f),
                    )
                    HeroStatPill(
                        label = "Today",
                        value = when {
                            isTodayFriday && hasSavedToday -> "Bonus Saved"
                            isTodayFriday -> "Friday OFF"
                            hasSavedToday -> "Saved ✓"
                            else -> "Pending"
                        },
                        accent = when {
                            hasSavedToday -> Color(0xFF4ADE80)
                            isTodayFriday -> Color(0xFF93C5FD)
                            else -> Color(0xFFFBBF24)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.68f),
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SpaceGroteskFontFamily,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FridayOffBanner(modifier: Modifier = Modifier) {
    val semantic = EarbudsTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("friday_off_banner"),
        shape = RoundedCornerShape(16.dp),
        color = semantic.fridayOffContainer,
        border = BorderStroke(1.dp, semantic.fridayOffAccent.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(semantic.fridayOffAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Weekend,
                    contentDescription = null,
                    tint = semantic.fridayOffAccent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = stringResource(R.string.friday_banner_title),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = semantic.fridayOffAccent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun QuickDepositSection(
    onQuickAdd: (Int) -> Unit,
    onCustomClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.quick_deposit_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.streak_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickAddButton(
                label = stringResource(R.string.quick_add_100),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                borderColor = MaterialTheme.colorScheme.outline,
                onClick = { onQuickAdd(100) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_add_100_button"),
            )
            QuickAddButton(
                label = stringResource(R.string.quick_add_150),
                containerColor = EarbudsTheme.colors.oraimoContainer,
                contentColor = EarbudsTheme.colors.oraimoOnContainer,
                borderColor = EarbudsTheme.colors.oraimoAccent.copy(alpha = 0.35f),
                onClick = { onQuickAdd(150) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_add_150_button"),
            )
            QuickAddButton(
                label = stringResource(R.string.quick_add_200),
                containerColor = EarbudsTheme.colors.qcyContainer,
                contentColor = EarbudsTheme.colors.qcyOnContainer,
                borderColor = EarbudsTheme.colors.qcyAccent.copy(alpha = 0.35f),
                onClick = { onQuickAdd(200) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_add_200_button"),
            )
            FilledTonalButton(
                onClick = onCustomClick,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("quick_add_custom_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = stringResource(R.string.quick_add_custom),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun QuickAddButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun EarbudTargetCard(
    name: String,
    @DrawableRes imageRes: Int,
    imageContentDesc: String,
    progress: EarbudProgress,
    accentColor: Color,
    accentContainerColor: Color,
    accentOnContainerColor: Color,
    onEditTargetClick: () -> Unit,
    editButtonTestTag: String,
    cardTestTag: String,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "earbud_progress_bar",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (progress.isReadyToBuy) 1.5.dp else 1.dp,
            color = if (progress.isReadyToBuy) accentColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (progress.isReadyToBuy) 3.dp else 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(imageRes)
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                ) {
                    AsyncImage(
                        model = imageRes,
                        contentDescription = imageContentDesc,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    if (progress.isReadyToBuy) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accentContainerColor,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(R.string.ready_to_buy),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = accentOnContainerColor,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(
                                R.string.amount_left,
                                SavingsCalculator.formatBdt(progress.remainingAmount),
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(
                    onClick = onEditTargetClick,
                    modifier = Modifier.testTag(editButtonTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.edit_target_desc, name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Custom rounded progress bar with smooth spring animation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    accentColor.copy(alpha = 0.85f),
                                    accentColor,
                                )
                            )
                        ),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = SavingsCalculator.formatBdt(progress.savedAmount),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Text(
                        text = "/ ${SavingsCalculator.formatBdt(progress.targetAmount)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline(),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (progress.isReadyToBuy && progress.surplusAmount > 0) {
                        Text(
                            text = stringResource(
                                R.string.goal_reached_surplus,
                                SavingsCalculator.formatBdt(progress.surplusAmount),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = accentColor,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentContainerColor,
                    ) {
                        Text(
                            text = "${progress.percentage}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = accentOnContainerColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyStripCard(
    days: List<WeekDayStatus>,
    modifier: Modifier = Modifier,
) {
    val semantic = EarbudsTheme.colors

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_strip_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.weekly_progress_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.weekly_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                days.forEach { day ->
                    DayCell(
                        day = day,
                        oraimoAccent = semantic.oraimoAccent,
                        oraimoContainer = semantic.oraimoContainer,
                        fridayAccent = semantic.fridayOffAccent,
                        fridayContainer = semantic.fridayOffContainer,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: WeekDayStatus,
    oraimoAccent: Color,
    oraimoContainer: Color,
    fridayAccent: Color,
    fridayContainer: Color,
    modifier: Modifier = Modifier,
) {
    val labelDesc = when {
        day.isFriday -> "${day.shortLabel}, day off"
        day.hasDeposit -> "${day.shortLabel}, saved ${day.depositTotal} taka"
        day.isToday -> "${day.shortLabel}, today pending"
        else -> day.shortLabel
    }

    Column(
        modifier = modifier
            .padding(horizontal = 2.dp)
            .semantics { contentDescription = labelDesc },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = when {
                day.isFriday -> fridayAccent
                day.isToday -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(if (day.isFriday) RoundedCornerShape(12.dp) else CircleShape)
                .background(
                    when {
                        day.isFriday -> fridayContainer
                        day.hasDeposit -> oraimoAccent
                        day.isToday -> oraimoContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    }
                )
                .then(
                    if (day.isToday && !day.hasDeposit && !day.isFriday) {
                        Modifier.border(2.dp, oraimoAccent, CircleShape)
                    } else if (day.isToday && day.isFriday) {
                        Modifier.border(2.dp, fridayAccent, RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                day.isFriday -> {
                    Text(
                        text = if (day.hasDeposit) "★" else stringResource(R.string.day_off),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (day.hasDeposit) 14.sp else 9.sp,
                            letterSpacing = 0.sp,
                        ),
                        color = fridayAccent,
                        maxLines = 1,
                    )
                }
                day.hasDeposit -> {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (day.isToday) oraimoAccent
                                else MaterialTheme.colorScheme.outline,
                            ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = when {
                day.hasDeposit -> "৳${day.depositTotal}"
                day.isFriday -> "Rest"
                day.isToday -> "Today"
                else -> ""
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = if (day.hasDeposit || day.isToday) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 0.sp,
            ),
            color = when {
                day.hasDeposit && !day.isFriday -> oraimoAccent
                day.isFriday -> fridayAccent.copy(alpha = 0.8f)
                day.isToday -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
fun SmartEtaCard(
    dailyRate: Int,
    onSelectRate: (Int) -> Unit,
    oraimoEta: PurchaseEta,
    qcyEta: PurchaseEta,
    modifier: Modifier = Modifier,
) {
    val semantic = EarbudsTheme.colors

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_eta_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.smart_eta_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.smart_eta_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Rate Segmented Selector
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
                    UserSettings.DAILY_RATE_OPTIONS.forEach { rate ->
                        val selected = rate == dailyRate
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            label = "rate_selector_bg",
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            label = "rate_selector_text",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .clickable { onSelectRate(rate) }
                                .testTag("rate_option_$rate"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "৳$rate/day",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = textColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            EtaRowItem(
                name = stringResource(R.string.earbud_oraimo_short),
                eta = oraimoEta,
                accentColor = semantic.oraimoAccent,
                containerColor = semantic.oraimoContainer,
                onContainerColor = semantic.oraimoOnContainer,
                testTag = "eta_oraimo_row",
            )

            Spacer(modifier = Modifier.height(10.dp))

            EtaRowItem(
                name = stringResource(R.string.earbud_qcy_short),
                eta = qcyEta,
                accentColor = semantic.qcyAccent,
                containerColor = semantic.qcyContainer,
                onContainerColor = semantic.qcyOnContainer,
                testTag = "eta_qcy_row",
            )
        }
    }
}

@Composable
private fun EtaRowItem(
    name: String,
    eta: PurchaseEta,
    accentColor: Color,
    containerColor: Color,
    onContainerColor: Color,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = containerColor.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (eta.isReached) {
                        stringResource(R.string.ready_to_buy)
                    } else {
                        "${stringResource(R.string.eta_saving_days, eta.remainingSavingDays)} • ${
                            stringResource(R.string.eta_calendar_days, eta.totalCalendarDays)
                        }"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (eta.isReached) accentColor else MaterialTheme.colorScheme.surface,
                border = if (eta.isReached) null else BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (eta.isReached) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = if (eta.isReached) {
                            stringResource(R.string.eta_ready_today)
                        } else {
                            SavingsCalculator.formatPurchaseDate(eta.estimatedDate)
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (eta.isReached) Color.White else onContainerColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
