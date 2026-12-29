package video.kernel.voice

/**
 * A set of narration voices with its manifest schema version
 * (HF-VOICE-PROVIDER EPIC A US-A-1).
 *
 * @property schemaVersion manifest schema version (`>= 1`).
 * @property voices all declared voices, in no particular order.
 */
public data class VoiceCatalog(
    val schemaVersion: Int = 1,
    val voices: List<VoiceSpec> = emptyList(),
) {
    init {
        require(schemaVersion >= 1) { "schemaVersion must be >= 1, got $schemaVersion" }
        require(voices.map { it.id }.distinct().size == voices.size) {
            "voice ids must be unique"
        }
    }

    /** The voice with [id], or `null`. */
    public fun find(id: String): VoiceSpec? = voices.firstOrNull { it.id == id.trim() }

    /** Voices that speak [languageCode] (case-insensitive), document order preserved. */
    public fun byLanguage(languageCode: String): List<VoiceSpec> = voices.filter { it.speaks(languageCode) }

    /** Voices of [tier], document order preserved. */
    public fun byTier(tier: VoiceTier): List<VoiceSpec> = voices.filter { it.tier == tier }

    /** Neural voices (local or cloud). */
    public fun neural(): List<VoiceSpec> = voices.filter { it.neural }

    /** Voices served locally (no metering). */
    public fun local(): List<VoiceSpec> = voices.filter { !it.cloud }
}
