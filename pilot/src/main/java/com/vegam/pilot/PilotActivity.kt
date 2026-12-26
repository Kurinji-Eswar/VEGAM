package com.vegam.pilot

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import com.mappls.sdk.maps.*
import com.mappls.sdk.maps.camera.CameraPosition
import com.mappls.sdk.maps.camera.CameraUpdateFactory
import com.mappls.sdk.maps.geometry.LatLng
import com.vegam.core.MotionDecision

/** Connected-pilot-only runtime. It monitors only an explicit foreground trip and never sends externally. */
class PilotActivity : ComponentActivity() {
 private lateinit var locations: LocationManager; private lateinit var sensors: TripSensorManager
 private var listener: LocationListener?=null; private var mapView:MapView?=null; private var trip=false
 private val status=mutableStateOf("Map loading"); private val location=mutableStateOf<Location?>(null); private val candidate=mutableStateOf<MotionDecision?>(null)
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); locations=getSystemService(Context.LOCATION_SERVICE) as LocationManager; sensors=TripSensorManager(this){ candidate.value=it }; setContent { PilotScreen(status,location,candidate,::startTrip,::stopTrip){mapView=it} } }
 override fun onStart(){super.onStart();mapView?.onStart()}; override fun onResume(){super.onResume();mapView?.onResume()}; override fun onPause(){mapView?.onPause();super.onPause()}; override fun onStop(){mapView?.onStop();super.onStop()}
 override fun onLowMemory(){mapView?.onLowMemory();super.onLowMemory()}; override fun onDestroy(){stopTrip();mapView?.onDestroy();mapView=null;super.onDestroy()}
 override fun onRequestPermissionsResult(requestCode:Int, permissions:Array<String>, results:IntArray){super.onRequestPermissionsResult(requestCode,permissions,results);if(requestCode==6105){if(hasLocation()) startTrip() else status.value="Location permission denied. Monitoring reduced."}}
 private fun hasLocation()=ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED||ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
 private fun startTrip(){ if(trip)return; if(!hasLocation()){ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION),6105);return}; if(!locations.isProviderEnabled(LocationManager.GPS_PROVIDER)){status.value="GPS disabled. Monitoring reduced.";return}; listener=object:LocationListener{override fun onLocationChanged(next:Location){if(!trip)return;location.value=next;sensors.updateGps(if(next.hasSpeed())next.speed.toDouble()else null,SystemClock.elapsedRealtimeNanos());status.value="Following current location"};override fun onProviderDisabled(provider:String){status.value="GPS unavailable. Monitoring reduced."};override fun onProviderEnabled(provider:String){status.value="GPS recovered"}}; locations.requestLocationUpdates(LocationManager.GPS_PROVIDER,2_000,5f,listener!!); locations.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let{listener?.onLocationChanged(it)};sensors.start();trip=true;status.value="Trip active" }
 private fun stopTrip(){listener?.let(locations::removeUpdates);listener=null;sensors.stop();trip=false;status.value="Trip stopped; location and sensors stopped"}
}
@Composable private fun PilotScreen(status:MutableState<String>, fix:State<Location?>, candidate:State<MotionDecision?>, start:()->Unit, stop:()->Unit, mapCreated:(MapView)->Unit){var map by remember{mutableStateOf<MapplsMap?>(null)};var active by remember{mutableStateOf(false)};val f=fix.value;val freshness= f?.let{((System.currentTimeMillis()-it.time).coerceAtLeast(0)/1000)}
 var checkIn by remember{mutableStateOf(false)}; Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){if(candidate.value==MotionDecision.REQUEST_CHECK_IN)checkIn=true;Text("Demo · No help will be sent");Text("VEGAM connected pilot",style=MaterialTheme.typography.headlineSmall);Text(status.value)
 AndroidView(factory={ctx->try{Mappls.getInstance(ctx.applicationContext);if(Mappls.getApiKey().isNullOrBlank()){status.value="AUTH_FAILED";android.view.View(ctx)}else MapView(ctx).also{view->mapCreated(view);view.onCreate(null);/* Compose creates this after Activity.onStart/onResume. Forward current lifecycle now. */view.onStart();view.onResume();status.value="AUTHENTICATING";view.getMapAsync(object:OnMapReadyCallback{override fun onMapReady(ready:MapplsMap){map=ready;status.value="MAP_READY";ready.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(10.7905,78.7047),14.0))};override fun onMapError(code:Int,message:String){status.value=if(code==401||code==403) "Map authentication unavailable ($code)" else "Map unavailable ($code)"}})}}catch(_:SecurityException){status.value="AUTH_FAILED";android.view.View(ctx)}catch(e:Exception){status.value="RENDER_ERROR (${e.javaClass.simpleName})";android.util.Log.e("VEGAM_MAP", "MapView construction failed: ${e.javaClass.simpleName}");android.view.View(ctx)}},update={_->f?.let{map?.easeCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.Builder().target(LatLng(it.latitude,it.longitude)).bearing(if(it.hasBearing())it.bearing.toDouble()else 0.0).zoom(15.0).build()),500)}},modifier=Modifier.fillMaxWidth().weight(1f))
 Text(f?.let { "Accuracy about ${it.accuracy.toInt()} m · fix ${freshness}s old · ${if (it.hasSpeed()) "speed available" else "speed unknown"}" } ?: "Location unavailable");candidate.value?.let{Text("Experimental motion status: $it")};if(checkIn){Text("Possible crash. Are you safe?");Button(onClick={checkIn=false}){Text("I'm safe")};Button(onClick={checkIn=false}){Text("I need help — simulated only")}};Button(onClick={if(active){stop();active=false}else{start();active=true}},modifier=Modifier.fillMaxWidth().height(64.dp)){Text(if(active) "End trip" else "Start trip")};OutlinedButton(onClick={f?.let{map?.easeCamera(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude,it.longitude),15.0),400)}},modifier=Modifier.fillMaxWidth()){Text("Recenter")}}
}
