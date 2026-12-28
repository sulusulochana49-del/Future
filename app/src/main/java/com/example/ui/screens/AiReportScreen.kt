package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.AppStrings.t
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.ui.AiReportUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowProgressRing
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SectionLabel
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RoseAlert

@Composable
fun AiReportScreen(
    language: AppLanguage,
    activePlan: FuturePlan?,
    aiState: AiReportUiState,
    savedReports: List<FutureReport>,
    onGenerate: () -> Unit,
    onDeleteReport: (String) -> Unit
) {
    var selectedReport by remember(savedReports) {
        mutableStateOf(
            when (aiState) {
                is AiReportUiState.Success -> aiState.report
                else -> savedReports.firstOrNull()
            }
        )
    }

    val displayedReport = when (aiState) {
        is AiReportUiState.Success -> aiState.report
        else -> selectedReport ?: savedReports.firstOrNull()
    }

    val isGenerating = aiState is AiReportUiState.Generating
    val previewOrb = if (LocalInspectionMode.current) painterResource(R.drawable.img_ai_orb) else null

    val infiniteTransition = rememberInfiniteTransition(label = "orb_spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "rot"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_report_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = t(language, "AI Future Report", "AI ഫ്യൂച്ചർ റിപ്പോർട്ട്"),
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Text(
                text = t(
                    language,
                    "Powered by Gemini AI · Tailored to ${activePlan?.title ?: "your plan"}",
                    "${activePlan?.title ?: "നിങ്ങളുടെ പ്ലാൻ"} അടിസ്ഥാനമാക്കി തയ്യാറാക്കുന്നത്"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }

        // Generator Hero Card
        item {
            GlassCard(
                highlighted = true,
                accentColor = NeonPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.img_ai_orb,
                            contentDescription = "AI intelligence orb",
                            placeholder = previewOrb,
                            error = previewOrb,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(96.dp)
                                .rotate(if (isGenerating) rotation else 0f)
                                .clip(CircleShape)
                                .border(
                                    1.5.dp,
                                    Brush.linearGradient(listOf(CyanGlow, NeonPurple)),
                                    CircleShape
                                )
                        )
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(106.dp),
                                color = CyanGlow,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    when (aiState) {
                        is AiReportUiState.Generating -> {
                            Text(
                                text = t(
                                    language,
                                    "Analyzing your Future Map...",
                                    "നിങ്ങളുടെ ഭാവി വിശകലനം ചെയ്യുന്നു..."
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = CyanGlow,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (aiState.charsReceived > 0) "${aiState.charsReceived} chars streamed"
                                else t(language, "Connecting to Gemini AI...", "ബന്ധപ്പെടുന്നു..."),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        is AiReportUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoseAlert.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = t(
                                    language,
                                    "Generate a personalized ${if (language == AppLanguage.MALAYALAM) "Malayalam" else "English"} roadmap",
                                    "വ്യക്തിഗത മലയാളം AI റോഡ്മാപ്പ് സൃഷ്ടിക്കൂ"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = t(
                                    language,
                                    "Uses your 10th stream, education, career, 45 answers & financial targets",
                                    "നിങ്ങളുടെ സ്ട്രീം, കരിയർ, 45 ചോദ്യോത്തരങ്ങൾ, സാമ്പത്തിക ലക്ഷ്യം"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    GradientPrimaryButton(
                        text = if (isGenerating) t(language, "Generating...", "തയ്യാറാക്കുന്നു...")
                        else t(language, "Generate AI Future Report", "AI റിപ്പോർട്ട് സൃഷ്ടിക്കൂ"),
                        icon = Icons.Rounded.AutoAwesome,
                        enabled = !isGenerating && activePlan != null,
                        testTag = "generate_ai_report_button",
                        onClick = onGenerate
                    )
                }
            }
        }

        // Displayed Report Breakdown
        if (displayedReport != null) {
            item {
                GlassCard(
                    highlighted = true,
                    accentColor = CyanGlow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayedReport.planTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = displayedReport.visionTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = InkPrimary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        GlowProgressRing(
                            progressPercent = displayedReport.readinessScore,
                            size = 64.dp,
                            strokeWidth = 6.dp,
                            label = t(language, "Score", "സ്കോർ")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = displayedReport.executiveSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary.copy(alpha = 0.92f)
                    )
                }
            }

            if (displayedReport.careerRoadmap.isNotEmpty()) {
                item {
                    ReportStepSection(
                        title = t(language, "Career Roadmap", "കരിയർ റോഡ്മാപ്പ്"),
                        icon = Icons.Rounded.WorkOutline,
                        accent = NeonPurple,
                        steps = displayedReport.careerRoadmap
                    )
                }
            }

            if (displayedReport.educationSteps.isNotEmpty()) {
                item {
                    ReportStepSection(
                        title = t(language, "Education & Exam Plan", "വിദ്യാഭ്യാസ പദ്ധതി"),
                        icon = Icons.Rounded.School,
                        accent = ElectricBlue,
                        steps = displayedReport.educationSteps
                    )
                }
            }

            if (displayedReport.financialStrategy.isNotBlank()) {
                item {
                    ReportTextSection(
                        title = t(language, "Financial Strategy", "സാമ്പത്തിക തന്ത്രം"),
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = EmeraldSuccess,
                        body = displayedReport.financialStrategy
                    )
                }
            }

            if (displayedReport.lifestyleInsight.isNotBlank()) {
                item {
                    ReportTextSection(
                        title = t(language, "Dream Lifestyle Blueprint", "സ്വപ്ന ജീവിതശൈലി"),
                        icon = Icons.Rounded.HomeWork,
                        accent = AmberGold,
                        body = displayedReport.lifestyleInsight
                    )
                }
            }

            if (displayedReport.actionChecklist.isNotEmpty()) {
                item {
                    ReportStepSection(
                        title = t(language, "30-Day Action Checklist", "30 ദിവസത്തെ കർമ്മപദ്ധതി"),
                        icon = Icons.Rounded.CheckCircleOutline,
                        accent = CyanGlow,
                        steps = displayedReport.actionChecklist
                    )
                }
            }
        }

        // Saved Reports History
        if (savedReports.isNotEmpty()) {
            item {
                SectionLabel(t(language, "Saved Reports (${savedReports.size})", "സേവ് ചെയ്ത റിപ്പോർട്ടുകൾ (${savedReports.size})"), NeonPurple)
            }
            items(savedReports, key = { it.id }) { rep ->
                GlassCard(
                    highlighted = displayedReport?.id == rep.id,
                    accentColor = NeonPurple,
                    onClick = { selectedReport = rep },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rep.visionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rep.planTitle} · ${rep.language.uppercase()} · ${rep.readinessScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteReport(rep.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete report",
                                tint = InkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportStepSection(
    title: String,
    icon: ImageVector,
    accent: Color,
    steps: List<String>
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            steps.forEachIndexed { idx, step ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary.copy(alpha = 0.9f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportTextSection(
    title: String,
    icon: ImageVector,
    accent: Color,
    body: String
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary.copy(alpha = 0.9f)
        )
    }
}
