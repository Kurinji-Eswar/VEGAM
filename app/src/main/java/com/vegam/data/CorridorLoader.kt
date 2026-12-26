package com.vegam.data

import com.vegam.core.*
import org.json.JSONObject

data class Corridor(val roads: List<RoadEdge>, val hazards: List<Hazard>, val lines: List<List<Pair<Double,Double>>>)
object CorridorLoader {
    /** Reject the entire advisory graph on malformed data; Rescue does not depend on this result. */
    fun load(raw: String?): Corridor = runCatching {
        require(raw != null)
        val root=JSONObject(raw); require(root.getString("type")=="FeatureCollection")
        val features=root.getJSONArray("features")
        val edges=mutableListOf<RoadEdge>(); val hazards=mutableListOf<Hazard>(); val lines=mutableListOf<List<Pair<Double,Double>>>()
        for (n in 0 until features.length()) {
            val feature=features.getJSONObject(n); val p=feature.getJSONObject("properties"); val g=feature.getJSONObject("geometry")
            if (g.getString("type")=="LineString") {
                val a=g.getJSONArray("coordinates")
                val points=(0 until a.length()).map { a.getJSONArray(it).let { xy ->
                    val lon=xy.getDouble(0); val lat=xy.getDouble(1)
                    require(lon.isFinite() && lat.isFinite() && lon in -180.0..180.0 && lat in -90.0..90.0)
                    lon to lat
                } }
                require(points.size>=2 && points.distinct().size>=2)
                lines+=points
                if (p.has("edge_id")) {
                    val length=if (p.has("length_m")) p.getDouble("length_m").also { require(it.isFinite() && it>0) } else null
                    edges+=RoadEdge(p.getString("edge_id"),points.map { GeoPoint(it.second,it.first) },length)
                }
            }
            if (p.has("hazard_id")) {
                val at=when { p.has("gate_at_m") -> p.getDouble("gate_at_m"); p.has("at_m") -> p.getDouble("at_m"); else -> null }
                require(at==null || at.isFinite() && at>=0)
                hazards+=Hazard(p.getString("hazard_id"),p.getString("access_edge"),at,
                    p.optBoolean("direct_access",p.getString("kind")!="school"))
            }
        }
        require(edges.isNotEmpty() && edges.map { it.id }.distinct().size==edges.size)
        require(hazards.all { h -> edges.any { it.id==h.edge } })
        Corridor(edges,hazards,lines)
    }.getOrElse { Corridor(emptyList(),emptyList(),emptyList()) }
}
