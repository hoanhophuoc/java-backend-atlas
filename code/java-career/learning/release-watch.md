# Release Watch

A low-noise watch uses at most five primary feeds, each with an explicit cadence and last-checked
date. Check the feed, read release notes and advisories, and only then decide whether a learning
goal or lab needs an update. The executable schedule is `ReleaseWatch` in
[`ReleaseWatch.java`](../src/main/java/bible/career/learning/ReleaseWatch.java).

Last checked for all feeds: 2026-12-26.

| Feed | URL | Cadence | Why it matters |
|---|---|---|---|
| OpenJDK JDK 27 | <https://openjdk.org/projects/jdk/27/> | Biweekly | Confirms JDK 27 release status and JEP set |
| Spring Boot releases | <https://github.com/spring-projects/spring-boot/releases> | Weekly | Patch releases and upgrade notes such as 4.2.1 |
| PostgreSQL 19 documentation and release notes | <https://www.postgresql.org/docs/19/release-19.html> | Monthly | Query planner, indexing, and replication changes |
| Apache Kafka 4.4.0 release announcement | <https://kafka.apache.org/blog/2026/10/22/apache-kafka-4.4.0-release-announcement> | Monthly | Delivery semantics, share groups, and DLQ behavior |
| GitHub Advisory Database | <https://github.com/advisories> | Weekly | Security advisories and patched versions |

## Check routine (20 minutes)

1. Open each due feed and scan titles for security fixes, breaking changes, and new capabilities.
2. Read the full release note section for anything that affects Java 27, Spring Boot 4.2.1,
   PostgreSQL 19, or Kafka 4.4.
3. For a security advisory, check whether the affected package is in the lab or dependency tree and
   identify the patched version before opening a ticket.
4. Record one actionable note in the weekly retro; ignore items that do not affect your goals.
5. Update the last-checked date and the next due date.

## Triage rules

- **Critical or high advisory affecting a used package:** verify exposure, patch or mitigate, and
  add a regression test.
- **Patch release with fixes relevant to your stack:** read release notes, schedule an upgrade, and
  run the lab suite.
- **New feature release:** add to the backlog; do not interrupt the current 90-day plan unless it
  changes the pinned version.
- **Rumors or social summaries:** treat as leads; verify against the primary release note or advisory.

## Avoid

- Following dozens of feeds; the five-feed cap keeps signal high.
- Checking daily out of anxiety; cadence prevents FOMO scrolling.
- Upgrading production from an announcement alone; verify with release notes and tests.
- Ignoring security advisories because the feature release looks more interesting.
