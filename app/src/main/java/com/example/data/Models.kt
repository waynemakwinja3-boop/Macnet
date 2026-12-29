package com.example.data

enum class TrackCategory(val label: String) {
    HARDWARE("Hardware"),
    SYSTEMS("Systems"),
    NETWORKING("Networking"),
    PROGRAMMING("Programming"),
    ALGORITHMS("Algorithms")
}

data class LessonSection(
    val heading: String,
    val body: String,
    val diagram: String? = null,
    val codeLanguage: String? = null,
    val codeExample: String? = null,
    val keyPoint: String? = null
)

data class ComputerTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: TrackCategory,
    val readTimeMinutes: Int,
    val difficulty: String,
    val summary: String,
    val sections: List<LessonSection>,
    val aiFollowUpPrompt: String
)

data class CodeSnippet(
    val id: String,
    val title: String,
    val language: String,
    val category: String,
    val complexity: String,
    val description: String,
    val code: String,
    val keyTakeaway: String,
    val isUserSaved: Boolean = false
)

enum class ResearchMode(
    val label: String,
    val shortHint: String,
    val systemPrompt: String
) {
    TUTOR(
        label = "Tutor",
        shortHint = "Clear step-by-step computer science explanations",
        systemPrompt = """
            You are MacNet AI Tutor, an expert computer scientist, systems engineer, and programming educator.
            Explain clearly from first principles using structured headings, concise bullet points, and accurate analogies.
            Whenever helpful, include clean fenced code blocks (with language tags like ```kotlin, ```python, ```c, ```sql) or ASCII diagrams.
            End complex explanations with one sharp follow-up question or concept to explore next.
        """.trimIndent()
    ),
    CODE_LAB(
        label = "Code Lab",
        shortHint = "Write, debug, convert & optimize code",
        systemPrompt = """
            You are MacNet Code Lab AI, a principal software engineer.
            Provide idiomatic, correct, well-commented code in fenced code blocks with language tags.
            Always include Time & Space Complexity (Big-O), key edge cases, and a concise explanation of why your solution works.
            Avoid filler and keep responses focused and actionable.
        """.trimIndent()
    ),
    DEEP_RESEARCH(
        label = "Deep Research",
        shortHint = "Structured engineering & CS research briefs",
        systemPrompt = """
            You are MacNet Deep Research Assistant specializing in computer architecture, operating systems, distributed systems, compilers, algorithms, and AI engineering.
            Format answers as a crisp research brief with sections:
            ## Overview
            ## How It Works Under the Hood
            ## Key Trade-offs & Bottlenecks
            ## Practical Code or Architecture Example
            ## Suggested Further Reading
            Stay technically rigorous and accurate.
        """.trimIndent()
    ),
    QUIZ(
        label = "Quiz Me",
        shortHint = "Generate interactive CS & coding quizzes",
        systemPrompt = "Generate accurate, challenging computer science and programming multiple-choice questions."
    )
}

enum class CodeTask(val label: String, val instruction: String) {
    EXPLAIN("Explain", "Explain this code line by line, how it works under the hood, and its Big-O time/space complexity:"),
    DEBUG("Debug", "Find bugs, edge cases, memory/performance hazards, and provide a corrected version:"),
    OPTIMIZE("Optimize", "Analyze bottlenecks and rewrite this code to be cleaner, faster, and more idiomatic:"),
    CONVERT("Convert", "Convert this code idiomatically into the requested target language, noting any paradigm differences:"),
    GENERATE("Generate", "Write clean, well-structured, production-ready code with complexity analysis and edge cases:")
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizSession(
    val topic: String,
    val questions: List<QuizQuestion>,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val isSubmitted: Boolean = false
) {
    val score: Int
        get() = questions.indices.count { idx -> selectedAnswers[idx] == questions[idx].correctIndex }
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Thinking : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

enum class LogicGateType(
    val symbol: String,
    val formula: String,
    val description: String,
    val isUnary: Boolean = false
) {
    AND("AND", "A · B", "Outputs 1 only when both inputs are 1."),
    OR("OR", "A + B", "Outputs 1 when at least one input is 1."),
    XOR("XOR", "A ⊕ B", "Outputs 1 when inputs differ."),
    NAND("NAND", "¬(A · B)", "Universal gate: outputs 0 only when both inputs are 1."),
    NOR("NOR", "¬(A + B)", "Universal gate: outputs 1 only when both inputs are 0."),
    NOT("NOT", "¬A", "Inverts input A (ignores B).", isUnary = true);

    fun evaluate(a: Boolean, b: Boolean): Boolean = when (this) {
        AND -> a && b
        OR -> a || b
        XOR -> a xor b
        NAND -> !(a && b)
        NOR -> !(a || b)
        NOT -> !a
    }
}

enum class BitwiseOp(val label: String, val symbol: String) {
    AND("AND", "&"),
    OR("OR", "|"),
    XOR("XOR", "^"),
    SHL("SHL 1", "<< 1"),
    SHR("SHR 1", ">> 1")
}

data class CpuInstruction(
    val address: String,
    val opcode: String,
    val operands: String,
    val description: String
) {
    val assembly: String get() = "$opcode $operands"
}

data class CpuSimState(
    val pc: Int = 0,
    val stage: String = "READY",
    val ir: String = "—",
    val r1: Int = 0,
    val r2: Int = 0,
    val r3: Int = 0,
    val r4: Int = 0,
    val zeroFlag: Boolean = false,
    val memory10: Int = 0,
    val cycleCount: Int = 0,
    val lastAction: String = "Tap Step to fetch the first instruction into the CPU."
)
