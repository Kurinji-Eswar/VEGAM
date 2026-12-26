package com.vegam.core

import kotlin.math.*

data class GeoPoint(val lat: Double, val lon: Double)
data class RoadEdge(val id: String, val points: List<GeoPoint>, val length: Double? = null)
data class GeoSample(val point: GeoPoint, val heading: Double, val accuracy: Double, val elapsed: Long)
data class GeoMatch(val approach: Approach?, val reason: String)

/** Synthetic-corridor matcher. Ambiguity is withheld, never resolved by nearest-road guessing. */
class GeoMatcher(private val edges: List<RoadEdge>, private val session: String) {
    private data class Candidate(val edge: String, val position: Double, val direction: Int, val distance: Double)
    private var previous: Pair<GeoSample, Candidate>? = null
    private var lastTime = -1L
    private var generation = 0
    fun reset() { previous = null; lastTime = -1; generation++ }
    fun match(sample: GeoSample): GeoMatch {
        val p=sample.point
        if (!p.lat.isFinite() || !p.lon.isFinite() || p.lat !in -90.0..90.0 || p.lon !in -180.0..180.0 ||
            !sample.heading.isFinite() || sample.heading !in 0.0..360.0 || !sample.accuracy.isFinite() ||
            sample.accuracy <= 0 || sample.accuracy > 80 || sample.elapsed < 0 || sample.elapsed <= lastTime)
            return GeoMatch(null,"INVALID_SAMPLE")
        lastTime=sample.elapsed
        if (edges.isEmpty()) return GeoMatch(null,"MISSING_GRAPH")
        val candidates=edges.mapNotNull { project(it,sample) }.filter { it.distance <= max(8.0,sample.accuracy) }
        if (candidates.size > 1) return GeoMatch(null,"AMBIGUOUS")
        val c=candidates.singleOrNull() ?: return GeoMatch(null,"NO_MATCH")
        val prev=previous
        if (prev != null && sample.elapsed - prev.first.elapsed <= 30_000) {
            if (c.edge != prev.second.edge) return GeoMatch(null,"DISCONNECTED")
            val delta=c.position-prev.second.position
            val maxStep=60.0*(sample.elapsed-prev.first.elapsed)/1000 + sample.accuracy + prev.first.accuracy
            if (abs(delta)>maxStep || (c.direction==prev.second.direction && delta*c.direction < -max(10.0,sample.accuracy)))
                return GeoMatch(null,"DISCONTINUITY")
            if (c.direction != prev.second.direction) generation++
        } else generation++
        previous=sample to c
        return GeoMatch(Approach(c.edge,c.position,c.direction,false,"$session:$generation:${c.edge}:${c.direction}"),"MATCHED")
    }
    private fun project(edge: RoadEdge, s: GeoSample): Candidate? {
        if (edge.points.size<2) return null
        val scale=cos(Math.toRadians(s.point.lat))*111_320.0
        fun x(p: GeoPoint)=(p.lon-s.point.lon)*scale
        fun y(p: GeoPoint)=(p.lat-s.point.lat)*111_320.0
        var total=0.0; var best: Candidate?=null
        for ((a,b) in edge.points.zipWithNext()) {
            val dx=x(b)-x(a); val dy=y(b)-y(a); val len=hypot(dx,dy)
            if (len<=0 || !len.isFinite()) continue
            val t=(-(x(a)*dx+y(a)*dy)/(len*len)).coerceIn(0.0,1.0)
            val distance=hypot(x(a)+t*dx,y(a)+t*dy)
            val bearing=(Math.toDegrees(atan2(dx,dy))+360)%360
            fun diff(h: Double)=abs((s.heading-h+540)%360-180)
            val direction=if (diff(bearing)<=diff((bearing+180)%360)) 1 else -1
            if (min(diff(bearing),diff((bearing+180)%360))<=45 && (best==null || distance<best.distance))
                best=Candidate(edge.id,total+t*len,direction,distance)
            total+=len
        }
        return best?.let { it.copy(position=it.position*(edge.length?.takeIf { length -> length>0 } ?: total)/total) }
    }
}
