---
id: 14.technical-writing-and-adrs
title: Technical Writing, API Docs, and ADRs
part: 14-engineering-craft
chapter: 3
level: middle
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- documentation
---

# Technical Writing, API Docs, and ADRs

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** unclear docs/PRs/designs cause rework and wrong decisions; technical writing is a core engineering skill, not an add-on.
- **Mental model:** audience + purpose → outline/structure → concrete detail/examples → review/publish → maintain/version; ADR/RFC/runbook/README are recurring formats.
- **Learning outcomes:** write clear docs/PRs/ADRs/RFCs/runbooks; structure for audience; edit for concision; document decisions/operations; keep docs maintained.
- **Prerequisites / artifact:** architecture/ADRs, engineering practice; lab with a README, ADR, runbook, and review/revision exercise.

## 2. How it works (deep dive)

- Writing principles: audience/purpose, BLUF/inverted pyramid, plain English/short sentences, active voice, concrete examples, definitions, avoiding jargon/ambiguity; docs-as-code.
- Document types: README (what/why/run/test/contribute), ADR (decision/context/consequences), RFC/design doc (problem/options/API/rollout/risks), runbook (alerts/diagnosis/mitigation), API docs (examples/errors/auth), postmortem (timeline/impact/actions), onboarding/architecture overview.
- Structure/formatting: headings, tables, diagrams (C4/sequence), code blocks, links, checklists, version/owner/date, status badges; minimal-but-complete templates.
- Precision in technical claims: separating fact/assumption/unknown, version pinning, reproducible commands, citing sources, avoiding stale screenshots/paths.
- Editing/review: cut filler, check consistency/terminology, read aloud, peer review, test commands/links, accessibility/readability.
- Maintenance: doc ownership, freshness reviews, docs near code, automated checks (spelling/links), superseding/archiving, changelog.
- Writing workflow: think/outline/draft/edit/revise; timebox; using AI assistance responsibly (verify facts/avoid hallucination).
- Communication formats: incident updates, status reports, decision memos, emails/messages, review comments; brevity/actionability.

## 3. Modern usage (general engineering / repo docs)

- **Version-pinned setup:** Markdown docs in repo (`docs/`/ADRs), Mermaid/PlantUML diagrams if used, docs site (e.g. Zensical) optional; examples from Boot 4.2.1 repo.
- **Guided labs:** write/improve README; author ADR with alternatives/consequences; runbook for an alert; peer review/rewrite exercise; link/fact check pass.
- **Best practices:** start with audience/outcome; use templates; provide runnable examples; keep docs close to code; version/owner/date; review like code.
- **Artifact (planned):** templates (README/ADR/RFC/runbook/postmortem), worked examples, review checklist — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current Zensical site, Markdown/lint tooling, ADR templates, and docs-as-code workflow.
- API docs from current Spring Boot 4.2.1/OpenAPI tooling.

## 5. Alternatives and trade-offs

- **Docs-as-code in repo vs wiki/confluence:** repo docs version with code/reviewable; wikis are searchable/accessible but drift; choose by audience/maintenance.
- **ADR vs full design doc/RFC:** ADR is short decision record; design doc explores full solution; RFC invites wide feedback; match artifact to need.
- **Concise checklist vs narrative guide:** checklists are fast at 3 a.m.; narratives teach context; combine.
- **Manual vs generated API docs:** generated docs stay current but can be verbose; manual docs add context but drift; combine with contract validation.
- **When not to write a doc:** ephemeral chat/trivial change; record decisions in PR/commit/ADR as appropriate.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| New repo/service | README with run/test/architecture | Undocumented local setup |
| Architecture decision | ADR with context/alternatives/consequences | Chat-only decision |
| Complex feature design | RFC/design doc + review | Surprise big PR |
| Production alert | Runbook with diagnosis/mitigation | Tribal knowledge |
| Stale doc | Update or archive with owner approval | Leaving misleading docs active |

## 7. Production checklist

- [ ] Docs have clear audience/purpose/owner/last-reviewed date.
- [ ] Commands/examples/links tested and version-referenced.
- [ ] Decision docs include alternatives/consequences; runbooks include mitigation/escalation.
- [ ] Terminology/status/links consistent; review process defined.
- [ ] Maintenance/freshness cadence + docs checks in CI where possible.

## 8. Pitfalls

1. **Writing for the author, not audience** — no outcome/context; start with reader/question.
2. **Stale commands/links/versions** — misleads operators; test/date docs.
3. **Wall of text/no structure** — hard to act on; headings/checklists/examples.
4. **Decision doc without alternatives/consequences** — not useful later; include trade-offs.
5. **Hallucinated/unverified technical claims** — erodes trust; cite sources/test commands.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** README/ADR/runbook/postmortem templates + worked examples with tested commands, peer review checklist.
- **Evidence required at verification:** complete artifacts, link/command checks where possible, and style references.

## 10. Self-check

1. How does audience/purpose change a technical document?
2. What sections make an ADR or runbook useful?
3. How do you edit technical prose for clarity and concision?
4. How do you keep documentation from going stale?

## 11. Sources

- **Target official sources:** Google technical writing resources, Write the Docs/Docs-as-Code guidance, ADR/MADR references, README/runbook best practices.
- **Volume books:** The Elements of Style; On Writing Well; Docs for Developers; Software Engineering at Google; The Pragmatic Programmer.
- **Packet plan:** create `sources/excerpts/14-technical-writing-and-adrs.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
