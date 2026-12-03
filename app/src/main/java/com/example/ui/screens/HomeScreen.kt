package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.StudyResumeState
import com.example.model.SubjectId
import com.example.model.SubjectOverview
import com.example.ui.StudyLoadState
import com.example.ui.components.GoldTagChip
import com.example.ui.components.RajputanaDivider
import com.example.ui.components.RajputanaRoyalCard
import com.example.ui.components.RoyalProgressBar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalSapphire
import com.example.ui.theme.SaffronAccent
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WarmAmber

@Composable
fun HomeScreen(
    state: StudyLoadState.Ready,
    resumeState: StudyResumeState?,
    onSubjectClick: (SubjectId) -> Unit,
    onOpenSocialPdfVault: () -> Unit,
    onOpenDoubtSolver: () -> Unit,
    onResumeStudy: (StudyResumeState) -> Unit,
    onOpenBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pdfReadyCount = state.socialPdfDocs.count { it.isAvailable }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightNavy, ObsidianIndigo, MidnightNavy)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Rajputana Royal Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, GoldBorderStrong, RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rajputana_banner),
                        contentDescription = "A Z STUDY Rajputana royal banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MidnightNavy.copy(alpha = 0.55f),
                                        MidnightNavy.copy(alpha = 0.85f),
                                        MidnightNavy.copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_az_crest),
                                        contentDescription = "A Z STUDY crest",
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, ImperialGold, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "A Z STUDY",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = BrightGold
                                        )
                                        Text(
                                            text = "MP BOARD CLASS 10 • 2026–27",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IvoryParchment.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalEmerald.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, RoyalEmerald.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.OfflinePin,
                                            contentDescription = null,
                                            tint = RoyalEmerald,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Offline Bank",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalEmerald
                                        )
                                    }
                                }
                                GoldTagChip(text = "1,200 IMP Qs • Maths Std")
                            }
                        }
                    }
                }
            }

            // Prominent AI DOUBT SOLVER CTA
            item {
                RajputanaRoyalCard(highlightBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ImperialGold.copy(alpha = 0.2f))
                                .border(1.dp, BrightGold, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AI Doubt Solver",
                                tint = BrightGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "INSTANT BOARD MENTOR",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                            Text(
                                text = "Ask by Text, Camera or Gallery Photo",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = IvoryParchment
                            )
                            Text(
                                text = "Step-by-step solutions • Marks-wise & Simple Hinglish",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandstoneMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenDoubtSolver,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("ai_doubt_solver_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrightGold,
                            contentColor = MidnightNavy
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI DOUBT SOLVER",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Resume Studying Card (if student has studied any question)
            if (resumeState != null) {
                item {
                    RajputanaRoyalCard(
                        onClick = { onResumeStudy(resumeState) },
                        modifier = Modifier.testTag("resume_study_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = RoyalEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RoyalEmerald),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Resume studying",
                                        tint = RoyalEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RESUME STUDYING • ${resumeState.subjectId.shortTitle.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalEmerald
                                )
                                Text(
                                    text = resumeState.chapterTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = IvoryParchment,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = resumeState.questionPrompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandstoneMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GoldTagChip(text = "Continue", accentColor = BrightGold)
                        }
                    }
                }
            }

            // Overall Progress & Quick Bookmark Summary Card
            item {
                RajputanaRoyalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REVISION PROGRESS",
                                style = MaterialTheme.typography.labelMedium,
                                color = ImperialGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${state.totalCompleted} / ${state.totalQuestions} Questions Revised",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryParchment
                            )
                        }

                        Surface(
                            onClick = onOpenBookmarks,
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedNavy,
                            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_bookmarks_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = "Bookmarked questions",
                                    tint = BrightGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${state.totalBookmarked}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrightGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    RoyalProgressBar(completed = state.totalCompleted, total = state.totalQuestions)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${state.totalQuestions} MP Board 2026–27 IMP questions across all 6 subjects + $pdfReadyCount/2 unchanged Social Science PDFs",
                        style = MaterialTheme.typography.bodySmall,
                        color = SandstoneMuted
                    )
                }
            }

            item {
                Column {
                    Text(
                        text = "ALL 6 SUBJECTS (200 IMP Qs EACH)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrightGold
                    )
                    RajputanaDivider()
                }
            }

            // All 6 Subjects (200 Questions Each)
            items(state.subjectOverviews, key = { it.subjectId.id }) { overview ->
                SubjectDashboardCard(
                    overview = overview,
                    pdfReadyCount = if (overview.subjectId.hasPdfVault) pdfReadyCount else null,
                    onClick = { onSubjectClick(overview.subjectId) },
                    onOpenPdfVault = if (overview.subjectId.hasPdfVault) onOpenSocialPdfVault else null
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SubjectDashboardCard(
    overview: SubjectOverview,
    pdfReadyCount: Int?,
    onClick: () -> Unit,
    onOpenPdfVault: (() -> Unit)?
) {
    val (icon, accent) = subjectVisuals(overview.subjectId)

    RajputanaRoyalCard(
        onClick = onClick,
        modifier = Modifier.testTag("subject_card_${overview.subjectId.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = overview.subjectId.displayName,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = overview.subjectId.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryParchment,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = overview.subjectId.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldTagChip(
                        text = "${overview.totalQuestions} Qs",
                        accentColor = BrightGold
                    )
                    if (pdfReadyCount != null) {
                        GoldTagChip(
                            text = "$pdfReadyCount/2 PDFs",
                            accentColor = if (pdfReadyCount == 2) RoyalEmerald else WarmAmber
                        )
                    }
                    if (overview.completedQuestions > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = RoyalEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${overview.completedQuestions}/${overview.totalQuestions}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalEmerald
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${overview.subjectId.displayName}",
                tint = ImperialGold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        RoyalProgressBar(
            completed = overview.completedQuestions,
            total = overview.totalQuestions
        )
        if (onOpenPdfVault != null) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenPdfVault,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("home_open_social_pdf_vault"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GoldBorderStrong),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmAmber)
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Open Unchanged Original Social Science PDFs",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private fun subjectVisuals(subjectId: SubjectId): Pair<ImageVector, Color> = when (subjectId) {
    SubjectId.MATHS_STANDARD -> Icons.Filled.Calculate to BrightGold
    SubjectId.SCIENCE -> Icons.Filled.Science to RoyalEmerald
    SubjectId.SOCIAL_SCIENCE -> Icons.Filled.Public to SaffronAccent
    SubjectId.HINDI -> Icons.Filled.Translate to SaffronAccent
    SubjectId.ENGLISH -> Icons.Filled.MenuBook to RoyalSapphire
    SubjectId.SANSKRIT -> Icons.Filled.Translate to WarmAmber
}
