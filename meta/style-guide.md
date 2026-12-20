# Style Guide

## Voice and audience

- English, second person, direct, prescriptive where a best practice is settled,
  explicit where it is a trade-off.
- Audience tiers: `junior`, `middle`, `senior`, `staff` (frontmatter `level` describes
  the deepest tier a chapter reaches; it still starts from first principles).
- Explain **what**, **why**, **how it works**, **when to use**, **when not to**,
  **alternatives**, and **what changed** in the pinned version.

## Chapter structure (mandatory sections, adapt depth not order)

1. Why it matters / mental model
2. How it works (deep)
3. Modern usage and best practices (Java 25 / Spring Boot 4.2)
4. What changed, deprecated, or removed
5. Alternatives and trade-offs
6. Decision guide (when to use which)
7. Production checklist
8. Pitfalls
9. Verified example (link to `code/`)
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

- "Java 25 LTS", "Spring Boot 4.2", "Spring Framework 7.1".
- Use current official names; note renames/deprecations explicitly.
- Do not use "latest" as a substitute for a pinned version; state the version.

## Length and depth

- Each chapter should be deep enough to be a standalone reference (typically 1,500–4,000
  words), but completeness beats padding. Split when a chapter exceeds ~5,000 words.
