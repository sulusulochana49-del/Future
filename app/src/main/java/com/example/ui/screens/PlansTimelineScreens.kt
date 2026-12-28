package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.AppStrings.t
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowProgressRing
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassElevated
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.RoseAlert

@Composable
fun MyPlansScreen(
    language: AppLanguage,
    plans: List<FuturePlan>,
    onSelectActive: (String) -> Unit,
    onCreatePlan: (String, Int) -> Unit,
    onDuplicatePlan: (FuturePlan) -> Unit,
    onRenamePlan: (FuturePlan, String) -> Unit,
    onDeletePlan: (String) -> Unit,
    onOpenTimeline: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<FuturePlan?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_plans_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t(language, "My Future Plans", "എന്റെ ഭാവി പ്ലാനുകൾ"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = t(
                            language,
                            "Compare & switch between multiple life visions",
                            "ഒന്നിലധികം ഭാവി പ്ലാനുകൾ സൂക്ഷിക്കുക"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        }

        item {
            GradientPrimaryButton(
                text = t(language, "Create New Future Plan", "പുതിയ പ്ലാൻ സൃഷ്ടിക്കൂ"),
                icon = Icons.Rounded.Add,
                testTag = "create_plan_button",
                onClick = { showCreateDialog = true }
            )
        }

        items(plans, key = { it.id }) { plan ->
            val careerTitle = PlanningCatalog.careerTracks
                .firstOrNull { it.id == plan.careerTrack }
                ?.title(language) ?: t(language, "Not selected yet", "തിരഞ്ഞെടുത്തിട്ടില്ല")

            GlassCard(
                highlighted = plan.active,
                accentColor = CyanGlow,
                onClick = { onSelectActive(plan.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_card_${plan.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (plan.active) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldSuccess.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = t(language, "ACTIVE", "ആക്ടീവ്"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = "${plan.targetYear}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$careerTitle · ${plan.answers.size}/45 Qs",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    GlowProgressRing(
                        progressPercent = plan.completionPercent,
                        size = 58.dp,
                        strokeWidth = 5.5.dp
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            onSelectActive(plan.id)
                            onOpenTimeline()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timeline,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = t(language, "Open Timeline", "ടൈംലൈൻ"),
                            color = CyanGlow,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Row {
                        IconButton(onClick = { renameTarget = plan }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Rename plan",
                                tint = InkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onDuplicatePlan(plan) }) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Duplicate plan",
                                tint = ElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (plans.size > 1) {
                            IconButton(onClick = { onDeletePlan(plan.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete plan",
                                    tint = RoseAlert,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PlanNameDialog(
            language = language,
            heading = t(language, "New Future Plan", "പുതിയ പ്ലാൻ"),
            initialTitle = "",
            showYear = true,
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, year ->
                onCreatePlan(title, year)
                showCreateDialog = false
            }
        )
    }

    renameTarget?.let { target ->
        PlanNameDialog(
            language = language,
            heading = t(language, "Rename Plan", "പേര് മാറ്റുക"),
            initialTitle = target.title,
            showYear = false,
            onDismiss = { renameTarget = null },
            onConfirm = { title, _ ->
                onRenamePlan(target, title)
                renameTarget = null
            }
        )
    }
}

@Composable
private fun PlanNameDialog(
    language: AppLanguage,
    heading: String,
    initialTitle: String,
    showYear: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var yearStr by remember { mutableStateOf("2035") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassElevated,
        title = { Text(heading, color = InkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(t(language, "Plan Title", "പ്ലാനിന്റെ പേര്")) },
                    placeholder = { Text(t(language, "e.g. Global AI Founder", "ഉദാ: എ.ഐ സ്റ്റാർട്ടപ്പ്")) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (showYear) {
                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(t(language, "Target Year", "ലക്ഷ്യ വർഷം")) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title, yearStr.toIntOrNull() ?: 2035) }) {
                Text(t(language, "Save", "സേവ്"), color = CyanGlow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(t(language, "Cancel", "റദ്ദാക്കുക"), color = InkSecondary)
            }
        }
    )
}

@Composable
fun FutureTimelineScreen(
    language: AppLanguage,
    plan: FuturePlan,
    onToggleMilestone: (String) -> Unit,
    onAddMilestone: (Int, String, String, String) -> Unit,
    onDeleteMilestone: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("future_timeline_screen")
    ) {
        SubScreenHeader(
            title = t(language, "Future Timeline", "ഭാവി ടൈംലൈൻ"),
            subtitle = "${plan.title} · ${plan.timeline.count { it.completed }}/${plan.timeline.size} " + t(language, "done", "പൂർത്തിയായി"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GradientPrimaryButton(
                    text = t(language, "Add Milestone", "പുതിയ ലക്ഷ്യം ചേർക്കൂ"),
                    icon = Icons.Rounded.Add,
                    testTag = "add_milestone_button",
                    onClick = { showAddDialog = true }
                )
            }

            items(plan.timeline.sortedBy { it.year }, key = { it.milestoneId }) { milestone ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 8.dp, end = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (milestone.completed) EmeraldSuccess
                                    else DeepSlate
                                )
                                .border(
                                    2.dp,
                                    if (milestone.completed) EmeraldSuccess else CyanGlow,
                                    CircleShape
                                )
                                .clickable { onToggleMilestone(milestone.milestoneId) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (milestone.completed) Icons.Rounded.CheckCircle
                                else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle milestone",
                                tint = if (milestone.completed) InkPrimary else CyanGlow,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(64.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(CyanGlow.copy(alpha = 0.7f), NeonPurple.copy(alpha = 0.35f))
                                    )
                                )
                        )
                    }

                    GlassCard(
                        highlighted = milestone.completed,
                        accentColor = if (milestone.completed) EmeraldSuccess else CyanGlow,
                        onClick = { onToggleMilestone(milestone.milestoneId) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (milestone.completed) EmeraldSuccess.copy(alpha = 0.2f)
                                        else ElectricBlue.copy(alpha = 0.2f)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${milestone.year}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (milestone.completed) EmeraldSuccess else CyanGlow
                                )
                            }
                            IconButton(onClick = { onDeleteMilestone(milestone.milestoneId) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete milestone",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (milestone.completed) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = InkPrimary
                        )
                        if (milestone.description.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = milestone.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var yearText by remember { mutableStateOf("2030") }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = GlassElevated,
            title = { Text(t(language, "Add Milestone", "പുതിയ ലക്ഷ്യം"), color = InkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(t(language, "Year", "വർഷം")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(100) },
                        label = { Text(t(language, "Title", "തലക്കെട്ട്")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it.take(240) },
                        label = { Text(t(language, "Short Note", "കുറിപ്പ്")) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddMilestone(yearText.toIntOrNull() ?: 2030, "custom", title, desc)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(t(language, "Add", "ചേർക്കുക"), color = CyanGlow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(t(language, "Cancel", "റദ്ദാക്കുക"), color = InkSecondary)
                }
            }
        )
    }
}
