package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.DifficultyLevel
import com.example.data.PracticeMode
import com.example.data.PracticeQuestion
import com.example.data.PracticeReport
import com.example.data.QuestionType
import com.example.data.StudyLanguage
import com.example.ui.PracticeSessionState
import com.example.ui.components.MathDiagramCanvas
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeZoneScreen(
    selectedClass: Int,
    selectedBoard: String,
    preferredLanguage: StudyLanguage,
    initialSubjectName: String?,
    session: PracticeSessionState,
    recentReports: List<PracticeReport>,
    onStartOffline: (String, String, PracticeMode, DifficultyLevel, QuestionType, Int) -> Unit,
    onStartAi: (Int, String, String, String, PracticeMode, DifficultyLevel, QuestionType, Int, StudyLanguage) -> Unit,
    onSelectAnswer: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onRetryQuestion: () -> Unit,
    onNextOrFinish: () -> Unit,
    onPrevious: () -> Unit,
    onRetryWrong: () -> Unit,
    onExitSession: () -> Unit
) {
    if (session.isActive) {
        BackHandler { onExitSession() }
        ActivePracticeSessionView(
            session = session,
            onSelectAnswer = onSelectAnswer,
            onCheckAnswer = onCheckAnswer,
            onRetryQuestion = onRetryQuestion,
            onNextOrFinish = onNextOrFinish,
            onPrevious = onPrevious,
            onRetryWrong = onRetryWrong,
            onExit = onExitSession
        )
        return
    }

    val subjects = CurriculumCatalog.subjectsForClass(selectedClass)
    var chosenSubject by remember(initialSubjectName) {
        mutableStateOf(
            subjects.firstOrNull {
                initialSubjectName != null && it.name.contains(initialSubjectName.substringBefore(" "), ignoreCase = true)
            } ?: subjects.first()
        )
    }
    var chosenChapter by remember(chosenSubject) {
        mutableStateOf(chosenSubject.chapters.firstOrNull()?.title ?: "Full Subject")
    }
    var chosenMode by remember { mutableStateOf(PracticeMode.CHAPTER_WISE) }
    var chosenType by remember { mutableStateOf(QuestionType.MCQ) }
    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var questionCount by remember { mutableIntStateOf(5) }
    var useAiGenerator by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Complete Practice Zone",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Dedicated practice for every subject • 12 Question Types • 8 Modes • Instant Solutions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // AI vs Curated toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("AI Smart Question Generator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Generates fresh bilingual questions tailored to Class $selectedClass ($selectedBoard)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = useAiGenerator,
                        onCheckedChange = { useAiGenerator = it },
                        modifier = Modifier.testTag("ai_practice_switch")
                    )
                }
            }
        }

        // Subject Selection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("1. Subject", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects, key = { it.id }) { subj ->
                        FilterChip(
                            selected = chosenSubject.id == subj.id,
                            onClick = {
                                chosenSubject = subj
                                chosenChapter = subj.chapters.firstOrNull()?.title ?: "Full Subject"
                            },
                            label = { Text(subj.name) }
                        )
                    }
                }
            }
        }

        // Chapter Selection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("2. Chapter / Topic", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chosenSubject.chapters.forEach { ch ->
                        FilterChip(
                            selected = chosenChapter == ch.title,
                            onClick = { chosenChapter = ch.title },
                            label = { Text(ch.title) }
                        )
                    }
                }
            }
        }

        // Practice Mode
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("3. Practice Mode", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PracticeMode.entries) { mode ->
                        FilterChip(
                            selected = chosenMode == mode,
                            onClick = { chosenMode = mode },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }
        }

        // Question Type
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("4. Question Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuestionType.entries.forEach { qt ->
                        FilterChip(
                            selected = chosenType == qt,
                            onClick = { chosenType = qt },
                            label = { Text(qt.label) }
                        )
                    }
                }
            }
        }

        // Difficulty & Count
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("5. Difficulty & Question Count", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DifficultyLevel.entries.forEach { diff ->
                        FilterChip(
                            selected = chosenDifficulty == diff,
                            onClick = { chosenDifficulty = diff },
                            label = { Text(diff.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 5, 10, 15, 20).forEach { count ->
                        FilterChip(
                            selected = questionCount == count,
                            onClick = { questionCount = count },
                            label = { Text("$count Qs") }
                        )
                    }
                }
            }
        }

        // Launch Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (useAiGenerator) {
                            onStartAi(
                                selectedClass,
                                selectedBoard,
                                chosenSubject.name,
                                chosenChapter,
                                chosenMode,
                                chosenDifficulty,
                                chosenType,
                                questionCount.coerceAtMost(10),
                                preferredLanguage
                            )
                        } else {
                            onStartOffline(
                                chosenSubject.name,
                                chosenChapter,
                                chosenMode,
                                chosenDifficulty,
                                chosenType,
                                questionCount
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("launch_practice_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (useAiGenerator) "Generate & Start Practice" else "Start Curated Practice")
                }
            }
        }

        if (recentReports.isNotEmpty()) {
            item {
                Text(
                    "Past Practice Reports",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(recentReports.take(5), key = { it.id }) { rep ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rep.subjectName} • ${rep.chapterTitle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${rep.mode} • ${rep.questionType} • ${rep.difficulty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${rep.correctCount}/${rep.totalQuestions} (${rep.accuracyPercent}%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivePracticeSessionView(
    session: PracticeSessionState,
    onSelectAnswer: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onRetryQuestion: () -> Unit,
    onNextOrFinish: () -> Unit,
    onPrevious: () -> Unit,
    onRetryWrong: () -> Unit,
    onExit: () -> Unit
) {
    if (session.isGeneratingAi) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                    "STUDYOMP AI is crafting your ${session.subjectName} practice set...",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(onClick = onExit) { Text("Cancel") }
            }
        }
        return
    }

    if (session.isCompleted) {
        PracticeReportSummaryView(
            session = session,
            onRetryWrong = onRetryWrong,
            onDone = onExit
        )
        return
    }

    val question = session.questions.getOrNull(session.currentIndex)
    if (question == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(onClick = onExit) { Text("Back to Practice Hub") }
        }
        return
    }

    val selectedAnswer = session.userAnswers[question.id].orEmpty()
    val isChecked = question.id in session.checkedQuestionIds
    val isCorrect = question.id in session.correctQuestionIds
    val aiEval = session.aiEvaluations[question.id]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Practice")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${session.subjectName} • Q${session.currentIndex + 1}/${session.questions.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${question.questionType.label} • ${question.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    "${session.correctQuestionIds.size} ✓",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { ((session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
            )
        }

        // Question Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (question.hindiPrompt.isNotBlank()) {
                        Text(
                            text = question.hindiPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (!question.diagramHint.isNullOrBlank()) {
                        MathDiagramCanvas(diagramType = question.diagramHint)
                    }
                    if (question.matchPairs.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Pairs:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                question.matchPairs.forEach { (l, r) ->
                                    Text("$l  →  $r", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Answer Input (Options or Text Field)
        item {
            if (question.options.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    question.options.forEach { option ->
                        val isSelected = selectedAnswer == option
                        val borderCol = when {
                            isChecked && option == question.correctAnswer -> EmeraldSuccess
                            isChecked && isSelected && !isCorrect -> CrimsonError
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            onClick = { if (!isChecked) onSelectAnswer(option) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, borderCol),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { if (!isChecked) onSelectAnswer(option) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(option, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = selectedAnswer,
                    onValueChange = { if (!isChecked) onSelectAnswer(it) },
                    label = { Text("Enter your answer (English or हिन्दी)") },
                    minLines = if (question.questionType == QuestionType.LONG_ANSWER) 4 else 2,
                    modifier = Modifier.fillMaxWidth().testTag("open_answer_input")
                )
            }
        }

        // Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isChecked) {
                    Button(
                        onClick = onCheckAnswer,
                        enabled = !session.isEvaluatingOpenAnswer,
                        modifier = Modifier.weight(1f).testTag("check_answer_button")
                    ) {
                        if (session.isEvaluatingOpenAnswer) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Evaluating with AI...")
                        } else {
                            Text("Check Answer")
                        }
                    }
                } else {
                    OutlinedButton(onClick = onRetryQuestion) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retry")
                    }
                    if (session.currentIndex > 0) {
                        OutlinedButton(onClick = onPrevious) { Text("Prev") }
                    }
                    Button(
                        onClick = onNextOrFinish,
                        modifier = Modifier.weight(1f).testTag("next_question_button")
                    ) {
                        Text(if (session.currentIndex == session.questions.lastIndex) "Finish & Report" else "Next")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Feedback & Step-by-Step Solution
        if (isChecked) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) EmeraldSuccess.copy(alpha = 0.14f) else CrimsonError.copy(alpha = 0.14f)
                    ),
                    border = BorderStroke(1.dp, if (isCorrect) EmeraldSuccess else CrimsonError),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) EmeraldSuccess else CrimsonError
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) "Correct Answer!" else "Needs Review",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (aiEval != null) {
                            Text(
                                "AI Score: ${aiEval.scorePercent}% • ${aiEval.feedback}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            "Correct Solution: ${question.correctAnswer}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                        if (question.solutionSteps.isNotEmpty()) {
                            Text("Step-by-Step:", style = MaterialTheme.typography.labelLarge)
                            question.solutionSteps.forEachIndexed { i, step ->
                                Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeReportSummaryView(
    session: PracticeSessionState,
    onRetryWrong: () -> Unit,
    onDone: () -> Unit
) {
    val total = session.questions.size.coerceAtLeast(1)
    val correct = session.correctQuestionIds.size
    val accuracy = ((correct.toFloat() / total.toFloat()) * 100f).toInt()
    val wrongCount = total - correct

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Icon(
                Icons.Default.WorkspacePremium,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Practice Report", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(
                "${session.subjectName} • ${session.chapterTitle}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "$accuracy%",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (accuracy >= 70) EmeraldSuccess else MaterialTheme.colorScheme.primary
                    )
                    Text("Score: $correct out of $total correct", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (session.reportSaved) "Saved to your cloud Practice Reports" else "Syncing report...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (wrongCount > 0) {
                    OutlinedButton(
                        onClick = onRetryWrong,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Retry $wrongCount Wrong")
                    }
                }
                Button(
                    onClick = onDone,
                    modifier = Modifier.weight(1f).testTag("finish_report_button")
                ) {
                    Text("Done")
                }
            }
        }
    }
}
