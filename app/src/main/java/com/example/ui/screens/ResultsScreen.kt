package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.StudentResult
import com.example.ui.theme.AmberGold
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SuccessGreen

@Composable
fun ResultsScreen(
    currentResult: StudentResult?,
    isLoading: Boolean,
    onSearchResult: (regNo: String, sem: Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var regNumberInput by remember { mutableStateOf("22105123018") }
    var semesterInput by remember { mutableIntStateOf(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("results_screen_content")
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Instant Marksheet", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_instant_marksheet")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Official Web Portal", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_official_webview")
            )
        }

        if (selectedTab == 0) {
            // Instant Marksheet View
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Search Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "BEU Fast Result Verification",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enter university registration number to check semester grade report",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = regNumberInput,
                                onValueChange = { regNumberInput = it },
                                label = { Text("Registration Number (11 Digits)") },
                                placeholder = { Text("e.g. 22105123018") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_no_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { onSearchResult(regNumberInput, semesterInput) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("fetch_result_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Fetch Marksheet", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (currentResult != null) {
                    item {
                        // Marksheet Container
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("marksheet_card"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                // Marksheet Header
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "BIHAR ENGINEERING UNIVERSITY, PATNA",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        letterSpacing = 0.8.sp,
                                        color = NavyDark,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "GRADE CARD • ${currentResult.examSession.uppercase()}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Divider(color = Color(0xFFE2E8F0))
                                Spacer(modifier = Modifier.height(14.dp))

                                // Student Details Grid
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Candidate Name", fontSize = 10.sp, color = Color(0xFF64748B))
                                        Text(currentResult.studentName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Reg. Number", fontSize = 10.sp, color = Color(0xFF64748B))
                                        Text(currentResult.regNumber, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("College", fontSize = 10.sp, color = Color(0xFF64748B))
                                        Text(currentResult.collegeName, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color(0xFF334155))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Branch / Sem", fontSize = 10.sp, color = Color(0xFF64748B))
                                        Text("${currentResult.branchName} • Sem ${currentResult.semester}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color(0xFF334155))
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Subject Grades Table
                                Text(
                                    text = "COURSE-WISE PERFORMANCE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                currentResult.subjects.forEach { sub ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sub.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                                            Text("Code: ${sub.code} • Cr: ${sub.credits}", fontSize = 10.sp, color = Color(0xFF64748B))
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${sub.totalMarks}/100",
                                                fontSize = 11.sp,
                                                color = Color(0xFF475569)
                                            )
                                            Surface(
                                                color = if (sub.grade == "F") Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = sub.grade,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (sub.grade == "F") Color.Red else SuccessGreen,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Divider(color = Color(0xFFF1F5F9))
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // GPA Summary Box
                                Surface(
                                    color = Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Semester SGPA", fontSize = 11.sp, color = Color(0xFF64748B))
                                            Text("${currentResult.sgpa}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyPrimary)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Cumulative CGPA", fontSize = 11.sp, color = Color(0xFF64748B))
                                            Text("${currentResult.cgpa}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmberGold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Result Status", fontSize = 11.sp, color = Color(0xFF64748B))
                                            Text(currentResult.status, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Official BEU WebView Wrapper Mode
            OfficialBeuWebView()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfficialBeuWebView() {
    var webView: WebView? by remember { mutableStateOf(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var isPageLoading by remember { mutableStateOf(true) }
    var hasLoadError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // WebView Navigation Control Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            hasLoadError = false
                            webView?.goBack()
                        },
                        enabled = canGoBack,
                        modifier = Modifier.testTag("webview_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }

                    IconButton(
                        onClick = {
                            hasLoadError = false
                            webView?.goForward()
                        },
                        enabled = canGoForward,
                        modifier = Modifier.testTag("webview_forward")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward")
                    }

                    IconButton(
                        onClick = {
                            hasLoadError = false
                            webView?.reload()
                        },
                        modifier = Modifier.testTag("webview_refresh")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload")
                    }
                }

                Text(
                    text = "beu-bih.ac.in",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        }

        if (isPageLoading && !hasLoadError) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = NavyPrimary)
        }

        if (hasLoadError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "BEU University Portal Gateway",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Could not reach results.beu-bih.ac.in directly. University servers may be under heavy load or offline for updates.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                hasLoadError = false
                                webView?.loadUrl("https://results.beu-bih.ac.in")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry Connection")
                        }
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("official_beu_webview"),
                factory = { context ->
                    WebView(context).apply {
                        // Use software layer type to avoid hardware rendernode requirement in headless/container GPU drivers
                        setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isPageLoading = true
                                hasLoadError = false
                                canGoBack = view?.canGoBack() ?: false
                                canGoForward = view?.canGoForward() ?: false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isPageLoading = false
                                canGoBack = view?.canGoBack() ?: false
                                canGoForward = view?.canGoForward() ?: false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                isPageLoading = false
                                if (request?.isForMainFrame == true) {
                                    hasLoadError = true
                                }
                            }

                            override fun onReceivedSslError(
                                view: WebView?,
                                handler: android.webkit.SslErrorHandler?,
                                error: android.net.http.SslError?
                            ) {
                                // Allow government university certificates
                                handler?.proceed()
                            }
                        }

                        loadUrl("https://results.beu-bih.ac.in")
                        webView = this
                    }
                },
                update = { view ->
                    webView = view
                }
            )
        }
    }
}
