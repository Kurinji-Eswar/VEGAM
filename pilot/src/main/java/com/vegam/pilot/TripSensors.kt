package com.vegam.pilot

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.vegam.core.*

/** Android-only adapter. It reports experimental candidates locally; it never sends a message. */
class TripSensorManager(context: Context, private val decision: (MotionDecision) -> Unit) : SensorEventListener {
    private val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val fusion=SensorFusionEngine(MotionSampleBuffer(250)); private val evaluator=CrashCandidateEvaluator()
    private val registered=mutableSetOf<Sensor>(); private var running=false
    private var preSpeed:Double?=null; private var postSpeed:Double?=null
    private fun kind(sensor:Sensor)=when(sensor.type){ Sensor.TYPE_ACCELEROMETER->SensorKind.ACCELEROMETER; Sensor.TYPE_GYROSCOPE->SensorKind.GYROSCOPE; Sensor.TYPE_LINEAR_ACCELERATION->SensorKind.LINEAR_ACCELERATION; else->SensorKind.ROTATION_VECTOR }
    fun start() { if(running)return; running=true; listOf(Sensor.TYPE_ACCELEROMETER,Sensor.TYPE_GYROSCOPE,Sensor.TYPE_LINEAR_ACCELERATION,Sensor.TYPE_ROTATION_VECTOR).mapNotNull(manager::getDefaultSensor).forEach { manager.registerListener(this,it,SensorManager.SENSOR_DELAY_GAME);registered+=it } }
    fun stop() { manager.unregisterListener(this); registered.clear(); running=false }
    fun updateGps(speed:Double?, elapsedNanos:Long) { preSpeed=postSpeed?:speed; postSpeed=speed; fusion.ingest(GpsMotion(elapsedNanos,speed,null,null)) }
    override fun onSensorChanged(event:SensorEvent) { if(!running)return; val v=event.values; fusion.ingest(MotionSample(event.timestamp,kind(event.sensor),v.getOrElse(0){0f},v.getOrElse(1){0f},v.getOrElse(2){0f},event.accuracy)); val available=registered.map(::kind).toSet()+SensorKind.GPS; val evidence=fusion.evidence(event.timestamp,false); decision(evaluator.evaluate(fusion.health(event.timestamp,available),evidence,preSpeed,postSpeed)) }
    override fun onAccuracyChanged(sensor:Sensor,accuracy:Int)=Unit
    fun health(nowNanos:Long)=fusion.health(nowNanos,registered.map(::kind).toSet()+SensorKind.GPS)
}
/** Names the collection roles for review and testing; fusion/evaluation remains core and Android-free. */
typealias ImpactEvidenceCollector = SensorFusionEngine
