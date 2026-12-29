package video.kernel.voice

/**
 * Outcome of a voice selection (HF-VOICE-PROVIDER EPIC A US-A-1).
 */
public sealed interface VoiceSelection {
    /** A voice was resolved. */
    public data class Selected(
        val voice: VoiceSpec,
    ) : VoiceSelection

    /** Nothing can be selected; [reason] is actionable and secret-free. */
    public data class Rejected(
        val reason: String,
    ) : VoiceSelection
}

/**
 * Deterministic voice selection (HF-VOICE-PROVIDER EPIC A US-A-1).
 *
 * Pure and LLM-free on purpose: the same document must resolve to the same
 * voice. Precedence:
 * 1. an explicit [voiceId] (unknown → rejected, never substituted);
 * 2. a [languageCode] filter over the catalog, preferring neural local voices
 *    (then neural cloud, then formant) — cloud is only eligible when
 *    [allowCloud] is `true`;
 * 3. any local voice, neural first.
 *
 * Ties are broken by `id` (stable, locale-independent) so a build is
 * reproducible.
 */
public object VoiceSelector {
    public fun select(
        catalog: VoiceCatalog,
        voiceId: String = "",
        languageCode: String = "",
        allowCloud: Boolean = false,
    ): VoiceSelection {
        if (voiceId.isNotBlank()) {
            val voice =
                catalog.find(voiceId)
                    ?: return VoiceSelection.Rejected("unknown voice id '${voiceId.trim()}'")
            return VoiceSelection.Selected(voice)
        }

        val pool =
            if (languageCode.isNotBlank()) {
                catalog.byLanguage(languageCode).ifEmpty {
                    return VoiceSelection.Rejected(
                        "no voice for language '${languageCode.trim()}'",
                    )
                }
            } else {
                catalog.voices
            }

        val eligible = pool.filter { allowCloud || !it.cloud }
        if (eligible.isEmpty()) {
            return VoiceSelection.Rejected(
                if (allowCloud) "voice catalog has no voice" else "voice catalog has no local voice",
            )
        }

        val chosen =
            eligible
                .sortedWith(
                    compareByDescending<VoiceSpec> { it.neural }
                        .thenBy { it.cloud }
                        .thenBy { it.id },
                ).first()
        return VoiceSelection.Selected(chosen)
    }
}
