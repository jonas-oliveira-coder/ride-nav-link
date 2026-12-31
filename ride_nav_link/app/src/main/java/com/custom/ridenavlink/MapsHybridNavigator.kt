package com.custom.ridenavlink

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class HybridNavOutput(
    val isActive: Boolean,
    val distanceMeters: Int,
    val totalDistanceMeters: Int,
    val maneuverCode: Byte,
    val solidManeuverCode: Byte,
    val streetText: String,
    val roundaboutExit: Int,
    val etaSeconds: Int,
    val etaHours: Int,
    val etaMinutes: Int,
    val isAm: Boolean?,
    val sourceLabel: String,
    val gpsActive: Boolean,
    val gpsAccuracyMeters: Int?,
    val isArrived: Boolean
)

@SuppressLint("MissingPermission")
class MapsHybridNavigator(
    private val context: Context,
    private val mainHandler: Handler,
    private val onOutput: (HybridNavOutput) -> Unit,
    private val onAutoStopped: () -> Unit,
    private val onGpsTrackingChanged: (Boolean) -> Unit
) {

    internal data class SameManeuverAnchorResult(
        val anchorTurnMeters: Int,
        val anchorTotalMeters: Int,
        val traveledSinceAnchorMeters: Double
    )

    companion object {
        private const val ARRIVAL_HOLD_DURATION_MS = 20_000L
        private const val ARRIVAL_POST_CLEAR_MIN_MS = 12_000L
        private const val FINAL_LEG_TIMEOUT_MS = 45_000L
        private const val RECENT_DESTINATION_MEMORY_MS = 90_000L

        internal fun cleanDestinationLabel(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            return trimmed.replace("^(?:em|no|na|at|in)\\s+".toRegex(RegexOption.IGNORE_CASE), "")
                .trim()
                .ifBlank { trimmed }
        }

        internal fun resolveSameManeuverAnchor(
            anchorTurnMeters: Int,
            traveledSinceAnchorMeters: Double,
            currentInterpolatedTurn: Int,
            currentInterpolatedTotal: Int,
            parsedDistanceMeters: Int,
            parsedTotalDistanceMeters: Int,
            isTurnDistanceExact: Boolean,
            hasValidEtd: Boolean
        ): SameManeuverAnchorResult {
            fun resolveEtd(turnForFloor: Int): Int {
                if (!hasValidEtd) return -1
                val incoming = max(turnForFloor, parsedTotalDistanceMeters)
                return if (currentInterpolatedTotal >= 0) minOf(currentInterpolatedTotal, incoming) else incoming
            }

            if (!isTurnDistanceExact) {
                return SameManeuverAnchorResult(
                    anchorTurnMeters = anchorTurnMeters,
                    anchorTotalMeters = resolveEtd(currentInterpolatedTurn),
                    traveledSinceAnchorMeters = traveledSinceAnchorMeters
                )
            }

            if (parsedDistanceMeters == anchorTurnMeters) {
                return SameManeuverAnchorResult(
                    anchorTurnMeters = anchorTurnMeters,
                    anchorTotalMeters = resolveEtd(currentInterpolatedTurn),
                    traveledSinceAnchorMeters = traveledSinceAnchorMeters
                )
            }

            if (parsedDistanceMeters > currentInterpolatedTurn) {
                val diff = parsedDistanceMeters - currentInterpolatedTurn
                if (parsedDistanceMeters <= anchorTurnMeters + 50 && diff in 1..60) {
                    return SameManeuverAnchorResult(
                        anchorTurnMeters = parsedDistanceMeters,
                        anchorTotalMeters = resolveEtd(currentInterpolatedTurn),
                        traveledSinceAnchorMeters = diff.toDouble()
                    )
                }
            }

            return SameManeuverAnchorResult(
                anchorTurnMeters = parsedDistanceMeters,
                anchorTotalMeters = if (hasValidEtd) max(parsedDistanceMeters, parsedTotalDistanceMeters) else -1,
                traveledSinceAnchorMeters = 0.0
            )
        }
    }

    private var activeProvider: NavProvider = NavProvider.GOOGLE_MAPS
    private var isNavigating = false
    private var isArrivedState = false
    private var isRerouting = false
    private var arrivalEnteredMs = 0L
    private var lastDestinationSeenMs = 0L
    private var lastDestinationStreet = ""
    private var isApproachingDestination = false
    private var isFinalLegGpsOnly = false

    private var anchorTurnMeters = 0
    private var anchorTotalMeters = 0
    private var anchorHasValidEtd = false
    private var anchorSolidManeuver = BajajProtocol.ARROW_STRAIGHT_SOLID
    private var anchorStreetText = "Google Maps"
    private var anchorStreetNorm = ""
    private var anchorRoundaboutExit = 0
    private var anchorEtaSeconds = -1
    private var anchorEtaHours = -1
    private var anchorEtaMinutes = -1
    private var anchorIsAm: Boolean? = null
    private var anchorTimeMs = 0L

    private var traveledSinceAnchorMeters = 0.0
    private var lastEmittedTurnMeters = -1
    private var lastEmittedManeuver: Byte = 0

    private val locationManager: LocationManager? by lazy {
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    }
    private var isTrackingGps = false
    private var lastFixLocation: Location? = null
    private var lastGpsFixTimeMs = 0L
    private var lastAnyFixTimeMs = 0L
    private var lastAccuracyMeters: Int? = null

    private val arrivalHoldRunnable = Runnable {
        if (isNavigating && isArrivedState) {
            stopAndNotify()
        }
    }

    private val finalLegTimeoutRunnable = Runnable {
        if (isNavigating && isFinalLegGpsOnly && !isArrivedState) {
            enterArrivalState(activeProvider, lastDestinationStreet.ifBlank { "Você chegou ao destino" }, null)
        }
    }

    private val gpsListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            handleLocationFix(location, fromGps = true)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    private val fallbackListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            val now = System.currentTimeMillis()
            // Only use fallback provider (Fused/Network) if dedicated GPS has no fix for > 3.5s
            if (now - lastGpsFixTimeMs > 3500L) {
                handleLocationFix(location, fromGps = false)
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun isGpsActivelyRefining(): Boolean {
        if (!isNavigating || isArrivedState || !isTrackingGps) return false
        return (System.currentTimeMillis() - lastAnyFixTimeMs) <= 12_000L
    }

    fun getLastAccuracyMeters(): Int? = if (isGpsActivelyRefining()) lastAccuracyMeters else null

    private fun enterArrivalState(provider: NavProvider, displayText: String, parsed: ParsedMapsNavigation? = null) {
        val now = System.currentTimeMillis()
        val alreadyArrived = isNavigating && isArrivedState && activeProvider == provider
        activeProvider = provider
        isNavigating = true
        isArrivedState = true
        isRerouting = false
        isFinalLegGpsOnly = false
        anchorHasValidEtd = false
        mainHandler.removeCallbacks(finalLegTimeoutRunnable)
        if (!alreadyArrived) {
            arrivalEnteredMs = now
        }
        anchorTurnMeters = 0
        anchorTotalMeters = 0
        anchorHasValidEtd = true
        anchorSolidManeuver = BajajProtocol.ARROW_DESTINATION_SOLID
        anchorStreetText = displayText.ifBlank { "Você chegou ao destino" }
        anchorStreetNorm = normalizeStreet(anchorStreetText)
        anchorRoundaboutExit = 0
        anchorEtaSeconds = 0
        if (parsed != null) {
            anchorEtaHours = parsed.etaHours
            anchorEtaMinutes = parsed.etaMinutes
            anchorIsAm = parsed.isAm
        }
        anchorTimeMs = now
        traveledSinceAnchorMeters = 0.0
        stopLocationUpdates()
        DebugLogManager.log(
            "NAV",
            "Arrival entered: street='$anchorStreetText' provider=${provider.name} already=$alreadyArrived"
        )
        if (!alreadyArrived) {
            mainHandler.removeCallbacks(arrivalHoldRunnable)
            mainHandler.postDelayed(arrivalHoldRunnable, ARRIVAL_HOLD_DURATION_MS)
        }
        emitCurrentOutput()
    }

    fun onMapsAnchorUpdate(parsed: ParsedMapsNavigation, provider: NavProvider = NavProvider.GOOGLE_MAPS) {
        val now = System.currentTimeMillis()

        if (parsed.isArrival) {
            enterArrivalState(provider, parsed.displayStreetText, parsed)
            return
        }

        // Prevent exiting arrival state due to residual end-of-route or ambient post-arrival notifications
        if (isNavigating && isArrivedState && provider == activeProvider) {
            val withinGuard = (now - arrivalEnteredMs) < 20_000L
            val isResidualDest = parsed.solidManeuverCode == BajajProtocol.ARROW_DESTINATION_SOLID &&
                parsed.distanceMeters <= 45
            if (withinGuard && (isResidualDest || parsed.isAmbientStatusOnly)) {
                return
            }
        }

        mainHandler.removeCallbacks(arrivalHoldRunnable)
        mainHandler.removeCallbacks(finalLegTimeoutRunnable)
        isFinalLegGpsOnly = false

        val wasNavigating = isNavigating
        val sameProvider = (provider == activeProvider)
        if (!sameProvider) {
            lastFixLocation = null
            traveledSinceAnchorMeters = 0.0
            lastDestinationSeenMs = 0L
            lastDestinationStreet = ""
        }
        activeProvider = provider

        val currentInterpolatedTurn = currentInterpolatedTurnMeters()
        val currentInterpolatedTotal = currentInterpolatedTotalMeters(currentInterpolatedTurn)

        val cleanedLabel = cleanDestinationLabel(parsed.displayStreetText)
        if (parsed.isApproachingDestination || parsed.solidManeuverCode == BajajProtocol.ARROW_DESTINATION_SOLID) {
            isApproachingDestination = true
            lastDestinationSeenMs = now
            if (cleanedLabel.isNotBlank() &&
                !cleanedLabel.equals("Chegando", ignoreCase = true) &&
                !cleanedLabel.equals("Google Maps", ignoreCase = true)
            ) {
                if (lastDestinationStreet.isBlank() ||
                    cleanedLabel.length >= lastDestinationStreet.length ||
                    !cleanedLabel.equals("Casa", ignoreCase = true)
                ) {
                    lastDestinationStreet = cleanedLabel
                }
            }
        } else if (
            parsed.isRerouting ||
            parsed.solidManeuverCode != BajajProtocol.ARROW_STRAIGHT_SOLID ||
            parsed.distanceMeters > 250 ||
            (wasNavigating && anchorHasValidEtd && currentInterpolatedTotal >= 0 && parsed.totalDistanceMeters > currentInterpolatedTotal + 250)
        ) {
            isApproachingDestination = false
        }

        val effectiveStreetText = when {
            isApproachingDestination && lastDestinationStreet.isNotBlank() &&
                (cleanedLabel.isBlank() || cleanedLabel.equals("Chegando", ignoreCase = true) ||
                    cleanedLabel.equals("Casa", ignoreCase = true)) -> lastDestinationStreet
            cleanedLabel.isNotBlank() -> cleanedLabel
            else -> parsed.displayStreetText
        }
        val newStreetNorm = normalizeStreet(effectiveStreetText)
        val effectiveSolidManeuver = if (
            isApproachingDestination &&
            !parsed.isRerouting &&
            (parsed.solidManeuverCode == BajajProtocol.ARROW_STRAIGHT_SOLID ||
                parsed.solidManeuverCode == BajajProtocol.ARROW_DESTINATION_SOLID)
        ) {
            if (parsed.distanceMeters > 45) BajajProtocol.ARROW_STRAIGHT_SOLID else BajajProtocol.ARROW_DESTINATION_SOLID
        } else {
            parsed.solidManeuverCode
        }
        val continuingDestinationApproach = wasNavigating &&
            sameProvider &&
            !isArrivedState &&
            isApproachingDestination &&
            parsed.isApproachingDestination &&
            !parsed.isTurnDistanceExact
        val sameManeuver = wasNavigating &&
            sameProvider &&
            !isArrivedState &&
            effectiveSolidManeuver == anchorSolidManeuver &&
            (newStreetNorm == anchorStreetNorm || newStreetNorm.isEmpty() || anchorStreetNorm.isEmpty())

        isNavigating = true
        isArrivedState = false
        isRerouting = parsed.isRerouting
        anchorSolidManeuver = effectiveSolidManeuver
        if (effectiveStreetText.isNotBlank()) {
            anchorStreetText = effectiveStreetText
            anchorStreetNorm = newStreetNorm
        }
        anchorRoundaboutExit = parsed.roundaboutExit
        anchorEtaSeconds = parsed.etaSeconds
        anchorEtaHours = parsed.etaHours
        anchorEtaMinutes = parsed.etaMinutes
        anchorIsAm = parsed.isAm
        anchorTimeMs = now

        anchorHasValidEtd = parsed.hasRealTotalDistance && parsed.totalDistanceMeters >= 0
        if (!wasNavigating || (!sameManeuver && !continuingDestinationApproach) || parsed.isRerouting) {
            anchorTurnMeters = parsed.distanceMeters
            anchorTotalMeters = if (anchorHasValidEtd) max(parsed.distanceMeters, parsed.totalDistanceMeters) else -1
            traveledSinceAnchorMeters = 0.0
        } else {
            val resolved = resolveSameManeuverAnchor(
                anchorTurnMeters = anchorTurnMeters,
                traveledSinceAnchorMeters = traveledSinceAnchorMeters,
                currentInterpolatedTurn = currentInterpolatedTurn,
                currentInterpolatedTotal = currentInterpolatedTotal,
                parsedDistanceMeters = parsed.distanceMeters,
                parsedTotalDistanceMeters = parsed.totalDistanceMeters,
                isTurnDistanceExact = parsed.isTurnDistanceExact,
                hasValidEtd = anchorHasValidEtd
            )
            anchorTurnMeters = resolved.anchorTurnMeters
            anchorTotalMeters = resolved.anchorTotalMeters
            traveledSinceAnchorMeters = resolved.traveledSinceAnchorMeters
        }

        // Keep GPS tracking active while navigating so distance counts down smoothly between Maps notification updates
        ensureLocationUpdates()

        DebugLogManager.log(
            "NAV",
            "Anchor update: code=${effectiveSolidManeuver.toInt().toChar()} dist=${anchorTurnMeters}m etd=${anchorTotalMeters}m validEtd=$anchorHasValidEtd exit=$anchorRoundaboutExit arriving=$isApproachingDestination reroute=$isRerouting street='$anchorStreetText'"
        )
        emitCurrentOutput()
    }

    fun onMapsNotificationCleared() {
        if (!isNavigating) return

        val now = System.currentTimeMillis()
        if (isArrivedState) {
            val elapsed = (now - arrivalEnteredMs).coerceAtLeast(0L)
            val remaining = max(ARRIVAL_POST_CLEAR_MIN_MS, ARRIVAL_HOLD_DURATION_MS - elapsed)
                .coerceAtMost(ARRIVAL_HOLD_DURATION_MS)
            mainHandler.removeCallbacks(arrivalHoldRunnable)
            mainHandler.postDelayed(arrivalHoldRunnable, remaining)
            return
        }

        val currentTurn = currentInterpolatedTurnMeters()
        val currentTotal = currentInterpolatedTotalMeters(currentTurn)
        val recentlySawDestination = lastDestinationSeenMs > 0L &&
            (now - lastDestinationSeenMs) <= RECENT_DESTINATION_MEMORY_MS
        val arrivalLabel = lastDestinationStreet
            .ifBlank { anchorStreetText.takeIf { it.isNotBlank() && !it.equals("Google Maps", ignoreCase = true) } ?: "" }
            .ifBlank { "Você chegou ao destino" }
        val nearStraightOrDest = currentTurn in 13..120 &&
            (anchorSolidManeuver == BajajProtocol.ARROW_STRAIGHT_SOLID ||
                anchorSolidManeuver == BajajProtocol.ARROW_DESTINATION_SOLID)

        when {
            (isApproachingDestination || recentlySawDestination) &&
                ((anchorHasValidEtd && currentTotal in 0..10) || currentTurn <= 10) -> {
                DebugLogManager.log("NAV", "Notification cleared -> enterArrival (turn=${currentTurn}m total=${currentTotal}m)")
                enterArrivalState(activeProvider, arrivalLabel, null)
            }
            ((isApproachingDestination || recentlySawDestination) &&
                (currentTurn in 11..350 || (anchorHasValidEtd && currentTotal in 11..350))) ||
                nearStraightOrDest -> {
                DebugLogManager.log("NAV", "Notification cleared -> finalLegGpsOnly (turn=${currentTurn}m total=${currentTotal}m)")
                isFinalLegGpsOnly = true
                isApproachingDestination = true
                anchorTurnMeters = currentTurn
                anchorStreetText = arrivalLabel
                anchorStreetNorm = normalizeStreet(arrivalLabel)
                traveledSinceAnchorMeters = 0.0
                anchorSolidManeuver = if (currentTurn <= 45) BajajProtocol.ARROW_DESTINATION_SOLID else BajajProtocol.ARROW_STRAIGHT_SOLID
                mainHandler.removeCallbacks(finalLegTimeoutRunnable)
                mainHandler.postDelayed(finalLegTimeoutRunnable, FINAL_LEG_TIMEOUT_MS)
                ensureLocationUpdates()
                emitCurrentOutput()
            }
            else -> {
                DebugLogManager.log("NAV", "Notification cleared -> stopAndNotify (turn=${currentTurn}m total=${currentTotal}m)")
                stopAndNotify()
            }
        }
    }

    fun reset() {
        mainHandler.removeCallbacks(arrivalHoldRunnable)
        mainHandler.removeCallbacks(finalLegTimeoutRunnable)
        isNavigating = false
        isArrivedState = false
        isRerouting = false
        isFinalLegGpsOnly = false
        anchorHasValidEtd = false
        arrivalEnteredMs = 0L
        lastDestinationSeenMs = 0L
        lastDestinationStreet = ""
        isApproachingDestination = false
        traveledSinceAnchorMeters = 0.0
        lastEmittedTurnMeters = -1
        lastEmittedManeuver = 0
        lastFixLocation = null
        lastGpsFixTimeMs = 0L
        lastAnyFixTimeMs = 0L
        lastAccuracyMeters = null
        stopLocationUpdates()
    }

    private fun stopAndNotify() {
        reset()
        onAutoStopped()
    }

    private fun handleLocationFix(location: Location, fromGps: Boolean) {
        if (!isNavigating || isArrivedState) return

        val now = System.currentTimeMillis()
        val prevAnyFixMs = lastAnyFixTimeMs
        val isNearTurn = currentInterpolatedTurnMeters() <= 120
        val maxAccuracy = if (isNearTurn) 35f else 25f
        // Filter poor accuracy fixes if recent signal is available, eliminating urban GPS jitter
        if (location.hasAccuracy() && location.accuracy > maxAccuracy && (now - prevAnyFixMs) < 8_000L) {
            return
        }

        if (fromGps) {
            lastGpsFixTimeMs = now
        }
        lastAnyFixTimeMs = now
        lastAccuracyMeters = if (location.hasAccuracy()) location.accuracy.roundToInt() else null

        if (isRerouting) {
            lastFixLocation = location
            return
        }

        val prev = lastFixLocation
        if (prev == null) {
            lastFixLocation = location
            emitCurrentOutput()
            return
        }

        val dtMs = (location.time - prev.time).let { if (it in 50L..10_000L) it else (now - prevAnyFixMs).coerceIn(250L, 4000L) }
        val dtSec = dtMs / 1000.0
        val rawStep = prev.distanceTo(location).toDouble()

        // Discard unrealistic GPS jumps (> 234 km/h)
        if (dtSec > 0.0 && (rawStep / dtSec) > 65.0) {
            lastFixLocation = location
            return
        }

        val hasValidSpeed = location.hasSpeed() && location.speed >= 0.4f
        val effectiveSpeed: Double = if (hasValidSpeed) location.speed.toDouble() else (rawStep / dtSec)
        val accMeters = (location.accuracy.takeIf { it > 0f } ?: 10f).toDouble()
        val scaledAcc = accMeters * if (isNearTurn) 0.12 else 0.2
        val minStep = if (isNearTurn) {
            scaledAcc.coerceIn(1.0, 2.5)
        } else {
            scaledAcc.coerceIn(2.0, 6.0)
        }
        val minSpeed = if (isNearTurn) 0.4 else 0.8

        // If motorcycle is stopped or idling, do not consume meters on noise
        if (effectiveSpeed < minSpeed || rawStep < minStep) {
            return
        }

        // Bounded speed projection: use direct physical velocity to mitigate 15m-30m lateral GPS drift
        val stepMeters = if (hasValidSpeed && dtSec >= 0.25 && dtSec <= 4.0) {
            val speedDist: Double = effectiveSpeed * dtSec
            val lower = speedDist * 0.7
            val upper = speedDist * 1.3
            if (rawStep < lower) lower else if (rawStep > upper) upper else rawStep
        } else {
            rawStep
        }

        lastFixLocation = location
        traveledSinceAnchorMeters += stepMeters

        val newTurn = currentInterpolatedTurnMeters()
        val newTotal = currentInterpolatedTotalMeters(newTurn)
        if (isFinalLegGpsOnly && (anchorTurnMeters > 0 || (anchorHasValidEtd && anchorTotalMeters > 0)) &&
            (newTurn <= 8 || (anchorHasValidEtd && newTotal in 0..8))
        ) {
            enterArrivalState(activeProvider, lastDestinationStreet.ifBlank { "Você chegou ao destino" }, null)
            return
        }

        val newCode = BajajProtocol.maneuverForDistance(anchorSolidManeuver, newTurn)
        if (newTurn != lastEmittedTurnMeters || newCode != lastEmittedManeuver) {
            emitCurrentOutput()
        }
    }

    private fun currentInterpolatedTurnMeters(): Int {
        if (!isNavigating || isArrivedState) return 0
        return (anchorTurnMeters - traveledSinceAnchorMeters).roundToInt().coerceAtLeast(0)
    }

    private fun currentInterpolatedTotalMeters(turnMeters: Int): Int {
        if (!isNavigating || isArrivedState) return 0
        if (!anchorHasValidEtd || anchorTotalMeters < 0) return -1
        return (anchorTotalMeters - traveledSinceAnchorMeters).roundToInt().coerceAtLeast(turnMeters)
    }

    private fun emitCurrentOutput() {
        if (!isNavigating) return

        val turnMeters = if (isArrivedState) 0 else currentInterpolatedTurnMeters()
        val totalMeters = if (isArrivedState) 0 else currentInterpolatedTotalMeters(turnMeters)
        val maneuverCode = when {
            isArrivedState -> BajajProtocol.ARROW_DESTINATION_BLINK
            isApproachingDestination -> when {
                turnMeters <= 35 -> BajajProtocol.ARROW_DESTINATION_BLINK
                turnMeters <= 45 -> BajajProtocol.ARROW_DESTINATION_SOLID
                else -> BajajProtocol.ARROW_STRAIGHT_SOLID
            }
            turnMeters > 3000 && BajajProtocol.toSolidCode(anchorSolidManeuver) != BajajProtocol.ARROW_DESTINATION_SOLID ->
                BajajProtocol.ARROW_STRAIGHT_SOLID
            else -> BajajProtocol.maneuverForDistance(anchorSolidManeuver, turnMeters)
        }

        val elapsedSec = if (anchorTimeMs > 0L) {
            ((System.currentTimeMillis() - anchorTimeMs) / 1000L).toInt().coerceAtLeast(0)
        } else 0
        val adjustedEtaSec = if (isArrivedState) {
            0
        } else if (anchorEtaSeconds >= 0) {
            (anchorEtaSeconds - elapsedSec).coerceAtLeast(0)
        } else {
            -1
        }

        val gpsRefining = isGpsActivelyRefining()
        lastEmittedTurnMeters = turnMeters
        lastEmittedManeuver = maneuverCode

        onOutput(
            HybridNavOutput(
                isActive = true,
                distanceMeters = turnMeters,
                totalDistanceMeters = totalMeters,
                maneuverCode = maneuverCode,
                solidManeuverCode = anchorSolidManeuver,
                streetText = anchorStreetText,
                roundaboutExit = anchorRoundaboutExit,
                etaSeconds = adjustedEtaSec,
                etaHours = anchorEtaHours,
                etaMinutes = anchorEtaMinutes,
                isAm = anchorIsAm,
                sourceLabel = if (gpsRefining) activeProvider.hybridDisplayName else activeProvider.displayName,
                gpsActive = gpsRefining,
                gpsAccuracyMeters = getLastAccuracyMeters(),
                isArrived = isArrivedState
            )
        )
    }

    private fun hasLocationPermission(): Boolean {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun ensureLocationUpdates() {
        if (isTrackingGps || !hasLocationPermission()) return
        val lm = locationManager ?: return

        try {
            var registeredAny = false
            val providers = lm.allProviders
            val gpsAvailable = providers.contains(LocationManager.GPS_PROVIDER) &&
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)

            if (gpsAvailable) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0f, gpsListener, mainHandler.looper)
                lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { seed ->
                    if (System.currentTimeMillis() - seed.time < 20_000L) {
                        lastFixLocation = seed
                        lastGpsFixTimeMs = System.currentTimeMillis()
                        lastAnyFixTimeMs = lastGpsFixTimeMs
                    }
                }
                registeredAny = true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && providers.contains(LocationManager.FUSED_PROVIDER)) {
                    runCatching {
                        lm.requestLocationUpdates(LocationManager.FUSED_PROVIDER, 800L, 0f, fallbackListener, mainHandler.looper)
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && providers.contains(LocationManager.FUSED_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.FUSED_PROVIDER, 800L, 0f, fallbackListener, mainHandler.looper)
                registeredAny = true
            } else if (providers.contains(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 5f, fallbackListener, mainHandler.looper)
                registeredAny = true
            }
            if (registeredAny) {
                isTrackingGps = true
                onGpsTrackingChanged(true)
            }
        } catch (_: Exception) {
            isTrackingGps = false
        }
    }

    private fun stopLocationUpdates() {
        if (!isTrackingGps) return
        val lm = locationManager
        try {
            lm?.removeUpdates(gpsListener)
        } catch (_: Exception) {
        }
        try {
            lm?.removeUpdates(fallbackListener)
        } catch (_: Exception) {
        }
        isTrackingGps = false
        onGpsTrackingChanged(false)
    }

    private fun normalizeStreet(raw: String): String {
        return Normalizer.normalize(raw, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase(Locale.US)
            .replace("[^a-z0-9 ]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }
}
