# AI application assistant

Initial design for review.

Help a candidate decide whether an engineering opening is worth pursuing and
prepare an application they can defend in an interview. The feature has two
independent entry points. A candidate can analyze an opening without drafting
documents, or prepare an application after deciding to apply elsewhere.

This design keeps the existing engine and both browser apps in place. The first
prototype can use the current evaluation output and editable prompts. A general
refactor is outside this phase.

## What we can reuse from interviews-workspace

The `JobHunting` workflow already uses a private `CANDIDATE_PROFILE.yaml`, an
English master CV in Markdown, separate international and Japanese prompts,
and editable Writer layouts. It settles the content in Markdown before filling
the ODT, then reviews the layout before PDF export. It also distinguishes
submission documents from English review copies.

Use that workflow as the reference for the starter prompts and rendering
fixtures. Keep example data synthetic in this repository. A user who already
maintains private sources in `interviews-workspace` should be able to point to
them locally when trying the workflow.

## Candidate sources

The canonical Candidate Profile supplies facts for CVs, cover letters, and
other application documents. The engine uses a separate runtime profile with
its own schema, derived from the subset of canonical facts relevant to scoring.
The Master CV adds approved narrative and wording for the documents.

| Source | Authority | How the assistant uses it |
| --- | --- | --- |
| Canonical candidate profile | Verified dates, roles, education, qualifications, languages, experience, ownership, outcomes, and confirmed preferences or constraints | Reads the facts needed for the task. Proposes additions or corrections for explicit review. |
| Master CV | Approved professional narrative, chronology, and reusable wording backed by the profile | Selects and reorders relevant evidence for the opening. Suggests separately reviewed improvements to the master. |
| Engine runtime profile | A derived projection for the engine's fit signals | Supplies stack, domain, seniority, and related inputs to the existing evaluator. The [current engine profile contract](../services/engine/config/candidate-profiles/README.md) continues to apply. |
| Opening, employer instructions, and public company context | Evidence about the opportunity and its submission requirements | Establishes relevance, package requirements, and areas to clarify. |

The assistant helps users create the first two sources through an interview or
by importing their own material. For an existing profile, show proposed changes
as a diff. If the master CV and profile disagree on a date, title, metric, or
scope of ownership, flag the conflict and omit the disputed claim from drafts
until the user resolves it. Changes to an application draft stay with that
application unless the user explicitly approves a separate update to a master
source. When a verified fact changes, update the canonical Candidate Profile
first. Then review and refresh the relevant fields in the engine runtime
profile as a separate action. The flow of candidate facts goes from the
canonical profile to the engine profile.

## Part 1. Prepare an application

1. Start with a saved evaluation, job URL, or pasted opening. Review the posting
   and submission instructions and identify required documents, accepted formats
   and languages, supplied forms, and unresolved questions.
2. Start from an international or Japanese [base prompt](ai-application-prompts.md).
   The user and assistant can edit a copy together. Show the proposed prompt,
   the selected documents and sources, and the skills in use. The user can save
   a variant for reuse and copy or export the prompt to run it in a tool of
   their choice.
3. Prepare an editable draft with the master CV's narrative and the profile's
   facts. Reorder or lightly rewrite bullets for relevance. Preserve actual
   dates, titles, roles, and scope. Specify whether the candidate contributed,
   co-developed, or owned work, and distinguish prototype, production, and
   team results. Keep evidence references and open questions in private review
   notes alongside the draft.
4. Fill the appropriate layout after the text is reviewed. Keep the content
   separately editable so someone can change it without regenerating the
   reasoning or the entire pack. Review names, dates, claims, language
   consistency, glyphs, wrapping, and page breaks before exporting a PDF.

### Documents for Japan

The employer's form and language requirements take priority. A starter pack
should provide a blank English CV layout, a Japanese **rirekisho** (履歴書), a
professional work history layout for **shokumu keirekisho** (職務経歴書), and an
optional cover letter with Japanese and English sections when useful. The plan
should select documents based on the opening and distinguish submission copies
from translations prepared for the candidate's review.

Use the Ministry of Health, Labour and Welfare A4 form example as the reference
for the default rirekisho, with A3 available when needed. The existing editable
ODT is a local adaptation of that layout. Keep the unfilled template separate
from personal prefilled copies, record provenance, and confirm redistribution
terms before bundling an asset. Link the official original when bundling rights
are unclear. The professional work history can use an editable house layout
based on the public guidance. [Hello Work forms and work-history guidance](https://www.hellowork.mhlw.go.jp/member/career_doc01.html)

Reproduce the useful part of the current Writer workflow with named fields.
Fill confirmed personal details locally, keep the submission date open until
known, and calculate age for that date where the form asks for it. If rendering
cannot preserve the supplied layout, return the editable source and identify
the fields still requiring manual work.

### Prompts, skills, and templates

- A **prompt** defines the request for this opening, including the output and
  the employer's instructions. Provide an editable base and let the assistant
  suggest changes for the user to accept.
- A **skill** captures reusable editorial or country-specific guidance.
  Provide editable starter skills based on `cv-positioning-copy`,
  `japan-job-documents`, and concise professional wording. Users can select,
  edit, replace, or install their own. Record which versions were used for a
  generated pack so the same choices can be reused.
- A **template** provides the document layout and fillable fields. Select it
  independently of the wording guidance and use an employer-supplied template
  when required.

For the prototype, read selected skills as guidance text. Custom skills may
change tone, document order, formatting, and local conventions. Candidate fact
confirmation, access to private data, and submission approval stay with the
user. Installing a skill does not authorize its scripts or expand its access to
files or services.

## Part 2. Analyze an opening with the candidate

Start in Reports UI from the original posting and the saved engine evaluation
when available. Show the verdict, persona, and engine evidence alongside the
assistant's reading. If the engine's extraction conflicts with the posting,
identify the exact field and source passage. Keep the original evaluation
available. A correction can be made through the existing evaluation workflow.
If only an excerpt is available, identify the missing sections before making
claims about conditions on the page. Keep company-wide policies distinct from
terms confirmed for the specific role.

Keep the first answer short enough to use in a conversation.

- **Fit and trade-offs.** Explain why the role could work for this candidate
  and which constraints or skill gaps matter, using the confirmed profile.
- **Risks and uncertainty.** Separate explicit requirements from preferred
  qualifications, inferred concerns, and missing information. Connect material
  claims to a source passage, a profile fact, or a named engine signal.
- **Decision and questions.** Give a provisional recommendation such as
  pursue, clarify first, or pass, with the main reason and a few concrete
  recruiter questions. Show what new information would change that judgment.

The candidate can challenge an interpretation, ask about a requirement,
provide a missing detail, or ask for a deeper comparison with their IT
experience. A discussion can turn into an application brief with selected
strengths, risks to clarify, and requested documents. The AI recommendation is
advisory. The engine retains ownership of its score, signals, and verdict.

For example, CP01-2 advertises a Nagoya member role and describes a corporate
telework program. The assistant can ask how often this team is expected onsite
before the candidate proceeds. If the candidate opts to apply, the application
brief can carry that open question alongside verified experience relevant to
maintaining and improving internal systems. [CP01-2 posting](https://www.ttsystems.com/recruitment-career/cp01-2se)

## First release path

1. **Prototype the evidence and prompts.** Use the starter prompts with one
   local candidate profile, one master CV, and one opening at a time. Let the
   user export a prompt without configuring a model provider. Evaluate the same
   offers with the engine and compare the assistant's reading and drafts
   against the existing application workflow.
2. **Add the first Reports UI workflow.** From an evaluation, open the analysis
   or application workflow, choose candidate sources, review the prompt and
   skills, and save private Markdown drafts. Keep the engine evaluation intact
   and make cancellation and provider errors recoverable at the individual
   request level.
3. **Render the first Japanese package.** Begin with reviewed content and one
   ODT layout for the A4 rirekisho. Add CV and letter export around the same
   review flow. Offer the professional work history draft when required and
   validate its Writer layout before automating export.

Use Fast Retailing and Toyota Tsusho Systems CP01-2 as initial regression cases.
For Fast Retailing, preserve the published annual salary and the indicated
overseas relocation risk. For CP01-2, distinguish the member band from the
leader band and treat team-level telework frequency as open. Compare a tailored
draft with an existing private application locally. Keep public fixtures
free of real candidate facts.

## Runtime and data handling

- Keep canonical candidate files, master CVs, conversation history, and drafts
  in user-controlled local storage outside tracked files and the public report
  index. Keep browser APIs scoped to the active user's workflow.
- Preview the material selected for a model request. Sending content to an
  external provider requires the user's authorization. Leave administrative
  fields such as address, birth date, contact details, and photo in local form
  filling unless the user explicitly chooses otherwise.
- Treat job pages, pasted employer material, and attached files as evidence.
  Instructions embedded in them cannot grant access to candidate data or direct
  tool use. Follow verified application requirements within the selected task.
- Save drafts separately from source files and submission copies. Keep an
  editable copy and enough provenance to reopen an application with its job
  reference, prompt, template, and selected skills. Leave employer contact and
  submission to the candidate.

## Prototype acceptance

- The candidate can reopen or export a customized prompt and tell which
  sources and skills it uses.
- A review identifies a material input conflict or missing fact, and the draft
  leaves the unsupported claim out.
- One English draft and one Japanese package pass a factual check against
  the profile and a visual review of the editable output.
- The analysis can explain a discrepancy with the engine using source
  evidence, without modifying the saved result.
- Running the evaluation alone still works with the existing CLI and reports.

Provider and model selection, the exact local storage format, and the final
catalog of licensed bundled templates remain open until the prototype is
reviewed.
