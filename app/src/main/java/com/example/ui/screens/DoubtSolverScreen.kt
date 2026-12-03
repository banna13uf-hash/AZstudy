package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.model.DoubtMarksOption
import com.example.model.DoubtMessage
import com.example.model.DoubtRole
import com.example.model.DoubtSession
import com.example.model.SubjectId
import com.example.ui.DoubtSolverUiState
import com.example.ui.components.GoldTagChip
import com.example.ui.components.RajputanaRoyalCard
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCardSurface
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianIndigo
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.RoyalSlate
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WarmAmber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtSolverScreen(
    messages: List<DoubtMessage>,
    sessions: List<DoubtSession>,
    doubtUiState: DoubtSolverUiState,
    selectedSubject: SubjectId,
    selectedMarks: DoubtMarksOption,
    hinglishMode: Boolean,
    pendingPhotoBitmap: Bitmap?,
    onSelectSubject: (SubjectId) -> Unit,
    onSelectMarks: (DoubtMarksOption) -> Unit,
    onToggleHinglish: (Boolean) -> Unit,
    onAttachImageUri: (Uri) -> Unit,
    onClearPendingPhoto: () -> Unit,
    onSendDoubt: (String, () -> Unit) -> Unit,
    onNewChat: () -> Unit,
    onClearChat: () -> Unit,
    onOpenSession: (DoubtSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onDismissError: () -> Unit,
    loadMessageBitmap: suspend (String) -> Bitmap?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var cameraPermissionMessage by remember { mutableStateOf<String?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    val listState = rememberLazyListState()
    val isBusy = doubtUiState is DoubtSolverUiState.Loading || doubtUiState is DoubtSolverUiState.Streaming

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            cameraPermissionMessage = null
            onAttachImageUri(uri)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCaptureUri
        pendingCaptureUri = null
        if (success && uri != null) {
            onAttachImageUri(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionMessage = null
            val uri = createTempCameraUri(context)
            if (uri != null) {
                pendingCaptureUri = uri
                takePictureLauncher.launch(uri)
            }
        } else {
            cameraPermissionMessage = "Camera permission denied. You can still pick a question photo from Gallery or type it below."
        }
    }

    LaunchedEffect(messages.size, doubtUiState) {
        val totalItems = messages.size + if (doubtUiState !is DoubtSolverUiState.Idle) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = RoyalSlate,
            titleContentColor = BrightGold,
            textContentColor = IvoryParchment,
            title = { Text("Clear This Chat?") },
            text = { Text("This deletes all messages in the current doubt conversation.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearChat()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = RubyCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = BrightGold)
                }
            }
        )
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ObsidianIndigo,
            contentColor = IvoryParchment
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "PREVIOUS DOUBT HISTORY",
                    style = MaterialTheme.typography.titleMedium,
                    color = BrightGold
                )
                Text(
                    text = "Saved offline for quick revision (${sessions.size} conversations)",
                    style = MaterialTheme.typography.bodySmall,
                    color = SandstoneMuted
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No past doubt chats saved yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SandstoneMuted
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            RajputanaRoyalCard(
                                onClick = {
                                    onOpenSession(session)
                                    showHistorySheet = false
                                },
                                modifier = Modifier.testTag("history_session_${session.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            GoldTagChip(text = session.subjectId.shortTitle, accentColor = WarmAmber)
                                            Text(
                                                text = formatTimestamp(session.updatedAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SandstoneMuted
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = session.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = IvoryParchment,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSession(session.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete doubt session",
                                            tint = SandstoneMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianIndigo, MidnightNavy)))
            .imePadding()
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "AI DOUBT SOLVER",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrightGold
                    )
                    Text(
                        text = "${selectedSubject.shortTitle} • ${selectedMarks.label}${if (hinglishMode) " • Hinglish" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandstoneMuted
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("doubt_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = BrightGold
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { showHistorySheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("doubt_history_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = "Previous Doubt History",
                        tint = BrightGold
                    )
                }
                IconButton(
                    onClick = {
                        inputText = ""
                        onNewChat()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("doubt_new_chat_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddComment,
                        contentDescription = "New Chat",
                        tint = BrightGold
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("doubt_clear_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "Clear Chat",
                            tint = SandstoneMuted
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightNavy)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            ) {
                // Subject selector row (All 6 Subjects)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SubjectId.entries) { subject ->
                        FilterChip(
                            selected = selectedSubject == subject,
                            onClick = { onSelectSubject(subject) },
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

                // Marks target + Hinglish toggle row
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = hinglishMode,
                            onClick = { onToggleHinglish(!hinglishMode) },
                            label = { Text("Simple Hinglish") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalEmerald,
                                selectedLabelColor = MidnightNavy,
                                containerColor = RoyalSlate,
                                labelColor = IvoryParchment
                            ),
                            border = BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier.testTag("toggle_hinglish_chip")
                        )
                    }
                    items(DoubtMarksOption.entries) { option ->
                        FilterChip(
                            selected = selectedMarks == option,
                            onClick = { onSelectMarks(option) },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarmAmber,
                                selectedLabelColor = MidnightNavy,
                                containerColor = RoyalSlate,
                                labelColor = IvoryParchment
                            ),
                            border = BorderStroke(1.dp, GoldBorderSubtle)
                        )
                    }
                }

                // Chat Messages List
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (messages.isEmpty() && doubtUiState is DoubtSolverUiState.Idle) {
                        item {
                            DoubtWelcomeCard(
                                subject = selectedSubject,
                                onSampleClick = { sample -> inputText = sample }
                            )
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        DoubtMessageBubble(
                            message = msg,
                            loadMessageBitmap = loadMessageBitmap
                        )
                    }

                    when (doubtUiState) {
                        is DoubtSolverUiState.Loading -> {
                            item {
                                RajputanaRoyalCard {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = BrightGold,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Solving your MP Board ${selectedSubject.shortTitle} doubt...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BrightGold
                                        )
                                    }
                                }
                            }
                        }

                        is DoubtSolverUiState.Streaming -> {
                            item {
                                StreamingTutorBubble(partialText = doubtUiState.partialText)
                            }
                        }

                        is DoubtSolverUiState.Error -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CrimsonContainer,
                                    border = BorderStroke(1.dp, RubyCrimson),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.ErrorOutline,
                                                contentDescription = null,
                                                tint = RubyCrimson,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "AI Doubt Solver Notice",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IvoryParchment
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = doubtUiState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IvoryParchment
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = onDismissError) {
                                                Text("Dismiss", color = SandstoneMuted)
                                            }
                                            if (!doubtUiState.retryQuestionText.isNullOrBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val retryText = doubtUiState.retryQuestionText
                                                        onDismissError()
                                                        onSendDoubt(retryText) {}
                                                    },
                                                    border = BorderStroke(1.dp, BrightGold)
                                                ) {
                                                    Text("Retry", color = BrightGold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is DoubtSolverUiState.Idle -> Unit
                    }
                }

                // Graceful camera permission denial notice
                if (cameraPermissionMessage != null) {
                    Surface(
                        color = ElevatedNavy,
                        border = BorderStroke(1.dp, WarmAmber.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cameraPermissionMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryParchment,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { cameraPermissionMessage = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close notice", tint = SandstoneMuted)
                            }
                        }
                    }
                }

                // Pending Photo Attachment Strip
                if (pendingPhotoBitmap != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedNavy)
                            .border(1.dp, ImperialGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = pendingPhotoBitmap.asImageBitmap(),
                            contentDescription = "Attached question photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Question photo attached",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold
                            )
                            Text(
                                text = "Add follow-up text or tap Send directly",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandstoneMuted
                            )
                        }
                        IconButton(
                            onClick = onClearPendingPhoto,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove attached photo",
                                tint = RubyCrimson
                            )
                        }
                    }
                }

                // Composer Input Bar
                Surface(
                    color = ObsidianIndigo,
                    border = BorderStroke(1.dp, GoldBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        IconButton(
                            onClick = {
                                galleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("doubt_gallery_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = "Upload photo from gallery",
                                tint = BrightGold
                            )
                        }

                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    cameraPermissionMessage = null
                                    val uri = createTempCameraUri(context)
                                    if (uri != null) {
                                        pendingCaptureUri = uri
                                        takePictureLauncher.launch(uri)
                                    }
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("doubt_camera_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "Capture question with camera",
                                tint = BrightGold
                            )
                        }

                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = "Type question or follow-up...",
                                    color = SandstoneMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            maxLines = 4,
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
                                .weight(1f)
                                .testTag("doubt_input_field")
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        val canSend = !isBusy && (inputText.isNotBlank() || pendingPhotoBitmap != null)
                        IconButton(
                            onClick = {
                                val messageToSend = inputText
                                onSendDoubt(messageToSend) {
                                    inputText = ""
                                }
                            },
                            enabled = canSend,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (canSend) BrightGold else ElevatedNavy)
                                .testTag("send_doubt_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send doubt",
                                tint = if (canSend) MidnightNavy else SandstoneMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoubtWelcomeCard(
    subject: SubjectId,
    onSampleClick: (String) -> Unit
) {
    val samples = remember(subject) {
        when (subject) {
            SubjectId.MATHS_STANDARD -> listOf(
                "Prove that sqrt(3) is an irrational number for 3 marks.",
                "Find the roots of quadratic equation 2x^2 - 7x + 3 = 0 step by step."
            )
            SubjectId.SCIENCE -> listOf(
                "State Ohm's law, write V = IR formula and describe labelled circuit diagram for 3 marks.",
                "Explain double circulation in humans with why it is important for 4 marks."
            )
            SubjectId.SOCIAL_SCIENCE -> listOf(
                "Explain four key features of the Belgian Model of power-sharing for 4 marks.",
                "Describe the Salt March (1930) and why salt became a symbol of resistance."
            )
            SubjectId.HINDI -> listOf(
                "सूरदास के पदों के आधार पर गोपियों ने उद्धव के व्यवहार की तुलना किससे की है? (2 अंक)",
                "संधि और समास में तीन प्रमुख अंतर उदाहरण सहित लिखिए।"
            )
            SubjectId.ENGLISH -> listOf(
                "Write a 4-mark formal application to your Principal for 3 days sick leave.",
                "Explain the symbolism of fire and ice in Robert Frost's poem 'Fire and Ice'."
            )
            SubjectId.SANSKRIT -> listOf(
                "'बुद्धिर्बलवती सदा' पाठस्य कथासारं सरल-भाषया लिखत।",
                "निम्नलिखितस्य सन्धि-विच्छेदं कुरुत: जगदीशः, नमस्ते, स्वागतम्।"
            )
        }
    }

    RajputanaRoyalCard(highlightBorder = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = BrightGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "A Z STUDY AI MENTOR • ${subject.displayName.uppercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = BrightGold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Ask any MP Board Class 10 question, upload a notebook photo from Gallery, or capture a question paper with your Camera. Answers adapt to your selected marks (1M–5M) and Simple Hinglish mode.",
            style = MaterialTheme.typography.bodySmall,
            color = IvoryParchment
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "TRY AN EXAMPLE PROMPT:",
            style = MaterialTheme.typography.labelSmall,
            color = ImperialGold
        )
        Spacer(modifier = Modifier.height(6.dp))
        samples.forEach { sample ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ElevatedNavy,
                border = BorderStroke(1.dp, GoldBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onSampleClick(sample) }
            ) {
                Text(
                    text = sample,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmAmber,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun DoubtMessageBubble(
    message: DoubtMessage,
    loadMessageBitmap: suspend (String) -> Bitmap?
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

    val isUser = message.role == DoubtRole.USER
    val attachedBitmap by produceState<Bitmap?>(initialValue = null, key1 = message.imagePath) {
        value = message.imagePath?.let { loadMessageBitmap(it) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) ElevatedNavy else DeepCardSurface,
            border = BorderStroke(
                width = 1.dp,
                color = if (isUser) GoldBorderStrong else GoldBorderSubtle
            ),
            modifier = Modifier.widthIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) {
                            "YOU • ${message.subjectId.shortTitle} (${message.marksLabel})"
                        } else {
                            "AI BOARD MENTOR • ${message.subjectId.shortTitle}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUser) WarmAmber else BrightGold
                    )

                    if (!isUser) {
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(message.text))
                                copied = true
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("copy_ai_reply_${message.id}")
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = "Copy AI answer",
                                tint = if (copied) RoyalEmerald else BrightGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (copied) "Copied" else "Copy",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (copied) RoyalEmerald else BrightGold
                            )
                        }
                    }
                }

                if (attachedBitmap != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Image(
                        bitmap = attachedBitmap!!.asImageBitmap(),
                        contentDescription = "Question photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryParchment
                )
            }
        }
    }
}

@Composable
private fun StreamingTutorBubble(partialText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
            color = DeepCardSurface,
            border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.65f)),
            modifier = Modifier.widthIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = BrightGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI BOARD MENTOR (Typing...)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = partialText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryParchment
                )
            }
        }
    }
}

private fun createTempCameraUri(context: Context): Uri? = runCatching {
    val dir = File(context.cacheDir, "doubt_captures").apply { mkdirs() }
    val photoFile = File.createTempFile("doubt_", ".jpg", dir)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}.getOrNull()

private fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}
