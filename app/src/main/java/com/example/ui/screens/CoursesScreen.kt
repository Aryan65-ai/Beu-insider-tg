package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicDoc
import com.example.data.model.ContentType
import com.example.ui.components.AcademicDocCard
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SurfaceLight
import com.example.ui.theme.TileCoursesBg
import com.example.ui.theme.TileCoursesIcon

@Composable
fun CoursesScreen(
    docs: List<AcademicDoc>,
    purchasedDocIds: Set<String>,
    bookmarkedDocIds: Set<String>,
    onDocClick: (AcademicDoc) -> Unit,
    onBookmarkToggle: (AcademicDoc) -> Unit
) {
    val courseAndPremiumDocs = remember(docs) {
        docs.filter { it.type == ContentType.COURSE || it.type == ContentType.PREMIUM_NOTE }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .testTag("courses_screen_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TileCoursesBg)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = TileCoursesIcon,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "BEU Toppers & Exam Courses",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Includes 2-page free preview & verified Razorpay unlock",
                            fontSize = 12.sp,
                            color = Color(0xFF374151)
                        )
                    }
                }
            }
        }

        items(courseAndPremiumDocs, key = { it.id }) { doc ->
            AcademicDocCard(
                doc = doc,
                isPurchased = purchasedDocIds.contains(doc.id),
                isBookmarked = bookmarkedDocIds.contains(doc.id),
                onClick = { onDocClick(doc) },
                onBookmarkToggle = { onBookmarkToggle(doc) }
            )
        }
    }
}
