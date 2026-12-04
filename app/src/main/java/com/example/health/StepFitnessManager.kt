package com.example.health

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class StepSyncDiagnostic(
    val availability: HealthConnectAvailability,
    val healthPermissionGranted: Boolean,
    val activityRecognitionGranted: Boolean,
    val hasHardwareStepSensor: Boolean,
    val samsungHealthInstalled: Boolean
)

data class StepReadOutcome(
    val todaySteps: Long,
    val sourceLabel: String,
    val rawSensorTotal: Long? = null,
    val needsHealthPermission: Boolean = false,
    val needsActivityPermission: Boolean = false,
    val needsHealthConnectInstall: Boolean = false
)

object StepFitnessManager {
    const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"
    private const val SAMSUNG_HEALTH_PACKAGE = "com.sec.android.app.shealth"
    const val DEFAULT_DAILY_GOAL_STEPS = 8000L

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun startOfTodayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun requiredHealthPermissions(): Set<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setOf(HealthPermission.getReadPermission(StepsRecord::class))
        } else {
            emptySet()
        }
    }

    fun createHealthPermissionContract(): ActivityResultContract<Set<String>, Set<String>> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PermissionController.createRequestPermissionResultContract()
        } else {
            object : ActivityResultContract<Set<String>, Set<String>>() {
                override fun createIntent(context: Context, input: Set<String>): Intent = Intent()
                override fun parseResult(resultCode: Int, intent: Intent?): Set<String> = emptySet()
            }
        }
    }

    fun getHealthConnectAvailability(context: Context): HealthConnectAvailability {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return HealthConnectAvailability.UNAVAILABLE
        }
        return when (HealthConnectClient.getSdkStatus(context, HEALTH_CONNECT_PACKAGE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.UNAVAILABLE
        }
    }

    fun isActivityRecognitionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasHardwareStepSensor(context: Context): Boolean {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        return sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
    }

    fun isSamsungHealthInstalled(context: Context): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(SAMSUNG_HEALTH_PACKAGE, 0)
            true
        }.getOrDefault(false)
    }

    suspend fun inspectEnvironment(context: Context): StepSyncDiagnostic {
        val availability = getHealthConnectAvailability(context)
        val healthGranted = if (availability == HealthConnectAvailability.AVAILABLE &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            isHealthStepsPermissionGranted(context)
        } else {
            false
        }
        return StepSyncDiagnostic(
            availability = availability,
            healthPermissionGranted = healthGranted,
            activityRecognitionGranted = isActivityRecognitionGranted(context),
            hasHardwareStepSensor = hasHardwareStepSensor(context),
            samsungHealthInstalled = isSamsungHealthInstalled(context)
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun isHealthStepsPermissionGranted(context: Context): Boolean {
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredHealthPermissions())
        }.getOrDefault(false)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun readTodayStepsFromHealthConnect(
        context: Context,
        startMillis: Long,
        endMillis: Long
    ): Long? {
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.containsAll(requiredHealthPermissions())) {
                return null
            }
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(
                        Instant.ofEpochMilli(startMillis),
                        Instant.ofEpochMilli(endMillis)
                    )
                )
            )
            response[StepsRecord.COUNT_TOTAL] ?: 0L
        }.getOrNull()
    }

    private suspend fun readHardwareStepCounterTotal(context: Context): Long? {
        if (!isActivityRecognitionGranted(context)) return null
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return null
        val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return null

        return withTimeoutOrNull(1400L) {
            suspendCancellableCoroutine { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        val value = event?.values?.firstOrNull()?.toLong()
                        sensorManager.unregisterListener(this)
                        if (cont.isActive) cont.resume(value)
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                val registered = sensorManager.registerListener(
                    listener,
                    stepSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
                if (!registered && cont.isActive) {
                    cont.resume(null)
                }
                cont.invokeOnCancellation {
                    sensorManager.unregisterListener(listener)
                }
            }
        }
    }

    /**
     * Reads today's step count preferring Health Connect (which aggregates Samsung Health / Galaxy Fit
     * data without double-counting), and falls back to the device hardware step sensor if needed.
     */
    suspend fun readBestTodaySteps(
        context: Context,
        existingSensorBaselineDayKey: String,
        existingSensorDayStartTotal: Long,
        existingTodaySteps: Long
    ): StepReadOutcome {
        val now = System.currentTimeMillis()
        val todayKey = todayDateKey(now)
        val startMillis = startOfTodayMillis(now)
        val availability = getHealthConnectAvailability(context)
        val samsungInstalled = isSamsungHealthInstalled(context)

        if (availability == HealthConnectAvailability.AVAILABLE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val healthGranted = isHealthStepsPermissionGranted(context)
            if (healthGranted) {
                val hcSteps = readTodayStepsFromHealthConnect(context, startMillis, now)
                if (hcSteps != null) {
                    val sourceLabel = if (samsungInstalled) {
                        "Samsung Health / Health Connect"
                    } else {
                        "Health Connect"
                    }
                    // Also check hardware sensor if Health Connect currently reports 0 steps
                    if (hcSteps > 0L || !hasHardwareStepSensor(context)) {
                        return StepReadOutcome(
                            todaySteps = maxOf(hcSteps, if (todayKey == existingSensorBaselineDayKey) 0L else 0L),
                            sourceLabel = sourceLabel
                        )
                    } else {
                        val sensorTotal = readHardwareStepCounterTotal(context)
                        if (sensorTotal != null) {
                            val baseline = if (existingSensorBaselineDayKey == todayKey && existingSensorDayStartTotal in 0L..sensorTotal) {
                                existingSensorDayStartTotal
                            } else {
                                sensorTotal
                            }
                            val sensorToday = (sensorTotal - baseline).coerceAtLeast(0L)
                            return if (sensorToday > hcSteps) {
                                StepReadOutcome(
                                    todaySteps = sensorToday,
                                    sourceLabel = "Device Step Sensor",
                                    rawSensorTotal = sensorTotal
                                )
                            } else {
                                StepReadOutcome(
                                    todaySteps = hcSteps,
                                    sourceLabel = sourceLabel,
                                    rawSensorTotal = sensorTotal
                                )
                            }
                        }
                        return StepReadOutcome(todaySteps = hcSteps, sourceLabel = sourceLabel)
                    }
                }
            } else {
                // Try hardware step sensor while notifying that Health Connect needs permission
                val sensorTotal = readHardwareStepCounterTotal(context)
                if (sensorTotal != null) {
                    val baseline = if (existingSensorBaselineDayKey == todayKey && existingSensorDayStartTotal in 0L..sensorTotal) {
                        existingSensorDayStartTotal
                    } else {
                        sensorTotal
                    }
                    val sensorToday = (sensorTotal - baseline).coerceAtLeast(0L)
                    return StepReadOutcome(
                        todaySteps = maxOf(sensorToday, existingTodaySteps),
                        sourceLabel = "Device Step Sensor",
                        rawSensorTotal = sensorTotal,
                        needsHealthPermission = true
                    )
                }
                return StepReadOutcome(
                    todaySteps = existingTodaySteps,
                    sourceLabel = "Permission Required",
                    needsHealthPermission = true,
                    needsActivityPermission = hasHardwareStepSensor(context) && !isActivityRecognitionGranted(context)
                )
            }
        }

        // Health Connect unavailable or update required -> fallback to Device Step Sensor
        val sensorTotal = readHardwareStepCounterTotal(context)
        if (sensorTotal != null) {
            val baseline = if (existingSensorBaselineDayKey == todayKey && existingSensorDayStartTotal in 0L..sensorTotal) {
                existingSensorDayStartTotal
            } else {
                sensorTotal
            }
            val sensorToday = (sensorTotal - baseline).coerceAtLeast(0L)
            return StepReadOutcome(
                todaySteps = sensorToday,
                sourceLabel = "Device Step Sensor",
                rawSensorTotal = sensorTotal,
                needsHealthConnectInstall = availability == HealthConnectAvailability.UPDATE_REQUIRED
            )
        }

        return StepReadOutcome(
            todaySteps = existingTodaySteps,
            sourceLabel = when (availability) {
                HealthConnectAvailability.UPDATE_REQUIRED -> "Health Connect Update Required"
                HealthConnectAvailability.AVAILABLE -> "Connect Health Connect"
                HealthConnectAvailability.UNAVAILABLE -> "Sensor Permission Needed"
            },
            needsHealthPermission = availability == HealthConnectAvailability.AVAILABLE,
            needsActivityPermission = hasHardwareStepSensor(context) && !isActivityRecognitionGranted(context),
            needsHealthConnectInstall = availability == HealthConnectAvailability.UPDATE_REQUIRED
        )
    }

    fun openHealthConnectInstallOrSettings(context: Context) {
        val availability = getHealthConnectAvailability(context)
        if (availability == HealthConnectAvailability.UPDATE_REQUIRED) {
            val uriString =
                "market://details?id=$HEALTH_CONNECT_PACKAGE&url=healthconnect%3A%2F%2Fonboarding"
            val playIntent = Intent(Intent.ACTION_VIEW).apply {
                setPackage("com.android.vending")
                data = Uri.parse(uriString)
                putExtra("overlay", true)
                putExtra("callerId", context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val fallbackWeb = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$HEALTH_CONNECT_PACKAGE")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            runCatching { context.startActivity(playIntent) }
                .onFailure { runCatching { context.startActivity(fallbackWeb) } }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val settingsAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                "android.health.connect.action.MANAGE_HEALTH_PERMISSIONS"
            } else {
                "androidx.health.ACTION_HEALTH_CONNECT_SETTINGS"
            }
            val intent = Intent(settingsAction).apply {
                putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun computeFitnessScore(todaySteps: Long, dailyGoalSteps: Long = DEFAULT_DAILY_GOAL_STEPS): Int {
        if (dailyGoalSteps <= 0L) return 0
        return ((todaySteps * 100L) / dailyGoalSteps).toInt().coerceIn(0, 100)
    }
}
