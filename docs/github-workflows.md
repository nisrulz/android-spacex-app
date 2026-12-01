# GitHub Actions Workflows

This project uses three GitHub Actions workflows for continuous integration and delivery. All workflows run on `ubuntu-latest` and use Temurin JDK 17.

---

## 1. Run Unit Tests (`run-tests.yml`)

**File:** `.github/workflows/run-tests.yml`

**Triggers:**
- `push` to `main` (ignores Markdown-only changes)
- `pull_request` targeting `main` (ignores Markdown-only changes)
- Manual trigger via `workflow_dispatch`

**Purpose:** Runs all Android unit tests on every PR and push to main.

**Steps:**

| Step | Action | Description |
|---|---|---|
| Checkout | `actions/checkout@v7.0.1` | Fetches the branch code with `fetch-depth: 1` |
| Setup Gradle | `gradle/actions/setup-gradle@v6.4.1` | Validates the wrapper and sets up Gradle |
| Setup JDK 17 | `actions/setup-java@v6.3.0` | Installs Temurin JDK 17. Gradle caching comes from `setup-gradle` |
| Run tests | `./gradlew testDebugUnitTest` | Executes all debug unit tests |

---

## 2. Release APK (`gen-android-apk.yml`)

**File:** `.github/workflows/gen-android-apk.yml`

**Triggers:**
- `push` of a tag matching `v*` (for example, `v1.2.3`)

**Purpose:** Builds a debug APK and creates a GitHub Release when a version tag is pushed.

**Permissions:** `contents: write`, so the workflow can create the release and upload assets.

**Steps:**

| Step | Action | Description |
|---|---|---|
| Checkout | `actions/checkout@v7.0.1` | Fetches the tagged commit with `fetch-depth: 1` |
| Setup Gradle | `gradle/actions/setup-gradle@v6.4.1` | Validates the wrapper |
| Setup JDK 17 | `actions/setup-java@v6.3.0` | Installs Temurin JDK 17. Gradle caching comes from `setup-gradle` |
| Build APK and run tests | `./gradlew test assembleDebug` | Runs tests and builds the debug APK |
| Create Release | `gh release create` | Creates a release for the tag with generated notes |
| Upload APK | `gh release upload --clobber` | Attaches `app/build/outputs/apk/debug/app-debug.apk` |

---

## 3. Maestro Android Tests (`maestro-tests.yml`)

**File:** `.github/workflows/maestro-tests.yml`

**Triggers:**
- `pull_request` targeting `main` (ignores changes to Markdown, `docs/`, `repo_assets/`, `LICENSE`, and `.gitignore`)
- Manual trigger via `workflow_dispatch`

**Purpose:** Starts the Go API server with HTTPS, builds the app against a local API URL, boots an Android emulator, installs the APK, and runs Maestro UI tests.

**Permissions:** `issues: write` and `pull-requests: write`, so the workflow can post test results.

**Steps:**

| Step | Action | Description |
|---|---|---|
| Checkout | `actions/checkout@v7.0.1` | Fetches the PR branch with `fetch-depth: 1` |
| Setup Gradle | `gradle/actions/setup-gradle@v6.4.1` | Validates the wrapper (5-minute timeout) |
| Setup JDK 17 | `actions/setup-java@v6.3.0` | Installs Temurin JDK 17. Gradle caching comes from `setup-gradle` |
| Cache Maestro CLI | `actions/cache@v6.1.0` | Caches Maestro at `~/.maestro`, keyed by `scripts/setup_maestro.sh` |
| Setup Go | `actions/setup-go@v7.1.0` | Installs the Go version from `api-server/go.mod` and caches modules and build output |
| Build and start API server | `go build` + `./spacex-api-server &` | Builds the server, starts it in the background, and waits up to 15 seconds for `/healthz` |
| Build debug APK | `./gradlew assembleDebug -PAPI_BASE_URL=https://localhost:8443/` | Builds the APK with the local API URL |
| Enable KVM | `udev` rules | Grants KVM access for the emulator |
| Restore AVD snapshot cache | `actions/cache@v6.1.0` | Restores the AVD and quick-boot snapshot from the cache |
| Create AVD snapshot | `reactivecircus/android-emulator-runner@v2.38.0` | Runs only on a cache miss. Cold-boots the AVD and saves a clean snapshot |
| Start emulator and run tests | `reactivecircus/android-emulator-runner@v2.38.0` | Boots an API 30 x86_64 Pixel 6 Pro emulator from the snapshot and runs the Maestro scripts |
| Update PR comment | `actions/github-script@v9.0.0` | Creates or updates the Maestro test result comment when `test_results.txt` exists |

### How the Go server integrates

1. The workflow builds the Go API server in `api-server/` with `go build`.
2. It starts the server in the background on port `:8443`. The self-signed certs in `certs/` make it serve HTTPS.
3. It waits for `https://localhost:8443/healthz` to respond before it continues.
4. The APK is compiled with `-PAPI_BASE_URL=https://localhost:8443/`.
5. The Maestro scripts run `adb reverse tcp:8443 tcp:8443`, so emulator traffic reaches the server on the runner.
6. The app makes API calls to `localhost:8443`, which reach the Go server.
7. The server stops when the job ends.

---

## Caching

The Maestro workflow uses these caches:

| Cache | Key | Contents |
|---|---|---|
| Gradle User Home | Managed by `gradle/actions/setup-gradle` | Dependencies, wrapper, compiled build scripts, and local build cache |
| Maestro CLI | Hash of `scripts/setup_maestro.sh` | `~/.maestro` |
| Go modules and build output | Hash of `api-server/go.mod` | Go module and build caches |
| AVD and snapshot | API level, architecture, profile, and `AVD_CACHE_VERSION` | `~/.android/avd/*` and `~/.android/adb*` |

The AVD cache needs one cold boot to create the snapshot. Later runs restore the snapshot and skip the cold boot. Bump `AVD_CACHE_VERSION` in the workflow when you change the AVD configuration or system image.

GitHub scopes caches to branches. A cache created by a pull request is only available to later runs of that pull request. A manual run on `main` creates the AVD cache for all pull requests.

---

## Concurrency

Each workflow uses a concurrency group. For pull requests, the group uses the workflow name and the PR branch. A new run cancels an older run for the same PR.
