package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.CurriculumCatalog
import com.example.data.CurriculumSubject
import com.example.data.CustomStudyMaterial
import com.example.data.SubjectGroup
import com.example.ui.theme.MathMonoFont

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectLibraryScreen(
    selectedClass: Int,
    selectedBoard: String,
    selectedSubjectId: String?,
    customMaterials: List<CustomStudyMaterial>,
    onClassBoardChange: (Int, String) -> Unit,
    onSelectSubject: (String?, String?) -> Unit,
    onOpenPracticeForSubject: (String, String) -> Unit,
    onOpenAddMaterial: (String) -> Unit,
    onToggleBookmark: (CustomStudyMaterial) -> Unit,
    onDeleteMaterial: (String) -> Unit
) {
    val activeSubject = selectedSubjectId?.let { CurriculumCatalog.findSubjectById(it) }

    if (activeSubject != null) {
        BackHandler { onSelectSubject(null, null) }
        SubjectDetailView(
            subject = activeSubject,
            selectedClass = selectedClass,
            selectedBoard = selectedBoard,
            customMaterials = customMaterials.filter {
                it.subjectName.equals(activeSubject.name, ignoreCase = true) ||
                    it.subjectName.contains(activeSubject.name.substringBefore(" "), ignoreCase = true)
            },
            onBack = { onSelectSubject(null, null) },
            onStartPractice = { chapterTitle ->
                onOpenPracticeForSubject(activeSubject.name, chapterTitle)
            },
            onAddMaterial = { onOpenAddMaterial(activeSubject.name) },
            onToggleBookmark = onToggleBookmark,
            onDeleteMaterial = onDeleteMaterial
        )
        return
    }

    var selectedGroup by remember { mutableStateOf<SubjectGroup?>(null) }
    val subjects = CurriculumCatalog.subjectsForClass(selectedClass).filter {
        selectedGroup == null || it.group == selectedGroup
    }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Complete Subject Library",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Class 6–12 • Configurable Boards & Editable Study Materials",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { onOpenAddMaterial("Mathematics") },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_syllabus_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        // Source Attribution Transparency Banner
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Built-in topics are editable study frameworks. Always cross-verify official circulars with your NCERT, CBSE, or Bihar Board textbook, or add your own verified materials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Class 6-12 Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Select Class", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CurriculumCatalog.supportedClasses) { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { onClassBoardChange(cls, selectedBoard) },
                            label = { Text("Class $cls") }
                        )
                    }
                }
            }
        }

        // Board Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Education Board", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumCatalog.defaultBoards.forEach { board ->
                        FilterChip(
                            selected = selectedBoard == board,
                            onClick = { onClassBoardChange(selectedClass, board) },
                            label = { Text(board) }
                        )
                    }
                }
            }
        }

        // Group Filter
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("All Groups") }
                    )
                }
                items(SubjectGroup.entries) { grp ->
                    FilterChip(
                        selected = selectedGroup == grp,
                        onClick = { selectedGroup = grp },
                        label = { Text(grp.label) }
                    )
                }
            }
        }

        // Subject Cards
        items(subjects, key = { it.id }) { subject ->
            Card(
                onClick = {
                    onSelectSubject(subject.id, subject.chapters.firstOrNull()?.title)
                },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_card_${subject.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = subject.group.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${subject.chapters.size} Chapters",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "${subject.name} • ${subject.hindiName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subject.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Custom / Admin Materials Section
        if (customMaterials.isNotEmpty()) {
            item {
                Text(
                    "Your Verified & Custom Materials (${customMaterials.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(customMaterials, key = { it.id }) { mat ->
                CustomMaterialCard(
                    material = mat,
                    onToggleBookmark = { onToggleBookmark(mat) },
                    onDelete = { onDeleteMaterial(mat.id) }
                )
            }
        }
    }
}

@Composable
private fun SubjectDetailView(
    subject: CurriculumSubject,
    selectedClass: Int,
    selectedBoard: String,
    customMaterials: List<CustomStudyMaterial>,
    onBack: () -> Unit,
    onStartPractice: (String) -> Unit,
    onAddMaterial: () -> Unit,
    onToggleBookmark: (CustomStudyMaterial) -> Unit,
    onDeleteMaterial: (String) -> Unit
) {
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Library")
                    }
                    Column {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${subject.hindiName} • Class $selectedClass ($selectedBoard)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedButton(onClick = onAddMaterial) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Note")
                }
            }
        }

        items(subject.chapters, key = { it.id }) { chapter ->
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
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = chapter.hindiTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = chapter.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    chapter.topics.forEach { topic ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${topic.title} (${topic.hindiTitle})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = topic.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (topic.formulas.isNotEmpty()) {
                                    Text(
                                        "Key Formulas:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    topic.formulas.forEach { f ->
                                        Text(
                                            text = "• $f",
                                            fontFamily = MathMonoFont,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                if (topic.vocabulary.isNotEmpty()) {
                                    Text(
                                        "Bilingual Key Terms:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    topic.vocabulary.forEach { (en, hi) ->
                                        Text(
                                            text = "• $en ↔ $hi",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = chapter.sourceAttribution,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { onStartPractice(chapter.title) }) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Practice")
                        }
                    }
                }
            }
        }

        if (customMaterials.isNotEmpty()) {
            item {
                Text(
                    "Custom & Verified Additions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(customMaterials, key = { it.id }) { mat ->
                CustomMaterialCard(
                    material = mat,
                    onToggleBookmark = { onToggleBookmark(mat) },
                    onDelete = { onDeleteMaterial(mat.id) }
                )
            }
        }
    }
}

@Composable
fun CustomMaterialCard(
    material: CustomStudyMaterial,
    onToggleBookmark: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = "${material.materialType} • Class ${material.classLevel} ${material.board}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (material.bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete material",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Text(
                text = material.title + if (material.hindiTitle.isNotBlank()) " (${material.hindiTitle})" else "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${material.subjectName} › ${material.chapterTitle} › ${material.topicTitle}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = material.content,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Source: ${material.sourceLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
