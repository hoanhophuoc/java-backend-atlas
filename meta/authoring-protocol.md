# Authoring Protocol (Anti-Hallucination Pipeline)

No step may be skipped. Chapters are authored in a scoped session (1–2 chapters).

## Step 1 — Scope and detailed outline

- Pick chapter(s) from `book/<volume>/README.md` and `meta/STATE.md`.
- Check `meta/coverage-matrix.md` for existing sources and linked version entries.
- Identify which registry versions the chapter covers.
- Confirm the chapter page contains a chapter-specific detailed outline under all 12
  mandatory sections: mental model, internals, version-pinned usage, changes,
  alternatives, decision guide, production checklist, pitfalls, labs/examples,
  self-check, and target sources. Replace generic template text with concrete topics,
  labs, trade-offs, and questions before research starts. Keep `status: outline` and
  empty `sources` until the research packet exists.

## Step 2 — Research packet (`sources/excerpts/<topic>.md`)

Use `meta/templates/research-packet.md`. Collect **before writing prose**:

- Official docs/JEPs/release notes/API reference, fetched live (Context7, webfetch, or
  official site). Record URL, version/page title, accessed date, and verbatim excerpt.
- In-scope books: book id, edition, page/chapter locator, short verbatim quote (fair
  use) or precise paraphrase with locator. Aim for at least two book locators where
  the volume has suitable books.
- Cover more than the happy path: internals/lifecycle, defaults and edge cases,
  current failure modes/debugging, latest API capabilities, production operations, and
  performance/security implications. Do not collect legacy, deprecated, removed, or
  historical weakness material for the chapter.
- Bookmarks/blogs/videos: only as supplementary; note tier.

Every fact planned for the chapter must trace to an excerpt or be marked open question.
Record coverage gaps in the packet; fill them with another primary source or book
section instead of memory. If a required source cannot be found, the chapter stays
`research`.

## Step 3 — Draft

- Start from `meta/templates/chapter.md` and follow the depth standard in
  `meta/style-guide.md`: core technical chapters target 6,000–10,000 words of prose;
  conceptual, craft, and career chapters target 4,000–8,000 words.
- Implement every mandatory layer from the detailed outline, not only a summary:
  learning outcomes, mental model/diagram, internals, version-pinned usage, at least
  two runnable scenarios or one multi-case lab (or worked templates, checklists, and
  case studies for non-code chapters), failure/debugging, trade-offs, decision guide,
  production checklist, pitfalls, self-check, exercises, and annotated sources.
- Do not pad or repeat. If the topic is still thin after the outline, return to the
  research packet for more primary evidence, a deeper book section, or a concrete lab.
- Set `status: research` when the packet is complete, `draft` when the prose covers
  the full detailed outline.
- Cite inline for every version-sensitive or non-obvious claim.
- Section 4 "Latest capabilities in the pinned version" describes current APIs and
  modules only; omit legacy, deprecated, removed, and weakness commentary.
- Code snippets must correspond to compile/test-verified files in `code/`.
- Write in English per `meta/style-guide.md`.

## Step 4 — Executable example

- Put runnable code under `code/` (Gradle module or package) with at least two
  scenarios or one multi-case lab covering happy path, failure/validation path, and
  edge cases where relevant.
- Chapters without runnable code must ship usable templates, checklists, worked
  examples, or case studies that can be reviewed like tests.
- Build/test with pinned toolchain (`./gradlew test`).
- Reference the code path from the chapter.

## Step 5 — Independent verification

- Use a fresh-context `reviewer` or `general` subagent with the packet + draft.
- Verifier checks: every claim supported, citation correct (quote matches source),
  version facts and latest API claims correct, no legacy/deprecated/removed content,
  code compiles/tests, no invented APIs.
- Verifier also checks depth: every detailed-outline bullet is covered, no empty
  headings or generic filler, technical chapters include runnable labs plus failure
  modes/debugging, and non-code chapters include concrete artifacts. Flag a
  summary-only chapter that falls below `meta/style-guide.md`.
- Record outcome using `meta/templates/verification.md` in the chapter's `Sources` or
  `meta/verifications/`.
- Fix all blocking findings before setting `status: verified`, `verified_at: YYYY-MM-DD`.

## Step 6 — Bookkeeping

- Update `meta/coverage-matrix.md` (chapter <-> sources <-> versions).
- Update `meta/STATE.md` and write session log + `meta/sessions/NEXT-SESSION.md`.
- Run `python3 scripts/verify_kb.py` and tests.
- Commit with a Conventional Commit.

## Updating an existing verified chapter

Trigger: version bump, source URL changed/broken, or error report.

1. Check `meta/coverage-matrix.md` and `sources/registry/versions.yaml` to see which
   version/source the chapter uses.
2. Mark affected pages `status: stale` (keep `verified_at` until re-verified).
3. Re-run research packet update for only the changed facts.
4. Patch the chapter; rerun step 4–6.
5. Record the change in the chapter `Changelog` and in `meta/decisions/` if structural.
