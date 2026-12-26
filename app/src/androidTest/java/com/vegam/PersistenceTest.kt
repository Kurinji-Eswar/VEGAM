package com.vegam

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vegam.core.*
import com.vegam.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    @Test fun restoreAndDeleteSurviveDatabaseReopen() = runBlocking {
        val name="persistence-test.db"
        context.deleteDatabase(name)
        fun open() = Room.databaseBuilder(context,DemoDatabase::class.java,name).build()
        val rescue=Rescue { "persisted-id" }
        var s=State(contacts=listOf(Contact("demo-contact-1","Meena",true)))
        s=rescue.reduce(s,Command.Start,1000,1000)
        s=rescue.reduce(s,Command.Sample(true,true,false,true),1000,1000)
        var db=open(); db.store().save(s); db.close()
        db=open()
        val restored=Codec.decode(db.store().load()!!.json)
        assertEquals(s,restored)
        val interrupted=rescue.reduce(restored,Command.Restore,100_000,100)
        assertEquals("persisted-id",interrupted.incident!!.id)
        assertEquals(Phase.INTERRUPTED,interrupted.incident!!.phase)
        assertTrue(interrupted.incident!!.jobs.isEmpty())
        db.store().reset(); db.close()
        db=open(); assertNull(db.store().load())
        db.openHelper.readableDatabase.query("SELECT count(*) FROM journal").use { it.moveToFirst(); assertEquals(0,it.getInt(0)) }
        db.openHelper.readableDatabase.query("SELECT count(*) FROM outbox").use { it.moveToFirst(); assertEquals(0,it.getInt(0)) }
        db.close(); context.deleteDatabase(name)
        Unit
    }
    @Test fun transactionalJobsAreUnique() = runBlocking {
        val db=Room.inMemoryDatabaseBuilder(context,DemoDatabase::class.java).build()
        val s=Rescue { "i" }.reduce(State(contacts=listOf(Contact("m","Meena",true))),Command.Manual,1000,1000)
        repeat(2) { db.store().save(s) }
        db.openHelper.readableDatabase.query("SELECT count(*) FROM outbox").use { it.moveToFirst(); assertEquals(1,it.getInt(0)) }
        assertEquals(s,Codec.decode(db.store().load()!!.json)); db.close()
    }
    @Test fun packagedManifestHasNoExternalCommunicationPermissions() {
        @Suppress("DEPRECATION")
        val permissions=context.packageManager.getPackageInfo(context.packageName,android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertTrue(permissions.none { it in setOf("android.permission.INTERNET","android.permission.CALL_PHONE","android.permission.SEND_SMS") })
        assertEquals(0, context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP)
    }
}
