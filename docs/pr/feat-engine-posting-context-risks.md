## PR Title

feat(engine): detect contextual risks in job postings

## PR Type

- [x] Feature
- [x] Bug fix
- [x] Docs
- [x] Test

## Summary

The engine detects when an engineer posting combines technical direction, production accountability, and commercial responsibility. It also flags deferred compensation details and unclear client-visit requirements, and corrects salary ranges with a shared unit.

## Problem / Context

An AI Engineer posting combined architecture, production operations, negotiations, and future hiring. It advertised JPY 3.75–12.00 million, deferred the breakdown to the interview, and paired remote work with client visits whose frequency and area were unspecified. The standard persona scored it 60/100 with zero risks. The salary parser also read the lower bound as JPY 4 because it applied the shared unit only to the upper bound.

## Changes Made

- Score three contextual risks using the persona's existing priorities and include the evidence in the evaluation.
- Keep the advertised salary range available for salary checks and withhold transparency credit when compensation details are unclear.
- Apply shared units to both salary bounds. Preserve hybrid work and flag missing visit terms.

## Files Changed (and Why)

- `services/engine/src/main/java/com/pmfb/gonogo/engine/decision/` implements risk detection, salary parsing, scoring, and explanations.
- `services/engine/src/main/java/com/pmfb/gonogo/engine/job/` handles client-visit evidence and normalizes work location and policy.
- `services/engine/src/test/java/com/pmfb/gonogo/engine/decision/` covers the posting, salary parsing, and examples with optional or well-defined visits.
- `services/engine/ENGINE.md` and `services/engine/config/README.md` document the policy and persona weights.

## How to Test

1. From `services/engine`, run `./gradlew test`. For a local JDK 27, run `./gradlew -PgonogoJavaVersion=27 test`.
2. Review `PostingContextRegressionTest` for the three expected risks and the control posting with clear conditions.
3. Review `SalaryRangeParserTest` for shared units, reversed bounds, and full yen amounts.

## Validation Evidence

- All 145 engine tests passed with JDK 27.
- The original posting returned `NO_GO` at 47/100 across the standard, strict-stability, and pragmatic personas. All three risks appeared and no hard filters fired.

## Risks / Trade-offs

- The new contextual rules cover English wording. Paraphrases and postings in other languages may require additional evidence patterns.
- The new signals can change scores and verdicts on re-evaluation.

## Backward Compatibility

- [x] No breaking changes
- [ ] Breaking changes (described below)

The output schema stays compatible. Existing consumers receive three new signal IDs through the existing risk and reasoning fields.

## Deployment / Rollout Notes

- Existing personas use their current priorities. Individual weights can be tuned through `signal_weights`.

## Checklist

- [x] Scope is focused and aligned with the issue
- [x] Code follows project conventions
- [x] Tests added/updated where needed
- [x] Documentation updated (`README.md`, `AGENTS.md`, etc.)
- [x] Local verification completed
