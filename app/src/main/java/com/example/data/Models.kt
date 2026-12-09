package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StudyLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी"),
    BILINGUAL("BILINGUAL", "English + हिन्दी")
}

enum class MaterialType(val code: String, val label: String, val hindiLabel: String) {
    SYLLABUS_CHAPTER("SYLLABUS_CHAPTER", "Syllabus Chapter", "पाठ्यक्रम अध्याय"),
    NOTE("NOTE", "Study Note", "अध्ययन नोट्स"),
    FORMULA("FORMULA", "Formula", "सूत्र"),
    DEFINITION("DEFINITION", "Definition", "परिभाषा"),
    HOMEWORK("HOMEWORK", "Homework", "गृहकार्य"),
    VOCABULARY("VOCABULARY", "Vocabulary", "शब्दावली"),
    PDF_REF("PDF_REF", "Verified Document", "सत्यापित दस्तावेज़")
}

enum class DashboardSection(val key: String, val label: String) {
    CONTINUE_LEARNING("CONTINUE_LEARNING", "Continue Learning"),
    RECENT_SUBJECTS("RECENT_SUBJECTS", "Recently Studied Subjects"),
    DAILY_PRACTICE("DAILY_PRACTICE", "Daily Practice"),
    DAILY_GOAL("DAILY_GOAL", "Daily Study Goal"),
    RECENT_TESTS("RECENT_TESTS", "Recent Tests"),
    PROGRESS_OVERVIEW("PROGRESS_OVERVIEW", "Progress Overview"),
    QUICK_ACCESS("QUICK_ACCESS", "Quick Access Grid")
}

@Keep
@IgnoreExtraProperties
data class UserStudyProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Scholar",
    val selectedClass: Int = 10,
    val selectedBoard: String = "NCERT",
    val dailyGoalMinutes: Int = 45,
    val dailyGoalQuestions: Int = 20,
    val minutesStudiedToday: Int = 0,
    val questionsSolvedToday: Int = 0,
    val streakDays: Int = 1,
    val preferredLanguage: String = StudyLanguage.BILINGUAL.code,
    val darkThemePreferred: Boolean = true,
    val dashboardSections: List<String> = DashboardSection.entries.map { it.key },
    val lastStudiedSubjectId: String? = null,
    val lastStudiedChapterTitle: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomStudyMaterial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val board: String = "NCERT",
    val classLevel: Int = 10,
    val subjectName: String = "",
    val chapterTitle: String = "",
    val topicTitle: String = "",
    val materialType: String = MaterialType.NOTE.code,
    val title: String = "",
    val hindiTitle: String = "",
    val content: String = "",
    val sourceLabel: String = "User Verified Study Material",
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectName: String = "",
    val chapterTitle: String = "",
    val mode: String = "Chapter-wise Practice",
    val difficulty: String = "Medium",
    val questionType: String = "MCQ",
    val totalQuestions: Int = 5,
    val correctCount: Int = 0,
    val accuracyPercent: Int = 0,
    val durationSeconds: Int = 0,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SearchHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val query: String = "",
    val category: String = "All",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiSavedResource(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subjectName: String = "",
    val promptText: String = "",
    val responseText: String = "",
    val language: String = StudyLanguage.BILINGUAL.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Curriculum & Practice Domain Models (Editable Templates + Verified Source Labels)
enum class SubjectGroup(val label: String, val hindiLabel: String) {
    MATHEMATICS("Mathematics", "गणित"),
    SCIENCE("Science", "विज्ञान"),
    SOCIAL_SCIENCE("Social Science", "सामाजिक विज्ञान"),
    LANGUAGES("Languages", "भाषाएँ"),
    OTHER("Other Subjects", "अन्य विषय")
}

enum class QuestionType(val label: String, val hindiLabel: String) {
    MCQ("MCQ", "बहुविकल्पीय"),
    SHORT_ANSWER("Short Answer", "लघु उत्तरीय"),
    LONG_ANSWER("Long Answer", "दीर्घ उत्तरीय"),
    FILL_BLANKS("Fill in the Blanks", "रिक्त स्थान भरें"),
    TRUE_FALSE("True or False", "सत्य / असत्य"),
    MATCH_FOLLOWING("Match the Following", "सही मिलान"),
    NUMERICAL("Numerical", "आंकिक प्रश्न"),
    FORMULA_BASED("Formula-Based", "सूत्र आधारित"),
    GRAMMAR("Grammar Practice", "व्याकरण अभ्यास"),
    TRANSLATION("Translation", "अनुवाद अभ्यास"),
    DIAGRAM_BASED("Diagram-Based", "चित्र आधारित"),
    ASSERTION_REASON("Assertion & Reason", "कथन एवं कारण")
}

enum class PracticeMode(val label: String) {
    CHAPTER_WISE("Chapter-wise Practice"),
    TOPIC_WISE("Topic-wise Practice"),
    SUBJECT_WISE("Subject-wise Practice"),
    MIXED("Mixed Practice"),
    DAILY("Daily Practice"),
    REVISION("Revision Practice"),
    PYQ("Previous Year Practice"),
    DIFFICULT("Difficult Questions")
}

enum class DifficultyLevel(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    ADVANCED("Advanced")
}

data class ChapterTopic(
    val id: String,
    val title: String,
    val hindiTitle: String,
    val summary: String,
    val formulas: List<String> = emptyList(),
    val vocabulary: List<Pair<String, String>> = emptyList(),
    val sourceAttribution: String = "Editable Study Framework — Verify against official NCERT/CBSE/BSEB textbook"
)

data class CurriculumChapter(
    val id: String,
    val subjectId: String,
    val classRange: IntRange,
    val title: String,
    val hindiTitle: String,
    val overview: String,
    val topics: List<ChapterTopic>,
    val sourceAttribution: String = "Editable Study Framework — Verify against official NCERT/CBSE/BSEB textbook"
)

data class CurriculumSubject(
    val id: String,
    val name: String,
    val hindiName: String,
    val group: SubjectGroup,
    val tagline: String,
    val supportedClasses: IntRange = 6..12,
    val chapters: List<CurriculumChapter>
)

data class PracticeQuestion(
    val id: String,
    val subjectName: String,
    val chapterTitle: String,
    val topicTitle: String,
    val questionType: QuestionType,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val hindiPrompt: String = "",
    val options: List<String> = emptyList(),
    val matchPairs: List<Pair<String, String>> = emptyList(),
    val diagramHint: String? = null,
    val correctAnswer: String,
    val explanation: String,
    val solutionSteps: List<String> = emptyList(),
    val sourceLabel: String = "STUDYOMP Practice Bank"
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Streaming(val text: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
