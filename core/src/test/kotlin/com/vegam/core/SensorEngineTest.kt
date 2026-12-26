package com.vegam.core
import org.junit.Assert.*
import org.junit.Test
class SensorEngineTest {
 private val full=setOf(SensorKind.ACCELEROMETER,SensorKind.GYROSCOPE,SensorKind.GPS)
 @Test fun boundedBufferRejectsReorderedSamples() { val b=MotionSampleBuffer(2); assertTrue(b.add(MotionSample(2,SensorKind.ACCELEROMETER,1f,0f,0f))); assertFalse(b.add(MotionSample(1,SensorKind.ACCELEROMETER,1f,0f,0f))); b.add(MotionSample(3,SensorKind.GYROSCOPE,1f,0f,0f)); b.add(MotionSample(4,SensorKind.GYROSCOPE,1f,0f,0f)); assertEquals(2,b.size) }
 @Test fun missingGpsOrAccelerometerIsReduced() { val f=SensorFusionEngine(); assertTrue(f.health(1,full).reduced); assertTrue(f.health(20_000_000_000, setOf(SensorKind.GPS)).reduced) }
 @Test fun phoneDropHardBrakingAndPotholeAreRejected() { val e=CrashCandidateEvaluator(); val h=SensorHealth(full,true); assertEquals(MotionDecision.PHONE_DROP_REJECTED,e.evaluate(h,ImpactEvidence(40.0,.2,null,false,false),null,null)); assertEquals(MotionDecision.HARD_BRAKING,e.evaluate(h,ImpactEvidence(5.0,.1,null,false,false),20.0,10.0)); assertEquals(MotionDecision.POTHOLE_REJECTED,e.evaluate(h,ImpactEvidence(10.0,.2,null,true,false),null,null)) }
 @Test fun stationaryImpactNeedsCheckInButMovingNoiseDoesNot() { val e=CrashCandidateEvaluator(); val h=SensorHealth(full,true); assertEquals(MotionDecision.REQUEST_CHECK_IN,e.evaluate(h,ImpactEvidence(25.0,0.1,null,false,true),null,null)); assertEquals(MotionDecision.CONTINUE,e.evaluate(h,ImpactEvidence(25.0,2.0,null,true,false),null,null)) }
}
