package com.custom.ridenavlink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalAndParserTest {

    @Test
    fun testAsciiTransliterationForClusterLcd() {
        assertEquals(
            "Joao & Marcia - 1a Ligacao (Sao Pedro)",
            BajajProtocol.sanitizeForClusterLcd("João & Márcia — 1ª Ligação (São Pedro) 📞")
        )
        assertEquals(
            "Acao Coracao Onibus Urubu",
            BajajProtocol.sanitizeForClusterLcd("Ação Coração Ônibus Ürubu")
        )
    }

    @Test
    fun testStartupWithoutDistanceDoesNotInventOneKmStraight() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "Google Maps",
            text = "Tv. São Pedro",
            subText = ""
        )
        assertNull("Should not invent fake 1000m straight on startup without distance", parsed)
    }

    @Test
    fun testSlightRightFromIconWithStreetOnlyText() {
        // Exact top screenshot scenario: "40 m" / "Tv. São Pedro" with Slight Right icon
        val parsed = GoogleMapsNotificationParser.parse(
            title = "40 m",
            text = "Tv. São Pedro",
            fallbackTotalDistanceMeters = 9900,
            iconManeuverCode = BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            iconConfidenceScore = 0.88f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID, parsed!!.solidManeuverCode)
        assertEquals(BajajProtocol.ARROW_SLIGHT_RIGHT_BLINK, parsed.maneuverCode)
        assertEquals(40, parsed.distanceMeters)
        assertEquals(9900, parsed.totalDistanceMeters)
        assertFalse(parsed.isArrival)
    }

    @Test
    fun testDestinationIconAt80mShowsStraightAndSyncsStaleEtd() {
        // Exact bottom screenshot scenario: "80 m" / "Tv. São Pedro, 35 - Barra Nova"
        // Shows straight arrow while approaching (>40m), marks isApproachingDestination=true,
        // and syncs ETD to 80m instead of stale 9.8km.
        val parsed = GoogleMapsNotificationParser.parse(
            title = "80 m",
            text = "Tv. São Pedro, 35 - Barra Nova",
            fallbackTotalDistanceMeters = 9800,
            iconManeuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            iconConfidenceScore = 0.94f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_STRAIGHT_SOLID, parsed!!.solidManeuverCode)
        assertTrue(parsed.isApproachingDestination)
        assertEquals(80, parsed.distanceMeters)
        assertEquals(80, parsed.totalDistanceMeters)
        assertFalse(parsed.isArrival)
    }

    @Test
    fun testDestinationIconAt35mTriggersExplicitArrivalEvenWithStaleFallbackEtd() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "35 m",
            text = "Tv. São Pedro, 35 - Barra Nova",
            fallbackTotalDistanceMeters = 9800,
            iconManeuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            iconConfidenceScore = 0.94f
        )
        assertNotNull(parsed)
        assertTrue("Expected explicit arrival at 35m with destination icon", parsed!!.isArrival)
        assertEquals(BajajProtocol.ARROW_DESTINATION_BLINK, parsed.maneuverCode)
        assertEquals(0, parsed.distanceMeters)
        assertEquals(0, parsed.totalDistanceMeters)
    }

    @Test
    fun testRoadAlertDetectionForPoliceAndRadarInPtAndEn() {
        val policePt = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Polícia à frente",
            text = "A polícia ainda está no local?"
        )
        assertNotNull(policePt)
        assertEquals(RoadAlertType.POLICE, policePt!!.type)
        assertEquals("POLICIA A FRENTE", policePt.panelMessage)

        val policeEn = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Police reported",
            text = "Are police still there?"
        )
        assertNotNull(policeEn)
        assertEquals(RoadAlertType.POLICE, policeEn!!.type)

        val radarPt = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Radar de velocidade móvel reportado à frente",
            text = "Ainda há uma câmera no local?"
        )
        assertNotNull(radarPt)
        assertEquals(RoadAlertType.SPEED_CAMERA, radarPt!!.type)
        assertEquals("RADAR A FRENTE", radarPt.panelMessage)

        val speedTrapEn = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Speed trap ahead",
            text = "In 300 m"
        )
        assertNotNull(speedTrapEn)
        assertEquals(RoadAlertType.SPEED_CAMERA, speedTrapEn!!.type)
    }

    @Test
    fun testRoadAlertDetectionForIncidentsAndStreetNameGuard() {
        val crash = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Acidente à frente",
            text = "Nos próximos 500 m"
        )
        assertNotNull(crash)
        assertEquals(RoadAlertType.CRASH, crash!!.type)
        assertEquals("ACIDENTE A FRENTE", crash.panelMessage)

        val stalled = GoogleMapsNotificationParser.detectRoadAlert(
            title = "Veículo parado reportado à frente",
            text = ""
        )
        assertNotNull(stalled)
        assertEquals(RoadAlertType.STALLED_VEHICLE, stalled!!.type)

        // Street name containing "Polícia" without incident context must NOT trigger a false alert
        val streetFalsePositive = GoogleMapsNotificationParser.detectRoadAlert(
            title = "300 m",
            text = "Vire à direita na Av. Polícia Militar"
        )
        assertNull("Street name containing Polícia must not trigger police alert", streetFalsePositive)
    }

    @Test
    fun testRoundaboutExitAdaptsToBikeClusterProfile() {
        // Gen 1 Segmented LCD (NS160/N160/N250): 7-spoke angular wheel (1st->2, 2nd->4, 3rd->6)
        val seg1 = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Na rotatória, pegue a 1ª saída",
            useAngularRoundaboutSpokes = true
        )
        assertNotNull(seg1)
        assertEquals(2, seg1!!.roundaboutExit)

        val seg2 = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Na rotatória, pegue a 2ª saída",
            useAngularRoundaboutSpokes = true
        )
        assertNotNull(seg2)
        assertEquals(4, seg2!!.roundaboutExit)

        // Gen 2 Dot-Matrix / Gen 3 TFT (Dominar / NS400Z): literal ordinal exit (1st->1, 2nd->2, 4th->4)
        val dot1 = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Na rotatória, pegue a 1ª saída",
            useAngularRoundaboutSpokes = false,
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 2
        )
        assertNotNull(dot1)
        assertEquals(1, dot1!!.roundaboutExit)

        val dotIconOnly = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Entre na rotatória",
            useAngularRoundaboutSpokes = false,
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 4
        )
        assertNotNull(dotIconOnly)
        assertEquals(2, dotIconOnly!!.roundaboutExit)

        assertEquals(BikeClusterProfile.LCD_SEGMENTED_7SPOKE, BikeClusterProfile.inferFromDeviceName("PULSAR N160"))
        assertEquals(BikeClusterProfile.DOT_MATRIX_COLOR, BikeClusterProfile.inferFromDeviceName("DOMINAR 400"))
        assertEquals(BikeClusterProfile.DOT_MATRIX_COLOR, BikeClusterProfile.inferFromDeviceName("NS400Z"))

        assertEquals(BajajBikeModel.DOMINAR_NS160, BajajBikeModel.inferFromDeviceName("DOMINAR NS160"))
        assertEquals(BajajBikeModel.PULSAR_N160, BajajBikeModel.inferFromDeviceName("PULSAR N160"))
        assertEquals(BajajBikeModel.DOMINAR_400, BajajBikeModel.inferFromDeviceName("DOMINAR 400"))
        assertEquals(BajajBikeModel.PULSAR_NS400Z, BajajBikeModel.inferFromDeviceName("NS400Z"))
        assertFalse(BajajBikeModel.DOMINAR_NS160.supportsHandlebarControls)
        assertTrue(BajajBikeModel.DOMINAR_400.supportsHandlebarControls)
    }

    @Test
    fun testDistanceConvergenceMarksApproachingDestinationWithStraightArrow() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Av. Brasil",
            subText = "1 min • 200 m • 22:15",
            iconManeuverCode = BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            iconConfidenceScore = 0.85f
        )
        assertNotNull(parsed)
        assertTrue("Distance convergence <= 500m should mark approaching destination", parsed!!.isApproachingDestination)
        assertEquals(BajajProtocol.ARROW_STRAIGHT_SOLID, parsed.solidManeuverCode)
        assertEquals(200, parsed.distanceMeters)
        assertEquals(200, parsed.totalDistanceMeters)
        assertFalse(parsed.isArrival)
    }

    @Test
    fun testMissingSubTextDoesNotLeakTurnDistanceIntoEtd() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "7,4 km",
            text = "Em 7,4 km, vire à direita",
            subText = "",
            iconManeuverCode = BajajProtocol.ARROW_RIGHT_SOLID,
            iconConfidenceScore = 0.90f
        )
        assertNotNull(parsed)
        assertEquals(7400, parsed!!.distanceMeters)
        assertFalse(parsed.hasRealTotalDistance)
        assertEquals(-1, parsed.totalDistanceMeters)

        val packet = BajajProtocol.createTbtPacket(
            distanceMeters = parsed.distanceMeters,
            maneuverCode = parsed.maneuverCode,
            text = parsed.displayStreetText,
            totalDistanceMeters = parsed.totalDistanceMeters
        )
        assertEquals("GPS valid bit (4) on byte 12 must ALWAYS stay set to avoid NO GPS on cluster", 4, packet[12].toInt() and 4)
    }

    @Test
    fun testSubTextWithMiddleDotSetsValidTotalTripEtd() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "7,4 km",
            text = "Av. Fernandes Lima",
            subText = "22 min · 15 km · 23:30",
            iconManeuverCode = BajajProtocol.ARROW_RIGHT_SOLID,
            iconConfidenceScore = 0.90f
        )
        assertNotNull(parsed)
        assertEquals(7400, parsed!!.distanceMeters)
        assertTrue(parsed.hasRealTotalDistance)
        assertEquals(15000, parsed.totalDistanceMeters)

        val packet = BajajProtocol.createTbtPacket(
            distanceMeters = parsed.distanceMeters,
            maneuverCode = parsed.maneuverCode,
            text = parsed.displayStreetText,
            totalDistanceMeters = parsed.totalDistanceMeters
        )
        assertEquals("ETD valid bit must be 4 when Maps supplies 15 km ETD", 4, packet[12].toInt() and 4)
    }

    @Test
    fun testStreetNameWithDirectionalWordsDoesNotOverrideIcon() {
        val streetNames = listOf(
            "Rua Direita",
            "Av. do Retorno",
            "Av. Destino",
            "Av. da Rotatória"
        )
        for (street in streetNames) {
            val parsed = GoogleMapsNotificationParser.parse(
                title = "300 m",
                text = street,
                subText = "5 min · 2,1 km · 18:45",
                iconManeuverCode = BajajProtocol.ARROW_STRAIGHT_SOLID,
                iconConfidenceScore = 0.90f
            )
            assertNotNull("Expected non-null parse for $street", parsed)
            assertEquals(
                "Street name '$street' must not override ARROW_STRAIGHT_SOLID icon",
                BajajProtocol.ARROW_STRAIGHT_SOLID,
                parsed!!.solidManeuverCode
            )
        }
    }

    @Test
    fun testRoundaboutIconNotOverriddenByExitOrStraightText() {
        val parsedExit = GoogleMapsNotificationParser.parse(
            title = "150 m",
            text = "Pegue a 2ª saída para Av. Brasil",
            subText = "4 min · 1,2 km",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 4,
            iconConfidenceScore = 0.95f
        )
        assertNotNull(parsedExit)
        assertEquals(BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, parsedExit!!.solidManeuverCode)
        assertEquals(4, parsedExit.roundaboutExit)

        val parsedFollow = GoogleMapsNotificationParser.parse(
            title = "150 m",
            text = "Siga na Av. Brasil",
            subText = "4 min · 1,2 km",
            iconManeuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            iconRoundaboutExit = 2,
            iconConfidenceScore = 0.95f
        )
        assertNotNull(parsedFollow)
        assertEquals(BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, parsedFollow!!.solidManeuverCode)
        assertEquals(2, parsedFollow.roundaboutExit)
    }

    @Test
    fun testLongDistanceTurnPreservesManeuver() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "7,4 km",
            text = "Vire à direita na BR-101",
            subText = "12 min · 10 km",
            iconManeuverCode = BajajProtocol.ARROW_RIGHT_SOLID,
            iconConfidenceScore = 0.92f
        )
        assertNotNull(parsed)
        assertEquals(7400, parsed!!.distanceMeters)
        assertEquals(BajajProtocol.ARROW_RIGHT_SOLID, parsed.solidManeuverCode)
    }

    @Test
    fun testDistanceConvergenceDoesNotOverrideStrong90DegreeTurn() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "200 m",
            text = "Av. Brasil",
            subText = "1 min · 210 m",
            iconManeuverCode = BajajProtocol.ARROW_LEFT_SOLID,
            iconConfidenceScore = 0.90f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_LEFT_SOLID, parsed!!.solidManeuverCode)
        assertFalse(parsed.isApproachingDestination)
    }

    @Test
    fun testPtBrTracandoNovoTrajetoTriggersRerouting() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "Traçando novo trajeto...",
            text = "",
            subText = ""
        )
        assertNotNull(parsed)
        assertTrue(parsed!!.isRerouting)
        assertEquals(BajajProtocol.ARROW_WRONG_WAY, parsed.solidManeuverCode)
    }

    @Test
    fun testTbtPacketAlwaysSetsGpsValidBitOnByte12() {
        val validEtd = BajajProtocol.createTbtPacket(350, BajajProtocol.ARROW_RIGHT_SOLID, "Rua A", totalDistanceMeters = 1500)
        val missingEtd = BajajProtocol.createTbtPacket(350, BajajProtocol.ARROW_RIGHT_SOLID, "Rua A", totalDistanceMeters = -1)
        val arrivalEtd = BajajProtocol.createTbtPacket(0, BajajProtocol.ARROW_DESTINATION_BLINK, "Chegou", totalDistanceMeters = 0)
        assertEquals(4, validEtd[12].toInt() and 4)
        assertEquals(4, missingEtd[12].toInt() and 4)
        assertEquals(4, arrivalEtd[12].toInt() and 4)
    }

    @Test
    fun testLiveUpdateShortCriticalTextAndArriveSubtext() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "",
            text = "Pegue a saída 12 · Rod. Anhanguera",
            subText = "Chegada: 18:45",
            shortCriticalText = "350 m"
        )
        assertNotNull(parsed)
        assertEquals(350, parsed!!.distanceMeters)
        assertEquals(18, parsed.etaHours)
        assertEquals(45, parsed.etaMinutes)
        assertEquals(BajajProtocol.ARROW_RAMP_RIGHT_SOLID, parsed.solidManeuverCode)
    }

    @Test
    fun testDestinationWithin45mPreservesDestinationIcon() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "40 m",
            text = "Seu destino estará à direita",
            subText = "1 min · 40 m",
            iconManeuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            iconConfidenceScore = 0.96f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_DESTINATION_SOLID, parsed!!.solidManeuverCode)
    }

    @Test
    fun testBlankIconHoldsPreviousTurnManeuver() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "400 m",
            text = "Av. Paulista",
            subText = "3 min · 2,5 km",
            fallbackTurnDistanceMeters = 600,
            fallbackSolidManeuver = BajajProtocol.ARROW_FORK_RIGHT_SOLID,
            iconManeuverCode = null
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_FORK_RIGHT_SOLID, parsed!!.solidManeuverCode)
    }

    @Test
    fun testLowConfidenceStraightIconDoesNotOverrideExplicitRampText() {
        val parsed = GoogleMapsNotificationParser.parse(
            title = "250 m",
            text = "Entre na alça à esquerda",
            subText = "5 min · 3,0 km",
            iconManeuverCode = BajajProtocol.ARROW_STRAIGHT_SOLID,
            iconConfidenceScore = 0.60f
        )
        assertNotNull(parsed)
        assertEquals(BajajProtocol.ARROW_RAMP_LEFT_SOLID, parsed!!.solidManeuverCode)
    }
}

