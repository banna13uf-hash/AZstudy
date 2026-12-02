package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SocialPdfDocument
import com.example.model.SocialPdfSlot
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
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.WarmAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScienceScreen(
    pdfDocs: List<SocialPdfDocument>,
    statusMessage: String?,
    onBack: () -> Unit,
    onImportPdf: (SocialPdfSlot, Uri) -> Unit,
    onRemovePdf: (SocialPdfSlot) -> Unit,
    onOpenPdf: (SocialPdfSlot) -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingSlot by remember { mutableStateOf(SocialPdfSlot.PDF_1) }
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportPdf(pendingSlot, uri)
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
                        text = "Social Science",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrightGold
                    )
                    Text(
                        text = "Strict PDF Vault • Unchanged Source Pages",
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
                        .testTag("social_back_btn")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    RajputanaRoyalCard(highlightBorder = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = BrightGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "STRICT SOURCE PRESERVATION",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Social Science includes only your two supplied PDF files in their exact original page order—with no invented, rewritten, deleted, or chapter-reorganized questions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryParchment.copy(alpha = 0.9f)
                        )
                        if (pdfDocs.any { !it.isAvailable }) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Upload your two Social Science PDFs in chat to bundle them directly into the APK, or select them from this device below for offline storage.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmAmber
                            )
                        }
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedNavy,
                            border = BorderStroke(1.dp, ImperialGold),
                            onClick = onDismissStatus
                        ) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = BrightGold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            text = "SUPPLIED SOCIAL SCIENCE PDFS",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrightGold
                        )
                        RajputanaDivider()
                    }
                }

                items(pdfDocs, key = { it.slot.slotId }) { doc ->
                    SocialPdfSlotCard(
                        doc = doc,
                        onOpenPdf = { onOpenPdf(doc.slot) },
                        onPickPdf = {
                            pendingSlot = doc.slot
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        },
                        onRemovePdf = { onRemovePdf(doc.slot) }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SocialPdfSlotCard(
    doc: SocialPdfDocument,
    onOpenPdf: () -> Unit,
    onPickPdf: () -> Unit,
    onRemovePdf: () -> Unit
) {
    RajputanaRoyalCard(
        highlightBorder = doc.isAvailable,
        modifier = Modifier.testTag("social_pdf_card_${doc.slot.slotId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.PictureAsPdf,
                    contentDescription = null,
                    tint = if (doc.isAvailable) RoyalEmerald else WarmAmber,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doc.slot.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrightGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = doc.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (doc.isAvailable) IvoryParchment else SandstoneMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            GoldTagChip(
                text = if (doc.isAvailable) "${doc.totalPages} Pages" else "Awaiting PDF",
                accentColor = if (doc.isAvailable) RoyalEmerald else WarmAmber
            )
        }

        if (doc.isAvailable) {
            Spacer(modifier = Modifier.height(10.dp))
            RoyalProgressBar(
                completed = (doc.lastPage + 1).coerceAtMost(doc.totalPages),
                total = doc.totalPages
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = RoyalEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Last read: Page ${doc.lastPage + 1} of ${doc.totalPages} (Original order preserved)",
                    style = MaterialTheme.typography.labelMedium,
                    color = SandstoneMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (doc.isAvailable) {
                Button(
                    onClick = onOpenPdf,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_pdf_btn_${doc.slot.slotId}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ImperialGold,
                        contentColor = MidnightNavy
                    )
                ) {
                    Text(
                        text = "Open PDF",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (!doc.isBundledAsset) {
                    OutlinedButton(
                        onClick = onRemovePdf,
                        border = BorderStroke(1.dp, RubyCrimson.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("remove_pdf_btn_${doc.slot.slotId}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove imported PDF",
                            tint = RubyCrimson
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onPickPdf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("load_pdf_btn_${doc.slot.slotId}"),
                    border = BorderStroke(1.dp, GoldBorderStrong),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                ) {
                    Icon(
                        imageVector = Icons.Filled.UploadFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Load ${doc.slot.label} from Device (Offline)")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialPdfViewerScreen(
    doc: SocialPdfDocument,
    renderPage: suspend (SocialPdfDocument, Int, Int) -> Bitmap?,
    onPageChanged: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPage by remember(doc.slot.slotId) {
        mutableIntStateOf(doc.lastPage.coerceIn(0, (doc.totalPages - 1).coerceAtLeast(0)))
    }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val targetWidthPx = with(density) {
        (configuration.screenWidthDp.dp.toPx() * 2f).toInt().coerceIn(1080, 2000)
    }

    LaunchedEffect(doc.pathOrAsset, currentPage) {
        isRendering = true
        zoomScale = 1f
        panOffset = Offset.Zero
        pageBitmap = renderPage(doc, currentPage, targetWidthPx)
        isRendering = false
        onPageChanged(currentPage)
    }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (zoomScale * zoomChange).coerceIn(1f, 3f)
        zoomScale = nextScale
        if (nextScale > 1f) {
            panOffset += panChange
        } else {
            panOffset = Offset.Zero
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = doc.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Page ${currentPage + 1} of ${doc.totalPages} • Original Order",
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
                        .testTag("pdf_viewer_back_btn")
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
                    onClick = {
                        zoomScale = (zoomScale - 0.35f).coerceAtLeast(1f)
                        if (zoomScale == 1f) panOffset = Offset.Zero
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = IvoryParchment)
                }
                IconButton(
                    onClick = { zoomScale = (zoomScale + 0.35f).coerceAtMost(3f) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = BrightGold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightNavy)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(ObsidianIndigo),
            contentAlignment = Alignment.Center
        ) {
            if (isRendering && pageBitmap == null) {
                CircularProgressIndicator(color = ImperialGold)
            } else if (pageBitmap != null) {
                val bmp = pageBitmap!!
                val ratio = (bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)).coerceIn(0.3f, 3f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Page ${currentPage + 1} of ${doc.displayName}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .fillMaxWidth()
                            .aspectRatio(ratio)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .graphicsLayer(
                                scaleX = zoomScale,
                                scaleY = zoomScale,
                                translationX = panOffset.x,
                                translationY = panOffset.y
                            )
                            .transformable(state = transformState)
                    )
                }
            } else {
                Text(
                    text = "Unable to render this PDF page.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SandstoneMuted
                )
            }
        }

        // Bottom Page Navigation Bar
        Surface(
            color = MidnightNavy,
            border = BorderStroke(1.dp, GoldBorderStrong.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (doc.totalPages > 1) {
                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { currentPage = it.toInt().coerceIn(0, doc.totalPages - 1) },
                        valueRange = 0f..(doc.totalPages - 1).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = BrightGold,
                            activeTrackColor = ImperialGold,
                            inactiveTrackColor = ElevatedNavy
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentPage > 0) currentPage-- },
                        enabled = currentPage > 0,
                        border = BorderStroke(1.dp, GoldBorderStrong),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = BrightGold)
                        Text("Prev", color = BrightGold)
                    }

                    Text(
                        text = "${currentPage + 1} / ${doc.totalPages}",
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryParchment
                    )

                    OutlinedButton(
                        onClick = { if (currentPage < doc.totalPages - 1) currentPage++ },
                        enabled = currentPage < doc.totalPages - 1,
                        border = BorderStroke(1.dp, GoldBorderStrong),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Next", color = BrightGold)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BrightGold)
                    }
                }
            }
        }
    }
}
