---
id: packet.02-language-features
chapter: 01.language-features
created: 2026-12-17
versions: { java: "25" }
status: complete
---

# Research Packet: Modern Java Language — Records, Sealed Types, Pattern Matching, Switch

## Questions to answer

1. Which language features are final in Java 27, and which JEP finalized each?
2. How do records, sealed hierarchies, record patterns, and pattern `switch` fit together?
3. What are the exact rules for exhaustiveness, guards (`when`), `null`, dominance, and
   unnamed patterns?
4. What is still preview in Java 27 (primitive patterns)?
5. How should backend code use these features without over-engineering?

## Official sources (tier 1)

### openjdk-jep395: JEP 395 Records
- URL: https://openjdk.org/jeps/395
- Status: Closed / Delivered, Release 16
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance the Java programming language with records, which are classes that act as
  > transparent carriers for immutable data. Records can be thought of as nominal tuples."
  > "A record class declaration consists of a name, optional type parameters, a header,
  > and a body. The header lists the components of the record class, which are the
  > variables that make up its state."
  > The record acquires: "a public accessor method with the same name and return type as
  > the component, and a private final field", "A canonical constructor whose signature
  > is the same as the header", "equals and hashCode methods which ensure that two record
  > values are equal if they are of the same type and contain equal component values",
  > and "A toString method that returns a string representation of all the record
  > components, along with their names."
  > "A record class without any constructor declarations is automatically given a
  > canonical constructor that assigns all the private fields..."
  > Records are typed as "transparent carriers for their data" and "give up a freedom
  > that classes usually enjoy — the ability to decouple a class's API from its internal
  > representation".

### openjdk-jep409: JEP 409 Sealed Classes
- URL: https://openjdk.org/jeps/409
- Status: Closed / Delivered, Release 17
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance the Java programming language with sealed classes and interfaces. Sealed
  > classes and interfaces restrict which other classes or interfaces may extend or
  > implement them."
  > `public abstract sealed class Shape permits Circle, Rectangle, Square { ... }`
  > "The classes specified by permits must be located near the superclass: either in the
  > same module (if the superclass is in a named module) or in the same package (if the
  > superclass is in the unnamed module)."
  > "When they are declared in this way [same source file], the sealed class may omit the
  > permits clause and the Java compiler will infer the permitted subclasses..."
  > Constraints: "The sealed class and its permitted subclasses must belong to the same
  > module, and, if declared in an unnamed module, to the same package"; "Every permitted
  > subclass must directly extend the sealed class"; each permitted subclass must be
  > `final`, `sealed`, or `non-sealed`. "(Record classes are implicitly declared final.)"

### openjdk-jep394: JEP 394 Pattern Matching for instanceof
- URL: https://openjdk.org/jeps/394
- Status: Closed / Delivered, Release 16
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance the Java programming language with pattern matching for the instanceof
  > operator. Pattern matching allows common logic in a program, namely the conditional
  > extraction of components from objects, to be expressed more concisely and safely."

### openjdk-jep440: JEP 440 Record Patterns
- URL: https://openjdk.org/jeps/440
- Status: Closed / Delivered, Release 21
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance the Java programming language with record patterns to deconstruct record
  > values. Record patterns and type patterns can be nested to enable a powerful,
  > declarative, and composable form of data navigation and processing."
  > "A value v matches the record pattern Point(int i, int j) if it is an instance of the
  > record type Point; if so, the pattern variable i is initialized with the result of
  > invoking the accessor method corresponding to i on the value v..."
  > "The null value does not match any record pattern."
  > "A record pattern can use var to match against a record component without stating
  > the type of the component."
  > "Both switch expressions and pattern switch statements must be exhaustive: The switch
  > block must have clauses that deal with all possible values of the selector
  > expression."

### openjdk-jep441: JEP 441 Pattern Matching for switch
- URL: https://openjdk.org/jeps/441
- Status: Closed / Delivered, Release 21
- Accessed: 2026-12-17
- Excerpt:
  > Goals include: "Allow the historical null-hostility of switch to be relaxed when
  > desired. Increase the safety of switch statements by requiring that pattern switch
  > statements cover all possible input values. Ensure that all existing switch
  > expressions and statements continue to compile with no changes..."
  > Grammar: `case null [, default]`, `case Pattern [ Guard ]`, `default`.
  > "Traditionally, switch statements and expressions throw NullPointerException if the
  > selector expression evaluates to null, so testing for null must be done outside of
  > the switch."
  > "We therefore allow when clauses in switch blocks to specify guards to pattern case
  > labels, e.g., case String s when s.equalsIgnoreCase("YES")."
  > "Type coverage: A switch expression requires that all possible values of the selector
  > expression be handled in the switch block; in other words, it must be exhaustive."
  > Dominance: a label that is dominated by an earlier label is an error.

### openjdk-jep456: JEP 456 Unnamed Variables and Patterns
- URL: https://openjdk.org/jeps/456
- Status: Closed / Delivered, Release 22
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance the Java programming language with unnamed variables and unnamed patterns,
  > which can be used when variable declarations or nested patterns are required but
  > never used. Both are denoted by the underscore character, _."
  > "An unnamed pattern variable is declared by using an underscore character to stand in
  > for the pattern variable in a type pattern. The unnamed pattern is denoted entirely
  > by an underscore character. It allows both the type and name of a record component
  > to be elided in pattern matching."
  > "Declaring an unnamed variable does not place a name in scope, so the variable cannot
  > be written or read after it is initialized."
  > Legality notes: underscore alone was removed as an identifier in Java 9 (JEP 213);
  > `_age`, `MAX_AGE`, `__` remain legal identifiers; `123_456_789` remains a numeric
  > literal with digit separators.

### openjdk-jep507: JEP 507 Primitive Types in Patterns, instanceof, and switch
- URL: https://openjdk.org/jeps/507
- Status: Closed / Delivered, Release 25, **preview** language feature
- Accessed: 2026-12-17
- Excerpt:
  > "Enhance pattern matching by allowing primitive types in all pattern contexts, and
  > extend instanceof and switch to work with all primitive types. This is a preview
  > language feature."

### openjdk-jep513: JEP 513 Flexible Constructor Bodies (related, see chapter 1)
- URL: https://openjdk.org/jeps/513
- Release 25, Closed / Delivered.
- Excerpt: statements may appear before `super(...)`/`this(...)`; prologue cannot
  reference the object under construction except to assign uninitialized fields declared
  in the same class.

## Books (tier 2)

### 7566cf2a27f2 — Core Java, Volume I: Fundamentals, 14th Edition (Cay S. Horstmann, published 2025, (c)2026)
- Locator: §4.7 Records (4.7.1 The Record Concept; 4.7.2 Constructors: Canonical,
  Compact, and Custom).
- Locator: §5.1.9 Pattern Matching for instanceof.
- Locator: §5.8 Sealed Classes.
- Locator: §5.9 Pattern Matching (5.9.1 Null Handling; 5.9.2 Guards; 5.9.3 Exhaustiveness;
  5.9.4 Dominance; 5.9.5 Patterns and Constants; 5.9.6 Variable Scope and Fallthrough).
- Paraphrase: the 14th edition teaches records, sealed classes, and pattern matching
  together as the modern Java object-model toolbox, including null handling, guards,
  exhaustiveness, and dominance rules. Book content is local text at
  `sources/books/7566cf2a27f2/extracted/text.txt` (gitignored).

### fb0b6e76f882 — Effective Java, 3rd Edition (Joshua Bloch, 2018)
- Not used as a source of language-feature facts: it predates records and sealed classes.
  Its API-design advice (immutability, defensive copies, `equals`/`hashCode`) is
  referenced only in general terms; official JEPs are the source for all language rules.

## Supplementary sources (tier 3)

None used.

## Open questions / contradictions

- Primitive patterns in ` instanceof`/`switch` are still preview in Java 27 (JEP 507) and
  must not be shown as production-ready.
- Record classes are implicitly final (JEP 409), so a sealed hierarchy can include record
  subtypes directly.
- Pattern `switch` exhaustiveness comes from type coverage plus `case null`/`default`.
  Ordinary guarded patterns do not make a switch exhaustive by themselves; a guard that
  is the constant expression `true` is treated as unguarded (JLS §14.11). A catch-all is
  needed (verified in code example with a final unguarded case).
- The bare unnamed pattern `_` elides a nested record component; it is not a standalone
  top-level pattern (JEP 456).

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 pinned stack and current APIs only; revisited against:
  JEP 532 fifth preview primitive patterns; JEP 420/440/441/409/456 final language features (official OpenJDK JEP pages, accessed 2026-12-23).
- Outline, current capability table, checklist, sources, and code/toolchain were
  updated for re-verification; lab builds and passes on Temurin 27.0.1.1.
