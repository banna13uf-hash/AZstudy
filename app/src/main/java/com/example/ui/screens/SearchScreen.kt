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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.StudyQuestion
import com.example.model.SubjectId
import com.example.ui.components.QuestionStudyCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.SandstoneMuted

@Composable
fun SearchScreen(
    query: String,
    selectedSubject: SubjectId?,
    results: List<StudyQuestion>,
    onQueryChange: (String) -> Unit,
    onSubjectFilterChange: (SubjectId?) -> Unit,
    onToggleBookmark: (StudyQuestion) -> Unit,
    onToggleCompleted: (StudyQuestion) -> Unit,
    onSelectMcqOption: (StudyQuestion, Int) -> Unit,
    onQuestionEngaged: (StudyQuestion) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianIndigo, MidnightNavy))),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .padding(top = 12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "SEARCH QUESTION BANK",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold
                )
                Text(
                    text = "Search instantly offline across all 1,200 questions & board answers",
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text("Type keyword, theorem, poet, formula, date...", color = SandstoneMuted)
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = ImperialGold)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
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
                        .testTag("global_search_input")
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { onSubjectFilterChange(null) },
                        label = { Text("All 6 Subjects") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ImperialGold,
                            selectedLabelColor = MidnightNavy,
                            containerColor = RoyalSlate,
                            labelColor = IvoryParchment
                        ),
                        border = BorderStroke(1.dp, GoldBorderSubtle)
                    )
                }
                items(SubjectId.questionBankSubjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = {
                            onSubjectFilterChange(if (selectedSubject == subject) null else subject)
                        },
                        label = { Text(subject.shortTitle) },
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

            if (query.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.ManageSearch,
                            contentDescription = null,
                            tint = ImperialGold.copy(alpha = 0.7f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Search 1,200 Offline Questions",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryParchment
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try \"Ohm\", \"Trigonometry\", \"Federalism\", \"Lencho\", \"सूरदास\", or \"सन्धि\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = SandstoneMuted
                        )
                    }
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching questions found for \"$query\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SandstoneMuted
                    )
                }
            } else {
                Text(
                    text = "${results.size} results found",
                    style = MaterialTheme.typography.labelMedium,
                    color = ImperialGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { it.id }) { q ->
                        QuestionStudyCard(
                            question = q,
                            onToggleBookmark = { onToggleBookmark(q) },
                            onToggleCompleted = { onToggleCompleted(q) },
                            onSelectMcqOption = { idx -> onSelectMcqOption(q, idx) },
                            showSubjectBadge = true,
                            onQuestionEngaged = { onQuestionEngaged(q) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}
