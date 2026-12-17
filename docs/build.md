# Building from source

LaunchRelay is a native Java Android application with no third-party runtime dependencies.

## Requirements

- JDK 17 (tested with Temurin 17.0.21.1+2)
- Android SDK platform 36 and Build Tools 35.0.0
- Internet access on the first build to obtain the pinned Gradle distribution and build dependencies

Set JAVA_HOME and ANDROID_HOME. Review the required SDK licences when installing SDK components.

Gradle 8.13 and its distribution checksum are pinned in the wrapper; Android Gradle Plugin 8.13.2 is pinned in the root build file. Dependency checksums are committed in gradle/verification-metadata.xml.

```sh
./gradlew --dependency-verification strict clean :app:assembleRelease :app:lintRelease
```

On Windows use gradlew.bat instead. The unsigned APK is app/build/outputs/apk/release/app-release-unsigned.apk. For local debugging, use :app:assembleDebug. Debug and release builds must not be mixed when updating an installed app.

Do not turn off dependency verification to work around an unexpected checksum. Review the artifact against its upstream source first.

## Tests

The request parser and mapping model can be tested without Android:

```sh
mkdir -p test-classes
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d test-classes \
  app/src/main/java/launchrelay/core/LaunchRequest.java \
  app/src/main/java/launchrelay/core/LaunchMapping.java \
  tests/launchrelay/core/LaunchRequestTest.java \
  tests/launchrelay/core/LaunchMappingTest.java
java -cp test-classes launchrelay.core.LaunchRequestTest
java -cp test-classes launchrelay.core.LaunchMappingTest
```

The two test programs cover 63 parser and mapping cases. Test activity lifecycle, persistence, actual foreground launch and upgrades on a TV separately.

## Release signing

The permanent application ID is io.github.alphabitical.launchrelay. Keep it and the release signing key unchanged for compatible updates. Increment versionCode on each release. Signing keys and passwords do not belong in Git.

Build an unsigned release, check alignment with zipalign, sign locally with apksigner, and verify the result:

```sh
apksigner verify --verbose --print-certs launchrelay-1.0.0.apk
```

The signed 1.0.0 APK has the following SHA-256 checksum (29,431 bytes):

```text
434a85758abece54a900a114f6f61785ec59d2dc1de00f7a8e01bf294f8fbc05
```

Compare the downloaded APK against this value using `sha256sum` on Linux or `Get-FileHash -Algorithm SHA256` in PowerShell.

The release certificate SHA-256 fingerprint is:

```text
d41cbf5b66b43e9b73287d3c1277c8306d0aca92ace1461c02096aff9888ca49
```

Two clean unsigned builds in the same Windows environment produced identical bytes. Builds on a second machine have not been verified. Lint passes with known warnings about the dispatch activity, typography and TV banner density.
