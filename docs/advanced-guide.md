# Advanced Guide

Operational guide for the whole monorepo. This keeps the longer command list out of the README files.

## Prerequisites

- JDK 26 for the engine's Gradle toolchain
- Dart SDK 3.13.x (CI uses 3.13.7)
- Compiled Jaspr CLI 0.23.5 on your `PATH`

Fresh clone setup:

```bash
dart install jaspr_cli 0.23.5
./scripts/ui.sh ops-ui pub get
./scripts/ui.sh reports-ui pub get
```

The tracked config and examples are enough to build and browse the repo. Real candidate profiles remain optional local-only runtime inputs.

Both UIs pin Jaspr and Jaspr Builder to 0.23.5. The builder uses analyzer 12, which pairs with Build Runner 2.15.1 and Build Web Compilers 4.8.5. That web compiler requires Dart 3.13.x.

## Repository Verification

From the repository root:

```bash
./scripts/verify.sh
```

For the one-command JDK 27 override, see the [quickstart verification commands](quickstart.md#verify-the-repository).

This runs:

- `./gradlew test` in `services/engine`
- Static analysis, a clean, and a build in both UIs via `./scripts/ui.sh`

## Engine CLI

Work from `services/engine` unless stated otherwise.

### Invocation Forms

Use either:

```bash
./gradlew run --args="<subcommand and flags>"
```

or:

```bash
./gradlew installDist
./build/install/go-no-go-engine/bin/go-no-go-engine <subcommand and flags>
```

Notes:

- The logical root command is `gonogo`.
- The local installed launcher is `go-no-go-engine`.

### Essential Commands

Show CLI help:

```bash
./gradlew run --args="--help"
```

Validate runtime config:

```bash
./gradlew run --args="config validate"
```

Smart check from URL, file, YAML, or inline text:

```bash
./gradlew run --args="check https://www.fastretailing.com/careers/en/job-description/?id=1588"
```

Run the default full pipeline:

```bash
./gradlew run --args="run"
```

Equivalent explicit command:

```bash
./gradlew run --args="pipeline run-all"
```

Run one persona pipeline:

```bash
./gradlew run --args="pipeline run --persona product_expat_engineer --fetch-web-first"
```

Refresh saved ad-hoc evaluation artifacts:

```bash
./gradlew run --args="rerun-ad-hoc --input-dir output/ad-hoc-evaluations"
```

Rebuild saved ad-hoc sources for one candidate profile across all personas:

```bash
./gradlew run --args="rerun-ad-hoc-matrix --candidate-profile <profile_id> --input-dir output/ad-hoc-evaluations"
```

Launch the terminal UI:

```bash
./gradlew installDist
./build/install/go-no-go-engine/bin/go-no-go-engine tui
```

The TUI is keyboard-driven:

- arrows to move
- `Space` to toggle multi-select items
- `Enter` to confirm

### Candidate Profiles

- Real candidate profiles stay local and untracked.
- Tracked examples live under `config/candidate-profiles/`.
- Use `--candidate-profile none` to disable candidate-aware scoring explicitly.

## Operations UI

From the repository root:

```bash
./scripts/run-ops-ui.sh
```

Open:

- `http://localhost:8791`

Optional overrides:

- `OPS_UI_PORT`
- `OPS_UI_WEB_PORT`
- `OPS_UI_PROXY_PORT`
- `OPS_UI_BIND_HOST` (`localhost` by default; use `0.0.0.0` only on purpose)
- `ENGINE_ROOT`
- `ENGINE_GRADLEW`

The helper forwards extra Jaspr options, for example
`./scripts/run-ops-ui.sh --debug`.

## Reports UI

From the repository root:

```bash
./scripts/run-reports-ui.sh
```

Open:

- `http://localhost:8792`

Optional overrides:

- `REPORTS_UI_PORT`
- `REPORTS_UI_WEB_PORT`
- `REPORTS_UI_PROXY_PORT`
- `REPORTS_UI_BIND_HOST` (`localhost` by default; use `0.0.0.0` only on purpose)
- `REPORTS_ROOT`
- `ENGINE_ROOT`
- `ENGINE_GRADLEW`

The helper forwards extra Jaspr options, for example
`./scripts/run-reports-ui.sh --debug`.

## Running Both Jaspr UIs Together

Use the root helper scripts:

```bash
./scripts/run-ops-ui.sh
./scripts/run-reports-ui.sh
```

The helpers use separate app ports (8791 and 8792), web compiler ports (5467 and 5468), and proxy ports (5567 and 5568).

On macOS, both helpers detect JDK 27 as a fallback if JDK 26 is unavailable. An explicit `ORG_GRADLE_PROJECT_gonogoJavaVersion` setting takes precedence and is inherited by Gradle commands launched from either UI.

## Artifact Paths

- Engine output root: `services/engine/output/`
- Saved ad-hoc evaluations: `services/engine/output/ad-hoc-evaluations/`
- Reports UI default `REPORTS_ROOT`: `services/engine/output/`

## Further Reading

- Repository overview: [`../README.md`](../README.md)
- Engine README: [`../services/engine/README.md`](../services/engine/README.md)
- Operations UI README: [`../services/engine/ops-ui/README.md`](../services/engine/ops-ui/README.md)
- Reports UI README: [`../apps/reports-ui/README.md`](../apps/reports-ui/README.md)
