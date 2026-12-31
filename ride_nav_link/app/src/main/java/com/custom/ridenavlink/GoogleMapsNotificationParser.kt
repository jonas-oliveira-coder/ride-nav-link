package com.custom.ridenavlink

import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

enum class NavProvider(
    val packageName: String,
    val displayName: String,
    val hybridDisplayName: String
) {
    GOOGLE_MAPS("com.google.android.apps.maps", "Google Maps", "Maps + GPS"),
    OPEN_STREET_MAP("org.openstreetmap", "OpenStreetMap", "OSM + GPS");

    companion object {
        fun fromPackage(pkg: String?): NavProvider? {
            if (pkg.isNullOrBlank()) return null
            return values().firstOrNull { it.packageName == pkg }
        }
    }
}

data class ParsedMapsNavigation(
    val distanceMeters: Int,
    val totalDistanceMeters: Int,
    val maneuverCode: Byte,
    val solidManeuverCode: Byte,
    val roundaboutExit: Int,
    val etaSeconds: Int,
    val etaHours: Int,
    val etaMinutes: Int,
    val isAm: Boolean?,
    val displayStreetText: String,
    val isTurnDistanceExact: Boolean,
    val isAmbientStatusOnly: Boolean,
    val isArrival: Boolean = false,
    val isRerouting: Boolean = false,
    val isApproachingDestination: Boolean = false,
    val hasRealTotalDistance: Boolean = true
)

enum class RoadAlertType {
    POLICE,
    SPEED_CAMERA,
    CRASH,
    CONSTRUCTION,
    LANE_CLOSURE,
    ROAD_CLOSURE,
    STALLED_VEHICLE,
    OBJECT_ON_ROAD,
    FLOOD,
    FOG,
    SLOWDOWN
}

data class ParsedMapsRoadAlert(
    val type: RoadAlertType,
    val panelMessage: String,
    val rawSnippet: String
)

data class ParsedSubTextInfo(
    val totalDistanceMeters: Int?,
    val etaSeconds: Int,
    val etaHours: Int,
    val etaMinutes: Int,
    val isAm: Boolean?
)

object GoogleMapsNotificationParser {

    private val PURE_DISTANCE_ONLY_REGEX =
        "^\\s*(?:em\\s+|in\\s+)?[0-9]+(?:[.,][0-9]+)?\\s*(?:km|m|mi|ft|yd)(?![\\p{L}\\p{N}])\\s*$".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val DISTANCE_REGEX =
        "([0-9]+(?:[.,][0-9]+)?)\\s*(km|m|mi|ft|yd)(?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val CLOCK_ETA_REGEX =
        "(?<!\\d)([0-2]?\\d):([0-5]\\d)(?:\\s*(am|pm))?(?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val DURATION_HM_REGEX =
        "(?<!\\d)(\\d+)\\s*h(?:oras?|rs?)?(?:\\s*(\\d+)\\s*min)?(?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val DURATION_MIN_REGEX =
        "(?<!\\d)(\\d+)\\s*min(?:utos?)?(?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val DURATION_SEC_REGEX =
        "(?<!\\d)(\\d+)\\s*s(?:ec|eg)?(?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val ROUNDABOUT_NUMERIC_PT_REGEX =
        "([1-7])\\s*(?:\\.?\\s*[aª°º])?\\s*saida(?![\\p{L}\\p{N}])".toRegex(RegexOption.IGNORE_CASE)

    private val ROUNDABOUT_SAIDA_NUM_REGEX =
        "saida\\s*(?:n[oº.]?\\s*)?([1-7])(?![\\p{L}\\p{N}])".toRegex(RegexOption.IGNORE_CASE)

    private val ROUNDABOUT_ORDINAL_SHORT_PT_REGEX =
        "\\b(?:pegue|pegar|tome|tomar|use|usar|entre|saia|sair)\\s+(?:a|na|pela)\\s+([1-7])\\s*\\.?\\s*[aª°º](?![\\p{L}\\p{N}])".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val ROUNDABOUT_NUMERIC_EN_REGEX =
        "([1-7])\\s*(?:st|nd|rd|th)?\\s*exit(?![\\p{L}\\p{N}])".toRegex(RegexOption.IGNORE_CASE)

    private val ROUNDABOUT_EXIT_NUM_REGEX =
        "exit\\s*(?:no\\.?\\s*|number\\s*)?([1-7])(?![\\p{L}\\p{N}])".toRegex(RegexOption.IGNORE_CASE)

    private val PARENTHETICAL_REGEX = "\\([^)]*\\)".toRegex()

    private val LEADING_DISTANCE_PREFIX_REGEX =
        "^(?:(?:em|in)\\s+)?[0-9]+(?:[.,][0-9]+)?\\s*(?:km|m|mi|ft|yd)(?![\\p{L}\\p{N}])[,:·•|\\s-]+".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val TRAILING_HINT_REGEX =
        "(?:\\bvoce vera\\b|\\byou will see\\b|\\bdepois de\\b|\\bapos\\b|\\bpassando por\\b|\\bafter\\b|\\bpast\\b).*$".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val TRAILING_STREET_CLAUSE_REGEX =
        "(?<=.)\\s+(?:em direcao a|para entrar na|para acessar|para pegar|para|onto|toward|towards)\\s+.*$".toRegex(
            RegexOption.IGNORE_CASE
        )

    private val TRAILING_ON_STREET_REGEX =
        "(?<=.)\\s+(?:na|no|nas|nos|on)\\s+(?!(?:(?:the|a|o)\\s+)?(?:rotatoria|rotula|roundabout|traffic circle|bifurc|fork|saida|alca|rampa|balsa|ferry|retorno|contramao|faixa|esquerda|direita|left|right)\\b).*$".toRegex(
            RegexOption.IGNORE_CASE
        )

    fun normalizeForMatch(input: String): String {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase(Locale.US)
            .replace("[\\s\\u00A0\\u202F]+".toRegex(), " ")
            .trim()
    }

    private fun extractPrimaryActionClause(norm: String): String {
        if (norm.isBlank()) return ""
        val firstLine = norm.split('\n', '•', '|')
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(it) }
            ?: norm
        var clause = PARENTHETICAL_REGEX.replace(firstLine, " ")
        clause = clause.replace("\\s+".toRegex(), " ").trim()
        clause = LEADING_DISTANCE_PREFIX_REGEX.replace(clause, "").trim()
        clause = TRAILING_HINT_REGEX.replace(clause, "").trim()
        clause = TRAILING_STREET_CLAUSE_REGEX.replace(clause, "").trim()
        clause = TRAILING_ON_STREET_REGEX.replace(clause, "").trim()
        return clause.ifBlank { norm }
    }

    private fun stripParentheticalHints(norm: String): String {
        if (norm.isBlank()) return ""
        return PARENTHETICAL_REGEX.replace(norm, " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    private fun isEtaSummaryField(raw: String): Boolean {
        if (raw.isBlank()) return false
        val norm = normalizeForMatch(raw)
        val hasClockOrDuration = CLOCK_ETA_REGEX.containsMatchIn(norm) ||
            DURATION_HM_REGEX.containsMatchIn(norm) ||
            DURATION_MIN_REGEX.containsMatchIn(norm)
        return hasClockOrDuration && !PURE_DISTANCE_ONLY_REGEX.matches(norm)
    }

    private fun cleanStreetDisplayText(raw: String): String {
        if (raw.isBlank()) return ""
        val firstChunk = raw.split('\n', '•', '|')
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(it) }
            ?: raw.trim()
        return LEADING_DISTANCE_PREFIX_REGEX.replace(firstChunk, "").trim().ifBlank { firstChunk }
    }

    fun isAmbientSummaryOnly(
        title: String,
        text: String,
        bigText: String
    ): Boolean {
        val combined = normalizeForMatch("$title $text $bigText")
        if (combined.isEmpty()) return true
        val ambientPhrases = listOf(
            "navegacao em andamento",
            "navegando",
            "navigating",
            "navigation in progress",
            "toque para retornar a navegacao",
            "tap to return to navigation",
            "aguardando gps",
            "waiting for gps",
            "sem sinal de gps",
            "searching for gps"
        )
        return ambientPhrases.any { combined == it || combined.contains(it) } &&
            parseDistanceMeters("$title $text $bigText") == null &&
            detectSolidManeuver(combined) == null
    }

    /**
     * Detects road hazards, police/speed traps, speed cameras, crashes, construction,
     * and closures reported in Google Maps notifications (EN + PT-BR strings extracted from APK).
     * Requires incident context when matching words that can appear in street names (e.g. "Av. Polícia Militar").
     */
    fun detectRoadAlert(
        title: String,
        text: String,
        subText: String = "",
        bigText: String = "",
        textLines: List<String> = emptyList(),
        infoText: String = ""
    ): ParsedMapsRoadAlert? {
        val rawCombined = listOf(title, text, bigText, subText, infoText)
            .plus(textLines)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
        if (rawCombined.isBlank()) return null

        val norm = normalizeForMatch(rawCombined)
        val hasIncidentContext =
            norm.contains("a frente") ||
                norm.contains("ahead") ||
                norm.contains("por perto") ||
                norm.contains("nearby") ||
                norm.contains("reportad") ||
                norm.contains("reported") ||
                norm.contains("ainda esta") ||
                norm.contains("ainda ha") ||
                norm.contains("still there") ||
                norm.contains("still closed") ||
                norm.contains("still flooded") ||
                norm.contains("no local") ||
                norm.contains("na via") ||
                norm.contains("on road") ||
                norm.contains("nos proximos") ||
                norm.contains("for next") ||
                norm.contains("radar") ||
                norm.contains("speed trap") ||
                norm.contains("speed camera") ||
                norm.contains("high vigilance") ||
                norm.contains("muitos radares") ||
                norm.contains("transito intenso") ||
                norm.contains("heavy traffic") ||
                norm.contains("evitar via") ||
                norm.contains("avoid road closure") ||
                "\\bem\\s+\\d+".toRegex().containsMatchIn(norm) ||
                "\\bin\\s+\\d+".toRegex().containsMatchIn(norm)

        // Exclude plain street-name prefixes when no explicit incident context is present
        val looksLikeStreetReference =
            "\\b(?:rua|av|avenida|alameda|travessa|tv|rodovia|estrada|praca|viela|largo|st|street|ave|avenue|rd|road|blvd)\\b"
                .toRegex()
                .containsMatchIn(norm)

        fun build(type: RoadAlertType, msg: String) = ParsedMapsRoadAlert(
            type = type,
            panelMessage = msg,
            rawSnippet = rawCombined.take(80)
        )

        // 1. Speed Camera / Mobile Speed Camera / Speed Trap
        if (norm.contains("radar de velocidade") ||
            norm.contains("radar movel") ||
            norm.contains("mobile speed camera") ||
            norm.contains("speed camera") ||
            norm.contains("speed trap") ||
            norm.contains("area com muitos radares") ||
            norm.contains("high vigilance zone") ||
            (norm.contains("radar") && (hasIncidentContext || !looksLikeStreetReference))
        ) {
            return build(RoadAlertType.SPEED_CAMERA, "RADAR A FRENTE")
        }

        // 2. Police presence
        if (norm.contains("policia ainda") ||
            norm.contains("policia reportada") ||
            norm.contains("policia a frente") ||
            norm.contains("policia por perto") ||
            norm.contains("police ahead") ||
            norm.contains("police reported") ||
            norm.contains("police nearby") ||
            norm.contains("police still there") ||
            ("\\b(?:policia|police)\\b".toRegex().containsMatchIn(norm) && hasIncidentContext && !looksLikeStreetReference)
        ) {
            return build(RoadAlertType.POLICE, "POLICIA A FRENTE")
        }

        // 3. Crash / Accident
        if (norm.contains("acidente") || "\\bcrash\\b".toRegex().containsMatchIn(norm)) {
            if (hasIncidentContext || !looksLikeStreetReference) {
                return build(RoadAlertType.CRASH, "ACIDENTE A FRENTE")
            }
        }

        // 4. Road closure / Lane closure
        if (norm.contains("via interditada") ||
            norm.contains("via fechada") ||
            norm.contains("road closure") ||
            norm.contains("road closed")
        ) {
            return build(RoadAlertType.ROAD_CLOSURE, "VIA INTERDITADA")
        }
        if (norm.contains("faixa interditada") ||
            norm.contains("faixa fechada") ||
            norm.contains("lane closure") ||
            norm.contains("lane still closed")
        ) {
            return build(RoadAlertType.LANE_CLOSURE, "FAIXA INTERDITADA")
        }

        // 5. Construction / Roadwork
        if (norm.contains("obras no local") ||
            norm.contains("obra a frente") ||
            norm.contains("obra por perto") ||
            norm.contains("construction") ||
            norm.contains("roadwork") ||
            ("\\bobra\\b".toRegex().containsMatchIn(norm) && hasIncidentContext && !looksLikeStreetReference)
        ) {
            return build(RoadAlertType.CONSTRUCTION, "OBRAS A FRENTE")
        }

        // 6. Stalled vehicle
        if (norm.contains("veiculo parado") || norm.contains("stalled vehicle")) {
            return build(RoadAlertType.STALLED_VEHICLE, "VEICULO PARADO")
        }

        // 7. Object on road
        if (norm.contains("objeto na via") ||
            norm.contains("objeto na pista") ||
            norm.contains("objeto no local") ||
            norm.contains("object on road") ||
            norm.contains("object still there")
        ) {
            return build(RoadAlertType.OBJECT_ON_ROAD, "OBJETO NA PISTA")
        }

        // 8. Flood / Fog / Heavy traffic
        if (norm.contains("via alagada") || norm.contains("flooded road") || norm.contains("waterlogged")) {
            return build(RoadAlertType.FLOOD, "VIA ALAGADA")
        }
        if (norm.contains("visibilidade continua baixa") ||
            norm.contains("visibility still low") ||
            norm.contains("neblina reportada") ||
            norm.contains("fog reported")
        ) {
            return build(RoadAlertType.FOG, "NEBLINA NA VIA")
        }
        if (norm.contains("transito intenso") || norm.contains("heavy traffic")) {
            return build(RoadAlertType.SLOWDOWN, "TRANSITO INTENSO")
        }

        return null
    }

    private fun mergeSubTextFallback(
        primary: ParsedSubTextInfo,
        bigText: String,
        text: String,
        textLines: List<String>
    ): ParsedSubTextInfo {
        var mergedTotal = primary.totalDistanceMeters
        var mergedEtaSec = primary.etaSeconds
        var mergedEtaH = primary.etaHours
        var mergedEtaM = primary.etaMinutes
        var mergedIsAm = primary.isAm

        val extraCandidates = mutableListOf<String>()
        // Include all text lines (including line 0)
        extraCandidates.addAll(textLines)
        for (raw in listOf(bigText, text)) {
            if (raw.isNotBlank()) {
                extraCandidates.add(raw)
                val parts = raw.split('\n', '•', '·', '|').map { it.trim() }.filter { it.isNotEmpty() }
                // Include all parts so remaining distance is preserved when supplied in first chunk
                extraCandidates.addAll(parts)
            }
        }

        for (candidate in extraCandidates) {
            val parsedCand = parseSubText(candidate)
            val looksLikeSummary = parsedCand.etaSeconds >= 0 ||
                parsedCand.etaHours >= 0 ||
                isEtaSummaryField(candidate)
            if (mergedTotal == null && parsedCand.totalDistanceMeters != null && looksLikeSummary) {
                mergedTotal = parsedCand.totalDistanceMeters
            }
            if (mergedEtaSec < 0 && parsedCand.etaSeconds >= 0) {
                mergedEtaSec = parsedCand.etaSeconds
            }
            if (mergedEtaH < 0 && parsedCand.etaHours >= 0) {
                mergedEtaH = parsedCand.etaHours
                mergedEtaM = parsedCand.etaMinutes
                mergedIsAm = parsedCand.isAm
            }
        }

        return ParsedSubTextInfo(
            totalDistanceMeters = mergedTotal,
            etaSeconds = mergedEtaSec,
            etaHours = mergedEtaH,
            etaMinutes = mergedEtaM,
            isAm = mergedIsAm
        )
    }

    fun parse(
        title: String,
        text: String,
        subText: String = "",
        bigText: String = "",
        textLines: List<String> = emptyList(),
        infoText: String = "",
        fallbackTurnDistanceMeters: Int? = null,
        fallbackTotalDistanceMeters: Int? = null,
        fallbackSolidManeuver: Byte? = null,
        fallbackRoundaboutExit: Int = 0,
        provider: NavProvider = NavProvider.GOOGLE_MAPS,
        roundaboutCounterClockwise: Boolean = true,
        useAngularRoundaboutSpokes: Boolean = true,
        iconManeuverCode: Byte? = null,
        iconRoundaboutExit: Int = 0,
        iconConfidenceScore: Float = 0f,
        summaryExtraLines: List<String> = emptyList(),
        shortCriticalText: String = ""
    ): ParsedMapsNavigation? {
        val cleanTitle = title.trim()
        val cleanText = text.trim()
        val cleanBigText = bigText.trim()
        val cleanSubText = subText.trim().ifEmpty { infoText.trim() }
        val cleanShortCritical = shortCriticalText.trim()
        val cleanTextLinesList = textLines.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanSummaryExtraList = (listOf(cleanShortCritical).filter { it.isNotEmpty() } + summaryExtraLines.map { it.trim() })
            .filter { it.isNotEmpty() }
            .distinct()
        val cleanLines = cleanTextLinesList.joinToString(" ")

        val subInfo = mergeSubTextFallback(
            primary = parseSubText(cleanSubText),
            bigText = cleanBigText,
            text = cleanText,
            textLines = (cleanTextLinesList + cleanSummaryExtraList).distinct()
        )

        // Next-maneuver distance priority:
        // 1) pure distance field (e.g., title "300 m") or non-ETA title
        // 2) distance outside parenthetical hints (avoids "(right in 950 m)")
        // 3) full text fallback in title -> bigText -> text -> textLines order
        val titleForTurnDist = if (isEtaSummaryField(cleanTitle)) "" else cleanTitle
        val bigTextForTurnDist = if (isEtaSummaryField(cleanBigText)) "" else cleanBigText
        val textForTurnDist = if (isEtaSummaryField(cleanText)) "" else cleanText

        val parsedTurnDist = parseDistanceMeters(titleForTurnDist)
            ?: parseDistanceMeters(stripParentheticalHints(bigTextForTurnDist))
            ?: parseDistanceMeters(stripParentheticalHints(textForTurnDist))
            ?: parseDistanceMeters(bigTextForTurnDist)
            ?: parseDistanceMeters(textForTurnDist)
            ?: parseDistanceMeters(cleanLines)
            ?: parseDistanceMeters(cleanShortCritical)

        val instructionParts = listOf(cleanBigText, cleanText, cleanTitle, cleanLines)
            .filter { it.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(it) && !isEtaSummaryField(it) }
        val maneuverSourceRaw = when {
            instructionParts.isNotEmpty() -> instructionParts.joinToString("\n")
            cleanTitle.isEmpty() && cleanText.isEmpty() && cleanBigText.isEmpty() && cleanLines.isEmpty() && cleanSummaryExtraList.isNotEmpty() ->
                cleanSummaryExtraList.joinToString("\n")
            else -> listOf(cleanTitle, cleanBigText, cleanText, cleanLines).filter { it.isNotEmpty() }.joinToString(" ")
        }
        val maneuverSourceNorm = normalizeForMatch(maneuverSourceRaw)
        if (maneuverSourceNorm.contains("o que voce achou") ||
            maneuverSourceNorm.contains("conhece este lugar") ||
            maneuverSourceNorm.contains("ajude outras pessoas") ||
            (maneuverSourceNorm.contains("faltam apenas") && maneuverSourceNorm.contains("avaliac"))
        ) {
            return null
        }

        val fullArrivalNorm = normalizeForMatch(
            listOf(cleanTitle, cleanText, cleanBigText, cleanSubText, cleanLines)
                .filter { it.isNotEmpty() }
                .joinToString(" ")
        )

        val textManeuver = detectSolidManeuver(maneuverSourceNorm, roundaboutCounterClockwise)
        val iconIsRoundabout = iconManeuverCode == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID ||
            iconManeuverCode == BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
        val textIsRoundabout = textManeuver == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID ||
            textManeuver == BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
        val isExplicitTurnText = textManeuver != null &&
            textManeuver != BajajProtocol.ARROW_STRAIGHT_SOLID &&
            textManeuver != BajajProtocol.ARROW_DESTINATION_SOLID
        val iconIsDestination = iconManeuverCode == BajajProtocol.ARROW_DESTINATION_SOLID &&
            (iconConfidenceScore <= 0f || iconConfidenceScore >= 0.70f)
        val effectiveTotalForArrival = if ((iconIsDestination || textManeuver == BajajProtocol.ARROW_DESTINATION_SOLID) &&
            subInfo.totalDistanceMeters == null &&
            parsedTurnDist != null
        ) {
            parsedTurnDist
        } else {
            subInfo.totalDistanceMeters ?: fallbackTotalDistanceMeters
        }
        val nearFinalDestination = !isExplicitTurnText &&
            effectiveTotalForArrival != null &&
            effectiveTotalForArrival in 0..45 &&
            (parsedTurnDist == null || parsedTurnDist <= 45)
        val hasExplicitTurnVerb =
            "\\b(?:vire|virar|dobre|dobrar|curva|faca (?:o|um) retorno|retorne|retorno|mantenha|fique|pegue|pegar|tome|tomar|use|usar|saia|sair|converg\\w*|incorpore\\w*|bifurc\\w*|turn|u-turn|u turn|keep|stay|take|exit|merge|fork|balsa|ferry|chegou|chegando|arrived|arriving|saia do estacionamento)\\b"
                .toRegex()
                .containsMatchIn(maneuverSourceNorm)
        val iconIsAuthoritativeRes = iconManeuverCode != null && iconConfidenceScore >= 0.99f
        val prelimManeuver = when {
            iconIsAuthoritativeRes -> iconManeuverCode
            textIsRoundabout && !iconIsRoundabout -> textManeuver
            iconIsRoundabout && !textIsRoundabout -> {
                if (textManeuver != null && (hasExplicitTurnVerb || textManeuver != BajajProtocol.ARROW_STRAIGHT_SOLID)) {
                    textManeuver
                } else if (textManeuver == BajajProtocol.ARROW_STRAIGHT_SOLID && iconConfidenceScore > 0f && iconConfidenceScore < 0.85f) {
                    BajajProtocol.ARROW_STRAIGHT_SOLID
                } else {
                    iconManeuverCode
                }
            }
            textManeuver == BajajProtocol.ARROW_DESTINATION_SOLID -> BajajProtocol.ARROW_DESTINATION_SOLID
            iconIsDestination && !isExplicitTurnText -> BajajProtocol.ARROW_DESTINATION_SOLID
            textManeuver == BajajProtocol.ARROW_UTURN_LEFT_SOLID ||
                textManeuver == BajajProtocol.ARROW_UTURN_RIGHT_SOLID -> textManeuver
            textManeuver == BajajProtocol.ARROW_SHARP_LEFT_SOLID ||
                textManeuver == BajajProtocol.ARROW_SHARP_RIGHT_SOLID -> textManeuver
            nearFinalDestination -> BajajProtocol.ARROW_DESTINATION_SOLID
            textManeuver == BajajProtocol.ARROW_RIGHT_SOLID && iconManeuverCode in setOf(
                BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
                BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
                BajajProtocol.ARROW_FORK_RIGHT_SOLID,
                BajajProtocol.ARROW_KEEP_RIGHT_SOLID
            ) -> BajajProtocol.ARROW_RIGHT_SOLID
            textManeuver == BajajProtocol.ARROW_LEFT_SOLID && iconManeuverCode in setOf(
                BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
                BajajProtocol.ARROW_RAMP_LEFT_SOLID,
                BajajProtocol.ARROW_FORK_LEFT_SOLID,
                BajajProtocol.ARROW_KEEP_LEFT_SOLID
            ) -> BajajProtocol.ARROW_LEFT_SOLID
            isExplicitTurnText && iconManeuverCode == BajajProtocol.ARROW_STRAIGHT_SOLID && iconConfidenceScore > 0f && iconConfidenceScore < 0.72f ->
                textManeuver
            iconManeuverCode != null && (iconConfidenceScore <= 0f || iconConfidenceScore >= 0.55f) -> iconManeuverCode
            else -> textManeuver ?: iconManeuverCode
        }
        val isExplicitArrival = isExplicitArrivalPhrase(
            fullArrivalNorm,
            parsedTurnDist,
            effectiveTotalForArrival,
            prelimManeuver,
            subInfo.etaSeconds,
            isExplicitTurnText
        )
        val isExplicitReroute = textManeuver == BajajProtocol.ARROW_WRONG_WAY
        val detectedManeuver = when {
            isExplicitArrival -> BajajProtocol.ARROW_DESTINATION_SOLID
            isExplicitReroute -> BajajProtocol.ARROW_WRONG_WAY
            else -> prelimManeuver
        }

        val isRerouting = detectedManeuver == BajajProtocol.ARROW_WRONG_WAY && (
            maneuverSourceNorm.contains("recalculando") ||
                maneuverSourceNorm.contains("tracando novo trajeto") ||
                maneuverSourceNorm.contains("novo trajeto") ||
                maneuverSourceNorm.contains("rerouting") ||
                maneuverSourceNorm.contains("procurando gps") ||
                maneuverSourceNorm.contains("searching for gps")
            )

        val isAmbient = !isExplicitArrival && detectedManeuver == null && parsedTurnDist == null && subInfo.totalDistanceMeters == null

        if (isAmbient && fallbackSolidManeuver == null) {
            return null
        }

        // Prevent fake "1 km straight" flash on first route start when Maps posts an initial
        // bootstrap notification before any real turn/total distance is available,
        // unless we already have a concrete maneuver + active ETA (e.g., "Siga em direcao a... | Chegada: 19:53").
        val hasRouteStartManeuverWithEta = detectedManeuver != null &&
            (subInfo.etaSeconds >= 0 || subInfo.etaHours >= 0)
        if (!isExplicitArrival && !isRerouting && !hasRouteStartManeuverWithEta &&
            parsedTurnDist == null &&
            fallbackTurnDistanceMeters == null &&
            subInfo.totalDistanceMeters == null
        ) {
            return null
        }

        val resolvedTurnDist = if (isExplicitArrival) {
            0
        } else {
            parsedTurnDist
                ?: fallbackTurnDistanceMeters
                ?: subInfo.totalDistanceMeters
                ?: 0
        }

        val iconIsStrongTurn = iconManeuverCode in setOf(
            BajajProtocol.ARROW_LEFT_SOLID,
            BajajProtocol.ARROW_RIGHT_SOLID,
            BajajProtocol.ARROW_SHARP_LEFT_SOLID,
            BajajProtocol.ARROW_SHARP_RIGHT_SOLID,
            BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            BajajProtocol.ARROW_UTURN_LEFT_SOLID,
            BajajProtocol.ARROW_UTURN_RIGHT_SOLID,
            BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            BajajProtocol.ARROW_FORK_LEFT_SOLID,
            BajajProtocol.ARROW_FORK_RIGHT_SOLID
        ) && (iconConfidenceScore <= 0f || iconConfidenceScore >= 0.80f)

        val distanceConvergedToEnd = !isExplicitTurnText &&
            !iconIsStrongTurn &&
            parsedTurnDist != null &&
            subInfo.totalDistanceMeters != null &&
            parsedTurnDist > 0 &&
            subInfo.totalDistanceMeters in 1..500 &&
            kotlin.math.abs(subInfo.totalDistanceMeters - parsedTurnDist) <= 25
        val isApproachingDestination = !isExplicitArrival &&
            (detectedManeuver == BajajProtocol.ARROW_DESTINATION_SOLID ||
                iconIsDestination ||
                textManeuver == BajajProtocol.ARROW_DESTINATION_SOLID ||
                distanceConvergedToEnd)

        val resolvedSolidManeuver = when {
            isExplicitArrival -> BajajProtocol.ARROW_DESTINATION_SOLID
            isApproachingDestination -> {
                // Show straight arrow while approaching final destination;
                // switch to destination icon once within final arrival threshold (<= 45m) or on arrival.
                if (resolvedTurnDist > 45) {
                    BajajProtocol.ARROW_STRAIGHT_SOLID
                } else {
                    BajajProtocol.ARROW_DESTINATION_SOLID
                }
            }
            detectedManeuver != null -> detectedManeuver
            else -> {
                // If Maps sent no new instruction (e.g. blank ShapeDrawable or street-only update):
                // Keep previous maneuver while distance is still decreasing/valid instead of flashing straight line.
                if (fallbackSolidManeuver != null && parsedTurnDist != null &&
                    fallbackTurnDistanceMeters != null && parsedTurnDist <= fallbackTurnDistanceMeters + 25
                ) {
                    fallbackSolidManeuver
                } else {
                    BajajProtocol.ARROW_STRAIGHT_SOLID
                }
            }
        }

        val hasRealTotalDistance = isExplicitArrival ||
            subInfo.totalDistanceMeters != null ||
            fallbackTotalDistanceMeters != null ||
            isApproachingDestination

        val resolvedTotalDist = if (isExplicitArrival) {
            0
        } else if ((isApproachingDestination || resolvedSolidManeuver == BajajProtocol.ARROW_DESTINATION_SOLID) &&
            subInfo.totalDistanceMeters == null &&
            parsedTurnDist != null
        ) {
            // Destination maneuver active without subText total distance:
            // sync ETD with remaining turn distance instead of holding a stale multi-km value.
            parsedTurnDist
        } else {
            subInfo.totalDistanceMeters
                ?: fallbackTotalDistanceMeters
                ?: -1
        }

        val safeTotalDist = when {
            isExplicitArrival -> 0
            hasRealTotalDistance && resolvedTotalDist >= 0 -> max(resolvedTurnDist, resolvedTotalDist)
            else -> -1
        }

        val isRoundabout = resolvedSolidManeuver == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID ||
            resolvedSolidManeuver == BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID

        val resolvedRoundaboutExit = if (isRoundabout) {
            val primaryExit = parseRoundaboutExit(maneuverSourceNorm, inferIfMissing = false)
            val explicitOrdinal = if (primaryExit in 1..7) {
                primaryExit
            } else {
                parseRoundaboutExit(normalizeForMatch(cleanSubText), inferIfMissing = false)
            }
            if (useAngularRoundaboutSpokes) {
                // Gen 1 Segmented LCD (NS160/N160/N250): 1..7 represent 45° angular positions (4 = straight)
                when {
                    iconRoundaboutExit in 1..7 -> iconRoundaboutExit
                    explicitOrdinal in 1..7 -> mapOrdinalExitToClusterSpoke(explicitOrdinal)
                    fallbackSolidManeuver == resolvedSolidManeuver && fallbackRoundaboutExit in 1..7 -> fallbackRoundaboutExit
                    else -> {
                        val inferred = parseRoundaboutExit(maneuverSourceNorm, inferIfMissing = true)
                        if (inferred in 1..7) inferred else 4
                    }
                }
            } else {
                // Gen 2 Dot-Matrix / Gen 3 TFT (Dominar / NS400Z): literal ordinal exit number (1 = 1st exit)
                when {
                    explicitOrdinal in 1..7 -> explicitOrdinal
                    iconRoundaboutExit in 1..7 -> mapClusterSpokeToOrdinalExit(iconRoundaboutExit)
                    fallbackSolidManeuver == resolvedSolidManeuver && fallbackRoundaboutExit in 1..7 -> fallbackRoundaboutExit
                    else -> {
                        val inferred = parseRoundaboutExit(maneuverSourceNorm, inferIfMissing = true)
                        mapClusterSpokeToOrdinalExit(if (inferred in 1..7) inferred else 4)
                    }
                }
            }
        } else {
            0
        }

        val finalManeuverCode = if (isExplicitArrival) {
            BajajProtocol.ARROW_DESTINATION_BLINK
        } else {
            BajajProtocol.maneuverForDistance(resolvedSolidManeuver, resolvedTurnDist)
        }

        val streetCandidate = when {
            isExplicitArrival -> {
                val cand = when {
                    cleanBigText.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanBigText) -> cleanStreetDisplayText(cleanBigText)
                    cleanText.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanText) -> cleanStreetDisplayText(cleanText)
                    cleanTitle.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanTitle) -> cleanStreetDisplayText(cleanTitle)
                    else -> "Você chegou ao destino"
                }
                cand
            }
            cleanBigText.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanBigText) && !isEtaSummaryField(cleanBigText) -> cleanStreetDisplayText(cleanBigText)
            cleanText.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanText) && !isEtaSummaryField(cleanText) -> cleanStreetDisplayText(cleanText)
            cleanTitle.isNotEmpty() && !PURE_DISTANCE_ONLY_REGEX.matches(cleanTitle) && !isEtaSummaryField(cleanTitle) -> cleanStreetDisplayText(cleanTitle)
            cleanLines.isNotEmpty() -> cleanStreetDisplayText(cleanLines)
            cleanTitle.isNotEmpty() -> cleanStreetDisplayText(cleanTitle)
            else -> provider.displayName
        }

        return ParsedMapsNavigation(
            distanceMeters = resolvedTurnDist,
            totalDistanceMeters = safeTotalDist,
            maneuverCode = finalManeuverCode,
            solidManeuverCode = resolvedSolidManeuver,
            roundaboutExit = resolvedRoundaboutExit,
            etaSeconds = if (isExplicitArrival) 0 else subInfo.etaSeconds,
            etaHours = subInfo.etaHours,
            etaMinutes = subInfo.etaMinutes,
            isAm = subInfo.isAm,
            displayStreetText = streetCandidate,
            isTurnDistanceExact = parsedTurnDist != null || isExplicitArrival,
            isAmbientStatusOnly = !isExplicitArrival && detectedManeuver == null && parsedTurnDist == null,
            isArrival = isExplicitArrival,
            isRerouting = isRerouting,
            isApproachingDestination = isApproachingDestination,
            hasRealTotalDistance = hasRealTotalDistance
        )
    }

    private fun isExplicitArrivalPhrase(
        norm: String,
        parsedTurnDist: Int?,
        totalDist: Int?,
        detectedManeuver: Byte?,
        etaSeconds: Int = -1,
        isExplicitTurnText: Boolean = false
    ): Boolean {
        if (norm.isNotBlank()) {
            val strongArrivalPhrases = listOf(
                "voce chegou",
                "chegou ao destino",
                "chegou ao seu destino",
                "chegou a seu destino",
                "chegou no destino",
                "chegou no seu destino",
                "chegou ao local",
                "chegada ao destino",
                "destino alcancado",
                "destino atingido",
                "you have arrived",
                "you have reached",
                "you arrived",
                "arrived at",
                "reached your destination",
                "reached destination",
                "has llegado",
                "llegaste a tu destino",
                "llegaste al destino",
                "vous etes arrive",
                "sie haben ihr ziel erreicht"
            )
            if (strongArrivalPhrases.any { norm.contains(it) }) {
                return true
            }

            val positionalArrivalPhrases = listOf(
                "o destino esta",
                "o destino estara",
                "destino estara",
                "o seu destino esta",
                "o seu destino estara",
                "seu destino esta",
                "seu destino estara",
                "o destino fica",
                "destino fica",
                "o seu destino fica",
                "seu destino fica",
                "destino a direita",
                "destino a esquerda",
                "destino a frente",
                "destination is on",
                "destination is ahead",
                "your destination is",
                "tu destino esta",
                "el destino esta"
            )
            if ((parsedTurnDist == null || parsedTurnDist <= 80) &&
                (positionalArrivalPhrases.any { norm.contains(it) } || "\\bchegou\\b".toRegex().containsMatchIn(norm))
            ) {
                return true
            }
        }

        // Destination icon/maneuver within final 35m (avoid jumping to 0m when Maps omits distance or is > 35m)
        if (detectedManeuver == BajajProtocol.ARROW_DESTINATION_SOLID &&
            (parsedTurnDist != null && parsedTurnDist <= 35) &&
            (totalDist == null || totalDist <= 80)
        ) {
            return true
        }

        // Final meters of trip with no turn instruction (Google Maps often shows only place name + 0-25m)
        if (!isExplicitTurnText && totalDist != null && totalDist <= 25 &&
            (parsedTurnDist == null || parsedTurnDist <= 25)
        ) {
            return true
        }

        if (!isExplicitTurnText && etaSeconds == 0 && totalDist != null && totalDist <= 40) {
            return true
        }

        return false
    }

    fun parseDistanceMeters(raw: String): Int? {
        if (raw.isBlank()) return null
        val norm = normalizeForMatch(raw)
        val match = DISTANCE_REGEX.find(norm) ?: return null
        val rawNum = match.groupValues[1]
        val unit = match.groupValues[2].lowercase(Locale.US)

        val numericValue = if (unit == "m" && rawNum.matches("\\d{1,3}\\.\\d{3}".toRegex())) {
            rawNum.replace(".", "").toDoubleOrNull()
        } else {
            rawNum.replace(',', '.').toDoubleOrNull()
        } ?: return null

        val meters = when (unit) {
            "km" -> (numericValue * 1000.0).roundToInt()
            "mi" -> (numericValue * 1609.34).roundToInt()
            "yd" -> (numericValue * 0.9144).roundToInt()
            "ft" -> (numericValue * 0.3048).roundToInt()
            else -> numericValue.roundToInt()
        }
        return meters.coerceAtLeast(0)
    }

    fun parseSubText(subText: String): ParsedSubTextInfo {
        if (subText.isBlank()) {
            return ParsedSubTextInfo(
                totalDistanceMeters = null,
                etaSeconds = -1,
                etaHours = -1,
                etaMinutes = -1,
                isAm = null
            )
        }

        val norm = normalizeForMatch(subText)
        val totalDist = parseDistanceMeters(subText)

        var etaSeconds = -1
        val hmMatch = DURATION_HM_REGEX.find(norm)
        if (hmMatch != null) {
            val h = hmMatch.groupValues[1].toIntOrNull() ?: 0
            val m = hmMatch.groupValues[2].toIntOrNull() ?: 0
            etaSeconds = (h * 3600) + (m * 60)
        } else {
            val minMatch = DURATION_MIN_REGEX.find(norm)
            if (minMatch != null) {
                val m = minMatch.groupValues[1].toIntOrNull() ?: 0
                etaSeconds = m * 60
            } else {
                val secMatch = DURATION_SEC_REGEX.find(norm)
                if (secMatch != null) {
                    etaSeconds = secMatch.groupValues[1].toIntOrNull() ?: -1
                }
            }
        }

        var etaHours = -1
        var etaMinutes = -1
        var isAm: Boolean? = null

        val clockMatch = CLOCK_ETA_REGEX.find(norm)
        if (clockMatch != null) {
            val rawHour = clockMatch.groupValues[1].toIntOrNull()
            val rawMin = clockMatch.groupValues[2].toIntOrNull()
            val amPm = clockMatch.groupValues[3].lowercase(Locale.US)
            if (rawHour != null && rawMin != null && rawMin in 0..59) {
                if (amPm == "am" || amPm == "pm") {
                    val h12 = rawHour.coerceIn(1, 12) % 12
                    isAm = (amPm == "am")
                    etaHours = if (isAm == true) h12 else h12 + 12
                    etaMinutes = rawMin
                } else if (rawHour in 0..23) {
                    isAm = rawHour < 12
                    etaHours = rawHour
                    etaMinutes = rawMin
                }
            }
        }

        return ParsedSubTextInfo(
            totalDistanceMeters = totalDist,
            etaSeconds = etaSeconds,
            etaHours = etaHours,
            etaMinutes = etaMinutes,
            isAm = isAm
        )
    }

    private fun findExplicitRoundaboutExit(text: String): Int {
        if (text.isBlank()) return 0

        ROUNDABOUT_NUMERIC_PT_REGEX.find(text)?.let {
            return it.groupValues[1].toIntOrNull()?.coerceIn(1, 7) ?: 0
        }
        ROUNDABOUT_SAIDA_NUM_REGEX.find(text)?.let {
            return it.groupValues[1].toIntOrNull()?.coerceIn(1, 7) ?: 0
        }
        ROUNDABOUT_ORDINAL_SHORT_PT_REGEX.find(text)?.let {
            return it.groupValues[1].toIntOrNull()?.coerceIn(1, 7) ?: 0
        }
        ROUNDABOUT_NUMERIC_EN_REGEX.find(text)?.let {
            return it.groupValues[1].toIntOrNull()?.coerceIn(1, 7) ?: 0
        }
        ROUNDABOUT_EXIT_NUM_REGEX.find(text)?.let {
            return it.groupValues[1].toIntOrNull()?.coerceIn(1, 7) ?: 0
        }

        val ordinalPairs = listOf(
            "primeira saida" to 1,
            "segunda saida" to 2,
            "terceira saida" to 3,
            "quarta saida" to 4,
            "quinta saida" to 5,
            "sexta saida" to 6,
            "setima saida" to 7,
            "first exit" to 1,
            "second exit" to 2,
            "third exit" to 3,
            "fourth exit" to 4,
            "fifth exit" to 5,
            "sixth exit" to 6,
            "seventh exit" to 7
        )
        for ((phrase, exitNum) in ordinalPairs) {
            if (text.contains(phrase)) return exitNum
        }
        return 0
    }

    fun mapOrdinalExitToClusterSpoke(ordinalExit: Int): Int {
        // Maps standard 4-way roundabout ordinal exit (1st, 2nd, 3rd, 4th+)
        // to Bajaj's 7-spoke angular LCD wheel (2=90° right, 4=0° straight, 6=270° left, 7=225° U-turn)
        return when (ordinalExit) {
            1 -> 2
            2 -> 4
            3 -> 6
            in 4..7 -> 7
            else -> 4
        }
    }

    fun mapClusterSpokeToOrdinalExit(spoke: Int): Int {
        return when (spoke) {
            1, 2 -> 1
            3, 4 -> 2
            5, 6 -> 3
            7 -> 4
            else -> 1
        }
    }

    fun parseRoundaboutExit(normText: String, inferIfMissing: Boolean = false): Int {
        if (normText.isBlank()) return if (inferIfMissing) 4 else 0

        val primaryText = stripParentheticalHints(normText)
        val explicitPrimary = findExplicitRoundaboutExit(primaryText)
        val explicit = if (explicitPrimary in 1..7) explicitPrimary else findExplicitRoundaboutExit(normText)

        if (explicit in 1..7) {
            return explicit
        }

        if (!inferIfMissing) return 0

        val clause = extractPrimaryActionClause(normText)
        return when {
            clause.contains("em frente") ||
                clause.contains("continue straight") ||
                clause.contains("go straight") ||
                clause.contains("straight") ||
                clause.contains("reto") ||
                clause.contains("recto") ||
                clause.contains("tout droit") ||
                clause.contains("geradeaus") -> 4
            clause.contains("retorno") ||
                clause.contains("meia-volta") ||
                clause.contains("meia volta") ||
                clause.contains("u-turn") ||
                clause.contains("u turn") -> 7
            (clause.contains("leve") || clause.contains("suave") || clause.contains("slight")) &&
                (clause.contains("direita") || clause.contains("right")) -> 3
            (clause.contains("leve") || clause.contains("suave") || clause.contains("slight")) &&
                (clause.contains("esquerda") || clause.contains("left")) -> 5
            (clause.contains("acentuada") || clause.contains("fechada") || clause.contains("sharp")) &&
                (clause.contains("direita") || clause.contains("right")) -> 1
            (clause.contains("acentuada") || clause.contains("fechada") || clause.contains("sharp")) &&
                (clause.contains("esquerda") || clause.contains("left")) -> 7
            clause.contains("esquerda") || clause.contains("left") || clause.contains("izquierda") || clause.contains("gauche") || clause.contains("links") -> 6
            clause.contains("direita") || clause.contains("right") || clause.contains("derecha") || clause.contains("droite") || clause.contains("rechts") -> 2
            else -> 4
        }
    }

    internal fun isStreetNameOnly(normClause: String): Boolean {
        if (normClause.isBlank()) return false
        val hasStreetPrefix =
            "^(?:rua|r\\.|av\\.?|avenida|alameda|travessa|tv\\.?|rodovia|rod\\.?|estrada|praca|largo|viela|br-\\d+|sp-\\d+|mg-\\d+|al-\\d+|st\\.?|street|ave\\.?|avenue|rd\\.?|road|blvd\\.?|hwy\\.?|route)\\b"
                .toRegex()
                .containsMatchIn(normClause)
        if (!hasStreetPrefix) return false
        val hasManeuverVerb =
            "\\b(?:vire|dobre|curva|entre|pegue|tome|use|saia|faca|retorne|mantenha|fique|siga|continue|va|converg\\w*|incorpore\\w*|turn|keep|stay|take|exit|enter|merge|head|proceed|go|make|arrive\\w*|chegou|recalculando|rerouting)\\b"
                .toRegex()
                .containsMatchIn(normClause) || normClause.contains("tracando novo trajeto")
        return !hasManeuverVerb
    }

    fun detectSolidManeuver(norm: String, defaultCounterClockwise: Boolean = true): Byte? {
        if (norm.isBlank()) return null

        val primary = extractPrimaryActionClause(norm)
        val withoutParens = stripParentheticalHints(norm)
        if (isStreetNameOnly(primary) && isStreetNameOnly(withoutParens)) {
            return null
        }

        detectInClause(primary, defaultCounterClockwise)?.let { return it }

        if (withoutParens != primary) {
            detectInClause(withoutParens, defaultCounterClockwise)?.let { return it }
        }

        return detectInClause(norm, defaultCounterClockwise)
    }

    private fun detectInClause(text: String, defaultCounterClockwise: Boolean = true): Byte? {
        if (text.isBlank()) return null

        val hasLeft = "\\besquerda\\b|\\bleft\\b".toRegex().containsMatchIn(text)
        val hasRight = "\\bdireita\\b|\\bright\\b".toRegex().containsMatchIn(text)

        return when {
            text.contains("recalculando") ||
                text.contains("tracando novo trajeto") ||
                text.contains("novo trajeto") ||
                text.contains("rerouting") ||
                text.contains("contramao") ||
                text.contains("wrong way") -> BajajProtocol.ARROW_WRONG_WAY

            text.contains("chegou") ||
                text.contains("chegando") ||
                text.contains("destino") ||
                text.contains("destination") ||
                text.contains("arrived") ||
                text.contains("arriving") -> BajajProtocol.ARROW_DESTINATION_SOLID

            (text.contains("trem") || text.contains("comboio") || text.contains("train")) &&
                (text.contains("balsa") || text.contains("ferry") || text.contains("embarque") || text.contains("shuttle")) ->
                BajajProtocol.ARROW_FERRY_TRAIN_SOLID

            text.contains("ferry train") || text.contains("shuttle train") ->
                BajajProtocol.ARROW_FERRY_TRAIN_SOLID

            text.contains("balsa") || text.contains("ferry") || text.contains("barca") ||
                text.contains("embarque") ->
                BajajProtocol.ARROW_FERRY_SOLID

            text.contains("rotatoria") ||
                text.contains("rotula") ||
                text.contains("rotunda") ||
                text.contains("rotonda") ||
                text.contains("rotonde") ||
                text.contains("rond-point") ||
                text.contains("kreisverkehr") ||
                text.contains("roundabout") ||
                text.contains("traffic circle") -> {
                val explicitClockwise = text.contains("horario") ||
                    text.contains("mao inglesa")
                if (explicitClockwise || !defaultCounterClockwise) {
                    BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
                } else {
                    BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
                }
            }

            text.contains("retorno") ||
                "\\bretorne\\b".toRegex().containsMatchIn(text) ||
                text.contains("meia-volta") ||
                text.contains("meia volta") ||
                text.contains("u-turn") ||
                text.contains("u turn") -> {
                if (hasRight && !hasLeft) BajajProtocol.ARROW_UTURN_RIGHT_SOLID
                else BajajProtocol.ARROW_UTURN_LEFT_SOLID
            }

            text.contains("alca") ||
                text.contains("rampa") ||
                text.contains("ramp") ||
                text.contains("pegue a saida") ||
                text.contains("use a saida") ||
                text.contains("entre na saida") ||
                text.contains("saia na") ||
                text.contains("saia pela") ||
                text.contains("saia a") ||
                text.contains("pegue a alca") ||
                text.contains("entre na alca") ||
                text.contains("acesse a alca") ||
                text.contains("take exit") ||
                text.contains("take the exit") ||
                text.contains("exit onto") ||
                text.contains("exit toward") -> {
                when {
                    hasLeft && !hasRight -> BajajProtocol.ARROW_RAMP_LEFT_SOLID
                    hasRight -> BajajProtocol.ARROW_RAMP_RIGHT_SOLID
                    else -> BajajProtocol.ARROW_RAMP_RIGHT_SOLID
                }
            }

            text.contains("converg") ||
                text.contains("incorpore") ||
                text.contains("entre na rodovia") ||
                text.contains("merge") -> BajajProtocol.ARROW_MERGE

            text.contains("bifurc") || text.contains("fork") -> {
                when {
                    hasLeft && !hasRight -> BajajProtocol.ARROW_FORK_LEFT_SOLID
                    hasRight -> BajajProtocol.ARROW_FORK_RIGHT_SOLID
                    else -> BajajProtocol.ARROW_FORK_RIGHT_SOLID
                }
            }

            (text.contains("acentuada") || text.contains("fechada") || text.contains("sharp")) &&
                (hasLeft || hasRight) -> {
                if (hasRight && !hasLeft) BajajProtocol.ARROW_SHARP_RIGHT_SOLID
                else BajajProtocol.ARROW_SHARP_LEFT_SOLID
            }

            (text.contains("leve") || text.contains("suave") || text.contains("slight")) &&
                (hasLeft || hasRight) -> {
                if (hasRight && !hasLeft) BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID
                else BajajProtocol.ARROW_SLIGHT_LEFT_SOLID
            }

            (text.contains("mantenha") || text.contains("fique") || text.contains("faixa") ||
                text.contains("keep") || text.contains("stay") || text.contains("lane")) &&
                (hasLeft || hasRight) -> {
                if (hasRight && !hasLeft) BajajProtocol.ARROW_KEEP_RIGHT_SOLID
                else BajajProtocol.ARROW_KEEP_LEFT_SOLID
            }

            text.contains("saida") && (hasLeft || hasRight) -> {
                if (hasRight && !hasLeft) BajajProtocol.ARROW_RAMP_RIGHT_SOLID
                else BajajProtocol.ARROW_RAMP_LEFT_SOLID
            }

            // Se a instrução for explicitamente seguir em frente / reto (sem instrução de virar),
            // prioriza seguir reto mesmo que o nome da via ou dica mencione "direita" ou "esquerda".
            (text.contains("siga em frente") || text.contains("continue em frente") ||
                text.contains("va em frente") || text.contains("continue reto") ||
                text.contains("siga reto") || text.contains("keep straight") ||
                text.contains("go straight") || text.contains("proceed straight")) &&
                !"\\bvire\\b|\\bturn\\b|\\bcurva\\b|\\bdobre\\b".toRegex().containsMatchIn(text) ->
                BajajProtocol.ARROW_STRAIGHT_SOLID

            hasRight && !hasLeft -> BajajProtocol.ARROW_RIGHT_SOLID
            hasLeft && !hasRight -> BajajProtocol.ARROW_LEFT_SOLID

            text.contains("siga") ||
                text.contains("continue") ||
                text.contains("em frente") ||
                text.contains("va em frente") ||
                text.contains("continue reto") ||
                text.contains("siga reto") ||
                text.contains("keep straight") ||
                text.contains("straight") ||
                text.contains("head ") ||
                text.contains("follow ") ||
                text.contains("proceed") -> BajajProtocol.ARROW_STRAIGHT_SOLID

            else -> null
        }
    }
}
