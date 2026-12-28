# Source Evaluation Checklist

Use primary sources first: official docs, specifications, release notes, security advisories, and
books with a clear edition. Treat blogs, videos, and summaries as leads to verify.

## Evaluation questions

1. **Who published it?** Prefer the project, standards body, or vendor that owns the technology.
2. **Is it primary?** A release note or specification beats a third-party summary.
3. **Which version does it cover?** Pin the version: Java 27, Spring Boot 4.2.1, PostgreSQL 19,
   Kafka 4.4, for example.
4. **When was it updated?** For fast-moving APIs, older than 12 months needs a freshness check.
5. **What is the evidence?** Look for commands, tests, error messages, or reproducible examples.
6. **What is the bias?** Vendor docs may omit cost or operational caveats; read trade-offs and
   independent analysis.
7. **Does it still match current capabilities?** Prefer current APIs; do not learn from legacy,
   deprecated, or removed guidance.
8. **Can I verify it locally?** Build a small check or test before repeating the claim.

## Decision rules

| Situation | Decision | Action |
|---|---|---|
| Current primary official doc, spec, release note, or advisory with pinned version | ACCEPT | Use in notes and link the exact section |
| Primary doc without a pinned version for a version-sensitive API claim | VERIFY | Find the versioned URL or release note |
| Book or course | ACCEPT with locator | Record edition and chapter; check current APIs |
| Blog, video, or social summary | VERIFY | Trace claims to a primary source before acting |
| Secondary source older than 12 months | REJECT until replaced | Find current docs or release notes |
| Any source dated in the future relative to review date | REJECT | Correct the date or discard |

## Pinned sources for this quarter

- OpenJDK JDK 27 project page: <https://openjdk.org/projects/jdk/27/>
- Spring Boot releases: <https://github.com/spring-projects/spring-boot/releases>
- PostgreSQL 19 documentation: <https://www.postgresql.org/docs/19/index.html>
- Apache Kafka 4.4.0 release announcement: <https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement>
- GitHub Advisory Database: <https://github.com/advisories>

## Note-taking template

```text
Claim:
Source (title, URL, version):
Accessed:
Verbatim excerpt or exact observation:
How I verified it (lab command, test, or second primary source):
Does it change a decision? Which one?
```

The executable policy is `SourceQualityPolicy.evaluate(...)` in
[`SourceQualityPolicy.java`](../src/main/java/atlas/career/learning/SourceQualityPolicy.java).
