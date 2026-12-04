package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles")
    suspend fun clearProfile()
}

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchased_notes ORDER BY purchaseDate DESC")
    fun getAllPurchases(): Flow<List<PurchasedNoteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM purchased_notes WHERE noteId = :noteId)")
    fun isNotePurchased(noteId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordPurchase(purchase: PurchasedNoteEntity)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarked_items ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarked_items WHERE docId = :docId")
    suspend fun removeBookmark(docId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_items WHERE docId = :docId)")
    fun isBookmarked(docId: String): Flow<Boolean>
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloaded_files ORDER BY downloadedAt DESC")
    fun getAllDownloads(): Flow<List<DownloadedFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordDownload(file: DownloadedFileEntity)

    @Query("DELETE FROM downloaded_files WHERE fileId = :fileId")
    suspend fun removeDownload(fileId: String)
}
