---
id: 01.collections-streams-generics
title: Collections, Generics, and Streams in Practice
part: 01-java-25-lts
chapter: 5
level: middle
status: verified
verified_at: "2026-12-19"
versions:
  java: "25"
sources:
  - id: openjdk-jep431
    type: official
    locator: "Summary, Motivation, Description, Alternatives"
    url: "https://openjdk.org/jeps/431"
  - id: openjdk-jep485
    type: official
    locator: "Summary, History, Description"
    url: "https://openjdk.org/jeps/485"
  - id: java25-api
    type: official
    locator: "SequencedCollection, SequencedSet, SequencedMap, Collections, List, Set, Map, Stream, Gatherer, Gatherers, Collector, Collectors"
    url: "https://docs.oracle.com/en/java/javase/25/docs/api/"
  - id: jls25
    type: official
    locator: "§4.6 Type Erasure, §4.8 Raw Types, §4.10.2 Subtyping among Class and Interface Types, §5.1.9 Unchecked Conversion"
    url: "https://docs.oracle.com/javase/specs/jls/se25/html/index.html"
  - id: core-java-vol1-14e
    type: book
    locator: "§8.2.1 (pp. 563–564), §8.4.1–§8.4.2 (pp. 576–580), §9.5.1–§9.5.2 (pp. 708–714), §9.5.5 (pp. 718–719)"
  - id: core-java-vol2-14e
    type: book
    locator: "§1.8–§1.10 (pp. 43–65), §1.11–§1.11.2 (pp. 66–73), §1.13 (pp. 80–85)"
  - id: effective-java-3e
    type: book
    locator: "Items 26–31 (pp. 117–145), Item 32 (pp. 146–150)"
prerequisites:
  - 01.language-features
related:
  - 01.java-25-overview
tags:
  - collections
  - generics
  - streams
  - java25
---

# Collections, Generics, and Streams in Practice

> **TL;DR** — Four questions decide most collection code: what shape does the data have,
> who owns it and can it change, is there an encounter order, and when does computation
> run. Sequenced Collections ([JEP 431](https://openjdk.org/jeps/431), final in Java 21)
> make encounter order a first-class contract across `List`, `Deque`, `LinkedHashSet`,
> `SortedSet`, `LinkedHashMap`, and `SortedMap`. Stream Gatherers
> ([JEP 485](https://openjdk.org/jeps/485), final in Java 24) add custom intermediate
> operations next to the built-in `map`/`filter`/`flatMap` and the terminal `collect`.
> Everything in this chapter is final on Java 25 — no `--enable-preview` anywhere.

## 1. Why it matters / mental model

Collections code goes wrong in four recurring ways, and each one maps to a question the
API should answer before you write the loop:

- **Shape.** Is the data a list (indexed, duplicates allowed), a set (uniqueness), a map
  (key/value), or a queue/deque (ends only)? The interface you choose determines which
  operations are even expressible.
- **Ownership and mutability.** Are you holding a live view of someone else's collection,
  an unmodifiable copy, or your own mutable snapshot? Views read through to the source
  and reflect later changes; copies are frozen at creation; mutable snapshots are yours
  to change (Java SE 25 `List`, `Collections`; Core Java Vol I 14e, §9.5.2, pp. 712–714).
- **Encounter order.** Does iteration have a defined order, and in which direction? Before
  Java 21 there was no common supertype for "ordered collection" — `List` and `Deque` were
  ordered, `Set` was not, but subtypes like `SortedSet` and `LinkedHashSet` were
  ([JEP 431](https://openjdk.org/jeps/431), Motivation). Sequenced Collections close that
  gap.
- **When computation runs.** A stream pipeline is lazy: intermediate operations only build
  a recipe, source elements are consumed only when a terminal operation runs, and only as
  many as needed (Java SE 25 `Stream`). A stream is a single-use computation, not a
  collection.

**Version gate.** Every API in this chapter is final on Java 25:

| API | JEP / since | Java 25 status | Preview flag? |
|---|---|---|---|
| `SequencedCollection`, `SequencedSet`, `SequencedMap` | JEP 431 (Java 21) | Final | No |
| `Stream.gather`, `Gatherer`, `Gatherers` | JEP 485 (Java 24; preview in 22–23) | Final | No |
| `Stream.toList()`, `Stream.mapMulti` | Java 16 | Final | No |
| `List.of`/`Set.of`/`Map.of` | Java 9 | Final | No |
| `List.copyOf`/`Set.copyOf`/`Map.copyOf`, `Collectors.toUnmodifiable*` | Java 10 | Final | No |
| `Collectors.teeing` | Java 12 | Final | No |

## 2. How it works (deep dive)

### 2.1 Sequenced Collections: encounter order as a contract

`SequencedCollection<E>` is "a collection that has a well-defined encounter order, that
supports operations at both ends, and that is reversible" (Java SE 25
`SequencedCollection`). The retrofitted hierarchy:

- `List` and `Deque` now have `SequencedCollection` as immediate superinterface.
- `SortedSet` now has `SequencedSet` as immediate superinterface; `LinkedHashSet`
  additionally implements `SequencedSet`.
- `LinkedHashMap` additionally implements `SequencedMap`; `SortedMap` now has
  `SequencedMap` as immediate superinterface ([JEP 431](https://openjdk.org/jeps/431),
  Description).

The uniform end operations are `getFirst()`/`getLast()`, `addFirst()`/`addLast()`,
`removeFirst()`/`removeLast()`; for maps, `putFirst`/`putLast`, `firstEntry`/`lastEntry`,
`pollFirstEntry`/`pollLastEntry` (Java SE 25 `SequencedCollection`/`SequencedMap`).
`get*`/`remove*` throw `NoSuchElementException` on an empty collection, and the
`add*`/`remove*` mutators are optional operations because unmodifiable collections must
exist in the hierarchy (JEP 431, Description; Java SE 25 `SequencedCollection`).

Three semantics matter in practice:

- **`reversed()` is a live view.** "The new `reversed()` method provides a reverse-ordered
  view of the original collection. Any modifications to the original collection are
  visible in the view. If permitted, modifications to the view write through to the
  original collection." ([JEP 431](https://openjdk.org/jeps/431), Description). The
  interface contract hedges slightly — changes to the underlying collection "might or
  might not be visible" depending on implementation (Java SE 25 `SequencedCollection`) —
  but the standard implementations (`ArrayList`, `LinkedHashSet`, `LinkedHashMap`) are
  live and write through (Core Java Vol I 14e, §9.5.5, pp. 718–719). With `SequencedMap`,
  the reversed view shows keys in reverse order.
- **`addFirst`/`addLast` reposition existing elements in sets.** For `SequencedSet`
  implementations such as `LinkedHashSet`: "If the element is already present in the set
  then it is moved to the appropriate position." ([JEP 431](https://openjdk.org/jeps/431),
  Description). `SequencedMap.putFirst`/`putLast` similarly reposition an existing entry
  in `LinkedHashMap` and return the old value.
- **Sorted collections reject explicit positioning.** `SortedSet`/`SortedMap` position
  elements by comparison, so `addFirst`/`addLast`/`putFirst`/`putLast` throw
  `UnsupportedOperationException` (JEP 431, Description; Java SE 25 `SequencedSet`,
  `SequencedMap`). `firstEntry()`/`lastEntry()` return unmodifiable snapshots; their
  `setValue` throws `UnsupportedOperationException` (Java SE 25 `SequencedMap`).

There is no `equals`/`hashCode` on `SequencedCollection` itself, because `List` and `Set`
impose conflicting contracts (Java SE 25 `SequencedCollection`, API note). JEP 431
explains why `List` or `Deque` could not simply be repurposed as the general type:
indexed access would force O(n) on structures that do not naturally support it, and
`Deque` drags in queue/stack operations (JEP 431, Alternatives).

### 2.2 Factories, copies, and views: who owns the data?

Four mechanisms, four different ownership stories (Core Java Vol I 14e, §9.5.1–§9.5.2,
pp. 708–714):

| Mechanism | Example | Reflects later source changes? | Mutable? |
|---|---|---|---|
| Factory | `List.of("a", "b")`, `Set.of`, `Map.of` | n/a (created fresh) | No — mutators throw `UnsupportedOperationException` |
| Copy | `List.copyOf(source)` | No — isolated snapshot | No |
| Unmodifiable view | `Collections.unmodifiableList(source)` | Yes — reads through | No — mutators throw |
| Mutable snapshot | `new ArrayList<>(source)` | No | Yes |

Guarantees worth knowing:

- `List.of`/`Set.of`/`Map.of`/`Map.ofEntries` disallow null elements, keys, and values
  (`NullPointerException`); duplicate set elements or map keys are rejected at creation
  (`IllegalArgumentException`). Set/map iteration order is unspecified and deliberately
  variable (Java SE 25 `List`, `Set`, `Map`; Core Java Vol I 14e, §9.5.1, pp. 708–711).
- `copyOf` rejects nulls the same way, and "if the given Collection is subsequently
  modified, the returned List will not reflect such modifications" (Java SE 25 `List`).
  Implementation note: if the argument is already an unmodifiable list of the right type,
  `copyOf` generally returns it directly.
- Unmodifiable views read through: "Query operations on the returned collection 'read
  through' to the specified collection" (Java SE 25 `Collections`). A wrapper keeps the
  interface it was created for — an unmodifiable view of a `SequencedCollection` stays
  sequenced (`Collections.unmodifiableSequencedCollection` etc., since 21).
- **An unmodifiable view protects only its own structure, not its elements.** You can
  still mutate the source collection through its original reference, and you can still
  mutate mutable elements inside the view (Core Java Vol I 14e, §9.5.2, pp. 712–714).
  The verified example demonstrates this with a nested `ArrayList`.

### 2.3 Generics: compile-time safety, erased at runtime

Generics move type errors from runtime casts to compile-time errors: "A compiler error is
much better than a class cast exception at runtime" (Core Java Vol I 14e, §8.1.1,
pp. 547–549). Three rules carry most everyday code:

- **Parameterized types are invariant.** `List<String>` is not a subtype of
  `List<Object>` (JLS §4.10.2). A `List<String>` cannot be passed where `List<Object>` is
  expected, because someone could `add` an `Integer` through the supertype reference
  (Effective Java 3e, Item 28, pp. 126–129; JLS §4.10.2).
- **Wildcards restore flexibility with PECS.** Producer `extends`, consumer `super`:
  `List<? extends T>` can be read as `T` but not written; `List<? super T>` can be
  written with `T` but values read back only as `Object` (Effective Java 3e, Item 31,
  pp. 139–145; Core Java Vol I 14e, §8.4.1–§8.4.2, pp. 576–580). The canonical shapes:

  ```java
  public static <T> void copyInto(List<? super T> destination, List<? extends T> source) {
      for (T element : source) {
          destination.add(element);
      }
  }

  public static <T extends Comparable<? super T>> T max(List<? extends T> values) {
      // ...
  }
  ```

  The bounded parameter `T extends Comparable<? super T>` is the standard comparability
  idiom: it accepts types comparable to `T` or any supertype of `T` (Java SE 25
  `java.lang.Comparable`; Effective Java 3e, Item 31).
- **Type erasure removes the parameters at runtime.** "We write |T| for the erasure of
  type T. The erasure of a parameterized type G<T1,...,Tn> is |G|." (JLS §4.6). The
  erasure of a type variable is the erasure of its leftmost bound, or `Object` if
  unbounded (Core Java Vol I 14e, §8.2.1, pp. 563–564). Consequence: `List<String>` and
  `List<Integer>` are the same class at runtime — the verified example asserts this.

Raw types are a legacy concession only: "The use of raw types is allowed only as a
concession to compatibility of legacy code... strongly discouraged" (JLS §4.8). A raw
type erases all checking — a `Date` can be inserted into a raw `ArrayList` reference and
fields blow up later with `ClassCastException` (Effective Java 3e, Item 26, pp. 117–120).
Unchecked-conversion warnings (JLS §5.1.9) must be eliminated where possible; where a
conversion is proven safe, suppress with `@SuppressWarnings("unchecked")` in the
narrowest scope and document why (Effective Java 3e, Item 27, pp. 123–125).

### 2.4 Stream pipelines: lazy, single-use, order-aware

A stream is a pipeline recipe, not a collection: "Streams are lazy; computation on the
source data is only performed when the terminal operation is initiated, and source
elements are consumed only as needed." (Java SE 25 `Stream`). Three consequences:

- **Short-circuiting is real.** `limit(2)` stops pulling the source after two elements;
  a `map` lambda after `limit` never sees the rest. The verified example asserts the
  exact visited list `[1, 2]`.
- **Side-effect latitude is contractual.** "A stream implementation is permitted
  significant latitude in optimizing the computation... free to elide operations (or
  entire stages)... if it can prove that it would not affect the result." Side effects
  of behavioral parameters "may not always be executed and should not be relied upon"
  (Java SE 25 `Stream`). For the most part, behavioral parameters must be
  non-interfering and stateless.
- **A stream is operated on only once.** Reusing a consumed stream may throw
  `IllegalStateException` ("stream has already been operated upon or closed") — the
  verified example asserts exactly this (Java SE 25 `Stream`).

Two modern operations:

- **`Stream.toList()`** (since 16) "accumulates the elements of this stream into a List...
  The returned List is unmodifiable" and preserves encounter order where one exists. It
  makes no guarantees on implementation type or serializability (Java SE 25 `Stream`).
- **`mapMulti`** (since 16) replaces each element with zero or more elements via a
  consumer the mapper may call any number of times — preferable to `flatMap` when the
  expansion is small, possibly empty, or imperative (Java SE 25 `Stream`). The verified
  example maps `[3, 0, -4]` to `[3, -3, 0]`.

### 2.5 Gatherers: custom intermediate operations

`Stream::gather(Gatherer)` "is to intermediate operations what `Stream::collect(Collector)`
is to terminal operations" ([JEP 485](https://openjdk.org/jeps/485), Description).
Previewed as JEP 461 (JDK 22) and JEP 473 (JDK 23), finalized without change in JDK 24
(JEP 485, History).

A gatherer is defined by four functions (JEP 485, Description; Java SE 25 `Gatherer`):

1. **initializer** — creates private per-partition state.
2. **integrator** — consumes one element, may inspect/update state, may push zero or more
   elements downstream; returning `false` ends processing entirely.
3. **combiner** — merges two states; required for parallel evaluation of the gatherer
   itself. Without one, the stream library can still parallelize upstream/downstream
   stages, analogous to a short-circuitable `parallel().forEachOrdered()`.
4. **finisher** — runs at end of input and may push final elements downstream.

`Gatherer.of(...)` returns a parallelizable gatherer; `ofSequential(...)` returns a
sequential one (Java SE 25 `Gatherer`). Gatherers compose with `andThen`, semantically
equivalent to consecutive `gather` calls (JEP 485, Description). State must stay inside
the initializer's object: implementations "must not capture, retain, or expose to other
threads any state or values passed to their methods, other than the state object"
(Java SE 25 `Gatherer`).

The built-in `Gatherers` (Java SE 25 `Gatherers`; Core Java Vol II 14e, §1.11.1,
pp. 67–68):

| Gatherer | Shape | Empty-stream behavior (verified) |
|---|---|---|
| `windowFixed(n)` | many-to-many; last window may be smaller | no windows |
| `windowSliding(n)` | many-to-many, overlapping; stream shorter than n yields one window | no windows |
| `fold(initial, folder)` | many-to-one, ordered; no combiner possible | **one** element: the initial value |
| `scan(initial, scanner)` | one-to-one prefix accumulation | no elements |
| `mapConcurrent(n, mapper)` | one-to-one, up to *n* concurrent invocations on virtual threads; order preserved | no elements |

Argument validation is eager where sensible: `windowFixed`/`windowSliding` throw
`IllegalArgumentException` for `windowSize < 1`, and `mapConcurrent` throws
`IllegalArgumentException` for `maxConcurrency < 1` and `NullPointerException` for a null
mapper — at factory-call time, verified in the example. Windows are unmodifiable lists
with no implementation-type guarantee; very large windows on small streams may allocate
eagerly (Java SE 25 `Gatherers`).

### 2.6 Collectors: terminal reductions

A `Collector` is "a mutable reduction operation that accumulates input elements into a
mutable result container, optionally transforming the accumulated result into a final
representation" (Java SE 25 `Collector`). It is specified by supplier, accumulator,
combiner, and finisher, and for correct parallel collection these must satisfy identity
and associativity constraints. Non-concurrent collectors achieve thread confinement:
containers produced by the supplier/accumulator/combiner are "serially thread-confined,"
which is what makes parallel collection safe without extra synchronization (Java SE 25
`Collector`).

Representative collectors (Java SE 25 `Collectors`; Core Java Vol II 14e, §1.9,
pp. 45–63):

- **`toMap(keyMapper, valueMapper)`** — duplicate keys throw `IllegalStateException`; the
  merge-function overload decides collisions. The map type, mutability, and
  thread-safety of the result are unspecified — do not assume `HashMap`.
- **`groupingBy(classifier)`** and `groupingBy(classifier, downstream)` — groups elements
  into lists, or into whatever the downstream collector produces (`counting()`,
  `mapping(...)`, `joining(...)`, nested `groupingBy`).
- **`teeing(downstream1, downstream2, merger)`** — feeds every element to both
  downstreams and merges the two results (e.g., min and max in one pass).
- **Unmodifiable variants** — `toUnmodifiableList`/`toUnmodifiableSet`/
  `toUnmodifiableMap` reject nulls and yield unmodifiable results. Contrast
  `Collectors.toList()`, whose result type and mutability are explicitly unspecified;
  use `Stream.toList()` or `toCollection(...)` when you need a guarantee (Java SE 25
  `Collectors`).
- **Concurrent variants** — `toConcurrentMap` and `groupingByConcurrent` accumulate into
  shared concurrent containers, suitable when encounter order is not required.
  `groupingByConcurrent` values are not in stream order; use order-independent
  downstreams such as `counting()` (Core Java Vol II 14e, §1.13, p. 82).

### 2.7 Parallel streams: a narrow tool, often misused

Parallel mode comes from `Collection.parallelStream()`, `Stream.parallel()`, or a custom
`ForkJoinPool` submission; intermediate operations execute in parallel when the stream is
in parallel mode at terminal execution, on `ForkJoinPool.commonPool()` by default (Core
Java Vol II 14e, §1.13, pp. 80–85). The rules:

- Behavioral parameters must be stateless and non-interfering; mutable shared state
  (counters, appended-to lists) races. Use reductions (`collect`, `reduce`) instead — the
  book's shared-array `forEach` counter is the canonical bad example (Core Java Vol II
  14e, §1.13, p. 80).
- Encounter order is preserved for ordered sources through stateful intermediate
  operations and terminal operations like `toList()` — the verified example asserts
  order over 200 parallel elements. `forEach` on a parallel stream traverses in arbitrary
  order; `forEachOrdered` processes in stream order (Core Java Vol II 14e, §1.8, p. 43).
- Gatherers without a combiner still parallelize upstream/downstream work; with a
  combiner, evaluation is analogous to `parallel().reduce()` (JEP 485, Description).
  `mapConcurrent` is the targeted exception: it bounds concurrency explicitly on virtual
  threads and preserves order (Java SE 25 `Gatherers`).
- "Don't turn all your streams into parallel streams in the hope of speeding up
  operations" (Core Java Vol II 14e, §1.13, p. 82): splitting overhead only pays off for
  very large, effectively splittable sources with computationally intensive,
  non-blocking work. Blocking I/O or coordination inside a parallel stream can starve
  the common pool. `unordered()` can help `distinct`/`limit` skip order maintenance.

## 3. Modern usage (Java 25 LTS)

All snippets below come from the verified module `code/java-collections-streams/`; every
API is final on Java 25, so the build uses no preview flags.

```java
// CollectionPatterns — sequenced collections, copies, views
LinkedHashSet<String> set = CollectionPatterns.orderedSet("a", "b", "c");
CollectionPatterns.moveToFront(set, "c");          // [c, a, b] (repositions)
List<String> copy = CollectionPatterns.unmodifiableCopy(source);   // List.copyOf
List<String> view = CollectionPatterns.unmodifiableView(source);   // read-through
LinkedHashMap<String, Integer> map = CollectionPatterns.orderedMap("a", "b");
Map<String, Integer> first = map.firstEntry();     // snapshot; setValue throws UOE
```

```java
// GenericPatterns — PECS and bounded type parameters
List<Number> numbers = new ArrayList<>();
GenericPatterns.copyInto(numbers, List.of(1, 2, 3));        // List<? super T> dest
String biggest = GenericPatterns.max(List.of("b", "a", "c")); // T extends Comparable<? super T>
```

```java
// StreamPatterns — lazy pipelines, mapMulti, collectors
List<Integer> first = StreamPatterns.firstSquares(List.of(1, 2, 3, 4), 2); // [1, 4]
List<Integer> expanded = StreamPatterns.expandPositiveAndNegative(List.of(3, 0, -4));
// [3, -3, 0]
Map<Integer, String> joined = StreamPatterns.joinByLength(List.of("bb", "a", "cc"));
// {1=a, 2=bb,cc}
Map<Integer, Long> counts = StreamPatterns.countByLength(List.of("a", "bb", "c"));
// {1=2, 2=1}
```

```java
// GathererPatterns — built-in and custom gatherers (JEP 485, final since Java 24)
List<List<Integer>> windows = GathererPatterns.fixedWindows(List.of(1, 2, 3, 4, 5, 6, 7, 8), 3);
// [[1, 2, 3], [4, 5, 6], [7, 8]]
List<String> folded = GathererPatterns.foldDigits(List.of(1, 2, 3)); // ["123"]
List<String> scanned = GathererPatterns.scanDigits(List.of(1, 2, 3)); // ["1", "12", "123"]
List<Integer> sums = GathererPatterns.windowSums(List.of(1, 2, 3, 4, 5), 2); // [15]
```

## 4. What changed, deprecated, or removed

| Feature | Status | Since | Replacement / notes |
|---|---|---|---|
| `SequencedCollection`/`SequencedSet`/`SequencedMap`, end operations, `reversed()` | Final | Java 21 (JEP 431) | Uniform ordered-collection API; sorted collections reject explicit positioning with `UnsupportedOperationException` |
| `Stream.gather`, `Gatherer`, `Gatherers` (`fold`, `scan`, `windowFixed`, `windowSliding`, `mapConcurrent`) | Final | Java 24 (JEP 485); preview in JDK 22 (JEP 461), JDK 23 (JEP 473) | Custom intermediate operations; `andThen` composition |
| `Stream.toList()` | Final | Java 16 | Unmodifiable list terminal; prefer over `Collectors.toList()` when unmodifiability matters |
| `Stream.mapMulti` | Final | Java 16 | Zero-or-more expansion; prefer over `flatMap` for small/imperative expansions |
| `Collectors.teeing` | Final | Java 12 | Two downstreams, one merge |
| `Collectors.toUnmodifiable*` | Final | Java 10 | Unmodifiable collector results; nulls rejected |
| `List.of`/`Set.of`/`Map.of`, `copyOf` | Final | Java 9 / 10 | Unmodifiable factories and snapshots; nulls and duplicates rejected |
| Raw types | Legacy only, discouraged | Generics introduction | Use parameterized types; unchecked conversions warn (JLS §4.8, §5.1.9) |

Nothing in this chapter's API surface is deprecated or removed in Java 25. The notable
drift from older material: `Collectors.toList()` examples in pre-Java-16 books predate
`Stream.toList()`; Core Java Vol II 14e (§1.9.1, pp. 48–49) already documents both.

## 5. Alternatives and trade-offs

- **Copy vs. view vs. mutable snapshot.** `List.copyOf` freezes a snapshot but shares
  element references; `Collections.unmodifiableList` tracks the source (good for a
  decorator, bad if the source keeps changing under you); `new ArrayList<>(source)` is
  fully yours. Pick by who owns later changes, not by habit (Core Java Vol I 14e,
  §9.5.1–§9.5.2, pp. 708–714).
- **`flatMap` vs. `mapMulti`.** `flatMap` needs a new stream per element; `mapMulti` emits
  imperatively and skips intermediate streams. `mapMulti` is preferable when each element
  expands to a small (possibly zero) number of outputs or generation is imperative (Java
  SE 25 `Stream`).
- **Collector vs. Gatherer.** A `Collector` is a terminal reduction ending in one result;
  a `Gatherer` is an intermediate stage feeding further stages. If you need windowing,
  de-duplication of adjacent elements, or bounded-concurrency mapping mid-pipeline, that
  is gatherer territory; if you need "the final map/list/count", it is a collector
  (JEP 485, Description).
- **`Stream.toList()` vs. `Collectors.toList()`.** The former guarantees an unmodifiable
  list; the latter leaves type and mutability unspecified. When you need a specific
  mutable result, use `Collectors.toCollection(supplier)` (Java SE 25 `Stream`,
  `Collectors`).
- **Sequential vs. parallel.** Parallel pays only for large splittable sources and
  CPU-bound work; keep blocking or tiny pipelines sequential, and prefer
  `mapConcurrent` with an explicit bound over `parallelStream()` when the work is
  latency-bound per element (Core Java Vol II 14e, §1.13, pp. 80–85).

## 6. Decision guide

- Need "first/last/reverse" operations on an ordered collection? Program to
  `SequencedCollection`/`SequencedSet`/`SequencedMap`; expect
  `UnsupportedOperationException` from sorted implementations on `addFirst`/`putLast`.
- Returning internal state to callers? Expose `List.copyOf(...)` (snapshot) or an
  unmodifiable view (live) — never the mutable field. Remember neither freezes mutable
  elements.
- Building an API that reads or writes `T`? Apply PECS: `? extends T` for producers,
  `? super T` for consumers; bound comparability with `Comparable<? super T>`.
- Expanding each element into 0..n outputs? `mapMulti`.
- Need a custom intermediate stage (windows, adjacent dedup, bounded concurrency)?
  `gather` with a built-in or custom `Gatherer`; keep state in the initializer object.
- Collapsing the stream into one result? `collect` with a `Collector`; choose
  `toMap`+merge for key collisions, `groupingBy`+downstream for grouped aggregates,
  `teeing` for two aggregates in one pass, `toUnmodifiable*`/`toConcurrentMap` when the
  result contract needs them.
- Tempted by `parallel()`? Only for large, splittable, CPU-bound data with stateless
  behavior — otherwise measure sequential first.

## 7. Production checklist

- [ ] Collection type matches the data shape (list/set/map/deque) and order requirement;
      sequenced types used where encounter order is part of the contract.
- [ ] Ownership decided explicitly: factory, copy, view, or mutable snapshot — and the
      choice documented at API boundaries.
- [ ] No raw types; unchecked warnings eliminated or narrowly suppressed with a reason.
- [ ] Wildcard APIs follow PECS (`extends` produces, `super` consumes).
- [ ] Stream pipelines are lazy-safe: no reliance on side-effect execution, no
      single-use stream reused, behavioral parameters stateless and non-interfering.
- [ ] Terminal operation matches the contract: `Stream.toList()` for unmodifiable lists,
      `toCollection`/`toUnmodifiable*` where a collector result type must be guaranteed;
      `toMap` collisions handled with a merge function.
- [ ] Gatherer state lives only in the initializer object; parallel gatherers provide a
      combiner or are declared sequential.
- [ ] Parallel streams used only where source size and CPU-bound work justify them;
      no blocking I/O inside parallel pipelines.
- [ ] Empty-input behavior checked (`fold` emits its initial value; `minBy`/`maxBy`
      collectors return `Optional.empty()`).

## 8. Pitfalls

- **Freezing the container does not freeze the contents.** An unmodifiable list of
  `ArrayList`s still lets you mutate the inner lists (verified). Defensive-copy elements
  you do not own.
- **Assuming collector result types.** `Collectors.toList()`/`toMap()`/`groupingBy()`
  do not promise `ArrayList`/`HashMap` or mutability (Java SE 25 `Collectors`). Test
  against the `List`/`Map` contract, not a concrete class.
- **Reusing a stream.** A second terminal operation throws `IllegalStateException`.
  Store intermediate results, not streams.
- **Side effects as control flow.** The runtime may elide stages; `forEach` on a parallel
  stream visits in arbitrary order. Accumulate with collectors/reductions, and use
  `forEachOrdered` only when order truly matters and cost is acceptable (Core Java Vol II
  14e, §1.8, p. 43).
- **`toMap` duplicate keys.** Without a merge function this is an `IllegalStateException`
  at runtime, not compile time. Decide the collision policy up front (verified).
- **`addFirst` on sorted collections.** `TreeSet.addFirst`/`TreeMap.putLast` throw
  `UnsupportedOperationException`; use explicit-position operations only on
  insertion-ordered implementations (verified).
- **Reversed views are live.** Changes to the source appear in the view and view writes
  go through where permitted — do not cache a reversed view expecting a snapshot
  (verified for `ArrayList`).
- **`fold` on empty input emits the initial value.** Unlike `scan`/`windowFixed`, a fold
  over an empty stream produces exactly one element (verified: `size=1`). Test
  empty-input branches explicitly.
- **Gatherer state leakage.** Retaining integrator arguments or exposing state across
  threads breaks parallel correctness; state belongs in the initializer's object
  (Java SE 25 `Gatherer`).
- **Parallel everywhere.** Common-pool starvation from blocking calls, plus splitting
  overhead, makes parallel streams slower than sequential for most service workloads
  (Core Java Vol II 14e, §1.13, p. 82).

## 9. Verified example

Path: `code/java-collections-streams/` — Gradle wrapper 9.9.4, Java 25 toolchain, JUnit
6.1.3, no preview flags, compiler args `-Xlint:unchecked -Werror`.

```bash
(cd code/java-collections-streams && ./gradlew build)
```

Observation: BUILD SUCCESSFUL on Temurin 25.0.5.1 — 34 tests pass, 0 failures/errors
(`CollectionPatternsTest` 10, `GenericPatternsTest` 5, `GathererPatternsTest` 8,
`StreamPatternsTest` 11). The tests assert: `LinkedHashSet` repositioning via
`addFirst`/`addLast`; `TreeSet`/`TreeMap` explicit-positioning rejection;
`ArrayList.reversed()` live-view write-through; `LinkedHashMap.putFirst`/`putLast`
repositioning with old-value returns; `firstEntry()` snapshot semantics; factory/copy/view
null, duplicate, and mutation rules; unmodifiable views not freezing mutable elements;
PECS copy-into and bounded `Comparable<? super T>`; shared erased runtime class; stream
laziness, short-circuiting, and single-use rejection; `toList()` unmodifiability;
`mapMulti` expansion; `toMap` duplicate handling and merge functions; `groupingBy`
downstreams; `teeing` min/max; a custom `Collector.of` joiner sequentially and in
parallel; `toUnmodifiableList` null/mutation rejection; parallel encounter-order
preservation; concurrent-map collectors; `windowFixed`/`windowSliding` shapes including
short and empty inputs; `fold` emitting its initial value on empty input; `scan` prefix
behavior; `mapConcurrent` ordering and argument validation; a custom sequential gatherer
and a finisher-based gatherer; `andThen` composition equivalence; encounter-ordered
parallel windows.

## 10. Self-check

1. What four questions decide most collection code, and which one did Sequenced
   Collections (JEP 431) make contractual?
2. Why do `TreeSet.addFirst` and `TreeMap.putLast` throw `UnsupportedOperationException`,
   while `LinkedHashSet.addFirst` repositions an existing element?
3. Compare factory, copy, unmodifiable view, and mutable snapshot: which reflect later
   source changes, and which reject nulls/duplicates?
4. What does an unmodifiable view fail to protect, and how does the verified example show
   it?
5. State PECS and the `Comparable<? super T>` bound. What does type erasure do to
   `List<String>` at runtime?
6. Why are raw types legacy-only, and what warning does an unchecked conversion raise?
7. What do laziness, side-effect latitude, and single-use imply for pipeline design?
8. When should you choose `mapMulti` over `flatMap`, and `Stream.toList()` over
   `Collectors.toList()`?
9. Name the four gatherer functions. What differs between `of` and `ofSequential`, and
   what does `andThen` guarantee?
10. What does `fold` emit on an empty stream, and how does that differ from `scan` and
    `windowFixed`?
11. How do `toMap` collisions, `groupingBy` downstreams, and `teeing` work? Which
    collector results leave type/mutability unspecified?
12. When is a parallel stream worth its overhead, and why is shared mutable state in a
    pipeline forbidden?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 431 Sequenced Collections](https://openjdk.org/jeps/431) | official | Summary, Motivation, Description, Alternatives | 2026-12-19 |
| 2 | [JEP 485 Stream Gatherers](https://openjdk.org/jeps/485) | official | Summary, History, Description | 2026-12-19 |
| 3 | [Java SE 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/) | official | `SequencedCollection`, `SequencedSet`, `SequencedMap`, `Collections`, `List`, `Set`, `Map`, `Stream`, `Gatherer`, `Gatherers`, `Collector`, `Collectors` | 2026-12-19 |
| 4 | [Java Language Specification, Java SE 25 Edition](https://docs.oracle.com/javase/specs/jls/se25/html/index.html) | official | §4.6 Type Erasure, §4.8 Raw Types, §4.10.2 Subtyping, §5.1.9 Unchecked Conversion | 2026-12-19 |
| 5 | Core Java, Volume I, 14th Edition (Horstmann, published 2025, (c)2026) | book | §8.2.1 (pp. 563–564), §8.4.1–§8.4.2 (pp. 576–580), §9.5.1–§9.5.2 (pp. 708–714), §9.5.5 (pp. 718–719) | 2026-12-19 |
| 6 | Core Java, Volume II, 14th Edition (Horstmann, 2025, (c)2026) | book | §1.8–§1.10 (pp. 43–65), §1.11–§1.11.2 (pp. 66–73), §1.13 (pp. 80–85) | 2026-12-19 |
| 7 | Effective Java, 3rd Edition (Bloch, 2018) | book | Items 26–31 (pp. 117–145), Item 32 (pp. 146–150) | 2026-12-19 |
| 8 | Research packet `sources/excerpts/05-collections-streams-generics.md` | internal | full excerpts and verified observations | 2026-12-19 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-19: research packet, verified Java 25 code example (34 tests), and draft
  authored; build passes.
- 2026-12-19: independent review against the packet and Java SE 25 API; fixed broken
  citation, undefined snippet variable, concurrent-collector wording, and empty-input
  checklist wording. Status set to `verified`.
