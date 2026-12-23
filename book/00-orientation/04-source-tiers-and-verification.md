---
id: 00.source-tiers-and-verification
title: Source Tiers and the Verification Workflow
part: 00-orientation
chapter: 4
level: junior
status: outline
verified_at: null
versions: {}
sources: []
prerequisites: []
related: []
tags:
- meta
- research
---

# Source Tiers and the Verification Workflow

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** AI-generated or blog-derived answers drift with versions; a traceable evidence pipeline keeps a living book trustworthy.
- **Mental model:** question → primary sources → research packet → draft → runnable code → independent verification → verified chapter → re-verification when versions/sources change.
- **Learning outcomes:** rank sources; write a packet with verbatim quotes and locators; verify a claim; mark stale content.
- **Prerequisites / artifact:** read `AGENTS.md` and `meta/authoring-protocol.md`; produce a mini research packet and verification note.

## 2. How it works (deep dive)

- Source tiers: official docs/API/JEPs/release notes > curated books > bookmarks/blogs/videos; conflict resolution in favor of official docs.
- Verbatim excerpts: official URL, version line, accessed date, page/section locator; books use PDF page locators and short quotes.
- Citation forms: inline official link, source-id table, book citation with PDF pages; no placeholder URLs.
- Runnable evidence: code modules must build with pinned toolchain; tests assert behavior; chapter snippets mirror files.
- Independent verification: fresh-context reviewer checks claims against packet/live sources; verification record captures findings and verdict.
- Freshness: `verified_at`, 180-day check, stale lifecycle, re-verification workflow, and changelog entry.
- Version registry: where versions come from and why they are never taken from memory.

## 3. Modern usage (general engineering)

- **Version-pinned setup:** use `sources/registry/versions.yaml`, `sources/registry/official-sources.yaml`, and a chapter packet/template as the working artifacts.
- **Guided labs:** turn a doubtful claim into a packet entry; verify a page with a fresh-context agent; run `verify_kb.py` and `verify_sources.py` and fix errors.
- **Best practices:** quote narrowly; record access dates; separate facts from open questions; log corrections in changelog.
- **Artifact (planned):** checklist for source verification and a sample verification record — not written.

## 4. Latest capabilities in the pinned version (current APIs only)

- Current schema fields, lifecycle rules, registry formats, and verification gates.
- Fresh primary sources for Java 27, Spring Boot 4.2.1, and the pinned ecosystem.

## 5. Alternatives and trade-offs

- **Full verification vs lightweight notes:** full pipeline costs time but supports a long-lived reference; lightweight notes suit personal scratchpads.
- **Live fetch vs cached extracts:** live checks catch URL/version drift; cached extracts help offline work but can age.
- **More sources vs focused sources:** breadth reveals conflicts; focus keeps chapters readable; select the minimum authoritative set.
- **When not to claim verified:** if a source is missing, unavailable, or only a blog supports it, leave the claim pending or omit it.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Version-sensitive API behavior | Official reference/Javadoc/release notes | Blog or memory |
| Design principle or explanation | Curated book with page locator + official docs where available | Treating a book as live version truth |
| Conflicting sources | Higher tier wins; document conflict in packet | Blending both without note |
| Source URL changed | Fix registry + packet + chapter, re-verify | Leaving broken citations |

## 7. Production checklist

- [ ] Every version-sensitive claim has an inline citation and packet excerpt.
- [ ] No placeholder URLs or unverifiable page numbers.
- [ ] Code module builds with pinned toolchain; chapter snippets match files.
- [ ] Independent verification record exists before `status: verified`.
- [ ] Stale/expired pages re-verified before the freshness limit.

## 8. Pitfalls

1. **Writing from memory first** — creates plausible but unsupported claims; collect packet first.
2. **Quoting the wrong version page** — in-development docs or old edition pages can mislead; record the exact version URL and caveats.
3. **Fake precision** — invented page numbers or placeholder links destroy trust; locate the actual page.
4. **Verifier without context** — a verifier that cannot see the packet/code can miss mismatches; provide exact claims and local evidence.
5. **Never updating stale chapters** — version drift turns correct content into traps; re-verify on schedule.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** a sample research packet, verification record, and a failing claim that becomes verified after source correction.
- **Evidence required at verification:** live URL checks, packet quotes, verification record, and passing KB gates.

## 10. Self-check

1. Which source tier wins when an official page conflicts with a book?
2. What must a research packet entry contain for an official page and for a book?
3. What checks does an independent verifier perform?
4. When does a verified chapter become stale, and what happens next?

## 11. Sources

- **Target official sources:** repository templates and scripts (`meta/templates/research-packet.md`, `meta/templates/verification.md`, `scripts/verify_kb.py`, `scripts/verify_sources.py`) plus external official source examples.
- **Volume books:** no dedicated book; cite official documentation and governance files.
- **Packet plan:** create `sources/excerpts/00-source-tiers-and-verification.md` with any external excerpts and local file locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.
