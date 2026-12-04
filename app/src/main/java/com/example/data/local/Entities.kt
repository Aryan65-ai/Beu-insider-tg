package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val branch: String,
    val semester: Int,
    val college: String,
    val regNumber: String,
    val isProfileSetup: Boolean,
    val isGoogleSignedIn: Boolean,
    val isLoggedIn: Boolean = true
)

@Entity(tableName = "purchased_notes")
data class PurchasedNoteEntity(
    @PrimaryKey val noteId: String,
    val noteTitle: String,
    val amountInr: Int,
    val purchaseDate: Long,
    val paymentId: String,
    val orderId: String
)

@Entity(tableName = "bookmarked_items")
data class BookmarkEntity(
    @PrimaryKey val docId: String,
    val title: String,
    val subject: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_files")
data class DownloadedFileEntity(
    @PrimaryKey val fileId: String,
    val fileName: String,
    val title: String,
    val fileSizeMb: Double,
    val category: String,
    val linkedDocId: String?,
    val downloadedAt: Long = System.currentTimeMillis()
)
