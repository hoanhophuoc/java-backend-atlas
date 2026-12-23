# Style Guide

## Voice and audience

- English, second person, direct, prescriptive where a best practice is settled,
  explicit where it is a trade-off.
- Audience tiers: `junior`, `middle`, `senior`, `staff` (frontmatter `level` describes
  the deepest tier a chapter reaches; it still starts from first principles).
- Explain **what**, **why**, **how it works**, **when to use**, **when not to**,
  **alternatives**, and the **current capabilities** of the pinned version.
- **Latest-only rule:** write for the newest pinned GA toolchain and APIs. Do not
  include legacy, deprecated, removed, or historical weakness commentary. Keep
  current failure modes, debugging steps, and trade-offs.

## Chapter structure (mandatory sections, adapt depth not order)

1. Why it matters / mental model
2. How it works (deep)
3. Modern usage and best practices (newest pinned Java / Spring Boot 4.2)
4. Latest capabilities in the pinned version (current APIs only)
5. Alternatives and trade-offs
6. Decision guide (when to use which)
7. Production checklist
8. Pitfalls
9. Verified example / worked artifact (link to `code/` or reusable templates, checklists, case studies)
10. Self-check questions
11. Sources
12. Changelog

## Citations

- Inline form: `[^src:java25-jep444]` or `([Java 25 JEP 444](https://openjdk.org/jeps/444))`.
- Every version-sensitive or non-obvious claim has a citation.
- Prefer primary sources: JEPs, official docs, release notes, API reference.
- Book citations include page or chapter locator: `(Book: Effective Java 3e, p. 234)`.
- Do not cite a bookmark/blog as authoritative when an official source exists.

## Formatting

- One sentence per line is *not* required; wrap at ~100 columns for readable diffs.
- Code fences tagged with language (`java`, `bash`, `yaml`, `sql`, `json`).
- Tables for version matrices and alternatives.
- Mermaid `.mmd` for complex diagrams; inline small diagrams in code fences.
- Headings: `#` for the chapter title only; `##` for sections; `###` for subsections.
- Use relative repo links for internal references, e.g. `[Java 25](../01-java-25-lts/...md)`.

## Terminology

- Use the newest pinned versions: currently Java 27, Spring Boot 4.2.1, and
  Spring Framework 7.1.1.
- Use current official names; omit renames, deprecations, removals, and weakness
  commentary.
- Do not use "latest" as a substitute for a pinned version; state the version.

## Length and depth

- Depth beats brevity. Core technical chapters target 6,000–10,000 words of prose; code
  blocks, tables, and source lists are extra. Conceptual, craft, and career chapters
  target 4,000–8,000 words. Split a topic only when it exceeds about 12,000 words or
  mixes distinct responsibilities.
- Every technical chapter must include:
  - clear learning outcomes and prerequisites;
  - a mental model with at least one diagram or flow table;
  - internals and lifecycle details beyond API usage;
  - at least two runnable scenarios or one multi-case lab wired to `code/`, with
    deterministic tests on the pinned toolchain;
  - failure modes, debugging steps, observability, and production implications;
  - alternatives, trade-offs, a decision guide, pitfalls, self-check questions, and
    practice exercises;
  - annotated official sources, book locators, and research-packet evidence.
- Chapters without runnable code must include concrete templates, worked examples,
  checklists, case studies, and review exercises instead of empty headings.
- Do not pad with repetition. Every section must add new information, examples, or
  decisions that the reader can apply.
