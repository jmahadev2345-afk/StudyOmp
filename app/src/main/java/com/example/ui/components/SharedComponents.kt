package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.DashboardSection
import com.example.data.MaterialType
import com.example.data.StudyLanguage
import com.example.data.UserStudyProfile

@Composable
fun StudyompTopBar(
    isDarkMode: Boolean,
    notificationCount: Int,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.studyomp_icon_fg),
                        contentDescription = "STUDYOMP Logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STUDYOMP",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "LEARN • PRACTICE • MASTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("global_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Global Smart Search",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark or Light Mode",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notificationCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text(
                                            text = notificationCount.toString(),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "User Profile",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun MathDiagramCanvas(
    diagramType: String,
    modifier: Modifier = Modifier
) {
    val gold = MaterialTheme.colorScheme.primary
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    Surface(
        color = surfaceColor,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Canvas(modifier = Modifier.padding(16.dp)) {
            val w = size.width
            val h = size.height
            when (diagramType) {
                "TRIANGLE", "TRIG_TRIANGLE" -> {
                    val p1 = Offset(w * 0.22f, h * 0.85f)
                    val p2 = Offset(w * 0.78f, h * 0.85f)
                    val p3 = Offset(w * 0.22f, h * 0.15f)
                    val path = Path().apply {
                        moveTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        lineTo(p3.x, p3.y)
                        close()
                    }
                    drawPath(path, color = gold, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    drawRect(
                        color = gold,
                        topLeft = Offset(p1.x, p1.y - 18f),
                        size = Size(18f, 18f),
                        style = Stroke(width = 3f)
                    )
                    if (diagramType == "TRIG_TRIANGLE") {
                        drawArc(
                            color = gold,
                            startAngle = 180f,
                            sweepAngle = 55f,
                            useCenter = false,
                            topLeft = Offset(p2.x - 44f, p2.y - 44f),
                            size = Size(88f, 88f),
                            style = Stroke(width = 3.5f)
                        )
                    }
                }
                "CYLINDER" -> {
                    val cx = w / 2f
                    val rx = w * 0.18f
                    val ry = h * 0.13f
                    val topY = h * 0.2f
                    val botY = h * 0.8f
                    drawOval(
                        color = gold,
                        topLeft = Offset(cx - rx, topY - ry),
                        size = Size(rx * 2, ry * 2),
                        style = Stroke(width = 4.5f)
                    )
                    drawOval(
                        color = gold,
                        topLeft = Offset(cx - rx, botY - ry),
                        size = Size(rx * 2, ry * 2),
                        style = Stroke(width = 4.5f)
                    )
                    drawLine(gold, Offset(cx - rx, topY), Offset(cx - rx, botY), strokeWidth = 4.5f)
                    drawLine(gold, Offset(cx + rx, topY), Offset(cx + rx, botY), strokeWidth = 4.5f)
                    drawLine(subtle, Offset(cx, topY), Offset(cx + rx, topY), strokeWidth = 3f)
                }
                "PARABOLA" -> {
                    drawLine(subtle, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeWidth = 2.5f)
                    drawLine(subtle, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 2.5f)
                    val path = Path()
                    val steps = 40
                    for (i in 0..steps) {
                        val t = -1f + 2f * (i.toFloat() / steps)
                        val px = w * 0.5f + t * (w * 0.34f)
                        val py = h * 0.82f - (t * t) * (h * 0.68f)
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, color = gold, style = Stroke(width = 5f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

@Composable
fun CustomizeDashboardDialog(
    activeSections: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val ordered = remember {
        mutableStateListOf<String>().apply {
            addAll(activeSections)
            DashboardSection.entries.forEach { sec ->
                if (sec.key !in this) add(sec.key)
            }
        }
    }
    val enabledSet = remember {
        mutableStateListOf<String>().apply { addAll(activeSections) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Home Dashboard", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Toggle visibility and reorder your dashboard sections.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ordered.forEachIndexed { index, key ->
                    val label = DashboardSection.entries.find { it.key == key }?.label ?: key
                    val isChecked = key in enabledSet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked && key !in enabledSet) enabledSet.add(key)
                                else if (!checked && enabledSet.size > 1) enabledSet.remove(key)
                            }
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val tmp = ordered[index]
                                    ordered[index] = ordered[index - 1]
                                    ordered[index - 1] = tmp
                                }
                            },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up")
                        }
                        IconButton(
                            onClick = {
                                if (index < ordered.lastIndex) {
                                    val tmp = ordered[index]
                                    ordered[index] = ordered[index + 1]
                                    ordered[index + 1] = tmp
                                }
                            },
                            enabled = index < ordered.lastIndex
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = ordered.filter { it in enabledSet }
                    onSave(result.ifEmpty { listOf(DashboardSection.QUICK_ACCESS.key) })
                },
                modifier = Modifier.testTag("save_dashboard_layout_button")
            ) {
                Text("Save Layout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsDialog(
    profile: UserStudyProfile?,
    userEmail: String?,
    onDismiss: () -> Unit,
    onUpdateClassBoard: (Int, String) -> Unit,
    onUpdateGoals: (Int, Int, StudyLanguage) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedClass by remember(profile) { mutableIntStateOf(profile?.selectedClass ?: 10) }
    var selectedBoard by remember(profile) { mutableStateOf(profile?.selectedBoard ?: "NCERT") }
    var customBoard by remember { mutableStateOf("") }
    var goalMinutes by remember(profile) { mutableStateOf((profile?.dailyGoalMinutes ?: 45).toString()) }
    var goalQuestions by remember(profile) { mutableStateOf((profile?.dailyGoalQuestions ?: 20).toString()) }
    var language by remember(profile) {
        mutableStateOf(
            StudyLanguage.entries.firstOrNull { it.code == profile?.preferredLanguage }
                ?: StudyLanguage.BILINGUAL
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Learner Profile & Goals") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${profile?.displayName ?: "Scholar"} ${if (!userEmail.isNullOrBlank()) "• $userEmail" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text("Class Level (6–12)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurriculumCatalog.supportedClasses.forEach { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { selectedClass = cls },
                            label = { Text("Class $cls") }
                        )
                    }
                }

                Text("Education Board", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurriculumCatalog.defaultBoards.forEach { board ->
                        FilterChip(
                            selected = selectedBoard == board,
                            onClick = { selectedBoard = board },
                            label = { Text(board) }
                        )
                    }
                }
                OutlinedTextField(
                    value = customBoard,
                    onValueChange = {
                        customBoard = it
                        if (it.isNotBlank()) selectedBoard = it.trim()
                    },
                    label = { Text("Or enter custom board name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Preferred Language", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudyLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang.label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goalMinutes,
                        onValueChange = { v -> goalMinutes = v.filter { it.isDigit() } },
                        label = { Text("Daily Mins") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = goalQuestions,
                        onValueChange = { v -> goalQuestions = v.filter { it.isDigit() } },
                        label = { Text("Daily Qs") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdateClassBoard(selectedClass, selectedBoard)
                    val mins = goalMinutes.toIntOrNull()?.coerceIn(5, 360) ?: 45
                    val qs = goalQuestions.toIntOrNull()?.coerceIn(5, 200) ?: 20
                    onUpdateGoals(mins, qs, language)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun NotificationsDialog(
    profile: UserStudyProfile?,
    recentTestCount: Int,
    onDismiss: () -> Unit
) {
    val solved = profile?.questionsSolvedToday ?: 0
    val goalQ = profile?.dailyGoalQuestions ?: 20
    val streak = profile?.streakDays ?: 1
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Study Notifications") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NotificationItem(
                    title = "Daily Practice Target",
                    body = if (solved >= goalQ) {
                        "Goal achieved! You solved $solved/$goalQ questions today."
                    } else {
                        "${goalQ - solved} questions remaining to complete today's goal."
                    }
                )
                NotificationItem(
                    title = "$streak-Day Study Streak",
                    body = "Keep practicing daily in Mathematics, Science, or Languages to build mastery."
                )
                NotificationItem(
                    title = "Saved Progress Sync",
                    body = "$recentTestCount practice test report(s) safely backed up to your Google cloud profile."
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Got it") }
        }
    )
}

@Composable
private fun NotificationItem(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMaterialDialog(
    defaultClass: Int,
    defaultBoard: String,
    defaultSubject: String,
    onDismiss: () -> Unit,
    onAdd: (
        board: String,
        classLevel: Int,
        subjectName: String,
        chapterTitle: String,
        topicTitle: String,
        materialType: MaterialType,
        title: String,
        hindiTitle: String,
        content: String,
        sourceLabel: String
    ) -> Unit
) {
    var board by remember { mutableStateOf(defaultBoard) }
    var classLevel by remember { mutableIntStateOf(defaultClass) }
    var subjectName by remember { mutableStateOf(defaultSubject) }
    var chapterTitle by remember { mutableStateOf("") }
    var topicTitle by remember { mutableStateOf("") }
    var materialType by remember { mutableStateOf(MaterialType.NOTE) }
    var title by remember { mutableStateOf("") }
    var hindiTitle by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var sourceLabel by remember { mutableStateOf("Verified Teacher / Textbook Reference") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Syllabus / Study Material")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Material Type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MaterialType.entries.forEach { mt ->
                        FilterChip(
                            selected = materialType == mt,
                            onClick = { materialType = mt },
                            label = { Text(mt.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = board,
                        onValueChange = { board = it },
                        label = { Text("Board") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = classLevel.toString(),
                        onValueChange = { v -> v.toIntOrNull()?.let { classLevel = it.coerceIn(6, 12) } },
                        label = { Text("Class (6-12)") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chapterTitle,
                    onValueChange = { chapterTitle = it },
                    label = { Text("Chapter Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topicTitle,
                    onValueChange = { topicTitle = it },
                    label = { Text("Topic Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("material_title_input")
                )
                OutlinedTextField(
                    value = hindiTitle,
                    onValueChange = { hindiTitle = it },
                    label = { Text("Hindi Title (हिन्दी शीर्षक - optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes / Formula / Definition / PDF Link") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("material_content_input")
                )
                OutlinedTextField(
                    value = sourceLabel,
                    onValueChange = { sourceLabel = it },
                    label = { Text("Verified Source Attribution") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        board,
                        classLevel,
                        subjectName,
                        chapterTitle.ifBlank { "Custom Chapter" },
                        topicTitle.ifBlank { "Core Topic" },
                        materialType,
                        title,
                        hindiTitle,
                        content,
                        sourceLabel
                    )
                    onDismiss()
                },
                enabled = title.isNotBlank() && content.isNotBlank(),
                modifier = Modifier.testTag("submit_material_button")
            ) {
                Text("Save Material")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
