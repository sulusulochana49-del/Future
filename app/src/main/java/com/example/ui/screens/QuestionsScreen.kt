package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.AppStrings.t
import com.example.data.content.FutureQuestionsBank
import com.example.data.content.QuestionCategory
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillChip
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonPurple

@Composable
fun Questions40Screen(
    language: AppLanguage,
    plan: FuturePlan,
    onSelectAnswer: (String, String) -> Unit,
    onOpenReports: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf(QuestionCategory.ALL) }
    val filteredQuestions = remember(selectedCategory) {
        if (selectedCategory == QuestionCategory.ALL) FutureQuestionsBank.questions
        else FutureQuestionsBank.questions.filter { it.category == selectedCategory }
    }
    val answeredCount = plan.answers.size
    val totalCount = FutureQuestionsBank.questions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("questions_40_screen")
    ) {
        SubScreenHeader(
            title = t(language, "45 Future Questions", "45 ഭാവി ചോദ്യങ്ങൾ"),
            subtitle = t(language, "$answeredCount / $totalCount answered · Auto-saved", "$answeredCount / $totalCount പൂർത്തിയാക്കി"),
            onBack = onBack
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = t(language, "Discovery Progress", "പുരോഗതി"),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                Text(
                    text = "${((answeredCount.toFloat() / totalCount) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanGlow
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { answeredCount.toFloat() / totalCount.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyanGlow,
                trackColor = GlassBorder.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(10.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QuestionCategory.entries) { cat ->
                PillChip(
                    text = cat.label(language),
                    selected = selectedCategory == cat,
                    accentColor = ElectricBlue,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredQuestions, key = { it.id }) { question ->
                val selectedOptionId = plan.answers[question.id]
                val isAnswered = selectedOptionId != null

                GlassCard(
                    highlighted = isAnswered,
                    accentColor = EmeraldSuccess,
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_${question.id}")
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
                                    if (isAnswered) EmeraldSuccess.copy(alpha = 0.2f)
                                    else NeonPurple.copy(alpha = 0.2f)
                                )
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Q${question.number} · ${question.category.label(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAnswered) EmeraldSuccess else CyanGlow
                            )
                        }
                        if (isAnswered) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Answered",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = question.prompt(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = InkPrimary
                    )

                    Spacer(Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        question.options.forEach { option ->
                            val isSelected = selectedOptionId == option.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) ElectricBlue.copy(alpha = 0.28f)
                                        else DeepSlate.copy(alpha = 0.72f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CyanGlow else GlassBorder.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectAnswer(question.id, option.id) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle
                                    else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) CyanGlow else InkSecondary,
                                    modifier = Modifier.size(18.dp).clip(CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = option.title(language),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) InkPrimary else InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                GradientPrimaryButton(
                    text = t(language, "Generate AI Report Now", "AI റിപ്പോർട്ട് തയ്യാറാക്കൂ"),
                    icon = Icons.Rounded.AutoAwesome,
                    testTag = "questions_generate_report_btn",
                    onClick = onOpenReports
                )
            }
        }
    }
}
