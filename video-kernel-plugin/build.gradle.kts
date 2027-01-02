import build.workspace.WorkspaceCatalogCoordinates

plugins {
    // CNV-27 — ergonomic components facade for contract libraries: library,
    // quality, lint and kover composed from the conventions source tree.
    id("education.cccp.build.components.library")
    id("education.cccp.build.publishing")
    // CNV-HYG-3 — engineering hygiene convention resolved from the conventions
    // source tree (see `settings.gradle.kts` source substitution).
    id("education.cccp.build.hygiene")
}

// CNV-HYG-3 — `video-kernel-plugin/` is the Gradle build directory while the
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
// CNV-16 — JitPack derives the published version from the git tag; local/CI
// builds keep the released default.
version = providers.gradleProperty("version").getOrElse("0.11.2")
// MEM-LINT-ADOPTION (S-326) — `VERSION_25.ordinal` is 24 (the enum counts
// VERSION_1_1..1_8 as its first eight constants): the kernel was silently built
// for JVM 24 while the rest of the workspace targets 25.
kotlin.jvmToolchain(25)

// PINS-BOM-5 — channel-aware workspace-bom platform derived from the `ws` catalogue.
val workspaceBomPlatform: String =
    WorkspaceCatalogCoordinates.workspaceBomNotation(
        providers.gradleProperty("channel").getOrElse("central"),
        ws.versions.workspace.bom
            .get(),
    )

dependencies {
    compileOnly(platform(workspaceBomPlatform))
    testImplementation(platform(workspaceBomPlatform))

    // Neutral ports/model expose the pure N0 i18n contract (SupportedLanguage).
    api(ws.i18n.contracts)
    implementation(kotlin("stdlib-jdk8"))

    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.assertj)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

publishingConventions {
    publicationType = "LIBRARY"
    website = "https://github.com/cccp-education/video-kernel-gradle"
    vcsUrl = "https://github.com/cccp-education/video-kernel-gradle.git"
    pomName = "VideoKernel"
    pomDescription =
        "N1 shared library — engine-neutral video model and ports " +
        "(segments, visual sources, production plan, video engine, segment source)."
}

java {
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
    repositories {
        mavenCentral()
    }
}
