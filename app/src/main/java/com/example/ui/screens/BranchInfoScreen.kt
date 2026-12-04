package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BranchDetail
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceLight

@Composable
fun BranchInfoScreen(
    branches: List<BranchDetail>,
    onBranchClick: (BranchDetail) -> Unit,
    onAboutBeuClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("branch_info_screen_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val branchMap = branches.associateBy { it.code }

        // Row 1: CSE, AIML, ECE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BranchPastelCard(
                code = "CSE",
                subtitle = "Computer\nScience",
                icon = Icons.Default.Code,
                bgColor = Color(0xFFD9EEFF),
                iconColor = Color(0xFF1A6DF0),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["CSE"]?.let(onBranchClick) }
            )
            BranchPastelCard(
                code = "AIML",
                subtitle = "AI & ML",
                icon = Icons.Default.Psychology,
                bgColor = Color(0xFFEADCFD),
                iconColor = Color(0xFF8B3DFF),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["AIML"]?.let(onBranchClick) }
            )
            BranchPastelCard(
                code = "ECE",
                subtitle = "Electronics",
                icon = Icons.Default.Memory,
                bgColor = Color(0xFFD9F3EE),
                iconColor = Color(0xFF0F9D8A),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["ECE"]?.let(onBranchClick) }
            )
        }

        // Row 2: EE, EEE, ME
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BranchPastelCard(
                code = "EE",
                subtitle = "Electrical",
                icon = Icons.Default.Bolt,
                bgColor = Color(0xFFFFEBC8),
                iconColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["EE"]?.let(onBranchClick) }
            )
            BranchPastelCard(
                code = "EEE",
                subtitle = "Electrical &\nElectronics",
                icon = Icons.Default.DeveloperBoard,
                bgColor = Color(0xFFD9F0EE),
                iconColor = Color(0xFF0D9488),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["EEE"]?.let(onBranchClick) }
            )
            BranchPastelCard(
                code = "ME",
                subtitle = "Mechanical",
                icon = Icons.Default.PrecisionManufacturing,
                bgColor = Color(0xFFFFE5D0),
                iconColor = Color(0xFFEA580C),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["ME"]?.let(onBranchClick) }
            )
        }

        // Row 3: CE, IT
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BranchPastelCard(
                code = "CE",
                subtitle = "Civil",
                icon = Icons.Default.AccountBalance,
                bgColor = Color(0xFFFCE2EE),
                iconColor = Color(0xFFDB2777),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["CE"]?.let(onBranchClick) }
            )
            BranchPastelCard(
                code = "IT",
                subtitle = "Information\nTech",
                icon = Icons.Default.Hub,
                bgColor = Color(0xFFDCE7FF),
                iconColor = Color(0xFF1D4ED8),
                modifier = Modifier.weight(1f),
                onClick = { branchMap["IT"]?.let(onBranchClick) }
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(6.dp))

        // About BEU Card (Matching Bottom Card in Mockup)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAboutBeuClick)
                .testTag("about_beu_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, Color(0xFFE8EDF5))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "About BEU",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bihar Engineering University (BEU) is a premier technical university in Bihar.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF4B5563)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Image(
                    painter = painterResource(id = R.drawable.beu_hero_banner_1791222799353),
                    contentDescription = "Bihar Engineering University Campus",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 112.dp, height = 84.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BranchPastelCard(
    code: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(128.dp)
            .clickable(onClick = onClick)
            .testTag("branch_info_card_$code"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE8EDF5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bgColor,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = code,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = code,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF111827)
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = Color(0xFF4B5563),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BranchDetailBottomSheet(
    branch: BranchDetail,
    onDismiss: () -> Unit,
    onExploreNotes: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
                .testTag("branch_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${branch.code} — ${branch.shortTitle}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    Text(
                        text = "${branch.name} • ${branch.totalCredits} Credits",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Text(
                text = branch.overview,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Color(0xFF374151)
            )

            Text(
                text = "CORE SUBJECTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = RoyalBlue
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                branch.coreSubjects.forEach { subj ->
                    Surface(
                        color = SurfaceLight,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "• $subj",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1F2937),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Text(
                text = "CAREER PATHS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = RoyalBlue
            )

            Text(
                text = branch.careerPaths.joinToString("  •  "),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF374151)
            )

            Button(
                onClick = {
                    onExploreNotes(branch.code)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("View ${branch.code} Notes & PYQs", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
