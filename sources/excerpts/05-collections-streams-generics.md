---
id: packet.05-collections-streams-generics
chapter: 01.collections-streams-generics
created: 2026-12-19
versions: { java: "25" }
status: complete
---

# Research Packet: Collections, Generics, and Streams in Practice

## Questions to answer

1. What mental model separates collection shape, ownership/mutability, order, and lazy
   stream computation?
2. How do sequenced collections (JEP 431, final in Java 21) define encounter order,
   reverse views, end operations, and optional mutations across `List`, `Deque`,
   `LinkedHashSet`, `SortedSet`, `LinkedHashMap`, and `SortedMap`?
3. What is the difference between unmodifiable factories (`of`), copies (`copyOf`),
   unmodifiable views/wrappers, and mutable copies, and what guarantees do they make?
4. How do generics catch type errors at compile time, what does type erasure remove, why
   are raw types legacy-only, and how does PECS govern wildcard APIs?
5. How do stream pipelines stay lazy, single-use, and side-effect-sensitive; what do
   `Stream.toList()` and `mapMulti()` guarantee?
6. What do Stream Gatherers (JEP 485, final in Java 24) add, how do the four gatherer
   functions work sequentially and in parallel, and how do the built-in gatherers behave?
7. How do collectors work (`Collector` contract, `toMap` duplicates/merging,
   `groupingBy` downstreams, `teeing`, unmodifiable/concurrent variants, custom
   `Collector.of`)?
8. When are parallel streams worth it, what rules apply to state/order/blocking, and
   what changes or book drift must the chapter flag?
9. What decision guide, production checklist, pitfalls, and verified code example follow?

## Official sources (tier 1)

### openjdk-jep431: JEP 431 Sequenced Collections
- URL: https://openjdk.org/jeps/431
- Status: Closed / Delivered, Release 21 (final API); updated 2023/10/23
- Accessed: 2026-12-19
- Locator: Summary
- Verbatim excerpt:
  > "Introduce new interfaces to represent collections with a defined encounter order.
  > Each such collection has a well-defined first element, second element, and so forth,
  > up to the last element. It also provides uniform APIs for accessing its first and
  > last elements, and for processing its elements in reverse order."

- Locator: Motivation
- Verbatim excerpt:
  > "Wrapping a LinkedHashSet with Collections::unmodifiableSet yields a Set,
  > discarding the information about encounter order."
  >
  > "List and Deque both define an encounter order but their common supertype is
  > Collection, which does not. Similarly, Set does not define an encounter order, and
  > subtypes such as HashSet do not define one, but subtypes such as SortedSet and
  > LinkedHashSet do."

- Locator: Description (SequencedCollection, reverse views, optional operations)
- Verbatim excerpt:
  > "The new reversed() method provides a reverse-ordered view of the original
  > collection. Any modifications to the original collection are visible in the view.
  > If permitted, modifications to the view write through to the original collection."
  >
  > "The add*(E) and remove*() methods are optional, primarily to support the case of
  > unmodifiable collections. The get*() and remove*() methods throw
  > NoSuchElementException if the collection is empty."
  >
  > "There are no definitions of equals() and hashCode() in SequencedCollection because
  > its sub-interfaces have conflicting definitions."

- Locator: Description (SequencedSet, SequencedMap, retrofitting, wrappers)
- Verbatim excerpt:
  > "Collections such as SortedSet, which position elements by relative comparison,
  > cannot support explicit-positioning operations such as the addFirst(E) and
  > addLast(E) methods declared in the SequencedCollection superinterface. Thus, these
  > methods can throw UnsupportedOperationException."
  >
  > "The addFirst(E) and addLast(E) methods of SequencedSet have special-case semantics
  > for collections such as LinkedHashSet: If the element is already present in the set
  > then it is moved to the appropriate position."
  >
  > "The new put*(K, V) methods have special-case semantics ... For maps such as
  > LinkedHashMap, they have the additional effect of repositioning the entry if it is
  > already present in the map. For maps such as SortedMap, these methods throw
  > UnsupportedOperationException."
  >
  > "List now has SequencedCollection as its immediate superinterface, Deque now has
  > SequencedCollection as its immediate superinterface, LinkedHashSet additionally
  > implements SequencedSet, SortedSet now has SequencedSet as its immediate
  > superinterface, LinkedHashMap additionally implements SequencedMap, and SortedMap
  > now has SequencedMap as its immediate superinterface."
  >
  > "We also add new methods to the Collections utility class to create unmodifiable
  > wrappers for the three new types: Collections.unmodifiableSequencedCollection,
  > Collections.unmodifiableSequencedSet, Collections.unmodifiableSequencedMap."

- Locator: Alternatives (why not repurpose List or Deque)
- Verbatim excerpt:
  > "An alternative to adding new types would be to repurpose the List interface as a
  > general sequenced collection type. Indeed List is sequenced, but it also supports
  > element access by integer index. Many sequenced data structures do not naturally
  > support indexing and would thus be required to support it iteratively. This would
  > result in indexed access having O(n) performance instead of the expected O(1)."
  >
  > "Deque seems promising as a general sequence type, since it already supports the
  > right set of operations. However, it is cluttered with other operations, including a
  > family of null-returning operations ... stack operations (push and pop), and
  > operations inherited from Queue."

### openjdk-jep485: JEP 485 Stream Gatherers
- URL: https://openjdk.org/jeps/485
- Status: Closed / Delivered, Release 24 (final API); updated 2026/01/27
- Accessed: 2026-12-19
- Locator: Summary
- Verbatim excerpt:
  > "Enhance the Stream API to support custom intermediate operations. This will allow
  > stream pipelines to transform data in ways that are not easily achievable with the
  > existing built-in intermediate operations."

- Locator: History
- Verbatim excerpt:
  > "Stream Gatherers were proposed as a preview feature by JEP 461 in JDK 22 and
  > re-previewed by JEP 473 in JDK 23. We here propose to finalize the API in JDK 24,
  > without change."

- Locator: Description (gather, four functions, parallel evaluation, composition)
- Verbatim excerpt:
  > "Stream::gather(Gatherer) is a new intermediate stream operation that processes the
  > elements of a stream by applying a user-defined entity called a gatherer. With the
  > gather operation we can build efficient, parallel-ready streams that implement
  > almost any intermediate operation. Stream::gather(Gatherer) is to intermediate
  > operations what Stream::collect(Collector) is to terminal operations."
  >
  > "A gatherer is defined by four functions that work together: ... The optional
  > initializer function provides an object that maintains private state while
  > processing stream elements. ... The integrator function integrates a new element
  > from the input stream, possibly inspecting the private state object and possibly
  > emitting elements to the output stream. It can also terminate processing before
  > reaching the end of the input stream. ... The optional combiner function can be used
  > to evaluate the gatherer in parallel when the input stream is marked as parallel.
  > ... The optional finisher function is invoked when there are no more input elements
  > to consume."
  >
  > "When a combiner is not provided, the stream library can still extract parallelism
  > by executing upstream and downstream operations in parallel, analogous to a
  > short-circuitable parallel().forEachOrdered() operation. When a combiner is
  > provided, parallel evaluation is analogous to a short-circuitable
  > parallel().reduce() operation."
  >
  > "Every existing intermediate operation declared in the Stream interface can be
  > implemented by invoking gather with a gatherer that implements that operation."
  >
  > "Gatherers support composition via the andThen(Gatherer) method ... Semantically,
  > source.gather(a).gather(b).gather(c).collect(...) is equivalent to
  > source.gather(a.andThen(b).andThen(c)).collect(...)."

- Locator: Built-in gatherers and Gatherers vs. collectors
- Verbatim excerpt:
  > "fold is a stateful many-to-one gatherer which constructs an aggregate
  > incrementally and emits that aggregate when no more input elements exist."
  >
  > "mapConcurrent is a stateful one-to-one gatherer which invokes a supplied function
  > for each input element concurrently, up to a supplied limit."
  >
  > "scan is a stateful one-to-one gatherer which applies a supplied function to the
  > current state and the current element to produce the next element, which it passes
  > downstream."
  >
  > "windowFixed is a stateful many-to-many gatherer which groups input elements into
  > lists of a supplied size, emitting the windows downstream when they are full."
  >
  > "windowSliding is a stateful many-to-many gatherer which groups input elements into
  > lists of a supplied size. After the first window, each subsequent window is created
  > from a copy of its predecessor by dropping the first element and appending the next
  > element from the input stream."
  >
  > "Gatherer uses an Integrator instead of a BiConsumer for per-element processing
  > because it needs an extra input parameter for the Downstream object, and because it
  > needs to return a boolean to indicate whether processing should continue.
  > Gatherer uses a BiConsumer for its finisher instead of a Function because it needs
  > an extra input parameter for its Downstream object, and because it cannot return a
  > result and thus is void."

### java25-api: Java SE 25 & JDK 25 API documentation
- URL: https://docs.oracle.com/en/java/javase/25/docs/api/
- Accessed: 2026-12-19
- Locator: `java.util.SequencedCollection` (Since 21)
- Verbatim excerpt:
  > "A collection that has a well-defined encounter order, that supports operations at
  > both ends, and that is reversible."
  >
  > `reversed()`: "The encounter order of elements in the returned view is the inverse
  > of the encounter order of elements in this collection. The reverse ordering affects
  > all order-sensitive operations, including those on the view collections of the
  > returned view. If the collection implementation permits modifications to this
  > view, the modifications "write through" to the underlying collection. Changes to
  > the underlying collection might or might not be visible in this reversed view,
  > depending upon the implementation."
  >
  > API note: "This interface does not impose any requirements on the equals and
  > hashCode methods, because requirements imposed by sub-interfaces List and
  > SequencedSet (which inherits requirements from Set) would be in conflict."
  >
  > Default `addFirst`/`addLast` implementations "always throw
  > UnsupportedOperationException". Default `getFirst`/`getLast`/`removeFirst`/
  > `removeLast` delegate through iterators and propagate `NoSuchElementException`.

- Locator: `java.util.SequencedSet` and `java.util.SequencedMap` (Since 21)
- Verbatim excerpt:
  > `SequencedSet`: `SequencedSet<E> reversed()` covariant override; "This interface
  > has the same requirements on the equals and hashCode methods as Set."
  >
  > `SequencedMap`: "The bulk operations on this map, including the forEach and the
  > replaceAll methods, operate on this map's mappings in encounter order. The view
  > collections provided by the keySet, values, entrySet, sequencedKeySet,
  > sequencedValues, and sequencedEntrySet methods all reflect the encounter order of
  > this map."
  >
  > "The methods firstEntry(), lastEntry(), pollFirstEntry(), and pollLastEntry()
  > return Map.Entry instances that represent snapshots of mappings as of the time of
  > the call. They do not support mutation of the underlying map via the optional
  > setValue method."
  >
  > `firstEntry` implementation: "If the iterator has an element, it returns an
  > unmodifiable copy of that element. Otherwise, it returns null." `pollFirstEntry`
  > removes via the iterator and returns an unmodifiable copy; `pollLastEntry` does the
  > same from the reversed view.
  >
  > `sequencedKeySet`, `sequencedValues`, and `sequencedEntrySet` return live views
  > whose add/addAll/addFirst/addLast methods throw UnsupportedOperationException and
  > whose get/remove/reversed methods delegate to the corresponding end operations.
  > "This interface has the same requirements on the equals and hashCode methods as
  > Map."

- Locator: `java.util.Collections` (unmodifiable wrappers)
- Verbatim excerpt:
  > `unmodifiableCollection`: "Query operations on the returned collection 'read
  > through' to the specified collection, and attempts to modify the returned
  > collection, whether direct or via its iterator, result in an
  > UnsupportedOperationException."
  >
  > "This method may return its argument if the argument is already unmodifiable."
  >
  > Wrappers exist for `Collection`, `List`, `Set`, `SortedSet`, `NavigableSet`, `Map`,
  > `SortedMap`, `NavigableMap`, plus `unmodifiableSequencedCollection`,
  > `unmodifiableSequencedSet`, and `unmodifiableSequencedMap` since 21.

- Locator: `java.util.List` (Unmodifiable Lists)
- Verbatim excerpt:
  > "The List.of and List.copyOf static factory methods provide a convenient way to
  > create unmodifiable lists. ... They are unmodifiable. Elements cannot be added,
  > removed, or replaced. Calling any mutator method on the List will always cause
  > UnsupportedOperationException to be thrown. ... They disallow null elements. Attempts
  > to create them with null elements result in NullPointerException. ... They are
  > serializable if all elements are serializable. ... The order of elements in the
  > list is the same as the order of the provided arguments, or of the elements in the
  > provided array. ... The lists and their subList views implement the RandomAccess
  > interface. They are value-based."
  >
  > `copyOf`: "Returns an unmodifiable List containing the elements of the given
  > Collection, in its iteration order. The given Collection must not be null, and it
  > must not contain any null elements. If the given Collection is subsequently
  > modified, the returned List will not reflect such modifications." Implementation
  > note: "If the given Collection is an unmodifiable List, calling copyOf will
  > generally not create a copy."

- Locator: `java.util.Set` and `java.util.Map` (of/copyOf)
- Verbatim excerpt:
  > `Set.of`/`copyOf`: unmodifiable sets; null elements throw NullPointerException;
  > duplicate elements rejected at creation with IllegalArgumentException; serializable
  > if all elements are serializable; "The iteration order of set elements is
  > unspecified and is subject to change"; value-based.
  >
  > `Map.of`/`ofEntries`/`copyOf`: unmodifiable maps; null keys or values throw
  > NullPointerException; duplicate keys rejected at creation with
  > IllegalArgumentException; serializable if all keys and values are serializable;
  > iteration order unspecified; value-based.

- Locator: `java.util.stream.Stream` (laziness, reuse, side effects, mapMulti, gather,
  toList)
- Verbatim excerpt:
  > "Streams are lazy; computation on the source data is only performed when the
  > terminal operation is initiated, and source elements are consumed only as needed."
  >
  > "A stream implementation is permitted significant latitude in optimizing the
  > computation of the result. For example, a stream implementation is free to elide
  > operations (or entire stages) from a stream pipeline -- and therefore elide
  > invocation of behavioral parameters -- if it can prove that it would not affect
  > the result of the computation. This means that side-effects of behavioral
  > parameters may not always be executed and should not be relied upon, unless
  > otherwise specified"
  >
  > "A stream should be operated on (invoking an intermediate or terminal stream
  > operation) only once. ... A stream implementation may throw IllegalStateException
  > if it detects that the stream is being reused." Streams implement `AutoCloseable`;
  > operating after close throws `IllegalStateException`; mostly only I/O-backed
  > streams require closing.
  >
  > "For the most part, behavioral parameters must be non-interfering and stateless."
  >
  > `mapMulti`: "Returns a stream consisting of the results of replacing each element of
  > this stream with multiple elements, specifically zero or more elements." The mapper
  > calls a consumer zero or more times; the consumer outside mapper scope has
  > undefined results. API note: preferable to `flatMap` when replacing with a small
  > (possibly zero) number of elements or when imperative generation is easier;
  > additional type information may be needed via lambda parameter types or explicit
  > type argument.
  >
  > `gather`: since 24, "a stateful intermediate operation that is an extension point";
  > parallel execution instantiates, populates, and merges intermediate results to
  > isolate mutable state; implementations may fuse consecutive gathers with
  > `andThen`. `gatherer` must be non-null.
  >
  > `toList`: since 16, "Accumulates the elements of this stream into a List. The
  > elements in the list will be in this stream's encounter order, if one exists. The
  > returned List is unmodifiable; calls to any mutator method will always cause
  > UnsupportedOperationException to be thrown. There are no guarantees on the
  > implementation type or serializability of the returned List. The returned instance
  > may be value-based." Callers should avoid identity-sensitive operations.

- Locator: `java.util.stream.Gatherer` (Since 24)
- Verbatim excerpt:
  > "A Gatherer is specified by four functions that work together: initializer() ...
  > integrator() ... combiner() ... finisher(). Each invocation of initializer(),
  > integrator(), combiner(), and finisher() must return a semantically identical
  > result."
  >
  > "Implementations of Gatherer must not capture, retain, or expose to other threads
  > any state or values passed to their methods, other than the state object returned
  > from the initializer."
  >
  > "Gatherers whose combiner is defaultCombiner() may only be evaluated sequentially.
  > All other combiners allow the operation to be parallelized by initializing each
  > partition in separation, invoking the integrator until it returns false, and then
  > joining each partitions state using the combiner, and then invoking the finisher on
  > the joined state."
  >
  > "When the integrator function returns false, it shall be interpreted just as if
  > there were no more elements to pass it."
  >
  > `Gatherer.of(...)` returns a new parallelizable gatherer; `ofSequential(...)`
  > returns a sequential one.

- Locator: `java.util.stream.Gatherers` (Since 24)
- Verbatim excerpt:
  > `windowFixed`: "groups elements into windows -- encounter-ordered groups of
  > elements -- of a fixed size. If the stream is empty then no window will be
  > produced. The last window may contain fewer elements than the supplied window
  > size." Each window is an unmodifiable List (mutators always throw UOE); no
  > guarantees on implementation type or serializability; API note warns windows may be
  > allocated contiguously and eagerly, so large window sizes on small streams may use
  > excessive memory; `IllegalArgumentException` when `windowSize < 1`.
  >
  > `windowSliding`: sliding windows of a supplied size; empty stream produces no
  > window; "If the size of the stream is smaller than the window size then only one
  > window will be produced, containing all elements in the stream." Same unmodifiable
  > List and `IllegalArgumentException` (< 1) requirements.
  >
  > `fold`: "Returns a Gatherer that performs an ordered, reduction-like
  > transformation for scenarios where no combiner-function can be implemented, or for
  > reductions which are intrinsically order-dependent." If no exception is thrown, it
  > produces a single element. Example `Stream.of(1..9).gather(fold(() -> "", (s, n)
  > -> s + n)).findFirst()` yields `Optional["123456789"]`.
  >
  > `scan`: "performs a Prefix Scan -- an incremental accumulation"; example on 1..9
  > yields `["1", "12", ..., "123456789"]`.
  >
  > `mapConcurrent`: "executes a function concurrently with a configured level of max
  > concurrency, using virtual threads. This operation preserves the ordering of the
  > stream." In-progress tasks are cancelled best-effort when downstream stops
  > receiving; if a function completes exceptionally instead of producing a result,
  > the exception is rethrown as `RuntimeException` and remaining tasks are cancelled;
  > `IllegalArgumentException` if `maxConcurrency < 1`, `NullPointerException` if
  > mapper is null.

- Locator: `java.util.stream.Collector` and `java.util.stream.Collectors`
- Verbatim excerpt:
  > `Collector`: "A mutable reduction operation that accumulates input elements into a
  > mutable result container, optionally transforming the accumulated result into a
  > final representation after all input elements have been processed." Specified by
  > supplier, accumulator, combiner, and finisher; for parallel correctness the
  > functions satisfy identity and associativity constraints.
  >
  > "For non-concurrent collectors, any result returned from the result supplier,
  > accumulator, or combiner functions must be serially thread-confined. This enables
  > collection to occur in parallel without the Collector implementing any additional
  > synchronization."
  >
  > "For concurrent collectors, an implementation is free to (but not required to)
  > implement reduction concurrently. A concurrent reduction is one where the
  > accumulator function is called concurrently from multiple threads, using the same
  > concurrently-modifiable result container." "A concurrent reduction should only be
  > applied if the collector has the Collector.Characteristics.UNORDERED
  > characteristics or if the originating data is unordered."
  >
  > `Collectors.toMap(keyMapper, valueMapper)`: duplicate mapped keys (according to
  > `Object.equals`) throw `IllegalStateException`; no guarantees on map type,
  > mutability, serializability, or thread-safety. Returned collector is not
  > concurrent; parallel combiner merges maps, which can be expensive; use
  > `toConcurrentMap` when encounter-order insertion is not required.
  >
  > `Collectors.toMap(keyMapper, valueMapper, mergeFunction)`: duplicate keys are
  > merged using the supplied merge function; 4-arg overload accepts `mapFactory`.
  >
  > `Collectors.toUnmodifiableMap`: accumulates into an unmodifiable Map; duplicate
  > keys merge with supplied merge function; disallows null keys and values
  > (`NullPointerException`).
  >
  > `Collectors.groupingBy(classifier)`: returns
  > `Collector<T, ?, Map<K, List<T>>>` grouping elements by classifier. Overload with
  > downstream collector (`groupingBy(classifier, downstream)`) maps each group through
  > the downstream; returned Map type/mutability unspecified. `groupingByConcurrent`
  > returns a concurrent Collector yielding a `ConcurrentMap`; parallel combiner
  > merges by key.
  >
  > `Collectors.teeing(downstream1, downstream2, merger)`: processes every element
  > with both downstream collectors, then merges their results. It is `UNORDERED` only
  > if both downstreams are `UNORDERED`, and `CONCURRENT` only if both are
  > `CONCURRENT`.
  >
  > `Collectors.toList()`: "There are no guarantees on the type, mutability,
  > serializability, or thread-safety of the List returned; if more control over the
  > returned List is required, use toCollection(Supplier)." `toUnmodifiableList` /
  > `toUnmodifiableSet` disallow nulls and yield unmodifiable results.
  >
  > `Collector.of(supplier, accumulator, combiner, finisher, characteristics...)` and
  > overloads create custom collectors.

### jls25: Java Language Specification, Java SE 25 Edition
- URL: https://docs.oracle.com/javase/specs/jls/se25/html/index.html
- Accessed: 2026-12-19
- Locator: §4.6 Type Erasure
- Verbatim excerpt:
  > "Type erasure is a mapping from types (possibly including parameterized types and
  > type variables) to types (that are never parameterized types or type variables).
  > We write |T| for the erasure of type T. The erasure of a parameterized type
  > (§4.5) G<T1,...,Tn> is |G|. The erasure of a nested type T.C is |T|.C. The erasure
  > of an array type T[] is |T|[]. The erasure of a type variable (§4.4) is the
  > erasure of its leftmost bound. The erasure of every other type is the type
  > itself."

- Locator: §4.8 Raw Types, §4.10.2 Subtyping among Class and Interface Types, §5.1.9
  Unchecked Conversion
- Verbatim excerpt:
  > "The use of raw types is allowed only as a concession to compatibility of legacy
  > code. The use of raw types in code written after the introduction of generics into
  > the Java programming language is strongly discouraged. It is possible that future
  > versions of the Java programming language will disallow the use of raw types."
  >
  > "There is an unchecked conversion from the raw class or interface type (§4.8) G to
  > any parameterized type of the form G<T1,...,Tn>." "Use of an unchecked conversion
  > causes a compile-time unchecked warning unless all type arguments Ti ... are
  > unbounded wildcards (§4.5.1), or the warning is suppressed by
  > @SuppressWarnings."
  >
  > Parameterized types are invariant: "List<String> is not a subtype of List<Object>"
  > follows from the subtyping rules; wildcard parameterized types add
  > producer/consumer flexibility (§4.5.1, §4.10.2).

## Books (tier 2, local full text)

### core-java-vol1-14e
- Core Java, Volume I — Fundamentals, 14th Edition (Cay S. Horstmann, published 2025,
  (c)2026), local book text `sources/booktexts/7566cf2a27f2.md`.
- §8.1.1 "The Advantage of Generic Programming", printed pp. 547-549 (local lines
  23849-23926):
  > "This makes your code easier to read... A compiler error is much better than a
  > class cast exception at runtime. This is the appeal of type parameters: They make
  > your programs easier to read and safer."
- §8.2.1 "Type Erasure", printed pp. 563-564 (local lines 24435-24475):
  > "Whenever you define a generic type, a corresponding raw type is automatically
  > provided. The name of the raw type is simply the name of the generic type, with the
  > type parameters removed. The type variables are erased and replaced by their
  > bounding types (or Object for variables without bounds)."
- §8.4.1 "The Wildcard Concept", printed pp. 576-577 (local lines 24907-24969):
  > `Pair<Manager>` is a subtype of `Pair<? extends Employee>`; through a
  > `Pair<? extends Employee>` reference, `setFirst` is a compile-time error. "No
  > corruption is possible."
- §8.4.2 "Supertype Bounds for Wildcards", printed pp. 578-580 (local lines
  24984-25059):
  > `Pair<? super Executive>` allows calling `setFirst` with an `Executive` but a
  > returned value can only be assigned to `Object`; `minmaxTitle(Executive[],
  > Pair<? super Executive>)` accepts `Pair<Executive>`, `Pair<Manager>`,
  > `Pair<Employee>`, or `Pair<Object>`. "wildcards with supertype bounds let you
  > write to a generic object, while wildcards with subtype bounds let you read from a
  > generic object."
- §9.5.1 "Small Collections", printed pp. 708-711 (local lines 29743-29888):
  > `List.of`, `Set.of`, `Map.of`, `Map.ofEntries`/`Map.entry`; elements, keys, and
  > values may not be null; set elements and map keys may not be duplicated; no
  > guarantee about iteration order of sets/maps (deliberately scrambled per JVM);
  > collections are unmodifiable and mutators throw `UnsupportedOperationException`;
  > mutable copy via `new ArrayList<>(List.of(...))`; `Collections.nCopies`.
- §9.5.2 "Unmodifiable Copies and Views", printed pp. 712-714 (local lines 29889-29980):
  > `copyOf` makes a copy (modifying original does not affect copy; if original is
  > already unmodifiable and correct type, it may return it); nulls throw NPE;
  > `Collections.unmodifiable*` methods add a runtime check and throw
  > `UnsupportedOperationException` on mutation, but reflect later changes to the
  > original; wrappers work by interface, so type-specific methods are not visible; "The
  > unmodifiable view does not make the collection itself immutable. You can still
  > modify the collection through its original reference ... And you can still call
  > mutator methods on the elements of the collection."
- §9.5.5 "Reversed Views", printed pp. 718-719 (local lines 30105-30117):
  > "The reversed methods of the SequencedCollection and SequencedSet interfaces yield
  > views that iterate over the elements in reverse order." With `SequencedMap`,
  > `reversed()` views the map with keys in reverse order.
- §9.5.6 "Checked Views", printed pp. 719-720 (local lines 30122-30137):
  > A raw `ArrayList` reference can smuggle a `Date` into an `ArrayList<String>`
  > because the raw assignment is only a warning; checked views are debugging support
  > for this heap-pollution risk.

### core-java-vol2-14e
- Core Java, Volume II — Advanced Features, 14th Edition (Cay S. Horstmann, 2025,
  (c)2026), local book text `sources/booktexts/9970b5867fc5.md`. Printed page numbers
  below are the book pages from the table of contents (lines 97-109); the `## Page N`
  markers in the local text are PDF pages, whose content falls on printed page N+1.
- §1.8 "Collecting Results", printed pp. 43-44 (local lines 1976-2036; TOC p. 43):
  > `toList` yields a list of stream elements; on parallel streams, `forEach`
  > traverses in arbitrary order while `forEachOrdered` processes in stream order.
- §1.9 "Collectors", printed pp. 45-63 (local lines 2037-2992; TOC p. 45):
  > Collectors gather stream results, including into collections and maps; table of
  > `toMap`/`groupingBy`/`teeing`/concurrent collectors (local lines 2282-2475).
- §1.9.1 "Collecting into Collections", printed pp. 48-49 (local lines 2196-2300):
  > `Stream.toList()` was added in Java 16; before that, `collect(Collectors.toList())`
  > was required. Book table notes `toList()` returns `List<T>` (since 16).
- §1.9.2 "Collecting into Maps", printed pp. 50-53 (local lines 2301-2488).
- §1.9.3 "Grouping and Partitioning", printed pp. 54-55 (local lines 2489-2551).
- §1.9.4 "Downstream Collectors", printed pp. 55-59 (local lines 2552-2805).
- §1.9.5 "Implementing Collectors", printed pp. 60-63 (local lines 2806-2992).
- §1.10 "Reduction Operations", printed pp. 64-65 (local lines 2993-3098).
- §1.11 "Gatherers", printed pp. 66-73 (local lines 3099-3465; TOC p. 66):
  > Java 24 gatherers are covered as a final feature; `Stream.gather` takes a
  > `Gatherer`; built-in gatherers and custom gatherers are demonstrated. §1.11.1
  > "Predefined Gatherers" starts printed p. 67 (local line 3115); §1.11.2
  > "Implementing Gatherers" starts printed p. 69 (local line 3209).
- §1.13 "Parallel Streams", printed pp. 80-85 (local lines 3763-3945; TOC p. 80):
  > parallel streams require parallel mode (e.g. `Collection.parallelStream()` or
  > `Stream.parallel()`); intermediate operations execute in parallel when the stream
  > is in parallel mode at terminal execution; operations must be stateless and safe
  > under arbitrary execution order; mutable shared state causes race conditions (bad
  > shared-array `forEach` counter example on p. 80); use collector reductions such as
  > `groupingBy`/`counting` instead; ordering does not preclude efficient
  > parallelization; `unordered()` can help `distinct`/`limit`; "Don't turn all your
  > streams into parallel streams in the hope of speeding up operations": substantial
  > overhead only pays off for very large data sets, source must split effectively,
  > blocking I/O or network access can starve the pool; parallel streams work best
  > with huge in-memory collections and computationally intensive processing; by
  > default use `ForkJoinPool.commonPool()` unless streams run inside a custom
  > `ForkJoinPool`.
- §1.13 "Parallel Streams" also notes (printed p. 82, local lines 3834-3849):
  > `groupingByConcurrent` uses a shared concurrent map, so map values are not in
  > stream order; order-independent downstream collectors such as `counting()` are
  > suitable.

### effective-java-3e
- Effective Java, 3rd Edition (Joshua Bloch, 2018), local book text
  `sources/booktexts/fb0b6e76f882.md`.
- Item 26 "Don't use raw types", printed pp. 117-120 (local lines 5998-6110):
  > Raw types exist primarily for compatibility with pre-generics code. Example shows
  > a raw `Collection stamps` allowing a `Coin` to be added, then a `ClassCastException`
  > on retrieval; parameterized `Collection<Stamp>` makes insertion a compile-time
  > error. "It pays to discover errors as soon as possible after they are made, ideally
  > at compile time."
- Item 27 "Eliminate unchecked warnings", printed pp. 123-125 (local lines 6266-6378):
  > Eliminate every unchecked warning you can; if a warning cannot be eliminated and
  > the code is proven typesafe, suppress it with
  > `@SuppressWarnings("unchecked")` in the narrowest possible scope, and document why.
- Item 28 "Prefer lists to arrays", printed pp. 126-129 (local lines 6387-6500):
  > Arrays are covariant and reified; generics are invariant and erased. Arrays and
  > generics do not mix well; generic array creation is illegal (examples `new
  > List<E>[]`, `new List<String>[]`, `new E[]`), and mixing can cause runtime
  > `ClassCastException`/`ArrayStoreException`.
- Item 29 "Favor generic types", printed pp. 130-133 (local lines 6582-6700):
  > Generify types such as `Stack` so clients avoid casts; type parameters remove
  > runtime cast failures while keeping existing clients compatible.
- Item 30 "Favor generic methods", printed pp. 135-138 (local lines 6824-6980):
  > Generic methods provide type safety without explicit casts, including utility
  > methods like `union(Set<E>, Set<E>)`; clients do not need to supply type arguments
  > when inference handles them.
- Item 31 "Use bounded wildcards to increase API flexibility", printed pp. 139-145
  (local lines 7010-7318):
  > `pushAll(Iterable<? extends E>)` and `popAll(Collection<? super E>)` examples;
  > producer-extends, consumer-super (PECS); all comparables and comparators are
  > consumers. Wildcards make APIs more flexible.
- Item 32 "Combine generics and varargs judiciously", printed pp. 146-150 (local
  lines 7334-7554):
  > Generic varargs is a leaky abstraction because varargs creates an array; non-
  > reifiable varargs parameter types generate unchecked warnings and can cause heap
  > pollution; ensure type safety and annotate with `@SafeVarargs` when appropriate.
- Item 33 "Consider typesafe heterogeneous containers", printed pp. 151-155 (local
  lines 7567-7680):
  > Parameterize the key rather than the container: `Favorites` uses
  > `Class<T>` type tokens with `Map<Class<?>, Object>` and `type.cast(...)` to store
  > and retrieve values of many types safely. (Chapter 08 overview mentions generics;
  > used only as an optional note.)

## Verified example observations

- Module: `code/java-collections-streams/` (Gradle wrapper 9.9.4 copied from
  `code/java-structured-concurrency/`, Java 27 toolchain, JUnit Jupiter 6.1.3, no
  preview flags; compiler args `-Xlint:unchecked -Werror`).
- Command: `(cd code/java-collections-streams && ./gradlew build)` -> BUILD
  SUCCESSFUL on Temurin 25.0.5.1; 34 tests, 0 failures/errors/skipped
  (`CollectionPatternsTest` 10, `GenericPatternsTest` 5, `GathererPatternsTest` 8,
  `StreamPatternsTest` 11).
- Main classes mirror the chapter: `atlas.java27.collections.CollectionPatterns`,
  `GenericPatterns`, `atlas.java27.streams.StreamPatterns`, `GathererPatterns`.
- Sequenced collections (verified by tests):
  - `LinkedHashSet.addFirst`/`addLast` reposition existing elements: `[a,b,c]` ->
    `addFirst(c)` -> `[c,a,b]`; `addLast(a)` -> `[c,b,a]`.
  - `TreeSet.addFirst` and `TreeMap.putLast` throw `UnsupportedOperationException`.
  - `ArrayList.reversed()` is a live view: adding to the source is visible in the
    view, and `reversed.addFirst("z")` appends to the source end.
  - `LinkedHashMap.putFirst("c", 30)` returns the old value (3) and repositions the
    entry to the front; `putLast("a", 10)` returns 1 and moves `a` to the back.
  - `firstEntry()` returns a snapshot whose `setValue` throws
    `UnsupportedOperationException` and does not change the map.
  - `Collections.unmodifiableSequencedCollection(source).reversed()` returns an
    unmodifiable `SequencedCollection` wrapper, not a `List`; tests compare via
    `List.copyOf(view.reversed())` (an early test failure caught this).
- Unmodifiable factories/copies/views (verified by tests):
  - `List.of`/`Set.of`/`Map.of` reject nulls (`NullPointerException`) and duplicates
    (`IllegalArgumentException`); mutators throw `UnsupportedOperationException`.
  - `List.copyOf(source)` is an isolated snapshot; `Collections.unmodifiableList`
    is a live view that reflects later source changes.
  - `new ArrayList<>(source)` is an independent mutable snapshot.
  - `Set.copyOf`/`Map.copyOf` are snapshots independent of later source changes.
  - An unmodifiable view protects only its own structure: mutating a nested mutable
    `ArrayList` element through the view succeeds.
- Generics (verified by tests):
  - PECS `copyInto(List<? super T>, List<? extends T>)` compiles and works for
    `List<Number>`/`List<Object>` destinations with `List<Integer>`/`List<String>`
    sources.
  - Bounded `T extends Comparable<? super T>` supports `max` for `String` and
    `Integer`; `max` on an empty list throws `IllegalArgumentException`.
  - Erasure: `ArrayList<String>` and `ArrayList<Integer>` values share the same
    runtime class `java.util.ArrayList`.
- Streams (verified by tests):
  - Laziness: `map` side effects do not run before a terminal operation; `limit(2)`
    short-circuits after the first two elements.
  - Single use: a second terminal operation on a consumed stream throws
    `IllegalStateException`.
  - `Stream.toList()` preserves encounter order and is unmodifiable
    (`add`/`set` throw `UnsupportedOperationException`).
  - `mapMulti`: `[3, 0, -4]` -> `[3, -3, 0]` (zero, one, or two outputs per input).
  - `Collectors.toMap` without a merge function throws `IllegalStateException` on
    duplicate keys; with a merge function it joins values (`"bb,cc"`).
  - `groupingBy` default lists and `counting()` downstream verified;
    `Collectors.teeing` with `minBy`/`maxBy` yields `"-2..9"` and throws
    `NoSuchElementException` on empty input through `orElseThrow`.
  - Custom `Collector.of` joiner works sequentially and in parallel (`"a|b|c|d"`).
  - `Collectors.toUnmodifiableList` rejects mutation (`UnsupportedOperationException`)
    and nulls (`NullPointerException`).
  - Parallel ordered stream over 200 elements preserves encounter order;
    `groupingByConcurrent`/`toConcurrentMap` yield `ConcurrentMap` results.
- Gatherers (verified by tests):
  - `windowFixed(3)` on 8 elements emits a smaller last window (`[7, 8]`); on an
    empty stream it emits nothing; `windowSize` 0 throws `IllegalArgumentException`
    at factory call; windows are unmodifiable lists.
  - `windowSliding(2)` on `[1,2,3,4]` overlaps (`[1,2],[2,3],[3,4]`); a stream
    shorter than the window yields one window with all elements; empty -> empty.
  - `fold` emits exactly one aggregate; on an EMPTY stream it still emits one
    element, the initial value (`[""]` for initial `""`), confirmed by size check
    (a printed `[]` in an early probe was misleading). `scan` on an empty stream
    emits nothing.
  - `mapConcurrent` preserves order; `maxConcurrency` 0 throws
    `IllegalArgumentException`; a null mapper throws `NullPointerException`.
  - Custom sequential gatherer via `Gatherer.ofSequential` drops consecutive
    duplicates (`[1,1,2,2,2,1]` -> `[1,2,1]`); a finisher-based joiner emits
    nothing on an empty stream.
  - `Gatherer.andThen` composition equals consecutive `gather` calls
    (`windowSums([1..5], 2)` -> `[15]` via `windowFixed(2).andThen(fold-sum)`).
  - Parallel `windowFixed(2)` on `[1..6]` still yields encounter-ordered windows
    `[[1,2],[3,4],[5,6]]`.
  - Build note: `Gatherers.mapConcurrent` needs the result typed as
    `Gatherer<T, ?, R>` to avoid a wildcard-capture compile error (in-code fix).

## Gaps / open questions / contradictions

- Core Java Vol II 14e and Effective Java 3e predate Java 27; neither is authoritative
  on Java 27 API status. Java 21 sequenced collections and Java 24 gatherers are
  official via JEP 431, JEP 485, and Java SE 25 API. Do not cite book page numbers as
  version verification; use them for concepts and caveats only.
- `Collectors.groupingBy` / `toMap` / `toList` Javadoc explicitly leaves implementation
  type, mutability, serializability, and thread-safety unspecified; do not state that
  they return `HashMap`, `ArrayList`, or mutable results. Use `Stream.toList()` or
  `List.copyOf` when unmodifiable snapshot guarantees are required; use
  `Collectors.toCollection(...)`/`toUnmodifiable*` when specific behavior is required.
- `SequencedCollection.reversed()` Javadoc notes that changes to the underlying
  collection "might or might not be visible" depending on implementation, while JEP 431
  says modifications to the original are visible in the view. In this chapter, state
  the interface contract carefully: reverse views are live views whose supported
  write-through and visibility depend on the implementation; verify concrete
  `ArrayList`/`LinkedHashSet`/`LinkedHashMap` behavior in tests but do not overstate
  the interface guarantee for all implementations.
- `windowFixed`/`windowSliding` emit unmodifiable lists but do not guarantee list
  implementation type or serializability; tests assert unmodifiability, not a class.
- `Gatherer` implementations must not capture, retain, or expose state across method
  calls; state belongs in the object returned by the initializer and must respect the
  isolation/combining rules. Do not assert an exact parallel partition count or
  scheduling order.
- The required Java 27 API is final for this chapter: JEP 431 (Java 21), JEP 485
  (Java 24), `Stream.toList`/`mapMulti` (Java 16/16), `List.of`/`Set.of`/`Map.of` (Java
  9), `copyOf` (Java 10), `Collectors.teeing` (Java 12), `Collectors.toUnmodifiable*`
  (Java 10). No preview APIs or `--enable-preview` flags are needed.
- Current JDK: Temurin 25.0.5.1 is installed locally; Gradle wrapper 9.9.4. The Java
  version registry row (`java`) was verified 2026-12-18; chapter `versions.java: "25"`
  matches.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; checked against
  JEP 431 sequenced collections, JEP 485 stream gatherers, final collections/stream/generics APIs on Java SE 27 (official OpenJDK JEP pages, accessed 2026-12-23).
- Current capability table, checklist, sources, and code/toolchain updated for
  re-verification; lab builds and passes on Temurin 27.0.1.1.
