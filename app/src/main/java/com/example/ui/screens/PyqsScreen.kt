package com.example.ui.screens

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
import androidx.compose.material3.Icon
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
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceLight

@Composable
fun PyqsScreen(
    docs: List<AcademicDoc>,
    purchasedDocIds: Set<String>,
    bookmarkedDocIds: Set<String>,
    onDocClick: (AcademicDoc) -> Unit,
    onBookmarkToggle: (AcademicDoc) -> Unit
) {
    var isBranchTab by remember { mutableStateOf(true) }
    var activeBranchDrilldown by remember { mutableStateOf<String?>(null) }
    var activeYearDrilldown by remember { mutableStateOf<String?>(null) }

    val pyqDocs = remember(docs) {
        docs.filter { it.type == ContentType.PYQ }
    }
    val years = listOf("2025", "2024", "2023", "2022", "2021", "2020")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("pyqs_screen_content")
    ) {
        BeuSegmentedToggle(
            leftLabel = "Branch",
            rightLabel = "Year",
            isLeftSelected = isBranchTab,
            onSelectLeft = {
                isBranchTab = true
                activeYearDrilldown = null
            },
            onSelectRight = {
                isBranchTab = false
                activeBranchDrilldown = null
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (activeBranchDrilldown != null || activeYearDrilldown != null) {
            val heading = if (activeBranchDrilldown != null) {
                "$activeBranchDrilldown Previous Papers"
            } else {
                "BEU $activeYearDrilldown Papers"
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
                        activeBranchDrilldown = null
                        activeYearDrilldown = null
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "All ${if (isBranchTab) "Branches" else "Years"}",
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

            val filtered = pyqDocs.filter { doc ->
                val branchMatch = activeBranchDrilldown == null || doc.branch.equals(activeBranchDrilldown, ignoreCase = true)
                val yearMatch = activeYearDrilldown == null || doc.year == activeYearDrilldown
                branchMatch && yearMatch
            }.ifEmpty { pyqDocs }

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
        } else if (isBranchTab) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(BeuRepository.branchCodes) { branch ->
                    NoteDirectoryRowCard(
                        title = branch,
                        subtitle = "(Previous Year Papers)",
                        usePdfIcon = false,
                        testTag = "pyq_branch_card_$branch",
                        onClick = { activeBranchDrilldown = branch }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(years) { year ->
                    NoteDirectoryRowCard(
                        title = "BEU $year Question Papers",
                        subtitle = "(All Branches • Solved & Unsolved)",
                        usePdfIcon = true,
                        testTag = "pyq_year_card_$year",
                        onClick = { activeYearDrilldown = year }
                    )
                }
            }
        }
    }
}
