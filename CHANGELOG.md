# Changelog

All notable changes to `video-kernel-gradle` are documented in this file.

The format is based on [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Re-pinned workspace catalogue to 0.0.281 and conventions workspace plugin to 0.0.62; locks refreshed.
- Durable activation of `verifyNoGuardDuplication` guard.
- Adoption of the CNV-27 convention facades: `education.cccp.build.components.library`
  for `video-kernel-plugin` (N1 library) and `education.cccp.build.components.plugin`
  for `youtube-auth-plugin`, composing `library`/`gradle-plugin`, `publishing`,
  `quality`, `lint`, `kover` and `hygiene` from a single plugin id while
  keeping `publishing`, `hygiene` and `functional-test` explicit where required.
- Aligned the workspace catalogue pin on `0.0.279` in both sub-builds,
  refreshed the dependency locks, and replaced the hardcoded BOM platform
  literals in `youtube-auth-plugin` with the channel-aware
  `WorkspaceCatalogCoordinates.workspaceBomNotation` helper.
- Durably activated `verifyWorkspaceBomPin` and
  `verifyCentralPortalCentralized` in both sub-build `gradle.properties`.

### Added

- Adoption of the `education.cccp.build.hygiene` convention (CNV-HYG-3 rollout)
  via conditional `includeBuild` source substitution, `CHANGELOG.md` validation
  and SHA-pinned GitHub Actions across workflows.
- Composite action `.github/actions/checkout-conventions-source`.

### Validation

- Local gates: `compileKotlin compileTestKotlin validatePlugins --no-daemon --console=plain`
  green in both sub-builds.
- CI proof: manual `test.yml` run documented in the session report.
