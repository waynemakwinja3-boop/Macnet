package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiStreamState
import com.example.data.BookmarkedSnippetEntity
import com.example.data.CodeSnippet
import com.example.data.CodeTask
import com.example.data.CompletedLessonEntity
import com.example.data.CpuSimState
import com.example.data.CurriculumRepository
import com.example.data.GeminiRepository
import com.example.data.MacNetDatabase
import com.example.data.QuizSession
import com.example.data.ResearchMessageEntity
import com.example.data.ResearchMode
import com.example.data.ResearchThreadEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "MacNetViewModel"
private const val PREFS_NAME = "macnet_prefs"
private const val KEY_DARK_MODE = "dark_mode_enabled"

class MacNetViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val dao = MacNetDatabase.getInstance(application).macNetDao()
    private val gemini = GeminiRepository()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    val completedLessonIds: StateFlow<Set<String>> = dao.observeCompletedLessonIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val bookmarkedEntities: StateFlow<List<BookmarkedSnippetEntity>> = dao.observeBookmarkedSnippets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedIds: StateFlow<Set<String>> = bookmarkedEntities
        .map { list -> list.map { it.snippetId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val threads: StateFlow<List<ResearchThreadEntity>> = dao.observeThreads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _activeThreadId = MutableStateFlow<String?>(null)
    val activeThreadId: StateFlow<String?> = _activeThreadId.asStateFlow()

    val activeMessages: StateFlow<List<ResearchMessageEntity>> = _activeThreadId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else dao.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _researchMode = MutableStateFlow(ResearchMode.TUTOR)
    val researchMode: StateFlow<ResearchMode> = _researchMode.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private var activeGenerationJob: Job? = null

    // Quiz State
    private val _quizLoading = MutableStateFlow(false)
    val quizLoading: StateFlow<Boolean> = _quizLoading.asStateFlow()

    private val _quizError = MutableStateFlow<String?>(null)
    val quizError: StateFlow<String?> = _quizError.asStateFlow()

    private val _quizSession = MutableStateFlow<QuizSession?>(null)
    val quizSession: StateFlow<QuizSession?> = _quizSession.asStateFlow()

    // Code Workbench State
    private val _workbenchState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val workbenchState: StateFlow<AiStreamState> = _workbenchState.asStateFlow()
    private var workbenchJob: Job? = null

    // CPU Simulator State
    private val _cpuSimState = MutableStateFlow(CpuSimState())
    val cpuSimState: StateFlow<CpuSimState> = _cpuSimState.asStateFlow()
    private val _cpuAutoRunning = MutableStateFlow(false)
    val cpuAutoRunning: StateFlow<Boolean> = _cpuAutoRunning.asStateFlow()
    private var cpuRunJob: Job? = null

    fun toggleTheme() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        prefs.edit().putBoolean(KEY_DARK_MODE, next).apply()
    }

    fun toggleLessonComplete(topicId: String) {
        viewModelScope.launch {
            if (topicId in completedLessonIds.value) {
                dao.unmarkLessonComplete(topicId)
            } else {
                dao.markLessonComplete(CompletedLessonEntity(topicId))
            }
        }
    }

    fun toggleBookmark(snippet: CodeSnippet) {
        viewModelScope.launch {
            if (snippet.id in bookmarkedIds.value) {
                dao.removeSnippet(snippet.id)
            } else {
                dao.saveSnippet(
                    BookmarkedSnippetEntity(
                        snippetId = snippet.id,
                        title = snippet.title,
                        language = snippet.language,
                        category = snippet.category,
                        complexity = snippet.complexity,
                        description = snippet.description,
                        code = snippet.code,
                        keyTakeaway = snippet.keyTakeaway,
                        isUserSaved = snippet.isUserSaved
                    )
                )
            }
        }
    }

    fun saveAiCodeSnippet(language: String, code: String) {
        viewModelScope.launch {
            val id = "ai_${UUID.randomUUID()}"
            val firstLine = code.lines().firstOrNull { it.isNotBlank() }?.take(36) ?: "$language Snippet"
            dao.saveSnippet(
                BookmarkedSnippetEntity(
                    snippetId = id,
                    title = firstLine,
                    language = language.replaceFirstChar { it.uppercase() },
                    category = "AI Research",
                    complexity = "Saved",
                    description = "Saved directly from a MacNet Gemini AI research session.",
                    code = code,
                    keyTakeaway = "Tap Explain with Gemini anytime to revisit this implementation.",
                    isUserSaved = true
                )
            )
        }
    }

    fun setResearchMode(mode: ResearchMode) {
        _researchMode.value = mode
        _aiStreamState.value = AiStreamState.Idle
        _quizError.value = null
    }

    fun startNewThread() {
        activeGenerationJob?.cancel()
        _activeThreadId.value = null
        _aiStreamState.value = AiStreamState.Idle
        _quizSession.value = null
        _quizError.value = null
    }

    fun selectThread(threadId: String) {
        activeGenerationJob?.cancel()
        _activeThreadId.value = threadId
        _aiStreamState.value = AiStreamState.Idle
        val found = threads.value.find { it.id == threadId }
        if (found != null) {
            runCatching { ResearchMode.valueOf(found.mode) }.getOrNull()?.let {
                _researchMode.value = it
            }
        }
    }

    fun deleteThread(threadId: String) {
        viewModelScope.launch {
            dao.deleteThread(threadId)
            if (_activeThreadId.value == threadId) {
                _activeThreadId.value = null
                _aiStreamState.value = AiStreamState.Idle
            }
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _aiStreamState.value = AiStreamState.Idle
    }

    fun sendResearchPrompt(prompt: String, overrideMode: ResearchMode? = null, startFreshThread: Boolean = false) {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) return

        val modeToUse = overrideMode ?: _researchMode.value
        _researchMode.value = modeToUse

        if (modeToUse == ResearchMode.QUIZ) {
            generateQuiz(cleaned)
            return
        }

        if (startFreshThread) {
            _activeThreadId.value = null
        }

        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Thinking
            try {
                val now = System.currentTimeMillis()
                val threadId = _activeThreadId.value ?: UUID.randomUUID().toString().also { newId ->
                    val title = cleaned.take(46).let { if (cleaned.length > 46) "$it…" else it }
                    dao.upsertThread(
                        ResearchThreadEntity(
                            id = newId,
                            title = title,
                            mode = modeToUse.name,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    _activeThreadId.value = newId
                }

                val priorHistory = dao.getMessagesOnce(threadId)
                dao.insertMessage(
                    ResearchMessageEntity(
                        id = UUID.randomUUID().toString(),
                        threadId = threadId,
                        role = "user",
                        content = cleaned,
                        timestamp = now
                    )
                )
                dao.touchThread(threadId, now)

                val reply = gemini.streamChatReply(
                    mode = modeToUse,
                    historyMessages = priorHistory,
                    userPrompt = cleaned,
                    onPartial = { partial ->
                        _aiStreamState.value = AiStreamState.Streaming(partial)
                    }
                )

                if (reply.isNotBlank()) {
                    val replyTime = System.currentTimeMillis()
                    dao.insertMessage(
                        ResearchMessageEntity(
                            id = UUID.randomUUID().toString(),
                            threadId = threadId,
                            role = "model",
                            content = reply,
                            timestamp = replyTime
                        )
                    )
                    dao.touchThread(threadId, replyTime)
                    _aiStreamState.value = AiStreamState.Idle
                } else {
                    _aiStreamState.value = AiStreamState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Research prompt timed out", e)
                _aiStreamState.value = AiStreamState.Error("Request timed out. Check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini research request failed", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini AI right now."
                )
            }
        }
    }

    fun generateQuiz(topic: String) {
        val cleaned = topic.trim().ifBlank { "Computer Architecture & Programming" }
        _quizLoading.value = true
        _quizError.value = null
        _quizSession.value = null
        viewModelScope.launch {
            try {
                val session = gemini.generateQuiz(cleaned)
                _quizSession.value = session
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizError.value = "Quiz generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizError.value = e.localizedMessage ?: "Failed to generate quiz."
            } finally {
                _quizLoading.value = false
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _quizSession.value ?: return
        if (current.isSubmitted) return
        _quizSession.value = current.copy(
            selectedAnswers = current.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun submitQuiz() {
        val current = _quizSession.value ?: return
        _quizSession.value = current.copy(isSubmitted = true)
    }

    fun runCodeWorkbench(task: CodeTask, language: String, input: String) {
        if (input.isBlank()) return
        workbenchJob?.cancel()
        workbenchJob = viewModelScope.launch {
            _workbenchState.value = AiStreamState.Thinking
            try {
                val result = gemini.streamCodeAnalysis(
                    task = task,
                    targetLanguage = language,
                    inputCodeOrPrompt = input,
                    onPartial = { partial ->
                        _workbenchState.value = AiStreamState.Streaming(partial)
                    }
                )
                if (result.isNotBlank()) {
                    _workbenchState.value = AiStreamState.Streaming(result)
                } else {
                    _workbenchState.value = AiStreamState.Error("Gemini returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Code workbench timed out", e)
                _workbenchState.value = AiStreamState.Error("Analysis timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Code workbench failed", e)
                _workbenchState.value = AiStreamState.Error(
                    e.localizedMessage ?: "Code analysis failed."
                )
            }
        }
    }

    fun resetCodeWorkbench() {
        workbenchJob?.cancel()
        _workbenchState.value = AiStreamState.Idle
    }

    // CPU Pipeline Simulator
    fun stepCpu() {
        val program = CurriculumRepository.cpuDemoProgram
        val s = _cpuSimState.value
        if (s.pc >= program.size) {
            _cpuAutoRunning.value = false
            cpuRunJob?.cancel()
            _cpuSimState.value = s.copy(
                stage = "HALTED",
                lastAction = "Program complete! Tap Reset to run the instruction cycle again."
            )
            return
        }

        val instr = program[s.pc]
        when (s.stage) {
            "READY", "WRITEBACK" -> {
                _cpuSimState.value = s.copy(
                    stage = "FETCH",
                    ir = instr.assembly,
                    cycleCount = s.cycleCount + 1,
                    lastAction = "FETCH: Loaded '${instr.assembly}' from ${instr.address} into IR."
                )
            }
            "FETCH" -> {
                _cpuSimState.value = s.copy(
                    stage = "DECODE",
                    cycleCount = s.cycleCount + 1,
                    lastAction = "DECODE: Control unit parsed opcode ${instr.opcode} (${instr.description})."
                )
            }
            "DECODE" -> {
                _cpuSimState.value = s.copy(
                    stage = "EXECUTE",
                    cycleCount = s.cycleCount + 1,
                    lastAction = "EXECUTE: ALU computes result for ${instr.assembly}."
                )
            }
            "EXECUTE" -> {
                var r1 = s.r1
                var r2 = s.r2
                var r3 = s.r3
                var r4 = s.r4
                var mem10 = s.memory10
                when (s.pc) {
                    0 -> r1 = 6
                    1 -> r2 = 4
                    2 -> r3 = r1 + r2
                    3 -> r4 = r3 * 3
                    4 -> r1 = r4 - r2
                    5 -> mem10 = r4
                }
                val isLast = s.pc + 1 >= program.size
                _cpuSimState.value = s.copy(
                    pc = s.pc + 1,
                    stage = if (isLast) "HALTED" else "WRITEBACK",
                    r1 = r1,
                    r2 = r2,
                    r3 = r3,
                    r4 = r4,
                    zeroFlag = (r1 == 0 && r2 == 0 && r3 == 0 && r4 == 0),
                    memory10 = mem10,
                    cycleCount = s.cycleCount + 1,
                    lastAction = "WRITEBACK: Committed result of '${instr.assembly}' to destination."
                )
                if (isLast) {
                    _cpuAutoRunning.value = false
                    cpuRunJob?.cancel()
                }
            }
            else -> resetCpu()
        }
    }

    fun toggleAutoRunCpu() {
        if (_cpuAutoRunning.value) {
            _cpuAutoRunning.value = false
            cpuRunJob?.cancel()
            return
        }
        if (_cpuSimState.value.stage == "HALTED") {
            resetCpu()
        }
        _cpuAutoRunning.value = true
        cpuRunJob = viewModelScope.launch {
            while (_cpuAutoRunning.value && _cpuSimState.value.stage != "HALTED") {
                stepCpu()
                delay(550L)
            }
            _cpuAutoRunning.value = false
        }
    }

    fun resetCpu() {
        cpuRunJob?.cancel()
        _cpuAutoRunning.value = false
        _cpuSimState.value = CpuSimState()
    }
}
