package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.FarmStateEntity
import com.example.data.TaskEntity
import com.example.ui.theme.*

@Composable
fun AppContent(viewModel: MainViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (viewModel.currentScreen) {
            is Screen.Login -> LoginScreen(viewModel)
            is Screen.SignUp -> SignUpScreen(viewModel)
            is Screen.Onboarding -> OnboardingScreen(viewModel)
            is Screen.Dashboard -> DashboardScreen(viewModel)
        }

        // Display beautiful alerts / gamified triggers
        viewModel.uiMessage?.let { msg ->
            Dialog(onDismissRequest = { viewModel.uiMessage = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🔔 SYSTEM MESSAGE",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            text = msg,
                            color = OnSurfaceLight,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                        Button(
                            onClick = { viewModel.uiMessage = null },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Acknowledge", color = DarkBg)
                        }
                    }
                }
            }
        }
    }
}

// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Logo / Icon Header
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(EmeraldPrimary, DarkBg)))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("🌱", fontSize = 50.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Try To Be Better",
            color = OnSurfaceLight,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.testTag("app_title")
        )

        Text(
            text = "Gamify your habits, protect your virtual farm.",
            color = OliveGray,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "SECURE LOGIN",
                    color = EmeraldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = viewModel.loginEmail,
                    onValueChange = { viewModel.loginEmail = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = EmeraldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = viewModel.loginPassword,
                    onValueChange = { viewModel.loginPassword = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = EmeraldPrimary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                if (viewModel.authErrorMessage.isNotEmpty()) {
                    Text(
                        text = viewModel.authErrorMessage,
                        color = SunsetAlert,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.handleLogin() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button")
                ) {
                    Text("Secure Sign In", color = DarkBg, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Don't have an account?", color = OliveGray, fontSize = 14.sp)
            TextButton(
                onClick = { viewModel.handleLogin() /* Navigate or switch */ 
                    // To swap screens simply:
                    viewModel.authErrorMessage = ""
                    val act = viewModel.currentScreen
                    // Handled Screen change below
                },
                modifier = Modifier.clickable { 
                    viewModel.authErrorMessage = ""
                    viewModel.navigateToSignUp()
                }
            ) {
                Text(
                    text = "Sign Up Here",
                    color = MintSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        viewModel.authErrorMessage = ""
                        viewModel.navigateToSignUp()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // Instant Demo Login Badge
        Card(
            colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
            modifier = Modifier.clickable {
                viewModel.loginEmail = "grower@farm.com"
                viewModel.loginPassword = "password123"
                viewModel.handleLogin()
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                Text(
                    text = "Tap to Auto-Fill & Test with Demo Character",
                    color = MintSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- SIGN UP SCREEN ---
@Composable
fun SignUpScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌱", fontSize = 48.sp)
        Text(
            text = "Create Account",
            color = OnSurfaceLight,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Start your self-discipline journey now",
            color = OliveGray,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                OutlinedTextField(
                    value = viewModel.signupEmail,
                    onValueChange = { viewModel.signupEmail = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = EmeraldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("signup_email")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.signupPassword,
                    onValueChange = { viewModel.signupPassword = it },
                    label = { Text("Password (Min 6 chars)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = EmeraldPrimary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("signup_password")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.signupConfirmPassword,
                    onValueChange = { viewModel.signupConfirmPassword = it },
                    label = { Text("Confirm Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm Password", tint = EmeraldPrimary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("signup_confirm")
                )

                if (viewModel.authErrorMessage.isNotEmpty()) {
                    Text(
                        text = viewModel.authErrorMessage,
                        color = SunsetAlert,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { viewModel.handleSignUp() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Register & Begin", color = DarkBg, fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Already registered?", color = OliveGray, fontSize = 14.sp)
            TextButton(
                onClick = {
                    viewModel.authErrorMessage = ""
                    viewModel.navigateToLogin()
                }
            ) {
                Text("Login Instead", color = MintSecondary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- ONBOARDING QUESTIONNAIRE SCREEN ---
@Composable
fun OnboardingScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "CHARACTER CREATION",
                color = EmeraldPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                fontSize = 13.sp
            )
            Text(
                text = "Who are you, Grower?",
                color = OnSurfaceLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
            Text(
                text = "This sets your starting digital farmer avatar and title.",
                color = OliveGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "1. SELECT GENDER",
                    color = OnSurfaceLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                // Boy / Girl visual selection cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Boy Selection Card
                    val isBoySelected = viewModel.onboardingGender == "Boy"
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBoySelected) EmeraldPrimary.copy(alpha = 0.15f) else DarkBg
                        ),
                        border = BorderStroke(
                            width = if (isBoySelected) 2.dp else 1.dp,
                            color = if (isBoySelected) EmeraldPrimary else OliveGray.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.onboardingGender = "Boy" }
                            .testTag("gender_boy")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("👦", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Boy",
                                color = if (isBoySelected) EmeraldPrimary else OnBackgroundLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Moss Gatherer", color = OliveGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }

                    // Girl Selection Card
                    val isGirlSelected = viewModel.onboardingGender == "Girl"
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isGirlSelected) EmeraldPrimary.copy(alpha = 0.15f) else DarkBg
                        ),
                        border = BorderStroke(
                            width = if (isGirlSelected) 2.dp else 1.dp,
                            color = if (isGirlSelected) EmeraldPrimary else OliveGray.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.onboardingGender = "Girl" }
                            .testTag("gender_girl")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("👧", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Girl",
                                color = if (isGirlSelected) EmeraldPrimary else OnBackgroundLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Dew Sower", color = OliveGray, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "2. CHARACTER IDENTIFICATION",
                    color = OnSurfaceLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = viewModel.onboardingName,
                    onValueChange = { viewModel.onboardingName = it },
                    label = { Text("Enter Character/Farmer Name") },
                    placeholder = { Text("e.g., Spruce, Clover") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = OliveGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("character_name_input")
                )

                if (viewModel.onboardingError.isNotEmpty()) {
                    Text(
                        text = viewModel.onboardingError,
                        color = SunsetAlert,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }

        Button(
            onClick = { viewModel.handleOnboardingSubmit() },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("submit_onboarding")
        ) {
            Text("Awaken Your Farm & Begin", color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// --- CORE VIRTUAL FARM GAMEPLAY DASHBOARD VIEW ---
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val farmState by viewModel.farmState.collectAsState()
    val todayTasks by viewModel.todayTasks.collectAsState()

    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Character Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userProfile?.gender == "Boy") "👦" else "👧",
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = userProfile?.characterName ?: "Farmer",
                            color = OnSurfaceLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (userProfile?.gender == "Boy") "Moss Gatherer" else "Dew Sower",
                            color = EmeraldPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Log out action button
                TextButton(onClick = { viewModel.handleLogout() }) {
                    Text("Logout", color = SunsetAlert, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                }
            }
        },
        floatingActionButton = {
            if (farmState?.isDead == false) {
                FloatingActionButton(
                    onClick = { viewModel.showAddTaskDialog = true },
                    containerColor = EmeraldPrimary,
                    contentColor = DarkBg,
                    modifier = Modifier.testTag("add_custom_task_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add custom Habit")
                }
            }
        }
    ) { innerPadding ->
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (farmState != null) {
                val fState = farmState!!

                if (fState.isDead) {
                    // Lock app behind Discipline Commitment Death Screen
                    DeathScreen(viewModel = viewModel, farmState = fState)
                } else {
                    // Regular interactive dashboard
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Core Virtual Farm status visual Card
                        item {
                            VirtualFarmGraphicsCard(fState = fState)
                        }

                        // 2. Section: System Mandatory Habits
                        item {
                            Text(
                                text = "SYSTEM MANDATORY HABITS 🛡️",
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        val waterTask = todayTasks.find { it.type == "WATER" }
                        if (waterTask != null) {
                            item {
                                WaterIntakeCard(task = waterTask, onWaterAdd = { ml ->
                                    viewModel.incrementWater(waterTask, ml)
                                })
                            }
                        }

                        val workoutTask = todayTasks.find { it.type == "WORKOUT" }
                        if (workoutTask != null) {
                            item {
                                WorkoutTimerCard(
                                    task = workoutTask,
                                    secondsElapsed = viewModel.workoutSecondsElapsed,
                                    isRunning = viewModel.isWorkoutTimerRunning,
                                    onToggleTimer = { viewModel.toggleWorkoutTimer(workoutTask) },
                                    onCompleteInstantly = { viewModel.completeWorkoutInstantly(workoutTask) }
                                )
                            }
                        }

                        // 3. Section: Custom Goals
                        item {
                            Text(
                                text = "YOUR DISCIPLINE GOALS 🧪",
                                color = MintSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }

                        val customTasks = todayTasks.filter { it.type == "CUSTOM" }
                        if (customTasks.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DeepSurface.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, OliveGray.copy(alpha = 0.15f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("✏️", fontSize = 28.sp)
                                        Text(
                                            "No customized goals added yet.",
                                            color = OliveGray,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                        Text(
                                            "Tap the green button below to log your reading, coding, or running routines!",
                                            color = OliveGray,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            items(customTasks) { task ->
                                CustomHabitRow(task = task, onCheckChanged = { checked ->
                                    val targetProg = if (checked) 1f else 0f
                                    viewModel.updateTaskProgress(task, targetProg)
                                }, onDeleteClicked = {
                                    viewModel.deleteCustomTask(task.id)
                                })
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            } else {
                // Loading surface
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }

            // --- Dialog to Add Custom task ---
            if (viewModel.showAddTaskDialog) {
                Dialog(onDismissRequest = { viewModel.showAddTaskDialog = false }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepSurface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Add Habit Goal",
                                color = OnSurfaceLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = viewModel.customTaskTitle,
                                onValueChange = { viewModel.customTaskTitle = it },
                                label = { Text("Habit Title") },
                                placeholder = { Text("e.g. Read physical book for 30 mins") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldPrimary,
                                    unfocusedBorderColor = OliveGray
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_task_input")
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.showAddTaskDialog = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel", color = OnBackgroundLight)
                                }
                                Button(
                                    onClick = { viewModel.addCustomTask() },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Add Goal", color = DarkBg, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- VIRTUAL FARM GRAPHICS COMPOSABLE ---
@Composable
fun VirtualFarmGraphicsCard(fState: FarmStateEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Stats Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VIRTUAL FARM",
                        color = OliveGray,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Level ${fState.level}",
                        color = OnSurfaceLight,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                }

                // Health HP display
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            fState.health > 60 -> EmeraldPrimary.copy(alpha = 0.15f)
                            fState.health > 30 -> GoldNurture.copy(alpha = 0.15f)
                            else -> SunsetAlert.copy(alpha = 0.15f)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            fState.health > 60 -> EmeraldPrimary
                            fState.health > 30 -> GoldNurture
                            else -> SunsetAlert
                        }
                    )
                ) {
                    Text(
                        text = "${fState.health} HP",
                        color = when {
                            fState.health > 60 -> MintSecondary
                            fState.health > 30 -> GoldNurture
                            else -> SunsetAlert
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Health Bar
            Text(
                text = "Farm Health Status",
                color = OnBackgroundLight,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            LinearProgressIndicator(
                progress = fState.health / 100f,
                color = when {
                    fState.health > 60 -> EmeraldPrimary
                    fState.health > 30 -> GoldNurture
                    else -> SunsetAlert
                },
                trackColor = DarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Level XP Progression Bar
            val xpNeeded = fState.level * 100
            val xpProgress = fState.xp.toFloat() / xpNeeded.toFloat()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Nectar Experience",
                    color = OnBackgroundLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${fState.xp} / ${xpNeeded} XP",
                    color = MintSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = xpProgress,
                color = MintSecondary,
                trackColor = DarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Visual Plant Stage render (Geometric Balance)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(32.dp))
                    .background(DeepSurface)
                    .border(BorderStroke(1.dp, OliveGray), RoundedCornerShape(32.dp))
                    .padding(16.dp)
            ) {
                // Background Dotted Pattern (Geometric grid dots)
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val dotColor = EmeraldPrimary.copy(alpha = 0.15f)
                    val spacing = 24.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        var y = 0f
                        while (y < size.height) {
                            drawCircle(
                                color = dotColor,
                                radius = 2.dp.toPx(),
                                center = androidx.compose.ui.geometry.Offset(x, y)
                            )
                            y += spacing
                        }
                        x += spacing
                    }
                }

                // 3x3 Interactive/Status Plot Grid
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Col 1
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Plot (0,0) - Glowing Jade Hub
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.8f))
                            )
                        }

                        // Plot (1,0) - Empty or showing growing weed
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (fState.level >= 2) {
                                Text("🌱", fontSize = 16.sp)
                            }
                        }

                        // Plot (2,0) - Capsule energy channel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.25f))
                            )
                        }
                    }

                    // Col 2
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Plot (0,1) - Empty or showing growing weed
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (fState.level >= 4) {
                                Text("🌿", fontSize = 16.sp)
                            }
                        }

                        // Plot (1,1) - Core Active Farmer Seedling (The Center Hero!)
                        val farmVisual = getFarmVisualForLevel(fState.level)
                        Box(
                            modifier = Modifier
                                .weight(1.2f) // slightly larger to represent scale-110
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(EmeraldPrimary)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(farmVisual.emoji, fontSize = 28.sp)
                            }
                        }

                        // Plot (2,1) - Empty
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💧", fontSize = 12.sp)
                        }
                    }

                    // Col 3
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Plot (0,2) - Rotated Diamond Core
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(45f)
                                    .background(EmeraldPrimary.copy(alpha = 0.5f))
                            )
                        }

                        // Plot (1,2) - Empty
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.1f)), RoundedCornerShape(12.dp))
                        ) {
                            if (fState.level >= 3) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🌸", fontSize = 14.sp)
                                }
                            }
                        }

                        // Plot (2,2) - Level Indicator block
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MintSecondary)
                                .border(BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${fState.level}",
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Farm thriving label overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepSurface.copy(alpha = 0.9f))
                        .border(BorderStroke(1.dp, OliveGray), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    val farmVisual = getFarmVisualForLevel(fState.level)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "STATUS: ${farmVisual.stageTitle}",
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = farmVisual.stageDescription,
                                color = OnBackgroundLight.copy(alpha = 0.7f),
                                fontSize = 9.sp
                            )
                        }
                        Text(
                            text = "Next: ${(fState.level * 100 - fState.xp)} XP",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

class FarmVisual(val emoji: String, val stageTitle: String, val stageDescription: String)

fun getFarmVisualForLevel(level: Int): FarmVisual {
    return when (level) {
        1 -> FarmVisual("🌱", "Sprouted Sprout", "A fragile tiny seedling resting on wet dark soil. Needs constant water.")
        2 -> FarmVisual("🌿", "Growing Shrub", "A leafy little shrub bursting with emerald foliage. Showing early signs of dedication.")
        3 -> FarmVisual("🌸", "Wild Bloom", "Magnificent petals opening up to greet the forest morning. You have high levels of discipline!")
        4 -> FarmVisual("🍓", "Fruity Shrub", "Lush red wild forest strawberries are ripening on the green branches.")
        else -> FarmVisual("🌳✨", "World Tree", "A mighty golden oak radiating magical particles. A breathtaking proof of your absolute consistency!")
    }
}

// --- WATER INTAKE MANAGEMENT CARD ---
@Composable
fun WaterIntakeCard(task: TaskEntity, onWaterAdd: (Float) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) MintSecondary.copy(alpha = 0.2f) else DeepSurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) EmeraldPrimary else OliveGray.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TealSecondary.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🥛", fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = "Water Intake Target",
                            color = OnSurfaceLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Target: 4.0 Liters (4000 ml)",
                            color = OnBackgroundLight.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                }

                if (task.isCompleted) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MintSecondary.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, EmeraldPrimary)
                    ) {
                        Text(
                            text = "COMPLETED",
                            color = EmeraldPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Water progress metrics
            val progressPercent = ((task.currentProgress / task.targetProgress).coerceIn(0f, 1f) * 100).toInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${task.currentProgress.toInt()} ml / ${task.targetProgress.toInt()} ml",
                    color = TealAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$progressPercent%",
                    color = TealAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = (task.currentProgress / task.targetProgress).coerceAtMost(1f),
                color = TealAccent,
                trackColor = DarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive addition buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onWaterAdd(250f) },
                    colors = ButtonDefaults.buttonColors(containerColor = MintSecondary),
                    border = BorderStroke(1.dp, OliveGray),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+250ml Glass", color = EmeraldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onWaterAdd(500f) },
                    colors = ButtonDefaults.buttonColors(containerColor = MintSecondary),
                    border = BorderStroke(1.dp, OliveGray),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+500ml Bottle", color = EmeraldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- WORKOUT MANAGEMENT WIDGET CARD ---
@Composable
fun WorkoutTimerCard(
    task: TaskEntity,
    secondsElapsed: Int,
    isRunning: Boolean,
    onToggleTimer: () -> Unit,
    onCompleteInstantly: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GoldNurture.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏱️", fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                    Column {
                        Text(
                            text = "Daily Workout (Min 20 min)",
                            color = OnSurfaceLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Requires minimum 20 minutes to earn XP.",
                            color = OliveGray,
                            fontSize = 11.sp
                        )
                    }
                }

                if (task.isCompleted) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF27AE60).copy(alpha = 0.15f))
                    ) {
                        Text(
                            text = "COMPLETED",
                            color = Color(0xFF2ECC71),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Workout active progress stats
            val currentMinutes = task.currentProgress.toInt()
            val targetMinutes = task.targetProgress.toInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${currentMinutes} mins / ${targetMinutes} mins completed",
                    color = GoldNurture,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(task.currentProgress / task.targetProgress * 100).toInt()}%",
                    color = GoldNurture,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = task.currentProgress / task.targetProgress,
                color = GoldNurture,
                trackColor = DarkBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Active ticking timer panel
            AnimatedVisibility(visible = isRunning || secondsElapsed > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(DarkBg, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isRunning) SunsetAlert else OliveGray)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRunning) "Active Workout Session" else "Session Paused",
                            color = OnBackgroundLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Format MM:SS
                    val displayMins = secondsElapsed / 60
                    val displaySecs = secondsElapsed % 60
                    val timerStr = String.format("%02d:%02d", displayMins, displaySecs)
                    Text(
                        text = timerStr,
                        color = SunsetAlert,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            // Interactive control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleTimer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) SunsetAlert.copy(alpha = 0.2f) else GoldNurture.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Text(
                        text = if (isRunning) "⏸️ Pause & Save" else "⏱️ Start stopwatch",
                        color = if (isRunning) SunsetAlert else GoldNurture,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onCompleteInstantly,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Text(
                        text = "Instantly complete",
                        color = MintSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- CUSTOM HABIT ROW ITEM COMPOSABLE ---
@Composable
fun CustomHabitRow(
    task: TaskEntity,
    onCheckChanged: (Boolean) -> Unit,
    onDeleteClicked: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) MintSecondary.copy(alpha = 0.2f) else DeepSurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (task.isCompleted) EmeraldPrimary else OliveGray.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onCheckChanged,
                    colors = CheckboxDefaults.colors(
                        checkedColor = EmeraldPrimary,
                        uncheckedColor = OliveGray
                    ),
                    modifier = Modifier.testTag("habit_checkbox_${task.id}")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = task.title,
                        color = if (task.isCompleted) OliveGray else OnSurfaceLight,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Rewards: +20 XP",
                        color = EmeraldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(onClick = onDeleteClicked) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Goal", tint = SunsetAlert.copy(alpha = 0.8f))
            }
        }
    }
}

// --- DEAD VIRTUAL FARM REVIVAL SCREEN ---
@Composable
fun DeathScreen(viewModel: MainViewModel, farmState: FarmStateEntity) {
    var penanceWords by remember { mutableStateOf("") }
    val requiredCommitment = "I commit to daily discipline"
    val confirmationSuccessful = penanceWords.trim().equals(requiredCommitment, ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg.copy(alpha = 0.98f))
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(SunsetAlert.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🥀", fontSize = 55.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "TRAGEDY OF DISCIPLINE",
                color = SunsetAlert,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontSize = 13.sp
            )
            Text(
                text = "Your Farm Has Died",
                color = OnSurfaceLight,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = "Your farm withered and collapsed at Level ${farmState.level} due to incomplete daily checkout goals.",
                color = OliveGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SunsetAlert.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✍️ SIGN DISCIPLINE CONFIRMATION",
                        color = GoldNurture,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "To clear your sloth and revive a new seed, type the discipline oath precisely below:",
                        color = OnBackgroundLight,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "\"$requiredCommitment\"",
                        color = EmeraldPrimary,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBg, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = penanceWords,
                        onValueChange = { penanceWords = it },
                        label = { Text("Type Commitment") },
                        placeholder = { Text("I commit to daily discipline") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (confirmationSuccessful) EmeraldPrimary else GoldNurture,
                            unfocusedBorderColor = OliveGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("penance_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (confirmationSuccessful) {
                        viewModel.handleRevivalWithPenance()
                    }
                },
                enabled = confirmationSuccessful,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    disabledContainerColor = OliveGray.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("revive_button")
            ) {
                Text(
                    text = "Perform Penance & Plant Fresh Seed 🌱",
                    color = if (confirmationSuccessful) DarkBg else OnBackgroundLight.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { viewModel.handleLogout() }) {
                Text("Logout Account", color = OliveGray, fontWeight = FontWeight.Bold)
            }
        }
    }
}
