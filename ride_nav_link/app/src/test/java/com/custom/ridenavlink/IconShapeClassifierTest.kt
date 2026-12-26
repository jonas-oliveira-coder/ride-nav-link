package com.custom.ridenavlink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class IconShapeClassifierTest {

    private val size = 64

    private fun emptyMask() = BooleanArray(size * size)

    private fun drawCapsule(
        grid: BooleanArray,
        x0: Double,
        y0: Double,
        x1: Double,
        y1: Double,
        radius: Double
    ) {
        val dx = x1 - x0
        val dy = y1 - y0
        val lenSq = dx * dx + dy * dy
        val rSq = radius * radius
        for (py in 0 until size) {
            for (px in 0 until size) {
                val t = if (lenSq <= 1e-6) 0.0 else (((px - x0) * dx + (py - y0) * dy) / lenSq).coerceIn(0.0, 1.0)
                val cx = x0 + t * dx
                val cy = y0 + t * dy
                val dSq = (px - cx) * (px - cx) + (py - cy) * (py - cy)
                if (dSq <= rSq) grid[py * size + px] = true
            }
        }
    }

    private fun drawArrowHead(
        grid: BooleanArray,
        tipX: Double,
        tipY: Double,
        dirX: Double,
        dirY: Double,
        length: Double,
        halfWidth: Double
    ) {
        val norm = hypot(dirX, dirY).coerceAtLeast(1e-6)
        val ux = dirX / norm
        val uy = dirY / norm
        val px = -uy
        val py = ux
        val baseX = tipX - ux * length
        val baseY = tipY - uy * length
        val lx = baseX + px * halfWidth
        val ly = baseY + py * halfWidth
        val rx = baseX - px * halfWidth
        val ry = baseY - py * halfWidth

        fun sign(x1: Double, y1: Double, x2: Double, y2: Double, x3: Double, y3: Double) =
            (x1 - x3) * (y2 - y3) - (x2 - x3) * (y1 - y3)

        for (y in 0 until size) {
            for (x in 0 until size) {
                val d1 = sign(x.toDouble(), y.toDouble(), tipX, tipY, lx, ly)
                val d2 = sign(x.toDouble(), y.toDouble(), lx, ly, rx, ry)
                val d3 = sign(x.toDouble(), y.toDouble(), rx, ry, tipX, tipY)
                val hasNeg = d1 < 0 || d2 < 0 || d3 < 0
                val hasPos = d1 > 0 || d2 > 0 || d3 > 0
                if (!(hasNeg && hasPos)) grid[y * size + x] = true
            }
        }
    }

    private fun drawPin(grid: BooleanArray, cx: Double, topY: Double, radius: Double, tipY: Double) {
        val cy = topY + radius
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - cx
                val dy = y - cy
                val d = hypot(dx, dy)
                val inCircle = d <= radius
                val inInnerHole = d <= radius * 0.42
                val inCone = y >= cy && y <= tipY &&
                    kotlin.math.abs(dx) <= radius * (1.0 - (y - cy) / (tipY - cy).coerceAtLeast(1.0))
                if ((inCircle || inCone) && !inInnerHole) {
                    grid[y * size + x] = true
                }
            }
        }
    }

    private fun drawPerspectiveRoad(grid: BooleanArray, cx: Double, topY: Double, botY: Double, topHalfW: Double, botHalfW: Double) {
        for (y in topY.toInt()..botY.toInt()) {
            val t = (y - topY) / (botY - topY).coerceAtLeast(1.0)
            val halfW = topHalfW + t * (botHalfW - topHalfW)
            val dashGap = ((y / 5) % 2 == 0)
            for (x in (cx - halfW).toInt()..(cx + halfW).toInt()) {
                if (x in 0 until size && y in 0 until size) {
                    val inCenterLine = dashGap && kotlin.math.abs(x - cx) <= 1.2
                    if (!inCenterLine) {
                        grid[y * size + x] = true
                    }
                }
            }
        }
    }

    private fun assertClassified(expected: Byte, primary: BooleanArray, secondary: BooleanArray = emptyMask(), msg: String) {
        val res = IconShapeClassifier.classify(IconMaskData(size, size, primary, secondary))
        assertNotNull("$msg: expected ${expected.toInt().toChar()}, got null", res)
        assertEquals(
            "$msg: expected ${expected.toInt().toChar()} but got ${res!!.maneuverCode.toInt().toChar()} (${res.label} ${res.debugSummary})",
            expected,
            res.maneuverCode
        )
    }

    @Test
    fun testStraightArrow() {
        val g = emptyMask()
        drawCapsule(g, 32.0, 56.0, 32.0, 16.0, 3.8)
        drawArrowHead(g, 32.0, 8.0, 0.0, -1.0, 14.0, 11.0)
        assertClassified(BajajProtocol.ARROW_STRAIGHT_SOLID, g, msg = "Straight")
    }

    @Test
    fun testSlightRightScreenshotCase() {
        // Matches the Google Maps curved slight-right arrow in the user's screenshot
        val g = emptyMask()
        drawCapsule(g, 20.0, 56.0, 20.0, 34.0, 3.8)
        drawCapsule(g, 20.0, 34.0, 27.0, 24.0, 3.8)
        drawCapsule(g, 27.0, 24.0, 42.0, 14.0, 3.8)
        drawArrowHead(g, 47.0, 11.0, 0.78, -0.62, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID, g, msg = "Slight Right")
    }

    @Test
    fun testSlightLeft() {
        val g = emptyMask()
        drawCapsule(g, 44.0, 56.0, 44.0, 34.0, 3.8)
        drawCapsule(g, 44.0, 34.0, 37.0, 24.0, 3.8)
        drawCapsule(g, 37.0, 24.0, 22.0, 14.0, 3.8)
        drawArrowHead(g, 17.0, 11.0, -0.78, -0.62, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_SLIGHT_LEFT_SOLID, g, msg = "Slight Left")
    }

    @Test
    fun testTurnRight90() {
        val g = emptyMask()
        drawCapsule(g, 18.0, 56.0, 18.0, 24.0, 3.8)
        drawCapsule(g, 18.0, 24.0, 44.0, 24.0, 3.8)
        drawArrowHead(g, 52.0, 24.0, 1.0, 0.0, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_RIGHT_SOLID, g, msg = "Turn Right 90")
    }

    @Test
    fun testTurnLeft90() {
        val g = emptyMask()
        drawCapsule(g, 46.0, 56.0, 46.0, 24.0, 3.8)
        drawCapsule(g, 46.0, 24.0, 20.0, 24.0, 3.8)
        drawArrowHead(g, 12.0, 24.0, -1.0, 0.0, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_LEFT_SOLID, g, msg = "Turn Left 90")
    }

    @Test
    fun testSharpRight135() {
        val g = emptyMask()
        drawCapsule(g, 18.0, 56.0, 18.0, 16.0, 3.8)
        drawCapsule(g, 18.0, 16.0, 26.0, 13.0, 3.8)
        drawCapsule(g, 26.0, 13.0, 44.0, 38.0, 3.8)
        drawArrowHead(g, 49.0, 44.0, 0.65, 0.76, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_SHARP_RIGHT_SOLID, g, msg = "Sharp Right 135")
    }

    @Test
    fun testSharpLeft135() {
        val g = emptyMask()
        drawCapsule(g, 46.0, 56.0, 46.0, 16.0, 3.8)
        drawCapsule(g, 46.0, 16.0, 38.0, 13.0, 3.8)
        drawCapsule(g, 38.0, 13.0, 20.0, 38.0, 3.8)
        drawArrowHead(g, 15.0, 44.0, -0.65, 0.76, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_SHARP_LEFT_SOLID, g, msg = "Sharp Left 135")
    }

    @Test
    fun testUTurnLeftAndRight() {
        // U-Turn Left: right leg up, arch over top, left leg down with arrowhead
        val left = emptyMask()
        drawCapsule(left, 44.0, 56.0, 44.0, 18.0, 3.5)
        drawCapsule(left, 44.0, 18.0, 32.0, 10.0, 3.5)
        drawCapsule(left, 32.0, 10.0, 20.0, 18.0, 3.5)
        drawCapsule(left, 20.0, 18.0, 20.0, 42.0, 3.5)
        drawArrowHead(left, 20.0, 50.0, 0.0, 1.0, 12.0, 9.0)
        assertClassified(BajajProtocol.ARROW_UTURN_LEFT_SOLID, left, msg = "U-Turn Left")

        // U-Turn Right: left leg up, arch over top, right leg down with arrowhead
        val right = emptyMask()
        drawCapsule(right, 20.0, 56.0, 20.0, 18.0, 3.5)
        drawCapsule(right, 20.0, 18.0, 32.0, 10.0, 3.5)
        drawCapsule(right, 32.0, 10.0, 44.0, 18.0, 3.5)
        drawCapsule(right, 44.0, 18.0, 44.0, 42.0, 3.5)
        drawArrowHead(right, 44.0, 50.0, 0.0, 1.0, 12.0, 9.0)
        assertClassified(BajajProtocol.ARROW_UTURN_RIGHT_SOLID, right, msg = "U-Turn Right")
    }

    @Test
    fun testDestinationPinLeftRoadRightScreenshotCase() {
        // Matches the exact Google Maps arrive_left icon in the user's screenshot
        val g = emptyMask()
        drawPin(g, cx = 18.0, topY = 10.0, radius = 10.0, tipY = 48.0)
        drawPerspectiveRoad(g, cx = 44.0, topY = 24.0, botY = 52.0, topHalfW = 4.5, botHalfW = 12.0)
        assertTrue(IconShapeClassifier.looksLikeDestination(g, size, size))
        assertClassified(BajajProtocol.ARROW_DESTINATION_SOLID, g, msg = "Destination Pin-Left Road-Right")
    }

    @Test
    fun testDestinationPinAndRoadWithHorizontalOverlap() {
        // Pin right shoulder (x up to 31) overlaps horizontally with Road bottom-left (x down to 28)
        // but they are still separate 2D connected components (just like Google Maps dark mode icon)
        val g = emptyMask()
        drawPin(g, cx = 20.0, topY = 8.0, radius = 11.0, tipY = 44.0)
        drawPerspectiveRoad(g, cx = 42.0, topY = 26.0, botY = 54.0, topHalfW = 4.5, botHalfW = 14.0)
        assertTrue(IconShapeClassifier.looksLikeDestination(g, size, size))
        assertClassified(BajajProtocol.ARROW_DESTINATION_SOLID, g, msg = "Destination X-Overlapping Pin+Road")
    }

    @Test
    fun testDestinationRoadLeftPinRight() {
        val g = emptyMask()
        drawPerspectiveRoad(g, cx = 20.0, topY = 24.0, botY = 52.0, topHalfW = 4.5, botHalfW = 12.0)
        drawPin(g, cx = 46.0, topY = 10.0, radius = 10.0, tipY = 48.0)
        assertTrue(IconShapeClassifier.looksLikeDestination(g, size, size))
        assertClassified(BajajProtocol.ARROW_DESTINATION_SOLID, g, msg = "Destination Road-Left Pin-Right")
    }

    @Test
    fun testDestinationSingleCenteredPin() {
        val g = emptyMask()
        drawPin(g, cx = 32.0, topY = 8.0, radius = 13.0, tipY = 56.0)
        assertTrue(IconShapeClassifier.looksLikeDestination(g, size, size))
        assertClassified(BajajProtocol.ARROW_DESTINATION_SOLID, g, msg = "Destination Centered Pin")
    }

    @Test
    fun testRoundaboutIsNotMistakenForDestination() {
        // Draw a roundabout ring + bottom stem + top-right exit
        val g = emptyMask()
        val cx = 32.0
        val cy = 32.0
        for (y in 0 until size) {
            for (x in 0 until size) {
                val d = hypot(x - cx, y - cy)
                if (d in 10.0..15.0) g[y * size + x] = true
            }
        }
        drawCapsule(g, 32.0, 45.0, 32.0, 58.0, 3.0)
        drawCapsule(g, 42.0, 22.0, 54.0, 12.0, 3.0)
        assertFalse(IconShapeClassifier.looksLikeDestination(g, size, size))
    }

    @Test
    fun testDualToneMerge() {
        val primary = emptyMask()
        val secondary = emptyMask()
        drawCapsule(primary, 20.0, 56.0, 32.0, 34.0, 3.5)
        drawCapsule(primary, 32.0, 34.0, 32.0, 14.0, 3.5)
        drawArrowHead(primary, 32.0, 8.0, 0.0, -1.0, 12.0, 9.0)
        drawCapsule(secondary, 44.0, 56.0, 34.0, 36.0, 3.5)
        assertClassified(BajajProtocol.ARROW_MERGE, primary, secondary, msg = "Dual-Tone Merge")
    }

    @Test
    fun testDualToneForkLeftAndRight() {
        val primR = emptyMask()
        val secR = emptyMask()
        drawCapsule(primR, 32.0, 56.0, 32.0, 36.0, 3.5)
        drawCapsule(primR, 32.0, 36.0, 48.0, 16.0, 3.5)
        drawArrowHead(primR, 52.0, 11.0, 0.65, -0.76, 11.0, 8.0)
        drawCapsule(secR, 30.0, 36.0, 14.0, 14.0, 3.5)
        assertClassified(BajajProtocol.ARROW_FORK_RIGHT_SOLID, primR, secR, msg = "Dual-Tone Fork Right")

        val primL = emptyMask()
        val secL = emptyMask()
        drawCapsule(primL, 32.0, 56.0, 32.0, 36.0, 3.5)
        drawCapsule(primL, 32.0, 36.0, 16.0, 16.0, 3.5)
        drawArrowHead(primL, 12.0, 11.0, -0.65, -0.76, 11.0, 8.0)
        drawCapsule(secL, 34.0, 36.0, 50.0, 14.0, 3.5)
        assertClassified(BajajProtocol.ARROW_FORK_LEFT_SOLID, primL, secL, msg = "Dual-Tone Fork Left")
    }

    @Test
    fun testDualToneRampRightAndKeepRight() {
        // Ramp Right: straight faded vertical road on left + wide curved exit to right
        val primRamp = emptyMask()
        val secRamp = emptyMask()
        drawCapsule(secRamp, 18.0, 56.0, 18.0, 10.0, 3.2)
        drawCapsule(primRamp, 18.0, 56.0, 18.0, 36.0, 3.5)
        drawCapsule(primRamp, 18.0, 36.0, 46.0, 14.0, 3.5)
        drawArrowHead(primRamp, 52.0, 10.0, 0.78, -0.62, 11.0, 8.0)
        assertClassified(BajajProtocol.ARROW_RAMP_RIGHT_SOLID, primRamp, secRamp, msg = "Dual-Tone Ramp Right")
    }

    @Test
    fun testSinglePathSymmetricMerge() {
        // Matches Google Maps maneuver_merge (two solid bottom legs merging into centered upward arrow)
        val g = emptyMask()
        drawCapsule(g, 16.0, 56.0, 32.0, 34.0, 3.4)
        drawCapsule(g, 48.0, 56.0, 32.0, 34.0, 3.4)
        drawCapsule(g, 32.0, 34.0, 32.0, 15.0, 3.4)
        drawArrowHead(g, 32.0, 8.0, 0.0, -1.0, 13.0, 10.0)
        assertClassified(BajajProtocol.ARROW_MERGE, g, msg = "Single-Path Symmetric Merge")
    }

    @Test
    fun testOverlappingPerspectiveRoadAndOutlinedPinDestination() {
        // Exact Google Maps maneuver_destination_right geometry from screenshot:
        // Outlined teardrop pin on top-right (x=28..56, y=6..45) with floating center dot,
        // overlapping horizontally (~10px) with perspective road on bottom-left (x=5..38, y=30..55).
        fun buildMask(pinOnRight: Boolean): BooleanArray {
            val g = emptyMask()
            val pinCx = if (pinOnRight) 42.0 else 21.0
            for (y in 0 until size) {
                for (x in 0 until size) {
                    // Outlined teardrop pin (ring + tapered tip)
                    val dTop = hypot(x - pinCx, y - 19.0)
                    if (dTop in 9.5..13.5 && y <= 24) g[y * size + x] = true
                    if (dTop <= 3.5) g[y * size + x] = true // floating center dot
                    if (y in 20..44) {
                        val halfSpan = 12.5 * (1.0 - (y - 20.0) / 24.0)
                        val dx = kotlin.math.abs(x - pinCx)
                        if (dx in (halfSpan - 3.2)..(halfSpan + 0.8) && halfSpan >= 0.5) {
                            g[y * size + x] = true
                        }
                    }

                    // Perspective trapezoid road (with dashed center gap) on opposite side, overlapping X
                    if (y in 31..55) {
                        val t = (y - 31.0) / 24.0
                        val roadCx = if (pinOnRight) 21.0 else 42.0
                        val halfRoad = 6.0 + t * 11.0
                        val dx = kotlin.math.abs(x - roadCx)
                        val inDashGap = dx < 2.0 && ((y in 32..36) || (y in 42..46) || (y in 51..55))
                        if (dx <= halfRoad && !inDashGap) {
                            g[y * size + x] = true
                        }
                    }
                }
            }
            return g
        }

        assertClassified(
            BajajProtocol.ARROW_DESTINATION_SOLID,
            buildMask(pinOnRight = true),
            msg = "Overlapping Destination Pin Right + Road Left"
        )
        assertClassified(
            BajajProtocol.ARROW_DESTINATION_SOLID,
            buildMask(pinOnRight = false),
            msg = "Overlapping Destination Pin Left + Road Right"
        )
    }

    @Test
    fun testCircularBadgeContrastExtraction() {
        val g = emptyMask()
        drawCapsule(g, 18.0, 52.0, 18.0, 24.0, 3.6)
        drawCapsule(g, 18.0, 24.0, 42.0, 24.0, 3.6)
        drawArrowHead(g, 50.0, 24.0, 1.0, 0.0, 12.0, 9.5)

        val argb = IntArray(size * size)
        val greenBg = (0xFF shl 24) or (0x0F shl 16) or (0x7B shl 8) or 0x45
        val whiteFg = (0xFF shl 24) or (0xFF shl 16) or (0xFF shl 8) or 0xFF
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dist = hypot(x - 32.0, y - 32.0)
                if (dist <= 30.0) {
                    argb[y * size + x] = if (g[y * size + x]) whiteFg else greenBg
                } else {
                    argb[y * size + x] = 0x00000000
                }
            }
        }

        val masks = GoogleMapsIconParser.extractContrastMasksFromPixels(argb, size, size)
        assertNotNull("Expected circular badge contrast extraction to succeed", masks)
        assertClassified(BajajProtocol.ARROW_RIGHT_SOLID, masks!!.primaryMask, masks.secondaryMask, msg = "Circular Badge Turn Right")
    }

    @Test
    fun testAntiAliasedSinglePathArrowNotMisclassifiedAsDualTone() {
        val primary = emptyMask()
        drawCapsule(primary, 18.0, 56.0, 18.0, 24.0, 3.8)
        drawCapsule(primary, 18.0, 24.0, 44.0, 24.0, 3.8)
        drawArrowHead(primary, 52.0, 24.0, 1.0, 0.0, 13.0, 10.0)

        // Add 1px anti-aliasing halo around primary pixels
        val rawSecondary = emptyMask()
        for (y in 1 until size - 1) {
            for (x in 1 until size - 1) {
                val idx = y * size + x
                if (primary[idx]) continue
                if (primary[idx - 1] || primary[idx + 1] || primary[idx - size] || primary[idx + size]) {
                    rawSecondary[idx] = true
                }
            }
        }

        val cleanedSecondary = GoogleMapsIconParser.stripAntiAliasingHalo(primary, rawSecondary, size, size)
        assertClassified(BajajProtocol.ARROW_RIGHT_SOLID, primary, cleanedSecondary, msg = "AA Halo Stripped Turn Right")
    }

    @Test
    fun testManeuverDepartDashedStraightArrow() {
        val g = emptyMask()
        drawCapsule(g, 32.0, 40.0, 32.0, 16.0, 3.8)
        drawArrowHead(g, 32.0, 8.0, 0.0, -1.0, 14.0, 11.0)
        // Two dashed ticks at bottom (like maneuver_depart)
        drawCapsule(g, 32.0, 46.0, 32.0, 48.0, 3.5)
        drawCapsule(g, 32.0, 54.0, 32.0, 56.0, 3.5)
        assertClassified(BajajProtocol.ARROW_STRAIGHT_SOLID, g, msg = "Depart Dashed Straight")
    }

    @Test
    fun testShiftedRoundaboutDualToneExitDetection() {
        val primary = emptyMask()
        val secondary = emptyMask()
        val cx = 24.0
        val cy = 36.0
        for (y in 0 until size) {
            for (x in 0 until size) {
                val d = hypot(x - cx, y - cy)
                if (d in 9.5..13.5) {
                    secondary[y * size + x] = true
                }
            }
        }
        // Bottom entry stem + solid exit arrow at 3:00 (90° right -> spoke 2)
        drawCapsule(primary, cx, 48.0, cx, 58.0, 3.0)
        drawCapsule(primary, cx + 11.0, cy, 52.0, cy, 3.0)
        drawArrowHead(primary, 57.0, cy, 1.0, 0.0, 10.0, 7.5)

        val full = BooleanArray(size * size) { i -> primary[i] || secondary[i] }
        val res = GoogleMapsIconParser.detectRoundaboutFromMask(
            fgMask = full,
            primaryMask = primary,
            gridW = size,
            minX = 8,
            maxX = 58,
            minY = 18,
            maxY = 58,
            counterClockwise = true
        )
        assertNotNull("Expected shifted roundabout detection", res)
        assertEquals(BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, res!!.maneuverCode)
        assertEquals(2, res.roundaboutExit)
    }

    private fun maskFromRows32(rows: IntArray): BooleanArray {
        val out = BooleanArray(size * size)
        for (y in 0 until 32) {
            val r = rows[y]
            for (x in 0 until 32) {
                if (((r ushr (31 - x)) and 1) != 0) {
                    val gx = x * 2
                    val gy = y * 2
                    out[gy * size + gx] = true
                    out[gy * size + gx + 1] = true
                    out[(gy + 1) * size + gx] = true
                    out[(gy + 1) * size + gx + 1] = true
                }
            }
        }
        return out
    }

    @Test
    fun testApkOffRampSlightAndSharpDoNotFallbackToStraight() {
        val slightRight = maskFromRows32(
            intArrayOf(0x00000000, 0x0007FFC0, 0x000FFFC0, 0x000FFFC0, 0x000FFFC0, 0x0007FFC0, 0x00003FC0, 0x00003FC0, 0x00007FC0, 0x0000FFC0, 0x0003F3C0, 0x0003E3C0, 0x0007C3C0, 0x000FC3C0, 0x003F03C0, 0x003E01C0, 0x003C0000, 0x007C0000, 0x00F00000, 0x01F00000, 0x01E00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x03C00000, 0x00000000, 0x00000000)
        )
        assertClassified(BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID, slightRight, msg = "APK off_ramp_slight_right")

        val sharpLeft = maskFromRows32(
            intArrayOf(0x00000000, 0x00000000, 0x00000000, 0x000007C0, 0x00003FF8, 0x00003FFC, 0x00007EFC, 0x0000FC3C, 0x0003F03C, 0x0003E03C, 0x3807C03C, 0x7C0FC03C, 0x7C3F003C, 0x7C3E003C, 0x7C7C003C, 0x7CFC003C, 0x7FF0003C, 0x7FE0003C, 0x7FC0003C, 0x7FC0003C, 0x7FFE003C, 0x7FFF003C, 0x7FFF003C, 0x7FFF003C, 0x0000003C, 0x0000003C, 0x0000003C, 0x0000003C, 0x0000003C, 0x00000000, 0x00000000, 0x00000000)
        )
        assertClassified(BajajProtocol.ARROW_SHARP_LEFT_SOLID, sharpLeft, msg = "APK off_ramp_sharp_left")
    }

    @Test
    fun testApkOnRampNormalRightAndLeft() {
        val rampRight = maskFromRows32(
            intArrayOf(0x00000000, 0x00000000, 0x00000000, 0x00000400, 0x00000F00, 0x00000F80, 0x00000780, 0x000003E0, 0x000001F0, 0x000000F0, 0x03FFFFFC, 0x0FFFFFFC, 0x0FFFFFFC, 0x1F0000F8, 0x3E0000F0, 0x3C0001F0, 0x780003C0, 0x78000780, 0x78000F80, 0x78000E00, 0x78000400, 0x78000000, 0x78000000, 0x78000000, 0x78000000, 0x78000000, 0x78000000, 0x78000000, 0x78000000, 0x00000000, 0x00000000, 0x00000000)
        )
        assertClassified(BajajProtocol.ARROW_RAMP_RIGHT_SOLID, rampRight, msg = "APK on_ramp_normal_right")

        val rampLeft = maskFromRows32(
            intArrayOf(0x00000000, 0x00000000, 0x00000000, 0x00200000, 0x00F00000, 0x01F00000, 0x01E00000, 0x07C00000, 0x0F800000, 0x0F000000, 0x3FFFFFC0, 0x7FFFFFF0, 0x7FFFFFF0, 0x1F0000F8, 0x0F00007C, 0x0F80003C, 0x03C0001C, 0x01E0001C, 0x01F0001C, 0x0070001C, 0x0020001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x0000001C, 0x00000000, 0x00000000, 0x00000000)
        )
        assertClassified(BajajProtocol.ARROW_RAMP_LEFT_SOLID, rampLeft, msg = "APK on_ramp_normal_left")
    }

    @Test
    fun testApkFerryBoatIcon() {
        val ferryBoat = maskFromRows32(
            intArrayOf(0x00000000, 0x000FF000, 0x000FF000, 0x000FF000, 0x000FF000, 0x01FFFF80, 0x03FFFFC0, 0x07FFFFE0, 0x070000E0, 0x070000E0, 0x070000E0, 0x0707E0E0, 0x071FF8E0, 0x07FE7FE0, 0x07F81FE0, 0x1F8001F8, 0x1E000078, 0x1C000038, 0x1C000038, 0x0C200430, 0x0E700E70, 0x0EF81F70, 0x07FE7FE0, 0x078FF1E0, 0x0787E1E0, 0x00000000, 0x00000000, 0x00F81F00, 0x1FFFFFF8, 0x1FDFFBF8, 0x00000000, 0x00000000)
        )
        assertClassified(BajajProtocol.ARROW_FERRY_SOLID, ferryBoat, msg = "APK ferry_boat")
    }
}

