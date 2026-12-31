package com.custom.ridenavlink

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

data class ParsedIconManeuver(
    val maneuverCode: Byte?,
    val roundaboutExit: Int = 0,
    val isRoundabout: Boolean = false,
    val confidence: String = "none",
    val confidenceScore: Float = 0f,
    val source: String = "none"
)

object GoogleMapsIconParser {

    private const val TAG = "MapsIconParser"

    private fun getParcelableIcon(extras: Bundle, key: String): Icon? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(key, Icon::class.java)
            } else {
                @Suppress("DEPRECATION")
                extras.getParcelable<android.os.Parcelable>(key) as? Icon
            }
        }.getOrNull()
    }

    fun extractManeuverFromNotification(
        notification: Notification,
        extras: Bundle,
        context: Context,
        counterClockwise: Boolean = true
    ): ParsedIconManeuver? {
        val smallIcon: Icon? = notification.smallIcon
        val largeIcon: Icon? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            notification.getLargeIcon()
                ?: getParcelableIcon(extras, Notification.EXTRA_LARGE_ICON_BIG)
                ?: getParcelableIcon(extras, Notification.EXTRA_LARGE_ICON)
                ?: getParcelableIcon(extras, "android.largeIcon")
        } else null

        // 1. Decode via icon resource name (largeIcon first, then smallIcon only if explicit maneuver name)
        if (largeIcon != null) {
            parseResourceName(largeIcon, context, counterClockwise, requireExplicitManeuverName = false)?.let { parsed ->
                Log.d(TAG, "Mapeado por recurso (large): code=${parsed.maneuverCode} exit=${parsed.roundaboutExit} info=${parsed.confidence}")
                return parsed
            }
        }
        if (smallIcon != null) {
            parseResourceName(smallIcon, context, counterClockwise, requireExplicitManeuverName = true)?.let { parsed ->
                Log.d(TAG, "Mapeado por recurso (small): code=${parsed.maneuverCode} exit=${parsed.roundaboutExit} info=${parsed.confidence}")
                return parsed
            }
        }

        // 2. Visual bitmap analysis (arrow geometry, roundabout ring, and exit angle)
        val largeBitmap: Bitmap? = extractBitmapFromNotification(notification, extras, context)
            ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && smallIcon?.type == Icon.TYPE_BITMAP) {
                extractBitmapFromIcon(smallIcon, context)
            } else {
                null
            }

        if (largeBitmap != null) {
            parseBitmapShape(largeBitmap, counterClockwise)?.let { parsed ->
                Log.d(TAG, "Mapeado por bitmap: code=${parsed.maneuverCode} exit=${parsed.roundaboutExit} info=${parsed.confidence}")
                return parsed
            }
        }

        return null
    }

    private fun parseResourceName(
        icon: Icon,
        context: Context,
        counterClockwise: Boolean,
        requireExplicitManeuverName: Boolean = false
    ): ParsedIconManeuver? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
        if (icon.type != Icon.TYPE_RESOURCE) return null

        val resId = icon.resId
        val resPackage = icon.resPackage.ifBlank { "com.google.android.apps.maps" }
        if (resId == 0) return null

        val entryName = runCatching {
            val res = context.packageManager.getResourcesForApplication(resPackage)
            res.getResourceEntryName(resId).lowercase(Locale.US)
        }.getOrNull() ?: return null

        if (requireExplicitManeuverName) {
            val looksLikeManeuverRes = entryName.contains("maneuver") ||
                entryName.contains("da_turn") ||
                entryName.contains("ic_turn") ||
                entryName.contains("roundabout") ||
                entryName.contains("uturn") ||
                entryName.contains("u_turn") ||
                entryName.contains("off_ramp") ||
                entryName.contains("on_ramp") ||
                entryName.contains("fork_") ||
                entryName.contains("merge")
            if (!looksLikeManeuverRes) return null
        }

        Log.d(TAG, "Resource entry name: $entryName")

        val isRoundabout = entryName.contains("roundabout") || entryName.contains("rotary")
        if (isRoundabout) {
            val exit = when {
                entryName.contains("sharp_right") -> 1
                entryName.contains("normal_right") -> 2
                entryName.contains("slight_right") -> 3
                entryName.contains("straight") -> 4
                entryName.contains("slight_left") -> 5
                entryName.contains("normal_left") -> 6
                entryName.contains("sharp_left") || entryName.contains("u_turn") || entryName.contains("uturn") -> 7
                entryName.contains("1") || entryName.contains("first") -> 2
                entryName.contains("2") || entryName.contains("second") -> 4
                entryName.contains("3") || entryName.contains("third") -> 6
                entryName.contains("4") || entryName.contains("fourth") -> 7
                entryName.contains("5") || entryName.contains("fifth") -> 7
                entryName.contains("6") || entryName.contains("sixth") -> 7
                entryName.contains("7") || entryName.contains("seventh") -> 7
                else -> 0
            }
            val explicitClockwise = entryName.contains("cw") && !entryName.contains("ccw") || entryName.contains("horario")
            val code = if (explicitClockwise || !counterClockwise) {
                BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
            } else {
                BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
            }
            return ParsedIconManeuver(
                maneuverCode = code,
                roundaboutExit = exit,
                isRoundabout = true,
                confidence = "res:$entryName",
                confidenceScore = 1.0f,
                source = "res:$entryName"
            )
        }

        val isRamp = entryName.contains("off_ramp") || entryName.contains("on_ramp") || entryName.contains("ramp")
        val code = when {
            entryName.contains("destination") || entryName.contains("flag") || entryName.contains("arrive") -> BajajProtocol.ARROW_DESTINATION_SOLID
            entryName.contains("ferry_train") || entryName.contains("train") -> BajajProtocol.ARROW_FERRY_TRAIN_SOLID
            entryName.contains("ferry") || entryName.contains("boat") -> BajajProtocol.ARROW_FERRY_SOLID
            entryName.contains("u_turn_right") || entryName.contains("uturn_right") -> BajajProtocol.ARROW_UTURN_RIGHT_SOLID
            entryName.contains("u_turn") || entryName.contains("uturn") -> BajajProtocol.ARROW_UTURN_LEFT_SOLID
            entryName.contains("sharp_right") || entryName.contains("sharp_right_turn") -> BajajProtocol.ARROW_SHARP_RIGHT_SOLID
            entryName.contains("slight_right") -> BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID
            entryName.contains("keep_right") -> BajajProtocol.ARROW_KEEP_RIGHT_SOLID
            entryName.contains("fork_right") -> BajajProtocol.ARROW_FORK_RIGHT_SOLID
            entryName.contains("merge") -> BajajProtocol.ARROW_MERGE
            entryName.contains("generic_exit_right") || entryName.contains("ramp_right") || (isRamp && entryName.contains("right")) -> BajajProtocol.ARROW_RAMP_RIGHT_SOLID
            entryName.contains("turn_right") || entryName.contains("right_turn") || entryName.contains("right") -> BajajProtocol.ARROW_RIGHT_SOLID
            entryName.contains("sharp_left") || entryName.contains("sharp_left_turn") -> BajajProtocol.ARROW_SHARP_LEFT_SOLID
            entryName.contains("slight_left") -> BajajProtocol.ARROW_SLIGHT_LEFT_SOLID
            entryName.contains("keep_left") -> BajajProtocol.ARROW_KEEP_LEFT_SOLID
            entryName.contains("fork_left") -> BajajProtocol.ARROW_FORK_LEFT_SOLID
            entryName.contains("generic_exit_left") || entryName.contains("ramp_left") || (isRamp && entryName.contains("left")) -> BajajProtocol.ARROW_RAMP_LEFT_SOLID
            entryName.contains("turn_left") || entryName.contains("left_turn") || entryName.contains("left") -> BajajProtocol.ARROW_LEFT_SOLID
            entryName.contains("fork") -> BajajProtocol.ARROW_FORK_RIGHT_SOLID
            entryName.contains("ramp") -> BajajProtocol.ARROW_RAMP_RIGHT_SOLID
            entryName.contains("straight") || entryName.contains("forward") || entryName.contains("continue") ||
                entryName.contains("depart") || entryName.contains("name_change") -> BajajProtocol.ARROW_STRAIGHT_SOLID
            else -> null
        }

        return if (code != null) {
            ParsedIconManeuver(
                maneuverCode = code,
                confidence = "res:$entryName",
                confidenceScore = 1.0f,
                source = "res:$entryName"
            )
        } else null
    }

    private fun extractBitmapFromNotification(
        notification: Notification,
        extras: Bundle,
        context: Context
    ): Bitmap? {
        val largeIcon = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            notification.getLargeIcon()
        } else null

        // Attempt to fetch as Bitmap with protection against ClassCastException (on Android 10+ extras may hold Icon)
        val keys = listOf(Notification.EXTRA_LARGE_ICON_BIG, Notification.EXTRA_LARGE_ICON, "android.largeIcon")
        for (key in keys) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    extras.getParcelable(key, Bitmap::class.java)?.let { return it }
                    extras.getParcelable(key, Icon::class.java)?.let { ic ->
                        extractBitmapFromIcon(ic, context)?.let { return it }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val parcelable = extras.getParcelable<android.os.Parcelable>(key)
                    if (parcelable is Bitmap) return parcelable
                    if (parcelable is Icon) {
                        extractBitmapFromIcon(parcelable, context)?.let { return it }
                    }
                }
            } catch (_: Exception) {
            }
        }

        extractBitmapFromIcon(largeIcon, context)?.let { return it }
        return extractManeuverBitmapFromRemoteViews(notification, context)
    }

    @Suppress("DEPRECATION")
    private fun extractManeuverBitmapFromRemoteViews(notification: Notification, context: Context): Bitmap? {
        val viewsList = listOfNotNull(notification.bigContentView, notification.contentView)
        if (viewsList.isEmpty()) return null
        val targetContext = runCatching {
            context.createPackageContext("com.google.android.apps.maps", Context.CONTEXT_IGNORE_SECURITY)
        }.getOrElse { context }
        val dummyParent = android.widget.FrameLayout(context)

        fun findBestBitmap(v: android.view.View): Bitmap? {
            if (v is android.widget.ImageView) {
                val drawable = v.drawable
                if (drawable != null) {
                    val w = drawable.intrinsicWidth
                    val h = drawable.intrinsicHeight
                    if (w in 24..256 && h in 24..256 && kotlin.math.abs(w - h) <= maxOf(w, h) / 2) {
                        val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                            drawable.bitmap
                        } else {
                            runCatching {
                                val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                val c = Canvas(b)
                                drawable.setBounds(0, 0, w, h)
                                drawable.draw(c)
                                b
                            }.getOrNull()
                        }
                        if (bmp != null) return bmp
                    }
                }
            } else if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) {
                    findBestBitmap(v.getChildAt(i))?.let { return it }
                }
            }
            return null
        }

        for (rv in viewsList) {
            val found = runCatching {
                val inflated = rv.apply(targetContext, dummyParent)
                findBestBitmap(inflated)
            }.getOrNull()
            if (found != null) return found
        }
        return null
    }

    private fun extractBitmapFromIcon(icon: Icon?, context: Context): Bitmap? {
        if (icon == null) return null
        return try {
            val drawable = icon.loadDrawable(context) ?: return null
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap
            } else {
                val w = drawable.intrinsicWidth.takeIf { it in 8..512 } ?: 64
                val h = drawable.intrinsicHeight.takeIf { it in 8..512 } ?: 64
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, w, h)
                drawable.draw(canvas)
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseBitmapShape(
        bitmap: Bitmap,
        counterClockwise: Boolean
    ): ParsedIconManeuver? {
        if (bitmap.isRecycled) return null
        var swCopy: Bitmap? = null
        val safeBmp = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE) {
                swCopy = bitmap.copy(Bitmap.Config.ARGB_8888, false)
                swCopy ?: return null
            } else {
                bitmap
            }
        } catch (t: Throwable) {
            DebugLogManager.logError("ICON", "HARDWARE bitmap copy failed", t)
            return null
        }

        try {
            val w = safeBmp.width
            val h = safeBmp.height
            if (w < 8 || h < 8) return null

            val step = when {
                w > 192 -> 3
                w > 96 -> 2
                else -> 1
            }

            val gridW = (w + step - 1) / step
            val gridH = (h + step - 1) / step
            val alphaMask = BooleanArray(gridW * gridH)
            val primaryAlphaMask = BooleanArray(gridW * gridH)
            val rawSecondaryAlphaMask = BooleanArray(gridW * gridH)
            var alphaCount = 0
            var primaryAlphaCount = 0
            var totalSampled = 0

            for (gy in 0 until gridH) {
                val y = gy * step
                for (gx in 0 until gridW) {
                    val x = gx * step
                    totalSampled++
                    val pixel = safeBmp.getPixel(x, y)
                    val alpha = (pixel ushr 24) and 0xFF
                    val idx = gy * gridW + gx
                    if (alpha >= 35) {
                        alphaMask[idx] = true
                        alphaCount++
                        if (alpha >= 165) {
                            primaryAlphaMask[idx] = true
                            primaryAlphaCount++
                        } else {
                            rawSecondaryAlphaMask[idx] = true
                        }
                    }
                }
            }

            if (alphaCount < 15) return null

            // Extract dual-tone masks:
            // - primaryMask: solid active route arrow
            // - secondaryMask: faded/dimmed untaken road (Fork, Ramp, Keep, Merge), stripped of 1px AA halo
            val maskData: IconMaskData = if (totalSampled > 0 && alphaCount > totalSampled * 0.72) {
                extractContrastDualMasks(safeBmp, step, gridW, gridH) ?: return null
            } else if (primaryAlphaCount >= 12) {
                val cleanedSecondary = stripAntiAliasingHalo(primaryAlphaMask, rawSecondaryAlphaMask, gridW, gridH)
                IconMaskData(gridW, gridH, primaryAlphaMask, cleanedSecondary)
            } else {
                // Entire icon is uniformly semi-transparent: treat full alpha mask as primary
                IconMaskData(gridW, gridH, alphaMask, BooleanArray(gridW * gridH))
            }

            val fullMask = maskData.fullMask
            var count = 0
            var minX = gridW
            var maxX = 0
            var minY = gridH
            var maxY = 0

            for (gy in 0 until gridH) {
                for (gx in 0 until gridW) {
                    if (fullMask[gy * gridW + gx]) {
                        count++
                        if (gx < minX) minX = gx
                        if (gx > maxX) maxX = gx
                        if (gy < minY) minY = gy
                        if (gy > maxY) maxY = gy
                    }
                }
            }

            if (count < 12) return null
            val boxW = maxX - minX + 1
            val boxH = maxY - minY + 1
            if (boxW < 4 || boxH < 4) return null

            // 0. Official Google Maps APK 32x32 template matching (dual-tone + full silhouette)
            MapsApkTemplateMatcher.match(maskData, counterClockwise)?.let {
                return it
            }

            // 1. Roundabout ring search (fallback for unknown/custom icons)
            if (!IconShapeClassifier.looksLikeDestination(fullMask, gridW, gridH)) {
                detectRoundaboutFromMask(
                    fgMask = fullMask,
                    primaryMask = maskData.primaryMask,
                    gridW = gridW,
                    minX = minX,
                    maxX = maxX,
                    minY = minY,
                    maxY = maxY,
                    counterClockwise = counterClockwise
                )?.let {
                    return it
                }
            }

            // 2. Unified pure-Kotlin classifier: Destination (Pin+Road / Pin), U-Turn, Dual-Tone (Fork/Ramp/Keep/Merge),
            //    and 32x32 Template + Arrow Geometry (Straight, Slight L/R, Turn 90° L/R, Sharp 135° L/R)
            val classified = IconShapeClassifier.classify(maskData) ?: return null
            return ParsedIconManeuver(
                maneuverCode = classified.maneuverCode,
                confidence = if (classified.debugSummary.isNotBlank()) {
                    "${classified.label}(${classified.debugSummary})"
                } else {
                    classified.label
                },
                confidenceScore = classified.confidenceScore,
                source = "bmp:${classified.label}"
            )
        } catch (t: Throwable) {
            DebugLogManager.logError("ICON", "parseBitmapShape failed", t)
            return null
        } finally {
            swCopy?.recycle()
        }
    }

    internal fun stripAntiAliasingHalo(
        primary: BooleanArray,
        secondary: BooleanArray,
        w: Int,
        h: Int
    ): BooleanArray {
        val out = BooleanArray(secondary.size)
        fun isAdjToPrimary(x: Int, y: Int): Boolean {
            if (x > 0 && primary[y * w + (x - 1)]) return true
            if (x + 1 < w && primary[y * w + (x + 1)]) return true
            if (y > 0 && primary[(y - 1) * w + x]) return true
            if (y + 1 < h && primary[(y + 1) * w + x]) return true
            return false
        }

        for (y in 0 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                if (!secondary[idx]) continue
                if (!isAdjToPrimary(x, y)) {
                    out[idx] = true
                    continue
                }
                // Keep secondary pixel adjacent to primary only if it connects to >= 2 non-halo secondary neighbors
                var coreNeighbors = 0
                for (dy in -1..1) {
                    val ny = y + dy
                    if (ny !in 0 until h) continue
                    for (dx in -1..1) {
                        if (dx == 0 && dy == 0) continue
                        val nx = x + dx
                        if (nx !in 0 until w) continue
                        val nIdx = ny * w + nx
                        if (secondary[nIdx] && !isAdjToPrimary(nx, ny)) {
                            coreNeighbors++
                        }
                    }
                }
                if (coreNeighbors >= 2) {
                    out[idx] = true
                }
            }
        }
        return out
    }

    internal fun extractContrastMasksFromPixels(
        argb: IntArray,
        gridW: Int,
        gridH: Int
    ): IconMaskData? {
        if (gridW <= 0 || gridH <= 0 || argb.size < gridW * gridH) return null

        val binCounts = IntArray(16)
        val binLumaSum = LongArray(16)
        for (pixel in argb) {
            val alpha = (pixel ushr 24) and 0xFF
            if (alpha >= 200) {
                val luma = pixelLuma(pixel).coerceIn(0, 255)
                val bin = (luma ushr 4).coerceIn(0, 15)
                binCounts[bin]++
                binLumaSum[bin] += luma.toLong()
            }
        }

        var bestBin = -1
        var bestCount = 0
        for (b in 0..15) {
            if (binCounts[b] > bestCount) {
                bestCount = binCounts[b]
                bestBin = b
            }
        }
        if (bestBin < 0 || bestCount == 0) return null
        val bgLuma = (binLumaSum[bestBin] / bestCount).toInt()

        val diffs = IntArray(gridW * gridH)
        var maxDiff = 0
        for (i in 0 until (gridW * gridH)) {
            val pixel = argb[i]
            val alpha = (pixel ushr 24) and 0xFF
            if (alpha >= 230) {
                val d = abs(pixelLuma(pixel) - bgLuma)
                diffs[i] = d
                if (d > maxDiff) maxDiff = d
            }
        }
        if (maxDiff < 50) return null

        val primaryThresh = maxOf(50, (maxDiff * 0.62).toInt())
        val secondaryThresh = maxOf(24, (maxDiff * 0.28).toInt())
        val primary = BooleanArray(gridW * gridH)
        val rawSecondary = BooleanArray(gridW * gridH)
        var primCount = 0
        var secCount = 0

        for (i in diffs.indices) {
            val d = diffs[i]
            if (d >= primaryThresh) {
                primary[i] = true
                primCount++
            } else if (d >= secondaryThresh) {
                rawSecondary[i] = true
                secCount++
            }
        }

        val totalFg = primCount + secCount
        val total = gridW * gridH
        if (totalFg !in 15..(total * 0.68).toInt()) return null
        return if (primCount >= 12) {
            val cleanedSecondary = stripAntiAliasingHalo(primary, rawSecondary, gridW, gridH)
            IconMaskData(gridW, gridH, primary, cleanedSecondary)
        } else {
            val combined = BooleanArray(gridW * gridH) { i -> primary[i] || rawSecondary[i] }
            IconMaskData(gridW, gridH, combined, BooleanArray(gridW * gridH))
        }
    }

    private fun extractContrastDualMasks(
        bitmap: Bitmap,
        step: Int,
        gridW: Int,
        gridH: Int
    ): IconMaskData? {
        val argb = IntArray(gridW * gridH)
        for (gy in 0 until gridH) {
            val y = gy * step
            val rowOff = gy * gridW
            for (gx in 0 until gridW) {
                argb[rowOff + gx] = bitmap.getPixel(gx * step, y)
            }
        }
        return extractContrastMasksFromPixels(argb, gridW, gridH)
    }

    private fun pixelLuma(pixel: Int): Int {
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

    internal fun detectRoundaboutFromMask(
        fgMask: BooleanArray,
        primaryMask: BooleanArray = fgMask,
        gridW: Int,
        minX: Int,
        maxX: Int,
        minY: Int,
        maxY: Int,
        counterClockwise: Boolean
    ): ParsedIconManeuver? {
        val boxW = maxX - minX + 1
        val boxH = maxY - minY + 1
        val baseSize = minOf(boxW, boxH).toDouble()
        if (baseSize < 8.0) return null

        val midX = (minX + maxX) / 2.0
        val midY = (minY + maxY) / 2.0

        var bestScore = -1.0
        var bestCx = midX
        var bestCy = midY
        var bestR = baseSize * 0.28

        val centerOffsets = doubleArrayOf(-0.24, -0.14, -0.05, 0.05, 0.14, 0.24)
        val radiusFractions = doubleArrayOf(0.18, 0.24, 0.30, 0.36)

        for (ox in centerOffsets) {
            val candCx = midX + ox * boxW
            for (oy in centerOffsets) {
                val candCy = midY + oy * boxH
                for (rf in radiusFractions) {
                    val r = baseSize * rf
                    val innerR = r * 0.52
                    val ringMinR = r * 0.72
                    val ringMaxR = r * 1.28

                    var coreHit = 0
                    var coreTotal = 0
                    var ringHit = 0
                    val octantHits = IntArray(8)

                    val y0 = (candCy - ringMaxR).toInt().coerceAtLeast(minY)
                    val y1 = (candCy + ringMaxR).toInt().coerceAtMost(maxY)
                    val x0 = (candCx - ringMaxR).toInt().coerceAtLeast(minX)
                    val x1 = (candCx + ringMaxR).toInt().coerceAtMost(maxX)

                    for (gy in y0..y1) {
                        for (gx in x0..x1) {
                            val dx = gx - candCx
                            val dy = gy - candCy
                            val dist = sqrt(dx * dx + dy * dy)
                            val active = fgMask[gy * gridW + gx]
                            if (dist <= innerR) {
                                coreTotal++
                                if (active) coreHit++
                            } else if (dist in ringMinR..ringMaxR && active) {
                                ringHit++
                                val angle = (Math.toDegrees(atan2(dx, -dy)) + 360.0) % 360.0
                                val oct = (angle / 45.0).toInt().coerceIn(0, 7)
                                octantHits[oct]++
                            }
                        }
                    }

                    val minRingHit = maxOf(12, (r * 2.2).toInt())
                    if (coreTotal == 0 || ringHit < minRingHit) continue
                    val coreDensity = coreHit.toDouble() / coreTotal
                    val coveredOctants = octantHits.count { it >= 1 }
                    val strongOctants = octantHits.count { it >= 2 }
                    val centered = abs(candCx - midX) <= boxW * 0.24
                    if (centered && coreDensity <= 0.16 && coveredOctants >= 7 && (r < 8.0 || strongOctants >= 5)) {
                        // Ray-cast 8 directions from (candCx, candCy) to ensure the ring actually encloses its center
                        var rayHits = 0
                        for (dir in 0 until 8) {
                            val rad = dir * (Math.PI / 4.0)
                            val cosA = kotlin.math.cos(rad)
                            val sinA = kotlin.math.sin(rad)
                            var hit = false
                            var distStep = r * 0.45
                            val maxRay = r * 1.45
                            while (distStep <= maxRay) {
                                val rx = (candCx + cosA * distStep).toInt()
                                val ry = (candCy + sinA * distStep).toInt()
                                if (rx in minX..maxX && ry in minY..maxY && fgMask[ry * gridW + rx]) {
                                    hit = true
                                    break
                                }
                                distStep += 0.75
                            }
                            if (hit) rayHits++
                        }
                        if (rayHits < 8) continue

                        val score = coveredOctants * 100.0 + ringHit - coreHit * 3.0
                        if (score > bestScore) {
                            bestScore = score
                            bestCx = candCx
                            bestCy = candCy
                            bestR = r
                        }
                    }
                }
            }
        }

        if (bestScore < 0.0) return null

        // Compute 7-spoke angular position (every 45°, excluding bottom entry stem at 160°..200°)
        // Matches Bajaj cluster LCD 7-arrow wheel:
        // RHT ('U'): 1=135°(4:30), 2=90°(3:00), 3=45°(1:30), 4=0°(12:00), 5=315°(10:30), 6=270°(9:00), 7=225°(7:30)
        // LHT ('N'): 1=225°(7:30), 2=270°(9:00), 3=315°(10:30), 4=0°(12:00), 5=45°(1:30), 6=90°(3:00), 7=135°(4:30)
        val exitMinR = bestR * 1.32
        val sectorWeight = DoubleArray(7) // index 0..6 => 135°, 90°, 45°, 0°, 315°, 270°, 225°
        var totalExitPixels = 0
        var stemHits = 0

        fun accumulateExitPixels(mask: BooleanArray): Int {
            var count = 0
            stemHits = 0
            sectorWeight.fill(0.0)
            for (gy in minY..maxY) {
                for (gx in minX..maxX) {
                    if (!mask[gy * gridW + gx]) continue
                    val dx = gx - bestCx
                    val dy = gy - bestCy
                    val dist = sqrt(dx * dx + dy * dy)
                    val angleDeg = (Math.toDegrees(atan2(dx, -dy)) + 360.0) % 360.0
                    if (dist > bestR * 1.35 && angleDeg in 160.0..200.0) {
                        stemHits++
                        continue
                    }
                    if (dist > exitMinR) {
                        // Exclude the vertical entry stem directly below the ring (160..200 deg)
                        if (angleDeg in 160.0..200.0) continue
                        val weight = (dist - exitMinR) + 1.0
                        val sectorIdx = when {
                            angleDeg >= 112.5 && angleDeg < 160.0 -> 0 // 135° (bottom-right)
                            angleDeg >= 67.5 && angleDeg < 112.5 -> 1  // 90°  (right)
                            angleDeg >= 22.5 && angleDeg < 67.5 -> 2   // 45°  (top-right)
                            angleDeg >= 337.5 || angleDeg < 22.5 -> 3  // 0°   (straight)
                            angleDeg >= 292.5 && angleDeg < 337.5 -> 4 // 315° (top-left)
                            angleDeg >= 247.5 && angleDeg < 292.5 -> 5 // 270° (left)
                            else -> 6                                   // 225° (bottom-left)
                        }
                        sectorWeight[sectorIdx] += weight
                        count++
                    }
                }
            }
            return count
        }

        totalExitPixels = accumulateExitPixels(primaryMask)
        if (totalExitPixels < 3 && primaryMask !== fgMask) {
            totalExitPixels = accumulateExitPixels(fgMask)
        }
        if (stemHits < 2) {
            return null
        }

        val inferredExit = if (totalExitPixels < 3) {
            4 // default: 12:00 straight ahead
        } else {
            var bestSector = 3
            var bestWeight = -1.0
            for (i in 0..6) {
                if (sectorWeight[i] > bestWeight) {
                    bestWeight = sectorWeight[i]
                    bestSector = i
                }
            }
            if (counterClockwise) {
                bestSector + 1 // 1..7 counter-clockwise from 135°
            } else {
                7 - bestSector // 1..7 clockwise from 225°
            }
        }

        val code = if (counterClockwise) {
            BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
        } else {
            BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
        }

        return ParsedIconManeuver(
            maneuverCode = code,
            roundaboutExit = inferredExit,
            isRoundabout = true,
            confidence = "bitmap:roundabout:pos$inferredExit",
            confidenceScore = 0.80f,
            source = "bmp:roundabout:pos$inferredExit"
        )
    }
}
