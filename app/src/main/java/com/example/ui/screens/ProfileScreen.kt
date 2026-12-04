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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.data.repository.BeuRepository
import com.example.ui.components.StudentAvatarIllustration
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SoftBlueCardTint
import com.example.ui.theme.SurfaceLight

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    onMyDownloadsClick: () -> Unit,
    onAboutBeuClick: () -> Unit,
    onContactUsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .testTag("profile_screen_content"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Centered Student Avatar + Name + Subtitle
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StudentAvatarIllustration(size = 104.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = userProfile.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "BEU Student",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4B5563)
                )
            }
        }

        // 2. Soft Blue Details Card (Branch, Semester, Roll No.)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBlueCardTint),
                border = BorderStroke(1.dp, Color(0xFFD0E1FF))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileKeyValueRow(label = "Branch", value = userProfile.branch)
                    ProfileKeyValueRow(label = "Semester", value = ordinalShort(userProfile.semester))
                    ProfileKeyValueRow(label = "Roll No.", value = userProfile.regNumber)
                }
            }
        }

        // 3. Menu List Cards (My Downloads, About BEU, Contact Us, Logout)
        item {
            ProfileMenuRowCard(
                title = "My Downloads",
                icon = Icons.Default.Download,
                testTag = "profile_my_downloads_btn",
                onClick = onMyDownloadsClick
            )
        }
        item {
            ProfileMenuRowCard(
                title = "About BEU",
                icon = Icons.Default.Info,
                testTag = "profile_about_beu_btn",
                onClick = onAboutBeuClick
            )
        }
        item {
            ProfileMenuRowCard(
                title = "Contact Us",
                icon = Icons.Default.Call,
                testTag = "profile_contact_us_btn",
                onClick = onContactUsClick
            )
        }
        item {
            ProfileMenuRowCard(
                title = "Logout",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                testTag = "profile_logout_btn",
                onClick = onLogoutClick
            )
        }
    }
}

@Composable
private fun ProfileKeyValueRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF4B5563),
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = ":",
            fontSize = 14.sp,
            color = Color(0xFF4B5563),
            modifier = Modifier.width(18.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )
    }
}

@Composable
private fun ProfileMenuRowCard(
    title: String,
    icon: ImageVector,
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = NavyPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF374151),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun ordinalShort(sem: Int): String = when (sem) {
    1 -> "1st"
    2 -> "2nd"
    3 -> "3rd"
    else -> "${sem}th"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, branch: String, semester: Int, college: String, regNo: String) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var email by remember { mutableStateOf(currentProfile.email) }
    var branch by remember { mutableStateOf(currentProfile.branch) }
    var semester by remember { mutableIntStateOf(currentProfile.semester) }
    var college by remember { mutableStateOf(currentProfile.college) }
    var regNo by remember { mutableStateOf(currentProfile.regNumber) }

    var branchDropdownOpen by remember { mutableStateOf(false) }
    var collegeDropdownOpen by remember { mutableStateOf(false) }

    val branches = BeuRepository.branchCodes
    val colleges = BeuRepository.collegesList

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .testTag("edit_profile_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Profile Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Student Full Name") },
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                singleLine = true
            )

            OutlinedTextField(
                value = regNo,
                onValueChange = { regNo = it },
                label = { Text("Roll Number / Reg. No.") },
                modifier = Modifier.fillMaxWidth().testTag("profile_reg_input"),
                singleLine = true
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = branch,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Engineering Branch") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_branch_field")
                )
                Box(modifier = Modifier.matchParentSize().clickable { branchDropdownOpen = true })
                DropdownMenu(
                    expanded = branchDropdownOpen,
                    onDismissRequest = { branchDropdownOpen = false }
                ) {
                    branches.forEach { b ->
                        DropdownMenuItem(
                            text = { Text(b) },
                            onClick = {
                                branch = b
                                branchDropdownOpen = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Semester: ${ordinalShort(semester)}", fontWeight = FontWeight.SemiBold)
                Row {
                    (1..8).forEach { s ->
                        Surface(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(28.dp)
                                .clickable { semester = s },
                            shape = CircleShape,
                            color = if (semester == s) RoyalBlue else Color(0xFFE5EAF3)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "$s",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (semester == s) Color.White else Color(0xFF1F2937)
                                )
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = college,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("College Name") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_college_field")
                )
                Box(modifier = Modifier.matchParentSize().clickable { collegeDropdownOpen = true })
                DropdownMenu(
                    expanded = collegeDropdownOpen,
                    onDismissRequest = { collegeDropdownOpen = false }
                ) {
                    colleges.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = {
                                college = c
                                collegeDropdownOpen = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    onSave(name, email, branch, semester, college, regNo)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_profile_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}
