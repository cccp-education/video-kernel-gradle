package video.kernel.voice

/**
 * Class of a synthesized narration voice (HF-VOICE-PROVIDER EPIC A US-A-1).
 *
 * The tier drives the default progression (D7): a formant voice is always
 * available locally, a neural voice is a local quality upgrade, and a cloud
 * voice is a metered opt-in. It is the single classification axis — the
 * `neural`/`cloud` query flags of [VoiceSpec] are derived from it, never stored
 * redundantly (a stored flag that can drift from its class is the split-brain
 * this EPIC removes).
 */
public enum class VoiceTier {
    /** Legacy formant synthesis — always local, lowest quality, default. */
    FORMANT,

    /** Local neural synthesis — higher quality, no metering. */
    NEURAL,

    /** Cloud neural synthesis — highest quality, metered, opt-in. */
    CLOUD,
    ;

    /** `true` when the voice is synthesized by a neural network (not formant). */
    public val neural: Boolean get() = this != FORMANT

    /** `true` when the voice is served by a metered cloud provider (not local). */
    public val cloud: Boolean get() = this == CLOUD
}
