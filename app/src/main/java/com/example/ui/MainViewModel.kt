package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class Screen {
    object Login : Screen()
    object SignUp : Screen()
    object Onboarding : Screen()
    object Dashboard : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())

    // --- Navigation & Auth States ---
    var currentScreen by mutableStateOf<Screen>(Screen.Login)
        private set

    fun navigateToSignUp() {
        currentScreen = Screen.SignUp
    }

    fun navigateToLogin() {
        currentScreen = Screen.Login
    }

    var currentUserEmail by mutableStateOf("")
        private set

    var authErrorMessage by mutableStateOf("")
    var uiMessage by mutableStateOf<String?>(null)

    // --- Inputs for Auth ---
    var loginEmail by mutableStateOf("")
    var loginPassword by mutableStateOf("")

    var signupEmail by mutableStateOf("")
    var signupPassword by mutableStateOf("")
    var signupConfirmPassword by mutableStateOf("")

    // --- Inputs for Onboarding ---
    var onboardingGender by mutableStateOf("") // "Boy" or "Girl"
    var onboardingName by mutableStateOf("")
    var onboardingError by mutableStateOf("")

    // --- UI/UX Interactive Forms ---
    var showAddTaskDialog by mutableStateOf(false)
    var customTaskTitle by mutableStateOf("")
    
    // --- Workout Action Timer State ---
    var isWorkoutTimerRunning by mutableStateOf(false)
    var workoutSecondsElapsed by mutableStateOf(0)
    private var timerJob: Job? = null

    // --- Observable Room Database Data Streams ---
    private val _userProfile = MutableStateFlow<UserEntity?>(null)
    val userProfile: StateFlow<UserEntity?> = _userProfile.asStateFlow()

    private val _farmState = MutableStateFlow<FarmStateEntity?>(null)
    val farmState: StateFlow<FarmStateEntity?> = _farmState.asStateFlow()

    private val _todayTasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val todayTasks: StateFlow<List<TaskEntity>> = _todayTasks.asStateFlow()

    // --- Active flows collector jobs ---
    private var flowsJob: Job? = null

    init {
        // Create an automatic demo user to allow instant testing and seamless evaluation
        viewModelScope.launch {
            val demoUser = repository.getUserByEmail("grower@farm.com")
            if (demoUser == null) {
                repository.insertUser(
                    UserEntity(
                        email = "grower@farm.com",
                        passwordHash = "password123",
                        isOnboarded = true,
                        characterName = "Aria",
                        gender = "Girl"
                    )
                )
            }
        }
    }

    // --- Auth Action Handlers ---
    fun handleLogin() {
        if (loginEmail.isBlank() || loginPassword.isBlank()) {
            authErrorMessage = "Fields cannot be empty"
            return
        }
        viewModelScope.launch {
            val user = repository.getUserByEmail(loginEmail.trim())
            if (user != null && user.passwordHash == loginPassword) {
                authErrorMessage = ""
                currentUserEmail = user.email
                if (user.isOnboarded) {
                    startUserSession(user.email)
                } else {
                    currentScreen = Screen.Onboarding
                }
            } else {
                authErrorMessage = "Invalid email or password. Hint: grower@farm.com | password123"
            }
        }
    }

    fun handleSignUp() {
        if (signupEmail.isBlank() || signupPassword.isBlank() || signupConfirmPassword.isBlank()) {
            authErrorMessage = "All fields are required"
            return
        }
        if (signupPassword != signupConfirmPassword) {
            authErrorMessage = "Passwords do not match"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(signupEmail).matches()) {
            authErrorMessage = "Please enter a valid email address"
            return
        }
        viewModelScope.launch {
            val existing = repository.getUserByEmail(signupEmail.trim())
            if (existing != null) {
                authErrorMessage = "Account already exists with this email"
            } else {
                val newUser = UserEntity(
                    email = signupEmail.trim(),
                    passwordHash = signupPassword,
                    isOnboarded = false
                )
                repository.insertUser(newUser)
                authErrorMessage = ""
                currentUserEmail = newUser.email
                currentScreen = Screen.Onboarding
            }
        }
    }

    fun handleOnboardingSubmit() {
        if (onboardingName.trim().isBlank()) {
            onboardingError = "Please name your character"
            return
        }
        if (onboardingGender.isBlank()) {
            onboardingError = "Please select gender Boy or Girl"
            return
        }
        onboardingError = ""
        viewModelScope.launch {
            val updatedUser = UserEntity(
                email = currentUserEmail,
                passwordHash = signupPassword.ifBlank { "password123" }, // fallbacks
                isOnboarded = true,
                characterName = onboardingName.trim(),
                gender = onboardingGender
            )
            repository.insertUser(updatedUser)
            _userProfile.value = updatedUser
            startUserSession(currentUserEmail)
        }
    }

    fun handleLogout() {
        stopSession()
        loginEmail = ""
        loginPassword = ""
        signupEmail = ""
        signupPassword = ""
        signupConfirmPassword = ""
        currentScreen = Screen.Login
    }

    // --- Session Setup ---
    private fun startUserSession(email: String) {
        flowsJob?.cancel()
        flowsJob = viewModelScope.launch {
            // Observe User
            launch {
                _userProfile.value = repository.getUserByEmail(email)
            }
            // Observe Farm State
            launch {
                repository.getFarmState(email).collectLatest {
                    _farmState.value = it
                }
            }
            // Observe Today's Tasks
            launch {
                val todayStr = repository.getCurrentDateString()
                repository.getTasksForDate(email, todayStr).collectLatest {
                    _todayTasks.value = it
                }
            }

            // Perform daily reports, degradation, and mandatory generation
            launch {
                val report = repository.processDailyCheckIn(email)
                uiMessage = report
            }
        }
        currentScreen = Screen.Dashboard
    }

    private fun stopSession() {
        flowsJob?.cancel()
        flowsJob = null
        stopWorkoutTimer()
        currentUserEmail = ""
        _userProfile.value = null
        _farmState.value = null
        _todayTasks.value = emptyList()
    }

    // --- Game Task Completion Ticks ---
    fun updateTaskProgress(task: TaskEntity, newProgress: Float) {
        viewModelScope.launch {
            val maybeUpdFarm = repository.updateTaskProgress(task, newProgress)
            if (maybeUpdFarm != null && _farmState.value != null) {
                // If the level has changed, trigger a notification!
                if (maybeUpdFarm.level > _farmState.value!!.level) {
                    uiMessage = "CONGRATULATIONS! Your farm leveled up to Level ${maybeUpdFarm.level}! Health restored!"
                }
            }
        }
    }

    // Direct addition of water progress increments (e.g. +250ml or +500ml)
    fun incrementWater(task: TaskEntity, deltaml: Float) {
        val target = task.targetProgress
        val current = task.currentProgress
        val updated = (current + deltaml).coerceAtMost(target)
        updateTaskProgress(task, updated)
    }

    // --- Live Workout Timer Actions ---
    fun toggleWorkoutTimer(task: TaskEntity) {
        if (isWorkoutTimerRunning) {
            stopWorkoutTimer()
            // Save current session's elapsed minutes to the exercise task
            val minutesEarned = (workoutSecondsElapsed / 60)
            if (minutesEarned > 0) {
                val newProg = (task.currentProgress + minutesEarned).coerceAtMost(task.targetProgress)
                updateTaskProgress(task, newProg)
            }
            workoutSecondsElapsed = 0
        } else {
            isWorkoutTimerRunning = true
            timerJob = viewModelScope.launch {
                while (isWorkoutTimerRunning) {
                    delay(1000)
                    workoutSecondsElapsed++
                    // Increment and update every 60 seconds automatically
                    if (workoutSecondsElapsed >= 60) {
                        workoutSecondsElapsed = 0
                        val newProg = (task.currentProgress + 1f).coerceAtMost(task.targetProgress)
                        updateTaskProgress(task, newProg)
                    }
                }
            }
        }
    }

    private fun stopWorkoutTimer() {
        isWorkoutTimerRunning = false
        timerJob?.cancel()
        timerJob = null
    }

    // Fast exercise completion without running actual stopwatch for presentation purposes
    fun completeWorkoutInstantly(task: TaskEntity) {
        updateTaskProgress(task, task.targetProgress)
    }

    // --- Custom Habit Goals Handlers ---
    fun addCustomTask() {
        if (customTaskTitle.trim().isBlank()) return
        viewModelScope.launch {
            val dateStr = repository.getCurrentDateString()
            repository.insertTask(
                TaskEntity(
                    email = currentUserEmail,
                    title = customTaskTitle.trim(),
                    type = "CUSTOM",
                    targetProgress = 1f, // Standard simple checklist is binary (0 to 1)
                    currentProgress = 0f,
                    isCompleted = false,
                    dateString = dateStr
                )
            )
            customTaskTitle = ""
            showAddTaskDialog = false
        }
    }

    fun deleteCustomTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    // --- Penance committed for the dead ---
    fun handleRevivalWithPenance() {
        viewModelScope.launch {
            repository.resetFarmWithPenance(currentUserEmail)
            uiMessage = "Your farm is restored to life! Show unwavering discipline."
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopWorkoutTimer()
    }
}
