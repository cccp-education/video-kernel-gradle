package video.kernel.voice

import contracts.i18n.LanguageCatalog
import contracts.i18n.SupportedLanguage
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

/**
 * TDD — pure voice registry and filters (HF-VOICE-PROVIDER EPIC A US-A-1).
 */
class VoiceCatalogTest {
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
    fun `find returns the voice by id`() {
        assertThat(catalog.find("fr-neural")?.id).isEqualTo("fr-neural")
        assertThat(catalog.find("missing")).isNull()
    }

    @Test
    fun `byLanguage filters case-insensitively`() {
        assertThat(catalog.byLanguage("fr").map { it.id })
            .containsExactlyInAnyOrder("fr-neural", "fr-formant", "fr-cloud")
        assertThat(catalog.byLanguage("EN").map { it.id }).containsExactly("en-neural")
        assertThat(catalog.byLanguage("zz")).isEmpty()
    }

    @Test
    fun `byTier filters on the voice class`() {
        assertThat(catalog.byTier(VoiceTier.FORMANT).map { it.id }).containsExactly("fr-formant")
        assertThat(catalog.byTier(VoiceTier.CLOUD).map { it.id }).containsExactly("fr-cloud")
    }

    @Test
    fun `neural filters out formant voices`() {
        assertThat(catalog.neural().map { it.id })
            .containsExactlyInAnyOrder("fr-neural", "en-neural", "fr-cloud")
    }

    @Test
    fun `local filters out cloud voices`() {
        assertThat(catalog.local().map { it.id })
            .containsExactlyInAnyOrder("fr-neural", "fr-formant", "en-neural")
    }

    @Test
    fun `duplicate voice ids are rejected`() {
        assertThatThrownBy {
            VoiceCatalog(
                voices =
                    listOf(
                        voice("dup", "fr"),
                        voice("dup", "en"),
                    ),
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("voice ids must be unique")
    }

    @Test
    fun `an empty catalog is valid`() {
        assertThat(VoiceCatalog().voices).isEmpty()
    }
}
