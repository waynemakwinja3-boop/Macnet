package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiStreamState
import com.example.data.BookmarkedSnippetEntity
import com.example.data.CodeSnippet
import com.example.data.CodeTask
import com.example.data.CurriculumRepository
import com.example.ui.components.CodeBlockCard
import com.example.ui.components.MacNetAssetImage
import com.example.ui.components.MarkdownContent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalMacNetColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeLabScreen(
    bookmarkedEntities: List<BookmarkedSnippetEntity>,
    bookmarkedIds: Set<String>,
    workbenchState: AiStreamState,
    onToggleBookmark: (CodeSnippet) -> Unit,
    onSaveAiSnippet: (language: String, code: String) -> Unit,
    onRunWorkbench: (CodeTask, String, String) -> Unit,
    onResetWorkbench: () -> Unit,
    onSendToResearch: (String) -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showWorkbenchSheet by remember { mutableStateOf(false) }

    val savedSnippets = remember(bookmarkedEntities) {
        bookmarkedEntities.map { e ->
            CodeSnippet(
                id = e.snippetId,
                title = e.title,
                language = e.language,
                category = e.category,
                complexity = e.complexity,
                description = e.description,
                code = e.code,
                keyTakeaway = e.keyTakeaway,
                isUserSaved = e.isUserSaved
            )
        }
    }

    val displayedSnippets = remember(selectedFilter, savedSnippets) {
        when (selectedFilter) {
            "All" -> CurriculumRepository.curatedSnippets
            "Saved" -> savedSnippets
            else -> CurriculumRepository.curatedSnippets.filter { it.language == selectedFilter }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Coding Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.5f)
                    ) {
                        MacNetAssetImage(
                            resId = R.drawable.img_banner_coding_1798496736971,
                            contentDescription = stringResource(R.string.cd_banner_coding),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x44070B12), Color(0xEB070B12))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "PROGRAMMING PATTERNS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6EE7B7)
                            )
                            Text(
                                text = "Code Lab",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Study real algorithms, copy snippets, or analyze your own code with Gemini AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // AI Code Workbench Launcher Card
            item {
                Surface(
                    onClick = { showWorkbenchSheet = true },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (LocalMacNetColors.current.isDark) 0.42f else 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_code_workbench_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "AI Code Workbench",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Explain, debug, optimize, convert, or generate code live",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Language Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurriculumRepository.codeLanguages.forEach { lang ->
                        val label = if (lang == "Saved") "Saved (${savedSnippets.size})" else lang
                        FilterChip(
                            selected = selectedFilter == lang,
                            onClick = { selectedFilter = lang },
                            label = { Text(label) },
                            modifier = Modifier.testTag("code_filter_$lang")
                        )
                    }
                }
            }

            if (displayedSnippets.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Code,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No saved snippets yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Bookmark any code card or save code blocks straight from Gemini AI research replies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayedSnippets, key = { it.id }) { snippet ->
                    SnippetCard(
                        snippet = snippet,
                        isBookmarked = snippet.id in bookmarkedIds,
                        onToggleBookmark = { onToggleBookmark(snippet) },
                        onCopied = onCopied,
                        onExplain = {
                            onSendToResearch(
                                "Explain how this ${snippet.language} implementation of '${snippet.title}' works step by step and analyze edge cases:\n```${snippet.language.lowercase()}\n${snippet.code}\n```"
                            )
                        },
                        onOptimize = {
                            onSendToResearch(
                                "Review and optimize this ${snippet.language} snippet for readability, safety, and performance:\n```${snippet.language.lowercase()}\n${snippet.code}\n```"
                            )
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showWorkbenchSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showWorkbenchSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CodeWorkbenchSheetContent(
                state = workbenchState,
                onClose = { showWorkbenchSheet = false },
                onRun = onRunWorkbench,
                onReset = onResetWorkbench,
                onCopied = onCopied,
                onSaveSnippet = onSaveAiSnippet
            )
        }
    }
}

@Composable
private fun SnippetCard(
    snippet: CodeSnippet,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onCopied: () -> Unit,
    onExplain: () -> Unit,
    onOptimize: () -> Unit
) {
    val extra = LocalMacNetColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = snippet.language,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = snippet.complexity,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = snippet.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = snippet.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${snippet.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark_snippet),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            CodeBlockCard(
                code = snippet.code,
                language = snippet.language,
                onCopied = onCopied
            )

            Text(
                text = "Takeaway: ${snippet.keyTakeaway}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExplain,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explain")
                }
                OutlinedButton(
                    onClick = onOptimize,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Optimize")
                }
            }
        }
    }
}

@Composable
private fun CodeWorkbenchSheetContent(
    state: AiStreamState,
    onClose: () -> Unit,
    onRun: (CodeTask, String, String) -> Unit,
    onReset: () -> Unit,
    onCopied: () -> Unit,
    onSaveSnippet: (language: String, code: String) -> Unit
) {
    var selectedTask by remember { mutableStateOf(CodeTask.EXPLAIN) }
    var targetLanguage by remember { mutableStateOf("Python") }
    var inputText by remember { mutableStateOf("") }
    val langs = listOf("Python", "Kotlin", "JavaScript", "C++", "Rust", "SQL", "Go")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("AI Code Workbench", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Powered by Gemini AI Logic",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Close workbench")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CodeTask.entries.forEach { task ->
                FilterChip(
                    selected = selectedTask == task,
                    onClick = { selectedTask = task },
                    label = { Text(task.label) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            langs.forEach { lang ->
                FilterChip(
                    selected = targetLanguage == lang,
                    onClick = { targetLanguage = lang },
                    label = { Text(lang) }
                )
            }
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = {
                Text(
                    if (selectedTask == CodeTask.GENERATE) "Describe the program or algorithm you want"
                    else "Paste code to ${selectedTask.label.lowercase()}"
                )
            },
            placeholder = {
                Text(
                    if (selectedTask == CodeTask.GENERATE) "e.g. LRU cache with O(1) get and put"
                    else "def search(arr, x): ..."
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
            minLines = 4,
            maxLines = 8,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workbench_code_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onRun(selectedTask, targetLanguage, inputText) },
                enabled = inputText.isNotBlank() && state !is AiStreamState.Thinking,
                modifier = Modifier
                    .weight(1f)
                    .testTag("workbench_run_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${selectedTask.label} with Gemini")
            }
            if (state !is AiStreamState.Idle) {
                OutlinedButton(onClick = onReset, shape = RoundedCornerShape(12.dp)) {
                    Text("Clear")
                }
            }
        }

        when (state) {
            is AiStreamState.Idle -> Unit
            is AiStreamState.Thinking -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Text("Analyzing code with Gemini…", style = MaterialTheme.typography.bodyMedium)
                }
            }
            is AiStreamState.Streaming -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    MarkdownContent(
                        markdown = state.partialText,
                        onCopied = onCopied,
                        onSaveSnippet = onSaveSnippet,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            is AiStreamState.Error -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
