---
id: 01.language-features
title: "Modern Java Language: Records, Sealed Types, Pattern Matching, Switch"
part: 01-java-25-lts
chapter: 2
level: middle
status: verified
verified_at: "2026-12-17"
versions:
  java: "25"
sources:
  - id: openjdk-jep395
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/395"
  - id: openjdk-jep409
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/409"
  - id: openjdk-jep394
    type: official
    locator: "Summary"
    url: "https://openjdk.org/jeps/394"
  - id: openjdk-jep440
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/440"
  - id: openjdk-jep441
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/441"
  - id: openjdk-jep456
    type: official
    locator: "Summary, Description"
    url: "https://openjdk.org/jeps/456"
  - id: openjdk-jep507
    type: official
    locator: "Summary (preview)"
    url: "https://openjdk.org/jeps/507"
  - id: core-java-vol1-14e
    type: book
    locator: "§4.7 Records; §5.1.9 Pattern Matching for instanceof; §5.8 Sealed Classes; §5.9 Pattern Matching"
prerequisites: []
related:
  - 01.java-25-overview
tags:
  - java25
  - language
  - records
  - sealed-types
  - pattern-matching
---

# Modern Java Language: Records, Sealed Types, Pattern Matching, Switch

> **TL;DR** — Java 25 lets you model data with records (JEP 395), restrict subtypes
> with sealed types (JEP 409), deconstruct records in patterns (JEP 440), and dispatch on
> types with exhaustive pattern `switch` (JEP 441) including `null` and guards
> (`when`). Unnamed variables and patterns (`_`, JEP 456) remove noise. The combination is
> a type-safe alternative to `instanceof` chains and class hierarchies with getters.
> Primitive patterns (JEP 507) are still a **preview** feature in Java 25 — keep them out
> of production code.

## 1. Why it matters / mental model

Backend code constantly moves small, immutable data between layers: request DTOs, domain
values, events, and command results. Older Java forced a choice between verbose
JavaBean classes or logic built from long `instanceof`/cast chains. Modern Java (final
by Java 25) gives three connected tools:

1. **Records** — state-centric classes where the API is derived from the data
   (JEP 395).
2. **Sealed types** — explicit, closed subtype sets that the compiler understands
   (JEP 409) and records are implicitly `final` in this model.
3. **Pattern matching** — deconstruct and branch on values, with exhaustiveness checking
   that turns "forgot a case" into a compile error (JEP 394, 440, 441, 456).

The mental model: **records declare the shape of data, sealed interfaces declare the set of
valid shapes, and pattern `switch` exhaustively handles each shape.** Core Java 14e
teaches these as one toolbox: records (§4.7), sealed classes (§5.8), and pattern matching
including null, guards, exhaustiveness, and dominance (§5.9)
(Book: Core Java Volume I 14e, §4.7, §5.8, §5.9).

## 2. How it works (deep dive)

### 2.1 Records (JEP 395, final since Java 16)

A record declaration has a name, optional type parameters, a header listing components,
and a body. For each component the compiler generates a public accessor with the same
name and type and a `private final` field. A record also gets a canonical constructor
matching the header, `equals` and `hashCode` based on the same type and equal component
values, and `toString` listing components
([JEP 395](https://openjdk.org/jeps/395)).

The trade-off is explicit in JEP 395: records are **transparent carriers** for their data.
They give up the freedom to decouple API from internal representation. That is what makes
the API mechanically derivable from the header.

Record constructors have different rules from normal classes: a record without explicit
constructors gets a canonical constructor that assigns every field. You can add a
**compact constructor** to validate or normalize components before assignment, and
additional constructors can delegate to the canonical constructor (for example, a convenience constructor that supplies defaults). Records cannot extend a
class (they extend `java.lang.Record`), are implicitly `final`, and their components are
`final`.

Use records for value objects and data carriers: DTOs, IDs, events, query results, result
types. Do not use them for entities with identity and mutable state or for JPA entities
that need proxy-based lazy loading.

### 2.2 Sealed classes and interfaces (JEP 409, final since Java 17)

A `sealed` class or interface restricts which types may extend or implement it. The
`permits` clause lists the allowed direct subtypes. Where they are located rules matter:
if the superclass is in a named module, subtypes must be in the same module; in the
unnamed module they must be in the same package. When permitted subtypes are small and
declared in the same source file, the compiler can infer them and the `permits` clause can
be omitted ([JEP 409](https://openjdk.org/jeps/409)).

Each permitted subtype must directly extend the sealed type and must be one of:

- `final` — no further extension (records are implicitly `final`);
- `sealed` — extends the restriction further;
- `non-sealed` — reopens extension.

Sealed types make the set of possibilities known to the compiler. That knowledge is what
enables exhaustiveness checking in pattern switches.

### 2.3 Pattern matching for `instanceof` (JEP 394, final since Java 16)

`if (value instanceof String s)` tests the type and, when true, binds `s` in the scope
where the test succeeded. This removes the cast after `instanceof` and makes the code
shorter and safer ([JEP 394](https://openjdk.org/jeps/394)).

### 2.4 Record patterns (JEP 440, final since Java 21)

A record pattern matches a value against a record type and a pattern list that
deconstructs its components. Given `record Point(int x, int y)`, a value matches
`Point(int i, int j)` when it is a `Point`; then pattern variables receive the values
returned by the accessors. Pattern variable names need not match component names. Record
patterns nest, so `Customer(String name, Address(String city, String country))`
deconstructs two levels in one pattern. `var` can be used to infer a component type
([JEP 440](https://openjdk.org/jeps/440)).

Important null rule: **the null value does not match any record pattern** (JEP 440).

### 2.5 Pattern matching for `switch` (JEP 441, final since Java 21)

JEP 441 lets `case` labels be patterns, allows guards, and relaxes null handling
([JEP 441](https://openjdk.org/jeps/441)):

- **Type patterns** — `case Integer i -> ...`.
- **Guarded case labels** — `case String s when s.equalsIgnoreCase("YES") -> ...`. The
  `when` clause is a boolean guard tested after the pattern matches.
- **Null** — historically `switch` threw `NullPointerException` for a null selector. Now
  `case null` (and `case null, default`) is allowed. A switch that does not handle null
  keeps the old behavior.
- **Exhaustiveness** — a pattern switch expression or statement must cover all possible
  values of the selector. For enum-like or sealed hierarchies the compiler can prove
  coverage from type analysis. Ordinary guarded patterns do not prove coverage on their own; add an unguarded catch-all or `default`. (A guard that is the constant expression `true` is treated as unguarded by the compiler.)
- **Dominance** — a case label dominated by an earlier label is a compile error, e.g. a
  catch-all `case Object o` placed before a more specific case.

### 2.6 Unnamed variables and patterns (JEP 456, final since Java 22)

The underscore `_` declares a variable or pattern that is intentionally unused
([JEP 456](https://openjdk.org/jeps/456)):

- `_` as a local variable, `try`-with-resources resource, basic/enhanced `for` loop
  header, `catch` parameter, or lambda parameter;
- `_` as an unnamed pattern variable in a type pattern;
- `_` alone as an **unnamed pattern**, eliding both type and name of a **nested** record component inside a record pattern (it is not a standalone top-level pattern).

An unnamed variable has no name in scope: you cannot read or write it after
initialization. Multiple `_` declarations are allowed in the same block because they do
not shadow anything. Underscore alone stopped being a valid identifier in Java 9 (JEP
213); `_age`, `__`, and digit separators like `123_456_789` remain legal.

Example: `case FulfillmentStatus.Pending _ -> ...` ignores the payload, and
`case Order(var id, _, _, _) -> ...` keeps only the order id from a four-component record.

### 2.7 Primitive patterns (JEP 507, preview in Java 25)

JEP 507 allows primitive types in all pattern contexts and extends `instanceof` and
`switch` to all primitive types — a **preview** language feature in JDK 25
([JEP 507](https://openjdk.org/jeps/507)). Do not use it in shared or production code.

## 3. Modern usage (Java 25 LTS / Spring Boot 4.2)

### 3.1 Model a sealed result type with records

```java
public sealed interface FulfillmentStatus
        permits FulfillmentStatus.Pending,
                FulfillmentStatus.Paid,
                FulfillmentStatus.Shipped,
                FulfillmentStatus.Cancelled {
    record Pending() implements FulfillmentStatus {}
    record Paid(String transactionId) implements FulfillmentStatus {}
    record Shipped(String trackingNumber, String carrier) implements FulfillmentStatus {}
    record Cancelled(String reason) implements FulfillmentStatus {}
}
```

### 3.2 Validate in a compact constructor

```java
public record LineItem(String sku, int quantity, int unitPriceCents) {
    public LineItem {
        Objects.requireNonNull(sku, "sku");
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive");
        if (unitPriceCents < 0) throw new IllegalArgumentException("unitPriceCents must be >= 0");
    }
}
```

For a record that holds a list, copy it in the compact constructor (`items = List.copyOf(items)`)
so callers cannot mutate internal state after construction.

### 3.3 Exhaustive switch with nested patterns, guards, and null

```java
public static String describeStatus(FulfillmentStatus status) {
    return switch (status) {
        case null -> "missing";
        case FulfillmentStatus.Pending _ -> "waiting for payment";
        case FulfillmentStatus.Paid(var transactionId) -> "paid by " + transactionId;
        case FulfillmentStatus.Shipped(var tracking, var carrier) ->
                "shipped by " + carrier + " (" + tracking + ")";
        case FulfillmentStatus.Cancelled(var reason) -> "cancelled: " + reason;
    };
}

public static String shippingLabel(Order order) {
    return switch (order) {
        case Order(var id,
                  Customer(var name, Address(var city, var country)),
                  _,
                  FulfillmentStatus.Shipped(var tracking, var carrier)) ->
                id + " | " + name + " | " + city + ", " + country
                        + " | " + carrier + " " + tracking;
        case Order(var id, _, _, _) -> id + " | not shipped yet";
    };
}
```

### 3.4 Guards (`when`) with ordering

```java
public static String riskLevel(Order order) {
    return switch (order) {
        case Order(_, _, var items, _) when items.stream()
                .anyMatch(item -> item.quantity() >= 100) -> "bulk";
        case Order(_, _, _, FulfillmentStatus.Paid _) when order.totalCents() > 100_000 ->
                "high-value";
        case Order(_, _, _, FulfillmentStatus.Cancelled _) -> "cancelled";
        case Order(_, _, _, _) -> "normal";
    };
}
```

Guards are evaluated top-down. Ordinary guarded cases do not prove exhaustiveness; keep a
final unguarded case.

### 3.5 `instanceof` pattern and a mixed switch

```java
if (value instanceof String s && !s.isBlank()) {
    return s.trim().toLowerCase();
}

return switch (value) {
    case null -> "null";
    case LineItem(var sku, var quantity, var price) when quantity > 1 ->
            sku + " x" + quantity + " @" + price;
    case LineItem(var sku, _, var price) -> sku + " @" + price;
    case String s when s.isBlank() -> "blank";
    case String s -> "text:" + s;
    default -> value.toString();
};
```

## 4. What changed, deprecated, or removed

| Feature | Status in Java 25 | Since | Notes |
|---|---|---|---|
| Records (`record`, compact constructor) | Final | 16 (JEP 395) | Implicitly `final`, extend `java.lang.Record` |
| Pattern matching for `instanceof` | Final | 16 (JEP 394) | Flow scoping of pattern variable |
| Sealed classes/interfaces | Final | 17 (JEP 409) | `permits`, or inferred from same source file |
| Record patterns (nested deconstruction) | Final | 21 (JEP 440) | `null` matches no record pattern |
| Pattern matching for `switch` (`when`, `case null`) | Final | 21 (JEP 441) | Exhaustiveness and dominance enforced |
| Unnamed variables and patterns (`_`) | Final | 22 (JEP 456) | Unnamed pattern is `_` alone |
| Primitive types in patterns, `instanceof`, `switch` | **Preview** | 25 (JEP 507) | Do not use in production code |
| Flexible constructor bodies | Final | 25 (JEP 513) | See `01.java-25-overview` |

There is no deprecation of old syntax in this area: existing code with `instanceof`
casts, enum switches, and plain classes continues to compile. The change is additive.
Primitive patterns remain preview in Java 25.

## 5. Alternatives and trade-offs

| Need | Option A | Option B | Guidance |
|---|---|---|---|
| DTO/value object | `record` | regular class / Lombok | Records for immutable transparent data; classes when identity or lazy state is needed. |
| Closed subtype set | `sealed interface` + records | enum | Enum when values are constants; sealed hierarchy when each variant carries different data. |
| Branching on types | pattern `switch` | `Visitor` pattern | Pattern switch for small, stable hierarchies in the same codebase; visitor when new operations must live outside the type. |
| Ignored components | `_` unnamed patterns | named dummy variables | Use `_` to show intent; do not hide values you still need. |
| Null in switch | `case null -> ...` | check null before switch | Handle `case null` explicitly; forget it and a null selector still throws `NullPointerException`. |
| Large records | record with many components | sealed hierarchy / nested records | Many components become unreadable in patterns; split into smaller records. |

## 6. Decision guide

- **Incoming JSON / HTTP request bodies:** records for immutable request/response
  records; validate in compact constructors. Framework binding works with record
  components.
- **Domain result with several variants:** `sealed interface` plus one record per variant;
  switch exhaustively in the service layer. Adding a new variant then breaks compilation
  everywhere it must be handled.
- **Simple type check and cast:** `instanceof` pattern; use `switch` when there are three
  or more branches or when nested records need deconstruction.
- **Ignore a value on purpose:** `_` in loops, `catch`, lambdas, and record patterns.
- **Need patterns on `int`/`long` today:** wait; JEP 507 is preview in Java 25. Use
  explicit range checks in normal `if`/`switch` instead.
- **Need mutable aggregate or JPA entity:** use a normal class, not a record.

## 7. Production checklist

- [ ] DTOs and value objects use records with validation in compact constructors.
- [ ] Lists/maps in records are copied defensively (`List.copyOf`, `Map.copyOf`).
- [ ] Closed domain variants use `sealed interface` with `final`/record subtypes.
- [ ] Pattern switches cover `null` explicitly when null is possible.
- [ ] Guards (`when`) always have an unguarded catch-all case.
- [ ] No preview features (JEP 507) in production code or shared libraries.
- [ ] Enable `-Xlint` warnings in CI; dominance/coverage errors fail the build.
- [ ] Avoid records with 5+ components; split the model.

## 8. Pitfalls

- **Mutating a list inside a record.** The record is shallowly immutable; copy the list in
  the compact constructor.
- **Expecting `null` to match a record pattern.** It does not (JEP 440); handle null
  before matching.
- **Forgetting `case null`.** Pattern `switch` keeps historical null-hostile behavior
  unless you add `case null` or `case null, default`.
- **Relying on guards for exhaustiveness.** Guards are runtime checks; an ordinary guarded
  case does not cover a type. Add an unguarded `default`/catch-all.
- **Reordering cases breaks dominance.** A catch-all before a specific pattern is a
  compile error; order from specific to general.
- **Using `_` as a normal identifier.** `_` alone is reserved; use `_age`, `__`, etc.
  only when you actually need a name.
- **Using records as JPA entities.** Records are final and have no proxy-friendly
  no-arg constructor; use entity classes for persistence and map to records for the API.
- **Shipping primitive patterns.** JEP 507 is preview in Java 25 and requires preview
  flags; bytecode can break across releases.

## 9. Verified example

Path: `code/java-language-features/`

- `Address.java`, `Customer.java`, `LineItem.java`, `Order.java` — records with compact
  constructors; `Order` copies its item list defensively.
- `FulfillmentStatus.java` — sealed interface with four nested record variants.
- `OrderRules.java` — exhaustive switch, `case null`, nested record patterns, unnamed
  patterns, guards, `instanceof` pattern, mixed switch with `default`.
- `LanguageFeaturesTest.java` — 5 JUnit 6.1.3 tests.

Build (run on 2026-12-17 with Temurin 25.0.5.1 and Gradle 9.9.4):

```bash
cd code/java-language-features
./gradlew build      # BUILD SUCCESSFUL — compile + 5 tests pass
```

## 10. Self-check

1. What does the compiler generate for each record component?
2. What does a compact constructor let you validate, and why copy a list component there?
3. What three modifiers may a permitted subtype of a sealed type use?
4. When can `permits` be omitted from a sealed class?
5. Does `null` match a record pattern?
6. How do you handle a null selector in a pattern `switch`?
7. What does a guard look like, and why does a guarded case not make a switch exhaustive?
8. What is the difference between `_` as an unnamed variable and `_` as an unnamed pattern?
9. Which Java 25 language feature is still preview, and what does that mean for production?
10. Why should a JPA entity not be a record?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [JEP 395 Records](https://openjdk.org/jeps/395) | official | Summary, Description | 2026-12-17 |
| 2 | [JEP 409 Sealed Classes](https://openjdk.org/jeps/409) | official | Summary, Description | 2026-12-17 |
| 3 | [JEP 394 Pattern Matching for instanceof](https://openjdk.org/jeps/394) | official | Summary | 2026-12-17 |
| 4 | [JEP 440 Record Patterns](https://openjdk.org/jeps/440) | official | Summary, Description | 2026-12-17 |
| 5 | [JEP 441 Pattern Matching for switch](https://openjdk.org/jeps/441) | official | Summary, Description | 2026-12-17 |
| 6 | [JEP 456 Unnamed Variables and Patterns](https://openjdk.org/jeps/456) | official | Summary, Description | 2026-12-17 |
| 7 | [JEP 507 Primitive Types in Patterns (Preview)](https://openjdk.org/jeps/507) | official | Summary | 2026-12-17 |
| 8 | Core Java, Volume I, 14th Edition (Horstmann, published 2025, (c)2026) | book | §4.7, §5.1.9, §5.8, §5.9 | 2026-12-17 |
| 9 | Research packet `sources/excerpts/02-language-features.md` | internal | full excerpts | 2026-12-17 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-17: research packet and draft authored; verified example built and tested.
- 2026-12-17: independent fact-check passed after qualifying guarded exhaustiveness,
  unnamed-pattern scope, record-constructor delegation wording, and book year.
