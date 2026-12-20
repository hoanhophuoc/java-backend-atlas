# Authoring Protocol (Anti-Hallucination Pipeline)

No step may be skipped. Chapters are authored in a scoped session (1–2 chapters).

## Step 1 — Scope

- Pick chapter(s) from `book/<volume>/README.md` and `meta/STATE.md`.
- Check `meta/coverage-matrix.md` for existing sources and linked version entries.
- Identify which registry versions the chapter covers.

## Step 2 — Research packet (`sources/excerpts/<topic>.md`)

Use `meta/templates/research-packet.md`. Collect **before writing prose**:

- Official docs/JEPs/release notes/API reference, fetched live (Context7, webfetch, or
  official site). Record URL, version/page title, accessed date, and verbatim excerpt.
- In-scope books: book id, edition, page/chapter locator, short verbatim quote (fair
  use) or precise paraphrase with locator.
- Bookmarks/blogs/videos: only as supplementary; note tier.

Every fact planned for the chapter must trace to an excerpt or be marked open question.
If a required source cannot be found, the chapter stays `research`.

## Step 3 — Draft

- Start from `meta/templates/chapter.md`.
- Set `status: research` when packet is complete, `draft` when prose is complete.
- Cite inline for every version-sensitive or non-obvious claim.
- "What changed / deprecated / removed" section must reflect the pinned versions.
- Code snippets must correspond to compile/test-verified files in `code/`.
- Write in English per `meta/style-guide.md`.

## Step 4 — Executable example

- Put runnable code under `code/` (Gradle module or package).
- Build/test with pinned toolchain (`./gradlew test`).
- Reference the code path from the chapter.

## Step 5 — Independent verification

- Use a fresh-context `reviewer` or `general` subagent with the packet + draft.
- Verifier checks: every claim supported, citation correct (quote matches source),
  version facts correct, deprecated/removed claims correct, code compiles/tests,
  no invented APIs.
- Record outcome using `meta/templates/verification.md` in the chapter's `Sources` or
  `meta/verifications/`.
- Fix all blocking findings. Only then set `status: verified`, `verified_at: YYYY-MM-DD`.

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
