# 2026-12-22 — Deepen the 75 remaining outlines and raise chapter-depth standards

## Scope

Owner asked to write detailed, chapter-specific outlines into the 75 remaining
`status: outline` chapter files and to update `meta/style-guide.md` and
`meta/authoring-protocol.md` so future chapters are written to a deeper standard.

## Changes

- `meta/style-guide.md`: replaced the old 1,500–4,000 word guidance with a deeper
  chapter standard (core technical chapters 6,000–10,000 prose words; conceptual,
  craft, and career chapters 4,000–8,000; split only above ~12,000 words or mixed
  responsibilities). Added mandatory depth layers: outcomes/prerequisites, mental
  model/diagram, internals, at least two runnable scenarios or one multi-case lab
  wired to `code/`, failures/debugging/observability/production notes,
  alternatives/trade-offs/decision guide/pitfalls/self-check/exercises, annotated
  official sources and book locators. Non-code chapters require templates,
  checklists, worked examples, case studies, and review exercises.
- `meta/authoring-protocol.md`: Step 1 now requires a scope statement plus a
  chapter-specific detailed outline under all 12 sections before research; Step 2
  expands research coverage (internals, edge cases, failures, deprecations,
  production, at least two book locators where possible); Step 3 drafts to the
  deeper style-guide standard and the full detailed outline; Step 4 requires two
  scenarios / a multi-case lab or non-code artifacts; Step 5 verifier checks outline
  coverage, depth, no generic filler, labs/failure modes/artifacts.
- All 75 `status: outline` chapter files now contain detailed, chapter-specific
  outlines using **Why it matters**, **Mental model**, **Learning outcomes**,
  **Prerequisites / artifact**, internals bullets, pinned-stack labs, version
  watch items, trade-offs, decision tables, production checklists, pitfalls,
  planned verified examples/labs, self-check questions, source packet plan, and
  changelog. Frontmatter, `status: outline`, `verified_at: null`, `sources: []`,
  titles, and section-3 headings remain schema-valid.
- Outline content is planning language only; no chapter was verified and no
  factual claims were promoted to verified status in this task.

## Gates run

- Outline coverage check: 75 outline files, 0 missing detail markers, 0 template bodies.
- `python3 scripts/verify_kb.py`: 86 chapters, `{'outline': 75, 'verified': 11}`, errors 0.
- `python3 scripts/verify_sources.py`: 22 version rows, 137 official sources valid.
- `python3 -m unittest discover -s tests`: 70 tests OK.
- `.venv/bin/zensical build`: OK.
- `git diff --check`: OK after trailing-whitespace fix.

## State

- 11 verified chapters / 75 detailed outline chapters; 137 official sources unchanged.
- Next chapter remains `book/02-spring-boot-4-2/05-configuration-and-profiles.md`;
  it and the other 74 outline chapters now have detailed outlines to research and
  draft from.
- No commit made for this task yet; branch `phase-0-foundation`, no push.
