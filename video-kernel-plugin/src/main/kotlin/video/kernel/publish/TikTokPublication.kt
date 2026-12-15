package video.kernel.publish

import java.io.File

/**
 * The neutral TikTok publication input, built from a `CampaignBundle` manifest
 * entry (`{language, platform, videoFile, metadata}`).
 *
 * The distribution layer never re-crops or re-encodes: the video file is the one
 * produced by the campaign renderer, and the metadata is the one authored
 * upstream.
 */
data class TikTokPublication(
    val videoFile: File,
    val title: String,
    val caption: String = "",
    val hashtags: List<String> = emptyList(),
)

/** Outcome of one TikTok publication attempt (the publisher never throws). */
sealed interface TikTokPublicationResult {
    data class Published(
        val publishId: String,
        val status: String,
    ) : TikTokPublicationResult

    data class Degraded(
        val reason: String,
    ) : TikTokPublicationResult

    data class Failed(
        val reason: String,
    ) : TikTokPublicationResult
}
