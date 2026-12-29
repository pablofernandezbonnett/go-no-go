# Go/No-Go Engine

Explainable CLI for screening engineering roles against explicit personas and generating the artifacts consumed by the browser UIs.

This is a decision engine, not a scraping-at-scale project. It stays CLI-first on purpose: rules, config, and output contracts live here first, and the UIs remain thin companions around those contracts.

Stack: Java 27, Gradle, and Picocli.

## What It Does

The engine fetches or accepts raw job input, normalizes it into a stable job shape, evaluates it against one or more personas, and writes reports that are easy to inspect later. Every recommendation is meant to stay deterministic and explainable.

## Initial Scope

- Track selected companies instead of the whole internet.
- Keep scoring rule-based and explainable.
- Support persona-aware GO / NO_GO decisions.
- Use local candidate profiles for candidate-aware fit when needed.
- Generate artifacts that `ops-ui` and `reports-ui` can consume without duplicating engine logic.

## Key Areas

- `config/`: tracked runtime defaults, company catalog, personas, and signal dictionaries.
- `config/candidate-profiles/`: schema and local runtime inputs for candidate-aware evaluation.
- `examples/`: sample raw text and input fixtures.
- `src/main/java/org/gonogo/engine/job`: raw input shaping and normalized job data.
- `src/main/java/org/gonogo/engine/decision`: signal detection, verdict, score, and reasoning assembly.
- `src/main/java/org/gonogo/engine/report`: batch, weekly, trend, and ad-hoc output writing.
- `ops-ui/`: engine-owned browser companion for operational workflows.

## Candidate Profile Privacy Contract

This project may use local candidate profiles for candidate-aware evaluation.

Real candidate profiles are private local runtime inputs and must stay outside
version control.

They are operational projections used for offer evaluation and scoring, not the
canonical candidate narrative source.

If candidate-aware evaluation is needed, keep the runtime profile local and
derive it from the private canonical candidate profile maintained outside this
repository.

When known, declare an exact Japanese JLPT level under `candidate.languages`
(for example, `Japanese: N5`). An explicit role requirement two or more levels
higher is an explainable candidate-specific hard filter; see the candidate
profile guide for the supported values.

## Common Workflows

The engine builds and runs with JDK 27 by default.

- `./gradlew run --args="config validate"`: validate tracked config files.
- `./gradlew run --args="check examples/raw-job-text.example.txt"`: quick local evaluation from sample text.
- `./gradlew run --args="pipeline run --persona product_expat_engineer"`: fetch, evaluate, and write reports for one persona.
- `./gradlew run --args="evaluate-input --raw-text-file examples/raw-job-text.example.txt --persona product_expat_engineer"`: ad-hoc evaluation without a full pipeline run.

- `./gradlew run --args="normalize-ad-hoc-company-names --input-dir output/ad-hoc-evaluations"`: rewrite generic saved company names from existing URL artifacts without re-running evaluation.
- `./gradlew run --args="rerun-ad-hoc --input-dir output/ad-hoc-evaluations"`: refresh saved ad-hoc artifacts in place.
- `./gradlew run --args="rerun-ad-hoc-matrix --candidate-profile demo_candidate --input-dir output/ad-hoc-evaluations"`: rebuild saved ad-hoc sources for one candidate profile across all personas.
- `./gradlew installDist && ./build/install/go-no-go-engine/bin/go-no-go-engine tui`: launch the terminal UI.

For the matrix example, copy `config/candidate-profiles/candidate-profile.example.yaml` to the ignored local file `config/candidate-profiles/demo_candidate.yaml` first.

Ad-hoc evaluation prefers posting fields for the job title and workplace. It
uses the annual salary range for the advertised level when the posting provides
enough information to pick one. If the applicable annual band is unclear, the
result records `TBD` and a normalization warning. Monthly pay and other bands
remain available in the description for review.
The JSON and YAML results include a short explanation for each fit rating.

Incremental pipeline runs save the job-change snapshot only after evaluation and report generation succeed, so failed runs remain eligible for a retry.

The TUI offers **Reload config** to refresh personas, companies, and candidate profiles without restarting it. Its review screen shows the logical command it will execute; pasted text is omitted from that preview.

## Screens

![CLI sample evaluation](../../docs/screenshots/cli-check.png)

![Terminal launcher](../../docs/screenshots/tui-launcher.png)

## Further Reading

- Repository quickstart: [`../../docs/quickstart.md`](../../docs/quickstart.md)
- Advanced guide: [`../../docs/advanced-guide.md`](../../docs/advanced-guide.md)
- Engine config guide: [`config/README.md`](config/README.md)
- Candidate profiles: [`config/candidate-profiles/README.md`](config/candidate-profiles/README.md)

The public repository is read-only by default. Real candidate profiles and other private runtime inputs should stay local and untracked.
