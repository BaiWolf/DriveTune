<div align="center">

<img src="assets/drivetune.svg" width="128" height="128" alt="DriveTune" />

# DriveTune

Independent Android music client with a Xiaomi CarWith compatibility build.

[Releases](https://github.com/BaiWolf/DriveTune/releases) · [Issues](https://github.com/BaiWolf/DriveTune/issues) · [Source](https://github.com/BaiWolf/DriveTune)

</div>

## What this fork changes

DriveTune is based on [InterTune](https://github.com/ItzSkyeYT/InterTune), [OuterTune](https://github.com/OuterTune/OuterTune) and [InnerTune](https://github.com/z-huang/InnerTune). It preserves their music player and standard Android media service, with independent branding and a separate release/update channel.

The compatibility build registers `com.kugou.android.lite` solely to use CarWith’s standard Android media projection path. **It is not KuGou Music or an official Xiaomi product, does not contain KuGou's private API/signature, and does not use an official KuGou account.** It cannot coexist with the genuine KuGou Lite application under the same Android user. Back up any relevant data before switching; Android will reject updates signed by a different developer. Please use DriveTune only as a personal interoperability tool.

The initial compatibility approach was tested on Xiaomi 15 / CarWith 4.0.25 with song selection, metadata/artwork, playback, pause and resume. The source-built releases need their own compatibility verification.

## Install and updates

- Get only the `DriveTune-…-core-release-….apk` asset from this repository's [Releases](https://github.com/BaiWolf/DriveTune/releases).
- In DriveTune, enable Settings → Updates → Check for updates. Optional background checks notify when a new release is available. Android asks for confirmation before installing.
- The release is signed with the same independent developer certificate as the original compatibility test. SHA-256 checksums accompany each APK.
- A distinct app version is mapped from the upstream versionCode, with two decimal positions reserved for fork revisions. The original InterTune version is shown in About.
- This fork's updater contacts only `BaiWolf/DriveTune` releases, and verifies the downloaded application's package name, version and signing certificate before handing it to the Android installer.

## Maintenance

The `carwith` branch tracks stable upstream tags, not upstream development branches. A GitHub Action checks for newly published official stable releases daily, prepares a synchronization branch and opens a reminder issue with a link to create the update PR. The maintainer opens, reviews and merges the PR; the workflow has no approval or merge permission. A merge or push to `carwith` builds the unsigned Core APK and runs update-source tests. A separate signing job validates the package and signs it before releasing and attaching its checksum. For a fork-only release, increment `driveTuneRevision` in `app/build.gradle.kts` (0–99 per upstream version). No maintainer signing key is committed.

## Build from source

Clone including submodules, use JDK 21 and Android SDK 36, including stable NDK `29.0.14206865` and CMake `3.31.6` (the fork overrides the upstream r29 preview NDK pin without changing submodule commits):

```sh
git clone --recurse-submodules https://github.com/BaiWolf/DriveTune.git
cd DriveTune
./gradlew :app:assembleCoreRelease
```

A locally built unsigned APK must be signed before installation. Only APKs signed by the same developer can update one another.

## Support and licence

Please use this fork's [issue tracker](https://github.com/BaiWolf/DriveTune/issues) for problems with the compatibility build. Do not report fork-specific problems to InterTune, KuGou or Xiaomi. DriveTune does not use InterTune's own update, poll, donor or report services. Its source, including all upstream copyright and license notices, is provided under [GPL-3.0](LICENSE). Many thanks to the upstream projects and contributors.
