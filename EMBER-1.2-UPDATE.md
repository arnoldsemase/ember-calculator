# Ember 1.2.0 — local-first platform

The launcher opens a new native Compose hub with six modules. The existing calculator and its tools remain accessible. Tap the calculator brand logo to return to the hub.

- Studio: create calculators with 1–8 named numeric inputs, a formula, and live evaluation using the existing deterministic math engine. Store up to 100 templates locally. Import/export JSON and share a template file through the Android share sheet. Recipients save the attachment and use Studio > Import. A template is data, not executable code.
- Lens: bundled ML Kit Latin text recognition from gallery images or a camera-app thumbnail. Review/correct the extracted text and reduce it to one supported expression before calculating. It is not a handwriting, receipt-total, or arbitrary equation solver. Bundling OCR increases APK size.
- Workspace: the existing Smart Pad, with one locally persisted notebook and live results. Cached exchange rates are used where available.
- Intelligence: a deterministic English-pattern math guide (percentage, discount, square root, arithmetic) plus direct expressions. Not an LLM or an arbitrary word-problem solver.
- Marketplace: eight built-in templates. No public uploads, cloud marketplace, account system or remote discovery.
- Calculator: existing v1.1 interface, engine, history and settings retained.

No new paid server or API key is required. Currency refresh still uses the network; third-party SDKs can have their own data practices. The app ID is unchanged, versionCode 5 / versionName 1.2.0. Existing signing workflow unchanged; updating installed builds requires the same signing key.

## Build / validation

Run GitHub Actions > Build APK. The workflow now runs `gradle testDebugUnitTest` before `gradle assembleRelease` and uploads the existing `ember-calculator` artifact. Standalone Kotlin checks of Studio and guided math passed; Compose, Android storage, navigation, OCR and the APK have not been compiled or device-tested in this environment. Verify these on a device before publishing.

Smoke test: launch and open every tile; create profit template with cost=250, price=400, quantity=20 → 3000; save/relaunch; share and reimport; check Workspace survives relaunch; use Lens with a clear printed expression; solve `15 percent of 2500` → 375; confirm classic calculator, history and settings work.
