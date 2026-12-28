package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.AppStrings.t
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.UserProfile
import com.example.ui.SubScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowProgressRing
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionLabel
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MagentaSpark
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VoidBlack

@Composable
fun DashboardScreen(
    language: AppLanguage,
    isGuest: Boolean,
    profile: UserProfile?,
    activePlan: FuturePlan?,
    totalPlans: Int,
    latestReport: FutureReport?,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onOpenReports: () -> Unit,
    onOpenPlans: () -> Unit
) {
    val userName = profile?.fullName?.ifBlank { t(language, "Explorer", "സുഹൃത്ത്") }
        ?: t(language, "Explorer", "സുഹൃത്ത്")
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_dashboard_banner) else null
    val completion = activePlan?.completionPercent ?: 0
    val answered = activePlan?.answers?.size ?: 0
    val careerTitle = PlanningCatalog.careerTracks
        .firstOrNull { it.id == activePlan?.careerTrack }
        ?.title(language) ?: t(language, "Explore Careers", "കരിയർ തിരഞ്ഞെടുക്കൂ")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = t(language, "Hello, $userName", "നമസ്കാരം, $userName"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isGuest) Icons.Rounded.PhoneAndroid else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (isGuest) AmberGold else EmeraldSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isGuest) t(language, "Guest Mode · Local", "ഗസ്റ്റ് മോഡ് · ലോക്കൽ")
                            else t(language, "Cloud Synced · Google", "ക്ലൗഡ് സിങ്ക് · Google"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isGuest) AmberGold else EmeraldSuccess
                        )
                    }
                }
                LanguageTogglePill(language = language, onToggle = onLanguageChange)
            }
        }

        // Hero Banner Card with Active Plan Progress Ring
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenPlans() }
                    .testTag("dashboard_hero_card")
            ) {
                AsyncImage(
                    model = R.drawable.img_dashboard_banner,
                    contentDescription = "Future horizon banner",
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VoidBlack.copy(alpha = 0.90f),
                                    VoidBlack.copy(alpha = 0.62f),
                                    VoidBlack.copy(alpha = 0.40f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CyanGlow.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = t(
                                    language,
                                    "ACTIVE PLAN · ${activePlan?.targetYear ?: 2035}",
                                    "ആക്ടീവ് പ്ലാൻ · ${activePlan?.targetYear ?: 2035}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activePlan?.title ?: t(language, "My 2035 Vision", "എന്റെ 2035 സ്വപ്നം"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = careerTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = t(language, "$totalPlans saved plan(s) · Tap to switch", "$totalPlans പ്ലാൻ · മാറ്റാൻ ടാപ്പ് ചെയ്യൂ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanGlow.copy(alpha = 0.9f)
                        )
                    }
                    GlowProgressRing(
                        progressPercent = completion,
                        size = 76.dp,
                        strokeWidth = 7.dp,
                        label = t(language, "Ready", "തയ്യാർ")
                    )
                }
            }
        }

        // Quick Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = t(language, "Questions", "ചോദ്യങ്ങൾ"),
                    value = "$answered/45",
                    accent = CyanGlow,
                    onClick = { onOpenSubScreen(SubScreen.QUESTIONS_40) },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = t(language, "Target/mo", "ലക്ഷ്യ വരുമാനം"),
                    value = "₹${activePlan?.financial?.monthlyIncomeLakhs ?: 3}L",
                    accent = EmeraldSuccess,
                    onClick = { onOpenSubScreen(SubScreen.FINANCIAL_GOALS) },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = t(language, "Milestones", "ലക്ഷ്യങ്ങൾ"),
                    value = "${activePlan?.timeline?.count { it.completed } ?: 0}/${activePlan?.timeline?.size ?: 0}",
                    accent = NeonPurple,
                    onClick = { onOpenSubScreen(SubScreen.FUTURE_TIMELINE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // AI Report Callout
        item {
            GlassCard(
                highlighted = true,
                accentColor = NeonPurple,
                onClick = onOpenReports,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_ai_report_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, NeonPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (latestReport != null) latestReport.visionTitle
                            else t(language, "Generate AI Future Report", "AI ഫ്യൂച്ചർ റിപ്പോർട്ട് തയ്യാറാക്കൂ"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (latestReport != null) t(
                                language,
                                "Readiness ${latestReport.readinessScore}% · Tap to view or regenerate",
                                "തയ്യാറെടുപ്പ് ${latestReport.readinessScore}% · കാണാൻ ടാപ്പ് ചെയ്യൂ"
                            ) else t(
                                language,
                                "Personalized roadmap powered by Gemini AI",
                                "നിങ്ങളുടെ പ്ലാൻ അടിസ്ഥാനമാക്കി വ്യക്തിഗത റിപ്പോർട്ട്"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 2
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = CyanGlow
                    )
                }
            }
        }

        // Quick Launch Grid
        item {
            SectionLabel(
                text = t(language, "Build Your Future Map", "ഭാവി പ്ലാൻ ചെയ്യൂ"),
                accent = CyanGlow
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleCard(
                        icon = Icons.Rounded.MenuBook,
                        title = t(language, "10th Class Plan", "10-ാം ക്ലാസ് പ്ലാൻ"),
                        subtitle = t(language, "Stream & Board", "സ്ട്രീം & ബോർഡ്"),
                        accent = CyanGlow,
                        onClick = { onOpenSubScreen(SubScreen.TENTH_PLANNING) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleCard(
                        icon = Icons.Rounded.School,
                        title = t(language, "Education", "വിദ്യാഭ്യാസം"),
                        subtitle = t(language, "Degrees & Exams", "ഡിഗ്രി & പരീക്ഷ"),
                        accent = ElectricBlue,
                        onClick = { onOpenSubScreen(SubScreen.EDUCATION_SELECTION) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleCard(
                        icon = Icons.Rounded.WorkOutline,
                        title = t(language, "Career Track", "കരിയർ"),
                        subtitle = t(language, "12+ Future Roles", "12+ മേഖലകൾ"),
                        accent = NeonPurple,
                        onClick = { onOpenSubScreen(SubScreen.CAREER_SELECTION) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleCard(
                        icon = Icons.Rounded.Psychology,
                        title = t(language, "45 Questions", "45 ചോദ്യങ്ങൾ"),
                        subtitle = t(language, "$answered answered", "$answered പൂർത്തിയാക്കി"),
                        accent = MagentaSpark,
                        onClick = { onOpenSubScreen(SubScreen.QUESTIONS_40) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickModuleCard(
                        icon = Icons.Rounded.HomeWork,
                        title = t(language, "Dream Lifestyle", "സ്വപ്ന ജീവിതം"),
                        subtitle = t(language, "City, Home, Travel", "നഗരം, വീട്, യാത്ര"),
                        accent = AmberGold,
                        onClick = { onOpenSubScreen(SubScreen.DREAM_LIFESTYLE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickModuleCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = t(language, "Financial Goals", "സാമ്പത്തിക ലക്ഷ്യം"),
                        subtitle = t(language, "Wealth & Savings", "വരുമാനം & നിക്ഷേപം"),
                        accent = EmeraldSuccess,
                        onClick = { onOpenSubScreen(SubScreen.FINANCIAL_GOALS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Timeline Shortcut Card
        item {
            GlassCard(
                onClick = { onOpenSubScreen(SubScreen.FUTURE_TIMELINE) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timeline,
                        contentDescription = null,
                        tint = CyanGlow,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t(language, "Future Timeline", "ഭാവി ടൈംലൈൻ"),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        val done = activePlan?.timeline?.count { it.completed } ?: 0
                        val total = (activePlan?.timeline?.size ?: 0).coerceAtLeast(1)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { done.toFloat() / total.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyanGlow,
                            trackColor = GlassBorder.copy(alpha = 0.5f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickModuleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
