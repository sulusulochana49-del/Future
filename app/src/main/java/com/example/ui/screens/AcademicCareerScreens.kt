package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.AppStrings.t
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillChip
import com.example.ui.components.SectionLabel
import com.example.ui.components.SelectableOptionCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TenthClassPlanningScreen(
    language: AppLanguage,
    plan: FuturePlan,
    onUpdatePlan: ((FuturePlan) -> FuturePlan) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().testTag("tenth_planning_screen")) {
        SubScreenHeader(
            title = t(language, "10th Class Planning", "പത്താം ക്ലാസ് പ്ലാനിംഗ്"),
            subtitle = t(language, "Lock in your board, stream & target score", "ബോർഡ്, സ്ട്രീം, ലക്ഷ്യ മാർക്ക്"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionLabel(t(language, "Select Your Board", "ബോർഡ് തിരഞ്ഞെടുക്കൂ"), CyanGlow)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.tenthBoards.forEach { board ->
                        PillChip(
                            text = board.title(language),
                            selected = plan.tenthBoard == board.id,
                            accentColor = CyanGlow,
                            onClick = { onUpdatePlan { it.copy(tenthBoard = board.id) } }
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = t(language, "Target Board Score", "ലക്ഷ്യ ബോർഡ് സ്കോർ"),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = "${plan.tenthTargetScore}%",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSuccess
                        )
                    }
                    Slider(
                        value = plan.tenthTargetScore.toFloat(),
                        onValueChange = { value ->
                            onUpdatePlan { it.copy(tenthTargetScore = value.toInt()) }
                        },
                        valueRange = 60f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = CyanGlow,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = GlassBorder
                        )
                    )
                    Text(
                        text = t(language, "Aim high — great streams open early doors!", "ഉയർന്ന മാർക്ക് മികച്ച അവസരങ്ങൾ തുറക്കും."),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            item {
                SectionLabel(t(language, "Choose Post-10th Stream", "പ്ലസ് ടു സ്ട്രീം തിരഞ്ഞെടുക്കൂ"), NeonPurple)
            }

            items(PlanningCatalog.tenthStreams, key = { it.id }) { stream ->
                SelectableOptionCard(
                    title = stream.title(language),
                    subtitle = stream.subtitle(language),
                    tag = stream.tag(language),
                    icon = Icons.Rounded.MenuBook,
                    selected = plan.tenthStream == stream.id,
                    accentColor = CyanGlow,
                    onClick = { onUpdatePlan { it.copy(tenthStream = stream.id) } }
                )
            }

            item {
                SectionLabel(t(language, "Favorite Focus Subjects", "ഇഷ്ടപ്പെട്ട വിഷയങ്ങൾ"), ElectricBlue)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.tenthSubjects.forEach { subj ->
                        val isSelected = plan.tenthSubjects.contains(subj.id)
                        PillChip(
                            text = subj.title(language),
                            selected = isSelected,
                            accentColor = NeonPurple,
                            onClick = {
                                onUpdatePlan { p ->
                                    val updated = if (isSelected) p.tenthSubjects - subj.id
                                    else (p.tenthSubjects + subj.id).take(10)
                                    p.copy(tenthSubjects = updated)
                                }
                            }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                GradientPrimaryButton(
                    text = t(language, "Next: Education Selection", "അടുത്തത്: വിദ്യാഭ്യാസം"),
                    icon = Icons.Rounded.School,
                    testTag = "tenth_next_button",
                    onClick = onNext
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationSelectionScreen(
    language: AppLanguage,
    plan: FuturePlan,
    onUpdatePlan: ((FuturePlan) -> FuturePlan) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize().testTag("education_selection_screen")) {
        SubScreenHeader(
            title = t(language, "Education Selection", "വിദ്യാഭ്യാസ തിരഞ്ഞെടുപ്പ്"),
            subtitle = t(language, "Degrees, global destinations & exams", "ഡിഗ്രി, പഠന സ്ഥലം, പരീക്ഷ"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionLabel(t(language, "Degree / Pathway", "ഡിഗ്രി / പഠനപാത"), ElectricBlue)
            }
            items(PlanningCatalog.educationPaths, key = { it.id }) { edu ->
                SelectableOptionCard(
                    title = edu.title(language),
                    subtitle = edu.subtitle(language),
                    icon = Icons.Rounded.School,
                    selected = plan.educationPath == edu.id,
                    accentColor = ElectricBlue,
                    onClick = { onUpdatePlan { it.copy(educationPath = edu.id) } }
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel(t(language, "Preferred Study Destination", "പഠിക്കാൻ ആഗ്രഹിക്കുന്ന സ്ഥലം"), CyanGlow)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.educationRegions.forEach { region ->
                        PillChip(
                            text = region.title(language),
                            selected = plan.educationRegion == region.id,
                            accentColor = CyanGlow,
                            onClick = { onUpdatePlan { it.copy(educationRegion = region.id) } }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel(t(language, "Target Entrance Exam", "ലക്ഷ്യ പ്രവേശന പരീക്ഷ"), NeonPurple)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.entranceExams.forEach { exam ->
                        PillChip(
                            text = exam.title(language),
                            selected = plan.entranceExam == exam.id,
                            accentColor = NeonPurple,
                            onClick = { onUpdatePlan { it.copy(entranceExam = exam.id) } }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel(t(language, "Learning Style", "പഠന ശൈലി"), EmeraldSuccess)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanningCatalog.learningModes.forEach { mode ->
                        PillChip(
                            text = mode.title(language),
                            selected = plan.learningMode == mode.id,
                            accentColor = EmeraldSuccess,
                            onClick = { onUpdatePlan { it.copy(learningMode = mode.id) } }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                GradientPrimaryButton(
                    text = t(language, "Next: Career Selection", "അടുത്തത്: കരിയർ"),
                    icon = Icons.Rounded.WorkOutline,
                    testTag = "edu_next_button",
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
fun CareerSelectionScreen(
    language: AppLanguage,
    plan: FuturePlan,
    onUpdatePlan: ((FuturePlan) -> FuturePlan) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var focusText by remember(plan.id) { mutableStateOf(plan.careerFocus) }

    Column(modifier = Modifier.fillMaxSize().testTag("career_selection_screen")) {
        SubScreenHeader(
            title = t(language, "Career Selection", "കരിയർ തിരഞ്ഞെടുപ്പ്"),
            subtitle = t(language, "12 high-impact future career paths", "ഭാവിയിലെ 12 മികച്ച കരിയർ മേഖലകൾ"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = t(language, "Your Specialization / Dream Role Note", "നിങ്ങളുടെ സ്വപ്ന റോൾ കുറിപ്പ്"),
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanGlow
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = focusText,
                        onValueChange = {
                            focusText = it.take(100)
                            onUpdatePlan { p -> p.copy(careerFocus = focusText) }
                        },
                        placeholder = {
                            Text(t(language, "e.g. Build AI healthcare robots", "ഉദാ: എ.ഐ ഹെൽത്ത്കെയർ റോബോട്ടിക്സ്"))
                        },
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

            items(PlanningCatalog.careerTracks, key = { it.id }) { track ->
                SelectableOptionCard(
                    title = track.title(language),
                    subtitle = "${track.subtitle(language)} · ${track.salaryBand}",
                    tag = track.growthTag(language),
                    icon = Icons.Rounded.WorkOutline,
                    selected = plan.careerTrack == track.id,
                    accentColor = NeonPurple,
                    onClick = { onUpdatePlan { it.copy(careerTrack = track.id) } }
                )
            }

            item {
                Spacer(Modifier.height(6.dp))
                GradientPrimaryButton(
                    text = t(language, "Next: 45 Future Questions", "അടുത്തത്: 45 ചോദ്യങ്ങൾ"),
                    icon = Icons.Rounded.AutoAwesome,
                    testTag = "career_next_button",
                    onClick = onNext
                )
            }
        }
    }
}
