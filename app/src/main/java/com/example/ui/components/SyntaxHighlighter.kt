package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.MacNetExtraColors

private val COMMON_KEYWORDS = setOf(
    "fun", "val", "var", "return", "if", "else", "when", "while", "for", "in", "const",
    "suspend", "import", "package", "class", "object", "data", "interface", "sealed", "enum",
    "def", "from", "as", "with", "lambda", "yield", "async", "await", "try", "catch", "except",
    "function", "let", "true", "false", "null", "None", "True", "False", "void", "include",
    "int", "float", "double", "char", "bool", "uint32_t", "usize", "fn", "use", "static", "pub",
    "mut", "impl", "struct", "match", "SELECT", "FROM", "WHERE", "WITH", "AS", "OVER",
    "PARTITION", "BY", "ORDER", "DESC", "ASC", "AND", "OR", "NOT", "JOIN", "GROUP", "LIMIT",
    "select", "from", "where", "with", "over", "partition", "by", "order", "desc", "asc",
    "MOV", "ADD", "SUB", "MUL", "DIV", "SHL", "SHR", "STR", "LDR", "JMP", "CMP", "NOP", "and", "or", "xor"
)

private val COMMON_TYPES = setOf(
    "Int", "IntArray", "String", "Boolean", "Pair", "List", "Map", "Set", "Long", "Double",
    "Any", "Unit", "AtomicUsize", "Ordering", "RANK", "COUNT", "SUM", "MAX", "MIN",
    "R1", "R2", "R3", "R4", "PC", "IR"
)

fun highlightSyntax(
    code: String,
    language: String,
    palette: MacNetExtraColors
): AnnotatedString {
    val isHashCommentLang = language.lowercase().let {
        "python" in it || "py" == it || "bash" in it || "sh" == it || "yaml" in it
    }
    val isAsmLang = language.lowercase().let { "asm" in it || "assembly" in it }
    val isSqlLang = language.lowercase().contains("sql")

    return buildAnnotatedString {
        append(code)
        addStyle(SpanStyle(color = palette.codeDefault), 0, code.length)

        var i = 0
        val n = code.length

        while (i < n) {
            val ch = code[i]

            // Line comments
            val isLineComment = (ch == '/' && i + 1 < n && code[i + 1] == '/') ||
                (isHashCommentLang && ch == '#') ||
                (isAsmLang && ch == ';') ||
                (isSqlLang && ch == '-' && i + 1 < n && code[i + 1] == '-')

            if (isLineComment) {
                val end = code.indexOf('\n', i).let { if (it == -1) n else it }
                addStyle(SpanStyle(color = palette.codeComment), i, end)
                i = end
                continue
            }

            // Preprocessor directive in C
            if (ch == '#' && !isHashCommentLang) {
                val end = code.indexOf('\n', i).let { if (it == -1) n else it }
                addStyle(SpanStyle(color = palette.codeType), i, end)
                i = end
                continue
            }

            // Annotation @lru_cache
            if (ch == '@') {
                var end = i + 1
                while (end < n && (code[end].isLetterOrDigit() || code[end] == '_')) end++
                addStyle(SpanStyle(color = palette.codeNumber), i, end)
                i = end
                continue
            }

            // Strings
            if (ch == '"' || ch == '\'') {
                val quote = ch
                var end = i + 1
                while (end < n) {
                    if (code[end] == '\\' && end + 1 < n) {
                        end += 2
                    } else if (code[end] == quote) {
                        end++
                        break
                    } else {
                        end++
                    }
                }
                addStyle(SpanStyle(color = palette.codeString), i, end)
                i = end
                continue
            }

            // Numbers / Hex / Binary literals
            if (ch.isDigit()) {
                var end = i + 1
                while (end < n && (code[end].isLetterOrDigit() || code[end] == '_' || code[end] == '.')) {
                    end++
                }
                addStyle(SpanStyle(color = palette.codeNumber), i, end)
                i = end
                continue
            }

            // Identifiers / Keywords / Function calls
            if (ch.isLetter() || ch == '_') {
                var end = i + 1
                while (end < n && (code[end].isLetterOrDigit() || code[end] == '_')) end++
                val word = code.substring(i, end)

                when {
                    word in COMMON_KEYWORDS -> {
                        addStyle(
                            SpanStyle(color = palette.codeKeyword, fontWeight = FontWeight.Medium),
                            i,
                            end
                        )
                    }
                    word in COMMON_TYPES || (word.first().isUpperCase() && word.any { it.isLowerCase() }) -> {
                        addStyle(SpanStyle(color = palette.codeType), i, end)
                    }
                    end < n && code[end] == '(' -> {
                        addStyle(SpanStyle(color = palette.codeFunction), i, end)
                    }
                }
                i = end
                continue
            }

            i++
        }
    }
}
