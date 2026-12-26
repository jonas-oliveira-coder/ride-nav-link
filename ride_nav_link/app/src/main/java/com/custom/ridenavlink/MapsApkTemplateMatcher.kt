package com.custom.ridenavlink

import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin 32x32 template matcher against the 73 official Google Maps APK icons
 * in [MapsApkTemplateCatalog]. Evaluates both full-silhouette and primary-path
 * dilated Dice similarity so dual-tone maneuvers (roundabouts, ramps, forks, keep)
 * and single-tone turns are distinguished without geometric guesswork.
 */
object MapsApkTemplateMatcher {

    private data class CompiledTemplate(
        val entry: MapsApkTemplateCatalog.Entry,
        val fullDilated: IntArray,
        val fullCount: Int,
        val primaryDilated: IntArray,
        val primaryCount: Int
    )

    private val compiled: List<CompiledTemplate> by lazy {
        MapsApkTemplateCatalog.entries.map { entry ->
            CompiledTemplate(
                entry = entry,
                fullDilated = dilate3x3(entry.fullRows),
                fullCount = popCount(entry.fullRows),
                primaryDilated = dilate3x3(entry.primaryRows),
                primaryCount = popCount(entry.primaryRows)
            )
        }
    }

    fun match(data: IconMaskData, counterClockwise: Boolean): ParsedIconManeuver? {
        val box = computeBBox(data.fullMask, data.width, data.height) ?: return null
        val bw = box[1] - box[0] + 1
        val bh = box[3] - box[2] + 1
        if (bw < 6 || bh < 6) return null

        val hasSecondary = data.secondaryMask.any { it }
        val inFull = normalizeTo32Rows(data.fullMask, data.width, box)
        val inFullCount = popCount(inFull)
        if (inFullCount < 12) return null
        val inFullDilated = dilate3x3(inFull)

        val inPrim = if (hasSecondary) normalizeTo32Rows(data.primaryMask, data.width, box) else inFull
        val inPrimCount = if (hasSecondary) popCount(inPrim) else inFullCount
        val inPrimDilated = if (hasSecondary) dilate3x3(inPrim) else inFullDilated

        var bestScore = -1f
        var bestEntry: MapsApkTemplateCatalog.Entry? = null

        for (t in compiled) {
            val fullDice = symmetricDilatedDice(inFull, inFullDilated, inFullCount, t.entry.fullRows, t.fullDilated, t.fullCount)
            val score = if (hasSecondary && inPrimCount >= 8 && t.primaryCount >= 8) {
                val primDice = symmetricDilatedDice(inPrim, inPrimDilated, inPrimCount, t.entry.primaryRows, t.primaryDilated, t.primaryCount)
                0.35f * fullDice + 0.65f * primDice
            } else {
                fullDice
            }
            val isTiePreferTurn = bestEntry != null &&
                kotlin.math.abs(score - bestScore) <= 0.005f &&
                t.entry.name.startsWith("maneuver_turn_normal_") &&
                !bestEntry.name.startsWith("maneuver_turn_normal_")
            if (score > bestScore + 0.005f || isTiePreferTurn || bestEntry == null) {
                bestScore = score
                bestEntry = t.entry
            }
        }

        val winner = bestEntry ?: return null
        if (bestScore < 0.78f) return null

        val code = if (winner.isRoundabout) {
            if (counterClockwise) BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
            else BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
        } else {
            winner.maneuverCode
        }

        val resolvedExit = if (winner.isRoundabout && winner.roundaboutExit in 1..7) {
            val needsMirror = (winner.name.contains("_ccw_") && !counterClockwise) ||
                (winner.name.contains("_cw_") && counterClockwise)
            if (needsMirror) {
                if (winner.name.contains("u_turn")) 7 else 8 - winner.roundaboutExit
            } else {
                winner.roundaboutExit
            }
        } else {
            winner.roundaboutExit
        }

        return ParsedIconManeuver(
            maneuverCode = code,
            roundaboutExit = resolvedExit,
            isRoundabout = winner.isRoundabout,
            confidence = "apk:${winner.name}",
            confidenceScore = bestScore.coerceIn(0f, 0.98f),
            source = "apk:${winner.name}"
        )
    }

    private fun computeBBox(mask: BooleanArray, w: Int, h: Int): IntArray? {
        var minX = w
        var maxX = -1
        var minY = h
        var maxY = -1
        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                if (mask[rowOff + x]) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return if (maxX >= minX) intArrayOf(minX, maxX, minY, maxY) else null
    }

    private fun normalizeTo32Rows(mask: BooleanArray, w: Int, box: IntArray): IntArray {
        val bw = box[1] - box[0] + 1
        val bh = box[3] - box[2] + 1
        val scale = min(28.0 / bw, 28.0 / bh)
        val offX = (32.0 - bw * scale) / 2.0
        val offY = (32.0 - bh * scale) / 2.0
        val rows = IntArray(32)
        for (ny in 0 until 32) {
            val sy = (box[2] + (ny - offY) / scale).roundToInt()
            if (sy < box[2] || sy > box[3]) continue
            val rowOff = sy * w
            var rowBits = 0
            for (nx in 0 until 32) {
                val sx = (box[0] + (nx - offX) / scale).roundToInt()
                if (sx in box[0]..box[1] && mask[rowOff + sx]) {
                    rowBits = rowBits or (1 shl (31 - nx))
                }
            }
            rows[ny] = rowBits
        }
        return rows
    }

    private fun dilate3x3(rows: IntArray): IntArray {
        val out = IntArray(32)
        for (y in 0 until 32) {
            var r = rows[y]
            if (y > 0) r = r or rows[y - 1]
            if (y < 31) r = r or rows[y + 1]
            out[y] = r or (r ushr 1) or (r shl 1)
        }
        return out
    }

    private fun popCount(rows: IntArray): Int {
        var total = 0
        for (r in rows) total += Integer.bitCount(r)
        return total
    }

    private fun symmetricDilatedDice(
        a: IntArray,
        aDil: IntArray,
        aCount: Int,
        b: IntArray,
        bDil: IntArray,
        bCount: Int
    ): Float {
        if (aCount == 0 || bCount == 0) return 0f
        var aInB = 0
        var bInA = 0
        for (y in 0 until 32) {
            aInB += Integer.bitCount(a[y] and bDil[y])
            bInA += Integer.bitCount(b[y] and aDil[y])
        }
        return (aInB + bInA).toFloat() / (aCount + bCount).toFloat()
    }
}
