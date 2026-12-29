package video.auth

import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import video.auth.oauth.GoogleTokenExchanger
import video.auth.oauth.JdkJsonGetTransport
import video.auth.oauth.JsonGetTransport
import video.auth.oauth.LoopbackOAuthReceiver
import video.auth.oauth.OAuthRedirectReceiver

/**
 * DSL extension `youtubeAuth { }` of the YouTube Auth plugin
 * (HF-YOUTUBE-AUTH US-2).
 *
 * @property credentialsFile gitignored `youtube.yaml` the token is written into
 *                           (default `youtube.yaml`, resolved against the project dir).
 * @property port            loopback port (default `8765`); the matching
 *                           `http://localhost:8765/` redirect URI must be
 *                           registered on the OAuth client.
 * @property scope           OAuth scope (default `…/auth/youtube.upload`).
 * @property openBrowser     open the consent URL in a browser (default `true`).
 * @property browserExecutable explicit Chrome/Chromium binary; blank auto-detects
 *                           (default `""`).
 * @property browserProfileDir isolated profile base directory; blank resolves to
 *                           `<buildDir>/youtube-auth/browser-profile` (default `""`).
 * @property freshBrowserProfile start from a brand-new cookie-less session on every run
 *                           (default `true`). `false` reuses the isolated profile.
 * @property timeoutSeconds  how long to wait for the redirect (default `300`).
 * @property verifyChannelId target channel checked by `verifyYouTubeCredentials`
 *                           (default `""` — falls back to the file's `channelId`).
 * @property verifyStrict    fail the preflight on an unusable/mismatched credential
 *                           (default `true`).
 * @property receiver        redirect-receiver seam (test-injectable).
 * @property exchanger       token-exchange seam (test-injectable).
 * @property channelTransport authenticated JSON GET seam (test-injectable).
 */
public abstract class YouTubeAuthExtension {
    public abstract val credentialsFile: Property<String>

    public abstract val port: Property<Int>

    public abstract val scope: Property<String>

    public abstract val openBrowser: Property<Boolean>

    public abstract val browserExecutable: Property<String>

    public abstract val browserProfileDir: Property<String>

    public abstract val freshBrowserProfile: Property<Boolean>

    public abstract val timeoutSeconds: Property<Long>

    public abstract val verifyChannelId: Property<String>

    public abstract val verifyStrict: Property<Boolean>

    @get:Internal
    public abstract val receiver: Property<OAuthRedirectReceiver>

    @get:Internal
    public abstract val exchanger: Property<GoogleTokenExchanger>

    @get:Internal
    public abstract val channelTransport: Property<JsonGetTransport>

    init {
        credentialsFile.convention("youtube.yaml")
        port.convention(8765)
        scope.convention(YouTubeConsentUrl.YOUTUBE_UPLOAD_SCOPE)
        openBrowser.convention(true)
        browserExecutable.convention("")
        browserProfileDir.convention("")
        freshBrowserProfile.convention(true)
        timeoutSeconds.convention(300L)
        verifyChannelId.convention("")
        verifyStrict.convention(true)
        receiver.convention(LoopbackOAuthReceiver())
        exchanger.convention(GoogleTokenExchanger())
        channelTransport.convention(JdkJsonGetTransport())
    }
}
