package com.motionsync.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import com.motionsync.app.R
import com.motionsync.app.data.settings.OverlaySettings
import com.motionsync.app.data.settings.SettingsRepository
import com.motionsync.app.domain.physics.BubblePhysicsConfig
import com.motionsync.app.domain.physics.BubblePhysicsEngine
import com.motionsync.app.domain.physics.HorizonState
import com.motionsync.app.domain.physics.HorizonPhysics
import com.motionsync.app.domain.sensors.SensorRepository
import com.motionsync.app.domain.sensors.VehicleAcceleration
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MotionOverlayService : Service() {
    @Inject lateinit var sensorRepository: SensorRepository
    @Inject lateinit var settingsRepository: SettingsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bubbleEngine = BubblePhysicsEngine()
    private val horizonPhysics = HorizonPhysics()
    private val renderState = MutableStateFlow(initialRenderState())
    private var visibility = 1f
    private var previousTimestamp = 0L
    private var startRequested = true
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var serviceOwners: ServiceViewOwners? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, notification())
        if (!OverlayController.hasOverlayPermission(this)) {
            stopSelf()
            return
        }
        attachOverlay()
        collectMotion()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startRequested = intent?.getBooleanExtra(OverlayController.EXTRA_START_VISIBLE, true) ?: true
        if (startRequested) {
            visibility = 1f
            renderState.value = renderState.value.copy(visibility = 1f)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        overlayView?.let { windowManager?.removeView(it) }
        serviceOwners?.destroy()
        serviceScope.cancel()
        overlayView = null
        serviceOwners = null
        super.onDestroy()
    }

    private fun attachOverlay() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val owners = ServiceViewOwners().also { it.create() }
        val composeView = ComposeView(this).apply {
            owners.attachTo(this)
            setContent {
                val state by renderState.collectAsState()
                MotionOverlayContent(state = state)
            }
        }

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        windowManager?.addView(composeView, params)
        owners.start()
        overlayView = composeView
        serviceOwners = owners
    }

    private fun collectMotion() {
        serviceScope.launch {
            sensorRepository.motionSamples()
                .combine(settingsRepository.settings) { sample, settings -> sample to settings }
                .collect { (sample, settings) ->
                val dt = if (previousTimestamp == 0L) {
                    0.016f
                } else {
                    ((sample.timestampNanos - previousTimestamp).coerceAtLeast(0L) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                }
                previousTimestamp = sample.timestampNanos
                val overlayEnabled = settings.enabled || startRequested
                val targetVisibility = if (overlayEnabled) 1f else 0f
                val fadeRate = if (targetVisibility > visibility) 18f else 0.45f
                visibility = if (targetVisibility >= 1f) {
                    1f
                } else {
                    visibility + (targetVisibility - visibility) * (dt * fadeRate).coerceIn(0f, 1f)
                }

                val bubbles = bubbleEngine.update(
                    acceleration = sample.vehicleAcceleration,
                    dtSeconds = dt,
                    config = BubblePhysicsConfig(
                        bubbleCount = settings.bubbleCount,
                        sensitivity = settings.motionSensitivity
                    )
                )
                val horizon = horizonPhysics.update(
                    acceleration = sample.vehicleAcceleration,
                    dtSeconds = dt,
                    sensitivity = settings.motionSensitivity
                )
                renderState.value = OverlayRenderState(
                    settings = settings,
                    bubbles = bubbles,
                    horizon = horizon,
                    visibility = visibility,
                    acceleration = sample.vehicleAcceleration,
                    moving = sample.isMoving
                )
            }
        }
    }

    private fun initialRenderState(): OverlayRenderState {
        val settings = OverlaySettings(enabled = true)
        return OverlayRenderState(
            settings = settings,
            bubbles = bubbleEngine.update(
                acceleration = VehicleAcceleration.Zero,
                dtSeconds = 0.016f,
                config = BubblePhysicsConfig(
                    bubbleCount = settings.bubbleCount,
                    sensitivity = settings.motionSensitivity
                )
            ),
            horizon = HorizonState(0f, 0f),
            visibility = 1f,
            acceleration = VehicleAcceleration.Zero,
            moving = false
        )
    }

    private fun notification(): Notification = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_motion)
        .setContentTitle(getString(R.string.notification_title))
        .setContentText(getString(R.string.notification_text))
        .setOngoing(true)
        .setSilent(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "motion_overlay"
        private const val NOTIFICATION_ID = 2410
    }
}
