package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.StudyQuestion
import com.example.ui.StudyLoadState
import com.example.ui.components.QuestionStudyCard
import com.example.ui.components.RajputanaDivider
import com.example.ui.components.RajputanaRoyalCard
import com.example.ui.components.RoyalProgressBar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SandstoneMuted

@Composable
fun BookmarksScreen(
    state: StudyLoadState.Ready,
    onToggleBookmark: (StudyQuestion) -> Unit,
    onToggleCompleted: (StudyQuestion) -> Unit,
    onSelectMcqOption: (StudyQuestion, Int) -> Unit,
    onQuestionEngaged: (StudyQuestion) -> Unit = {},
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookmarkedQuestions = remember(state.allQuestions) {
        state.allQuestions.filter { it.isBookmarked }
    }
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = RoyalSlate,
            titleContentColor = BrightGold,
            textContentColor = IvoryParchment,
            title = { Text("Reset Revision Progress?") },
            text = { Text("This clears all revised checkmarks and MCQ attempt highlights across subjects. Your bookmarks will remain saved.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", color = RubyCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = BrightGold)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianIndigo, MidnightNavy))),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "BOOKMARKS & PROGRESS",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold
                )
                RajputanaDivider()
            }

            item {
                RajputanaRoyalCard(highlightBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OVERALL SYLLABUS COMPLETION",
                                style = MaterialTheme.typography.labelMedium,
                                color = ImperialGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${state.totalCompleted} / ${state.totalQuestions} Revised",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryParchment
                            )
                        }
                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            border = BorderStroke(1.dp, GoldBorderStrong),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reset_progress_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Reset progress",
                                tint = BrightGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    RoyalProgressBar(completed = state.totalCompleted, total = state.totalQuestions)
                    Spacer(modifier = Modifier.height(12.dp))

                    state.subjectOverviews.forEach { ov ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ov.subjectId.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryParchment
                            )
                            Text(
                                text = "${ov.completedQuestions}/${ov.totalQuestions}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ov.completedQuestions == ov.totalQuestions && ov.totalQuestions > 0) {
                                    RoyalEmerald
                                } else {
                                    BrightGold
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SAVED QUESTIONS (${bookmarkedQuestions.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = BrightGold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (bookmarkedQuestions.isEmpty()) {
                item {
                    RajputanaRoyalCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = ImperialGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No Bookmarked Questions Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryParchment
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the bookmark icon on any question to save important board revision items here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandstoneMuted
                            )
                        }
                    }
                }
            } else {
                items(bookmarkedQuestions, key = { it.id }) { q ->
                    QuestionStudyCard(
                        question = q,
                        onToggleBookmark = { onToggleBookmark(q) },
                        onToggleCompleted = { onToggleCompleted(q) },
                        onSelectMcqOption = { idx -> onSelectMcqOption(q, idx) },
                        showSubjectBadge = true,
                        onQuestionEngaged = { onQuestionEngaged(q) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
