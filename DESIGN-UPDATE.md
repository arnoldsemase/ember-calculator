# Ember Calculator 1.1.0 — Ember design refresh

Native Kotlin / Jetpack Compose implementation of the black, charcoal and crimson reference. No mockup assets are used as the UI. The original package ID, database, navigation destinations, settings and mathematical engines are preserved.

- Scientific mode is now the initial view; Standard mode remains one tap away.
- Two-line brand header and labeled Tools / History / Settings actions.
- Framed result display, compact memory pills, science panel and crimson operator keys.
- Explicit opening and closing parenthesis keys, with unmatched closing parentheses ignored and multiplication inserted before an opening parenthesis after an operand.
- Smaller viewports scroll instead of clipping keys; wider landscape viewports use two columns. Existing light/system theme settings remain available.
- Smart Tools hub and shared palette/card surfaces refreshed.

## Validation
15 standalone JVM checks of the original expression evaluator passed, including parentheses, the expression from the reference (correct result: 7), trigonometry, factorial, reciprocal, percentages and division-by-zero handling. A reference-expression regression test was added to the existing JUnit suite. Android compilation, emulator rendering and device interaction were not verified here: the environment does not include an Android SDK or Gradle installation.

## Build
The original `.github/workflows/build.yml` remains included. Run **Build APK** manually in GitHub Actions, then download the `ember-calculator` artifact after a successful build. The existing release build uses the debug signing configuration for sideloading; configure a stable production signing key before store publishing. Local commands with Gradle 8.9, JDK 17 and Android SDK 35: `gradle testDebugUnitTest assembleRelease`.
