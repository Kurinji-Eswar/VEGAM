package com.vegam.core

import kotlin.math.sqrt

enum class SensorKind { ACCELEROMETER, GYROSCOPE, LINEAR_ACCELERATION, ROTATION_VECTOR, GPS }
enum class MotionDecision { CONTINUE, REDUCED_MONITORING, HARD_BRAKING, PHONE_DROP_REJECTED, POTHOLE_REJECTED, REQUEST_CHECK_IN }
data class SensorHealth(val available: Set<SensorKind>, val gpsFresh: Boolean) {
    val reduced get() = SensorKind.ACCELEROMETER !in available || !gpsFresh
}
data class MotionSample(val elapsedNanos: Long, val kind: SensorKind, val x: Float, val y: Float, val z: Float, val accuracy: Int = 0)
data class GpsMotion(val elapsedNanos: Long, val speedMps: Double?, val bearing: Double?, val accuracyMeters: Double?)
data class ImpactEvidence(val peakLinearAcceleration: Double, val rotationMagnitude: Double, val speedDrop: Double?, val subsequentMovement: Boolean, val stationary: Boolean)

/** Fixed-size, monotonic sensor buffer. It rejects reordered/non-finite samples rather than repairing them. */
class MotionSampleBuffer(private val capacity: Int = 250) {
    private val values = ArrayDeque<MotionSample>()
    private var last = Long.MIN_VALUE
    fun add(sample: MotionSample): Boolean {
        if (sample.elapsedNanos <= last || listOf(sample.x,sample.y,sample.z).any { !it.isFinite() }) return false
        last=sample.elapsedNanos; values.addLast(sample); while(values.size>capacity) values.removeFirst(); return true
    }
    fun recent(afterNanos: Long) = values.filter { it.elapsedNanos >= afterNanos }
    fun clear() { values.clear(); last=Long.MIN_VALUE }
    val size get()=values.size
}
class SensorFusionEngine(private val buffer: MotionSampleBuffer = MotionSampleBuffer()) {
    private var lastSpeed: Double?=null
    private var lastGpsElapsed=Long.MIN_VALUE
    fun ingest(sample: MotionSample) = buffer.add(sample)
    fun ingest(gps: GpsMotion) { if (gps.elapsedNanos > lastGpsElapsed) { lastSpeed=gps.speedMps; lastGpsElapsed=gps.elapsedNanos } }
    fun health(nowNanos: Long, available: Set<SensorKind>) = SensorHealth(available, lastGpsElapsed != Long.MIN_VALUE && nowNanos-lastGpsElapsed <= 15_000_000_000L)
    fun evidence(nowNanos: Long, stationary: Boolean): ImpactEvidence {
        val recent=buffer.recent(nowNanos-3_000_000_000L)
        val linear=recent.filter { it.kind==SensorKind.LINEAR_ACCELERATION || it.kind==SensorKind.ACCELEROMETER }.maxOfOrNull { sqrt((it.x*it.x+it.y*it.y+it.z*it.z).toDouble()) } ?: 0.0
        val rotation=recent.filter { it.kind==SensorKind.GYROSCOPE }.maxOfOrNull { sqrt((it.x*it.x+it.y*it.y+it.z*it.z).toDouble()) } ?: 0.0
        val moving=recent.any { it.kind==SensorKind.LINEAR_ACCELERATION && sqrt((it.x*it.x+it.y*it.y+it.z*it.z).toDouble()) > 1.2 }
        return ImpactEvidence(linear,rotation,lastSpeed?.let { null },moving,stationary)
    }
}
/** Experimental orchestration only: thresholds are deliberately conservative and are not crash-validation claims. */
class CrashCandidateEvaluator {
    fun evaluate(health: SensorHealth, evidence: ImpactEvidence, preSpeedMps: Double?, postSpeedMps: Double?): MotionDecision {
        if (health.reduced) return MotionDecision.REDUCED_MONITORING
        val drop=if(preSpeedMps != null && postSpeedMps != null) preSpeedMps-postSpeedMps else null
        if (evidence.peakLinearAcceleration > 35 && evidence.rotationMagnitude < 1.0 && drop == null) return MotionDecision.PHONE_DROP_REJECTED
        if (evidence.peakLinearAcceleration in 8.0..18.0 && evidence.rotationMagnitude < 0.8 && evidence.subsequentMovement) return MotionDecision.POTHOLE_REJECTED
        if ((drop ?: 0.0) > 8.0 && evidence.peakLinearAcceleration < 12.0) return MotionDecision.HARD_BRAKING
        val impact=evidence.peakLinearAcceleration > 20.0 && (evidence.rotationMagnitude > 1.5 || evidence.stationary)
        return if(impact && (!evidence.subsequentMovement || evidence.stationary)) MotionDecision.REQUEST_CHECK_IN else MotionDecision.CONTINUE
    }
}
