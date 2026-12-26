package com.vegam

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.compose.ui.unit.dp
import com.mappls.sdk.maps.MapView
import com.mappls.sdk.maps.Mappls
import com.mappls.sdk.maps.MapplsMap
import com.mappls.sdk.maps.OnMapReadyCallback
import com.mappls.sdk.maps.annotations.MarkerOptions
import com.mappls.sdk.maps.annotations.PolylineOptions
import com.mappls.sdk.maps.camera.CameraPosition
import com.mappls.sdk.maps.camera.CameraUpdateFactory
import com.mappls.sdk.maps.geometry.LatLng
import com.vegam.core.Fix
import com.vegam.data.DemoRepository

/** Connected-pilot-only GPS source. It requests location only after explicit trip start and stops on trip end. */
interface PilotLocationController { fun start(); fun stop(); fun destroy() }
fun createPilotLocationController(activity: Activity, onFix: (Fix, Double?) -> Unit): PilotLocationController {
    val manager = activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            if (!location.latitude.isFinite() || !location.longitude.isFinite() || !location.hasAccuracy() || location.accuracy <= 0f) return
            onFix(Fix(location.latitude, location.longitude, location.accuracy.toDouble(), location.time), if (location.hasSpeed()) location.speed.toDouble() else null)
        }
        override fun onProviderDisabled(provider: String) = Unit
    }
    fun granted() = ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return object : PilotLocationController {
        override fun start() {
            if (!granted()) { ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 6105); return }
            // Balanced, battery-aware foreground sampling. No background location permission is requested.
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2_000L, 5f, listener)
            manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let(listener::onLocationChanged)
        }
        override fun stop() { manager.removeUpdates(listener) }
        override fun destroy() = stop()
    }
}

/** Native Mappls MapView hosted by Compose; SDK/network failures are shown as state, not treated as Rescue failures. */
@Composable fun PilotMap(repo: DemoRepository) {
    val state by repo.state.collectAsState()
    var map by remember { mutableStateOf<MapplsMap?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val latestFix = state?.fix
    val center = latestFix ?: Fix(10.7905, 78.7047, 35.0, 0)
    Column {
        AndroidView(factory = { context ->
            try {
                Mappls.getInstance(context.applicationContext)
                MapView(context).also { view ->
                    view.onCreate(null)
                    view.getMapAsync(object : OnMapReadyCallback {
                        override fun onMapReady(ready: MapplsMap) {
                            map = ready
                            val position = LatLng(center.lat, center.lon)
                            ready.moveCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.Builder().target(position).zoom(14.0).build()))
                            ready.addMarker(MarkerOptions().position(position).title("Current location"))
                            val points = repo.geometry.firstOrNull()?.map { LatLng(it.second, it.first) }.orEmpty()
                            if (points.size > 1) ready.addPolyline(PolylineOptions().addAll(points).color(Color.rgb(0, 100, 96)).width(7f))
                            repo.geometry.getOrNull(0)?.getOrNull(10)?.let { ready.addMarker(MarkerOptions().position(LatLng(it.second, it.first)).title("Fixture hazard")) }
                        }
                        override fun onMapError(code: Int, message: String) { error = "Map provider unavailable ($code)." }
                    })
                }
            } catch (_: SecurityException) { error = "Map authentication unavailable."; android.view.View(context) }
              catch (_: Exception) { error = "Map provider unavailable."; android.view.View(context) }
        }, update = { view ->
            val active = map
            if (active != null && latestFix != null && state?.incident?.active != true) {
                active.easeCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.Builder().target(LatLng(latestFix.lat, latestFix.lon)).bearing(0.0).zoom(15.0).build()), 500)
            }
        }, modifier = Modifier.fillMaxWidth().height(220.dp))
        if (error != null) Text(error!!)
        Button(onClick = { map?.easeCamera(CameraUpdateFactory.newLatLngZoom(LatLng(center.lat, center.lon), 15.0), 400) }) { Text("Recenter map") }
    }
}
