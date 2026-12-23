---
chapter: 02.ioc-container-and-beans
verifier: reviewer (fresh-context subagent)
date: 2026-12-22
result: pass
---

# Verification: IoC Container, Dependency Injection, and Bean Lifecycle

Fresh-context reviewer subagent checked the draft against the research packet
`sources/excerpts/02-ioc-container-and-beans.md`, the official source registry, the
extracted book texts, live Spring Framework 7.1.1 / Spring Boot 4.2 sources, and the
code module `code/java-ioc-container-and-beans/`.

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | IoC/DI definitions, `BeanFactory` vs `ApplicationContext`, bean definition metadata, and configuration metadata forms | Spring Framework reference: Introduction; Container Overview; Bean Overview | yes | All checked against packet verbatim excerpts and live docs |
| 2 | Bean naming defaults: decapitalized class name for components, `@Bean` method name, explicit `name`, `URLMapping` capitalization exception, `ConfigurationBeanNameGenerator` (7.0) | Spring Framework reference: Naming Beans; Using `@Bean` | yes | Naming test passes (`defaultName`, `explicit`, `inventoryService`, `URLMapping`) |
| 3 | Bean overriding warning, Framework exception when disabled, Boot 4.2 default `spring.main.allow-bean-definition-overriding=false` | Bean Overview; Boot 4.2 Application Properties | yes | Tests cover Framework and Boot startup rejection |
| 4 | Constructor injection vs setter injection; single constructor needs no `@Autowired`; multiple constructors need selection; `required=false`; collections/maps and empty multi-element resolution | Dependency Injection; Using `@Autowired`; Constructor resolution | yes | `InjectionTest` and chapter snippet match |
| 5 | `@Primary`, `@Fallback` (since 6.2), `@Qualifier` narrowing; primary and fallback selection semantics; collection/map ordering rules | `@Primary`/`@Fallback`; Qualifiers; `Fallback` Javadoc | yes | `InjectionTest` verifies primary, fallback, qualifier, List/Map injection |
| 6 | Parameter-name matching requires `-parameters` since 6.1 | Qualifiers reference | yes | Cited in chapter and packet |
| 7 | `ObjectProvider`/`ObjectFactory`/`jakarta.inject.Provider` for on-demand lookups; injecting a prototype directly into a singleton resolves once | Bean Scopes; JSR-330 Standard Annotations | yes | `ScopesAndLifecycleTest` verifies repeated `provider.getObject()` and one injected instance |
| 8 | Component scanning stereotypes and meta-annotations; `@Bean`/`@Configuration`; CGLIB subclassing and `proxyBeanMethods=false` lite mode; `@Bean` naming, scope, `initMethod`/`destroyMethod`, inferred `close`/`shutdown`, `destroyMethod=""` | Classpath Scanning; Basic Concepts; Using `@Configuration`; Using `@Bean` | yes | Covered by code and `ScopesAndLifecycleTest` |
| 9 | `@SpringBootApplication` enables `@EnableAutoConfiguration`, `@ComponentScan`, `@SpringBootConfiguration`; root package recommendation; default package warning | Boot 4.2: `@SpringBootApplication`; Structuring Your Code | yes | Snippet and `BootContextTest` match |
| 10 | Bean scopes (`singleton`, `prototype`, web scopes); singleton per container and per bean definition; prototype initialization callbacks run but destruction callbacks are not invoked; web scopes require web-aware context | Bean Scopes; Spring Start Here Ch. 5 PDF pp. 124-126 | yes | Scope and destruction behavior covered by tests |
| 11 | Lifecycle callback order: `@PostConstruct` -> `InitializingBean.afterPropertiesSet()` -> custom `init()`; destruction callback order: `@PreDestroy` -> `DisposableBean.destroy()` -> custom `destroy()`; duplicate method name runs once | Lifecycle Callbacks reference | yes | Verifier flagged wording; chapter changed from "mirror order" to "same order" per docs. `ScopesAndLifecycleTest` asserts exact order |
| 12 | Circular constructor dependency yields `BeanCurrentlyInCreationException`; Boot 4.2 default `spring.main.allow-circular-references=false`; lazy initialization default `false` | Dependency Injection reference; Boot 4.2 Application Properties | yes | `InjectionTest` asserts root cause `BeanCurrentlyInCreationException`; defaults checked against Boot 4.2 appendix |
| 13 | Framework 7.0 removes `javax.annotation`/`javax.inject` annotation support; use `jakarta.annotation`/`jakarta.inject` | Spring Framework 7.0 release notes | yes | Chapter caveat distinguishes the 2021 Spring Start Here `javax.annotation-api` example |
| 14 | Framework 7.0 introduces `BeanRegistrar`/`BeanRegistry`; 7.1 adds `containsBean` overloads; `BeanRegistrar` is imported and not a Spring component | Programmatic Bean Registration; BeanRegistrar/BeanRegistry Javadoc; Framework 7.1 release notes | yes | `BeanRegistrarTest` covers conditional registration and prototype supplier |
| 15 | Framework 7.1 deprecates `PropertyAccessorUtils` in favor of `PropertyPath`; 7.1.1 supports Hibernate Validator 9.2 `BeanProvider` | Spring Framework 7.1 release notes | yes | Verified against release notes; HV 9.2 library not independently exercised |
| 16 | Book citations (Pro Spring Boot 4, Learning Spring Boot 4, Spring Start Here) match cited pages and claims | Extracted local book texts, PDF page offsets | yes | Verifier flagged locator convention; packet and chapter now state PDF page numbers explicitly |
| 17 | Frontmatter versions match `sources/registry/versions.yaml`: Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1; source ids, prerequisite/related ids, and tags valid | Registry and `book/` tree | yes | 27 official source ids + 3 book ids exist; `verify_kb.py` passes |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1)
- [x] Deprecated/removed list matches official release notes (`javax.annotation`/`javax.inject` removed in 7.0, `PropertyAccessorUtils` deprecated in 7.1, bean overriding warning)
- [x] New features match official docs (`BeanRegistrar`/`BeanRegistry`, `containsBean` in 7.1, `@Fallback` since 6.2, Boot 4.2 `spring.main.*` defaults)
- [x] `spring-beans` resolves to 7.1.1 through the Boot 4.2.1 BOM (`dependencyInsight`)

## Code checks

- [x] Snippets correspond to files in `code/java-ioc-container-and-beans/` (verifier noted 2 minor snippet mismatches, fixed in chapter: `counter` description and `static class ManagedResource`)
- [x] Build/test output captured: `(cd code/java-ioc-container-and-beans && ./gradlew clean build --console=plain)` -> BUILD SUCCESSFUL, 12 tests, 0 failures/errors/skipped on Temurin 25.0.5.1+2-LTS / Gradle 9.9.4
- [x] Verifier reran with `--rerun-tasks` -> BUILD SUCCESSFUL, 12 tests pass
- [x] No timing-dependent tests; deterministic assertions only

## Findings

1. [minor, fixed] §2.5 said destruction callbacks run in the "mirror order"; Spring docs say "same order". Changed to "same order".
2. [minor, fixed] §3.4 `BeanRegistrar` snippet omitted `.description("New counter per lookup")`; added to match `BeanRegistrarTest.java`.
3. [minor, fixed] §3.5 snippet declared `public class ManagedResource`; changed to `static class ManagedResource` to match the tested class.
4. [minor, fixed] §2.4 "two bean definitions of the same class create two singletons" reworded as a direct consequence of one instance per bean definition per container.
5. [minor, fixed] Book locators now explicitly state PDF page numbers in frontmatter, chapter citations, sources table, and packet.

## Verdict

pass — no blocking findings. All version-sensitive claims, API contracts, lifecycle/scope
semantics, Boot 4.2 defaults, and book citations were confirmed against tier-1 sources,
the research packet, or the extracted books. The code module builds cleanly with 12
passing tests. Chapter marked `verified` with `verified_at: 2026-12-22`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework
  7.1.1, current APIs only.
- **Sources checked (2026-12-23):** Spring Framework 7.1.1 and Spring Boot 4.2.1
  reference docs/Javadoc/release notes plus official JEP facts for Java 27. Independent
  web verifier confirmed the pinned baseline; verifier fixes were applied (JEP 533
  `Joiner` defaults; Boot Set/Map binding claim limited to indexed property
  harmonization in chapter 05).
- **Code:** `./gradlew test build` passes on Temurin 27.0.1.1; 12 tests.
- **Result:** pass; chapter and packet updated in place for re-verification.
