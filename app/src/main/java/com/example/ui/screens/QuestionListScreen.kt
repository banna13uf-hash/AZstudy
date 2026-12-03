package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChapterInfo
import com.example.model.QuestionType
import com.example.model.StudyQuestion
import com.example.model.SubjectId
import com.example.ui.components.QuestionStudyCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.SandstoneMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionListScreen(
    subjectId: SubjectId,
    chapterInfo: ChapterInfo?,
    questions: List<StudyQuestion>,
    initialQuestionId: String? = null,
    onBack: () -> Unit,
    onToggleBookmark: (StudyQuestion) -> Unit,
    onToggleCompleted: (StudyQuestion) -> Unit,
    onSelectMcqOption: (StudyQuestion, Int) -> Unit,
    onQuestionEngaged: (StudyQuestion) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    var localSearch by rememberSaveable { mutableStateOf("") }
    var hasRecordedInitial by rememberSaveable(subjectId.id, chapterInfo?.id) { mutableStateOf(false) }

    val selectedType = selectedTypeName?.let { QuestionType.fromWire(it) }

    val filtered = questions.filter { q ->
        val matchesType = selectedType == null || q.type == selectedType
        val query = localSearch.trim().lowercase()
        val matchesSearch = query.isEmpty() ||
            q.question.lowercase().contains(query) ||
            q.answer.lowercase().contains(query) ||
            q.chapterTitle.lowercase().contains(query)
        matchesType && matchesSearch
    }

    val listState = rememberLazyListState()

    LaunchedEffect(initialQuestionId, questions.size) {
        if (!initialQuestionId.isNullOrBlank() && filtered.isNotEmpty()) {
            val targetIdx = filtered.indexOfFirst { it.id == initialQuestionId }
            if (targetIdx >= 0) {
                listState.scrollToItem(targetIdx)
            }
        }
        if (!hasRecordedInitial && questions.isNotEmpty()) {
            val firstTarget = initialQuestionId?.let { id -> questions.firstOrNull { it.id == id } }
                ?: questions.first()
            onQuestionEngaged(firstTarget)
            hasRecordedInitial = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianIndigo, MidnightNavy)))
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = chapterInfo?.let { "Ch ${it.number}: ${it.title}" } ?: "${subjectId.displayName} (All)",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${filtered.size} of ${questions.size} Questions",
                        style = MaterialTheme.typography.labelMedium,
                        color = SandstoneMuted
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("questions_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = BrightGold
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightNavy)
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = localSearch,
                    onValueChange = { localSearch = it },
                    placeholder = {
                        Text("Search within ${subjectId.shortTitle}...", color = SandstoneMuted)
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = ImperialGold)
                    },
                    trailingIcon = {
                        if (localSearch.isNotEmpty()) {
                            IconButton(onClick = { localSearch = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = SandstoneMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ImperialGold,
                        unfocusedBorderColor = GoldBorderSubtle,
                        focusedTextColor = IvoryParchment,
                        unfocusedTextColor = IvoryParchment,
                        focusedContainerColor = DeepCardSurface,
                        unfocusedContainerColor = DeepCardSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("subject_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedTypeName = null },
                            label = { Text("All (${questions.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ImperialGold,
                                selectedLabelColor = MidnightNavy,
                                containerColor = RoyalSlate,
                                labelColor = IvoryParchment
                            ),
                            border = BorderStroke(1.dp, GoldBorderSubtle)
                        )
                    }
                    items(QuestionType.entries) { type ->
                        val count = questions.count { it.type == type }
                        if (count > 0) {
                            FilterChip(
                                selected = selectedType == type,
                                onClick = {
                                    selectedTypeName = if (selectedType == type) null else type.name
                                },
                                label = { Text("${type.shortLabel} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold,
                                    selectedLabelColor = MidnightNavy,
                                    containerColor = RoyalSlate,
                                    labelColor = IvoryParchment
                                ),
                                border = BorderStroke(1.dp, GoldBorderSubtle)
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.FilterList,
                                contentDescription = null,
                                tint = GoldBorderStrong,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Text(
                                text = "No questions match your filter.",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryParchment
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Clear the search bar or switch question type.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandstoneMuted
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { q ->
                            QuestionStudyCard(
                                question = q,
                                onToggleBookmark = { onToggleBookmark(q) },
                                onToggleCompleted = { onToggleCompleted(q) },
                                onSelectMcqOption = { idx -> onSelectMcqOption(q, idx) },
                                showSubjectBadge = chapterInfo == null,
                                onQuestionEngaged = { onQuestionEngaged(q) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}
