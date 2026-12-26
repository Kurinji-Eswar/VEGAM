package com.vegam

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.vegam.data.CorridorLoader
import org.junit.Assert.*
import org.junit.Test
class CorridorLoaderTest {
    @Test fun bundledGraphKeepsRoadsSeparateAndBarrierSchoolIneligible() {
        val c=ApplicationProvider.getApplicationContext<Context>()
        val graph=CorridorLoader.load(c.assets.open("demo_corridor.geojson").bufferedReader().use { it.readText() })
        assertEquals(setOf("hw-1","svc-1"),graph.roads.map { it.id }.toSet())
        assertFalse(graph.hazards.single { it.id=="school-b" }.direct)
    }
    @Test fun missingOrMalformedGraphDisablesOnlyAdvisories() {
        for (raw in listOf(null,"broken","{\"type\":\"FeatureCollection\",\"features\":[{}]}")) {
            val graph=CorridorLoader.load(raw)
            assertTrue(graph.roads.isEmpty()); assertTrue(graph.hazards.isEmpty())
        }
    }
}
