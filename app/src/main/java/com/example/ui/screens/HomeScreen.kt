package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoticeItem
import com.example.data.model.UserProfile
import com.example.ui.components.StudentAvatarIllustration
import com.example.ui.theme.BranchAimlColor
import com.example.ui.theme.BranchCeColor
import com.example.ui.theme.BranchCseColor
import com.example.ui.theme.BranchEceColor
import com.example.ui.theme.BranchEeColor
import com.example.ui.theme.BranchMeColor
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NewBadgeRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceLight
import com.example.ui.theme.TileBranchBg
import com.example.ui.theme.TileBranchIcon
import com.example.ui.theme.TileCoursesBg
import com.example.ui.theme.TileCoursesIcon
import com.example.ui.theme.TileDownloadsBg
import com.example.ui.theme.TileDownloadsIcon
import com.example.ui.theme.TileNotesBg
import com.example.ui.theme.TileNotesIcon
import com.example.ui.theme.TilePyqsBg
import com.example.ui.theme.TilePyqsIcon
import com.example.ui.theme.TileSyllabusBg
import com.example.ui.theme.TileSyllabusIcon
import com.example.viewmodel.AppRoute

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    selectedBranch: String,
    latestNotice: NoticeItem?,
    onBranchSelect: (String) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onNoticeClick: (NoticeItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Greeting Header Row (Matching Mockup)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello ${userProfile.name} 👋",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Keep Learning, Keep Growing!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6B7280)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                StudentAvatarIllustration(
                    size = 72.dp,
                    modifier = Modifier.clickable { onNavigate(AppRoute.PROFILE) }
                )
            }
        }

        // 2. 2x3 Pastel Quick-Action Grid (Notes, Syllabus, PYQs / Courses, Branch Info, Downloads)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomePastelTile(
                        title = "Notes",
                        icon = Icons.Default.MenuBook,
                        bgColor = TileNotesBg,
                        iconColor = TileNotesIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_notes",
                        onClick = { onNavigate(AppRoute.NOTES) }
                    )
                    HomePastelTile(
                        title = "Syllabus",
                        icon = Icons.Default.Description,
                        bgColor = TileSyllabusBg,
                        iconColor = TileSyllabusIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_syllabus",
                        onClick = { onNavigate(AppRoute.SYLLABUS) }
                    )
                    HomePastelTile(
                        title = "PYQs",
                        icon = Icons.Default.Help,
                        bgColor = TilePyqsBg,
                        iconColor = TilePyqsIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_pyqs",
                        onClick = { onNavigate(AppRoute.PYQS) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomePastelTile(
                        title = "Courses",
                        icon = Icons.Default.PlayCircle,
                        bgColor = TileCoursesBg,
                        iconColor = TileCoursesIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_courses",
                        onClick = { onNavigate(AppRoute.COURSES) }
                    )
                    HomePastelTile(
                        title = "Branch Info",
                        icon = Icons.Default.AccountBalance,
                        bgColor = TileBranchBg,
                        iconColor = TileBranchIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_branch_info",
                        onClick = { onNavigate(AppRoute.BRANCH_INFO) }
                    )
                    HomePastelTile(
                        title = "Downloads",
                        icon = Icons.Default.Download,
                        bgColor = TileDownloadsBg,
                        iconColor = TileDownloadsIcon,
                        modifier = Modifier.weight(1f),
                        testTag = "tile_downloads",
                        onClick = { onNavigate(AppRoute.DOWNLOADS) }
                    )
                }
            }
        }

        // 3. Latest Updates Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Latest Updates",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigate(AppRoute.NOTICES) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("see_all_updates_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RoyalBlue
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (latestNotice != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNoticeClick(latestNotice) }
                            .testTag("latest_update_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5EAF3))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = CircleShape,
                                color = Color(0xFFDCE7FF)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = null,
                                        tint = RoyalBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = latestNotice.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111827),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NewBadgeRed
                            ) {
                                Text(
                                    text = "NEW",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Select Your Branch Section (2x3 Vibrant Colored Pills)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Select Your Branch",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigate(AppRoute.BRANCH_INFO) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("see_all_branches_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RoyalBlue
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                val row1 = listOf(
                    "CSE" to BranchCseColor,
                    "AIML" to BranchAimlColor,
                    "ECE" to BranchEceColor
                )
                val row2 = listOf(
                    "EE" to BranchEeColor,
                    "ME" to BranchMeColor,
                    "CE" to BranchCeColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row1.forEach { (code, color) ->
                        BranchPillButton(
                            code = code,
                            color = color,
                            isSelected = selectedBranch.equals(code, ignoreCase = true),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onBranchSelect(code)
                                onNavigate(AppRoute.NOTES)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row2.forEach { (code, color) ->
                        BranchPillButton(
                            code = code,
                            color = color,
                            isSelected = selectedBranch.equals(code, ignoreCase = true),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onBranchSelect(code)
                                onNavigate(AppRoute.NOTES)
                            }
                        )
                    }
                }
            }
        }

        // 5. Quick BEU Results Portal Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppRoute.RESULTS) }
                    .testTag("home_results_banner"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFDCFCE7),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = Color(0xFF16A34A),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "BEU Semester Results Portal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = "Check official SGPA, CGPA & Grade Card",
                                fontSize = 11.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Results",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePastelTile(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(104.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BranchPillButton(
    code: String,
    color: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("branch_pill_$code"),
        shape = RoundedCornerShape(12.dp),
        color = color,
        border = if (isSelected) BorderStroke(2.dp, NavyPrimary) else null,
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = code,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }
}
