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
public data class TikTokPublication(
    val videoFile: File,
    val title: String,
    val caption: String = "",
    val hashtags: List<String> = emptyList(),
)

/** Outcome of one TikTok publication attempt (the publisher never throws). */
public sealed interface TikTokPublicationResult {
    public data class Published(
        val publishId: String,
        val status: String,
    ) : TikTokPublicationResult

    public data class Degraded(
        val reason: String,
    ) : TikTokPublicationResult

    public data class Failed(
        val reason: String,
    ) : TikTokPublicationResult
}
