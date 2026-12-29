package video.kernel.voice

import contracts.i18n.LanguageCatalog

/**
 * Per-language Piper model + espeak voice, projected as the neutral
 * [VoiceCatalog] (HF-VOICE-PROVIDER consolidation 0.11.0).
 *
 * The kernel carries the *voice model* ([VoiceSpec]/[VoiceCatalog]/[VoiceSelector]);
 * this object carries the **shared per-language table** so both engines stop
 * duplicating it (seuil « factoriser à 2 », amendement S-195). It is pure data —
 * no binary, no network, no Gradle (see `video.ci.KernelBoundaryAudit`).
 *
 * Covers all [LanguageCatalog] languages (22). Piper model keys are validated
 * against the rhasspy/piper-voices registry (`voices.json`).
 */
public object VoiceMapping {
    private val piperModelByCode: Map<String, String> =
        mapOf(
            "fr" to "fr_FR-siwis-medium",
            "en" to "en_US-lessac-medium",
            "es" to "es_ES-carlfm-x_low",
            "de" to "de_DE-thorsten-medium",
            "zh" to "zh_CN-huayan-medium",
            "hi" to "hi_IN-cmu-medium",
            "ar" to "ar_JO-kareem-medium",
            "bn" to "bn_IN-mms-medium",
            "pt" to "pt_BR-francisca-medium",
            "ru" to "ru_RU-irina-medium",
            "ur" to "ur_PK-gul-medium",
            "it" to "it_IT-paola-medium",
            "nl" to "nl_NL-pim-medium",
            "el" to "el_GR-rapunzelina-medium",
            "tr" to "tr_TR-dfki-medium",
            "vi" to "vi_VN-vais1000-medium",
            "th" to "th_TH-tsync2-medium",
            "id" to "id_ID-news_tts-medium",
            "ko" to "ko_KR-kss-medium",
            "ja" to "ja_JA-hi_fi_captain-medium",
            "sr" to "sr_RS-serbski_institut-medium",
            "fa" to "fa_IR-amir-medium",
        )

    public fun piperModel(code: String): String? = piperModelByCode[code]

    /** espeak accepts the bare ISO 639-1 code for every supported language. */
    public fun espeakVoice(code: String): String? = if (piperModelByCode.containsKey(code)) code else null

    public fun supportedCodes(): Set<String> = piperModelByCode.keys

    private val piperCodeByModel: Map<String, String> =
        piperModelByCode.entries.associate { (code, model) -> model to code }

    /** The language code whose Piper model is [model], or `null` (reverse lookup). */
    public fun codeByPiperModel(model: String): String? = piperCodeByModel[model]

    /** The language code whose espeak voice is [voice] (identity), or `null`. */
    public fun codeByEspeakVoice(voice: String): String? = voice.takeIf { piperModelByCode.containsKey(it) }

    /**
     * Exposes the mapping as the neutral [VoiceCatalog]: one Piper (`NEURAL`) +
     * one espeak (`FORMANT`) voice per [LanguageCatalog] language.
     */
    public fun voiceCatalog(): VoiceCatalog =
        VoiceCatalog(
            voices =
                LanguageCatalog.ALL.flatMap { language ->
                    val code = language.code
                    listOfNotNull(
                        piperModel(code)?.let {
                            VoiceSpec(
                                id = "piper-$code",
                                name = "Piper (${language.nativeName})",
                                language = language,
                                provider = "piper",
                                tier = VoiceTier.NEURAL,
                            )
                        },
                        espeakVoice(code)?.let {
                            VoiceSpec(
                                id = "espeak-$code",
                                name = "espeak (${language.nativeName})",
                                language = language,
                                provider = "espeak",
                                tier = VoiceTier.FORMANT,
                            )
                        },
                    )
                },
        )
}
