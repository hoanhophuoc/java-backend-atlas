---
id: packet.00.source-tiers-and-verification
chapter: 00.source-tiers-and-verification
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring_boot: "4.2.1", gradle: "9.9.4" }
status: complete
---

# Research Packet: Source Tiers and the Verification Workflow

## Official and internal excerpts (accessed 2026-12-23)

- `AGENTS.md` rules 1–5 and 11: source hierarchy, no hallucinated facts, packet first, independent verification, versions from primary sources, bookkeeping.
- `meta/authoring-protocol.md`: packet entry fields (URL, version, access date, locator, short excerpt), code evidence, verification record, freshness lifecycle.
- `meta/frontmatter-schema.md`: status values and `verified_at` requirements.
- `meta/templates/research-packet.md` and `meta/templates/verification.md`: required packet and verification shapes.
- `scripts/verify_kb.py` and `scripts/verify_sources.py`: mechanical gates for chapter structure and registry validity.
- JEP 523 (https://openjdk.org/jeps/523), accessed 2026-12-23: "Make the Garbage-First (G1) garbage collector the default collector in all environments, rather than just server environments."
- `meta/verifications/06-jvm-memory-and-gc.md` and `code/java-jvm-memory-and-gc/` (5 tests, including `defaultCollectorIsG1InAllEnvironments`) — worked example of claim → packet → code → verification.


## Open questions

- None blocking. Claims about repository workflow are backed by the local files and
  gates listed above; runtime claims cite official Java/Spring documentation.
