# Job posting regression cases

Use these two cases to test deterministic extraction and scoring now, and to
evaluate evidence-based explanations when the application assistant is added.
Use saved excerpts for repeatable tests. Live listings are useful for spot
checks and may change.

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

[Existing regression fixture](../services/engine/src/test/java/com/pmfb/gonogo/engine/decision/PostingContextRegressionTest.java)

## Case 2. Senior Backend Developer for Online Merchant System

- **Publisher and employer.** en world Japan published the LinkedIn listing.
  The description leaves the employer unnamed and uses the heading
  `About the company:`. A closely matching en world listing names the
  merchant system RMS, which Rakuten identifies as its platform. Keep Rakuten
  as a probable client unless the recruiter or a matching requisition confirms it.
- **Compensation and employment.** LinkedIn lists JPY 8–9 million in annual
  base pay and `正社員`. The similar en world posting lists JPY 8–8.5
  million and `派遣社員`. Keep these as separate source records. The
  relationship between the requisitions and the legal employer are open.
- **Work arrangement.** The location section says Tokyo and
  `1 day work from home`. It supports limited hybrid work. The posting
  leaves the period implicit, so four days in office per week remains an
  inference pending confirmation.
- **Scope.** The role combines architecture, development, release, user
  inquiries, and production investigation. It asks for alert handling, seven
  or more years with Java/Spring Boot, and past leadership of a team of about
  five. Kafka and e-commerce experience appear under desired qualifications.
- **Culture and workload.** The posting highlights a team in its late twenties
  to early thirties and asks the senior hire to be a role model for the next
  generation. Delivery, incident response, and a mentoring expectation may
  compete for time. The team's experience, hours, formal rotation and
  compensation for extra work are open questions.

[LinkedIn listing](https://jp.linkedin.com/jobs/view/senior-backend-developer-for-online-merchant-system-at-en-world-japan-k-k-4500956222) · [en world listings](https://jobs.enworld.com/s/?language=ja&p=1&skills=EwDg7AbANKZj4QLATgSADOgjEA) · [Rakuten RMS](https://www.rakuten.co.jp/ec/environment/service/)

**Observed baseline.** A reduced pasted-text reproduction with
`product_expat_engineer` and the candidate profile disabled yielded
`company_name = the company:`, `remote_policy = Remote`, and a
`remote_friendly` signal. The body alone scored 50. Adding the separately
published LinkedIn salary scored 66. Both returned `GO_WITH_CAUTION`.
Use the fields and signal evidence as regression assertions. These scores
record the reproduction rather than setting expected scores for the fixes.

**Future assistant check.** Ask how much time is assigned to delivery,
support, and mentoring, how many engineers can handle incidents independently,
and how recent out-of-hours work was recorded and compensated. Explain how a
corporate mobility promise may depend on who employs the candidate. Describe
the age wording as a cultural cue and keep actual experience, age preference,
and unpaid overtime unconfirmed.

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
4. **Preserve pay and employment provenance.** Read the LinkedIn pay block
   when present. Pasted body text can lack that block. Retain base pay,
   currency, period and contract labels from the corresponding source.
   Leave comparative salary judgments to a known persona threshold or an
   explicit benchmark.

The first two changes address reproduced failures and can be covered with a
small raw-text fixture. Keep the combined youth, mentoring, and workload
interpretation as an assistant evaluation case.
