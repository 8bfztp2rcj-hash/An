package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

@Composable
fun AppContent(viewModel: MainViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val isDarkTheme by viewModel.isDarkMode.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    MyApplicationTheme(darkTheme = isDarkTheme) {
        val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalLayoutDirection provides layoutDirection
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                var showRegister by remember { mutableStateOf(false) }

                if (currentUser == null) {
                    if (showRegister) {
                        RegisterScreen(
                            viewModel = viewModel,
                            onNavigateToLogin = { showRegister = false }
                        )
                    } else {
                        LoginScreen(
                            viewModel = viewModel,
                            onNavigateToRegister = { showRegister = true }
                        )
                    }
                } else {
                    PortalDashboard(viewModel = viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. LOGIN SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: MainViewModel, onNavigateToRegister: () -> Unit) {
    val lang = LocalAppLanguage.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loginScope = rememberCoroutineScope()
    val isDark = viewModel.isDarkMode.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = com.example.R.drawable.img_login_hero),
            contentDescription = "Login Banner Illustration",
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, GoldMedium.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        // App Branding Header
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(BlueMedium, BlueDark)
                    )
                )
                .border(2.dp, GoldMedium, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.School,
                contentDescription = "App Logo",
                tint = GoldMedium,
                modifier = Modifier.size(54.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = Translations.get("app_name", lang),
            style = MaterialTheme.typography.headlineLarge,
            color = if (isDark) GoldMedium else BlueMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("app_title")
        )
        
        Text(
            text = "Modern Educational Platform",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Seeded User Info Box for easier evaluation
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) BlueMedium.copy(alpha = 0.3f) else GoldPale
            ),
            border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Demo Accounts (Pre-Seeded):",
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) GoldLight else BlueDark,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Admin: admin@teachly.com / admin\n" +
                           "• Teacher: teacher@teachly.com / teacher\n" +
                           "• Student: student@teachly.com / student",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Language & Theme Selectors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageSelector(viewModel)
            ThemeToggle(viewModel)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Fields
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            label = { Text(Translations.get("email", lang)) },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = GoldMedium) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            label = { Text(Translations.get("password", lang)) },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldMedium) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input")
        )

        errorMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = it,
                color = ErrorRed,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Please enter both email and password."
                } else {
                    loginScope.launch {
                        val result = viewModel.login(email.trim(), password.trim())
                        if (result != null) {
                            errorMessage = result
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("login_button"),
            colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = Translations.get("login", lang),
                color = GoldMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.testTag("register_navigation")
        ) {
            Text(
                text = Translations.get("no_account", lang),
                color = if (isDark) GoldLight else BlueLight,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ==========================================
// 2. REGISTER SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: MainViewModel, onNavigateToLogin: () -> Unit) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("STUDENT") } // STUDENT, TEACHER
    var idType by remember { mutableStateOf("NATIONAL_ID") } // NATIONAL_ID, PASSPORT, TAZKIRA

    // Simulated camera/gallery variables
    var profilePhotoUploaded by remember { mutableStateOf(false) }
    var idFrontUploaded by remember { mutableStateOf(false) }
    var idBackUploaded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateToLogin) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = Translations.get("register", lang),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role Select
        Text(
            text = Translations.get("select_role", lang),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("STUDENT", "TEACHER").forEach { role ->
                val label = if (role == "STUDENT") Translations.get("role_student", lang) else Translations.get("role_teacher", lang)
                val isSelected = selectedRole == role
                Button(
                    onClick = { selectedRole = role },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) BlueMedium else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = if (isSelected) BorderStroke(2.dp, GoldMedium) else null,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) GoldMedium else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Profile Photo Setup
        Text(
            text = Translations.get("profile_photo", lang),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isDark) BlueMedium.copy(alpha = 0.2f) else GoldPale.copy(alpha = 0.5f),
                    RoundedCornerShape(12.dp)
                )
                .border(1.dp, GoldMedium.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (profilePhotoUploaded) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = GoldMedium, modifier = Modifier.size(36.dp))
                } else {
                    Icon(Icons.Outlined.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { profilePhotoUploaded = true },
                colors = ButtonDefaults.buttonColors(containerColor = if (profilePhotoUploaded) SuccessGreen else BlueLight),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (profilePhotoUploaded) "Photo Captured ✓" else Translations.get("upload", lang),
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form Fields
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text(Translations.get("full_name", lang)) },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = GoldMedium) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(Translations.get("email", lang)) },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = GoldMedium) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(Translations.get("phone_number", lang)) },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = GoldMedium) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(Translations.get("password", lang)) },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldMedium) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ID Documents Verification Panel
        Text(
            text = Translations.get("select_id_type", lang),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        
        // ID Type Select Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("NATIONAL_ID", "PASSPORT", "TAZKIRA").forEach { type ->
                val label = when (type) {
                    "NATIONAL_ID" -> Translations.get("id_national", lang)
                    "PASSPORT" -> Translations.get("id_passport", lang)
                    else -> Translations.get("id_tazkira", lang)
                }
                val isSelected = idType == type
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) BlueMedium.copy(alpha = 0.1f) else Color.Transparent)
                        .clickable { idType = type }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = isSelected, onClick = { idType = type })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        // Upload Slots for verification
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = Translations.get("id_photos", lang),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Front Slot (All types require this)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (idType == "TAZKIRA") "Tazkira Scan (Vertical)" else Translations.get("front_side", lang),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = { idFrontUploaded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = if (idFrontUploaded) SuccessGreen else BlueLight),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (idFrontUploaded) "Uploaded ✓" else "Upload Front")
                    }
                }

                // Back Slot (Not required for Tazkira)
                if (idType != "TAZKIRA") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (idType == "PASSPORT") "Page 2 Info Scan" else Translations.get("back_side", lang),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { idBackUploaded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (idBackUploaded) SuccessGreen else BlueLight),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (idBackUploaded) "Uploaded ✓" else "Upload Back")
                        }
                    }
                }
            }
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = it, color = ErrorRed, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }

        successMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = it, color = SuccessGreen, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (fullName.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                    errorMessage = "Please fill out all the text fields."
                } else if (!profilePhotoUploaded) {
                    errorMessage = "Please upload/capture your profile photo."
                } else if (!idFrontUploaded) {
                    errorMessage = "Please upload the primary page or front side of your ID."
                } else if (idType != "TAZKIRA" && !idBackUploaded) {
                    errorMessage = "Please upload the back side or second page of your ID."
                } else {
                    errorMessage = null
                    viewModel.register(
                        email = email.trim(),
                        passwordHash = password,
                        fullName = fullName,
                        phoneNumber = phone,
                        role = selectedRole,
                        profilePhotoUri = "profile_$email",
                        idType = idType,
                        idPhotoFront = "id_front_$email",
                        idPhotoBack = if (idType != "TAZKIRA") "id_back_$email" else null
                    ) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            successMessage = "Application submitted! It will remain PENDING until an Admin approves it."
                            email = ""
                            password = ""
                            fullName = ""
                            phone = ""
                            profilePhotoUploaded = false
                            idFrontUploaded = false
                            idBackUploaded = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = Translations.get("submit", lang),
                color = GoldMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text(text = Translations.get("has_account", lang), color = if (isDark) GoldLight else BlueLight)
        }
    }
}

// ==========================================
// 3. MAIN DASHBOARD NAVIGATION
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortalDashboard(viewModel: MainViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val lang = LocalAppLanguage.current
    var currentTab by remember { mutableStateOf("HOME") } // HOME, LIBRARY, CHAT, SETTINGS, EXTRA_PANEL
    val isDark = viewModel.isDarkMode.collectAsState().value

    val role = user?.role ?: "STUDENT"

    Scaffold(
        topBar = {
            val initials = remember(user) {
                user?.fullName?.split(" ")?.mapNotNull { it.firstOrNull()?.uppercaseChar() }?.joinToString("")?.take(2) ?: "MT"
            }
            val coursesCount = viewModel.allCourses.collectAsState().value.size
            val booksCount = viewModel.allBooks.collectAsState().value.size

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(if (isDark) DarkCard else BlueMedium)
            ) {
                Spacer(modifier = Modifier.statusBarsPadding())
                
                // Top Row: Brand & Profile & Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Initials Avatar
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GoldMedium)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = BlueMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        
                        Column {
                            Text(
                                text = Translations.get("app_name", lang).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f),
                                letterSpacing = 0.5.sp
                            )
                            val firstName = user?.fullName?.split(" ")?.firstOrNull() ?: ""
                            Text(
                                text = "${Translations.get("welcome", lang)}, $firstName",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    
                    // Quick Action Icons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LanguageSelector(viewModel)
                        ThemeToggle(viewModel)
                        
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Logout",
                                tint = ErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                
                // Show statistics metrics row ONLY on the HOME tab for high density dashboard branding
                if (currentTab == "HOME") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Active Courses
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = Translations.get("active_courses", lang).uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.6f),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format("%02d", coursesCount),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        // Total Books
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = Translations.get("total_books", lang).uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.6f),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format("%02d", booksCount),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        
                        // Verified Status
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GoldMedium),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = Translations.get("status", lang).uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BlueDark.copy(alpha = 0.8f),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BlueDark
                                )
                            }
                        }
                    }
                }
                
                // Bottom gold border bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(GoldMedium)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (isDark) DarkCard else Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab == "HOME",
                    onClick = { currentTab = "HOME" },
                    icon = { Icon(Icons.Filled.Dashboard, contentDescription = null) },
                    label = { Text(Translations.get("dashboard", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isDark) BlueDark else Color.White,
                        selectedTextColor = if (isDark) GoldMedium else BlueMedium,
                        unselectedIconColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        unselectedTextColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        indicatorColor = GoldMedium
                    )
                )

                NavigationBarItem(
                    selected = currentTab == "LIBRARY",
                    onClick = { currentTab = "LIBRARY" },
                    icon = { Icon(Icons.Filled.Book, contentDescription = null) },
                    label = { Text(Translations.get("books", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isDark) BlueDark else Color.White,
                        selectedTextColor = if (isDark) GoldMedium else BlueMedium,
                        unselectedIconColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        unselectedTextColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        indicatorColor = GoldMedium
                    )
                )

                NavigationBarItem(
                    selected = currentTab == "CHAT",
                    onClick = { currentTab = "CHAT" },
                    icon = { Icon(Icons.Filled.Chat, contentDescription = null) },
                    label = { Text(Translations.get("chat", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isDark) BlueDark else Color.White,
                        selectedTextColor = if (isDark) GoldMedium else BlueMedium,
                        unselectedIconColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        unselectedTextColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        indicatorColor = GoldMedium
                    )
                )

                val hasSpecialTab = role == "ADMIN" || role == "TEACHER"
                val extraLabel = if (role == "ADMIN") "Approvals" else "Students"
                val extraIcon = if (role == "ADMIN") Icons.Filled.VerifiedUser else Icons.Filled.People

                if (hasSpecialTab) {
                    NavigationBarItem(
                        selected = currentTab == "EXTRA",
                        onClick = { currentTab = "EXTRA" },
                        icon = { Icon(extraIcon, contentDescription = null) },
                        label = { Text(extraLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) BlueDark else Color.White,
                            selectedTextColor = if (isDark) GoldMedium else BlueMedium,
                            unselectedIconColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                            unselectedTextColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                            indicatorColor = GoldMedium
                        )
                    )
                }

                NavigationBarItem(
                    selected = currentTab == "SETTINGS",
                    onClick = { currentTab = "SETTINGS" },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(Translations.get("settings", lang), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isDark) BlueDark else Color.White,
                        selectedTextColor = if (isDark) GoldMedium else BlueMedium,
                        unselectedIconColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        unselectedTextColor = if (isDark) DarkTextSecondary else LightTextSecondary,
                        indicatorColor = GoldMedium
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "HOME" -> {
                    when (role) {
                        "ADMIN" -> AdminDashboardHome(viewModel)
                        "TEACHER" -> TeacherDashboardHome(viewModel)
                        else -> StudentDashboardHome(viewModel)
                    }
                }
                "LIBRARY" -> DigitalLibraryScreen(viewModel)
                "CHAT" -> CommunicationScreen(viewModel)
                "EXTRA" -> {
                    if (role == "ADMIN") AdminVerificationScreen(viewModel)
                    else if (role == "TEACHER") TeacherStudentsScreen(viewModel)
                }
                "SETTINGS" -> SettingsScreen(viewModel)
            }
        }
    }
}

// ==========================================
// 4. ADMIN DASHBOARD HOME
// ==========================================
@Composable
fun AdminDashboardHome(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value

    val courses by viewModel.allCourses.collectAsState()
    val students by viewModel.allStudents.collectAsState()
    val teachers by viewModel.approvedTeachers.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val books by viewModel.allBooks.collectAsState()
    val announcements by viewModel.allAnnouncements.collectAsState()

    var showAddCourse by remember { mutableStateOf(false) }
    var courseTitle by remember { mutableStateOf("") }
    var courseDesc by remember { mutableStateOf("") }
    var selectedTeacherEmail by remember { mutableStateOf<String?>(null) }

    var showSendAnnounce by remember { mutableStateOf(false) }
    var announceTitle by remember { mutableStateOf("") }
    var announceBody by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Welcome Back, Administrator",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Manage educational resources, approvals, and communication.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Stats Row / Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatCard(
                    title = Translations.get("courses", lang),
                    value = courses.size.toString(),
                    icon = Icons.Filled.School,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Users (Pnd)",
                    value = students.size.toString(),
                    icon = Icons.Filled.People,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatCard(
                    title = "Teachers",
                    value = teachers.size.toString(),
                    icon = Icons.Filled.Portrait,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Library",
                    value = books.size.toString(),
                    icon = Icons.Filled.MenuBook,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showAddCourse = !showAddCourse },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = GoldMedium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Translations.get("add_course", lang), color = GoldMedium, fontSize = 12.sp)
                }

                Button(
                    onClick = { showSendAnnounce = !showSendAnnounce },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = GoldMedium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Announce", color = GoldMedium, fontSize = 12.sp)
                }
            }
        }

        // Add Course Panel Expandable
        if (showAddCourse) {
            item {
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create a New Course", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = courseTitle,
                            onValueChange = { courseTitle = it },
                            label = { Text(Translations.get("course_title", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = courseDesc,
                            onValueChange = { courseDesc = it },
                            label = { Text(Translations.get("course_description", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Select Teacher dropdown / row simulation
                        Text("Select Approved Teacher:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (teachers.isEmpty()) {
                            Text("No approved teachers registered.", color = ErrorRed, fontSize = 12.sp)
                        } else {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                teachers.forEach { teacher ->
                                    val isTeacherSelected = selectedTeacherEmail == teacher.email
                                    FilterChip(
                                        selected = isTeacherSelected,
                                        onClick = { selectedTeacherEmail = teacher.email },
                                        label = { Text(teacher.fullName) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = {
                                    if (courseTitle.isNotBlank()) {
                                        viewModel.createCourse(courseTitle, courseDesc, selectedTeacherEmail)
                                        courseTitle = ""
                                        courseDesc = ""
                                        selectedTeacherEmail = null
                                        showAddCourse = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Create")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showAddCourse = false }) {
                                Text("Cancel", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Send Announcement Panel Expandable
        if (showSendAnnounce) {
            item {
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(Translations.get("send_announcement", lang), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = announceTitle,
                            onValueChange = { announceTitle = it },
                            label = { Text(Translations.get("announcement_title", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = announceBody,
                            onValueChange = { announceBody = it },
                            label = { Text(Translations.get("announcement_body", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = {
                                    if (announceTitle.isNotBlank() && announceBody.isNotBlank()) {
                                        viewModel.sendAnnouncement(announceTitle, announceBody, viewModel.currentUser.value?.email ?: "Admin")
                                        announceTitle = ""
                                        announceBody = ""
                                        showSendAnnounce = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Publish")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showSendAnnounce = false }) {
                                Text("Cancel", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Active Course Catalog Lists
        item {
            Text(
                text = "Course Catalog",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        if (courses.isEmpty()) {
            item {
                Text("No courses available yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(courses) { course ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(course.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$${course.price}",
                                fontWeight = FontWeight.Bold,
                                color = GoldMedium,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(course.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Portrait, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldMedium)
                            Spacer(modifier = Modifier.width(4.dp))
                            val teacherName = teachers.find { it.email == course.teacherId }?.fullName ?: course.teacherId ?: "Unassigned"
                            Text("Teacher: $teacherName", style = MaterialTheme.typography.bodySmall, color = GoldDark)
                        }
                    }
                }
            }
        }

        // Announcements Stream
        item {
            Text(
                text = "Latest Announcements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        if (announcements.isEmpty()) {
            item {
                Text("No announcements issued.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(announcements) { announce ->
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(announce.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(announce.content, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. TEACHER DASHBOARD HOME
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardHome(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value

    val courses by viewModel.allCourses.collectAsState()
    val lessonPlans by viewModel.allLessonPlans.collectAsState()
    val lessonRecords by viewModel.allDailyLessonRecords.collectAsState()
    val students by viewModel.allStudents.collectAsState()

    // Filter teacher specific courses
    val teacherCourses = courses.filter { it.teacherId == currentUser?.email }
    val teacherStudents = students.filter { it.assignedTeacherId == currentUser?.email }

    var showAddPlan by remember { mutableStateOf(false) }
    var selectedCourseId by remember { mutableStateOf(0) }
    var planTitle by remember { mutableStateOf("") }
    var planDesc by remember { mutableStateOf("") }
    var planDate by remember { mutableStateOf("2026-07-04") }

    var showAddRecord by remember { mutableStateOf(false) }
    var recordTopic by remember { mutableStateOf("") }
    var recordNotes by remember { mutableStateOf("") }
    var recordDate by remember { mutableStateOf("2026-07-04") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Teacher Portal: ${currentUser?.fullName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Mark attendance, log lesson plans, and update records.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Attendance Action Grid Quick Link
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isDark) BlueMedium.copy(alpha = 0.3f) else GoldPale),
                border = BorderStroke(1.dp, GoldMedium),
                onClick = { /* Instruct user that attendance can be completed in the extra tab! */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldMedium),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BlueDark)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = Translations.get("attendance", lang),
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldLight else BlueDark
                        )
                        Text(
                            text = "Log daily attendance for your ${teacherStudents.size} students. Use the 'Students' navigation tab below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Quick Buttons for Plans & Records
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddPlan = !showAddPlan; showAddRecord = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = GoldMedium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Translations.get("add_lesson_plan", lang), color = GoldMedium, fontSize = 11.sp, maxLines = 1)
                }

                Button(
                    onClick = { showAddRecord = !showAddRecord; showAddPlan = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, tint = GoldMedium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Translations.get("add_daily_record", lang), color = GoldMedium, fontSize = 11.sp, maxLines = 1)
                }
            }
        }

        // Add Plan Form
        if (showAddPlan) {
            item {
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(Translations.get("add_lesson_plan", lang), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Select Course Flow
                        Text("Select Course:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            teacherCourses.forEach { course ->
                                val isSelected = selectedCourseId == course.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCourseId = course.id },
                                    label = { Text(course.title) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = planTitle,
                            onValueChange = { planTitle = it },
                            label = { Text("Plan Topic / Objectives") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = planDesc,
                            onValueChange = { planDesc = it },
                            label = { Text(Translations.get("notes", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = planDate,
                            onValueChange = { planDate = it },
                            label = { Text(Translations.get("date", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = {
                                    if (planTitle.isNotBlank() && selectedCourseId != 0) {
                                        viewModel.createLessonPlan(selectedCourseId, planTitle, planDesc, planDate, currentUser?.email ?: "")
                                        planTitle = ""
                                        planDesc = ""
                                        showAddPlan = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Save Plan")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showAddPlan = false }) {
                                Text("Cancel", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Add Record Form
        if (showAddRecord) {
            item {
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(Translations.get("add_daily_record", lang), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Select Course
                        Text("Select Course:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            teacherCourses.forEach { course ->
                                val isSelected = selectedCourseId == course.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCourseId = course.id },
                                    label = { Text(course.title) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = recordTopic,
                            onValueChange = { recordTopic = it },
                            label = { Text(Translations.get("topic", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = recordNotes,
                            onValueChange = { recordNotes = it },
                            label = { Text(Translations.get("notes", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = recordDate,
                            onValueChange = { recordDate = it },
                            label = { Text(Translations.get("date", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = {
                                    if (recordTopic.isNotBlank() && selectedCourseId != 0) {
                                        viewModel.createDailyLessonRecord(selectedCourseId, recordTopic, recordNotes, recordDate, currentUser?.email ?: "")
                                        recordTopic = ""
                                        recordNotes = ""
                                        showAddRecord = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Log Record")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showAddRecord = false }) {
                                Text("Cancel", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Display Active Plans
        item {
            Text(
                text = "Lesson Objectives",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        val myPlans = lessonPlans.filter { it.teacherId == currentUser?.email }
        if (myPlans.isEmpty()) {
            item {
                Text("No planned lessons recorded.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(myPlans) { plan ->
                val courseTitle = courses.find { it.id == plan.courseId }?.title ?: "General Class"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(courseTitle, fontWeight = FontWeight.Bold, color = BlueMedium, style = MaterialTheme.typography.bodyMedium)
                            Text(plan.date, style = MaterialTheme.typography.bodySmall, color = GoldDark)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(plan.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text(plan.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    }
                }
            }
        }

        // Display Daily Records
        item {
            Text(
                text = "Daily Teaching Records",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        val myRecords = lessonRecords.filter { it.teacherId == currentUser?.email }
        if (myRecords.isEmpty()) {
            item {
                Text("No daily records logged yet.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(myRecords) { rec ->
                val courseTitle = courses.find { it.id == rec.courseId }?.title ?: "General Class"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(courseTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(rec.date, style = MaterialTheme.typography.bodySmall, color = GoldDark)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Topic: ${rec.topic}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        Text("Notes: ${rec.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. STUDENT DASHBOARD HOME
// ==========================================
@Composable
fun StudentDashboardHome(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value

    val courses by viewModel.allCourses.collectAsState()
    val enrollments by viewModel.allEnrollments.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val lessonPlans by viewModel.allLessonPlans.collectAsState()
    val lessonRecords by viewModel.allDailyLessonRecords.collectAsState()
    val teachers by viewModel.approvedTeachers.collectAsState()

    var showQRDialogForCourseId by remember { mutableStateOf<Int?>(null) }
    var screenshotUploadedForCourseId by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Assalamu Alaikum, ${currentUser?.fullName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Track your courses, attendance, progress and library books.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Attendance Stats summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCard else BlueMedium),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "YOUR INSTRUCTOR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.8f),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val assignedTeacher = teachers.find { it.email == currentUser?.assignedTeacherId }
                        Text(
                            text = assignedTeacher?.fullName ?: "Awaiting Assignment",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDark) GoldMedium else Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldMedium)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            color = BlueDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Academic Courses",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        if (courses.isEmpty()) {
            item {
                Text("No courses available.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(courses) { course ->
                val myEnrollment = enrollments.find { it.studentId == currentUser?.email && it.courseId == course.id }
                val isEnrolled = myEnrollment?.isApproved == true
                val isPending = myEnrollment != null && !myEnrollment.isApproved

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = if (isEnrolled) BorderStroke(1.5.dp, GoldMedium) else BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCard else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left visual icon
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isDark) Color(0xFF1A2238) else Color(0xFFE0E7FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (course.title.contains("Math", ignoreCase = true)) "📐" else "📚",
                                    fontSize = 18.sp
                                )
                            }
                            
                            // Title, pricing and details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = course.title,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDark) Color.White else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = "$${course.price}/mo",
                                        fontWeight = FontWeight.Bold,
                                        color = GoldMedium,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = course.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDark) DarkTextSecondary else LightTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isEnrolled) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Translations.get("progress", lang) + ":",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) DarkTextSecondary else LightTextSecondary
                                    )
                                    Text(
                                        text = "${(myEnrollment.progress * 100).toInt()}%",
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Slider(
                                    value = myEnrollment.progress,
                                    onValueChange = { viewModel.updateProgress(currentUser?.email ?: "", course.id, it) },
                                    colors = SliderDefaults.colors(
                                        thumbColor = GoldMedium,
                                        activeTrackColor = GoldMedium,
                                        inactiveTrackColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                                    )
                                )
                            }
                        } else if (isPending) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) Color(0xFF1F2432) else Color(0xFFF8FAFC))
                                    .border(1.dp, if (isDark) Color(0xFF2C3243) else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(Translations.get("pending_enrollment", lang), fontWeight = FontWeight.Bold, color = GoldDark, fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = { showQRDialogForCourseId = course.id },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(Translations.get("enroll_course", lang), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Interactive QR Payment Dialog Simulation
        showQRDialogForCourseId?.let { courseId ->
            item {
                Card(
                    border = BorderStroke(2.dp, GoldMedium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Manually Pay Course Subscription", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showQRDialogForCourseId = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Translations.get("qr_desc", lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // QR Code Simulation Drawing
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .align(Alignment.CenterHorizontally)
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .border(2.dp, GoldMedium, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // QR Graphic Representation
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.QrCode2, contentDescription = "QR Code Logo", tint = BlueDark, modifier = Modifier.size(100.dp))
                                Text("Ansari QR Code", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BlueDark)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Card ID / Account Number:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "KAB-987-1234-ANSARI",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldDark
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Screenshot Upload Simulation
                        Button(
                            onClick = { screenshotUploadedForCourseId = courseId },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (screenshotUploadedForCourseId == courseId) SuccessGreen else BlueLight
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (screenshotUploadedForCourseId == courseId) "Receipt Selected ✓" else Translations.get("upload_receipt", lang)
                            )
                        }

                        if (screenshotUploadedForCourseId == courseId) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.requestEnrollment(currentUser?.email ?: "", courseId)
                                    showQRDialogForCourseId = null
                                    screenshotUploadedForCourseId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldMedium),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Confirm Paid - Submit Screenshot", color = BlueDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Lesson Objectives & Daily Teaching Record Stream (Student gets to read them)
        item {
            Text(
                text = "Assigned Lessons Plan & Topic Records",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
        }

        val myPlans = lessonPlans.filter { courses.find { c -> c.id == it.courseId }?.teacherId == currentUser?.assignedTeacherId }
        val myRecords = lessonRecords.filter { courses.find { c -> c.id == it.courseId }?.teacherId == currentUser?.assignedTeacherId }

        if (myPlans.isEmpty() && myRecords.isEmpty()) {
            item {
                Text("No recent class material logged.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(myPlans) { plan ->
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Lesson Target", fontWeight = FontWeight.Bold, color = GoldMedium, fontSize = 11.sp)
                            Text(plan.date, fontSize = 11.sp, color = GoldDark)
                        }
                        Text(plan.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(plan.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            items(myRecords) { rec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Daily Record", fontWeight = FontWeight.Bold, color = BlueMedium, fontSize = 11.sp)
                            Text(rec.date, fontSize = 11.sp)
                        }
                        Text("Topic covered: ${rec.topic}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text("Notes: ${rec.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. DIGITAL LIBRARY SCREEN (SHARED)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalLibraryScreen(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value
    val scope = rememberCoroutineScope()

    val books by viewModel.allBooks.collectAsState()
    val purchases by viewModel.allBookPurchases.collectAsState()

    var showAddBook by remember { mutableStateOf(false) }
    var bookTitle by remember { mutableStateOf("") }
    var bookAuthor by remember { mutableStateOf("") }
    var bookPrice by remember { mutableStateOf("") }
    var bookIsFree by remember { mutableStateOf(true) }

    // Download animations
    var activeDownloadBookId by remember { mutableStateOf<Int?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var readBookTitle by remember { mutableStateOf<String?>(null) }

    val role = currentUser?.role ?: "STUDENT"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Translations.get("digital_library", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldMedium else BlueMedium
                    )
                    Text(
                        text = "Access, download or purchase certified educational PDFs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                if (role == "ADMIN") {
                    Button(
                        onClick = { showAddBook = !showAddBook },
                        colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Translations.get("upload", lang), color = GoldMedium)
                    }
                }
            }
        }

        // Read Book Simulated PDF dialog
        readBookTitle?.let { bookName ->
            item {
                Card(
                    border = BorderStroke(2.dp, GoldMedium),
                    colors = CardDefaults.cardColors(containerColor = BlueDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PDF Viewer Simulator", color = GoldLight, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { readBookTitle = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(64.dp), tint = ErrorRed)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(bookName, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                        Text(
                            text = "[Page 1/24]\n\n" +
                                   "Ansari Teachly Certified Lesson Module.\n" +
                                   "In this chapter, we explore advanced educational methodologies and exercises structured to expand cognitive reading skills with localized text overlays.\n\n" +
                                   "This is a fully integrated offline document, secured via repository structures.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Add Book Form Expandable (Admin Only)
        if (showAddBook && role == "ADMIN") {
            item {
                Card(
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(Translations.get("upload_book", lang), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bookTitle,
                            onValueChange = { bookTitle = it },
                            label = { Text(Translations.get("book_title", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bookAuthor,
                            onValueChange = { bookAuthor = it },
                            label = { Text(Translations.get("author", lang)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = bookIsFree, onCheckedChange = { bookIsFree = it })
                            Text("Free Book")
                        }

                        if (!bookIsFree) {
                            OutlinedTextField(
                                value = bookPrice,
                                onValueChange = { bookPrice = it },
                                label = { Text("Book Price ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = {
                                    if (bookTitle.isNotBlank() && bookAuthor.isNotBlank()) {
                                        val price = if (bookIsFree) 0.0 else (bookPrice.toDoubleOrNull() ?: 10.0)
                                        viewModel.createBook(bookTitle, bookAuthor, price, "pdf_url", bookIsFree)
                                        bookTitle = ""
                                        bookAuthor = ""
                                        bookPrice = ""
                                        bookIsFree = true
                                        showAddBook = false
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Upload Book")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { showAddBook = false }) {
                                Text("Cancel", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Book Catalogs List
        if (books.isEmpty()) {
            item {
                Text("No books uploaded in library.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(books) { book ->
                val hasPurchased = purchases.find { it.studentId == currentUser?.email && it.bookId == book.id }?.isApproved == true
                val canAccess = book.isFree || hasPurchased || role == "ADMIN" || role == "TEACHER"

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                Text("By: ${book.author}", style = MaterialTheme.typography.bodySmall, color = GoldDark)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (book.isFree) SuccessGreen else GoldMedium)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (book.isFree) "FREE" else "$${book.price}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (canAccess) {
                            if (activeDownloadBookId == book.id) {
                                Column {
                                    Text("Downloading File...", fontSize = 11.sp)
                                    LinearProgressIndicator(
                                        progress = downloadProgress,
                                        color = GoldMedium,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    )
                                    if (downloadProgress >= 1f) {
                                        Button(
                                            onClick = { readBookTitle = book.title; activeDownloadBookId = null },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Read PDF Book", color = Color.White)
                                        }
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        activeDownloadBookId = book.id
                                        downloadProgress = 0f
                                        // Simulate progressive download
                                        scope.launch {
                                            for (i in 1..10) {
                                                kotlinx.coroutines.delay(100)
                                                downloadProgress = i / 10f
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, tint = GoldLight)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(Translations.get("download", lang), color = GoldLight)
                                }
                            }
                        } else {
                            // Paid Book needs purchase
                            Button(
                                onClick = {
                                    viewModel.buyBook(currentUser?.email ?: "", book.id, book.price)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldMedium),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Buy & Purchase PDF", color = BlueDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. CHAT & COMMUNICATION SCREEN
// ==========================================
@Composable
fun CommunicationScreen(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value

    val allUsers by viewModel.allUsers.collectAsState()
    val allMessages by viewModel.allMessages.collectAsState()

    var activeChatWithUserEmail by remember { mutableStateOf<String?>(null) }
    var chatInputText by remember { mutableStateOf("") }

    // Filter chat list (We can message anyone approved of opposite role, plus admin)
    val chatList = allUsers.filter {
        it.email != currentUser?.email && it.isApproved
    }

    if (activeChatWithUserEmail == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = Translations.get("chat", lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Contact teachers, administrators and assigned peers instantly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatList) { participant ->
                    val roleLabel = when (participant.role) {
                        "ADMIN" -> Translations.get("role_admin", lang)
                        "TEACHER" -> Translations.get("role_teacher", lang)
                        else -> Translations.get("role_student", lang)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeChatWithUserEmail = participant.email }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldMedium),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    participant.fullName.take(1),
                                    fontWeight = FontWeight.Bold,
                                    color = BlueDark
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(participant.fullName, fontWeight = FontWeight.Bold)
                                Row {
                                    Text(
                                        text = roleLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = participant.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        val opponent = allUsers.find { it.email == activeChatWithUserEmail }
        val opponentName = opponent?.fullName ?: activeChatWithUserEmail ?: ""
        val messagesFlow = allMessages.filter {
            (it.senderId == currentUser?.email && it.receiverId == activeChatWithUserEmail) ||
            (it.senderId == activeChatWithUserEmail && it.receiverId == currentUser?.email)
        }.sortedBy { it.timestamp }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { activeChatWithUserEmail = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(opponentName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Secure Peer-to-Peer Encryption Active", fontSize = 10.sp, color = SuccessGreen)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message Board LazyList
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        if (isDark) DarkBg.copy(alpha = 0.5f) else GoldPale.copy(alpha = 0.3f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, GoldMedium.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messagesFlow) { msg ->
                        val isMe = msg.senderId == currentUser?.email
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isMe) 12.dp else 0.dp,
                                    bottomEnd = if (isMe) 0.dp else 12.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMe) BlueMedium else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = msg.message,
                                        color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    // Simulated Attachments
                                    msg.imageUri?.let {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(160.dp, 100.dp)
                                                .background(Color.Gray, RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Image, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action row to send message with optional simulated attachments
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    // Simulate sending custom image
                    viewModel.sendChatMessage(
                        senderId = currentUser?.email ?: "",
                        receiverId = activeChatWithUserEmail ?: "",
                        message = "📷 Shared an educational chart",
                        imageUri = "shared_image"
                    )
                }) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Add Photo", tint = GoldMedium)
                }

                IconButton(onClick = {
                    // Simulate voice calling info
                    viewModel.sendChatMessage(
                        senderId = currentUser?.email ?: "",
                        receiverId = activeChatWithUserEmail ?: "",
                        message = "📞 Voice/Video Connection - Upgradable Premium Module"
                    )
                }) {
                    Icon(Icons.Filled.Call, contentDescription = "Call Option", tint = GoldMedium)
                }

                OutlinedTextField(
                    value = chatInputText,
                    onValueChange = { chatInputText = it },
                    placeholder = { Text(Translations.get("send_msg", lang)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        if (chatInputText.isNotBlank()) {
                            viewModel.sendChatMessage(
                                senderId = currentUser?.email ?: "",
                                receiverId = activeChatWithUserEmail ?: "",
                                message = chatInputText
                            )
                            chatInputText = ""
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(contentColor = BlueMedium)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = GoldMedium)
                }
            }
        }
    }
}

// ==========================================
// 9. ADMIN APPROVALS & VERIFICATION TAB
// ==========================================
@Composable
fun AdminVerificationScreen(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value

    val allUsers by viewModel.allUsers.collectAsState()
    val teachers by viewModel.approvedTeachers.collectAsState()
    val payments by viewModel.allPayments.collectAsState()

    var activeImageReviewUri by remember { mutableStateOf<String?>(null) }

    val pendingUsers = allUsers.filter { !it.isApproved && it.role != "ADMIN" }
    val pendingPayments = payments.filter { !it.isApproved }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Security Approvals & Verifications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Manually review identity documents and confirm transaction subscription receipts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Expanded Document Viewer Drawer Simulator
        activeImageReviewUri?.let { documentName ->
            item {
                Card(
                    border = BorderStroke(2.dp, GoldMedium),
                    colors = CardDefaults.cardColors(containerColor = BlueDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ID Scan Document Viewer", color = GoldLight, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { activeImageReviewUri = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Render beautiful mock ID Card graphic!
                        Box(
                            modifier = Modifier
                                .size(280.dp, 160.dp)
                                .background(
                                    Brush.linearGradient(colors = listOf(GoldPale, Color.White)),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(2.dp, GoldMedium, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("REPUBLIC IDENTIFICATION CARD", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BlueDark)
                                    Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(12.dp), tint = GoldMedium)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BlueDark.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Portrait, contentDescription = null, tint = BlueDark)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("DOC: $documentName", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BlueDark)
                                        Text("ISSUED: KABUL SECTOR", fontSize = 8.sp, color = Color.Gray)
                                        Text("VERIFIED: ANSARI EDUCATIONAL", fontSize = 8.sp, color = GoldDark, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 1: User Registration Requests
        item {
            Text(
                text = "Pending Registrations (${pendingUsers.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (pendingUsers.isEmpty()) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else ErrorRed
            )
        }

        if (pendingUsers.isEmpty()) {
            item {
                Text("No pending registration approvals.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(pendingUsers) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(user.fullName, fontWeight = FontWeight.Bold)
                                Text("Email: ${user.email}", style = MaterialTheme.typography.bodySmall)
                                Text("Phone: ${user.phoneNumber}", style = MaterialTheme.typography.bodySmall)
                            }
                            Badge(containerColor = GoldMedium) {
                                Text(user.role, color = BlueDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Submitted ID Type: ${user.idType}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldDark)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Review ID Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { activeImageReviewUri = user.idPhotoFront },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueLight),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Review Scan", fontSize = 11.sp, color = Color.White)
                            }
                            
                            Button(
                                onClick = { viewModel.approveUser(user.email) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translations.get("approve", lang), fontSize = 11.sp, color = Color.White)
                            }

                            Button(
                                onClick = { viewModel.rejectUser(user.email) },
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translations.get("reject", lang), fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Student Assignment
        item {
            Text(
                text = "Assign Students to Teachers",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }

        val studentsToAssign = allUsers.filter { it.role == "STUDENT" && it.isApproved }
        if (studentsToAssign.isEmpty()) {
            item {
                Text("No verified students available for assignment.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(studentsToAssign) { student ->
                val activeTeacherName = teachers.find { it.email == student.assignedTeacherId }?.fullName ?: "None Assigned"
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(student.fullName, fontWeight = FontWeight.Bold)
                        Text("Current Assigned: $activeTeacherName", fontSize = 11.sp, color = GoldDark)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Assign dropdown simulation row
                        Text("Select Teacher to Assign:", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            teachers.forEach { teacher ->
                                FilterChip(
                                    selected = student.assignedTeacherId == teacher.email,
                                    onClick = { viewModel.assignTeacherToStudent(student.email, teacher.email) },
                                    label = { Text(teacher.fullName, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Payment Verifications (Receipt Upload Reviews)
        item {
            Text(
                text = "Subscription Receipts Verify (${pendingPayments.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (pendingPayments.isEmpty()) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f) else ErrorRed
            )
        }

        if (pendingPayments.isEmpty()) {
            item {
                Text("No pending transaction receipts.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(pendingPayments) { pay ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, GoldMedium.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("User: ${pay.userId}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Amount: $${pay.amount}", fontWeight = FontWeight.Bold, color = GoldMedium)
                                Text("Type: ${pay.type}", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { activeImageReviewUri = pay.screenshotUri },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueLight),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("View Receipt", fontSize = 10.sp, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { viewModel.approvePayment(pay) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Confirm Approve")
                            }
                            Button(
                                onClick = { viewModel.rejectPayment(pay) },
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 10. TEACHER'S STUDENT LIST & ATTENDANCE SHEET TAB
// ==========================================
@Composable
fun TeacherStudentsScreen(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value

    val students by viewModel.allStudents.collectAsState()
    val attendanceRecords by viewModel.allAttendance.collectAsState()

    val myStudents = students.filter { it.assignedTeacherId == currentUser?.email }

    var selectedStudentEmailForAttendance by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf("2026-07-04") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = Translations.get("assigned_students", lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDark) GoldMedium else BlueMedium
            )
            Text(
                text = "Mark student attendance sheet and monitor progress logs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Attendance Quick Sheet Row
        selectedStudentEmailForAttendance?.let { email ->
            val student = myStudents.find { it.email == email }
            item {
                Card(
                    border = BorderStroke(2.dp, GoldMedium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mark Attendance: ${student?.fullName}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { selectedStudentEmailForAttendance = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = { selectedDate = it },
                            label = { Text("Selected Date (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    viewModel.markStudentAttendance(email, selectedDate, "PRESENT", currentUser?.email ?: "")
                                    selectedStudentEmailForAttendance = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translations.get("mark_present", lang))
                            }
                            Button(
                                onClick = {
                                    viewModel.markStudentAttendance(email, selectedDate, "ABSENT", currentUser?.email ?: "")
                                    selectedStudentEmailForAttendance = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translations.get("mark_absent", lang))
                            }
                            Button(
                                onClick = {
                                    viewModel.markStudentAttendance(email, selectedDate, "LATE", currentUser?.email ?: "")
                                    selectedStudentEmailForAttendance = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldMedium),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translations.get("mark_late", lang), color = BlueDark)
                            }
                        }
                    }
                }
            }
        }

        if (myStudents.isEmpty()) {
            item {
                Text("No students assigned to you yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(myStudents) { stud ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stud.fullName, fontWeight = FontWeight.Bold)
                                Text("Email: ${stud.email}", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { selectedStudentEmailForAttendance = stud.email },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueMedium),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Log Attendance", color = GoldMedium, fontSize = 11.sp)
                            }
                        }

                        // Display his/her recent logs
                        val myLogs = attendanceRecords.filter { it.studentId == stud.email }
                        if (myLogs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Recent Sheets:", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                myLogs.forEach { log ->
                                    val badgeColor = when (log.status) {
                                        "PRESENT" -> SuccessGreen
                                        "ABSENT" -> ErrorRed
                                        else -> GoldMedium
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(badgeColor.copy(alpha = 0.2f))
                                            .border(1.dp, badgeColor, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("${log.date}: ${log.status}", fontSize = 9.sp, color = if (isDark) Color.White else badgeColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. APP SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val lang = LocalAppLanguage.current
    val isDark = viewModel.isDarkMode.collectAsState().value
    val currentUser = viewModel.currentUser.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(64.dp), tint = GoldMedium)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = Translations.get("settings", lang),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) GoldMedium else BlueMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Profile Detail Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Logged in User Credentials", fontWeight = FontWeight.Bold, color = GoldMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Name: ${currentUser?.fullName}")
                Text("Email: ${currentUser?.email}")
                Text("Role: ${currentUser?.role}")
                Text("Status: Approved Portal Access")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Language Select Button
        Text(Translations.get("language", lang), fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        LanguageSelector(viewModel)

        Spacer(modifier = Modifier.height(24.dp))

        // Dark/Light Theme Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(Translations.get("theme", lang), fontWeight = FontWeight.Bold)
            ThemeToggle(viewModel)
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Ansari Teachly Platform • Version 1.0.0\n" +
                   "Designed with modern scale modular architecture for video-call, live classes, and advanced audio streaming upgrades.",
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            lineHeight = 16.sp
        )
    }
}

// ==========================================
// REUSABLE MINI COMPONENTS
// ==========================================

@Composable
fun DashboardStatCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCard else Color.White),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF1A2238) else BlueMedium.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldMedium,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else BlueMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) DarkTextSecondary else LightTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LanguageSelector(viewModel: MainViewModel) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("language_selector_button")
        ) {
            Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldMedium)
            Spacer(modifier = Modifier.width(6.dp))
            Text(currentLang.nativeName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.values().forEach { language ->
                DropdownMenuItem(
                    text = { Text(language.nativeName) },
                    onClick = {
                        viewModel.setLanguage(language)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ThemeToggle(viewModel: MainViewModel) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    IconButton(
        onClick = { viewModel.toggleDarkMode() },
        modifier = Modifier.testTag("theme_toggle_button")
    ) {
        Icon(
            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = "Theme Toggle",
            tint = GoldMedium
        )
    }
}
