package video.kernel.voice

/**
 * Binary HTTP seam for cloud TTS engines (HF-VOICE-PROVIDER consolidation 0.11.0).
 *
 * The publish seam ([video.kernel.publish.HttpTransport]) carries a `String`
 * body — fine for JSON, wrong for audio. A cloud TTS answers with **bytes**
 * (MP3/WAV), so this dedicated seam mirrors it with a [ByteArray] payload. The
 * interface and the response are pure data (N1); the JDK implementation stays
 * N2 (`JdkTtsHttpTransport`).
 *
 * Never throws: a transport failure yields a negative status so the caller
 * degrades instead of crashing the build.
 */
public fun interface TtsHttpTransport {
    public fun post(
        url: String,
        headers: Map<String, String>,
        body: ByteArray,
    ): TtsHttpResponse
}

/** Outcome of a cloud TTS HTTP call: an HTTP status and the raw audio bytes. */
public data class TtsHttpResponse(
    val statusCode: Int,
    val body: ByteArray = ByteArray(0),
) {
    val isSuccess: Boolean get() = statusCode in 200..299

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TtsHttpResponse) return false
        return statusCode == other.statusCode && body.contentEquals(other.body)
    }

    override fun hashCode(): Int = 31 * statusCode + body.contentHashCode()
}
