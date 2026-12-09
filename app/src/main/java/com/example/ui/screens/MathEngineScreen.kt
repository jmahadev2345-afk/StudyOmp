package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.DifficultyLevel
import com.example.data.MathPracticeEngine
import com.example.data.MathTopic
import com.example.data.StudyLanguage
import com.example.data.UiState
import com.example.ui.components.MathDiagramCanvas
import com.example.ui.theme.MathMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathEngineScreen(
    preferredLanguage: StudyLanguage,
    mathAiState: UiState<String>,
    onStartMathDrill: (MathTopic, DifficultyLevel, Int) -> Unit,
    onExplainMathWithAi: (String, StudyLanguage) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Drill Engine", "Equation Solver", "Formula Vault")

    var chosenTopic by remember { mutableStateOf(MathTopic.ALGEBRA) }
    var chosenDifficulty by remember { mutableStateOf(DifficultyLevel.MEDIUM) }
    var count by remember { mutableIntStateOf(5) }

    var coeffA by remember { mutableStateOf("1") }
    var coeffB by remember { mutableStateOf("-5") }
    var coeffC by remember { mutableStateOf("6") }
    var solverResult by remember {
        mutableStateOf(MathPracticeEngine.solveQuadratic(1.0, -5.0, 6.0))
    }
    var aiMathPrompt by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_math_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(MaterialTheme.shapes.large)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xEE0B0B0F), Color(0xBB0B0B0F), Color(0x550B0B0F))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "MATHEMATICS PRACTICE ENGINE",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            "Dynamic Problem Drills, Visual Geometry & Step-by-Step Solver",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFF7F4EC),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Arithmetic • Algebra • Geometry • Trigonometry • Mensuration • Statistics",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD2C9B6)
                        )
                    }
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Text("Select Math Domain", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MathTopic.entries.forEach { topic ->
                            FilterChip(
                                selected = chosenTopic == topic,
                                onClick = { chosenTopic = topic },
                                label = { Text("${topic.label} (${topic.hindiLabel})") }
                            )
                        }
                    }
                }
                if (chosenTopic.diagramType != null) {
                    item {
                        MathDiagramCanvas(diagramType = chosenTopic.diagramType!!)
                    }
                }
                item {
                    Text("Difficulty & Question Count", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { diff ->
                            FilterChip(
                                selected = chosenDifficulty == diff,
                                onClick = { chosenDifficulty = diff },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20).forEach { n ->
                            FilterChip(
                                selected = count == n,
                                onClick = { count = n },
                                label = { Text("$n Drills") }
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = { onStartMathDrill(chosenTopic, chosenDifficulty, count) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_math_drill_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Launch $count-Question Math Drill")
                    }
                }
            }

            1 -> {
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
                                "Quadratic & Linear Solver (ax² + bx + c = 0)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = coeffA,
                                    onValueChange = { coeffA = it },
                                    label = { Text("a") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = coeffB,
                                    onValueChange = { coeffB = it },
                                    label = { Text("b") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = coeffC,
                                    onValueChange = { coeffC = it },
                                    label = { Text("c") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Button(
                                onClick = {
                                    val a = coeffA.toDoubleOrNull() ?: 1.0
                                    val b = coeffB.toDoubleOrNull() ?: 0.0
                                    val c = coeffC.toDoubleOrNull() ?: 0.0
                                    solverResult = MathPracticeEngine.solveQuadratic(a, b, c)
                                },
                                modifier = Modifier.fillMaxWidth().testTag("solve_quadratic_button")
                            ) {
                                Text("Solve Step-by-Step")
                            }
                            MathDiagramCanvas(diagramType = "PARABOLA")
                            Text(
                                solverResult.equationLabel,
                                fontFamily = MathMonoFont,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(solverResult.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            solverResult.steps.forEachIndexed { idx, step ->
                                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, fontFamily = MathMonoFont)
                            }
                        }
                    }
                }

                // AI Math Solver for any problem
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI Step-by-Step Math Solver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            OutlinedTextField(
                                value = aiMathPrompt,
                                onValueChange = { aiMathPrompt = it },
                                label = { Text("Type any Algebra, Trig, Geometry, or Calculus question") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth().testTag("ai_math_input")
                            )
                            Button(
                                onClick = { onExplainMathWithAi(aiMathPrompt, preferredLanguage) },
                                enabled = aiMathPrompt.isNotBlank() && mathAiState !is UiState.Loading,
                                modifier = Modifier.fillMaxWidth().testTag("ai_math_solve_button")
                            ) {
                                Text("Solve with STUDYOMP AI")
                            }
                            when (mathAiState) {
                                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                is UiState.Streaming -> Text(mathAiState.text, style = MaterialTheme.typography.bodyMedium)
                                is UiState.Success -> if (mathAiState.data.isNotBlank()) {
                                    Text(mathAiState.data, style = MaterialTheme.typography.bodyMedium)
                                }
                                is UiState.Error -> Text(mathAiState.message, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            2 -> {
                val mathSubject = CurriculumCatalog.findSubjectById("math")
                val chapters = mathSubject?.chapters.orEmpty()
                items(chapters, key = { it.id }) { ch ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("${ch.title} (${ch.hindiTitle})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            ch.topics.flatMap { it.formulas }.forEach { formula ->
                                Text("• $formula", fontFamily = MathMonoFont, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
