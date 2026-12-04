package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.model.AcademicDoc
import com.example.data.model.ContentType
import com.example.data.repository.BeuRepository
import com.example.ui.components.AcademicDocCard
import com.example.ui.components.BeuSegmentedToggle
import com.example.ui.components.PdfBadgeIcon
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceLight

@Composable
fun NotesScreen(
    docs: List<AcademicDoc>,
    purchasedDocIds: Set<String>,
    bookmarkedDocIds: Set<String>,
    onDocClick: (AcademicDoc) -> Unit,
    onBookmarkToggle: (AcademicDoc) -> Unit
) {
    var isSemesterTab by remember { mutableStateOf(true) }
    var activeSemesterDrilldown by remember { mutableStateOf<Int?>(null) }
    var activeBranchDrilldown by remember { mutableStateOf<String?>(null) }

    val noteDocs = remember(docs) {
        docs.filter { it.type == ContentType.FREE_NOTE || it.type == ContentType.PREMIUM_NOTE }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("notes_screen_content")
    ) {
        BeuSegmentedToggle(
            leftLabel = "Semester",
            rightLabel = "Branch",
            isLeftSelected = isSemesterTab,
            onSelectLeft = {
                isSemesterTab = true
                activeBranchDrilldown = null
            },
            onSelectRight = {
                isSemesterTab = false
                activeSemesterDrilldown = null
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (activeSemesterDrilldown != null || activeBranchDrilldown != null) {
            val heading = if (activeSemesterDrilldown != null) {
                "${ordinalSemester(activeSemesterDrilldown!!)} Study Notes"
            } else {
                "$activeBranchDrilldown Branch Notes"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE5EAF3),
                    modifier = Modifier.clickable {
                        activeSemesterDrilldown = null
                        activeBranchDrilldown = null
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to list",
                            tint = NavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "All ${if (isSemesterTab) "Semesters" else "Branches"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                }

                Text(
                    text = heading,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue
                )
            }

            val filtered = noteDocs.filter { doc ->
                val semMatch = activeSemesterDrilldown == null || doc.semester == activeSemesterDrilldown
                val branchMatch = activeBranchDrilldown == null || doc.branch.equals(activeBranchDrilldown, ignoreCase = true)
                semMatch && branchMatch
            }.ifEmpty { noteDocs }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { doc ->
                    AcademicDocCard(
                        doc = doc,
                        isPurchased = purchasedDocIds.contains(doc.id),
                        isBookmarked = bookmarkedDocIds.contains(doc.id),
                        onClick = { onDocClick(doc) },
                        onBookmarkToggle = { onBookmarkToggle(doc) }
                    )
                }
            }
        } else if (isSemesterTab) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items((1..8).toList()) { sem ->
                    NoteDirectoryRowCard(
                        title = ordinalSemester(sem),
                        subtitle = "(All Branches)",
                        usePdfIcon = true,
                        testTag = "notes_sem_card_$sem",
                        onClick = { activeSemesterDrilldown = sem }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(BeuRepository.branchCodes) { branch ->
                    NoteDirectoryRowCard(
                        title = branch,
                        subtitle = "(All Semesters • PDF Notes)",
                        usePdfIcon = false,
                        testTag = "notes_branch_card_$branch",
                        onClick = { activeBranchDrilldown = branch }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteDirectoryRowCard(
    title: String,
    subtitle: String,
    usePdfIcon: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
            if (usePdfIcon) {
                PdfBadgeIcon(size = 40.dp)
            } else {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6B7280)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open",
                tint = Color(0xFF374151),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

fun ordinalSemester(sem: Int): String = when (sem) {
    1 -> "1st Semester"
    2 -> "2nd Semester"
    3 -> "3rd Semester"
    else -> "${sem}th Semester"
}
