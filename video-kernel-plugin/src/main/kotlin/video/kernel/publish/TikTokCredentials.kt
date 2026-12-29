package video.kernel.publish

/**
 * TikTok OAuth credentials, loaded from a **gitignored** `tiktok.yaml`
 * (secrets never in code, redacted in logs).
 *
 * The Content Posting API authenticates with a user access token; `open_id` and
 * `privacy_level` come from the same file. A missing token degrades the
 * publication (never a build failure unless the caller opts into `strict`).
 *
 * **The secret never leaks**: [toString] is overridden to redact the access
 * token so a careless log line cannot print it.
 */
public data class TikTokCredentials(
    val accessToken: String,
    val openId: String = "",
    val privacyLevel: String = "SELF_ONLY",
) {
    public fun canPublish(): Boolean = missingFields().isEmpty()

    /** Names of the missing fields (never their values) — actionable, secret-free. */
    public fun missingFields(): List<String> = buildList { if (accessToken.isBlank()) add("access_token") }

    override fun toString(): String = "TikTokCredentials(accessToken=***, openId=$openId, privacyLevel=$privacyLevel)"
}
