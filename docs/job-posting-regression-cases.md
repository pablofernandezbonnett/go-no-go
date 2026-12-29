# Job posting regression cases

Use these two cases to test deterministic extraction and scoring now, and to
evaluate evidence-based explanations when the application assistant is added.
Use the existing test fixture and the fictional excerpts below for repeatable checks.

## Case 1. AI Engineer with engineering and commercial ownership

The existing fixture describes an AI Engineer role that combines architecture,
code standards, security and production operations with pricing, market entry
and OEM negotiations. Recruiting and managing engineers are future
responsibilities. The range is **JPY 3.75–12.00 million annually**, with the
compensation breakdown deferred to interview. Client visits are part of the
remote work arrangement, with frequency and coverage area unspecified.

- **Engine baseline.** Preserve both salary bounds and classify the arrangement
  as hybrid. Keep `role_scope_breadth_risk`,
  `compensation_details_risk`, and `client_visit_terms_unclear`.
- **Control.** Architecture and production ownership with an explicit base
  salary and client visits once a month in Tokyo should retain hybrid and
  salary transparency without those three risks when commercial negotiations
  appear only as preferred experience.
- **Future assistant check.** Explain which current responsibilities span
  engineering and commercial work, distinguish future hiring from present
  management, and ask for the pay breakdown and visit expectations.

[Existing regression fixture](../services/engine/src/test/java/org/gonogo/engine/decision/PostingContextRegressionTest.java)

## Case 2. Backend Engineer for a marketplace platform

Use these fictional excerpts as separate sources.

**Recruiter listing**

> Backend Engineer, Marketplace Platform. Tokyo. Work from home: one day.
> Annual base pay: JPY 7.2–8.6 million. Contract label: 正社員.
> About the company:
> Work on checkout services and handle production incidents. Required: (7 +
> years) with Java and Spring Boot. Experience leading a small team required.
> Preferred: Kafka and online marketplace experience. Mentor junior teammates.

**Separate agency listing**

> Backend Engineer, Checkout Platform. Tokyo. Annual base pay: JPY 7.0–8.0
> million. Contract label: 派遣社員.

- **Publisher and employer.** Treat the recruiter as the publisher. The legal
  employer and the relationship between listings remain open.
- **Compensation and employment.** Keep the salary ranges and contract labels
  attached to their respective sources.
- **Work arrangement.** The first listing supports limited hybrid work.
  Confirm the period before inferring an office schedule.
- **Scope.** Separate mandatory qualifications from preferred technologies.
  Record production response and mentoring as duties.
- **Future assistant check.** Ask how delivery, support, and mentoring time is
  allocated. Confirm the rotation, expectations outside working hours, and
  who employs the candidate. Keep workload judgments tied to evidence.

## Deterministic changes to prioritize

1. **Parse limited hybrid work before generic remote phrases.** Extract
   explicit days and periods, preserve the source wording when a period is
   missing, and avoid awarding `remote_friendly` for a limited allowance.
   Cover fully remote and explicit office-only postings as controls.
2. **Validate employer names before scoring.** Reject generic headings such as
   `About the company:`. Use distinct publisher and employer evidence when
   available. Apply the existing anonymity signal to a recruiter posting
   where the client remains unnamed. Avoid treating a probable client as a
   confirmed company for scoring.
3. **Extract explicit requirements and workload evidence.** Match forms such
   as `(7 + years)` within mandatory qualifications. Keep preferred
   technologies separate. Record incident response and ongoing support as
   duties and flag unknown rotation details as a question when the posting
   assigns production response. Reserve overtime penalties for actual
   overtime evidence. Keep the existing commercial-scope rule intact.
4. **Preserve pay and employment provenance.** Read the listing’s structured pay block
   when present. Pasted body text can lack that block. Retain base pay,
   currency, period and contract labels from the corresponding source.
   Leave comparative salary judgments to a known persona threshold or an
   explicit benchmark.

Cover the first two changes with a small raw-text fixture. Use the mentoring
and workload questions as an assistant evaluation case.
