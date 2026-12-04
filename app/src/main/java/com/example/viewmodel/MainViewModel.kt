package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DownloadedFileEntity
import com.example.data.model.AcademicDoc
import com.example.data.model.BranchDetail
import com.example.data.model.ContentType
import com.example.data.model.DownloadableFile
import com.example.data.model.NoticeItem
import com.example.data.model.StudentResult
import com.example.data.model.SyllabusItem
import com.example.data.model.UserProfile
import com.example.data.repository.BeuRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppRoute {
    SPLASH,
    LOGIN,
    HOME,
    SEARCH,
    PROFILE,
    NOTES,
    PYQS,
    SYLLABUS,
    BRANCH_INFO,
    DOWNLOADS,
    COURSES,
    NOTICES,
    RESULTS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BeuRepository(AppDatabase.getInstance(application))

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val purchasedDocIds: StateFlow<Set<String>> = repository.purchasedNoteIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val bookmarkedDocIds: StateFlow<Set<String>> = repository.bookmarkedDocIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val downloadedFileIds: StateFlow<Set<String>> = repository.downloadedFileIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val downloadedFiles: StateFlow<List<DownloadedFileEntity>> = repository.downloadedFiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentRoute = MutableStateFlow(AppRoute.SPLASH)
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private val _routeHistory = mutableListOf<AppRoute>()

    private val _selectedBranch = MutableStateFlow("CSE")
    val selectedBranch: StateFlow<String> = _selectedBranch.asStateFlow()

    private val _selectedSemester = MutableStateFlow(4)
    val selectedSemester: StateFlow<Int> = _selectedSemester.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _quickSearchCategory = MutableStateFlow<String?>(null)
    val quickSearchCategory: StateFlow<String?> = _quickSearchCategory.asStateFlow()

    private val _selectedDocForReading = MutableStateFlow<AcademicDoc?>(null)
    val selectedDocForReading: StateFlow<AcademicDoc?> = _selectedDocForReading.asStateFlow()

    private val _activeNoticeDetail = MutableStateFlow<NoticeItem?>(null)
    val activeNoticeDetail: StateFlow<NoticeItem?> = _activeNoticeDetail.asStateFlow()

    private val _selectedBranchDetail = MutableStateFlow<BranchDetail?>(null)
    val selectedBranchDetail: StateFlow<BranchDetail?> = _selectedBranchDetail.asStateFlow()

    private val _selectedSyllabus = MutableStateFlow<SyllabusItem?>(null)
    val selectedSyllabus: StateFlow<SyllabusItem?> = _selectedSyllabus.asStateFlow()

    private val _currentResult = MutableStateFlow<StudentResult?>(null)
    val currentResult: StateFlow<StudentResult?> = _currentResult.asStateFlow()

    private val _isResultLoading = MutableStateFlow(false)
    val isResultLoading: StateFlow<Boolean> = _isResultLoading.asStateFlow()

    private val _isRazorpayCheckoutOpen = MutableStateFlow(false)
    val isRazorpayCheckoutOpen: StateFlow<Boolean> = _isRazorpayCheckoutOpen.asStateFlow()

    private val _checkoutTargetDoc = MutableStateFlow<AcademicDoc?>(null)
    val checkoutTargetDoc: StateFlow<AcademicDoc?> = _checkoutTargetDoc.asStateFlow()

    private val _isProfileSetupDialogOpen = MutableStateFlow(false)
    val isProfileSetupDialogOpen: StateFlow<Boolean> = _isProfileSetupDialogOpen.asStateFlow()

    private val _isAboutBeuOpen = MutableStateFlow(false)
    val isAboutBeuOpen: StateFlow<Boolean> = _isAboutBeuOpen.asStateFlow()

    private val _isContactUsOpen = MutableStateFlow(false)
    val isContactUsOpen: StateFlow<Boolean> = _isContactUsOpen.asStateFlow()

    private val _downloadSuccessBanner = MutableStateFlow<String?>(null)
    val downloadSuccessBanner: StateFlow<String?> = _downloadSuccessBanner.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val allDocs = repository.getAllAcademicDocs()
    val allBranches = repository.getAllBranches()
    val allSyllabi = repository.getAllSyllabi()
    val allDownloadableFiles = repository.getAllDownloadableFiles()
    val allNotices = repository.getAllNotices()

    val searchResults: StateFlow<List<AcademicDoc>> = combine(
        _searchQuery,
        _quickSearchCategory
    ) { query, category ->
        allDocs.filter { doc ->
            val matchesQuery = query.isBlank() ||
                doc.title.contains(query, ignoreCase = true) ||
                doc.subject.contains(query, ignoreCase = true) ||
                doc.branch.contains(query, ignoreCase = true) ||
                doc.tags.any { it.contains(query, ignoreCase = true) }

            val matchesCat = when (category) {
                "Notes" -> doc.type == ContentType.FREE_NOTE || doc.type == ContentType.PREMIUM_NOTE
                "PYQs" -> doc.type == ContentType.PYQ
                "Courses" -> doc.type == ContentType.COURSE || doc.type == ContentType.PREMIUM_NOTE
                else -> true
            }
            matchesQuery && matchesCat
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = allDocs
    )

    init {
        viewModelScope.launch {
            delay(1500)
            if (_currentRoute.value == AppRoute.SPLASH) {
                _currentRoute.value = if (userProfile.value.isLoggedIn) AppRoute.LOGIN else AppRoute.LOGIN
            }
        }
    }

    fun finishSplash() {
        if (_currentRoute.value == AppRoute.SPLASH) {
            _currentRoute.value = AppRoute.LOGIN
        }
    }

    fun navigateTo(route: AppRoute) {
        if (_currentRoute.value != route) {
            if (_currentRoute.value != AppRoute.SPLASH && _currentRoute.value != AppRoute.LOGIN) {
                _routeHistory.add(_currentRoute.value)
            }
            _currentRoute.value = route
        }
    }

    fun selectBottomTab(route: AppRoute) {
        _routeHistory.clear()
        _currentRoute.value = route
    }

    fun navigateBack(): Boolean {
        return if (_routeHistory.isNotEmpty()) {
            _currentRoute.value = _routeHistory.removeAt(_routeHistory.lastIndex)
            true
        } else if (_currentRoute.value != AppRoute.HOME && _currentRoute.value != AppRoute.LOGIN && _currentRoute.value != AppRoute.SPLASH) {
            _currentRoute.value = AppRoute.HOME
            true
        } else {
            false
        }
    }

    fun loginWithRollNumber(rollNumber: String, password: String) {
        viewModelScope.launch {
            val cleanRoll = rollNumber.trim().ifEmpty { "123456" }
            val current = userProfile.value
            val updated = current.copy(
                regNumber = cleanRoll,
                isLoggedIn = true
            )
            repository.saveUserProfile(updated)
            _selectedBranch.value = updated.branch
            _selectedSemester.value = updated.semester
            _routeHistory.clear()
            _currentRoute.value = AppRoute.HOME
        }
    }

    fun registerStudent(name: String, rollNumber: String, branch: String, semester: Int, college: String) {
        viewModelScope.launch {
            val updated = UserProfile(
                id = "beu_student_1",
                name = name.trim().ifEmpty { "Rishan Raj" },
                email = "${name.lowercase().replace(" ", ".")}@beu-bih.ac.in",
                branch = branch,
                semester = semester,
                college = college,
                regNumber = rollNumber.trim().ifEmpty { "123456" },
                isProfileSetup = true,
                isGoogleSignedIn = true,
                isLoggedIn = true
            )
            repository.saveUserProfile(updated)
            _selectedBranch.value = branch
            _selectedSemester.value = semester
            _routeHistory.clear()
            _currentRoute.value = AppRoute.HOME
            _toastMessage.value = "Account created! Welcome ${updated.name}"
        }
    }

    fun logout() {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveUserProfile(current.copy(isLoggedIn = false))
            _routeHistory.clear()
            _currentRoute.value = AppRoute.LOGIN
            _toastMessage.value = "Logged out successfully"
        }
    }

    fun selectBranch(branch: String) {
        _selectedBranch.value = branch
    }

    fun selectSemester(sem: Int) {
        _selectedSemester.value = sem
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setQuickSearchCategory(category: String?) {
        _quickSearchCategory.value = if (_quickSearchCategory.value == category) null else category
    }

    fun openDocument(doc: AcademicDoc) {
        _selectedDocForReading.value = doc
    }

    fun openDocumentById(docId: String?) {
        val doc = allDocs.find { it.id == docId } ?: allDocs.firstOrNull()
        if (doc != null) {
            _selectedDocForReading.value = doc
        }
    }

    fun closeDocument() {
        _selectedDocForReading.value = null
    }

    fun toggleBookmark(doc: AcademicDoc) {
        viewModelScope.launch {
            val currentlyBookmarked = bookmarkedDocIds.value.contains(doc.id)
            repository.toggleBookmark(doc, currentlyBookmarked)
            _toastMessage.value = if (currentlyBookmarked) "Removed from bookmarks" else "Saved to bookmarks"
        }
    }

    fun downloadFile(file: DownloadableFile) {
        viewModelScope.launch {
            repository.recordDownload(file)
            _downloadSuccessBanner.value = "Download Successfully!"
            delay(3200)
            _downloadSuccessBanner.value = null
        }
    }

    fun downloadAcademicDoc(doc: AcademicDoc) {
        val file = DownloadableFile(
            id = "dl_${doc.id}",
            fileName = "${doc.subject.replace(" ", "_")}.pdf",
            title = doc.title,
            fileSizeMb = doc.fileSizeMb,
            category = when (doc.type) {
                ContentType.PYQ -> "PYQ"
                ContentType.SYLLABUS -> "Syllabus"
                else -> "Notes"
            },
            linkedDocId = doc.id
        )
        downloadFile(file)
    }

    fun downloadSyllabus(syllabus: SyllabusItem) {
        val file = DownloadableFile(
            id = "dl_${syllabus.id}",
            fileName = syllabus.fileName,
            title = "${syllabus.branchCode} Official BEU Syllabus",
            fileSizeMb = syllabus.fileSizeMb,
            category = "Syllabus",
            linkedDocId = "free_cse4_daa_notes"
        )
        downloadFile(file)
    }

    fun dismissDownloadBanner() {
        _downloadSuccessBanner.value = null
    }

    fun openNotice(notice: NoticeItem) {
        _activeNoticeDetail.value = notice
    }

    fun closeNotice() {
        _activeNoticeDetail.value = null
    }

    fun openBranchDetail(branch: BranchDetail) {
        _selectedBranchDetail.value = branch
    }

    fun closeBranchDetail() {
        _selectedBranchDetail.value = null
    }

    fun openSyllabusDetail(syllabus: SyllabusItem) {
        _selectedSyllabus.value = syllabus
    }

    fun closeSyllabusDetail() {
        _selectedSyllabus.value = null
    }

    fun startRazorpayCheckout(doc: AcademicDoc) {
        _checkoutTargetDoc.value = doc
        _isRazorpayCheckoutOpen.value = true
    }

    fun dismissRazorpayCheckout() {
        _isRazorpayCheckoutOpen.value = false
        _checkoutTargetDoc.value = null
    }

    fun processRazorpaySuccess(doc: AcademicDoc, paymentMethod: String) {
        viewModelScope.launch {
            val paymentId = "pay_rzp_" + System.currentTimeMillis().toString().takeLast(8)
            val orderId = "order_beu_" + (10000..99999).random()
            repository.completePurchase(
                noteId = doc.id,
                title = doc.title,
                amount = doc.priceInr,
                paymentId = paymentId,
                orderId = orderId
            )
            _isRazorpayCheckoutOpen.value = false
            _toastMessage.value = "Payment Successful via $paymentMethod! Unlocked ${doc.title}"
        }
    }

    fun searchResult(regNumber: String, sem: Int) {
        viewModelScope.launch {
            _isResultLoading.value = true
            delay(650)
            _currentResult.value = repository.getStudentResult(regNumber, sem)
            _isResultLoading.value = false
        }
    }

    fun showProfileSetup(show: Boolean) {
        _isProfileSetupDialogOpen.value = show
    }

    fun showAboutBeu(show: Boolean) {
        _isAboutBeuOpen.value = show
    }

    fun showContactUs(show: Boolean) {
        _isContactUsOpen.value = show
    }

    fun updateProfile(name: String, email: String, branch: String, semester: Int, college: String, regNo: String) {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                name = name,
                email = email,
                branch = branch,
                semester = semester,
                college = college,
                regNumber = regNo,
                isProfileSetup = true
            )
            repository.saveUserProfile(updated)
            _selectedBranch.value = branch
            _selectedSemester.value = semester
            _isProfileSetupDialogOpen.value = false
            _toastMessage.value = "Profile updated successfully"
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
