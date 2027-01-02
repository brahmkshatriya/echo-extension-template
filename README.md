# Echo Extension Template

This is a template for creating an Echo extension. It comes with a working Kotlin/Wasm setup, sample code, tests, and a release workflow so you do not have to start from scratch.

Extensions built with this template compile to a single sandboxed `.ewasm` package that runs across **Android, Linux, macOS, Windows, iOS, and Web** - all you need locally is **JDK 21**.

## Getting Started

### 1. Use or clone this template
Click **Use this template** on GitHub (or clone this repository), name it whatever you like, and update `rootProject.name` in [settings.gradle.kts](settings.gradle.kts).

### 2. Configure [build.gradle.kts](build.gradle.kts)
Your extension metadata, permissions, and deep links all live inside the `echoExtensionRepo { ... }` block:

- `packageId` - Reverse-DNS identifier for your package (e.g. `dev.brahmkshatriya.echo.extension.myprovider`).
- `version` & `versionCode` - Semantic version string and a monotonically increasing integer.
- `minEchoVersion` - Minimum Echo app version required by your extension.
- `author(name, url)` - Your name/handle and an optional website or profile URL.
- `repoUrl` - (Optional) Repository URL for your extension.
- `license` - (Optional) SPDX license identifier (e.g. `GPL-3.0`).

Inside `extension("<id>") { ... }`:
- `<id>` - Unique extension ID (no spaces or special characters). Must match `@Extension("<id>")` in Kotlin (verified automatically by `echoCheck`).
- `name` - Display name shown in Echo.
- `description` - Short description shown in Echo's extension manager.
- `icon` - (Optional) Icon file placed in `assets/` (e.g. `assets/icon.png`).
- `tags(...)` - Search/category tags for your extension.
- `adultContent(...)` - (Optional) 18+ content rating: `"no"` (default), `"maybe"`, or `"yes"`.
- `permissions { ... }` - Host-enforced sandbox allowlist. Only declare what your extension actually uses (`http`, `webSocket`, `tcp`, `udp`, `webView`, `extensions`, `files`, `nativeDriver`). `storage`, `packageStorage`, `accounts`, and `imageProcessor` are always available automatically.
- `links { ... }` - (Optional) `https(...)`, `http(...)`, and `custom(...)` deep-link rules handled via `links { resolve { ... } }`.

### 3. Implement the extension
Here's where the fun begins. Echo inspects the DSL blocks you wire up inside `extension { ... }` to know which features your extension supports.

- **How does the DSL work?**
  - Instead of overriding giant interfaces, you declare a top-level `@Extension("<id>") val ... = extension { ... }` property and add only the blocks you need - like `home`, `search`, `tracks`, `lyrics`, `tracker`, or `auth`.
  - Check out [`ExampleExtension.kt`](src/commonMain/kotlin/ExampleExtension.kt) to see a complete working starter (flattened right under `src/commonMain/kotlin/`).
  - **Pro tip:** Hover over any DSL block or host service in your IDE to read its KDoc, and click on everything that is clickable to dive deep into the rabbit hole.
- **What blocks & services are available?**
  - Read the full **Echo Library Docs & Cookbook** at [brahmkshatriya.github.io/echo](https://brahmkshatriya.github.io/echo/).
  - **Host services & lifecycle** (`http`, `settings`, `storage`, `storage.openDatabase`, `packageStorage`, `accounts`, `files`, `imageProcessor`, `webView`, `driver`, `messages`, `extensions`, `network`, `log`, `events`, `workers`, `backgroundEvents`, `onStart`, `onSelected`, `onStop`) - [`EchoScope`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/CapabilityDsl.kt)
  - **Feeds** (`home`, `library`, `search`, `feeds`) - [`FeedDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/FeedDslScopes.kt)
  - **Music & Media** (`tracks`, `albums`, `artists`, `playlists`, `radio`, `images`) - [`MediaDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/MediaDslScopes.kt)
  - **Lyrics, Tracker & Player Backgrounds** (`lyrics`, `tracker`, `background`) - [`LyricsAndTrackerDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/LyricsAndTrackerDslScopes.kt)
  - **Auth, Custom Actions, Deep Links, Custom UI, Player & CLI** (`auth`, `actions`, `links`, `ui`, `player`, `cli`) - [`AuthDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/AuthDslScopes.kt), [`ActionsAndLinksDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/ActionsAndLinksDslScopes.kt), [`DeclarativeUiDsl.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/DeclarativeUiDsl.kt), [`PlayerEngineDsl.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/PlayerEngineDsl.kt) & [`CliDslScopes.kt`](https://github.com/brahmkshatriya/echo/blob/main/lib/src/commonMain/kotlin/dsl/CliDslScopes.kt)
- **Want a version-matched cheat sheet offline?**
  ```bash
  ./gradlew echoDocs
  ```
  This generates `build/echo/echo-dsl-reference.md` (if your IDE hides `build/`, enable **Show Excluded Files** or open it from the terminal).

### 4. Testing the extension
There are two ways to test your extension:

- **Local testing (NanoWasm):**
  - Run the unit tests in [`ExampleExtensionTest.kt`](src/commonTest/kotlin/ExampleExtensionTest.kt) directly inside NanoWasm:
    ```bash
    ./gradlew wasmWasiWasmtimeTest
    ```
  - Validate `@Extension` IDs, assets, `manifest.json`, and offline Wasm instantiation:
    ```bash
    ./gradlew echoCheck
    ```
  - Run headless host smoke checks (add `-PechoTestLive=true` to allow live HTTP requests):
    ```bash
    ./gradlew echoTest
    ```
- **App testing:**
  - Build the `.ewasm` package:
    ```bash
    ./gradlew echoPackage
    ```
  - Grab `build/echo/<id>-<version>.ewasm` and install it directly in Echo (open, share, or drag-and-drop it into the app on Android, Desktop, iOS, or Web).

### 5. Publishing the extension
This template includes a GitHub Actions workflow ([`.github/workflows/build.yml`](.github/workflows/build.yml)) that automatically tests, checks, packages, and publishes your `.ewasm` to GitHub Releases.

All you need to do:
- Enable **Read and write permissions** for workflows in your repository settings (**Settings -> Actions -> General -> Workflow permissions**).
- Push to `main` to publish a nightly pre-release (`nightly-<sha>`), or push a `v*` tag (e.g. `v1.0.0`) to publish a full release marked as **Latest**.