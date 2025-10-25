package br.edu.utfpr.gpslocation.presentation

import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TrackingService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private var lastLocation: Location? = null
    private var totalDistance = 0.0

    companion object {
        private val _distanceFlow = MutableStateFlow(0.0)
        val distanceFlow = _distanceFlow.asStateFlow()
    }

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            lastLocation?.let {
                totalDistance += it.distanceTo(location)
                _distanceFlow.value = totalDistance
            }
            lastLocation = location
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        val request = LocationRequest.Builder(500L)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateIntervalMillis(500L)
            .setWaitForAccurateLocation(false)
            .build()

        fusedClient.requestLocationUpdates(request, callback, mainLooper)
    }

    override fun onDestroy() {
        fusedClient.removeLocationUpdates(callback)
        _distanceFlow.value = 0.0
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}