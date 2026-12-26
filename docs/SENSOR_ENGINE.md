# Sensor engine (pass 6)

`core` now contains Android-free `MotionSampleBuffer`, `SensorFusionEngine`, `ImpactEvidenceCollector` naming alias, and `CrashCandidateEvaluator`. Samples have monotonic nanosecond timestamps, finite-value/reorder rejection, and a fixed 250-item buffer. Health is reduced when accelerometer or fresh GPS evidence is absent.

`:pilot` supplies `TripSensorManager`, registering accelerometer, gyroscope, linear acceleration, and rotation vector only during an explicit active trip and unregistering all listeners on stop/destroy. GPS speed is fed separately. Synthetic replay remains in the offline app and is not passed through this adapter.

The evaluator classifies experimental observations as continue, reduced monitoring, hard braking, phone-drop rejection, pothole rejection, or request-check-in. These conservative test values are **not validated crash thresholds**, cannot make medical or emergency decisions, and never trigger delivery. Only the pilot UI can display a local simulated check-in.

JVM tests cover bounded/reordered buffers, missing sensors/GPS, hard braking, phone-drop/pothole rejection, and stationary-impact check-in. The pass-6 pilot device session produced no GPS fixes; the repository contains no validated real-world sensor trace or detector results.
