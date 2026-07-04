package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. Entities
// ==========================================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val fullName: String,
    val phoneNumber: String,
    val role: String, // "ADMIN", "TEACHER", "STUDENT"
    val profilePhotoUri: String?,
    val idType: String, // "NATIONAL_ID", "PASSPORT", "TAZKIRA"
    val idPhotoFront: String?,
    val idPhotoBack: String?,
    val isApproved: Boolean = false,
    val assignedTeacherId: String? = null // For students, assigned by admin
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double = 50.0,
    val teacherId: String? = null // email of assigned teacher
)

@Entity(tableName = "enrollments", primaryKeys = ["studentId", "courseId"])
data class EnrollmentEntity(
    val studentId: String,
    val courseId: Int,
    val isApproved: Boolean = false,
    val progress: Float = 0f
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val price: Double = 0.0, // 0.0 means free
    val pdfUri: String?, // Location of pdf
    val isFree: Boolean = true
)

@Entity(tableName = "book_purchases", primaryKeys = ["studentId", "bookId"])
data class BookPurchaseEntity(
    val studentId: String,
    val bookId: Int,
    val isApproved: Boolean = false
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val amount: Double,
    val type: String, // "SUBSCRIPTION", "BOOK"
    val referenceId: Int, // courseId or bookId
    val screenshotUri: String?,
    val isApproved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val date: String, // "YYYY-MM-DD"
    val status: String, // "PRESENT", "ABSENT", "LATE"
    val teacherId: String
)

@Entity(tableName = "lesson_plans")
data class LessonPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val title: String,
    val description: String,
    val date: String,
    val teacherId: String
)

@Entity(tableName = "daily_lesson_records")
data class DailyLessonRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val topic: String,
    val notes: String,
    val date: String,
    val teacherId: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: Long = System.currentTimeMillis(),
    val senderId: String
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val receiverId: String, // Admin can have email "ADMIN_GLOBAL" or specific admin email
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val videoUri: String? = null,
    val audioUri: String? = null, // Future upgrade voice call record / voice note
    val callDuration: Int? = null // Future upgrade call info
)

// ==========================================
// 2. DAOs
// ==========================================

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isApproved = :approved WHERE email = :email")
    suspend fun updateApprovalStatus(email: String, approved: Boolean)

    @Query("UPDATE users SET assignedTeacherId = :teacherId WHERE email = :studentId")
    suspend fun assignTeacher(studentId: String, teacherId: String?)

    @Query("SELECT * FROM users WHERE role = 'TEACHER' AND isApproved = 1")
    fun getApprovedTeachersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    fun getAllStudentsFlow(): Flow<List<UserEntity>>
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses")
    fun getAllCoursesFlow(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    suspend fun getCourseById(id: Int): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourse(id: Int)
}

@Dao
interface EnrollmentDao {
    @Query("SELECT * FROM enrollments")
    fun getAllEnrollmentsFlow(): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments WHERE studentId = :studentId")
    fun getStudentEnrollmentsFlow(studentId: String): Flow<List<EnrollmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: EnrollmentEntity)

    @Update
    suspend fun updateEnrollment(enrollment: EnrollmentEntity)

    @Query("DELETE FROM enrollments WHERE studentId = :studentId AND courseId = :courseId")
    suspend fun deleteEnrollment(studentId: String, courseId: Int)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books")
    fun getAllBooksFlow(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteBook(id: Int)
}

@Dao
interface BookPurchaseDao {
    @Query("SELECT * FROM book_purchases")
    fun getAllBookPurchasesFlow(): Flow<List<BookPurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookPurchase(purchase: BookPurchaseEntity)

    @Update
    suspend fun updateBookPurchase(purchase: BookPurchaseEntity)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPaymentsFlow(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE userId = :userId ORDER BY timestamp DESC")
    fun getPaymentsForUserFlow(userId: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Update
    suspend fun updatePayment(payment: PaymentEntity)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun getAllAttendanceFlow(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun getStudentAttendanceFlow(studentId: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)
}

@Dao
interface LessonPlanDao {
    @Query("SELECT * FROM lesson_plans")
    fun getAllLessonPlansFlow(): Flow<List<LessonPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonPlan(plan: LessonPlanEntity)
}

@Dao
interface DailyLessonRecordDao {
    @Query("SELECT * FROM daily_lesson_records")
    fun getAllDailyLessonRecordsFlow(): Flow<List<DailyLessonRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyRecord(record: DailyLessonRecordEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY date DESC")
    fun getAllAnnouncementsFlow(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE (senderId = :user1 AND receiverId = :user2) OR (senderId = :user2 AND receiverId = :user1) ORDER BY timestamp ASC")
    fun getChatMessagesFlow(user1: String, user2: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
}

// ==========================================
// 3. Database
// ==========================================

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        EnrollmentEntity::class,
        BookEntity::class,
        BookPurchaseEntity::class,
        PaymentEntity::class,
        AttendanceEntity::class,
        LessonPlanEntity::class,
        DailyLessonRecordEntity::class,
        AnnouncementEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun enrollmentDao(): EnrollmentDao
    abstract fun bookDao(): BookDao
    abstract fun bookPurchaseDao(): BookPurchaseDao
    abstract fun paymentDao(): PaymentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun lessonPlanDao(): LessonPlanDao
    abstract fun dailyLessonRecordDao(): DailyLessonRecordDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ansari_teachly_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
