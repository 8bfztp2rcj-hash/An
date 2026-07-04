package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class Repository(private val db: AppDatabase) {

    val allUsers: Flow<List<UserEntity>> = db.userDao().getAllUsersFlow()
    val approvedTeachers: Flow<List<UserEntity>> = db.userDao().getApprovedTeachersFlow()
    val allStudents: Flow<List<UserEntity>> = db.userDao().getAllStudentsFlow()

    val allCourses: Flow<List<CourseEntity>> = db.courseDao().getAllCoursesFlow()
    val allEnrollments: Flow<List<EnrollmentEntity>> = db.enrollmentDao().getAllEnrollmentsFlow()
    val allBooks: Flow<List<BookEntity>> = db.bookDao().getAllBooksFlow()
    val allBookPurchases: Flow<List<BookPurchaseEntity>> = db.bookPurchaseDao().getAllBookPurchasesFlow()
    val allPayments: Flow<List<PaymentEntity>> = db.paymentDao().getAllPaymentsFlow()
    val allAttendance: Flow<List<AttendanceEntity>> = db.attendanceDao().getAllAttendanceFlow()
    val allLessonPlans: Flow<List<LessonPlanEntity>> = db.lessonPlanDao().getAllLessonPlansFlow()
    val allDailyLessonRecords: Flow<List<DailyLessonRecordEntity>> = db.dailyLessonRecordDao().getAllDailyLessonRecordsFlow()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = db.announcementDao().getAllAnnouncementsFlow()
    val allMessages: Flow<List<ChatMessageEntity>> = db.chatDao().getAllMessagesFlow()

    // Users
    suspend fun getUserByEmail(email: String): UserEntity? = db.userDao().getUserByEmail(email)
    suspend fun insertUser(user: UserEntity) = db.userDao().insertUser(user)
    suspend fun updateUser(user: UserEntity) = db.userDao().updateUser(user)
    suspend fun updateApprovalStatus(email: String, approved: Boolean) = db.userDao().updateApprovalStatus(email, approved)
    suspend fun assignTeacherToStudent(studentId: String, teacherId: String?) = db.userDao().assignTeacher(studentId, teacherId)

    // Courses
    suspend fun insertCourse(course: CourseEntity) = db.courseDao().insertCourse(course)
    suspend fun deleteCourse(id: Int) = db.courseDao().deleteCourse(id)
    suspend fun getCourseById(id: Int) = db.courseDao().getCourseById(id)

    // Enrollments
    fun getStudentEnrollments(studentId: String): Flow<List<EnrollmentEntity>> = db.enrollmentDao().getStudentEnrollmentsFlow(studentId)
    suspend fun insertEnrollment(enrollment: EnrollmentEntity) = db.enrollmentDao().insertEnrollment(enrollment)
    suspend fun updateEnrollment(enrollment: EnrollmentEntity) = db.enrollmentDao().updateEnrollment(enrollment)
    suspend fun deleteEnrollment(studentId: String, courseId: Int) = db.enrollmentDao().deleteEnrollment(studentId, courseId)

    // Books
    suspend fun insertBook(book: BookEntity) = db.bookDao().insertBook(book)
    suspend fun deleteBook(id: Int) = db.bookDao().deleteBook(id)
    suspend fun insertBookPurchase(purchase: BookPurchaseEntity) = db.bookPurchaseDao().insertBookPurchase(purchase)
    suspend fun updateBookPurchase(purchase: BookPurchaseEntity) = db.bookPurchaseDao().updateBookPurchase(purchase)

    // Payments
    fun getPaymentsForUser(userId: String): Flow<List<PaymentEntity>> = db.paymentDao().getPaymentsForUserFlow(userId)
    suspend fun insertPayment(payment: PaymentEntity) = db.paymentDao().insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = db.paymentDao().updatePayment(payment)

    // Attendance
    fun getStudentAttendance(studentId: String): Flow<List<AttendanceEntity>> = db.attendanceDao().getStudentAttendanceFlow(studentId)
    suspend fun insertAttendance(attendance: AttendanceEntity) = db.attendanceDao().insertAttendance(attendance)

    // Lesson Plans & Daily Records
    suspend fun insertLessonPlan(plan: LessonPlanEntity) = db.lessonPlanDao().insertLessonPlan(plan)
    suspend fun insertDailyRecord(record: DailyLessonRecordEntity) = db.dailyLessonRecordDao().insertDailyRecord(record)

    // Announcements
    suspend fun insertAnnouncement(announcement: AnnouncementEntity) = db.announcementDao().insertAnnouncement(announcement)

    // Chats
    fun getChatMessages(user1: String, user2: String): Flow<List<ChatMessageEntity>> = db.chatDao().getChatMessagesFlow(user1, user2)
    suspend fun sendMessage(message: ChatMessageEntity) = db.chatDao().insertMessage(message)

    // Pre-seed logic for a perfect live demo
    suspend fun seedIfEmpty() {
        val existingUsers = allUsers.firstOrNull() ?: emptyList()
        if (existingUsers.isEmpty()) {
            // Seed Admin
            db.userDao().insertUser(
                UserEntity(
                    email = "admin@teachly.com",
                    passwordHash = "admin",
                    fullName = "Dr. Mohammad Amin (Admin)",
                    phoneNumber = "+93 799 123 456",
                    role = "ADMIN",
                    profilePhotoUri = "mock_profile_admin",
                    idType = "PASSPORT",
                    idPhotoFront = "mock_id_front",
                    idPhotoBack = "mock_id_back",
                    isApproved = true
                )
            )

            // Seed Teacher
            db.userDao().insertUser(
                UserEntity(
                    email = "teacher@teachly.com",
                    passwordHash = "teacher",
                    fullName = "Ustad Rahimullah (Teacher)",
                    phoneNumber = "+93 700 987 654",
                    role = "TEACHER",
                    profilePhotoUri = "mock_profile_teacher",
                    idType = "NATIONAL_ID",
                    idPhotoFront = "mock_id_front",
                    idPhotoBack = "mock_id_back",
                    isApproved = true
                )
            )

            // Seed Student
            db.userDao().insertUser(
                UserEntity(
                    email = "student@teachly.com",
                    passwordHash = "student",
                    fullName = "Ahmad Shah (Student)",
                    phoneNumber = "+93 788 456 789",
                    role = "STUDENT",
                    profilePhotoUri = "mock_profile_student",
                    idType = "TAZKIRA",
                    idPhotoFront = "mock_id_front",
                    idPhotoBack = null,
                    isApproved = true,
                    assignedTeacherId = "teacher@teachly.com"
                )
            )

            // Seed Courses
            db.courseDao().insertCourse(
                CourseEntity(
                    id = 1,
                    title = "Modern English Grammar",
                    description = "Comprehensive English learning course focusing on grammar, vocabulary, and direct communication skills.",
                    price = 50.0,
                    teacherId = "teacher@teachly.com"
                )
            )
            db.courseDao().insertCourse(
                CourseEntity(
                    id = 2,
                    title = "Arabic Literature (Al-Balagha)",
                    description = "Advanced study of classic eloquence, syntax, and poetry structures in Arabic writing.",
                    price = 50.0,
                    teacherId = "teacher@teachly.com"
                )
            )
            db.courseDao().insertCourse(
                CourseEntity(
                    id = 3,
                    title = "Persian Islamic Art & Calligraphy",
                    description = "Learn historical Nastaliq scripting styles, geometry, and design from basic strokes to complete layouts.",
                    price = 50.0,
                    teacherId = "teacher@teachly.com"
                )
            )

            // Seed Library Books
            db.bookDao().insertBook(
                BookEntity(
                    id = 1,
                    title = "Essential English Grammar Exercises",
                    author = "Raymond Murphy",
                    price = 0.0,
                    pdfUri = "pdf_english_grammar",
                    isFree = true
                )
            )
            db.bookDao().insertBook(
                BookEntity(
                    id = 2,
                    title = "Introduction to Arabic Poetry",
                    author = "Dr. Farabi",
                    price = 15.0,
                    pdfUri = "pdf_arabic_poetry",
                    isFree = false
                )
            )
            db.bookDao().insertBook(
                BookEntity(
                    id = 3,
                    title = "Tafsir Al-Jalalayn (Volume 1)",
                    author = "Jalal al-Din al-Mahalli",
                    price = 0.0,
                    pdfUri = "pdf_tafsir",
                    isFree = true
                )
            )

            // Seed an announcement
            db.announcementDao().insertAnnouncement(
                AnnouncementEntity(
                    id = 1,
                    title = "Welcome to Ansari Teachly Portal",
                    content = "We are thrilled to launch the Ansari Teachly Portal! Student registrations are now fully operational, and our educational programs are ready. If you are a new student, please register, upload your Tazkira/Passport, and await admin approval.",
                    senderId = "admin@teachly.com"
                )
            )

            // Seed a welcome message
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    id = 1,
                    senderId = "admin@teachly.com",
                    receiverId = "student@teachly.com",
                    message = "Salam Ahmad! Welcome to Ansari Teachly. I see your registration is fully verified. Let me know if you need assistance assigning your courses."
                )
            )
            db.chatDao().insertMessage(
                ChatMessageEntity(
                    id = 2,
                    senderId = "student@teachly.com",
                    receiverId = "admin@teachly.com",
                    message = "Walaikum Assalam Dr. Amin! Thank you so much for the quick approval. I am very excited to start the Modern English Grammar course!"
                )
            )
        }
    }
}
