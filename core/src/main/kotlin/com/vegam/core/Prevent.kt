package com.vegam.core

data class Hazard(val id: String, val edge: String, val at: Double?, val direct: Boolean)
data class Approach(val edge: String, val position: Double, val direction: Int, val ambiguous: Boolean, val id: String)
data class Reason(val hazard: String, val approach: String, val code: String)
class Prevent(private val hazards: List<Hazard>) {
    val reasons = mutableListOf<Reason>()
    private val spoken = mutableSetOf<String>()
    fun clear() { reasons.clear(); spoken.clear() }
    fun evaluate(a: Approach, rescueActive: Boolean): String? {
        if (rescueActive) return null
        require(a.direction == 1 || a.direction == -1)
        var cue: String? = null
        for (h in hazards) {
            val distance = h.at?.let { (it - a.position) * a.direction }
            val code = when {
                a.ambiguous -> "AMBIGUOUS"
                !h.direct -> "BARRIER"
                a.edge != h.edge -> "OTHER_EDGE"
                distance == null -> "UNKNOWN_DISTANCE"
                distance <= 0 -> "PASSED"
                distance > 150 -> "DISTANT"
                else -> "CONNECTED_APPROACH"
            }
            val r = Reason(h.id, a.id, code)
            if (r !in reasons) { reasons += r; if (reasons.size > 100) reasons.removeAt(0) }
            if (code == "CONNECTED_APPROACH" && cue == null && spoken.add("${a.id}:${h.id}"))
                cue = if (h.id.startsWith("school")) "School crossing ahead. Slow down." else "Road conflict ahead. Take care."
        }
        while (spoken.size > 100) spoken.remove(spoken.first())
        return cue
    }
}

enum class Explanation { WAITING_NETWORK, DELIVERY_NOT_HELP, ACK_SEEN, INTERRUPTED, LOCATION_UNKNOWN, STATUS_ONLY }
/** Optional inference may only select an ID. Templates always remain the source of displayed text. */
object Explanations {
    fun allowed(i: Incident): Set<Explanation> = buildSet {
        add(Explanation.STATUS_ONLY)
        if (i.phase == Phase.QUEUED && i.jobs.all { it.acceptedAt == null }) add(Explanation.WAITING_NETWORK)
        if (i.jobs.any { it.status == Delivery.DELIVERED }) add(Explanation.DELIVERY_NOT_HELP)
        if (i.jobs.any { it.status == Delivery.ACKNOWLEDGED }) add(Explanation.ACK_SEEN)
        if (i.phase == Phase.INTERRUPTED) add(Explanation.INTERRUPTED)
        if (i.fix == null) add(Explanation.LOCATION_UNKNOWN)
    }
    fun select(i: Incident, requestedRevision: Int, rawId: String?): Explanation {
        val candidate = Explanation.entries.firstOrNull { it.name == rawId }
        return if (i.revision == requestedRevision && candidate in allowed(i)) candidate!! else default(i)
    }
    fun default(i: Incident) = allowed(i).firstOrNull { it != Explanation.STATUS_ONLY } ?: Explanation.STATUS_ONLY
    fun text(id: Explanation) = when (id) {
        Explanation.WAITING_NETWORK -> "Waiting for simulated network. No contact notified."
        Explanation.DELIVERY_NOT_HELP -> "The demo shows delivery. Delivery does not promise assistance."
        Explanation.ACK_SEEN -> "A contact saw the simulated alert. This does not promise assistance."
        Explanation.INTERRUPTED -> "The check-in was interrupted. Choose again; nothing was sent automatically."
        Explanation.LOCATION_UNKNOWN -> "Location is unavailable. No location was invented."
        Explanation.STATUS_ONLY -> "Review each recipient's status. This is a local simulation only."
    }
}
