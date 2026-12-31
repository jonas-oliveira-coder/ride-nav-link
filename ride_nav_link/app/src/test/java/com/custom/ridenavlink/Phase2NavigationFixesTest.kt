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

    @Test
    fun hybridAnchorPreservesCountdownBelow50mAndPreventsUpwardJumps() {
        // Maps omits distance below 50m while GPS has counted down to 32m: must NOT reset traveledSinceAnchorMeters
        val below50 = MapsHybridNavigator.resolveSameManeuverAnchor(
            anchorTurnMeters = 50,
            traveledSinceAnchorMeters = 18.0,
            currentInterpolatedTurn = 32,
            currentInterpolatedTotal = -1,
            parsedDistanceMeters = 50,
            parsedTotalDistanceMeters = -1,
            isTurnDistanceExact = false,
            hasValidEtd = false
        )
        assertEquals(50, below50.anchorTurnMeters)
        assertEquals(18.0, below50.traveledSinceAnchorMeters, 0.001)

        // Maps repeats quantized 300m while GPS is at 286m: must NOT jump back to 300m
        val repeated = MapsHybridNavigator.resolveSameManeuverAnchor(
            anchorTurnMeters = 300,
            traveledSinceAnchorMeters = 14.0,
            currentInterpolatedTurn = 286,
            currentInterpolatedTotal = -1,
            parsedDistanceMeters = 300,
            parsedTotalDistanceMeters = -1,
            isTurnDistanceExact = true,
            hasValidEtd = false
        )
        assertEquals(300, repeated.anchorTurnMeters)
        assertEquals(14.0, repeated.traveledSinceAnchorMeters, 0.001)

        // Maps lags slightly (e.g. GPS at 99m, Maps posts 110m): must keep interpolated 99m
        val lagging = MapsHybridNavigator.resolveSameManeuverAnchor(
            anchorTurnMeters = 120,
            traveledSinceAnchorMeters = 21.0,
            currentInterpolatedTurn = 99,
            currentInterpolatedTotal = -1,
            parsedDistanceMeters = 110,
            parsedTotalDistanceMeters = -1,
            isTurnDistanceExact = true,
            hasValidEtd = false
        )
        assertEquals(110, lagging.anchorTurnMeters)
        assertEquals(11.0, lagging.traveledSinceAnchorMeters, 0.001)
    }

    @Test
    fun chegandoNotificationApproachesSmoothlyWithoutFerryOrPrematureZero() {
        val approaching = GoogleMapsNotificationParser.parse(
            title = "Chegando",
            text = "em Casa",
            subText = "",
            fallbackTurnDistanceMeters = 60,
            iconManeuverCode = BajajProtocol.ARROW_FERRY_SOLID,
            iconConfidenceScore = 0.81f
        )
        assertNotNull(approaching)
        assertEquals(true, approaching!!.isApproachingDestination)
        assertEquals(false, approaching.isArrival)
        assertEquals(false, approaching.isTurnDistanceExact)
        assertEquals(BajajProtocol.ARROW_STRAIGHT_SOLID, approaching.solidManeuverCode)
        assertEquals(60, approaching.distanceMeters)
        assertEquals("Casa", MapsHybridNavigator.cleanDestinationLabel("em Casa"))

        val arrived = GoogleMapsNotificationParser.parse(
            title = "Você chegou ao destino",
            text = "Casa",
            subText = ""
        )
        assertNotNull(arrived)
        assertEquals(true, arrived!!.isArrival)
        assertEquals(BajajProtocol.ARROW_DESTINATION_BLINK, arrived.maneuverCode)
        assertEquals(0, arrived.distanceMeters)
    }

    @Test
    fun explicitTextProtectedFromLowConfidenceRoundaboutFalsePositive() {
        val straight = GoogleMapsNotificationParser.parse(
            title = "150\u00A0m · Siga em direção à Av. Fernandes Lima",
            text = "",
            subText = "Chegada: 18:45",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 2,
            iconConfidenceScore = 0.80f
        )
        assertNotNull(straight)
        assertEquals(150, straight!!.distanceMeters)
        assertEquals(BajajProtocol.ARROW_STRAIGHT_SOLID, straight.solidManeuverCode)

        val keepLeft = GoogleMapsNotificationParser.parse(
            title = "50\u00A0m · Mantenha-se à esquerda",
            text = "",
            subText = "Chegada: 18:45",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 5,
            iconConfidenceScore = 0.80f
        )
        assertNotNull(keepLeft)
        assertEquals(50, keepLeft!!.distanceMeters)
        assertEquals(BajajProtocol.ARROW_KEEP_LEFT_SOLID, keepLeft.solidManeuverCode)

        val uTurn = GoogleMapsNotificationParser.parse(
            title = "80\u00A0m · Faça um retorno",
            text = "",
            subText = "Chegada: 18:45",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 7,
            iconConfidenceScore = 0.80f
        )
        assertNotNull(uTurn)
        assertEquals(80, uTurn!!.distanceMeters)
        assertEquals(BajajProtocol.ARROW_UTURN_LEFT_SOLID, uTurn.solidManeuverCode)
    }

    @Test
    fun emptyCircleBorderWithoutStemRejectedAsRoundabout() {
        val w = 32
        val h = 32
        val mask = BooleanArray(w * h)
        val cx = 15.5
        val cy = 15.5
        for (y in 0 until h) {
            for (x in 0 until w) {
                val dist = kotlin.math.hypot(x - cx, y - cy)
                if (dist in 8.5..10.5) {
                    mask[y * w + x] = true
                }
            }
        }
        val detected = GoogleMapsIconParser.detectRoundaboutFromMask(
            fgMask = mask,
            primaryMask = mask,
            gridW = w,
            minX = 0,
            maxX = w - 1,
            minY = 0,
            maxY = h - 1,
            counterClockwise = true
        )
        assertEquals(null, detected)
    }
}
