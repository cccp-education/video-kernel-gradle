package video.kernel.voice

import contracts.i18n.LanguageCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * HF-VOICE-PROVIDER consolidation — [VoiceMapping] forward/reverse lookups and
 * the [VoiceCatalog] projection (0.11.1: reverse lookups for capsule adoption).
 */
class VoiceMappingTest {
    @Test
    fun `forward and reverse piper lookups are consistent`() {
        assertEquals("fr_FR-siwis-medium", VoiceMapping.piperModel("fr"))
        assertEquals("fr", VoiceMapping.codeByPiperModel("fr_FR-siwis-medium"))
        assertNull(VoiceMapping.codeByPiperModel("unknown-model"))
    }

    @Test
    fun `the espeak voice is the bare code and reverse maps to it`() {
        assertEquals("fr", VoiceMapping.espeakVoice("fr"))
        assertEquals("fr", VoiceMapping.codeByEspeakVoice("fr"))
        assertNull(VoiceMapping.codeByEspeakVoice("zz"))
    }

    @Test
    fun `the catalog exposes one neural and one formant voice per language`() {
        val catalog = VoiceMapping.voiceCatalog()
        assertEquals(LanguageCatalog.ALL.size * 2, catalog.voices.size)
    }
}
