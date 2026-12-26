package com.vegam.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vegam.core.*
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "snapshot")
data class Snapshot(@PrimaryKey val id: Int = 1, val json: String, @ColumnInfo(defaultValue = "0") val checkpointUtc: Long = 0)
@Entity(tableName = "journal", primaryKeys = ["incidentId", "sequence"])
data class Journal(val incidentId: String, val sequence: Int, val kind: String, val at: Long)
@Entity(tableName = "outbox", primaryKeys = ["incidentId", "recipient", "kind", "version"])
data class Outbox(val incidentId: String, val recipient: String, val kind: String, val version: Int, val status: String)
/** Cache metadata only. Provider payload persistence is opt-in at the repository boundary. */
@Entity(tableName = "infrastructure_cache", primaryKeys = ["id", "source"])
data class InfrastructureCache(val id: String, val source: String, val category: String, val latitude: Double, val longitude: Double,
    val roadSegment: String?, val accessDirection: Int?, val distanceAlongRoute: Double?, val updatedUtc: Long,
    val confidence: Double, val verification: String, val expiresUtc: Long?)
@Dao
interface StoreDao {
    @Query("SELECT * FROM snapshot WHERE id = 1") suspend fun load(): Snapshot?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun snapshot(s: Snapshot)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun events(rows: List<Journal>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun jobs(rows: List<Outbox>)
    @Query("DELETE FROM snapshot") suspend fun clearSnapshot()
    @Query("DELETE FROM journal") suspend fun clearEvents()
    @Query("DELETE FROM outbox") suspend fun clearJobs()
    @Query("SELECT * FROM infrastructure_cache WHERE expiresUtc IS NULL OR expiresUtc >= :nowUtc") suspend fun freshInfrastructure(nowUtc: Long): List<InfrastructureCache>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putInfrastructure(rows: List<InfrastructureCache>)
    @Query("DELETE FROM infrastructure_cache") suspend fun clearInfrastructure()
    @Query("DELETE FROM infrastructure_cache WHERE expiresUtc IS NOT NULL AND expiresUtc < :nowUtc") suspend fun expireInfrastructure(nowUtc: Long)
    @Transaction suspend fun save(s: State) {
        snapshot(Snapshot(json = Codec.encode(s), checkpointUtc = s.lastUtc))
        s.incident?.let { i ->
            events(i.events.map { Journal(i.id, it.sequence, it.kind, it.at) })
            jobs(i.jobs.map { Outbox(i.id, it.recipient, it.kind, it.version, it.status.name) })
        }
    }
    @Transaction suspend fun reset() { clearInfrastructure(); clearJobs(); clearEvents(); clearSnapshot() }
}
@Database(entities = [Snapshot::class, Journal::class, Outbox::class, InfrastructureCache::class], version = 3, exportSchema = true)
abstract class DemoDatabase : RoomDatabase() {
    abstract fun store(): StoreDao
    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE snapshot ADD COLUMN checkpointUtc INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS infrastructure_cache (id TEXT NOT NULL, source TEXT NOT NULL, category TEXT NOT NULL, latitude REAL NOT NULL, longitude REAL NOT NULL, roadSegment TEXT, accessDirection INTEGER, distanceAlongRoute REAL, updatedUtc INTEGER NOT NULL, confidence REAL NOT NULL, verification TEXT NOT NULL, expiresUtc INTEGER, PRIMARY KEY(id, source))")
            }
        }
        fun open(context: Context) = Room.databaseBuilder(context, DemoDatabase::class.java, "vegam-demo.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    }
}

/** Explicit versioned JSON; no arbitrary class deserialization. All state is committed before publication. */
object Codec {
    private fun fix(f: Fix?) = f?.let { JSONObject().put("lat", it.lat).put("lon", it.lon)
        .put("accuracy", it.accuracy).put("captured", it.capturedUtc) }
    private fun readFix(j: JSONObject?) = j?.let { Fix(it.getDouble("lat"), it.getDouble("lon"), it.getDouble("accuracy"), it.getLong("captured")) }
    private fun <T> array(items: List<T>, encode: (T) -> JSONObject) = JSONArray().apply { items.forEach { put(encode(it)) } }
    private fun <T> list(a: JSONArray, decode: (JSONObject) -> T) = (0 until a.length()).map { decode(a.getJSONObject(it)) }
    fun encode(s: State): String = JSONObject().apply {
        put("schema", 2); put("lastUtc", s.lastUtc); put("quarantined", s.clockQuarantined)
        put("language", s.language); put("haptics", s.haptics)
        put("recap", array(s.recap.takeLast(100)) { JSONObject().put("hazard", it.hazard).put("approach", it.approach).put("code", it.code) }); put("trip", s.trip); put("speed", s.speed); put("fix", fix(s.fix))
        put("contacts", array(s.contacts) { JSONObject().put("id", it.id).put("name", it.name).put("eligible", it.eligible) })
        s.incident?.let { i -> put("incident", JSONObject().apply {
            put("id", i.id); put("phase", i.phase.name); put("trigger", i.trigger); put("at", i.at); put("fix", fix(i.fix))
            put("recipients", JSONArray(i.recipients)); put("generation", i.generation); put("deadline", i.deadline)
            put("expiry", i.expiry); put("revision", i.revision)
            put("jobs", array(i.jobs) { JSONObject().put("recipient", it.recipient).put("kind", it.kind).put("version", it.version)
                .put("status", it.status.name).put("accepted", it.acceptedAt) })
            put("events", array(i.events) { JSONObject().put("sequence", it.sequence).put("kind", it.kind).put("at", it.at) })
        }) }
    }.toString()
    fun decode(raw: String): State {
        val j = JSONObject(raw); require(j.getInt("schema") in 1..2)
        val i = j.optJSONObject("incident")?.let { a -> Incident(a.getString("id"), Phase.valueOf(a.getString("phase")),
            a.getString("trigger"), a.getLong("at"), readFix(a.optJSONObject("fix")),
            a.getJSONArray("recipients").let { r -> (0 until r.length()).map { r.getString(it) } },
            a.getInt("generation"), a.getLong("deadline"), a.getLong("expiry"), a.getInt("revision"),
            list(a.getJSONArray("jobs")) { Job(it.getString("recipient"), it.getString("kind"), it.getInt("version"),
                Delivery.valueOf(it.getString("status")), if (it.has("accepted")) it.getLong("accepted") else null) },
            list(a.getJSONArray("events")) { Event(it.getInt("sequence"), it.getString("kind"), it.getLong("at")) }) }
        return State(lastUtc = j.optLong("lastUtc", 0), clockQuarantined = j.optBoolean("quarantined", false),
            language = if (j.optString("language") == "ta") "ta" else "en", haptics = j.optBoolean("haptics", true),
            recap = j.optJSONArray("recap")?.let { list(it) { r -> Reason(r.getString("hazard"), r.getString("approach"), r.getString("code")) }.takeLast(100) } ?: emptyList(), trip = j.getBoolean("trip"), speed = if (j.has("speed")) j.getDouble("speed") else null,
            fix = readFix(j.optJSONObject("fix")), incident = i,
            contacts = list(j.getJSONArray("contacts")) { Contact(it.getString("id"), it.getString("name"), it.getBoolean("eligible")) })
    }
}
