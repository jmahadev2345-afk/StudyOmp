package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.data.AiSavedResource
import com.example.data.CustomStudyMaterial
import com.example.data.PracticeReport
import com.example.data.SearchHistoryEntry
import com.example.data.StudyLanguage
import com.example.data.UiState
import com.example.ui.ChatTurn
import com.example.ui.GlobalSearchResult
import com.example.ui.SearchDestination

@Composable
fun GlobalSmartSearchScreen(
    customMaterials: List<CustomStudyMaterial>,
    reports: List<PracticeReport>,
    aiNotes: List<AiSavedResource>,
    searchHistory: List<SearchHistoryEntry>,
    onSearch: (String, String, List<CustomStudyMaterial>, List<PracticeReport>, List<AiSavedResource>) -> List<GlobalSearchResult>,
    onRecordHistory: (String, String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onNavigateResult: (SearchDestination) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf(
        "All", "Subjects", "Chapters", "Topics", "Questions",
        "Formulas", "Notes", "Homework", "PDFs", "Tests", "Vocabulary", "AI Resources"
    )
    val suggestions = listOf(
        "Quadratic", "त्रिकोणमिति", "Ohm's Law", "संधि", "Photosynthesis", "Constitution", "Binary", "Pythagoras"
    )

    val results = remember(query, selectedCategory, customMaterials, reports, aiNotes) {
        onSearch(query, selectedCategory, customMaterials, reports, aiNotes)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    "Global Smart Search (EN / हिन्दी)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search subjects, formulas, हिन्दी, notes, tests...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("global_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (query.isBlank()) {
            item {
                Text("Smart Suggestions (English & हिन्दी)", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { sug ->
                        AssistChip(
                            onClick = {
                                query = sug
                                onRecordHistory(sug, selectedCategory)
                            },
                            label = { Text(sug) }
                        )
                    }
                }
            }

            if (searchHistory.isNotEmpty()) {
                item {
                    Text("Recent Searches", style = MaterialTheme.typography.labelLarge)
                }
                items(searchHistory, key = { it.id }) { hist ->
                    Surface(
                        onClick = { query = hist.query },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hist.query, style = MaterialTheme.typography.bodyMedium)
                                Text(hist.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteHistory(hist.id) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove history", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${results.size} instant result(s)", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = { onRecordHistory(query, selectedCategory) }) {
                        Text("Save to History")
                    }
                }
            }

            if (results.isEmpty()) {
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
                            Text("No local matches for \"$query\"", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Try searching a broader term like 'Algebra', 'Motion', 'संधि', or ask STUDYOMP AI directly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    onRecordHistory(query, selectedCategory)
                                    onNavigateResult(SearchDestination.AskAiQuery(query))
                                }
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ask STUDYOMP AI about \"$query\"")
                            }
                        }
                    }
                }
            } else {
                items(results, key = { it.id }) { res ->
                    Card(
                        onClick = {
                            onRecordHistory(query, selectedCategory)
                            onNavigateResult(res.destination)
                        },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = res.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(res.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(res.sourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiTutorScreen(
    turns: List<ChatTurn>,
    streamingState: UiState<String>,
    savedNotes: List<AiSavedResource>,
    preferredLanguage: StudyLanguage,
    onSendPrompt: (String, String, StudyLanguage) -> Unit,
    onSaveNote: (ChatTurn, String, StudyLanguage) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var subjectHint by remember { mutableStateOf("Mathematics") }
    var lastUserPrompt by remember { mutableStateOf("") }

    val quickPrompts = listOf(
        "Explain Quadratic Formula in English & Hindi",
        "Give 5 key points on Ohm's Law",
        "Translate: 'परिश्रम सफलता की कुंजी है' & explain grammar",
        "Create revision flashcards for Trigonometry identities"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("STUDYOMP AI Tutor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Bilingual Doubt Solver • Homework Help • Concept Summaries",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Mathematics", "Physics", "Chemistry", "Biology", "English", "Hindi", "Social Science")) { subj ->
                FilterChip(
                    selected = subjectHint == subj,
                    onClick = { subjectHint = subj },
                    label = { Text(subj) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { qp ->
                AssistChip(
                    onClick = {
                        lastUserPrompt = qp
                        onSendPrompt(qp, subjectHint, preferredLanguage)
                    },
                    label = { Text(qp, maxLines = 1) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(turns) { turn ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (turn.isUser) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (turn.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (turn.isUser) "You (${turn.subjectHint})" else "STUDYOMP AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!turn.isUser) {
                                IconButton(
                                    onClick = { onSaveNote(turn, lastUserPrompt, preferredLanguage) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.BookmarkAdd,
                                        contentDescription = "Save AI Note",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Text(turn.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (streamingState is UiState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Thinking...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (streamingState is UiState.Streaming) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = streamingState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else if (streamingState is UiState.Error) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = streamingState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (savedNotes.isNotEmpty()) {
                item {
                    Text(
                        "Saved AI Learning Notes (${savedNotes.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(savedNotes.take(3), key = { it.id }) { note ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(note.responseText, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask any doubt in English or हिन्दी...") },
                modifier = Modifier.weight(1f).testTag("ai_tutor_input"),
                maxLines = 3
            )
            Button(
                onClick = {
                    val prompt = input.trim()
                    if (prompt.isNotBlank()) {
                        lastUserPrompt = prompt
                        input = ""
                        onSendPrompt(prompt, subjectHint, preferredLanguage)
                    }
                },
                enabled = input.isNotBlank() && streamingState !is UiState.Loading,
                modifier = Modifier.height(54.dp).testTag("ai_tutor_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}
