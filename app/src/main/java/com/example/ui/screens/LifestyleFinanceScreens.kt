package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.AppStrings.t
import com.example.data.content.BilingualOption
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.FinancialGoals
import com.example.data.model.LifestyleGoals
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillChip
import com.example.ui.components.SectionLabel
import com.example.ui.components.SelectableOptionCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple
import kotlin.math.pow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DreamLifestyleScreen(
    language: AppLanguage,
    lifestyle: LifestyleGoals,
    onUpdateLifestyle: (LifestyleGoals) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dream_lifestyle_screen")
    ) {
        SubScreenHeader(
            title = t(language, "Dream Lifestyle Planner", "സ്വപ്ന ജീവിതശൈലി"),
            subtitle = t(language, "Design how your future life looks & feels", "നിങ്ങളുടെ ഭാവി ജീവിതം രൂപകൽപ്പന ചെയ്യൂ"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LifestyleOptionGroup(
                    label = t(language, "Dream City / Region", "സ്വപ്ന നഗരം"),
                    accent = CyanGlow,
                    options = PlanningCatalog.lifestyleCities,
                    selectedId = lifestyle.city,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(city = it)) }
                )
            }
            item {
                LifestyleOptionGroup(
                    label = t(language, "Ideal Home Type", "സ്വപ്ന വീട്"),
                    accent = NeonPurple,
                    options = PlanningCatalog.lifestyleHomes,
                    selectedId = lifestyle.homeType,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(homeType = it)) }
                )
            }
            item {
                LifestyleOptionGroup(
                    label = t(language, "Dream Mobility / Vehicle", "വാഹനം / യാത്ര"),
                    accent = ElectricBlue,
                    options = PlanningCatalog.lifestyleVehicles,
                    selectedId = lifestyle.vehicle,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(vehicle = it)) }
                )
            }
            item {
                LifestyleOptionGroup(
                    label = t(language, "Annual Travel Frequency", "വാർഷിക യാത്രകൾ"),
                    accent = AmberGold,
                    options = PlanningCatalog.lifestyleTravel,
                    selectedId = lifestyle.travelFrequency,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(travelFrequency = it)) }
                )
            }
            item {
                LifestyleOptionGroup(
                    label = t(language, "Work-Life Balance", "ജോലി-ജീവിത സന്തുലനം"),
                    accent = EmeraldSuccess,
                    options = PlanningCatalog.lifestyleWorkBalance,
                    selectedId = lifestyle.workBalance,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(workBalance = it)) }
                )
            }
            item {
                LifestyleOptionGroup(
                    label = t(language, "Health & Wellness Focus", "ആരോഗ്യവും ഫിറ്റ്നസും"),
                    accent = CyanGlow,
                    options = PlanningCatalog.lifestyleWellness,
                    selectedId = lifestyle.wellnessFocus,
                    language = language,
                    onSelect = { onUpdateLifestyle(lifestyle.copy(wellnessFocus = it)) }
                )
            }
            item {
                GradientPrimaryButton(
                    text = t(language, "Next: Financial Goals", "അടുത്തത്: സാമ്പത്തിക ലക്ഷ്യം"),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    testTag = "lifestyle_next_button",
                    onClick = onNext
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LifestyleOptionGroup(
    label: String,
    accent: Color,
    options: List<BilingualOption>,
    selectedId: String,
    language: AppLanguage,
    onSelect: (String) -> Unit
) {
    Column {
        SectionLabel(label, accent)
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { opt ->
                PillChip(
                    text = opt.title(language),
                    selected = selectedId == opt.id,
                    accentColor = accent,
                    onClick = { onSelect(opt.id) }
                )
            }
        }
    }
}

@Composable
fun FinancialGoalsScreen(
    language: AppLanguage,
    financial: FinancialGoals,
    onUpdateFinancial: (FinancialGoals) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    // Compound growth estimate for visual curve (annual return based on style)
    val annualReturn = when (financial.investmentStyle) {
        "safe_steady" -> 0.08
        "aggressive_wealth" -> 0.14
        else -> 0.11
    }
    val monthlySavedLakhs = (financial.monthlyIncomeLakhs * financial.savingsPercent) / 100.0
    val annualSavedLakhs = monthlySavedLakhs * 12.0
    val curvePoints = (0..15).map { yr ->
        if (yr == 0) 0.0
        else annualSavedLakhs * (((1.0 + annualReturn).pow(yr) - 1.0) / annualReturn)
    }
    val projected15YrLakhs = curvePoints.last().toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("financial_goals_screen")
    ) {
        SubScreenHeader(
            title = t(language, "Financial Goals", "സാമ്പത്തിക ലക്ഷ്യങ്ങൾ"),
            subtitle = t(language, "Income, savings & wealth projection", "വരുമാനം, സമ്പാദ്യം, വളർച്ചാ പ്രവചനം"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Wealth Trajectory Projection Card
            item {
                GlassCard(
                    highlighted = true,
                    accentColor = EmeraldSuccess,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = t(language, "15-Year Projected Corpus", "15 വർഷത്തെ പ്രതീക്ഷിത നിധി"),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = if (projected15YrLakhs >= 100) {
                                    "₹${"%.2f".format(projected15YrLakhs / 100.0)} Cr"
                                } else {
                                    "₹$projected15YrLakhs Lakhs"
                                },
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldSuccess
                            )
                        }
                        Text(
                            text = "${(annualReturn * 100).toInt()}% p.a.",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyanGlow
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val maxVal = (curvePoints.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
                        val w = size.width
                        val h = size.height
                        val stepX = w / (curvePoints.size - 1).coerceAtLeast(1)

                        // Subtle grid lines
                        for (g in 1..3) {
                            val y = h * (g / 4f)
                            drawLine(
                                color = GlassBorder.copy(alpha = 0.35f),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                        }

                        val linePath = Path()
                        val fillPath = Path()
                        curvePoints.forEachIndexed { idx, value ->
                            val x = idx * stepX
                            val y = h - ((value / maxVal).toFloat() * (h - 14f)) - 6f
                            if (idx == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(EmeraldSuccess.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = linePath,
                            brush = Brush.horizontalGradient(listOf(CyanGlow, EmeraldSuccess, NeonPurple)),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        val lastY = h - ((curvePoints.last() / maxVal).toFloat() * (h - 14f)) - 6f
                        drawCircle(
                            color = EmeraldSuccess,
                            radius = 6.dp.toPx(),
                            center = Offset(w, lastY)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(t(language, "Now", "ഇന്ന്"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(t(language, "+7 Yrs", "+7 വർഷം"), style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(t(language, "+15 Yrs", "+15 വർഷം"), style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                    }
                }
            }

            item {
                SliderGoalCard(
                    title = t(language, "Target Monthly Income", "പ്രതിമാസ ലക്ഷ്യ വരുമാനം"),
                    valueLabel = "₹${financial.monthlyIncomeLakhs} Lakhs / mo",
                    value = financial.monthlyIncomeLakhs.toFloat(),
                    range = 1f..25f,
                    accent = CyanGlow,
                    onValueChange = { onUpdateFinancial(financial.copy(monthlyIncomeLakhs = it.toInt())) }
                )
            }

            item {
                SliderGoalCard(
                    title = t(language, "Monthly Savings & Invest Rate", "സമ്പാദ്യ നിരക്ക്"),
                    valueLabel = "${financial.savingsPercent}%",
                    value = financial.savingsPercent.toFloat(),
                    range = 10f..75f,
                    accent = EmeraldSuccess,
                    onValueChange = { onUpdateFinancial(financial.copy(savingsPercent = it.toInt())) }
                )
            }

            item {
                SliderGoalCard(
                    title = t(language, "Emergency Fund Buffer", "അടിയന്തര നിധി"),
                    valueLabel = "${financial.emergencyMonths} " + t(language, "months", "മാസം"),
                    value = financial.emergencyMonths.toFloat(),
                    range = 3f..24f,
                    accent = AmberGold,
                    onValueChange = { onUpdateFinancial(financial.copy(emergencyMonths = it.toInt())) }
                )
            }

            item {
                SliderGoalCard(
                    title = t(language, "Passive Income Goal (Age 35)", "പാസീവ് വരുമാന ലക്ഷ്യം"),
                    valueLabel = "₹${financial.passiveIncomeLakhs} Lakhs / mo",
                    value = financial.passiveIncomeLakhs.toFloat(),
                    range = 1f..15f,
                    accent = NeonPurple,
                    onValueChange = { onUpdateFinancial(financial.copy(passiveIncomeLakhs = it.toInt())) }
                )
            }

            item {
                SectionLabel(t(language, "Investment Strategy", "നിക്ഷേപ രീതി"), ElectricBlue)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlanningCatalog.investmentStyles.forEach { style ->
                        SelectableOptionCard(
                            title = style.title(language),
                            selected = financial.investmentStyle == style.id,
                            accentColor = EmeraldSuccess,
                            onClick = { onUpdateFinancial(financial.copy(investmentStyle = style.id)) }
                        )
                    }
                }
            }

            item {
                GradientPrimaryButton(
                    text = t(language, "Next: Future Timeline", "അടുത്തത്: ടൈംലൈൻ"),
                    icon = Icons.Rounded.Timeline,
                    testTag = "finance_next_button",
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun SliderGoalCard(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, modifier = Modifier.weight(1f))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = GlassBorder
            )
        )
    }
}
