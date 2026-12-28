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

- Official docs/JEPs/release notes/API reference, fetched live. Use the local
  docs pipeline instead of pasting whole pages into context:
  - `python3 scripts/official_docs.py fetch <source-id>` downloads the page into
    `sources/official-cache/<slug>/` (gitignored), converts it to text, and prints
    the heading line numbers.
  - `python3 scripts/official_docs.py sections <source-id>` lists headings.
  - `python3 scripts/official_docs.py search <source-id> "<text>" --context 2`
    searches with line numbers; `read <source-id> <start>-<end>` prints a range.
  - Record URL, version/page title, accessed date, section/line locator, and a short
    verbatim excerpt in the packet. Never dump the full page into a packet or chat.
- **Minimum official coverage:** every technical chapter needs at least 10 tier-1
  official sources in its frontmatter `sources` list (`type: official`). Include,
  where they exist: the reference documentation, the API reference or Javadoc for
  the types used, and release notes/upgrade notes/JEP/spec for version-sensitive
  behavior. If the chapter instead has an official source gap, record it in the
  packet and resolve it before verification.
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
  `meta/style-guide.md`: core technical chapters target at least 10,000 words of
  prose; conceptual, craft, and career chapters target at least 6,000 words. There is
  no hard cap; split only when a topic exceeds about 20,000 words or mixes distinct
  responsibilities.
- Write in the **book voice** from `meta/style-guide.md`: one running example, a
  narrative that moves from mental model and basics to internals and production at
  scale, and best practices with their reasoning. Do not pad, and do not add
  disconnected facts to reach a word target.
- Use Mermaid diagrams only where a diagram clarifies architecture, lifecycle,
  flow, state, or a decision. No diagram quota; a table or list is fine otherwise.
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
- Fresh context required: drafting and verifying happen in separate agent contexts.
- Verifier checks: every claim supported, citation correct (quote matches source),
  version facts and latest API claims correct, no legacy/deprecated/removed content,
  code compiles/tests, no invented APIs.
- Verifier checks the official source count (at least 10 `type: official` entries)
  and that reference docs, API reference/Javadoc, and release notes/JEP/spec are
  present where they exist. Stale or missing official sources block verification.
- Verifier checks book voice and depth: reading flow, running example, progressive
  depth, no padding or bullet-only filler, no unnecessary diagrams, no missing
  best-practice reasoning.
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

## Upgrading an existing verified chapter to the Atlas book standard

Owner direction (2026-12-28): keep the existing chapter and its lab as the base,
then raise it to the book standard above. Do not rewrite from zero and do not add
filler.

1. Pick the next chapter in rollout order. Start with the pilot chapter
   `02.ioc-container-and-beans`, then go volume by volume from `00` through `15`.
   Later chapters (including the new volumes in the curriculum proposal) follow after
   the owner approves them.
2. Mark the chapter `status: draft` and keep `verified_at` until verification passes.
   Other verified chapters stay `verified` until their turn; the chapter is
   re-verified after the upgrade.
3. Refresh the research packet: official docs fetched through
   `scripts/official_docs.py`, at least 10 official sources including reference
   docs, API reference/Javadoc, and release notes/JEP/spec where they exist. Keep
   existing book locators that still apply; add new ones only with a locator.
4. Rewrite the prose to the book standard. Keep the verified lab in `code/`; extend
   it only when the new content needs a runnable example or test, and keep the tests
   deterministic and passing on the pinned toolchain.
5. Run the gates, run the independent verification, fix blocking findings, then set
   `status: verified` with a new `verified_at` and add a Changelog line.

## Updating an existing verified chapter

Trigger: version bump, source URL changed/broken, or error report.

1. Check `meta/coverage-matrix.md` and `sources/registry/versions.yaml` to see which
   version/source the chapter uses.
2. Mark affected pages `status: stale` (keep `verified_at` until re-verified).
3. Re-run research packet update for only the changed facts.
4. Patch the chapter; rerun step 4–6.
5. Record the change in the chapter `Changelog` and in `meta/decisions/` if structural.
