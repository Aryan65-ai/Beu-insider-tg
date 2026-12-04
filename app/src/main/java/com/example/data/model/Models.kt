package com.example.data.model

data class UserProfile(
    val id: String = "beu_student_1",
    val name: String = "Rishan Raj",
    val email: String = "rishan.raj@beu-bih.ac.in",
    val branch: String = "CSE",
    val semester: Int = 4,
    val college: String = "MIT Muzaffarpur",
    val regNumber: String = "123456",
    val isProfileSetup: Boolean = true,
    val isGoogleSignedIn: Boolean = true,
    val isLoggedIn: Boolean = true
)

enum class ContentType {
    FREE_NOTE,
    PREMIUM_NOTE,
    PYQ,
    SYLLABUS,
    COURSE
}

data class DocPage(
    val pageNumber: Int,
    val pageTitle: String,
    val previewHeading: String,
    val bodyText: String,
    val keyFormulasOrPoints: List<String> = emptyList(),
    val isLocked: Boolean = false
)

data class AcademicDoc(
    val id: String,
    val title: String,
    val subject: String,
    val branch: String,
    val semester: Int,
    val year: String = "2024",
    val type: ContentType,
    val author: String,
    val totalPages: Int,
    val fileSizeMb: Double,
    val priceInr: Int = 0,
    val rating: Double = 4.8,
    val downloads: Int = 1240,
    val description: String,
    val previewPages: List<DocPage>,
    val fullPages: List<DocPage>,
    val tags: List<String> = emptyList()
)

data class BranchDetail(
    val code: String,
    val name: String,
    val shortTitle: String,
    val overview: String,
    val coreSubjects: List<String>,
    val careerPaths: List<String>,
    val totalCredits: Int = 160
)

data class SyllabusItem(
    val id: String,
    val branchCode: String,
    val title: String,
    val semester: Int,
    val subjects: List<SyllabusSubject>,
    val fileName: String,
    val fileSizeMb: Double
)

data class SyllabusSubject(
    val code: String,
    val name: String,
    val credits: Int,
    val modules: String
)

data class DownloadableFile(
    val id: String,
    val fileName: String,
    val title: String,
    val fileSizeMb: Double,
    val category: String, // "Syllabus", "Notes", "PYQ", "Info"
    val linkedDocId: String? = null
)

data class NoticeItem(
    val id: String,
    val title: String,
    val category: String, // "Exam", "Academic", "Result", "Circular"
    val date: String,
    val refNumber: String,
    val summary: String,
    val isUrgent: Boolean = false,
    val pdfAttachment: String = "Official_Notice.pdf"
)

data class SubjectResult(
    val code: String,
    val name: String,
    val credits: Int,
    val grade: String,
    val internalMarks: Int,
    val externalMarks: Int,
    val totalMarks: Int
)

data class StudentResult(
    val regNumber: String,
    val rollNumber: String,
    val studentName: String,
    val collegeName: String,
    val branchName: String,
    val semester: Int,
    val examSession: String,
    val sgpa: Double,
    val cgpa: Double,
    val status: String,
    val subjects: List<SubjectResult>
)

data class PurchaseInfo(
    val noteId: String,
    val noteTitle: String,
    val amountInr: Int,
    val purchaseDate: Long = System.currentTimeMillis(),
    val razorpayPaymentId: String,
    val orderId: String
)
