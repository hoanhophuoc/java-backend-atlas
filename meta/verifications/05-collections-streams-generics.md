---
chapter: 01.collections-streams-generics
verifier: Buffy (fresh-context review against packet and Java SE 25 API)
date: 2026-12-19
result: pass
---

# Verification: Collections, Generics, and Streams in Practice

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Sequenced collections (JEP 431) are final since Java 21; respond to shape, ownership, and encounter-order questions | JEP 431, Java SE 25 `SequencedCollection` | yes | |
| 2 | `SequencedCollection` contract: well-defined encounter order, operations at both ends, reversible; `get*`/`remove*` throw `NoSuchElementException` on empty; `add*`/`remove*` optional | Java SE 25 `SequencedCollection`, JEP 431 | yes | Matches live Javadoc |
| 3 | `reversed()` is a view; JEP 431 says modifications to the original are visible, Javadoc says "might or might not be visible" depending on implementation | JEP 431, Java SE 25 `SequencedCollection` | yes | Chapter states both, verified in code for `ArrayList` |
| 4 | `LinkedHashSet.addFirst`/`addLast` reposition an existing element; `SortedSet`/`SortedMap` explicit-positioning operations throw `UnsupportedOperationException`; `putFirst`/`putLast` reposition in `LinkedHashMap` and return the old value | JEP 431, Java SE 25 `SequencedSet`/`SequencedMap` | yes | Covered by tests |
| 5 | `firstEntry()`/`lastEntry()` return unmodifiable snapshots whose `setValue` throws `UnsupportedOperationException` | Java SE 25 `SequencedMap` | yes | Re-checked on live Javadoc |
| 6 | `SequencedCollection` has no `equals`/`hashCode` because `List` and `Set` conflict | Java SE 25 `SequencedCollection`, JEP 431 | yes | |
| 7 | Factories (`List.of`, `Set.of`, `Map.of`) reject nulls (`NullPointerException`) and duplicates (`IllegalArgumentException`); mutators throw `UnsupportedOperationException`; `copyOf` is an isolated snapshot; unmodifiable views read through; views protect only their own structure, not mutable elements | Java SE 25 `List`/`Set`/`Map`/`Collections`; Core Java Vol I 14e §9.5.1–§9.5.2 | yes | Covered by tests |
| 8 | Parameterized types are invariant; PECS (`? extends` producer, `? super` consumer); bounded `Comparable<? super T>`; type erasure maps `G<T>` to `|G|`; raw types are legacy-only; unchecked warnings per JLS §5.1.9 | JLS §4.6, §4.8, §4.10.2, §5.1.9; Effective Java 3e Items 26–31; Core Java Vol I 14e §8.2.1, §8.4.1–§8.4.2 | yes | Erasure asserted by test |
| 9 | Streams are lazy, single-use, and side-effect latitude is contractual; `Stream.toList()` is unmodifiable and preserves encounter order; `mapMulti` emits zero or more elements | Java SE 25 `Stream` | yes | Covered by tests |
| 10 | Stream Gatherers (JEP 485) are final since Java 24 (previewed by JEP 461/473); four functions (initializer, integrator, combiner, finisher); `Gatherer.of` parallelizable, `ofSequential` sequential; `andThen` composes | JEP 485, Java SE 25 `Gatherer` | yes | |
| 11 | Built-in gatherers: `windowFixed`/`windowSliding` reject size < 1 at factory call and emit no window on empty stream (sliding emits one window when stream is shorter than size); `fold` emits exactly one element; `scan` emits per input element; `mapConcurrent` uses virtual threads, preserves order, rejects `maxConcurrency < 1` and null mapper | Java SE 25 `Gatherers` | yes | Re-checked on live Javadoc; empty-input behavior covered by tests |
| 12 | Collectors: `toMap` duplicate keys throw `IllegalStateException` without a merge function; `groupingBy`/`teeing`/`toUnmodifiable*`/concurrent variants; result type/mutability unspecified for `Collectors.toList`/`toMap`/`groupingBy` | Java SE 25 `Collector`/`Collectors`; Core Java Vol II 14e §1.9 | yes | |
| 13 | Parallel streams: common pool by default, stateless/non-interfering behavior required, encounter order preserved by ordered terminals, blocking work can starve the pool | Core Java Vol II 14e §1.13, pp. 80–85; Java SE 25 `Stream` | yes | |
| 14 | All APIs in the chapter are final on Java 27; no preview flags used | JEP 431/485, build file | yes | Module compiles with `--release 25` and no preview flags |

## Version-specific checks

- [x] Pinned version `java=25` matches `sources/registry/versions.yaml` (row verified 2026-12-18)
- [x] No deprecated/removed API claimed; all "since" values (9, 10, 12, 16, 21, 24) verified against Java SE 25 API and JEP pages
- [x] New features described (JEP 431, JEP 485) match the official JEP text

## Code checks

- [x] Snippets correspond to files in `code/java-collections-streams/` (`CollectionPatterns`, `GenericPatterns`, `StreamPatterns`, `GathererPatterns`)
- [x] Build/test output captured: `(cd code/java-collections-streams && ./gradlew build)` -> BUILD SUCCESSFUL, 34 tests pass (10 + 5 + 8 + 11, 0 failures/errors/skipped) on Temurin 25.0.5.1 / Gradle 9.9.4

## Findings

1. [blocking, fixed] §2.2 had a broken parenthesis in the citation "(Core Java Vol I 14e, §9.5.1 (§9.5.2, pp. 712–714):"; corrected to "§9.5.1–§9.5.2, pp. 708–714".
2. [minor, fixed] §3 snippet used an undefined variable `map`; added the `orderedMap` declaration.
3. [minor, fixed] §2.6 listed `partitioningBy` as a concurrent collector variant; narrowed to `toConcurrentMap` and `groupingByConcurrent`.
4. [minor, fixed] §7 checklist said "`max`-style collectors throw"; corrected to `minBy`/`maxBy` returning `Optional.empty()`.

## Verdict

pass — the chapter's claims match the research packet and the live Java SE 25 API/Javadoc; all 34 tests pass with no preview flags. Chapter marked `verified` with `verified_at: 2026-12-19`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only Java 27 coverage, pinned stack Java 27 / Spring Boot 4.2.1.
- **Sources checked (2026-12-23):** JEP 431 sequenced collections, JEP 485 stream gatherers, final collections/stream/generics APIs on Java SE 27. Independent web verifier
  confirmed the Java 27/JEP facts and the Spring Boot 4.2.1 baseline; verifier wording
  fixes were applied (JEP 533 `onComplete` is a default hook; custom joiners must
  implement `result()` and `timeout()`).
- **Code:** module build and tests pass on Temurin 27.0.1.1 with Gradle 9.9.4.
- **Result:** pass; chapter updated in place for re-verification.
