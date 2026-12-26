package com.vegam.data

import com.vegam.core.*

/** Explicit persistence gate: only data from an approved, licensed source is written to Room. */
class RoomInfrastructureRepository(private val dao: StoreDao, private val now: () -> Long = { System.currentTimeMillis() }) {
    suspend fun save(records: List<InfrastructureRecord>, persistenceAllowed: Boolean) {
        if (!persistenceAllowed) return
        dao.putInfrastructure(records.filter { it.coordinate.valid }.map {
            InfrastructureCache(it.id, it.source.name, it.category.name, it.coordinate.latitude, it.coordinate.longitude,
                it.roadSegmentId, it.accessDirection, it.distanceAlongRouteMeters, it.lastUpdatedUtc, it.confidence,
                it.verification.name, it.expiresUtc)
        })
        dao.expireInfrastructure(now())
    }
    suspend fun fresh(): List<InfrastructureRecord> = dao.freshInfrastructure(now()).map {
        InfrastructureRecord(it.id, InfrastructureCategory.valueOf(it.category), Coordinate(it.latitude, it.longitude),
            it.roadSegment, it.accessDirection, it.distanceAlongRoute, DataSource.valueOf(it.source), it.updatedUtc,
            it.confidence, VerificationStatus.valueOf(it.verification), it.expiresUtc)
    }
}
