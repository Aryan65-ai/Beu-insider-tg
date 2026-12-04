package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.BeuRepository
import com.example.ui.components.BeuBottomWave
import com.example.ui.components.BeuBrandWordmark
import com.example.ui.components.BeuCrestLogo
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoyalBlue

@Composable
fun SplashScreen(
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyPrimary, NavyDeep)
                )
            )
            .clickable(onClick = onSkip)
            .testTag("splash_screen")
    ) {
        // Center Brand Block
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 110.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BeuCrestLogo(
                color = Color.White,
                accentColor = AmberGold,
                size = 132.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            BeuBrandWordmark(
                beuColor = Color.White,
                insiderColor = AmberGold,
                fontSize = 42.sp,
                stacked = true
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("Learn ") }
                    withStyle(SpanStyle(color = AmberGold)) { append("• ") }
                    withStyle(SpanStyle(color = Color.White)) { append("Prepare ") }
                    withStyle(SpanStyle(color = AmberGold)) { append("• ") }
                    withStyle(SpanStyle(color = Color.White)) { append("Grow") }
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
        }

        // Bottom Gold-and-White Swoop Card
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(225.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Golden curved wave ribbon
                val goldPath = Path().apply {
                    moveTo(0f, h * 0.42f)
                    quadraticTo(w * 0.52f, h * 0.14f, w, h * 0.02f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(goldPath, color = AmberGold)

                // White curved sheet overlay
                val whitePath = Path().apply {
                    moveTo(0f, h * 0.52f)
                    quadraticTo(w * 0.55f, h * 0.24f, w, h * 0.14f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(whitePath, color = Color.White)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Bihar Engineering\nUniversity",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    textAlign = TextAlign.Center,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(30.dp),
                    color = NavyPrimary,
                    strokeWidth = 3.dp
                )
            }
        }
    }
}

@Composable
fun LoginRegisterScreen(
    defaultRollNumber: String,
    onLogin: (rollNumber: String, password: String) -> Unit,
    onRegister: (name: String, rollNumber: String, branch: String, semester: Int, college: String) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }

    // Login state (pre-filled with demo values so user can tap Login right away or edit)
    var rollNumber by remember { mutableStateOf(defaultRollNumber.ifBlank { "123456" }) }
    var password by remember { mutableStateOf("beu2026") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Register extra fields
    var fullName by remember { mutableStateOf("Rishan Raj") }
    var selectedBranch by remember { mutableStateOf("CSE") }
    var selectedSemester by remember { mutableIntStateOf(4) }
    var selectedCollege by remember { mutableStateOf("MIT Muzaffarpur") }
    var branchMenuExpanded by remember { mutableStateOf(false) }
    var collegeMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("login_screen"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Navy Decorative Header Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .statusBarsPadding()
                .height(48.dp)
                .padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(22.dp)
            )
            Text(
                text = if (isRegisterMode) "STUDENT REGISTRATION" else "BEU STUDENT PORTAL",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Main Scrollable Form Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BeuCrestLogo(
                color = NavyPrimary,
                accentColor = AmberGold,
                size = 76.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            BeuBrandWordmark(
                beuColor = NavyPrimary,
                insiderColor = AmberGold,
                fontSize = 26.sp,
                stacked = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isRegisterMode) "Create Account 🎓" else "Welcome Back 👋",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isRegisterMode) "Setup your BEU academic profile" else "Login to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedVisibility(visible = isRegisterMode) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = { Text("Enter Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = NavyPrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlue,
                            unfocusedBorderColor = Color(0xFFD1D5DB),
                            focusedContainerColor = Color(0xFFF9FAFB),
                            unfocusedContainerColor = Color(0xFFF9FAFB)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_name_input")
                    )

                    // Branch & Semester Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = selectedBranch,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Branch") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { branchMenuExpanded = true }
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { branchMenuExpanded = true }
                            )
                            DropdownMenu(
                                expanded = branchMenuExpanded,
                                onDismissRequest = { branchMenuExpanded = false }
                            ) {
                                BeuRepository.branchCodes.forEach { b ->
                                    DropdownMenuItem(
                                        text = { Text(b) },
                                        onClick = {
                                            selectedBranch = b
                                            branchMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        var semExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = "Sem $selectedSemester",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Semester") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { semExpanded = true }
                            )
                            DropdownMenu(
                                expanded = semExpanded,
                                onDismissRequest = { semExpanded = false }
                            ) {
                                (1..8).forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("Semester $s") },
                                        onClick = {
                                            selectedSemester = s
                                            semExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // College Picker
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCollege,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("College Name") },
                            leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = NavyPrimary) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { collegeMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = collegeMenuExpanded,
                            onDismissRequest = { collegeMenuExpanded = false }
                        ) {
                            BeuRepository.collegesList.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = {
                                        selectedCollege = c
                                        collegeMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // Roll Number Input
            OutlinedTextField(
                value = rollNumber,
                onValueChange = { rollNumber = it },
                placeholder = { Text("Enter Roll Number") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Roll Number",
                        tint = NavyPrimary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = Color(0xFFD1D5DB),
                    focusedContainerColor = Color(0xFFF9FAFB),
                    unfocusedContainerColor = Color(0xFFF9FAFB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_roll_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Enter Password") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = NavyPrimary
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle password",
                            tint = Color(0xFF6B7280)
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlue,
                    unfocusedBorderColor = Color(0xFFD1D5DB),
                    focusedContainerColor = Color(0xFFF9FAFB),
                    unfocusedContainerColor = Color(0xFFF9FAFB)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_password_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Action Button ("Login" or "Create Account")
            Button(
                onClick = {
                    if (isRegisterMode) {
                        onRegister(fullName, rollNumber, selectedBranch, selectedSemester, selectedCollege)
                    } else {
                        onLogin(rollNumber, password)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("login_submit_btn")
            ) {
                Text(
                    text = if (isRegisterMode) "Create Account" else "Login",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
                Text(
                    text = "  OR  ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B7280)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { isRegisterMode = !isRegisterMode },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, Color(0xFF93C5FD)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("register_toggle_btn")
            ) {
                Text(
                    text = if (isRegisterMode) "Back to Login" else "Register Here",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RoyalBlue
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = buildAnnotatedString {
                    append("Made with ")
                    withStyle(SpanStyle(color = ErrorRed)) { append("❤") }
                    append(" for BEU Students")
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF4B5563)
            )
        }

        // Bottom Navy + Gold Curved Wave
        Box(modifier = Modifier.navigationBarsPadding()) {
            BeuBottomWave(height = 26.dp, includeGoldAccent = true)
        }
    }
}
