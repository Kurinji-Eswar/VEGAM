package com.vegam

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vegam.core.Delivery
import com.vegam.core.Phase
import com.vegam.core.State
import com.vegam.data.Codec
import com.vegam.data.DemoDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the real Compose UI and Room path. Use a fresh demo install or explicitly reset demo data. */
@RunWith(AndroidJUnit4::class)
class MainPipelineDeviceTest {
    private val automation get() = InstrumentationRegistry.getInstrumentation().uiAutomation
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun find(node: AccessibilityNodeInfo?, label: String): AccessibilityNodeInfo? {
        if (node == null) return null
        if (node.text?.toString() == label || node.contentDescription?.toString() == label) return node
        for (n in 0 until node.childCount) find(node.getChild(n), label)?.let { return it }
        return null
    }

    private fun scroll(node: AccessibilityNodeInfo?, direction: Int): Boolean {
        if (node == null) return false
        if (node.isScrollable && node.performAction(direction)) return true
        for (n in 0 until node.childCount) if (scroll(node.getChild(n), direction)) return true
        return false
    }

    private fun tap(label: String) {
        val deadline = SystemClock.uptimeMillis() + 30_000
        var backward = false
        while (SystemClock.uptimeMillis() < deadline) {
            val root = automation.rootInActiveWindow
            var node = find(root, label)
            while (node != null) {
                if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                node = node.parent
            }
            val direction = if (backward) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
            if (!scroll(root, direction)) backward = !backward
            SystemClock.sleep(150)
        }
        throw AssertionError("Could not find or tap '$label' in the current VEGAM screen")
    }

    private fun state(): State = runBlocking {
        val db = DemoDatabase.open(context)
        try {
            Codec.decode(db.store().load()!!.json)
        } finally {
            db.close()
        }
    }

    private fun waitFor(description: String, condition: (State) -> Boolean): State {
        val deadline = SystemClock.uptimeMillis() + 12_000
        while (SystemClock.uptimeMillis() < deadline) {
            val result = runCatching { state() }.getOrNull()
            if (result != null && condition(result)) return result
            SystemClock.sleep(100)
        }
        throw AssertionError("Timed out waiting for $description; last state: ${runCatching { state() }.getOrNull()}")
    }

    private fun waitForText(label: String) {
        val deadline = SystemClock.uptimeMillis() + 5_000
        while (SystemClock.uptimeMillis() < deadline) {
            if (find(automation.rootInActiveWindow, label) != null) return
            SystemClock.sleep(100)
        }
        throw AssertionError("Expected visible text '$label'")
    }

    @Test fun offlineImpactToAcknowledgementAndCorrection() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor("repository startup") { it.contacts.isNotEmpty() }
            assertEquals("Run this test with fresh demo data", null, state().incident)
            tap("Explore the offline demo")
            tap("Review recipients")
            tap("Continue home")
            tap("Start trip")
            waitFor("trip start") { it.trip }
            tap("Demo scenario controls")
            tap("Moving impact")
            waitFor("crash check-in") { it.incident?.phase == Phase.CHECKING }
            tap("I need help")
            val queued = waitFor("two offline alert rows") { s ->
                s.incident?.jobs?.count { it.kind == "ALERT" && it.status == Delivery.QUEUED_OFFLINE } == 2
            }
            assertFalse(queued.online)
            assertEquals(2, queued.incident!!.jobs.map { it.recipient }.distinct().size)
            tap("Simulate reconnect")
            waitFor("both local deliveries") { s ->
                s.incident?.jobs?.count { it.kind == "ALERT" && it.status == Delivery.DELIVERED } == 2
            }
            tap("View as Meena")
            tap("Acknowledge alert")
            val seen = waitFor("one acknowledgement") { s ->
                s.incident?.jobs?.count { it.kind == "ALERT" && it.status == Delivery.ACKNOWLEDGED } == 1
            }
            assertEquals("demo-contact-1", seen.incident!!.jobs.single { it.status == Delivery.ACKNOWLEDGED }.recipient)
            tap("Back to rider")
            tap("Test unauthorised view")
            waitForText("You don’t have access")
            tap("Back to rider")
            tap("I’m safe — send correction")
            val corrected = waitFor("correction to original recipients") { s -> s.incident?.phase == Phase.CORRECTED }
            assertEquals(2, corrected.incident!!.jobs.count { it.kind == "CORRECTION" })
            assertEquals(2, corrected.incident!!.jobs.count { it.kind == "ALERT" })
            assertTrue(corrected.incident!!.jobs.any { it.status == Delivery.ACKNOWLEDGED })
            waitFor("local correction delivery") { s ->
                s.incident?.jobs?.count { it.kind == "CORRECTION" && it.status == Delivery.DELIVERED } == 2
            }
            tap("Close resolved incident")
            waitFor("incident close") { it.incident?.phase == Phase.CLOSED }
            tap("Home")
            tap("Start trip")
            tap("End trip")
            waitFor("trip end") { !it.trip }
            tap("Home")
            tap("Settings")
            tap("Haptics: on")
            waitFor("haptics preference") { !it.haptics }
            tap("Language: English → தமிழ் (draft)")
            waitFor("Tamil preference") { it.language == "ta" }
        }
    }
}
