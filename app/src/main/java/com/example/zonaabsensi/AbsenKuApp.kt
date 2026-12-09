package com.example.zonaabsensi

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.zonaabsensi.data.local.AppDatabase
import com.example.zonaabsensi.data.prefs.UserPreferences
import com.example.zonaabsensi.data.remote.NetworkModule
import com.example.zonaabsensi.data.repository.AbsensiRepository
import com.example.zonaabsensi.location.LocationHelper
import com.example.zonaabsensi.notification.AbsenMessagingService

class AbsenKuApp : Application() {
    lateinit var userPreferences: UserPreferences
        private set
    lateinit var absensiRepository: AbsensiRepository
        private set
    lateinit var locationHelper: LocationHelper
        private set

    override fun onCreate() {
        super.onCreate()
        userPreferences = UserPreferences(this)
        val db = AppDatabase.getInstance(this)
        absensiRepository = AbsensiRepository(
            dao = db.absensiDao(),
            izinDao = db.izinDao(),
            api = NetworkModule.createApi(),
            userPreferences = userPreferences
        )
        locationHelper = LocationHelper(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            AbsenMessagingService.CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.notification_channel_desc)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
