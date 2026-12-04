package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DownloadedFileEntity
import com.example.data.model.DownloadableFile
import com.example.ui.components.BeuSegmentedToggle
import com.example.ui.components.PdfBadgeIcon
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SurfaceLight

@Composable
fun DownloadsScreen(
    allFiles: List<DownloadableFile>,
    downloadedFiles: List<DownloadedFileEntity>,
    downloadedFileIds: Set<String>,
    downloadSuccessMessage: String?,
    onDownloadFile: (DownloadableFile) -> Unit,
    onOpenLinkedDoc: (String?) -> Unit
) {
    var isAllFilesTab by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .testTag("downloads_screen_content")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            BeuSegmentedToggle(
                leftLabel = "All Files",
                rightLabel = "My Files",
                isLeftSelected = isAllFilesTab,
                onSelectLeft = { isAllFilesTab = true },
                onSelectRight = { isAllFilesTab = false }
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (isAllFilesTab) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(allFiles, key = { it.id }) { file ->
                        val isDownloaded = downloadedFileIds.contains(file.id)
                        DownloadFileCard(
                            fileName = file.fileName,
                            sizeText = "(${file.fileSizeMb} MB)",
                            isDownloaded = isDownloaded,
                            testTag = "download_card_${file.id}",
                            onCardClick = { onOpenLinkedDoc(file.linkedDocId) },
                            onDownloadClick = { onDownloadFile(file) }
                        )
                    }
                }
            } else {
                if (downloadedFiles.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE8EDF5))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No offline files yet",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the download icon on any file in All Files to save it offline.",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(downloadedFiles, key = { it.fileId }) { entity ->
                            DownloadFileCard(
                                fileName = entity.fileName,
                                sizeText = "(${entity.fileSizeMb} MB) • Saved Offline",
                                isDownloaded = true,
                                testTag = "my_file_${entity.fileId}",
                                onCardClick = { onOpenLinkedDoc(entity.linkedDocId) },
                                onDownloadClick = { onOpenLinkedDoc(entity.linkedDocId) }
                            )
                        }
                    }
                }
            }
        }

        // Green Confirmation Toast Banner ("Download Successfully!") matching mockup
        AnimatedVisibility(
            visible = downloadSuccessMessage != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("download_success_banner"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessGreenBg),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = downloadSuccessMessage ?: "Download Successfully!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF14532D)
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadFileCard(
    fileName: String,
    sizeText: String,
    isDownloaded: Boolean,
    testTag: String,
    onCardClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE8EDF5))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PdfBadgeIcon(size = 40.dp)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = sizeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6B7280)
                )
            }

            IconButton(
                onClick = onDownloadClick,
                modifier = Modifier.testTag("${testTag}_action_btn")
            ) {
                Icon(
                    imageVector = if (isDownloaded) Icons.Default.TaskAlt else Icons.Default.Download,
                    contentDescription = if (isDownloaded) "Downloaded" else "Download",
                    tint = if (isDownloaded) SuccessGreen else RoyalBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
