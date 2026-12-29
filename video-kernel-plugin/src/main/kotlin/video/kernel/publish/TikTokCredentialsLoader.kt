package video.kernel.publish

import java.io.File

/** Reads the gitignored `tiktok.yaml` (simple `key: value`, `#` comments). */
public object TikTokCredentialsLoader {
    public fun load(file: File?): TikTokCredentials? {
        if (file == null || !file.isFile) return null
        val values = linkedMapOf<String, String>()
        file.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
            val separator = trimmed.indexOf(':')
            if (separator <= 0) return@forEach
            val key =
                trimmed
                    .substring(0, separator)
                    .trim()
                    .lowercase()
                    .replace('-', '_')
            val value = trimmed.substring(separator + 1).trim().removeSurrounding("\"")
            if (key.isNotEmpty() && value.isNotEmpty()) values[key] = value
        }
        val token = values["access_token"] ?: values["token"] ?: return null
        return TikTokCredentials(
            accessToken = token,
            openId = values["open_id"].orEmpty(),
            privacyLevel = values["privacy_level"] ?: "SELF_ONLY",
        )
    }
}
