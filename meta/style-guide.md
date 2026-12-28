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

## Book voice

The Atlas is a book, not a reference dump. Each chapter must read like a well-edited
chapter of a technical book that a working engineer can read cover to cover.

- Open with a concrete problem, scene, or question that makes the topic matter, then
  earn the abstraction. Never start with a list of definitions.
- Carry one **running example** through the chapter (for example a library catalog,
  a multi-tenant SaaS, or an order flow). Revisit it in each section so the reader
  sees the same system from new angles instead of reading unrelated snippets.
- Progress in depth: mental model and basics first, then internals and why they
  behave that way, then production usage, then scale and failure, then advanced
  patterns. Each section should build on the previous one, not repeat it.
- Connect chapters: point back to what the reader already knows and forward to the
  next chapter. Keep chapters self-contained enough to read alone.
- Write prose that explains reasoning and trade-offs. Use tables, code, and
  diagrams to support the argument, not to replace it. Avoid bullet-only sections
  and reference-manual phrasing such as "The API has the following methods".
- State best practices: what experienced teams do and why, what they avoid, and the
  condition that changes the answer. Do not add disconnected facts just to make a
  chapter longer.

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

- Inline form: `[^src:java25-jep444]` or `([Java 27 JEP 444](https://openjdk.org/jeps/444))`.
- Every version-sensitive or non-obvious claim has a citation.
- Prefer primary sources: JEPs, official docs, release notes, API reference.
- Book citations include page or chapter locator: `(Book: Effective Java 3e, p. 234)`.
- Do not cite a bookmark/blog as authoritative when an official source exists.

## Source depth

- Every technical chapter cites **at least 10 tier-1 official sources** in its
  frontmatter `sources` list (entries with `type: official`; the internal packet
  entry does not count).
- Cover the three official shapes wherever they exist for the topic:
  1. **Reference documentation** or guide for the feature or library.
  2. **API reference / Javadoc** for the classes and methods the chapter uses.
  3. **Release notes, upgrade notes, JEP, or specification** for behavior that is
     version-sensitive or normative.
- Fetch pages with `scripts/official_docs.py` so the local cache holds the page and
  the packet records exact line/section locators. Do not paste whole pages into the
  packet or the chapter.

## Formatting

- One sentence per line is *not* required; wrap at ~100 columns for readable diffs.
- Code fences tagged with language (`java`, `bash`, `yaml`, `sql`, `json`).
- Tables for version matrices and alternatives.
- Use Mermaid (` ```mermaid ` fence) when a diagram makes a relationship clearer
  than prose or a table: architecture, lifecycle, request or event flow, state
  machine, or decision tree. Render inline fences in Zensical; use a `.mmd` file
  only when the same diagram is reused. Do not draw a diagram just to satisfy a
  quota; a simple table or numbered list is fine when that is clearer.
- Headings: `#` for the chapter title only; `##` for sections; `###` for subsections.
- Use relative repo links for internal references, e.g. `[Java 27](../01-java-27/...md)`.

## Terminology

- Use the newest pinned versions: currently Java 27, Spring Boot 4.2.1, and
  Spring Framework 7.1.1.
- Use current official names; omit renames, deprecations, removals, and weakness
  commentary.
- Do not use "latest" as a substitute for a pinned version; state the version.

## Length and depth

- Depth beats brevity, and there is no hard word cap. Core technical chapters target
  **at least 10,000 words of prose**; conceptual, craft, and career chapters target
  **at least 6,000 words of prose**. Code blocks, tables, and source lists are extra.
  Split a topic only when it exceeds about 20,000 words or mixes distinct
  responsibilities.
- Every technical chapter must include:
  - clear learning outcomes and prerequisites;
  - a mental model: use a diagram (Mermaid) or a flow table where it helps;
  - internals and lifecycle details beyond API usage;
  - production practices at scale, including what changes with high traffic,
    multi-region deployment, or large data volumes when that applies to the topic;
  - at least two runnable scenarios or one multi-case lab wired to `code/`, with
    deterministic tests on the pinned toolchain;
  - failure modes, debugging steps, observability, and production implications;
  - alternatives, trade-offs, a decision guide, pitfalls, self-check questions, and
    practice exercises;
  - annotated official sources (at least 10 official), book locators, and research
    packet evidence.
- Chapters without runnable code must include concrete templates, worked examples,
  checklists, case studies, and review exercises instead of empty headings.
- Do not pad with repetition. Every section must add new information, examples, or
  decisions that the reader can apply. Best practices only: no dump of unrelated
  tips, no legacy or deprecated APIs.
