package video.kernel.voice

import contracts.i18n.SupportedLanguage

/**
 * One narration voice of a shared voice catalog (HF-VOICE-PROVIDER EPIC A US-A-1).
 *
 * A voice is language-bound: the concrete engine (a local TTS binary or a cloud
 * provider) synthesizes one language. The kernel only carries the neutral
 * description and the selection rules; the engine that resolves a voice to a
 * [video.kernel.TextToSpeech] implementation is an N2 concern — see
 * `video.ci.KernelBoundaryAudit`.
 *
 * @property id stable identifier used by the author to request a voice.
 * @property name human name (diagnostic).
 * @property language the language this voice speaks ([SupportedLanguage] N0).
 * @property provider the engine/provider id (`piper`, `espeak`, `fish`, …),
 *   opaque to the kernel.
 * @property tier the class of the voice ([VoiceTier]).
 */
public data class VoiceSpec(
    val id: String,
    val name: String,
    val language: SupportedLanguage,
    val provider: String = "",
    val tier: VoiceTier = VoiceTier.FORMANT,
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
        require(provider.isNotBlank()) { "provider must not be blank" }
    }

    /** `true` when the voice is synthesized by a neural network (derived from [tier]). */
    val neural: Boolean get() = tier.neural

    /** `true` when the voice is served by a metered cloud provider (derived from [tier]). */
    val cloud: Boolean get() = tier.cloud

    /** `true` when [candidate] is this voice's language code (case-insensitive). */
    public fun speaks(candidate: String): Boolean = language.code.equals(candidate.trim(), ignoreCase = true)
}
