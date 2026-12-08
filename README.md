# Go No-Go

Local-first monorepo for screening engineering opportunities before they turn into expensive interview loops.

Go No-Go keeps the engine CLI as the source of truth. `ops-ui` stays under engine ownership for run orchestration and config work, while `reports-ui` is a browser companion for reading artifacts and running ad-hoc evaluations through the engine.

## Overview

The repository is built around one explicit workflow: collect or paste job input, normalize it, evaluate it against one or more personas, then publish artifacts that are easy to inspect from the terminal or the browser.

## Motivation

The project exists to reduce low-signal interview effort, especially for international product engineers targeting Japan. It prefers deterministic rules, visible trade-offs, and curated company tracking over opaque recommendation systems or scraping at internet scale.

## Initial Scope

- Track selected companies instead of crawling the whole market.
- Keep evaluation persona-aware and explainable.
- Keep private candidate data local and untracked.
- Use thin UIs for operations and report reading without moving engine logic out of the CLI.

## Repository Map

- `services/engine`: Java CLI that owns config, evaluation logic, and output artifacts.
- `services/engine/ops-ui`: engine-owned Jaspr UI for runs, companies, personas, and local operational settings.
- `apps/reports-ui`: Jaspr UI for reading engine artifacts and triggering ad-hoc evaluations through the engine.

## Stack Snapshot

- Engine: Java 27 + Gradle + Picocli
- Browser UIs: Jaspr 0.23.5 + Dart 3.13.x

## Start Here

- Quickstart: [`docs/quickstart.md`](docs/quickstart.md)
- Advanced guide: [`docs/advanced-guide.md`](docs/advanced-guide.md)
- Engine: [`services/engine/README.md`](services/engine/README.md)
- Operations UI: [`services/engine/ops-ui/README.md`](services/engine/ops-ui/README.md)
- Reports UI: [`apps/reports-ui/README.md`](apps/reports-ui/README.md)
- Docs assets: [`docs/README.md`](docs/README.md)

Prerequisites:

- JDK 27 for the engine and CI.
- Dart SDK 3.13.x (CI uses 3.13.7)
- Compiled Jaspr CLI 0.23.5 available on your `PATH`

You can clone and run the repository without adding personal candidate data. The tracked config and example files are enough to build the engine and both UIs.

Jaspr Builder 0.23.5 requires analyzer 12, and the compatible web compiler requires Dart 3.13.x. On macOS, the repository scripts also detect a [standalone Dart 3.13.7 SDK](https://dart.dev/get-dart/archive) extracted to `~/Library/Application Support/Dart/sdks/3.13.7`. Place the SDK's `bin` directory directly inside `3.13.7`. The scripts select it for their own processes, so Flutter's Dart can stay first in your shell.

First-time local setup:

```bash
git clone https://github.com/pablofernandezbonnett/go-no-go.git
cd go-no-go
dart install jaspr_cli 0.23.5
./scripts/ui.sh ops-ui pub get
./scripts/ui.sh reports-ui pub get
```

Add the bin directory printed by `dart install` to your `PATH` if needed. If `jaspr --version` still reports another version, check `command -v jaspr` for an older installation earlier on your `PATH`.

Essential local commands:

```bash
./scripts/verify.sh
./scripts/run-ops-ui.sh
./scripts/run-reports-ui.sh
cd services/engine && ./gradlew installDist && ./build/install/go-no-go-engine/bin/go-no-go-engine tui
```

### UI script commands

From the repository root, use `./scripts/ui.sh <app> <command> [args...]` with
`ops-ui` or `reports-ui`. The script forwards additional arguments to Dart or
Jaspr.

| Command | Purpose | Example |
| --- | --- | --- |
| `pub` | Run a Dart package command | `./scripts/ui.sh ops-ui pub get` |
| `analyze` | Run static analysis | `./scripts/ui.sh reports-ui analyze` |
| `serve` | Run the Jaspr development server directly | `./scripts/ui.sh reports-ui serve --port 8792` |
| `clean` | Remove generated Jaspr build files | `./scripts/ui.sh ops-ui clean` |
| `build` | Build the UI for deployment | `./scripts/ui.sh reports-ui build` |

For everyday local use, start the apps with `./scripts/run-ops-ui.sh` and
`./scripts/run-reports-ui.sh`. These shortcuts run `serve` with the app's local
ports and paths. Pass Jaspr flags directly, for example
`./scripts/run-reports-ui.sh --debug`.
When using `ui.sh … serve` directly, set any required ports and environment
variables yourself. See the [quickstart](docs/quickstart.md#start-the-operations-ui)
for the launcher defaults and environment overrides.

Default local URLs:

- `ops-ui`: `http://localhost:8791`
- `reports-ui`: `http://localhost:8792`

## Surface Preview

### Engine and terminal UI

![CLI sample evaluation](docs/screenshots/cli-check.png)

For the interactive terminal menu, follow the [TUI quickstart](docs/quickstart.md#launch-the-engine-tui).
The illustration below shows the line-based fallback.

![Engine terminal launcher in line-based fallback mode](docs/screenshots/tui-launcher.png)

### Operations UI

![Operations UI create run screen](docs/screenshots/ops-ui-home.png)

### Reports UI

![Reports UI evaluate workflow](docs/screenshots/reports-ui-evaluate.png)

## Public Status

This repository is published as a read-only example of a personal tool I use locally.

- License: [LICENSE](LICENSE)
- Contribution policy: [CONTRIBUTING.md](CONTRIBUTING.md)
- Security policy: [SECURITY.md](SECURITY.md)

Personal candidate profiles, CVs, and other private job-search inputs must stay local and untracked. The repository keeps templates and examples only.
