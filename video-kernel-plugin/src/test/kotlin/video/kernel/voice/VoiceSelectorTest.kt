package video.kernel.voice

import contracts.i18n.LanguageCatalog
import contracts.i18n.SupportedLanguage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * TDD — deterministic voice selection (HF-VOICE-PROVIDER EPIC A US-A-1).
 */
class VoiceSelectorTest {
    private fun language(code: String): SupportedLanguage = LanguageCatalog.findByCode(code)!!

    private fun voice(
        id: String,
        code: String,
        provider: String = "piper",
        tier: VoiceTier = VoiceTier.NEURAL,
    ) = VoiceSpec(id = id, name = id, language = language(code), provider = provider, tier = tier)

    private val catalog =
        VoiceCatalog(
            voices =
                listOf(
                    voice("fr-neural", "fr", tier = VoiceTier.NEURAL),
                    voice("fr-formant", "fr", provider = "espeak", tier = VoiceTier.FORMANT),
                    voice("en-neural", "en", tier = VoiceTier.NEURAL),
                    voice("fr-cloud", "fr", provider = "fish", tier = VoiceTier.CLOUD),
                ),
        )

    @Test
    fun `an explicit voice id is selected`() {
        val selection = VoiceSelector.select(catalog, voiceId = "fr-cloud")

        assertThat(selection).isInstanceOf(VoiceSelection.Selected::class.java)
        assertThat((selection as VoiceSelection.Selected).voice.id).isEqualTo("fr-cloud")
    }

    @Test
    fun `an unknown voice id is rejected and never substituted`() {
        val selection = VoiceSelector.select(catalog, voiceId = "missing")

        assertThat(selection).isInstanceOf(VoiceSelection.Rejected::class.java)
        assertThat((selection as VoiceSelection.Rejected).reason).contains("unknown voice id 'missing'")
    }

    @Test
    fun `a language prefers the neural local voice over formant and cloud`() {
        val selection = VoiceSelector.select(catalog, languageCode = "fr")

        assertThat((selection as VoiceSelection.Selected).voice.id).isEqualTo("fr-neural")
    }

    @Test
    fun `cloud voices are excluded unless allowed`() {
        val cloudOnly = VoiceCatalog(voices = listOf(voice("fr-cloud", "fr", provider = "fish", tier = VoiceTier.CLOUD)))

        assertThat(VoiceSelector.select(cloudOnly, languageCode = "fr"))
            .isInstanceOf(VoiceSelection.Rejected::class.java)
        assertThat(VoiceSelector.select(cloudOnly, languageCode = "fr", allowCloud = true))
            .isInstanceOf(VoiceSelection.Selected::class.java)
    }

    @Test
    fun `an unknown language is rejected`() {
        val selection = VoiceSelector.select(catalog, languageCode = "zz")

        assertThat(selection).isInstanceOf(VoiceSelection.Rejected::class.java)
        assertThat((selection as VoiceSelection.Rejected).reason).contains("no voice for language 'zz'")
    }

    @Test
    fun `without a language a neural local voice is selected by id tie-break`() {
        val selection = VoiceSelector.select(catalog)

        // Both fr-neural and en-neural are neural + local; the documented
        // tie-break is by id (stable, locale-independent) → "en-neural".
        val chosen = (selection as VoiceSelection.Selected).voice
        assertThat(chosen.id).isEqualTo("en-neural")
        assertThat(chosen.neural).isTrue()
        assertThat(chosen.cloud).isFalse()
    }

    @Test
    fun `an empty catalog is rejected`() {
        val selection = VoiceSelector.select(VoiceCatalog())

        assertThat(selection).isInstanceOf(VoiceSelection.Rejected::class.java)
    }
}
