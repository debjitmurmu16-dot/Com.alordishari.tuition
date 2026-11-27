package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.data.DefaultCatalog
import com.example.data.PracticeExam
import com.example.data.TestAttempt
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.MonoCodeFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.StatusBramhastraGreen
import com.example.ui.theme.StatusBramhastraGreenContainer
import com.example.ui.theme.StatusComingSoonOrange
import com.example.ui.theme.StatusErrorRed

@Composable
fun TestScreen(
    language: AppLanguage,
    onSubmitAttempt: (PracticeExam, Int, Int, Int, (TestAttempt) -> Unit) -> Unit
) {
    val strings = remember(language) { stringsFor(language) }
    var activeExam by remember { mutableStateOf<PracticeExam?>(null) }
    var submittedResult by remember { mutableStateOf<TestAttempt?>(null) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }

    if (activeExam != null) {
        val exam = activeExam!!
        BackHandler {
            activeExam = null
            submittedResult = null
            selectedAnswers.clear()
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("active_test_runner"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = {
                        activeExam = null
                        submittedResult = null
                        selectedAnswers.clear()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to tests")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exam.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            strings.scoringFormula,
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalBlue
                        )
                    }
                }
            }

            if (submittedResult != null) {
                val res = submittedResult!!
                item {
                    LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Exam Result Analysis (+4 / -1 / 0)",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright
                            )
                            Text(
                                text = "${res.score} / ${res.maxScore}",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoCodeFamily),
                                color = PureWhite
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatusBadgePill("Correct: ${res.correctCount} (+${res.correctCount * 4})", StatusBramhastraGreen, PureWhite)
                                StatusBadgePill("Wrong: ${res.wrongCount} (-${res.wrongCount})", StatusErrorRed, PureWhite)
                                StatusBadgePill("Skipped: ${res.unansweredCount} (0)", StatusComingSoonOrange, PureWhite)
                            }
                            Text(
                                "Accuracy: ${res.accuracyPercent}%  •  Saved to Cloud Progress",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            items(exam.questions, key = { it.id }) { q ->
                val chosen = selectedAnswers[q.id]
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                        q.options.forEachIndexed { idx, opt ->
                            val isSelected = chosen == idx
                            val borderColor = when {
                                submittedResult != null && idx == q.correctIndex -> StatusBramhastraGreen
                                submittedResult != null && isSelected && idx != q.correctIndex -> StatusErrorRed
                                isSelected -> RoyalBlue
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, borderColor),
                                color = if (isSelected) RoyalBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = submittedResult == null) {
                                        if (selectedAnswers[q.id] == idx) {
                                            selectedAnswers.remove(q.id) // Allow unselecting to leave unanswered (0 marks)
                                        } else {
                                            selectedAnswers[q.id] = idx
                                        }
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = if (submittedResult == null) {
                                            {
                                                if (selectedAnswers[q.id] == idx) selectedAnswers.remove(q.id)
                                                else selectedAnswers[q.id] = idx
                                            }
                                        } else null
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        if (submittedResult != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = StatusBramhastraGreenContainer
                            ) {
                                Text(
                                    text = "Explanation: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyDeep,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (submittedResult == null) {
                    Button(
                        onClick = {
                            var correct = 0
                            var wrong = 0
                            var unanswered = 0
                            exam.questions.forEach { q ->
                                val ans = selectedAnswers[q.id]
                                when {
                                    ans == null -> unanswered++
                                    ans == q.correctIndex -> correct++
                                    else -> wrong++
                                }
                            }
                            onSubmitAttempt(exam, correct, wrong, unanswered) { saved ->
                                submittedResult = saved
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_test_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.submitTest, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            activeExam = null
                            submittedResult = null
                            selectedAnswers.clear()
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Back to All Tests")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("test_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassCard(darkSurface = true, goldAccent = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (language == AppLanguage.BN) "পরীক্ষা ও মক টেস্ট সিরিজ" else "Chapter, Mock & Practice Exams",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                    Text(
                        text = strings.scoringFormula,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoCodeFamily),
                        color = GoldBright
                    )
                    Text(
                        text = "Tap an option again to leave a question unanswered (0 marks) and avoid -1 negative marking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.82f)
                    )
                }
            }
        }

        items(DefaultCatalog.defaultExams, key = { it.id }) { exam ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadgePill(exam.testType, RoyalBlue.copy(alpha = 0.14f), RoyalBlue)
                            StatusBadgePill(exam.classLevel, StatusBramhastraGreenContainer, StatusBramhastraGreen)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalBlue)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${exam.durationMinutes} min", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Text(
                        text = if (language == AppLanguage.BN) exam.bengaliTitle else exam.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${exam.questions.size} Questions  •  Max Score: ${exam.questions.size * 4}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            selectedAnswers.clear()
                            submittedResult = null
                            activeExam = exam
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldBright),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_exam_${exam.id}")
                    ) {
                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.startTest)
                    }
                }
            }
        }
    }
}
