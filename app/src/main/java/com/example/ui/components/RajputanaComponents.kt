package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.QuestionType
import com.example.model.StudyQuestion
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.delay

@Composable
fun RajputanaRoyalCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = Brush.linearGradient(
        colors = if (highlightBorder) {
            listOf(BrightGold, ImperialGold, AntiqueBronze)
        } else {
            listOf(GoldBorderStrong, GoldBorderSubtle, AntiqueBronze.copy(alpha = 0.45f))
        }
    )

    val cardModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepCardSurface),
        border = BorderStroke(if (highlightBorder) 1.5.dp else 1.dp, borderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val bracketLen = 14.dp.toPx()
                    val strokeW = 1.5.dp.toPx()
                    val inset = 6.dp.toPx()
                    val gold = ImperialGold.copy(alpha = 0.35f)

                    drawLine(gold, Offset(inset, inset), Offset(inset + bracketLen, inset), strokeW)
                    drawLine(gold, Offset(inset, inset), Offset(inset, inset + bracketLen), strokeW)

                    val r = size.width - inset
                    val b = size.height - inset
                    drawLine(gold, Offset(r - bracketLen, b), Offset(r, b), strokeW)
                    drawLine(gold, Offset(r, b - bracketLen), Offset(r, b), strokeW)
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun RajputanaDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .drawBehind {
                val midY = size.height / 2f
                val midX = size.width / 2f
                val goldDim = ImperialGold.copy(alpha = 0.35f)

                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, goldDim, BrightGold, goldDim, Color.Transparent)
                    ),
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 1.dp.toPx()
                )

                val d = 4.5.dp.toPx()
                val diamond = Path().apply {
                    moveTo(midX, midY - d)
                    lineTo(midX + d, midY)
                    lineTo(midX, midY + d)
                    lineTo(midX - d, midY)
                    close()
                }
                drawPath(diamond, color = MidnightNavy)
                drawPath(diamond, color = ImperialGold, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
            }
    )
}

@Composable
fun RoyalProgressBar(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val fraction = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    LinearProgressIndicator(
        progress = { fraction },
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = ImperialGold,
        trackColor = ElevatedNavy,
        strokeCap = StrokeCap.Round
    )
}

@Composable
fun GoldTagChip(
    text: String,
    accentColor: Color = ImperialGold,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun QuestionStudyCard(
    question: StudyQuestion,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onSelectMcqOption: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showSubjectBadge: Boolean = false,
    onQuestionEngaged: (() -> Unit)? = null
) {
    var answerExpanded by rememberSaveable(question.id) { mutableStateOf(false) }
    var copiedJustNow by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(copiedJustNow) {
        if (copiedJustNow) {
            delay(2000L)
            copiedJustNow = false
        }
    }

    RajputanaRoyalCard(
        modifier = modifier.testTag("question_card_${question.id}"),
        highlightBorder = question.isCompleted
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ImperialGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, ImperialGold)
                ) {
                    Text(
                        text = "Q${question.numberInSubject}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                GoldTagChip(text = question.type.shortLabel, accentColor = WarmAmber)
                GoldTagChip(
                    text = "${question.marks} ${if (question.marks == 1) "Mark" else "Marks"}",
                    accentColor = SandstoneMuted
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("complete_btn_${question.id}")
                ) {
                    Icon(
                        imageVector = if (question.isCompleted) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.Outlined.CheckCircle
                        },
                        contentDescription = if (question.isCompleted) {
                            "Marked as revised"
                        } else {
                            "Mark as revised"
                        },
                        tint = if (question.isCompleted) RoyalEmerald else SandstoneMuted
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("bookmark_btn_${question.id}")
                ) {
                    Icon(
                        imageVector = if (question.isBookmarked) {
                            Icons.Filled.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = if (question.isBookmarked) {
                            "Remove bookmark"
                        } else {
                            "Bookmark question"
                        },
                        tint = if (question.isBookmarked) BrightGold else SandstoneMuted
                    )
                }
            }
        }

        if (showSubjectBadge) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${question.subjectId.displayName} • Ch ${question.chapterNumber}: ${question.chapterTitle}",
                style = MaterialTheme.typography.labelMedium,
                color = ImperialGold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = question.question,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = IvoryParchment
        )

        if (question.type == QuestionType.MCQ && question.options.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            val optionLabels = listOf("A", "B", "C", "D")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val selected = question.selectedMcqIndex == idx
                    val isCorrectOption = question.correctOptionIndex == idx
                    val hasAnswered = question.selectedMcqIndex != null

                    val containerColor = when {
                        hasAnswered && isCorrectOption -> EmeraldContainer
                        selected && !isCorrectOption -> CrimsonContainer
                        else -> RoyalSlate
                    }
                    val borderColor = when {
                        hasAnswered && isCorrectOption -> RoyalEmerald
                        selected && !isCorrectOption -> RubyCrimson
                        else -> GoldBorderSubtle
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(containerColor)
                            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectMcqOption(idx)
                                answerExpanded = true
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("mcq_${question.id}_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(borderColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryParchment
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryParchment,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasAnswered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Correct option",
                                tint = RoyalEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (selected && !isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = "Incorrect option",
                                tint = RubyCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                answerExpanded = !answerExpanded
                if (answerExpanded) {
                    onQuestionEngaged?.invoke()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("toggle_answer_${question.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldBorderStrong),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = ElevatedNavy.copy(alpha = 0.55f),
                contentColor = BrightGold
            )
        ) {
            Icon(
                imageVector = if (answerExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (answerExpanded) "Hide Answer & Solution" else "View Answer & Solution",
                style = MaterialTheme.typography.labelLarge
            )
        }

        AnimatedVisibility(
            visible = answerExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedNavy)
                    .border(1.dp, ImperialGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "MP Board Answer (${question.marks}M)",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                    }

                    TextButton(
                        onClick = {
                            val formatted = buildString {
                                append("Q: ${question.question}\n\n")
                                append("Answer:\n${question.answer}")
                                if (!question.solution.isNullOrBlank()) {
                                    append("\n\nExplanation:\n${question.solution}")
                                }
                            }
                            clipboardManager.setText(AnnotatedString(formatted))
                            copiedJustNow = true
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_answer_${question.id}")
                    ) {
                        Icon(
                            imageVector = if (copiedJustNow) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = "Copy answer",
                            tint = if (copiedJustNow) RoyalEmerald else BrightGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (copiedJustNow) "Copied" else "Copy",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (copiedJustNow) RoyalEmerald else BrightGold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = question.answer,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = IvoryParchment
                )

                if (!question.solution.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Explanation / Solution",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmAmber
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = question.solution,
                        style = MaterialTheme.typography.bodySmall,
                        color = SandstoneMuted
                    )
                }
            }
        }
    }
}
