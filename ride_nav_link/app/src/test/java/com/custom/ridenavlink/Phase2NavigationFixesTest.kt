package com.custom.ridenavlink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class Phase2NavigationFixesTest {

    @Test
    fun clusterEquivalentGroupMatchesNs160Photos() {
        val right45 = listOf(
            BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            BajajProtocol.ARROW_FORK_RIGHT_SOLID,
            BajajProtocol.ARROW_KEEP_RIGHT_SOLID
        )
        right45.forEach { code ->
            assertEquals(
                BajajProtocol.ManeuverDirectionGroup.RIGHT_SLIGHT,
                BajajProtocol.clusterEquivalentGroup(code)
            )
        }

        val left45 = listOf(
            BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
            BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            BajajProtocol.ARROW_FORK_LEFT_SOLID,
            BajajProtocol.ARROW_KEEP_LEFT_SOLID
        )
        left45.forEach { code ->
            assertEquals(
                BajajProtocol.ManeuverDirectionGroup.LEFT_SLIGHT,
                BajajProtocol.clusterEquivalentGroup(code)
            )
        }

        assertEquals(
            BajajProtocol.ManeuverDirectionGroup.STRAIGHT,
            BajajProtocol.clusterEquivalentGroup(BajajProtocol.ARROW_STRAIGHT_SOLID)
        )
    }

    @Test
    fun routeStartWithoutDistanceWithEtaIsNotDropped() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "Vire à esquerda na R. José Cabral Acioli",
            text = "",
            subText = "Chegada: 19:53",
            bigText = "",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 5,
            iconConfidenceScore = 0.95f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_LEFT_SOLID, parsed!!.solidManeuverCode)
        assertEquals(0, parsed.distanceMeters)
    }

    @Test
    fun slightLeftTextNotOverriddenByFalseRoundaboutBitmap() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "1,6 km · Curva suave à esquerda para permanecer na Av. da Paz",
            text = "",
            subText = "Chegada: 17:03",
            shortCriticalText = "1,6 km",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 1,
            iconConfidenceScore = 0.95f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_SLIGHT_LEFT_SOLID, parsed!!.solidManeuverCode)
        assertEquals(1600, parsed.distanceMeters)
    }

    @Test
    fun explicitTurnRightNotDowngradedToSlantedRightByIcon() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "120 m · Vire à direita na Av. Pau Brasil",
            text = "",
            subText = "1 min · 300 m",
            shortCriticalText = "120 m",
            iconManeuverCode = BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            iconConfidenceScore = 0.84f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_RIGHT_SOLID, parsed!!.solidManeuverCode)
    }

    @Test
    fun roundaboutVisualLeftExit6WinsOverSecondExitOrdinal() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "90 m · Na rotatória, pegue a 2ª saída",
            text = "",
            subText = "1 min · 300 m",
            shortCriticalText = "90 m",
            useAngularRoundaboutSpokes = true,
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 6,
            iconConfidenceScore = 0.95f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, parsed!!.solidManeuverCode)
        assertEquals(6, parsed.roundaboutExit)
    }

    @Test
    fun roundaboutApkTemplatesMapExact7SpokeExitsForCcwAndCw() {
        val expectedCcw = mapOf(
            "maneuver_roundabout_enter_and_exit_ccw_normal_left" to 6,
            "maneuver_roundabout_enter_and_exit_ccw_normal_right" to 2,
            "maneuver_roundabout_enter_and_exit_ccw_sharp_left" to 7,
            "maneuver_roundabout_enter_and_exit_ccw_sharp_right" to 1,
            "maneuver_roundabout_enter_and_exit_ccw_slight_left" to 5,
            "maneuver_roundabout_enter_and_exit_ccw_slight_right" to 3,
            "maneuver_roundabout_enter_and_exit_ccw_straight" to 4,
            "maneuver_roundabout_enter_and_exit_ccw_u_turn" to 7
        )
        for ((name, expectedExit) in expectedCcw) {
            val entry = MapsApkTemplateCatalog.entries.first { it.name == name }
            val data = rowsToIconMaskData(entry.fullRows, entry.primaryRows)
            val matchedCcw = MapsApkTemplateMatcher.match(data, counterClockwise = true)
            assertNotNull("Expected match for $name", matchedCcw)
            assertEquals("CCW code for $name", BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, matchedCcw!!.maneuverCode)
            assertEquals("CCW exit for $name", expectedExit, matchedCcw.roundaboutExit)

            val matchedCw = MapsApkTemplateMatcher.match(data, counterClockwise = false)
            assertNotNull("Expected CW match for $name", matchedCw)
            assertEquals("CW code for $name", BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID, matchedCw!!.maneuverCode)
            val expectedCwExit = if (name.contains("u_turn")) 7 else 8 - expectedExit
            assertEquals("CW exit for $name", expectedCwExit, matchedCw.roundaboutExit)
        }
    }

    private fun rowsToIconMaskData(fullRows: IntArray, primaryRows: IntArray): IconMaskData {
        val primary = BooleanArray(32 * 32)
        val secondary = BooleanArray(32 * 32)
        for (y in 0 until 32) {
            for (x in 0 until 32) {
                val bit = 1 shl (31 - x)
                val isFull = (fullRows[y] and bit) != 0
                val isPrim = (primaryRows[y] and bit) != 0
                val idx = y * 32 + x
                if (isPrim) {
                    primary[idx] = true
                } else if (isFull) {
                    secondary[idx] = true
                }
            }
        }
        return IconMaskData(32, 32, primary, secondary)
    }
}
