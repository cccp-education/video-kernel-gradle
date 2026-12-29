package video.kernel.voice

import java.text.Normalizer

/*
 * Pure narration-quality primitives (HF-VOICE-PROVIDER consolidation 0.11.0).
 *
 * Extracted from the two engines (capsule + hyperframes) so the WER / SNR logic
 * lives once in N1 (seuil « factoriser à 2 », S-195). Pure — no I/O, no ASR: the
 * transcription and the per-frame RMS are given as data; the engines keep the
 * binary/ffmpeg/HTTP coupling (S-162).
 */

/** Normalises text for voice-quality comparison (lower-case, no diacritics, words). */
public object TextNormalizer {
    private val DIACRITICS = Regex("\\p{Mn}+")
    private val NON_ALPHANUMERIC = Regex("[^a-z0-9 ]")
    private val WHITESPACE = Regex("\\s+")

    public fun normalize(text: String): List<String> {
        var s =
            text
                .lowercase()
                .replace("œ", "oe")
                .replace("æ", "ae")
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
        s = DIACRITICS.replace(s, "")
        s = s.replace("'", " ").replace("-", " ")
        s = NON_ALPHANUMERIC.replace(s, " ")
        return s.split(WHITESPACE).filter { it.isNotEmpty() }
    }
}

/** Spells integer numerals as French words (capsule PRT-02 residual). */
public object NumberSpeller {
    private val NUMBER = Regex("\\d+")
    private val UNITS =
        arrayOf(
            "zéro",
            "un",
            "deux",
            "trois",
            "quatre",
            "cinq",
            "six",
            "sept",
            "huit",
            "neuf",
            "dix",
            "onze",
            "douze",
            "treize",
            "quatorze",
            "quinze",
            "seize",
        )
    private val TENS = arrayOf("", "", "vingt", "trente", "quarante", "cinquante", "soixante")

    /** Replaces every integer token by its French spelling; other languages unchanged. */
    public fun spell(
        text: String,
        language: String = "fr",
    ): String {
        if (!language.equals("fr", ignoreCase = true)) return text
        return NUMBER.replace(text) { m ->
            val value = m.value.toLongOrNull()
            if (value != null && value in 0..1_000_000_000_000L) french(value) else m.value
        }
    }

    public fun french(n: Long): String {
        if (n < 0) return "moins " + french(-n)
        if (n == 0L) return UNITS[0]
        val parts = mutableListOf<String>()
        val milliards = n / 1_000_000_000
        val millions = (n / 1_000_000) % 1_000
        val milliers = (n / 1_000) % 1_000
        val reste = (n % 1_000).toInt()
        if (milliards > 0) parts += below1000(milliards.toInt()) + " milliard" + (if (milliards > 1) "s" else "")
        if (millions > 0) parts += below1000(millions.toInt()) + " million" + (if (millions > 1) "s" else "")
        if (milliers > 0) parts += if (milliers == 1L) "mille" else below1000(milliers.toInt()) + " mille"
        if (reste > 0) parts += below1000(reste)
        return parts.joinToString(" ")
    }

    private fun below1000(n: Int): String {
        val hundreds = n / 100
        val rest = n % 100
        val sb = StringBuilder()
        if (hundreds > 0) {
            sb.append(if (hundreds == 1) "cent" else UNITS[hundreds] + " cent")
            if (rest == 0 && hundreds > 1) sb.append("s")
            if (rest > 0) sb.append(" ")
        }
        sb.append(below100(rest))
        return sb.toString().trim()
    }

    private fun below100(n: Int): String {
        if (n == 0) return ""
        if (n < 17) return UNITS[n]
        if (n < 20) return "dix-" + UNITS[n - 10]
        if (n < 70) {
            val tens = n / 10
            val unit = n % 10
            val base = TENS[tens]
            return when {
                unit == 0 -> base
                unit == 1 -> "$base et un"
                else -> "$base-${UNITS[unit]}"
            }
        }
        if (n < 80) {
            if (n == 71) return "soixante et onze"
            return "soixante-" + below100(n - 60)
        }
        if (n == 80) return "quatre-vingts"
        return "quatre-vingt-" + below100(n - 80)
    }
}

/** Kind of one [AlignmentOp]. */
public enum class OpKind { MATCH, SUBSTITUTE, DELETE, INSERT }

/** One word-level operation of an edit alignment. */
public data class AlignmentOp(
    val kind: OpKind,
    val reference: String?,
    val hypothesis: String?,
)

/** A word-level edit alignment: the [distance] plus the ordered [operations]. */
public data class Alignment(
    val distance: Int,
    val operations: List<AlignmentOp>,
)

/** Word-level edit-distance aligner (Levenshtein over words, with operation list). */
public object WordAligner {
    public fun align(
        reference: List<String>,
        hypothesis: List<String>,
    ): Alignment {
        val n = reference.size
        val m = hypothesis.size
        val d = Array(n + 1) { IntArray(m + 1) }
        for (i in 0..n) d[i][0] = i
        for (j in 0..m) d[0][j] = j
        for (i in 1..n) {
            for (j in 1..m) {
                val substitution = d[i - 1][j - 1] + if (reference[i - 1] == hypothesis[j - 1]) 0 else 1
                d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, substitution)
            }
        }
        val operations = ArrayDeque<AlignmentOp>()
        var i = n
        var j = m
        while (i > 0 || j > 0) {
            val substitution =
                if (i > 0 && j > 0) {
                    d[i - 1][j - 1] + if (reference[i - 1] == hypothesis[j - 1]) 0 else 1
                } else {
                    Int.MAX_VALUE
                }
            when {
                i > 0 && j > 0 && d[i][j] == substitution -> {
                    val kind = if (reference[i - 1] == hypothesis[j - 1]) OpKind.MATCH else OpKind.SUBSTITUTE
                    operations.addFirst(AlignmentOp(kind, reference[i - 1], hypothesis[j - 1]))
                    i--
                    j--
                }
                i > 0 && d[i][j] == d[i - 1][j] + 1 -> {
                    operations.addFirst(AlignmentOp(OpKind.DELETE, reference[i - 1], null))
                    i--
                }
                else -> {
                    operations.addFirst(AlignmentOp(OpKind.INSERT, null, hypothesis[j - 1]))
                    j--
                }
            }
        }
        return Alignment(d[n][m], operations.toList())
    }
}

/** Fidelity of one synthesised take against its expected text. */
public data class VoiceScore(
    val wordErrorRate: Double,
    val distance: Int,
    val referenceWordCount: Int,
    val hypothesisWordCount: Int,
) {
    /** Extra transcribed words (a hallucination signal) — may be negative. */
    val surplus: Int get() = hypothesisWordCount - referenceWordCount
}

/** Scores a take's fidelity from the expected text and an ASR transcription. */
public object FidelityScorer {
    public fun score(
        expected: String,
        transcribed: String,
        language: String = "fr",
    ): VoiceScore =
        score(
            TextNormalizer.normalize(NumberSpeller.spell(expected, language)),
            TextNormalizer.normalize(NumberSpeller.spell(transcribed, language)),
        )

    public fun score(
        referenceWords: List<String>,
        hypothesisWords: List<String>,
    ): VoiceScore {
        val alignment = WordAligner.align(referenceWords, hypothesisWords)
        val referenceCount = referenceWords.size
        val wordErrorRate = alignment.distance.toDouble() / maxOf(1, referenceCount)
        return VoiceScore(
            wordErrorRate = wordErrorRate,
            distance = alignment.distance,
            referenceWordCount = referenceCount,
            hypothesisWordCount = hypothesisWords.size,
        )
    }
}

/** Estimates the background-noise headroom (SNR) of a take, in dB. */
public object SnrEstimator {
    private const val FLOOR = 1e-9

    /** @return the estimated SNR in dB, or 0.0 when [frameRms] is empty. */
    public fun estimate(frameRms: DoubleArray): Double {
        if (frameRms.isEmpty()) return 0.0
        val noiseFloor = frameRms.min()
        val sorted = frameRms.sortedArray()
        val percentileIndex = ((sorted.size - 1) * VOICE_PERCENTILE).toInt().coerceIn(0, sorted.size - 1)
        val threshold = sorted[percentileIndex]
        var sumSquares = 0.0
        var count = 0
        for (rms in frameRms) {
            if (rms >= threshold) {
                sumSquares += rms * rms
                count++
            }
        }
        if (count == 0) return 0.0
        val voice = kotlin.math.sqrt(sumSquares / count)
        return 20.0 * kotlin.math.log10(voice / maxOf(noiseFloor, FLOOR))
    }

    public const val VOICE_PERCENTILE: Double = 0.6
}

/** Verdict of the narration quality gate. */
public sealed interface VoiceQualityVerdict {
    public data object Pass : VoiceQualityVerdict

    public data class Fail(
        val reasons: List<String>,
    ) : VoiceQualityVerdict

    public data class Degraded(
        val reason: String,
    ) : VoiceQualityVerdict
}

/** Thresholds of the quality gate. */
public data class VoiceQualityThresholds(
    val maxWordErrorRate: Double = 0.15,
    val minSnrDb: Double = 20.0,
)

/** Pure gate over a take's WER + SNR (both optional; never fabricates "clean"). */
public object VoiceQualityGate {
    public fun evaluate(
        score: VoiceScore?,
        snrDb: Double?,
        thresholds: VoiceQualityThresholds = VoiceQualityThresholds(),
    ): VoiceQualityVerdict {
        if (score == null && snrDb == null) {
            return VoiceQualityVerdict.Degraded("no measurement (ASR and audio envelope unavailable)")
        }
        val reasons = mutableListOf<String>()
        score?.let {
            if (it.wordErrorRate > thresholds.maxWordErrorRate) {
                reasons += "word-error-rate=${it.wordErrorRate} > ${thresholds.maxWordErrorRate}"
            }
        }
        snrDb?.let {
            if (it < thresholds.minSnrDb) {
                reasons += "snr-db=$it < ${thresholds.minSnrDb}"
            }
        }
        return if (reasons.isEmpty()) VoiceQualityVerdict.Pass else VoiceQualityVerdict.Fail(reasons)
    }
}
