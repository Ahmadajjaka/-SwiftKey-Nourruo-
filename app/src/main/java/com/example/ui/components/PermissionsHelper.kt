package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Immutable
data class PermissionStatusSnapshot(
    val hasNotifications: Boolean,
    val hasLocation: Boolean,
    val ignoringBattery: Boolean,
    val hasExactAlarm: Boolean,
    val hasFullScreenIntent: Boolean
) {
    val allCriticalGranted: Boolean
        get() = hasNotifications && ignoringBattery && hasExactAlarm && hasFullScreenIntent

    val allGranted: Boolean
        get() = allCriticalGranted && hasLocation
}

fun readPermissionStatusSnapshot(context: Context): PermissionStatusSnapshot {
    val hasNotifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    val hasLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val ignoringBattery = runCatching {
        (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .isIgnoringBatteryOptimizations(context.packageName)
    }.getOrDefault(false)

    val hasExactAlarm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
                .canScheduleExactAlarms()
        }.getOrDefault(true)
    } else {
        true
    }

    val hasFullScreenIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        runCatching {
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .canUseFullScreenIntent()
        }.getOrDefault(true)
    } else {
        true
    }

    return PermissionStatusSnapshot(
        hasNotifications = hasNotifications,
        hasLocation = hasLocation,
        ignoringBattery = ignoringBattery,
        hasExactAlarm = hasExactAlarm,
        hasFullScreenIntent = hasFullScreenIntent
    )
}

private enum class SeqPermissionStep {
    NONE,
    NOTIFICATIONS,
    LOCATION,
    BATTERY,
    EXACT_ALARM,
    FULL_SCREEN
}

class SequentialPermissionsController(
    val status: PermissionStatusSnapshot,
    val requestAllMissing: () -> Unit,
    val requestNotifications: () -> Unit,
    val requestLocation: () -> Unit,
    val requestBatteryExemption: () -> Unit,
    val requestExactAlarm: () -> Unit,
    val requestFullScreenIntent: () -> Unit
)

@Composable
fun rememberSequentialPermissionsController(
    onLocationGranted: () -> Unit = {},
    onStepNotice: (String?) -> Unit = {},
    onSequenceComplete: (PermissionStatusSnapshot) -> Unit = {}
): SequentialPermissionsController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshTick by remember { mutableIntStateOf(0) }
    var runningSequence by remember { mutableStateOf(false) }
    var currentStep by remember { mutableStateOf(SeqPermissionStep.NONE) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val status = remember(refreshTick) { readPermissionStatusSnapshot(context) }

    val advanceRef = remember { arrayOf<(SeqPermissionStep?) -> Unit>({}) }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshTick++
        if (runningSequence) {
            advanceRef[0](currentStep)
        } else {
            currentStep = SeqPermissionStep.NONE
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        refreshTick++
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            onLocationGranted()
            onStepNotice(null)
        } else {
            onStepNotice("تم ضبط مواقيت الصلاة على دمشق افتراضياً، ويمكنك اختيار أي محافظة أو تفعيل GPS من الإعدادات.")
        }
        if (runningSequence) {
            advanceRef[0](SeqPermissionStep.LOCATION)
        } else {
            currentStep = SeqPermissionStep.NONE
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTick++
        if (!granted) {
            onStepNotice("يرجى السماح بالإشعارات لتصلك تنبيهات الأذان والأذكار في وقتها.")
        } else {
            onStepNotice(null)
        }
        if (runningSequence) {
            advanceRef[0](SeqPermissionStep.NOTIFICATIONS)
        } else {
            currentStep = SeqPermissionStep.NONE
        }
    }

    @SuppressLint("BatteryLife")
    fun buildBatteryIntent(): Intent {
        val directIntent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        val canHandleDirect = directIntent.resolveActivity(context.packageManager) != null
        return if (canHandleDirect) {
            directIntent
        } else {
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        }
    }

    fun launchBatteryExemption(sequential: Boolean) {
        currentStep = SeqPermissionStep.BATTERY
        val launched = runCatching {
            settingsLauncher.launch(buildBatteryIntent())
            true
        }.getOrElse {
            runCatching {
                settingsLauncher.launch(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                true
            }.getOrDefault(false)
        }
        if (!launched) {
            if (sequential) advanceRef[0](SeqPermissionStep.BATTERY)
            else currentStep = SeqPermissionStep.NONE
        }
    }

    fun launchExactAlarm(sequential: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (sequential) advanceRef[0](SeqPermissionStep.EXACT_ALARM)
            return
        }
        currentStep = SeqPermissionStep.EXACT_ALARM
        val launched = runCatching {
            settingsLauncher.launch(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            )
            true
        }.getOrDefault(false)
        if (!launched) {
            if (sequential) advanceRef[0](SeqPermissionStep.EXACT_ALARM)
            else currentStep = SeqPermissionStep.NONE
        }
    }

    fun launchFullScreenIntent(sequential: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (sequential) advanceRef[0](SeqPermissionStep.FULL_SCREEN)
            return
        }
        currentStep = SeqPermissionStep.FULL_SCREEN
        val launched = runCatching {
            settingsLauncher.launch(
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            )
            true
        }.getOrDefault(false)
        if (!launched) {
            if (sequential) advanceRef[0](SeqPermissionStep.FULL_SCREEN)
            else currentStep = SeqPermissionStep.NONE
        }
    }

    advanceRef[0] = { completedStep ->
        val latest = readPermissionStatusSnapshot(context)
        val orderedSteps = listOf(
            SeqPermissionStep.NOTIFICATIONS,
            SeqPermissionStep.LOCATION,
            SeqPermissionStep.BATTERY,
            SeqPermissionStep.EXACT_ALARM,
            SeqPermissionStep.FULL_SCREEN
        )
        val startIndex = if (completedStep == null) 0 else orderedSteps.indexOf(completedStep) + 1
        var nextStep: SeqPermissionStep? = null
        for (idx in startIndex until orderedSteps.size) {
            val candidate = orderedSteps[idx]
            val needed = when (candidate) {
                SeqPermissionStep.NOTIFICATIONS ->
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !latest.hasNotifications
                SeqPermissionStep.LOCATION -> !latest.hasLocation
                SeqPermissionStep.BATTERY -> !latest.ignoringBattery
                SeqPermissionStep.EXACT_ALARM ->
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !latest.hasExactAlarm
                SeqPermissionStep.FULL_SCREEN ->
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && !latest.hasFullScreenIntent
                SeqPermissionStep.NONE -> false
            }
            if (needed) {
                nextStep = candidate
                break
            }
        }

        when (nextStep) {
            SeqPermissionStep.NOTIFICATIONS -> {
                currentStep = SeqPermissionStep.NOTIFICATIONS
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            SeqPermissionStep.LOCATION -> {
                currentStep = SeqPermissionStep.LOCATION
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
            SeqPermissionStep.BATTERY -> launchBatteryExemption(sequential = true)
            SeqPermissionStep.EXACT_ALARM -> launchExactAlarm(sequential = true)
            SeqPermissionStep.FULL_SCREEN -> launchFullScreenIntent(sequential = true)
            SeqPermissionStep.NONE, null -> {
                runningSequence = false
                currentStep = SeqPermissionStep.NONE
                refreshTick++
                onSequenceComplete(latest)
            }
        }
    }

    return remember(status) {
        SequentialPermissionsController(
            status = status,
            requestAllMissing = {
                runningSequence = true
                advanceRef[0](null)
            },
            requestNotifications = {
                runningSequence = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    currentStep = SeqPermissionStep.NOTIFICATIONS
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            requestLocation = {
                runningSequence = false
                currentStep = SeqPermissionStep.LOCATION
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            },
            requestBatteryExemption = {
                runningSequence = false
                launchBatteryExemption(sequential = false)
            },
            requestExactAlarm = {
                runningSequence = false
                launchExactAlarm(sequential = false)
            },
            requestFullScreenIntent = {
                runningSequence = false
                launchFullScreenIntent(sequential = false)
            }
        )
    }
}
