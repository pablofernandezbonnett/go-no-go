## PR Title

feat: improve job posting extraction and report explainability

## PR Type

- [x] Feature
- [x] Bug fix
- [x] Refactor
- [x] Docs
- [x] Test
- [x] Chore
- [x] Breaking change

## Summary

Extract the salary, title, and location from the evidence in the vacancy. Show
the engine's explanation beside each fit rating and make every signal
accessible. Load company context on demand and expand the company directory.
Standardize local development and CI on JDK 27.

## Problem / Context

Fast Retailing and Toyota Tsusho Systems published annual salaries that the
engine reported as missing. The Toyota Tsusho Systems result also showed a
generic heading, a branch in Tokyo as the workplace, and a company-wide
telework program as confirmed hybrid work. Reports UI displayed only a preview
of the signals and loaded every company context file for the selected run.

## Changes Made

- Prefer explicit vacancy fields and parse annual ranges in English and
  Japanese. Keep monthly pay out of annual comparisons and select the
  advertised level's band when the evidence identifies one.
- Emit short explanations for Access, Execution, Domain, Opportunity, and
  Interview ROI. Add an inline disclosure for extra signals in Reports UI.
- Load the selected company's context asynchronously. Scope report detail
  discovery to the selected run and reuse parsed batch rows within a view.
- Register DENSO, Ateam Holdings, KINTO Technologies, Toyota Connected, and
  Toyota Tsusho Systems using official sources. Keep the existing fetch
  concurrency, host limits, cache, and robots policy.
- Upgrade the Gradle Wrapper to 9.9.3, set JDK 27 in CI, and remove the
  macOS launcher override.

## Files Changed (and Why)

- `services/engine/src/main/java/` handles structured posting fields,
  salary extraction, fit explanations, and reusable company-context parsing.
- `services/engine/src/test/java/` covers both posting formats, ambiguous
  salary bands, and serialization of explanation fields.
- `services/engine/config/companies.yaml` adds the five employers.
- `apps/reports-ui/lib/` renders explanations and expandable signals and
  narrows report loading.
- `.github/workflows/go-no-go-verify.yml`, `services/engine/gradle/`, and
  `scripts/run-*.sh` align CI, the wrapper, and local launchers.

## How to Test

1. From the repository root, run `./scripts/verify.sh` with JDK 27. From
   `services/engine`, run `./gradlew run --args="config validate"`.
2. Start `./scripts/run-reports-ui.sh` and evaluate the public Fast Retailing
   and Toyota Tsusho Systems postings. Expect ¥6.56–21.24 million and
   ¥7.18–8.90 million per year respectively, with Nagoya for the latter.
3. Expand the extra signals, review the explanations beside the ratings, and
   switch between companies and the Weekly Digest, Batch, and Job Detail views.

## Validation Evidence

- `./scripts/verify.sh` passed with JDK 27, and configuration validation
  confirmed 16 companies.
- Live evaluation of [Fast Retailing](https://www.fastretailing.com/careers/en/job-description/?id=1588)
  produced `GO` at 76 for the base and pragmatic personas. Strict Stability
  retained its overseas relocation rejection.
- Live evaluation of [Toyota Tsusho Systems CP01-2](https://www.ttsystems.com/recruitment-career/cp01-2se)
  produced `GO_WITH_CAUTION` at 60 across all three personas with the final catalog.
- Browser checks covered the rating explanations, signal disclosure,
  company switching, and navigation between report views.
- A targeted fetch from the official Toyota Connected recruiting landing page
  produced two job files and one context file. Toyota Tsusho Systems produced
  one context file, with zero vacancies discovered automatically from its
  listing. Its public CP01-2 detail page evaluated successfully.

## Risks / Trade-offs

- Annual pay remains `TBD` with a normalization warning when the applicable
  band cannot be determined. Corrected input fields can change reevaluation
  results through the existing scoring policy.
- Automated discovery depends on the source site's markup and robots policy.
  Catalog entries can still identify employers in direct URL evaluations.

## Backward Compatibility

- [ ] No breaking changes
- [x] Breaking changes (described below)

Engine compilation and execution now require JDK 27. The report fields are
additive, and earlier artifacts remain readable. Reevaluation or report
regeneration is needed to add per-rating explanations to saved results.

## Deployment / Rollout Notes

- Install JDK 27 and use the updated wrapper for the first build.
- Generate fresh engine artifacts before expecting new companies to appear
  in Company Context. Existing reports do not need a migration.

## Checklist

- [x] Scope is focused and aligned with the issue
- [x] Code follows project conventions
- [x] Tests added/updated where needed
- [x] Documentation updated
- [x] Local verification completed
