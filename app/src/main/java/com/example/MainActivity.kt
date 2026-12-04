package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BeuBottomNavigationBar
import com.example.ui.components.BeuBottomWave
import com.example.ui.components.BeuBrandWordmark
import com.example.ui.components.BeuCrestLogo
import com.example.ui.components.BeuNavyTopBar
import com.example.ui.components.DocumentReaderScreen
import com.example.ui.components.RazorpayCheckoutDialog
import com.example.ui.screens.BranchDetailBottomSheet
import com.example.ui.screens.BranchInfoScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.EditProfileBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginRegisterScreen
import com.example.ui.screens.NoticeDetailSheet
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PyqsScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SyllabusDetailBottomSheet
import com.example.ui.screens.SyllabusScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SurfaceLight
import com.example.viewmodel.AppRoute
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                BeuInsiderApp()
            }
        }
    }
}

@Composable
fun BeuInsiderApp(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val selectedBranch by viewModel.selectedBranch.collectAsStateWithLifecycle()
    val purchasedDocIds by viewModel.purchasedDocIds.collectAsStateWithLifecycle()
    val bookmarkedDocIds by viewModel.bookmarkedDocIds.collectAsStateWithLifecycle()
    val downloadedFileIds by viewModel.downloadedFileIds.collectAsStateWithLifecycle()
    val downloadedFiles by viewModel.downloadedFiles.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val quickSearchCategory by viewModel.quickSearchCategory.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val selectedDocForReading by viewModel.selectedDocForReading.collectAsStateWithLifecycle()
    val activeNoticeDetail by viewModel.activeNoticeDetail.collectAsStateWithLifecycle()
    val selectedBranchDetail by viewModel.selectedBranchDetail.collectAsStateWithLifecycle()
    val selectedSyllabus by viewModel.selectedSyllabus.collectAsStateWithLifecycle()
    val currentResult by viewModel.currentResult.collectAsStateWithLifecycle()
    val isResultLoading by viewModel.isResultLoading.collectAsStateWithLifecycle()
    val isRazorpayCheckoutOpen by viewModel.isRazorpayCheckoutOpen.collectAsStateWithLifecycle()
    val checkoutTargetDoc by viewModel.checkoutTargetDoc.collectAsStateWithLifecycle()
    val isProfileSetupDialogOpen by viewModel.isProfileSetupDialogOpen.collectAsStateWithLifecycle()
    val isAboutBeuOpen by viewModel.isAboutBeuOpen.collectAsStateWithLifecycle()
    val isContactUsOpen by viewModel.isContactUsOpen.collectAsStateWithLifecycle()
    val downloadSuccessBanner by viewModel.downloadSuccessBanner.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // System Back navigation across overlays, drawer, and nested screens
    BackHandler(
        enabled = selectedDocForReading != null ||
            drawerState.isOpen ||
            (currentRoute != AppRoute.HOME && currentRoute != AppRoute.LOGIN && currentRoute != AppRoute.SPLASH)
    ) {
        when {
            selectedDocForReading != null -> viewModel.closeDocument()
            drawerState.isOpen -> coroutineScope.launch { drawerState.close() }
            else -> viewModel.navigateBack()
        }
    }

    when (currentRoute) {
        AppRoute.SPLASH -> {
            SplashScreen(onSkip = { viewModel.finishSplash() })
        }

        AppRoute.LOGIN -> {
            LoginRegisterScreen(
                defaultRollNumber = userProfile.regNumber,
                onLogin = { roll, pass -> viewModel.loginWithRollNumber(roll, pass) },
                onRegister = { name, roll, branch, sem, college ->
                    viewModel.registerStudent(name, roll, branch, sem, college)
                }
            )
        }

        else -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = currentRoute == AppRoute.HOME || currentRoute == AppRoute.PROFILE,
                drawerContent = {
                    BeuDrawerSheet(
                        userName = userProfile.name,
                        branch = userProfile.branch,
                        semester = userProfile.semester,
                        rollNumber = userProfile.regNumber,
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            coroutineScope.launch { drawerState.close() }
                            viewModel.navigateTo(route)
                        },
                        onLogout = {
                            coroutineScope.launch { drawerState.close() }
                            viewModel.logout()
                        }
                    )
                }
            ) {
                val showBottomNav = currentRoute in setOf(
                    AppRoute.HOME,
                    AppRoute.SEARCH,
                    AppRoute.PROFILE,
                    AppRoute.NOTES,
                    AppRoute.PYQS
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = SurfaceLight,
                    topBar = {
                        when (currentRoute) {
                            AppRoute.HOME -> BeuNavyTopBar(
                                title = null,
                                showMenu = true,
                                onLeftClick = { coroutineScope.launch { drawerState.open() } },
                                rightIcon = Icons.Default.Notifications,
                                rightBadgeCount = 1,
                                onRightClick = { viewModel.navigateTo(AppRoute.NOTICES) }
                            )

                            AppRoute.PROFILE -> BeuNavyTopBar(
                                title = "Profile",
                                showMenu = true,
                                onLeftClick = { coroutineScope.launch { drawerState.open() } },
                                rightIcon = Icons.Default.Settings,
                                onRightClick = { viewModel.showProfileSetup(true) }
                            )

                            AppRoute.NOTES -> BeuNavyTopBar(
                                title = "Notes",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Search,
                                onRightClick = { viewModel.selectBottomTab(AppRoute.SEARCH) }
                            )

                            AppRoute.PYQS -> BeuNavyTopBar(
                                title = "PYQs",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Search,
                                onRightClick = { viewModel.selectBottomTab(AppRoute.SEARCH) }
                            )

                            AppRoute.SYLLABUS -> BeuNavyTopBar(
                                title = "Syllabus",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Search,
                                onRightClick = { viewModel.selectBottomTab(AppRoute.SEARCH) }
                            )

                            AppRoute.BRANCH_INFO -> BeuNavyTopBar(
                                title = "Branch Info",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Info,
                                onRightClick = { viewModel.showAboutBeu(true) }
                            )

                            AppRoute.DOWNLOADS -> BeuNavyTopBar(
                                title = "Downloads",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Download,
                                onRightClick = { viewModel.dismissDownloadBanner() }
                            )

                            AppRoute.COURSES -> BeuNavyTopBar(
                                title = "Courses",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() },
                                rightIcon = Icons.Default.Search,
                                onRightClick = { viewModel.selectBottomTab(AppRoute.SEARCH) }
                            )

                            AppRoute.NOTICES -> BeuNavyTopBar(
                                title = "Latest Updates",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() }
                            )

                            AppRoute.RESULTS -> BeuNavyTopBar(
                                title = "BEU Results",
                                showBack = true,
                                onLeftClick = { viewModel.navigateBack() }
                            )

                            // SearchScreen renders its own integrated top search bar header
                            AppRoute.SEARCH -> {}
                            else -> {}
                        }
                    },
                    bottomBar = {
                        if (showBottomNav) {
                            BeuBottomNavigationBar(
                                currentRoute = currentRoute,
                                onSelectTab = { tab -> viewModel.selectBottomTab(tab) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceLight)
                                    .navigationBarsPadding()
                            ) {
                                BeuBottomWave(height = 24.dp)
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentRoute) {
                            AppRoute.HOME -> HomeScreen(
                                userProfile = userProfile,
                                selectedBranch = selectedBranch,
                                latestNotice = viewModel.allNotices.firstOrNull(),
                                onBranchSelect = { viewModel.selectBranch(it) },
                                onNavigate = { viewModel.navigateTo(it) },
                                onNoticeClick = { viewModel.openNotice(it) }
                            )

                            AppRoute.SEARCH -> SearchScreen(
                                query = searchQuery,
                                activeCategory = quickSearchCategory,
                                results = searchResults,
                                purchasedDocIds = purchasedDocIds,
                                bookmarkedDocIds = bookmarkedDocIds,
                                onQueryChange = { viewModel.setSearchQuery(it) },
                                onCategoryClick = { viewModel.setQuickSearchCategory(it) },
                                onDocClick = { viewModel.openDocument(it) },
                                onBookmarkToggle = { viewModel.toggleBookmark(it) },
                                onNavigateRoute = { viewModel.navigateTo(it) }
                            )

                            AppRoute.PROFILE -> ProfileScreen(
                                userProfile = userProfile,
                                onMyDownloadsClick = { viewModel.navigateTo(AppRoute.DOWNLOADS) },
                                onAboutBeuClick = { viewModel.showAboutBeu(true) },
                                onContactUsClick = { viewModel.showContactUs(true) },
                                onLogoutClick = { viewModel.logout() }
                            )

                            AppRoute.NOTES -> NotesScreen(
                                docs = viewModel.allDocs,
                                purchasedDocIds = purchasedDocIds,
                                bookmarkedDocIds = bookmarkedDocIds,
                                onDocClick = { viewModel.openDocument(it) },
                                onBookmarkToggle = { viewModel.toggleBookmark(it) }
                            )

                            AppRoute.PYQS -> PyqsScreen(
                                docs = viewModel.allDocs,
                                purchasedDocIds = purchasedDocIds,
                                bookmarkedDocIds = bookmarkedDocIds,
                                onDocClick = { viewModel.openDocument(it) },
                                onBookmarkToggle = { viewModel.toggleBookmark(it) }
                            )

                            AppRoute.SYLLABUS -> SyllabusScreen(
                                syllabi = viewModel.allSyllabi,
                                onSyllabusClick = { viewModel.openSyllabusDetail(it) }
                            )

                            AppRoute.BRANCH_INFO -> BranchInfoScreen(
                                branches = viewModel.allBranches,
                                onBranchClick = { viewModel.openBranchDetail(it) },
                                onAboutBeuClick = { viewModel.showAboutBeu(true) }
                            )

                            AppRoute.DOWNLOADS -> DownloadsScreen(
                                allFiles = viewModel.allDownloadableFiles,
                                downloadedFiles = downloadedFiles,
                                downloadedFileIds = downloadedFileIds,
                                downloadSuccessMessage = downloadSuccessBanner,
                                onDownloadFile = { viewModel.downloadFile(it) },
                                onOpenLinkedDoc = { viewModel.openDocumentById(it) }
                            )

                            AppRoute.COURSES -> CoursesScreen(
                                docs = viewModel.allDocs,
                                purchasedDocIds = purchasedDocIds,
                                bookmarkedDocIds = bookmarkedDocIds,
                                onDocClick = { viewModel.openDocument(it) },
                                onBookmarkToggle = { viewModel.toggleBookmark(it) }
                            )

                            AppRoute.NOTICES -> NoticesScreen(
                                notices = viewModel.allNotices,
                                onNoticeClick = { viewModel.openNotice(it) }
                            )

                            AppRoute.RESULTS -> ResultsScreen(
                                currentResult = currentResult,
                                isLoading = isResultLoading,
                                onSearchResult = { regNo, sem -> viewModel.searchResult(regNo, sem) }
                            )

                            else -> {}
                        }
                    }
                }
            }
        }
    }

    // Modal PDF Document Reader Overlay
    selectedDocForReading?.let { doc ->
        DocumentReaderScreen(
            doc = doc,
            isPurchased = purchasedDocIds.contains(doc.id),
            isBookmarked = bookmarkedDocIds.contains(doc.id),
            onClose = { viewModel.closeDocument() },
            onBookmarkToggle = { viewModel.toggleBookmark(doc) },
            onPurchaseClick = { viewModel.startRazorpayCheckout(doc) },
            onDownloadClick = {
                viewModel.downloadAcademicDoc(doc)
                Toast.makeText(context, "Download Successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Notice Detail Sheet
    activeNoticeDetail?.let { notice ->
        NoticeDetailSheet(
            notice = notice,
            onDismiss = { viewModel.closeNotice() }
        )
    }

    // Branch Detail Sheet
    selectedBranchDetail?.let { branch ->
        BranchDetailBottomSheet(
            branch = branch,
            onDismiss = { viewModel.closeBranchDetail() },
            onExploreNotes = { code ->
                viewModel.selectBranch(code)
                viewModel.navigateTo(AppRoute.NOTES)
            }
        )
    }

    // Syllabus Detail Sheet
    selectedSyllabus?.let { syllabus ->
        SyllabusDetailBottomSheet(
            syllabus = syllabus,
            onDismiss = { viewModel.closeSyllabusDetail() },
            onDownloadClick = { item ->
                viewModel.downloadSyllabus(item)
                viewModel.navigateTo(AppRoute.DOWNLOADS)
            }
        )
    }

    // Razorpay Checkout Modal
    if (isRazorpayCheckoutOpen && checkoutTargetDoc != null) {
        RazorpayCheckoutDialog(
            doc = checkoutTargetDoc!!,
            userEmail = userProfile.email,
            onDismiss = { viewModel.dismissRazorpayCheckout() },
            onPaymentSuccess = { method ->
                viewModel.processRazorpaySuccess(checkoutTargetDoc!!, method)
            }
        )
    }

    // Profile Settings Edit Sheet
    if (isProfileSetupDialogOpen) {
        EditProfileBottomSheet(
            currentProfile = userProfile,
            onDismiss = { viewModel.showProfileSetup(false) },
            onSave = { name, email, branch, sem, college, regNo ->
                viewModel.updateProfile(name, email, branch, sem, college, regNo)
            }
        )
    }

    // About BEU Dialog
    if (isAboutBeuOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.showAboutBeu(false) },
            title = {
                Text("About Bihar Engineering University", fontWeight = FontWeight.Bold, color = NavyPrimary)
            },
            text = {
                Text(
                    "Bihar Engineering University (BEU), Patna is a premier state technical university established by the Government of Bihar to advance engineering education across 38+ government and affiliated technical colleges including MIT Muzaffarpur, BCE Bhagalpur, DCE Darbhanga, GCE Gaya, and LNJPIT Chhapra."
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.showAboutBeu(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Contact Us Dialog
    if (isContactUsOpen) {
        AlertDialog(
            onDismissRequest = { viewModel.showContactUs(false) },
            title = {
                Text("Contact BEU Insider", fontWeight = FontWeight.Bold, color = NavyPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Have notes to contribute or found a broken paper link?")
                    Text("Email: support@beuinsider.in", fontWeight = FontWeight.SemiBold, color = RoyalBlue)
                    Text("Campus Desk: Patna, Bihar 800001", fontSize = 12.sp, color = Color(0xFF4B5563))
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.showContactUs(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun BeuDrawerSheet(
    userName: String,
    branch: String,
    semester: Int,
    rollNumber: String,
    currentRoute: AppRoute,
    onNavigate: (AppRoute) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier = Modifier.width(290.dp)
    ) {
        // Navy University Header inside Drawer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BeuCrestLogo(color = Color.White, accentColor = AmberGold, size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                BeuBrandWordmark(fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = userName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
            Text(
                text = "$branch • Sem $semester • Roll: $rollNumber",
                fontSize = 12.sp,
                color = Color(0xFFCBD5E1)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            DrawerNavItem("Home Dashboard", Icons.Default.Home, currentRoute == AppRoute.HOME) { onNavigate(AppRoute.HOME) }
            DrawerNavItem("Notes & Study Material", Icons.Default.MenuBook, currentRoute == AppRoute.NOTES) { onNavigate(AppRoute.NOTES) }
            DrawerNavItem("Syllabus", Icons.Default.Description, currentRoute == AppRoute.SYLLABUS) { onNavigate(AppRoute.SYLLABUS) }
            DrawerNavItem("Previous Year Papers", Icons.Default.Help, currentRoute == AppRoute.PYQS) { onNavigate(AppRoute.PYQS) }
            DrawerNavItem("Courses & Topper Packs", Icons.Default.PlayCircle, currentRoute == AppRoute.COURSES) { onNavigate(AppRoute.COURSES) }
            DrawerNavItem("Branch Info", Icons.Default.AccountBalance, currentRoute == AppRoute.BRANCH_INFO) { onNavigate(AppRoute.BRANCH_INFO) }
            DrawerNavItem("Downloads", Icons.Default.Download, currentRoute == AppRoute.DOWNLOADS) { onNavigate(AppRoute.DOWNLOADS) }
            DrawerNavItem("Latest Updates", Icons.Default.Campaign, currentRoute == AppRoute.NOTICES) { onNavigate(AppRoute.NOTICES) }
            DrawerNavItem("BEU Results Portal", Icons.Default.AssignmentTurnedIn, currentRoute == AppRoute.RESULTS) { onNavigate(AppRoute.RESULTS) }
            DrawerNavItem("Search", Icons.Default.Search, currentRoute == AppRoute.SEARCH) { onNavigate(AppRoute.SEARCH) }
            DrawerNavItem("Profile & Settings", Icons.Default.Person, currentRoute == AppRoute.PROFILE) { onNavigate(AppRoute.PROFILE) }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            DrawerNavItem("Logout", Icons.AutoMirrored.Filled.ExitToApp, false, onClick = onLogout)
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp)) },
        shape = RoundedCornerShape(12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Color(0xFFEAF2FF),
            selectedIconColor = RoyalBlue,
            selectedTextColor = RoyalBlue,
            unselectedIconColor = NavyPrimary,
            unselectedTextColor = Color(0xFF1F2937)
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
