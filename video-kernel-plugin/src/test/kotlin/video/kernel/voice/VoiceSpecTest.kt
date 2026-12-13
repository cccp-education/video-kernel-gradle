package video.kernel.voice

import contracts.i18n.LanguageCatalog
import contracts.i18n.SupportedLanguage
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

/**
 * TDD — pure voice description and tier (HF-VOICE-PROVIDER EPIC A US-A-1).
 */
class VoiceSpecTest {
    private fun language(code: String): SupportedLanguage = LanguageCatalog.findByCode(code)!!

    @Test
    fun `a voice spec keeps its declared fields`() {
        val voice =
            VoiceSpec(
                id = "fr-piper",
                name = "French (Piper siwis)",
                language = language("fr"),
                provider = "piper",
                tier = VoiceTier.NEURAL,
            )

        assertThat(voice.id).isEqualTo("fr-piper")
        assertThat(voice.name).isEqualTo("French (Piper siwis)")
        assertThat(voice.language.code).isEqualTo("fr")
        assertThat(voice.provider).isEqualTo("piper")
        assertThat(voice.tier).isEqualTo(VoiceTier.NEURAL)
    }

    @Test
    fun `neural and cloud flags are derived from the tier`() {
        assertThat(VoiceSpec("a", "a", language("fr"), provider = "p", tier = VoiceTier.FORMANT).neural).isFalse()
        assertThat(VoiceSpec("a", "a", language("fr"), provider = "p", tier = VoiceTier.FORMANT).cloud).isFalse()

        assertThat(VoiceSpec("b", "b", language("fr"), provider = "p", tier = VoiceTier.NEURAL).neural).isTrue()
        assertThat(VoiceSpec("b", "b", language("fr"), provider = "p", tier = VoiceTier.NEURAL).cloud).isFalse()

        assertThat(VoiceSpec("c", "c", language("fr"), provider = "p", tier = VoiceTier.CLOUD).neural).isTrue()
        assertThat(VoiceSpec("c", "c", language("fr"), provider = "p", tier = VoiceTier.CLOUD).cloud).isTrue()
    }

    @Test
    fun `a blank id is rejected`() {
        assertThatThrownBy { VoiceSpec(" ", "name", language("fr"), provider = "p") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("id must not be blank")
    }

    @Test
    fun `a blank name is rejected`() {
        assertThatThrownBy { VoiceSpec("id", "", language("fr"), provider = "p") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("name must not be blank")
    }

    @Test
    fun `a blank provider is rejected`() {
        assertThatThrownBy { VoiceSpec("id", "name", language("fr"), provider = " ") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("provider must not be blank")
    }

    @Test
    fun `speaks matches the language code case-insensitively`() {
        val voice = VoiceSpec("id", "name", language("fr"), provider = "p")

        assertThat(voice.speaks("fr")).isTrue()
        assertThat(voice.speaks("FR")).isTrue()
        assertThat(voice.speaks("en")).isFalse()
    }
}
