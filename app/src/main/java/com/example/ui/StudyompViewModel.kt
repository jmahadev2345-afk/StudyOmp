package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiEvaluationResult
import com.example.ai.StudyompAiService
import com.example.data.AiSavedResource
import com.example.data.CurriculumCatalog
import com.example.data.CurriculumSubject
import com.example.data.CustomStudyMaterial
import com.example.data.DifficultyLevel
import com.example.data.DashboardSection
import com.example.data.MaterialType
import com.example.data.MathPracticeEngine
import com.example.data.MathTopic
import com.example.data.PracticeMode
import com.example.data.PracticeQuestion
import com.example.data.PracticeReport
import com.example.data.QuestionBank
import com.example.data.QuestionType
import com.example.data.SearchHistoryEntry
import com.example.data.StudyLanguage
import com.example.data.StudyompRepository
import com.example.data.UiState
import com.example.data.UserStudyProfile
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudyompVM"
private const val STOP_TIMEOUT_MS = 5000L

data class ChatTurn(
    val isUser: Boolean,
    val text: String,
    val subjectHint: String = "General"
)

data class PracticeSessionState(
    val isActive: Boolean = false,
    val isGeneratingAi: Boolean = false,
    val isEvaluatingOpenAnswer: Boolean = false,
    val subjectName: String = "Mathematics",
    val chapterTitle: String = "Mixed Practice",
    val mode: PracticeMode = PracticeMode.CHAPTER_WISE,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val questionType: QuestionType = QuestionType.MCQ,
    val questions: List<PracticeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val userAnswers: Map<String, String> = emptyMap(),
    val checkedQuestionIds: Set<String> = emptySet(),
    val correctQuestionIds: Set<String> = emptySet(),
    val aiEvaluations: Map<String, AiEvaluationResult> = emptyMap(),
    val startTimeMs: Long = 0L,
    val isCompleted: Boolean = false,
    val reportSaved: Boolean = false
)

sealed interface SearchDestination {
    data class OpenSubject(val subjectId: String, val chapterTitle: String? = null) : SearchDestination
    data class OpenPractice(val subjectName: String) : SearchDestination
    data class OpenAiNote(val note: AiSavedResource) : SearchDestination
    data class AskAiQuery(val prompt: String) : SearchDestination
}

data class GlobalSearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val sourceLabel: String,
    val destination: SearchDestination
)

class StudyompViewModel(
    private val repository: StudyompRepository,
    private val aiService: StudyompAiService,
    private val currentUserId: String,
    private val userDisplayName: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserStudyProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val customMaterialsState: StateFlow<UiState<List<CustomStudyMaterial>>> =
        repository.observeCustomMaterials(currentUserId).toUiState("study materials")

    val practiceReportsState: StateFlow<UiState<List<PracticeReport>>> =
        repository.observePracticeReports(currentUserId).toUiState("practice reports")

    val searchHistoryState: StateFlow<UiState<List<SearchHistoryEntry>>> =
        repository.observeSearchHistory(currentUserId).toUiState("search history")

    val aiNotesState: StateFlow<UiState<List<AiSavedResource>>> =
        repository.observeAiNotes(currentUserId).toUiState("AI notes")

    private val _practiceState = MutableStateFlow(PracticeSessionState())
    val practiceState: StateFlow<PracticeSessionState> = _practiceState.asStateFlow()

    private val _aiTutorTurns = MutableStateFlow<List<ChatTurn>>(
        listOf(
            ChatTurn(
                isUser = false,
                text = "Namaste! I am STUDYOMP AI. Ask me any concept, NCERT/CBSE/Bihar Board doubt, Hindi-English translation, or step-by-step Math problem!"
            )
        )
    )
    val aiTutorTurns: StateFlow<List<ChatTurn>> = _aiTutorTurns.asStateFlow()

    private val _aiStreamingState = MutableStateFlow<UiState<String>>(UiState.Success(""))
    val aiStreamingState: StateFlow<UiState<String>> = _aiStreamingState.asStateFlow()

    private val _mathAiExplanation = MutableStateFlow<UiState<String>>(UiState.Success(""))
    val mathAiExplanation: StateFlow<UiState<String>> = _mathAiExplanation.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(userDisplayName).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Unable to sync profile"
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun updateClassAndBoard(selectedClass: Int, selectedBoard: String) {
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    "selectedClass" to selectedClass.coerceIn(6, 12),
                    "selectedBoard" to selectedBoard.trim().ifBlank { "NCERT" }.take(40)
                )
            ).onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to update class/board"
            }
        }
    }

    fun updateStudyGoals(minutesGoal: Int, questionsGoal: Int, language: StudyLanguage) {
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    "dailyGoalMinutes" to minutesGoal.coerceIn(5, 360),
                    "dailyGoalQuestions" to questionsGoal.coerceIn(5, 200),
                    "preferredLanguage" to language.code
                )
            ).onSuccess {
                _statusBanner.value = "Study goals updated"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to update goals"
            }
        }
    }

    fun updateThemePreferenceInProfile(darkPreferred: Boolean) {
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("darkThemePreferred" to darkPreferred))
        }
    }

    fun updateDashboardSections(sections: List<String>) {
        val cleaned = sections.filter { key -> DashboardSection.entries.any { it.key == key } }.distinct().take(10)
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("dashboardSections" to cleaned))
                .onSuccess { _statusBanner.value = "Dashboard layout saved" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not save layout" }
        }
    }

    fun recordLastStudied(subjectId: String, chapterTitle: String) {
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    "lastStudiedSubjectId" to subjectId.take(80),
                    "lastStudiedChapterTitle" to chapterTitle.take(120)
                )
            )
        }
    }

    fun addCustomMaterial(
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
    ) {
        if (title.isBlank() || content.isBlank()) {
            _statusBanner.value = "Title and content are required."
            return
        }
        viewModelScope.launch {
            repository.addCustomMaterial(
                board = board,
                classLevel = classLevel,
                subjectName = subjectName,
                chapterTitle = chapterTitle,
                topicTitle = topicTitle,
                materialType = materialType,
                title = title,
                hindiTitle = hindiTitle,
                content = content,
                sourceLabel = sourceLabel
            ).onSuccess {
                _statusBanner.value = "Saved to your study library"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to save study material"
            }
        }
    }

    fun toggleBookmark(material: CustomStudyMaterial) {
        viewModelScope.launch {
            repository.toggleMaterialBookmark(material.id, !material.bookmarked)
        }
    }

    fun deleteCustomMaterial(materialId: String) {
        viewModelScope.launch {
            repository.deleteCustomMaterial(materialId)
        }
    }

    fun recordSearch(query: String, category: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            repository.recordSearchHistory(query, category)
        }
    }

    fun deleteSearchHistory(historyId: String) {
        viewModelScope.launch {
            repository.deleteSearchHistory(historyId)
        }
    }

    fun startLocalPractice(
        subjectName: String,
        chapterTitle: String,
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        questionType: QuestionType,
        count: Int
    ) {
        val pool = when (mode) {
            PracticeMode.MIXED, PracticeMode.DAILY -> QuestionBank.allQuestions
            else -> QuestionBank.questionsForSubject(subjectName)
        }
        val prioritized = pool.filter { it.questionType == questionType || it.difficulty == difficulty }
        val selected = (prioritized + pool).distinctBy { it.id }.take(count.coerceIn(1, 20))
        _practiceState.value = PracticeSessionState(
            isActive = true,
            subjectName = subjectName,
            chapterTitle = chapterTitle,
            mode = mode,
            difficulty = difficulty,
            questionType = questionType,
            questions = selected,
            startTimeMs = System.currentTimeMillis()
        )
    }

    fun startMathEnginePractice(
        topic: MathTopic,
        difficulty: DifficultyLevel,
        count: Int
    ) {
        val questions = MathPracticeEngine.generateSet(topic, difficulty, count.coerceIn(3, 20))
        _practiceState.value = PracticeSessionState(
            isActive = true,
            subjectName = "Mathematics",
            chapterTitle = topic.label,
            mode = PracticeMode.TOPIC_WISE,
            difficulty = difficulty,
            questionType = QuestionType.NUMERICAL,
            questions = questions,
            startTimeMs = System.currentTimeMillis()
        )
    }

    fun startAiPractice(
        classLevel: Int,
        board: String,
        subjectName: String,
        chapterTitle: String,
        mode: PracticeMode,
        difficulty: DifficultyLevel,
        questionType: QuestionType,
        count: Int,
        language: StudyLanguage
    ) {
        viewModelScope.launch {
            _practiceState.value = PracticeSessionState(
                isActive = true,
                isGeneratingAi = true,
                subjectName = subjectName,
                chapterTitle = chapterTitle,
                mode = mode,
                difficulty = difficulty,
                questionType = questionType
            )
            try {
                val generated = aiService.generatePracticeQuestions(
                    classLevel = classLevel,
                    board = board,
                    subjectName = subjectName,
                    chapterTitle = chapterTitle,
                    questionType = questionType,
                    practiceMode = mode,
                    difficulty = difficulty,
                    count = count.coerceIn(1, 10),
                    language = language
                )
                if (generated.isEmpty()) {
                    _statusBanner.value = "AI returned no questions. Showing curated bank instead."
                    startLocalPractice(subjectName, chapterTitle, mode, difficulty, questionType, count)
                    return@launch
                }
                _practiceState.value = _practiceState.value.copy(
                    isGeneratingAi = false,
                    questions = generated,
                    startTimeMs = System.currentTimeMillis()
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI practice generation timed out", e)
                _statusBanner.value = "AI generation timed out. Switched to offline practice bank."
                startLocalPractice(subjectName, chapterTitle, mode, difficulty, questionType, count)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI practice generation failed", e)
                _statusBanner.value = "AI error: ${e.localizedMessage ?: "unavailable"}. Loaded curated bank."
                startLocalPractice(subjectName, chapterTitle, mode, difficulty, questionType, count)
            }
        }
    }

    fun setAnswerForCurrent(answer: String) {
        val state = _practiceState.value
        val current = state.questions.getOrNull(state.currentIndex) ?: return
        _practiceState.value = state.copy(
            userAnswers = state.userAnswers + (current.id to answer)
        )
    }

    fun checkCurrentAnswer() {
        val state = _practiceState.value
        val current = state.questions.getOrNull(state.currentIndex) ?: return
        val answer = state.userAnswers[current.id]?.trim().orEmpty()
        if (answer.isBlank()) {
            _statusBanner.value = "Please select or enter an answer first."
            return
        }

        val isOpenEnded = current.options.isEmpty() && (
            current.questionType == QuestionType.SHORT_ANSWER ||
                current.questionType == QuestionType.LONG_ANSWER ||
                current.questionType == QuestionType.TRANSLATION
            )

        if (!isOpenEnded) {
            val isCorrect = answer.equals(current.correctAnswer.trim(), ignoreCase = true) ||
                current.correctAnswer.contains(answer, ignoreCase = true) && answer.length >= 3
            _practiceState.value = state.copy(
                checkedQuestionIds = state.checkedQuestionIds + current.id,
                correctQuestionIds = if (isCorrect) state.correctQuestionIds + current.id else state.correctQuestionIds - current.id
            )
        } else {
            viewModelScope.launch {
                _practiceState.value = state.copy(isEvaluatingOpenAnswer = true)
                try {
                    val eval = aiService.evaluateOpenAnswer(current, answer)
                    val curState = _practiceState.value
                    _practiceState.value = curState.copy(
                        isEvaluatingOpenAnswer = false,
                        checkedQuestionIds = curState.checkedQuestionIds + current.id,
                        correctQuestionIds = if (eval.isCorrect) curState.correctQuestionIds + current.id else curState.correctQuestionIds - current.id,
                        aiEvaluations = curState.aiEvaluations + (current.id to eval)
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "AI open-answer evaluation failed", e)
                    val curState = _practiceState.value
                    val fallbackMatch = answer.split(" ").any { word ->
                        word.length > 3 && current.correctAnswer.contains(word, ignoreCase = true)
                    }
                    _practiceState.value = curState.copy(
                        isEvaluatingOpenAnswer = false,
                        checkedQuestionIds = curState.checkedQuestionIds + current.id,
                        correctQuestionIds = if (fallbackMatch) curState.correctQuestionIds + current.id else curState.correctQuestionIds - current.id
                    )
                    _statusBanner.value = "AI evaluation unavailable (${e.localizedMessage}); checked against model answer."
                }
            }
        }
    }

    fun retryCurrentQuestion() {
        val state = _practiceState.value
        val current = state.questions.getOrNull(state.currentIndex) ?: return
        _practiceState.value = state.copy(
            checkedQuestionIds = state.checkedQuestionIds - current.id,
            correctQuestionIds = state.correctQuestionIds - current.id,
            userAnswers = state.userAnswers - current.id,
            aiEvaluations = state.aiEvaluations - current.id
        )
    }

    fun nextOrFinishPractice() {
        val state = _practiceState.value
        if (state.currentIndex < state.questions.lastIndex) {
            _practiceState.value = state.copy(currentIndex = state.currentIndex + 1)
        } else {
            finishPracticeAndSave()
        }
    }

    fun previousQuestion() {
        val state = _practiceState.value
        if (state.currentIndex > 0) {
            _practiceState.value = state.copy(currentIndex = state.currentIndex - 1)
        }
    }

    private fun finishPracticeAndSave() {
        val state = _practiceState.value
        val durationSec = (((System.currentTimeMillis() - state.startTimeMs) / 1000L).toInt()).coerceAtLeast(10)
        val weakTopics = state.questions
            .filter { it.id !in state.correctQuestionIds }
            .map { it.topicTitle }
            .distinct()
            .take(5)

        _practiceState.value = state.copy(isCompleted = true)
        viewModelScope.launch {
            repository.savePracticeReport(
                subjectName = state.subjectName,
                chapterTitle = state.chapterTitle,
                mode = state.mode.label,
                difficulty = state.difficulty,
                questionType = state.questionType.label,
                totalQuestions = state.questions.size.coerceAtLeast(1),
                correctCount = state.correctQuestionIds.size,
                durationSeconds = durationSec,
                weakTopics = weakTopics
            ).onSuccess {
                _practiceState.value = _practiceState.value.copy(reportSaved = true)
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to save report"
            }
        }
    }

    fun retryIncorrectQuestions() {
        val state = _practiceState.value
        val wrong = state.questions.filter { it.id !in state.correctQuestionIds }
        if (wrong.isEmpty()) return
        _practiceState.value = PracticeSessionState(
            isActive = true,
            subjectName = state.subjectName,
            chapterTitle = "${state.chapterTitle} (Retry)",
            mode = PracticeMode.REVISION,
            difficulty = state.difficulty,
            questionType = state.questionType,
            questions = wrong,
            startTimeMs = System.currentTimeMillis()
        )
    }

    fun exitPracticeSession() {
        _practiceState.value = PracticeSessionState()
    }

    fun sendTutorMessage(userPrompt: String, subjectHint: String = "General", language: StudyLanguage = StudyLanguage.BILINGUAL) {
        val clean = userPrompt.trim()
        if (clean.isBlank()) return
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val classLvl = currentProfile?.selectedClass ?: 10
        val board = currentProfile?.selectedBoard ?: "NCERT"

        val history = _aiTutorTurns.value.takeLast(8).map { turn ->
            content(if (turn.isUser) "user" else "model") { text(turn.text) }
        }
        _aiTutorTurns.value = _aiTutorTurns.value + ChatTurn(isUser = true, text = clean, subjectHint = subjectHint)

        val enrichedPrompt = """
            Student Context: Class $classLvl ($board), Subject: $subjectHint, Preferred Output: ${language.label}.
            Question: $clean
        """.trimIndent()

        viewModelScope.launch {
            _aiStreamingState.value = UiState.Loading
            try {
                val reply = aiService.streamTutorResponse(
                    prompt = enrichedPrompt,
                    history = history
                ) { partial ->
                    _aiStreamingState.value = UiState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _aiTutorTurns.value = _aiTutorTurns.value + ChatTurn(isUser = false, text = reply, subjectHint = subjectHint)
                    _aiStreamingState.value = UiState.Success(reply)
                } else {
                    _aiStreamingState.value = UiState.Error("STUDYOMP AI returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                _aiStreamingState.value = UiState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor failed", e)
                _aiStreamingState.value = UiState.Error(e.localizedMessage ?: "AI tutor request failed.")
            }
        }
    }

    fun saveTutorTurnToNotes(turn: ChatTurn, promptUsed: String, language: StudyLanguage) {
        viewModelScope.launch {
            repository.saveAiResource(
                title = promptUsed.take(80).ifBlank { "AI Study Explanation" },
                subjectName = turn.subjectHint,
                promptText = promptUsed.take(500),
                responseText = turn.text,
                language = language
            ).onSuccess {
                _statusBanner.value = "Saved AI explanation to your searchable AI Notes"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to save AI note"
            }
        }
    }

    fun explainMathWithAi(mathQuery: String, language: StudyLanguage = StudyLanguage.BILINGUAL) {
        val clean = mathQuery.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _mathAiExplanation.value = UiState.Loading
            try {
                val reply = aiService.streamTutorResponse(
                    prompt = "Solve this Mathematics problem step-by-step with formulas used (${language.label}): $clean"
                ) { partial ->
                    _mathAiExplanation.value = UiState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _mathAiExplanation.value = UiState.Success(reply)
                } else {
                    _mathAiExplanation.value = UiState.Error("Empty response from AI Math Solver.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Math AI timed out", e)
                _mathAiExplanation.value = UiState.Error("Math solver timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Math AI failed", e)
                _mathAiExplanation.value = UiState.Error(e.localizedMessage ?: "Math AI failed.")
            }
        }
    }

    fun searchEverywhere(
        query: String,
        category: String,
        customMaterials: List<CustomStudyMaterial>,
        reports: List<PracticeReport>,
        aiNotes: List<AiSavedResource>
    ): List<GlobalSearchResult> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        val results = mutableListOf<GlobalSearchResult>()

        // 1. Subjects, Chapters, Topics, Formulas, Vocabulary
        for (subj in CurriculumCatalog.subjects) {
            if (subj.name.lowercase().contains(q) || subj.hindiName.lowercase().contains(q) || subj.tagline.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "subj_${subj.id}",
                    title = "${subj.name} (${subj.hindiName})",
                    subtitle = subj.tagline,
                    category = "Subjects",
                    sourceLabel = "Subject Library",
                    destination = SearchDestination.OpenSubject(subj.id)
                )
            }
            for (ch in subj.chapters) {
                if (ch.title.lowercase().contains(q) || ch.hindiTitle.lowercase().contains(q) || ch.overview.lowercase().contains(q)) {
                    results += GlobalSearchResult(
                        id = "ch_${ch.id}",
                        title = "${ch.title} • ${ch.hindiTitle}",
                        subtitle = "${subj.name} • ${ch.overview}",
                        category = "Chapters",
                        sourceLabel = ch.sourceAttribution,
                        destination = SearchDestination.OpenSubject(subj.id, ch.title)
                    )
                }
                for (topic in ch.topics) {
                    if (topic.title.lowercase().contains(q) || topic.hindiTitle.lowercase().contains(q) || topic.summary.lowercase().contains(q)) {
                        results += GlobalSearchResult(
                            id = "top_${topic.id}",
                            title = "${topic.title} (${topic.hindiTitle})",
                            subtitle = "${subj.name} › ${ch.title}",
                            category = "Topics",
                            sourceLabel = topic.sourceAttribution,
                            destination = SearchDestination.OpenSubject(subj.id, ch.title)
                        )
                    }
                    topic.formulas.forEachIndexed { idx, formula ->
                        if (formula.lowercase().contains(q)) {
                            results += GlobalSearchResult(
                                id = "form_${topic.id}_$idx",
                                title = formula,
                                subtitle = "Formula • ${subj.name} › ${topic.title}",
                                category = "Formulas",
                                sourceLabel = topic.sourceAttribution,
                                destination = SearchDestination.OpenSubject(subj.id, ch.title)
                            )
                        }
                    }
                    topic.vocabulary.forEachIndexed { idx, (term, meaning) ->
                        if (term.lowercase().contains(q) || meaning.lowercase().contains(q)) {
                            results += GlobalSearchResult(
                                id = "vocab_${topic.id}_$idx",
                                title = "$term ↔ $meaning",
                                subtitle = "Vocabulary / Definition • ${subj.name}",
                                category = "Vocabulary",
                                sourceLabel = topic.sourceAttribution,
                                destination = SearchDestination.OpenSubject(subj.id, ch.title)
                            )
                        }
                    }
                }
            }
        }

        // 2. Practice Questions
        for (pq in QuestionBank.allQuestions) {
            if (pq.prompt.lowercase().contains(q) || pq.hindiPrompt.lowercase().contains(q) ||
                pq.chapterTitle.lowercase().contains(q) || pq.subjectName.lowercase().contains(q)
            ) {
                results += GlobalSearchResult(
                    id = "pq_${pq.id}",
                    title = pq.prompt,
                    subtitle = "${pq.questionType.label} • ${pq.subjectName} (${pq.difficulty.label})",
                    category = "Questions",
                    sourceLabel = pq.sourceLabel,
                    destination = SearchDestination.OpenPractice(pq.subjectName)
                )
            }
        }

        // 3. Custom Study Materials (Notes, Homework, PDFs, Formulas, Definitions)
        for (mat in customMaterials) {
            if (mat.title.lowercase().contains(q) || mat.hindiTitle.lowercase().contains(q) ||
                mat.content.lowercase().contains(q) || mat.subjectName.lowercase().contains(q) ||
                mat.chapterTitle.lowercase().contains(q)
            ) {
                val subjMatch = CurriculumCatalog.subjects.firstOrNull {
                    it.name.equals(mat.subjectName, ignoreCase = true) ||
                        it.name.contains(mat.subjectName, ignoreCase = true)
                }
                results += GlobalSearchResult(
                    id = "mat_${mat.id}",
                    title = mat.title + if (mat.hindiTitle.isNotBlank()) " (${mat.hindiTitle})" else "",
                    subtitle = "${mat.materialType} • ${mat.subjectName} › ${mat.chapterTitle}",
                    category = when (mat.materialType) {
                        MaterialType.FORMULA.code -> "Formulas"
                        MaterialType.HOMEWORK.code -> "Homework"
                        MaterialType.VOCABULARY.code -> "Vocabulary"
                        MaterialType.PDF_REF.code -> "PDFs"
                        else -> "Notes"
                    },
                    sourceLabel = mat.sourceLabel,
                    destination = SearchDestination.OpenSubject(subjMatch?.id ?: "math", mat.chapterTitle)
                )
            }
        }

        // 4. Previous Tests / Reports
        for (rep in reports) {
            if (rep.subjectName.lowercase().contains(q) || rep.chapterTitle.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "rep_${rep.id}",
                    title = "${rep.subjectName}: ${rep.chapterTitle} (${rep.accuracyPercent}%)",
                    subtitle = "Previous Test • ${rep.correctCount}/${rep.totalQuestions} • ${rep.difficulty}",
                    category = "Tests",
                    sourceLabel = "Saved Test Report",
                    destination = SearchDestination.OpenPractice(rep.subjectName)
                )
            }
        }

        // 5. AI Saved Resources
        for (note in aiNotes) {
            if (note.title.lowercase().contains(q) || note.responseText.lowercase().contains(q) ||
                note.subjectName.lowercase().contains(q)
            ) {
                results += GlobalSearchResult(
                    id = "ai_${note.id}",
                    title = note.title,
                    subtitle = "AI Learning Resource • ${note.subjectName}",
                    category = "AI Resources",
                    sourceLabel = "STUDYOMP AI Saved Note",
                    destination = SearchDestination.OpenAiNote(note)
                )
            }
        }

        return if (category == "All") results else results.filter { it.category.equals(category, ignoreCase = true) }
    }
}
