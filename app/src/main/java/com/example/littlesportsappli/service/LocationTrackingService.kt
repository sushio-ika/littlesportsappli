package com.example.littlesportsappli.service

import android.app.*
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.littlesportsappli.R
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit

class LocationTrackingService : Service() {

    // ViewModelやUIからアクセスするためのデータ
    companion object {
        val isRunning = MutableStateFlow(false)
        val distance = MutableStateFlow(0f)
        val timeSeconds = MutableStateFlow(0)
        val walkingRoute = MutableStateFlow<List<LatLng>>(emptyList())
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var timerJob: Job? = null
    private var lastLocation: LatLng? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // 位置情報の取得設定
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    val newLatLng = LatLng(location.latitude, location.longitude)
                    updateTrackingData(newLatLng)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 通知を表示してフォアグラウンドサービスを開始
        startForeground(1, createNotification("トレーニング計測を開始しました"))

        startTracking()
        return START_STICKY
    }

    private fun startTracking() {
        if (isRunning.value) return
        isRunning.value = true

        // 1. タイマー開始
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000)
                timeSeconds.value += 1
                // 通知の表示を更新（オプション）
                updateNotification("経過時間: ${formatTime(timeSeconds.value)} / 距離: ${distance.value.toInt()}m")
            }
        }

        // 2. 位置情報リクエスト開始
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(3000)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (unlikely: SecurityException) {
            isRunning.value = false
        }
    }

    private fun updateTrackingData(newLatLng: LatLng) {
        // ルートの更新
        val currentList = walkingRoute.value.toMutableList()
        currentList.add(newLatLng)
        walkingRoute.value = currentList

        // 距離の計算
        lastLocation?.let { last ->
            val results = FloatArray(1)
            Location.distanceBetween(
                last.latitude, last.longitude,
                newLatLng.latitude, newLatLng.longitude,
                results
            )
            // GPSの微細な揺れを無視 (2m以上移動した場合のみ加算)
            if (results[0] > 2.0f) {
                distance.value += results[0]
            }
        }
        lastLocation = newLatLng
    }

    private fun createNotification(content: String): Notification {
        val channelId = "training_channel"
        val channel = NotificationChannel(channelId, "トレーニング計測", NotificationManager.IMPORTANCE_LOW)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("運動計測中")
            .setContentText(content)
            .setSmallIcon(R.drawable.ci__house_01) // 存在するアイコンリソースを指定してください
            .setOngoing(true)
            .setSilent(true) // 計測中の更新通知で音が鳴らないようにする
            .build()
    }

    private fun updateNotification(content: String) {
        val notification = createNotification(content)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, notification)
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        isRunning.value = false
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}