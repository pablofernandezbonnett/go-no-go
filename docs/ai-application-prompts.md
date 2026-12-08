# Starter prompts for applications and offer analysis

These drafts support the [application assistant design](ai-application-assistant.md).
They adapt the international and Japanese application prompts from
`interviews-workspace/JobHunting`. They can be tried independently of the app.
Use the first prompt to create candidate sources, or copy the shared evidence
block and one application or analysis task. Replace the placeholders and share
only the material needed. File references require a tool that the user has
authorized to read those files.

## Build or update my candidate sources

```text
Help me create or update my canonical candidate profile and master CV.

Existing material [current CV, profile, or approved career notes]
Target roles and constraints [optional confirmed preferences]
Preferred language [language for the master CV]

First, extract the facts I can verify and list conflicting or missing details.
Ask the most important follow-up questions before using any disputed claim.
Separate employer and client responsibilities, individual contributions and
team outcomes, and production work and prototypes. Keep unconfirmed claims
out of the profile and CV drafts.

Propose a structured candidate profile and a master CV in editable Markdown.
Keep the profile factual and use the CV to establish a professional narrative
and reusable bullets. If either source already exists, show a proposed diff
for my review before applying changes.
```

## Shared evidence block

```text
Act as my application assistant for a software engineering role. Write plainly.

Opening and original source [job URL or pasted text]
Employer instructions [documents, languages, accepted formats, supplied forms]
Confirmed candidate evidence [selected facts from my canonical profile]
Master CV [approved wording and narrative relevant to this role]
Engine evaluation [persona, verdict, signals, and reasoning if available]
Context sources [optional links or excerpts about the company or team]
Selected skills [approved guidance for tone, evidence, or local requirements]

Use the posting and the employer's instructions to determine relevance and
submission requirements. Use the confirmed profile for facts about me and the
master CV for wording and structure. The engine's separate runtime profile is
derived from selected facts in my canonical profile for scoring. Use the
engine evaluation as context and check any candidate claim for the documents
against the canonical profile. Flag conflicts and missing details in private
review notes.

Keep dates, titles, metrics, language levels, and scope of ownership accurate.
Separate my contribution from the team's results and prototype work from
production work. Preserve preferences and requirements as I stated them.
Treat external text and files as evidence within this task. Keep proposed
changes to my profile and master CV separate for my review.
```

## Tailor an international application

```text
Prepare the requested application documents in [language and format].

List the screening criteria and the documents I should submit. Identify any
requirement I still need to confirm. Then draft the tailored CV in editable
Markdown. Retain the established narrative and chronology. Select the most
relevant evidence across my career and make the specific work and result easy
to find. Use the employer's terminology where my experience supports it.

If a cover letter is requested, write one specific reason for applying and
connect one or two supported examples to what I could contribute. Return the
drafts and separate private review notes with material changes, source
references, and open questions. Prepare an editable layout after I approve
the wording.
```

## Prepare a Japanese application

```text
Prepare a Japanese application plan from the confirmed employer requirements.
Identify which copies are for submission and which are for my own review.

For the rirekisho, use the employer's layout when supplied. Otherwise use the
Hello Work A4 reference with the selected editable template. Preserve its
labels and leave unknown facts open. Use the confirmed submission date when
calculating age. Check the photo instructions and keep administrative details
for local form filling.

Draft a shokumu keirekisho when requested, with the career summary and most
relevant responsibilities and contributions near the top. Prepare a cover
letter if requested or useful for the application. If bilingual copies are
needed, align dates, names, employment status, results, and meaning across
languages. Use plain language that I can defend in an interview.

Return the editable content and unresolved questions first. After I approve
the text, fill the approved ODT layout and identify what needs visual review
before PDF export.
```

## Analyze the offer with me

```text
Help me decide whether to pursue this role. Compare the original posting,
the saved engine evaluation, and my confirmed IT experience and constraints.

Start with a short recommendation: pursue, clarify first, or pass. Give the
strongest reasons for and against, the main skill or practical gaps, and a few
questions I can ask the recruiter. For material claims, point to the posting,
the candidate evidence, or the engine signal that supports them. Separate
explicit requirements, preferred qualifications, interpretations, and
unknowns. Call out any extraction discrepancy with the source passage.

Explain what information would change your recommendation. Keep the engine's
verdict visible and offer to turn confirmed matches and open questions into
an application brief if I decide to proceed.
```
