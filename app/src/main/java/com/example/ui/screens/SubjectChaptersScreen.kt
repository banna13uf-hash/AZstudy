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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ChapterInfo
import com.example.model.SubjectId
import com.example.model.SubjectOverview
import com.example.ui.components.GoldTagChip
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
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WarmAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectChaptersScreen(
    subjectId: SubjectId,
    overview: SubjectOverview?,
    chapters: List<ChapterInfo>,
    onBack: () -> Unit,
    onOpenAllQuestions: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onOpenSocialPdfVault: (() -> Unit)? = null,
    pdfReadyCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianIndigo, MidnightNavy)))
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = subjectId.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrightGold
                    )
                    Text(
                        text = "${chapters.size} Chapters • ${overview?.totalQuestions ?: 200} Questions",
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
                        .testTag("chapters_back_btn")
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    RajputanaRoyalCard(highlightBorder = true) {
                        val completed = overview?.completedQuestions ?: 0
                        val total = overview?.totalQuestions ?: 200
                        Text(
                            text = "SUBJECT MASTERY",
                            style = MaterialTheme.typography.labelMedium,
                            color = ImperialGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completed of $total Questions Revised",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryParchment
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        RoyalProgressBar(completed = completed, total = total)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOpenAllQuestions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("open_all_questions_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = MidnightNavy
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryBooks,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Browse All $total Questions",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                if (subjectId.hasPdfVault && onOpenSocialPdfVault != null) {
                    item {
                        RajputanaRoyalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PictureAsPdf,
                                    contentDescription = "Original Social Science PDF Vault",
                                    tint = WarmAmber,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ORIGINAL SOCIAL SCIENCE PDF VAULT",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmAmber
                                    )
                                    Text(
                                        text = "$pdfReadyCount / 2 Unchanged Source PDFs Ready Offline",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryParchment
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onOpenSocialPdfVault,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_social_pdf_vault_btn"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldBorderStrong),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                            ) {
                                Text("Open Unchanged PDFs")
                            }
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            text = "SYLLABUS CHAPTERS (2026–27)",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold
                        )
                        RajputanaDivider()
                    }
                }

                items(chapters, key = { it.id }) { chapter ->
                    RajputanaRoyalCard(
                        onClick = { onOpenChapter(chapter.id) },
                        modifier = Modifier.testTag("chapter_card_${chapter.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ImperialGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ImperialGold),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${chapter.number}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BrightGold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryParchment
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GoldTagChip(text = "${chapter.totalQuestions} Questions")
                                    if (chapter.completedCount > 0) {
                                        Text(
                                            text = "${chapter.completedCount}/${chapter.totalQuestions} Done",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalEmerald
                                        )
                                    }
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Chapter ${chapter.number}",
                                tint = ImperialGold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        RoyalProgressBar(
                            completed = chapter.completedCount,
                            total = chapter.totalQuestions
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
