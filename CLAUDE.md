# BlueCall

Android app (Kotlin, Jetpack Compose, NDK for Opus/RNNoise). See README.md for features, building and the two-phone test checklist.

## Workflow
- Work on a feature branch, never commit to `main` directly.
- Before starting new work, bring the branch up to date with `main`.
- After pushing changes, open a pull request into `main` and merge it (merge commit) in the same task. `main` must always be the latest codebase.
- Before pushing: `./gradlew testDebugUnitTest lintDebug assembleRelease` passes with no lint issues.

## Releases
- Bump `versionCode` and `versionName` in `app/build.gradle.kts`, and add `.github/release-notes/vX.Y.Z.md`.
- Pushing that runs `.github/workflows/release.yml`, which tests, builds, signs and publishes the release and creates the `vX.Y.Z` tag itself. Don't push tags by hand.
- Releases are pre-releases while `PRERELEASE` in the workflow is `"true"`.

## Constraints
- Nothing may run when BlueCall isn't in use: no boot receivers, jobs, wakeup alarms or sticky services. Everything stops through `BlueCallService.shutdown()`.
- Keep the call state machine (`call/CallStateMachine.kt`) pure and unit-tested.
