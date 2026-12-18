# Contributing

Bug reports and ideas are welcome as [issues](https://github.com/dkarski/diceroller/issues). For larger changes,
open an issue first.

Please follow the [Code of conduct](CODE_OF_CONDUCT.md).

## Build

Set up [Ink Shared](#ink-shared) before running Gradle.

Requirements: JDK 17 and the Android SDK with Platform 35 and Build-Tools 35. Set `ANDROID_HOME`, or `sdk.dir` in
`local.properties`.

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/diceroller-*-debug.apk
```

The debug build uses the package `dev.dkarski.diceroller.debug`, so it installs next to the store version.

Before opening a pull request, run the same checks as CI:

```sh
python3 scripts/i18n_check.py
python3 scripts/launcher_icon.py check   # themed icon: the monochrome layer must be the mark alone
./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

UI checks on a connected Kompakt run only in a separate `.test` app, so the data of the `.debug` and store builds
stays untouched. Remove it afterwards with `adb uninstall dev.dkarski.diceroller.test`.

```sh
./gradlew :app:assembleDebug -PtestInstall
adb -s "$ANDROID_SERIAL" install -r "$(python3 -c 'import json,pathlib; p=pathlib.Path("app/build/outputs/apk/debug/output-metadata.json"); print(p.parent / json.loads(p.read_text())["elements"][0]["outputFile"])')"
python3 scripts/uitest.py smoke                    # every shared screen opens, arrow and system Back return
python3 scripts/l10n_shots.py --reset-test-data en pl ka ml   # screenshots of shared screens per language
python3 scripts/upgrade_test.py v1.0.0             # update over an older version keeps the settings
./gradlew :app:assembleMinifiedTest                # release-mode (R8) build of the .test app
```

After a dependency change run `python3 scripts/licenses.py` and commit its outputs (see `docs/licenses/README.md`).

The app targets the Mudita Kompakt (Android 12, API 31, 480×800 E Ink) and uses the
[Mudita Mindful Design](https://central.sonatype.com/artifact/com.mudita/MMD) components. Keep it light: no new
libraries or permissions without discussion first.

English in `app/src/main/res/values/strings.xml` is the source for all 63 languages. To add or change a text, see
[docs/TRANSLATIONS.md](docs/TRANSLATIONS.md).

## Ink Shared

For a pinned build, set `ORG_GRADLE_PROJECT_inkUiRepo` to the absolute path of a Maven
repository containing the Ink UI version in `gradle/libs.versions.toml`, including Gradle
module metadata. This also covers the test and licence scripts. With other dependencies
cached, run `./gradlew --offline :app:assembleDebug`.
This branch requires a local artifact until public distribution is available.

For work on Ink UI 0.2.0 sources, set `KOMPAKT_JAVA_HOME` to a JDK 17 installation
before sourcing `scripts/env.sh`. With JBR 21 the library targets different JVM versions
for Kotlin and Java. Then `./gradlew --offline --include-build "$UI" :app:assembleDebug`
uses the Ink Shared ui directory in place of the pinned artifact. Verify the pin without
substitution. Change the version, affected imports and [runtime notices](docs/licenses/README.md)
together. Revert that set together. Both 0.1.0 and 0.2.0 provide DottedDivider. Switching between them needs only
the catalog pin and regenerated notices. Check the selector, dedicated dice, settings
and language list in both themes. Run the smoke and views checks on the test package.

Ink Tools runs from the checkout with Python 3.12+ (required by the local dice configuration). Before and after a delivery, run
`python3 scripts/check-ink-tools.py` and compare `python3 scripts/store_shots.py --plan`.
Stop if integrity fails. Update the manifest `scripts/ink_tools.lock.json` and the files
it lists from one trusted delivery in a separate commit. Revert that commit to roll back.
Keep dice scenes and scripted rolls in `scripts/store_shots_config.py` and device operations in
`scripts/uitest.py`. Tools and UI can be updated independently.

## Pull requests

Pull requests are squash-merged. The title becomes the commit on `main` and, for `feat` and `fix`, a line in the
changelog. Automated release PRs are exempt from the subject capitalization check. Other titles follow
[Conventional Commits](https://www.conventionalcommits.org/), checked by CI:

| Type | Use for | Version |
|---|---|---|
| `feat` | a new or improved feature | minor |
| `fix` | a bug in a published version | patch |
| `perf` | a speed or memory improvement | patch |
| `docs`, `ci`, `build`, `chore`, `refactor`, `test` | everything else | none, not in the changelog |

`feat!:` marks a breaking change and makes a major release.

Write the subject for users, as one sentence that starts with a capital letter and has no final period:
`feat: Dice presets were added`, not `feat: add DiePreset enum`.
Judge them against the latest published release. Clearer texts are `feat`, not `fix`. A change to something that
is new in the same unreleased version is part of that `feat` and gets no line of its own.

If a pull request has several user-visible changes, list them at the end of its description. Each line becomes a
changelog entry:

```text
BEGIN_COMMIT_OVERRIDE
feat: Dice presets were added
fix: Combined rolls no longer reset after a language change
END_COMMIT_OVERRIDE
```

## Releasing

Releases are made by GitHub Actions only. The version lives in `version.txt`. `versionName` is read from it and
`versionCode` is derived from it (`1.2.3` becomes `1002003`). Do not edit it by hand.

1. After each merge to `main`, the Release workflow updates a pull request named `chore(release): vX.Y.Z` with
   the next version and the new `CHANGELOG.md` section.
2. Review the version and the changelog. The section becomes the release notes.
3. Check that CI passed, then squash-merge the release pull request. If the bot did not trigger CI, run
   *Actions > CI > Run workflow* on the release PR branch first.
4. The workflow tags the commit, creates a draft release, builds the APK, signs it and verifies the signing
   certificate, package name, `versionName` and `versionCode`. It then attaches `diceroller-X.Y.Z.apk` with its
   `.sha256` file and publishes the release.

Merging the release pull request is the only approval: nothing else waits for a click.

The release title is the tag, `vX.Y.Z`. The release notes are the changelog section without commit links, followed
by a link to the full comparison. A release with a notable change can get a short name after a colon. Use the same
name in InkApps:

```sh
gh release edit v1.1.0 --title "v1.1.0: Play in your language"
```

If signing or infrastructure fails, the release stays a draft. Correct the configuration, then run
*Actions > Release > Run workflow* on `main` with the tag, for example `v1.1.0`.
It builds the same tagged commit, verifies it and publishes the draft.
A published release is never rebuilt. If the app code has to change, delete the draft release and its tag, and
release a new version.

### Publishing in InkApps

1. Download `diceroller-X.Y.Z.apk` from the [release](https://github.com/dkarski/diceroller/releases/latest).
   To check it: `shasum -a 256 -c diceroller-X.Y.Z.apk.sha256`.
2. In the InkApps Developer Portal, add a new version of DiceRoller and upload this APK. Do not rebuild it.
3. Use the release notes, shortened if needed, as the changelog.
4. Submit it for review. When the status is *Accepted*, release the version.

### Signing

The signing key is not in the repository. GitHub stores it in the `release` environment, which only `main` can
use, so pull request builds cannot read it. It has no required reviewers: merging the release pull request is the
only approval. The release APK is built without the key. A separate job, which runs no code from the repository,
signs it with `apksigner` and only signs tags that are part of `main`. Workflow actions are pinned to commit SHAs
and updated by Dependabot.

| Name | Kind | Content |
|---|---|---|
| `RELEASE_KEYSTORE_BASE64` | secret | the keystore file, base64-encoded |
| `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` | secrets | keystore credentials |
| `RELEASE_CERT_SHA256` | variable | SHA-256 of the signing certificate |

Every version must be signed with the same key. Android rejects an update signed with another key, so users would
have to uninstall the app and lose their data. Never replace the signing key of a released app. Keep an offline backup of the keystore and its passwords.

To sign a release build locally, add these to `local.properties`, which Git ignores:

```properties
release.storeFile=/absolute/path/to/keystore.jks
release.storePassword=...
release.keyAlias=...
release.keyPassword=...
```

## License

By contributing, you agree that your contributions are licensed under the [Apache License 2.0](LICENSE).


Device commands require the intended `ANDROID_SERIAL`. Read [device readiness](docs/DEVICE.md) before installation or UI checks; build first and install on that serial only.
