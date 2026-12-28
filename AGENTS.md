# Agent rules for `java-backend-atlas`

## Mission

Maintain a single, living, source-cited English knowledge base for Java 27 +
Spring Boot 4.2.1 backend development. Content ships only when it can be traced to a
source and, for code, when it compiles and tests pass.

## Hard rules

1. **Source hierarchy:** official docs/API reference/JEPs/release notes > curated books
   > bookmarks/blogs/videos. Never present a lower tier as authoritative over a higher
   one. Official docs win on conflict.
2. **No hallucinated facts.** Every version-sensitive or non-obvious claim needs an
   inline citation with source id. If not verified, mark it as pending or leave it out.
3. **Research packet first.** Do not write a chapter from memory. Create
   `sources/excerpts/<topic>.md` with verbatim extracts and locators before drafting.
4. **Verify before `status: verified`.** Use an independent verifier (fresh context)
   against the packet. Record the result with `meta/templates/verification.md`.
5. **Versions are not from memory.** Check latest GA/LTS from primary sources or
   Context7; record `verified_at`. Update `sources/registry/versions.yaml`.
6. **Code must run.** Examples in chapters mirror files in `code/` that compile and
   are tested with the pinned toolchain (Java 27, Spring Boot 4.2.1, Gradle wrapper).
   Do not invent APIs.
7. **Never touch originals.** `/home/phuochoan/BOOKS`, the latest Chrome bookmark
   export `/home/phuochoan/Projects/Bookmark/bookmarks.html` (and dated copies), and
   `/home/phuochoan/Centralized Knowledge/bookmarks_organized_v4.html` are read-only.
   Archive moves only via an approved manifest and `scripts/apply_archive.py`.
8. **No copyrighted bulk text in git.** Store metadata, short excerpts with locators,
   and symlinks to originals. Extracted full text is local-only and gitignored.
9. **No secrets.** Never print, log, or commit tokens/keys. Read from environment.
10. **English only** in repository files. Chat with the owner is Vietnamese.
11. **Context safety.** One scoped task per session. Update `meta/STATE.md`, session
    log, and `meta/sessions/NEXT-SESSION.md` (resume prompt) before ending.
12. **Latest-only:** write for Java 27, Spring Boot 4.2.1, and the newest pinned tools. Do not include legacy, deprecated, removed, or historical weakness commentary.
13. **Ponytail:** smallest complete change; no speculative abstraction or options.

## Workflow for a chapter

1. Pick the next chapter from `book/<volume>/README.md` and `meta/STATE.md`.
2. Collect sources: official docs (Context7 / webfetch), in-scope books (locators),
   bookmarks. Write `sources/excerpts/<chapter>.md`.
3. Draft chapter from `meta/templates/chapter.md`; set `status: research` -> `draft`.
4. Build/test code examples in `code/`.
5. Independent verifier checks claims vs. packet; fix; set `verified` + `verified_at`.
6. Run `python3 scripts/verify_kb.py` and relevant tests.
7. Update `meta/coverage-matrix.md`, `meta/STATE.md`, session log; commit
   (`docs(<volume>): ...` or `feat(...)` conventional commit).

## Agent skills

### Issue tracker

Issues and specs live in this repo's GitHub Issues (`hoanhophuoc/java-backend-atlas`, private) via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five canonical triage labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context layout: `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.

## Quality gates

- `python3 scripts/verify_kb.py` must pass.
- `python3 -m unittest discover -s tests -v` must pass.
- Non-outline chapter pages must have citations for claims and non-null `verified_at`
  when `status: verified`.
- Java code changes must pass `./gradlew build` in `code/` (once code exists).
