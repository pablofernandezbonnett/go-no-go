# Go/No-Go Engine Architecture

## Philosophy

Decision intelligence first.
Fetch only selected targets.
UI supports operations, but decision quality remains the core.

---

## Runtime Topology

1. CLI engine (`src/main/java/...`) with scriptable commands and an optional JLine-backed TUI launcher
2. YAML config/state (`config/`, output state files)
3. Ops UI server/client (`ops-ui`, Jaspr SSR)

The Ops UI is a companion layer for operating the CLI pipeline. It is not a replacement for the CLI.
The TUI is also a companion layer. It simplifies command execution, but it still delegates to the same CLI flows and contracts.

---

## Core Pipeline

1. Company registry loading (`config/companies.yaml`)
2. Career page fetch (polite, constrained, selected companies)
3. Job posting extraction + normalization
4. Signal extraction (language, salary, remote, consulting risk, culture/environment signals)
5. Persona-aware decision engine (hard filters + weighted scoring)
6. Write batch reports and the weekly digest, then dispatch trend alerts and update trend history.

---

## Modules

### 1. Configuration Layer

Sources:
- `config/companies.yaml`
- `config/personas.yaml`
- `config/blacklist.yaml`
- `config/candidate-profiles/*.yaml` (excluding `*.example.yaml`)

Properties:
- deterministic loading
- validation before execution
- configuration-driven behavior

### 2. Fetch + Extraction Layer

Responsibilities:
- fetch selected company pages
- extract likely vacancies
- separate non-job context (culture/benefits/workplace) for company context
- output normalized job artifacts

The fetcher uses bounded virtual threads across companies and observes the
configured per-host concurrency, delay, robots policy, and response cache.
The URL evaluation path prefers structured posting fields and labeled
workplace rows before falling back to text inference. It extracts the
applicable annual salary band when the posting provides enough evidence.

### 3. Decision Layer

Responsibilities:
- apply hard filters first
- compute explainable scoring
- produce explicit positive/risk reasons

Current extension:
- merge persona preferences with candidate profile evidence (stack, seniority, domain fit)

Still planned:
- candidate-aware salary fit

Output model:
- normalized score (`0-100`)
- raw score and range
- language friction index (`0-100`)
- company reputation index (`0-100`)
- verdict and reasoning
- short engine-generated explanations for the five human-reading ratings

### 4. Reporting Layer

Responsibilities:
- batch evaluation reports
- weekly digest generation
- run-to-run trend deltas and anomaly alerts

### 5. Operations UI Layer (`ops-ui`)

Backend endpoints:
- `GET /api/health`
- `GET /api/config`
- `POST /api/config/companies`
- `POST /api/config/personas`
- `GET /api/runs`
- `GET /api/runs/:runId`
- `POST /api/runs`

Screens:
- `Create Run`
- `Runs` (list + details)
- `Company` (company onboarding form)
- `Persona` (persona onboarding form)
- `Settings` (UI runtime options)

Default port:
- `8791` (override with `PORT` or `OPS_UI_PORT`)

---

## Data Contract (current)

### Company

- `id`
- `name`
- `career_url`
- `corporate_url`
- `type_hint`
- `region`
- `notes`
- `profile_tags`
- `risk_tags`

### Job

- `id`
- `company_id`
- `title`
- `location`
- `salary_range`
- `remote_policy`
- `description`
- extracted signal fields

### Evaluation

- `job_id`
- `score`
- `raw_score` (+ range)
- `verdict`
- `reasoning`
- `positive_signals`
- `risk_signals`
- optional `human_reading.fit_reasons` in new JSON and YAML evaluations

### Candidate Profile (runtime input)

- `candidate`
- `stack`
- `domain_expertise`

Current scoring coverage:
- production-proven stack fit / stack gaps
- domain fit / domain gaps
- seniority fit / mismatch

---

## Deferred by Design

- database persistence
- multi-user auth model
- Spring Boot API as main runtime
- external notification integrations (Slack/Email) beyond agnostic sink contracts
