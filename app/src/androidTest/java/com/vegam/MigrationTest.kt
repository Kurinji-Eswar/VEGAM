package com.vegam

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import com.vegam.data.DemoDatabase
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

/** Database migration/reopen evidence only. This does not kill an Android process. */
class MigrationTest {
    @get:Rule val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), DemoDatabase::class.java)
    @Test fun upgradePreservesAllExistingRows() {
        helper.createDatabase("migration-test", 1).apply {
            execSQL("INSERT INTO snapshot(id,json) VALUES(1,'original-payload')")
            execSQL("INSERT INTO journal VALUES('incident',1,'QUEUED',1000)")
            execSQL("INSERT INTO outbox VALUES('incident','meena','ALERT',1,'QUEUED_OFFLINE')")
            close()
        }
        helper.runMigrationsAndValidate("migration-test", 2, true, DemoDatabase.MIGRATION_1_2).use { db ->
            db.query("SELECT json, checkpointUtc FROM snapshot").use { c ->
                assertTrue(c.moveToFirst()); assertEquals("original-payload",c.getString(0)); assertEquals(0L,c.getLong(1))
            }
            for (table in listOf("journal", "outbox")) db.query("SELECT count(*) FROM $table").use { c ->
                c.moveToFirst(); assertEquals(1,c.getInt(0))
            }
        }
    }
    @Test fun v2ToV3AddsInfrastructureCacheWithoutTouchingSnapshot() {
        helper.createDatabase("migration-v3-test", 2).apply {
            execSQL("INSERT INTO snapshot(id,json,checkpointUtc) VALUES(1,'preserved',42)")
            close()
        }
        helper.runMigrationsAndValidate("migration-v3-test", 3, true, DemoDatabase.MIGRATION_2_3).use { db ->
            db.query("SELECT json, checkpointUtc FROM snapshot").use { c -> assertTrue(c.moveToFirst()); assertEquals("preserved", c.getString(0)); assertEquals(42L, c.getLong(1)) }
            db.query("SELECT count(*) FROM infrastructure_cache").use { c -> assertTrue(c.moveToFirst()); assertEquals(0, c.getInt(0)) }
        }
    }
}
