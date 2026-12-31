
plugins {
    alias(libs.plugins.plugin.publish)
    // CNV-27 — ergonomic borough facade: gradle-plugin, publishing, quality,
    // lint, kover and hygiene composed from the conventions source tree.
    id("education.cccp.build.borough.plugin")
    id("education.cccp.build.functional-test")
}

// CNV-HYG-3 — `youtube-auth-plugin/` is the Gradle build directory while the
// git repository root holds `.github/` and `CHANGELOG.md`.
hygieneConventions {
    actionsPinned {
        enabled = true
        rootDir = rootProject.projectDir.parentFile
    }
    changelog {
        enabled = true
        file = "../CHANGELOG.md"
    }
    evals {
        enabled = true
    }
}

group = "education.cccp"
// HF-YOUTUBE-AUTH — US-4: isolated cookie-free browser profile.
// MEM-CAT-ROLLOUT — self version derived from the published workspace catalog.
// A release may still pass -Pversion explicitly (JitPack tag-derived build).
version = providers.gradleProperty("version").orElse(ws.versions.youtube.auth.plugin).get()

// GBL-014 — the Central BOM is a real platform; the JitPack BOM POM loses
// `dependencyManagement` (not a valid platform) so the platform coordinate is
// channel-projected (same pattern as bakery-gradle, S-272).
val centralChannel = providers.gradleProperty("channel").getOrElse("central") == "central"

dependencies {
    // Cross-borough versions (kotlin/cucumber/junit) ride the workspace BOM.
    // GBL-014 — channel-projected platform (Central = real platform, JitPack = POM-only).
    // Issue #5 — build-time only: publishing the platform pushed its
    // kotlin-stdlib 2.5.0 constraint onto the consumer's buildscript classpath.
    if (centralChannel) {
        compileOnly(platform("education.cccp:workspace-bom:0.0.268"))
        testImplementation(platform("education.cccp:workspace-bom:0.0.268"))
    } else {
        compileOnly(platform("com.github.cccp-education.workspace-bom:workspace-bom:0.0.251"))
        testImplementation(platform("com.github.cccp-education.workspace-bom:workspace-bom:0.0.251"))
    }
    // Issue #5 — the stdlib is provided by the Gradle runtime; never publish it.
    compileOnly(kotlin("stdlib-jdk8"))

    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.assertj)

    // Cucumber BDD — acceptance for the pure OAuth domain.
    testImplementation(libs.cucumber.java)
    testImplementation(libs.cucumber.junit.platform.engine)
    testImplementation(libs.cucumber.picocontainer)
    testImplementation(libs.junit.platform.suite)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Cucumber BDD — features in src/test/resources/features, steps in src/test/kotlin/video/auth/scenarios.
sourceSets.test {
    resources.srcDir("src/test/resources/features")
}

val cucumberTest =
    tasks.register<Test>("cucumberTest") {
        description = "Runs Cucumber BDD tests"
        group = "verification"
        testClassesDirs =
            sourceSets.test
                .get()
                .output.classesDirs
        classpath = configurations.testRuntimeClasspath.get() +
            sourceSets.test.get().output +
            sourceSets.main.get().output +
            files(
                tasks
                    .named("jar")
                    .get()
                    .outputs.files,
            )

        dependsOn(tasks.classes)
        useJUnitPlatform {
            excludeEngines("junit-jupiter")
        }
        filter {
            includeTestsMatching("video.auth.scenarios.CucumberRunner")
        }
        systemProperty("cucumber.junit-platform.naming-strategy", "long")
        val cucumberTags = project.findProperty("cucumber.tags")?.toString() ?: "not @wip"
        systemProperty("cucumber.filter.tags", cucumberTags)
    }

tasks.named("check") { dependsOn(cucumberTest) }

// Expose the plugin artefact version in the jar manifest (diagnostics / N3).
tasks.named<Jar>("jar") {
    manifest {
        attributes["Implementation-Version"] = project.version
    }
}

gradlePlugin {
    plugins {
        create("youtubeAuth") {
            id = "education.cccp.video.auth"
            implementationClass = "video.auth.YouTubeAuthPlugin"
            displayName = "YouTube Auth Plugin"
            description = "Gradle N1 plugin providing the obtainYouTubeRefreshToken task " +
                "(OAuth 2.0 loopback flow) to obtain a YouTube refresh token reusable " +
                "by consumer boroughs (video-kernel)."
            tags.set(listOf("youtube", "oauth", "video", "authentication"))
        }
    }
    website = "https://github.com/cccp-education/video-kernel-gradle"
    vcsUrl = "https://github.com/cccp-education/video-kernel-gradle.git"
}

publishingConventions {
    publicationType = "PLUGIN"
    pomName = "YouTube Auth Gradle Plugin"
    pomDescription =
        "Gradle N1 plugin providing the obtainYouTubeRefreshToken task " +
        "(OAuth 2.0 loopback flow): obtains a YouTube refresh token consumed " +
        "by video boroughs (capsule, hyperframes) through the video.kernel.publish port."
}

publishing {
    repositories {
        mavenCentral()
    }
}
