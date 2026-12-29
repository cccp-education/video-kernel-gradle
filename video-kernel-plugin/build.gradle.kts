plugins {
    `java-library`
    `maven-publish`
    id("org.jetbrains.kotlin.jvm")
    id("education.cccp.build.publishing")
    id("education.cccp.build.lint")
    // CNV-21-4 — frozen quality convention (explicit API, ABI, locking).
    id("education.cccp.build.quality")
}

group = "education.cccp"
// CNV-16 — JitPack derives the published version from the git tag; local/CI
// builds keep the released default.
version = providers.gradleProperty("version").getOrElse("0.11.2")
// MEM-LINT-ADOPTION (S-326) — `VERSION_25.ordinal` is 24 (the enum counts
// VERSION_1_1..1_8 as its first eight constants): the kernel was silently built
// for JVM 24 while the rest of the workspace targets 25.
kotlin.jvmToolchain(25)

dependencies {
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
