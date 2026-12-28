package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.ui.SubScreen
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MagentaSpark
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VoidBlack

private data class ExploreModuleItem(
    val subScreen: SubScreen,
    val icon: ImageVector,
    val titleEn: String,
    val titleMl: String,
    val descEn: String,
    val descMl: String,
    val statusText: String,
    val accent: Color
)

@Composable
fun ExploreScreen(
    language: AppLanguage,
    activePlan: FuturePlan?,
    onOpenSubScreen: (SubScreen) -> Unit
) {
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_explore_banner) else null
    val modules = listOf(
        ExploreModuleItem(
            SubScreen.TENTH_PLANNING,
            Icons.Rounded.MenuBook,
            "10th Class Future Planning",
            "പത്താം ക്ലാസ് ഭാവി പ്ലാനിംഗ്",
            "Choose board, post-10th stream, target score & subjects",
            "ബോർഡ്, സ്ട്രീം, ലക്ഷ്യ മാർക്ക്, വിഷയങ്ങൾ",
            if (!activePlan?.tenthStream.isNullOrBlank()) t(language, "Configured", "പൂർത്തിയായി") else t(language, "Start", "തുടങ്ങുക"),
            CyanGlow
        ),
        ExploreModuleItem(
            SubScreen.EDUCATION_SELECTION,
            Icons.Rounded.School,
            "Education Selection",
            "വിദ്യാഭ്യാസ തിരഞ്ഞെടുപ്പ്",
            "Degrees, study destination, entrance exams & style",
            "ഡിഗ്രി, പഠന സ്ഥലം, പ്രവേശന പരീക്ഷകൾ",
            if (!activePlan?.educationPath.isNullOrBlank()) t(language, "Configured", "പൂർത്തിയായി") else t(language, "Start", "തുടങ്ങുക"),
            ElectricBlue
        ),
        ExploreModuleItem(
            SubScreen.CAREER_SELECTION,
            Icons.Rounded.WorkOutline,
            "Career Selection",
            "കരിയർ തിരഞ്ഞെടുപ്പ്",
            "Explore 12+ high-growth futuristic careers & salaries",
            "12+ ആധുനിക കരിയറുകളും ശമ്പള സാധ്യതകളും",
            if (!activePlan?.careerTrack.isNullOrBlank()) t(language, "Selected", "തിരഞ്ഞെടുത്തു") else t(language, "Explore", "കാണുക"),
            NeonPurple
        ),
        ExploreModuleItem(
            SubScreen.QUESTIONS_40,
            Icons.Rounded.Psychology,
            "40+ Future Questions",
            "45 ഭാവി ചോദ്യങ്ങൾ",
            "Deep self-discovery across 5 life pillars (45 Qs)",
            "5 വിഭാഗങ്ങളിലായി 45 വ്യക്തിത്വ ചോദ്യങ്ങൾ",
            "${activePlan?.answers?.size ?: 0}/45",
            MagentaSpark
        ),
        ExploreModuleItem(
            SubScreen.DREAM_LIFESTYLE,
            Icons.Rounded.HomeWork,
            "Dream Lifestyle Planner",
            "സ്വപ്ന ജീവിതശൈലി",
            "City, home type, vehicle, travel & daily wellness",
            "നഗരം, വീട്, വാഹനം, യാത്ര, ആരോഗ്യം",
            t(language, "Customize", "മാറ്റുക"),
            AmberGold
        ),
        ExploreModuleItem(
            SubScreen.FINANCIAL_GOALS,
            Icons.Rounded.AccountBalanceWallet,
            "Financial Goals",
            "സാമ്പത്തിക ലക്ഷ്യങ്ങൾ",
            "Income targets, savings rate & wealth curve chart",
            "വരുമാനം, സമ്പാദ്യം, വളർച്ചാ ഗ്രാഫ്",
            "₹${activePlan?.financial?.monthlyIncomeLakhs ?: 3}L/mo",
            EmeraldSuccess
        ),
        ExploreModuleItem(
            SubScreen.FUTURE_TIMELINE,
            Icons.Rounded.Timeline,
            "Future Timeline",
            "ഭാവി ടൈംലൈൻ",
            "Year-by-year milestones with live completion checks",
            "വർഷം തിരിച്ചുള്ള ലക്ഷ്യങ്ങൾ",
            "${activePlan?.timeline?.size ?: 0} " + t(language, "steps", "ഘട്ടം"),
            CyanGlow
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("explore_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = t(language, "Explore Modules", "പ്ലാനിംഗ് മൊഡ്യൂളുകൾ"),
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = t(
                    language,
                    "Step into each portal to shape your complete Future Map",
                    "ഓരോ വിഭാഗവും പൂർത്തിയാക്കി നിങ്ങളുടെ ഭാവി രൂപകൽപ്പന ചെയ്യൂ"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_explore_banner,
                    contentDescription = "Futuristic pathway portals",
                    placeholder = previewBanner,
                    error = previewBanner,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, VoidBlack.copy(alpha = 0.78f))
                            )
                        )
                )
                Text(
                    text = t(language, "7 Interactive Blueprints · Auto-Saved", "7 ഇന്ററാക്ടീവ് വിഭാഗങ്ങൾ · ഓട്ടോ-സേവ്"),
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanGlow,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                )
            }
        }

        items(modules.size) { index ->
            val item = modules[index]
            GlassCard(
                onClick = { onOpenSubScreen(item.subScreen) },
                cornerRadius = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_item_${item.subScreen.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(item.accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.MALAYALAM) item.titleMl else item.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.MALAYALAM) item.descMl else item.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(item.accent.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = item.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.accent,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
