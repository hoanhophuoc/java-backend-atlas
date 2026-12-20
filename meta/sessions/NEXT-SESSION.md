# Resume Prompt — Next Session

Copy this into the next OpenCode session started in
`/home/phuochoan/Centralized Knowledge/java-backend-bible`:

```text
Read AGENTS.md, meta/STATE.md, meta/authoring-protocol.md, and meta/coverage-matrix.md.

Task: Phase 1 — next chapter of the Java Backend Bible:
  01-java-25-lts/07-jvm-performance-profiling.md
  (id 01.jvm-performance-profiling).
(Chapters 01.java-25-overview, 01.language-features, 01.virtual-threads,
01.structured-concurrency-scoped-values, 01.collections-streams-generics,
01.jvm-memory-and-gc and 02.spring-7-1-boot-4-2-overview are verified.) The 93
IP-rate-limited YouTube captions remain optional tier-3 work; future caption retries
accept only en, en-US, or vi and skip Hindi.

Steps:
1. Check versions in sources/registry/versions.yaml from official sources and record
   verified_at. Never state a version from memory.
2. Build sources/excerpts/07-jvm-performance-profiling.md using
   meta/templates/research-packet.md: official Java SE 25 / JDK 25 docs first
   (JFR JEP 518/520, `jcmd`, `jfr` tool, `java.lang.management` thread/class beans,
   Java Flight Recorder and JMX docs), then in-scope books (Java Performance 2e,
   Troubleshooting Java 2e, Optimizing Cloud Native Java 2e) with page locators.
3. Draft the chapter from meta/templates/chapter.md; set status research -> draft; cite
   every version-sensitive claim with source id. Keep final-API only unless a preview
   API is essential and explicitly flagged.
4. Add a runnable Java 25 code example under code/ (Gradle wrapper 9.9.4, Java 25,
   JUnit 6.1.3). Prefer small deterministic examples (JFR event metadata, `jcmd`-free
   MXBean facts, `ThreadMXBean` counters) over load-dependent timing assertions.
5. Independent verification against the packet; fix findings; only then set
   status: verified and verified_at. Write meta/verifications/07-jvm-performance-profiling.md.
6. Update meta/coverage-matrix.md, meta/STATE.md, session log,
   meta/sessions/NEXT-SESSION.md; run scripts/verify_kb.py, scripts/verify_sources.py,
   unittest discover, zensical build, and the code Gradle build.
7. Commit with Conventional Commits on the current branch.

Do not touch /home/phuochoan/BOOKS or the bookmark files. Do not upload books anywhere
without explicit owner approval. Reply to the owner in Vietnamese.

## Optional side tasks (only if time allows)
- Retry the 93 IP-rate-limited YouTube captions later or via a caption API; accept only
  en, en-US, or vi and skip Hindi.
- Refresh bookmark link health for the 2,094-anchor export
  (check_links.py + diagnose_links.py + audit_bookmarks.py).
```
