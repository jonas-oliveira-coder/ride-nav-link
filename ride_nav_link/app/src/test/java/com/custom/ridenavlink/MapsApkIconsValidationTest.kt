package com.custom.ridenavlink

import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Validates every Google Maps maneuver & auxiliary icon from docs/icon_mapper.html
 * at low notification resolution (48x48 and 64x64) through the real bitmap classifier.
 */
class MapsApkIconsValidationTest {

    @Test
    fun validateAllMapsIconsAtNotificationResolution() {
        val masksFile = File("/tmp/maps_masks.txt")
        assumeTrue("Run RasterizeMapsIcons to generate /tmp/maps_masks.txt", masksFile.exists())

        val lines = masksFile.readLines().filter { it.isNotBlank() }
        val failures = mutableListOf<String>()
        var totalChecked = 0

        for (line in lines) {
            val parts = line.split("|")
            if (parts.size < 6) continue
            val name = parts[0]
            val size = parts[1].toInt()
            val expectedCode = parts[2]
            val expectedExit = parts[3].toInt()
            val primStr = parts[4]
            val secStr = parts[5]

            val primary = BooleanArray(size * size) { i -> primStr[i] == '1' }
            val secondary = BooleanArray(size * size) { i -> secStr[i] == '1' }
            val maskData = IconMaskData(size, size, primary, secondary)
            totalChecked++

            val box = computeBBox(maskData.fullMask, size, size)
            if (box == null) {
                failures += "$name@${size}px: empty mask"
                continue
            }

            val apkMatch = MapsApkTemplateMatcher.match(maskData, counterClockwise = true)
            val resCode: Byte?
            val resExit: Int
            val resLabel: String
            if (apkMatch != null) {
                resCode = apkMatch.maneuverCode
                resExit = apkMatch.roundaboutExit
                resLabel = apkMatch.source
            } else {
                val rb = if (!IconShapeClassifier.looksLikeDestination(maskData.fullMask, size, size)) {
                    GoogleMapsIconParser.detectRoundaboutFromMask(
                        fgMask = maskData.fullMask,
                        primaryMask = maskData.primaryMask,
                        gridW = size,
                        minX = box[0],
                        maxX = box[1],
                        minY = box[2],
                        maxY = box[3],
                        counterClockwise = true
                    )
                } else null

                if (rb != null) {
                    resCode = rb.maneuverCode
                    resExit = rb.roundaboutExit
                    resLabel = rb.source
                } else {
                    val cls = IconShapeClassifier.classify(maskData)
                    resCode = cls?.maneuverCode
                    resExit = 0
                    resLabel = cls?.label ?: "null"
                }
            }

            val expectedByte = expectedCode.first().code.toByte()
            val actualGroup = resCode?.let { BajajProtocol.clusterEquivalentGroup(it) }
            val expectedGroup = BajajProtocol.clusterEquivalentGroup(expectedByte)

            val ok = if (name.contains("roundabout")) {
                val codeOk = resCode == BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID || resCode == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
                val exitOk = if (expectedExit in 1..7) resExit == expectedExit else true
                codeOk && exitOk
            } else if (name.contains("off_ramp") || name.contains("on_ramp")) {
                actualGroup == expectedGroup || (resCode != null && isSameSide(resCode, expectedByte))
            } else {
                resCode == expectedByte || actualGroup == expectedGroup
            }

            if (!ok) {
                val gotChar = resCode?.toInt()?.toChar() ?: '?'
                failures += "$name@${size}px: expected=$expectedCode($expectedGroup,exit=$expectedExit) got=$gotChar($actualGroup,exit=$resExit) [$resLabel]"
            }
        }

        println("MAPS_ICON_VALIDATION: Checked=$totalChecked Failures=${failures.size}")
        failures.forEach { println("  FAIL: $it") }
        org.junit.Assert.assertEquals("Expected 0 icon validation failures, got: $failures", 0, failures.size)
    }

    private fun isSameSide(a: Byte, b: Byte): Boolean {
        val lefts = setOf(
            BajajProtocol.ARROW_LEFT_SOLID, BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
            BajajProtocol.ARROW_SHARP_LEFT_SOLID, BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            BajajProtocol.ARROW_FORK_LEFT_SOLID, BajajProtocol.ARROW_KEEP_LEFT_SOLID,
            BajajProtocol.ARROW_UTURN_LEFT_SOLID
        )
        val rights = setOf(
            BajajProtocol.ARROW_RIGHT_SOLID, BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            BajajProtocol.ARROW_SHARP_RIGHT_SOLID, BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            BajajProtocol.ARROW_FORK_RIGHT_SOLID, BajajProtocol.ARROW_KEEP_RIGHT_SOLID,
            BajajProtocol.ARROW_UTURN_RIGHT_SOLID
        )
        return (a in lefts && b in lefts) || (a in rights && b in rights)
    }

    private fun computeBBox(mask: BooleanArray, w: Int, h: Int): IntArray? {
        var minX = w; var maxX = -1; var minY = h; var maxY = -1
        for (y in 0 until h) for (x in 0 until w) {
            if (mask[y * w + x]) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
        return if (maxX >= minX) intArrayOf(minX, maxX, minY, maxY) else null
    }
}
