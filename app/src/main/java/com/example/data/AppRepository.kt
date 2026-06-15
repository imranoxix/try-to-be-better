package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AppRepository(private val appDao: AppDao) {

    suspend fun getUserByEmail(email: String): UserEntity? {
        return appDao.getUserByEmail(email)
    }

    suspend fun insertUser(user: UserEntity) {
        appDao.insertUser(user)
    }

    fun getFarmState(email: String): Flow<FarmStateEntity?> {
        return appDao.getFarmState(email)
    }

    fun getTasksForDate(email: String, date: String): Flow<List<TaskEntity>> {
        return appDao.getTasksForDate(email, date)
    }

    suspend fun insertTask(task: TaskEntity) {
        appDao.insertTask(task)
    }

    suspend fun deleteTask(taskId: Int) {
        appDao.deleteTaskById(taskId)
    }

    /**
     * Updates a task's current progress, handles XP rewards and level-up checks.
     * Prevents cheating by taking into account the prior completion status of the task.
     */
    suspend fun updateTaskProgress(task: TaskEntity, newProgress: Float): FarmStateEntity? {
        val target = task.targetProgress
        val wasCompleted = task.isCompleted
        val isNowCompleted = newProgress >= target

        val updatedTask = task.copy(
            currentProgress = newProgress.coerceAtMost(target),
            isCompleted = isNowCompleted
        )
        appDao.updateTask(updatedTask)

        // Adjust XP only when completion state changes
        if (wasCompleted != isNowCompleted) {
            val xpGain = when (task.type) {
                "WATER" -> 25
                "WORKOUT" -> 35
                else -> 20 // Custom task
            }

            val actualXpChange = if (isNowCompleted) xpGain else -xpGain
            return rewardXp(task.email, actualXpChange)
        }
        return null
    }

    /**
     * Core XP leveling calculation.
     * Formula: XP threshold = Level * 100.
     */
    private suspend fun rewardXp(email: String, xpDelta: Int): FarmStateEntity? {
        val farm = appDao.getFarmStateSync(email) ?: return null
        if (farm.isDead) return farm // Dead farm cannot earn XP

        var newXp = farm.xp + xpDelta
        if (newXp < 0) newXp = 0

        var newLevel = farm.level
        var newHealth = farm.health

        // Level Up Checking loop (supports multiple levels at once if huge XP is awarded)
        var xpRequired = newLevel * 100
        while (newXp >= xpRequired) {
            newXp -= xpRequired
            newLevel++
            // Restore health as reward for leveling up
            newHealth = (newHealth + 20).coerceAtMost(100)
            xpRequired = newLevel * 100
        }

        val updatedFarm = farm.copy(
            level = newLevel,
            xp = newXp,
            health = newHealth
        )
        appDao.insertFarmState(updatedFarm)
        return updatedFarm
    }

    /**
     * Executes when the user logs in or launches the app.
     * Computes the days since lastCheckDate, applies degradation formulas,
     * updates the checked timestamp, and creates today's mandatory tasks if missing.
     */
    suspend fun processDailyCheckIn(email: String): String {
        val todayStr = getCurrentDateString()
        var farm = appDao.getFarmStateSync(email)
        
        if (farm == null) {
            // Setup fresh Farm State for newly onboarded user
            farm = FarmStateEntity(
                email = email,
                level = 1,
                xp = 0,
                health = 100,
                lastCheckDate = todayStr,
                isDead = false
            )
            appDao.insertFarmState(farm)
            ensureMandatoryTasksCreated(email, todayStr)
            return "Welcome to your new farm! Ensure you finish your mandatory tasks daily."
        }

        if (farm.isDead) {
            ensureMandatoryTasksCreated(email, todayStr)
            return "Your farm has withered and died. Initiate a Restart to start over."
        }

        val lastDate = farm.lastCheckDate
        if (lastDate == todayStr) {
            // Already checked in today. Ensure today's tasks exist anyway
            ensureMandatoryTasksCreated(email, todayStr)
            return "Welcome back! Keep growing your farm."
        }

        // Calculate days passed
        val daysGap = getDaysDifference(lastDate, todayStr)
        if (daysGap <= 0) {
            ensureMandatoryTasksCreated(email, todayStr)
            return "Welcome back! Keep growing your farm."
        }

        var totalDeduction = 0
        val historyDetails = StringBuilder()

        // 1. Process the last checked day completion status as punishment parameters
        val lastDayTasks = appDao.getTasksForDateSync(email, lastDate)
        if (lastDayTasks.isNotEmpty()) {
            val waterTask = lastDayTasks.find { it.type == "WATER" }
            val workoutTask = lastDayTasks.find { it.type == "WORKOUT" }

            val waterFailed = waterTask == null || !waterTask.isCompleted
            val workoutFailed = workoutTask == null || !workoutTask.isCompleted

            if (waterFailed) {
                totalDeduction += 15
                historyDetails.append("• Missed Water target on $lastDate (-15 HP)\n")
            }
            if (workoutFailed) {
                totalDeduction += 15
                historyDetails.append("• Missed physical exercise on $lastDate (-15 HP)\n")
            }
        } else {
            // If there were no tasks that day, it counts as a completely inactive day
            totalDeduction += 25
            historyDetails.append("• Inactivity penalty on $lastDate (-25 HP)\n")
        }

        // 2. Clear remaining days of total inactivity (if gap > 1 day)
        if (daysGap > 1) {
            val missedDaysCount = daysGap - 1
            val inactivityPenalty = missedDaysCount * 25
            totalDeduction += inactivityPenalty
            historyDetails.append("• Missed $missedDaysCount day(s) of inactivity in between (-$inactivityPenalty HP)\n")
        }

        // Apply health penalty
        var updatedHealth = farm.health - totalDeduction
        var isDeadNow = false
        if (updatedHealth <= 0) {
            updatedHealth = 0
            isDeadNow = true
        }

        val updatedFarm = farm.copy(
            health = updatedHealth,
            isDead = isDeadNow,
            lastCheckDate = todayStr
        )
        appDao.insertFarmState(updatedFarm)

        ensureMandatoryTasksCreated(email, todayStr)

        return if (isDeadNow) {
            "Tragedy! Your farm withers and passes away due to lack of consistency. Current HP: 0."
        } else if (totalDeduction > 0) {
            "Daily report:\n$historyDetails\nYour farm survived, but lost $totalDeduction HP! Clean up your habits."
        } else {
            "Incredible! Perfect consistency yesterday! Farm remains healthy (Current HP: ${updatedFarm.health})."
        }
    }

    /**
     * Resets a dead farm back to life for players who commit to starting over with Penance.
     */
    suspend fun resetFarmWithPenance(email: String) {
        val todayStr = getCurrentDateString()
        val revivedFarm = FarmStateEntity(
            email = email,
            level = 1,
            xp = 0,
            health = 100,
            lastCheckDate = todayStr,
            isDead = false
        )
        appDao.insertFarmState(revivedFarm)
        
        // Remove old tasks for today to let fresh ones spawn
        val todayTasks = appDao.getTasksForDateSync(email, todayStr)
        for (t in todayTasks) {
            appDao.deleteTask(t)
        }
        ensureMandatoryTasksCreated(email, todayStr)
    }

    /**
     * Helper to verify if the mandatory tasks are created for the given date.
     * If they do not exist, they are programmatically inserted.
     */
    private suspend fun ensureMandatoryTasksCreated(email: String, dateStr: String) {
        val currentTasks = appDao.getTasksForDateSync(email, dateStr)
        
        val hasWater = currentTasks.any { it.type == "WATER" }
        if (!hasWater) {
            appDao.insertTask(
                TaskEntity(
                    email = email,
                    title = "Drink water (3.5L Target)",
                    type = "WATER",
                    targetProgress = 3500f, // 3500 ml
                    currentProgress = 0f,
                    isCompleted = false,
                    dateString = dateStr
                )
            )
        }

        val hasWorkout = currentTasks.any { it.type == "WORKOUT" }
        if (!hasWorkout) {
            appDao.insertTask(
                TaskEntity(
                    email = email,
                    title = "Workout exercise (20 min Target)",
                    type = "WORKOUT",
                    targetProgress = 20f, // 20 minutes
                    currentProgress = 0f,
                    isCompleted = false,
                    dateString = dateStr
                )
            )
        }
    }

    // Helper functions for dates
    fun getCurrentDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    fun getDaysDifference(date1: String, date2: String): Int {
        if (date1.isEmpty() || date2.isEmpty()) return 0
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        try {
            val d1 = formatter.parse(date1)
            val d2 = formatter.parse(date2)
            if (d1 != null && d2 != null) {
                // Calculate midnight differences for clean day tracking
                val cal1 = Calendar.getInstance().apply { time = d1; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                val cal2 = Calendar.getInstance().apply { time = d2; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                
                val diff = cal2.timeInMillis - cal1.timeInMillis
                return (diff / (1000 * 60 * 60 * 24)).toInt()
            }
        } catch (e: Exception) {
            Log.e("AppRepository", "Error parsing check dates: $date1, $date2", e)
        }
        return 0
    }
}
