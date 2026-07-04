package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.AppLanguage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(database)

    // Current Session State
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Database Flows
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedTeachers: StateFlow<List<UserEntity>> = repository.approvedTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<UserEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCourses: StateFlow<List<CourseEntity>> = repository.allCourses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEnrollments: StateFlow<List<EnrollmentEntity>> = repository.allEnrollments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBooks: StateFlow<List<BookEntity>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookPurchases: StateFlow<List<BookPurchaseEntity>> = repository.allBookPurchases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttendance: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLessonPlans: StateFlow<List<LessonPlanEntity>> = repository.allLessonPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyLessonRecords: StateFlow<List<DailyLessonRecordEntity>> = repository.allDailyLessonRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<ChatMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Pre-populate with beautiful default data on first launch
            repository.seedIfEmpty()
        }
    }

    // ==========================================
    // 1. Authentication & Roles
    // ==========================================

    suspend fun login(email: String, passwordHash: String): String? {
        val user = repository.getUserByEmail(email)
        return when {
            user == null -> "User not found."
            user.passwordHash != passwordHash -> "Incorrect password."
            !user.isApproved -> "Your registration is still PENDING admin approval."
            else -> {
                _currentUser.value = user
                null // Success
            }
        }
    }

    fun register(
        email: String,
        passwordHash: String,
        fullName: String,
        phoneNumber: String,
        role: String,
        profilePhotoUri: String?,
        idType: String,
        idPhotoFront: String?,
        idPhotoBack: String?
    , onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                onComplete("Email already registered.")
                return@launch
            }

            val newUser = UserEntity(
                email = email,
                passwordHash = passwordHash,
                fullName = fullName,
                phoneNumber = phoneNumber,
                role = role,
                profilePhotoUri = profilePhotoUri,
                idType = idType,
                idPhotoFront = idPhotoFront,
                idPhotoBack = idPhotoBack,
                isApproved = false // Pending approval
            )
            repository.insertUser(newUser)
            onComplete(null) // Success
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    // ==========================================
    // 2. Admin Operations
    // ==========================================

    fun approveUser(email: String) {
        viewModelScope.launch {
            repository.updateApprovalStatus(email, true)
        }
    }

    fun rejectUser(email: String) {
        viewModelScope.launch {
            repository.updateApprovalStatus(email, false)
        }
    }

    fun assignTeacherToStudent(studentId: String, teacherId: String?) {
        viewModelScope.launch {
            repository.assignTeacherToStudent(studentId, teacherId)
        }
    }

    fun createCourse(title: String, description: String, teacherId: String?) {
        viewModelScope.launch {
            repository.insertCourse(
                CourseEntity(
                    title = title,
                    description = description,
                    teacherId = teacherId
                )
            )
        }
    }

    fun createBook(title: String, author: String, price: Double, pdfUri: String?, isFree: Boolean) {
        viewModelScope.launch {
            repository.insertBook(
                BookEntity(
                    title = title,
                    author = author,
                    price = price,
                    pdfUri = pdfUri,
                    isFree = isFree
                )
            )
        }
    }

    fun approvePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            // Approve payment
            repository.updatePayment(payment.copy(isApproved = true))

            // Perform side-effects of approving payment
            if (payment.type == "SUBSCRIPTION") {
                // Find and approve course enrollment
                repository.insertEnrollment(
                    EnrollmentEntity(
                        studentId = payment.userId,
                        courseId = payment.referenceId,
                        isApproved = true,
                        progress = 0f
                    )
                )
            } else if (payment.type == "BOOK") {
                // Approve book purchase
                repository.insertBookPurchase(
                    BookPurchaseEntity(
                        studentId = payment.userId,
                        bookId = payment.referenceId,
                        isApproved = true
                    )
                )
            }
        }
    }

    fun rejectPayment(payment: PaymentEntity) {
        viewModelScope.launch {
            // We can delete or set isApproved = false (and we already have it as false)
            repository.updatePayment(payment.copy(isApproved = false))
        }
    }

    // ==========================================
    // 3. Course Enrollment & Payment (Student)
    // ==========================================

    fun requestEnrollment(studentId: String, courseId: Int) {
        viewModelScope.launch {
            // Insert payment request
            repository.insertPayment(
                PaymentEntity(
                    userId = studentId,
                    amount = 50.0,
                    type = "SUBSCRIPTION",
                    referenceId = courseId,
                    screenshotUri = "mock_screenshot_subscription_$courseId",
                    isApproved = false
                )
            )
            // Also insert a pending enrollment
            repository.insertEnrollment(
                EnrollmentEntity(
                    studentId = studentId,
                    courseId = courseId,
                    isApproved = false,
                    progress = 0f
                )
            )
        }
    }

    fun buyBook(studentId: String, bookId: Int, price: Double) {
        viewModelScope.launch {
            if (price == 0.0) {
                // Free books get approved instantly
                repository.insertBookPurchase(
                    BookPurchaseEntity(
                        studentId = studentId,
                        bookId = bookId,
                        isApproved = true
                    )
                )
            } else {
                // Paid books need payment screenshot and admin approval
                repository.insertPayment(
                    PaymentEntity(
                        userId = studentId,
                        amount = price,
                        type = "BOOK",
                        referenceId = bookId,
                        screenshotUri = "mock_screenshot_book_$bookId",
                        isApproved = false
                    )
                )
                // Also insert a pending purchase
                repository.insertBookPurchase(
                    BookPurchaseEntity(
                        studentId = studentId,
                        bookId = bookId,
                        isApproved = false
                    )
                )
            }
        }
    }

    fun updateProgress(studentId: String, courseId: Int, progress: Float) {
        viewModelScope.launch {
            repository.updateEnrollment(
                EnrollmentEntity(
                    studentId = studentId,
                    courseId = courseId,
                    isApproved = true,
                    progress = progress
                )
            )
        }
    }

    // ==========================================
    // 4. Teacher Operations
    // ==========================================

    fun markStudentAttendance(studentId: String, date: String, status: String, teacherId: String) {
        viewModelScope.launch {
            repository.insertAttendance(
                AttendanceEntity(
                    studentId = studentId,
                    date = date,
                    status = status,
                    teacherId = teacherId
                )
            )
        }
    }

    fun createLessonPlan(courseId: Int, title: String, description: String, date: String, teacherId: String) {
        viewModelScope.launch {
            repository.insertLessonPlan(
                LessonPlanEntity(
                    courseId = courseId,
                    title = title,
                    description = description,
                    date = date,
                    teacherId = teacherId
                )
            )
        }
    }

    fun createDailyLessonRecord(courseId: Int, topic: String, notes: String, date: String, teacherId: String) {
        viewModelScope.launch {
            repository.insertDailyRecord(
                DailyLessonRecordEntity(
                    courseId = courseId,
                    topic = topic,
                    notes = notes,
                    date = date,
                    teacherId = teacherId
                )
            )
        }
    }

    // ==========================================
    // 5. Communications & Announcements
    // ==========================================

    fun sendAnnouncement(title: String, content: String, senderId: String) {
        viewModelScope.launch {
            repository.insertAnnouncement(
                AnnouncementEntity(
                    title = title,
                    content = content,
                    senderId = senderId
                )
            )
        }
    }

    fun sendChatMessage(senderId: String, receiverId: String, message: String, imageUri: String? = null, videoUri: String? = null) {
        viewModelScope.launch {
            repository.sendMessage(
                ChatMessageEntity(
                    senderId = senderId,
                    receiverId = receiverId,
                    message = message,
                    imageUri = imageUri,
                    videoUri = videoUri
                )
            )
        }
    }

    // ==========================================
    // 6. User Settings
    // ==========================================

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }
}
