---
chapter: 02.configuration-and-profiles
verifier: researcher-web (fresh-context web-source verifier) + local code/build/book-locator check
date: 2026-12-22
result: pass
---

# Verification: Configuration Properties, Profiles, and Validation

A fresh-context `researcher-web` subagent independently checked 16 enumerated claim
groups from the draft against live official Spring Boot 4.2 reference pages
(Externalized Configuration, Profiles, Application Properties, Build Systems,
Validation, Test Utilities, Annotation Processor), Spring Boot 4.2.1 API Javadoc
(`ConfigurationProperties`, `DefaultValue`, `ApplicationContextRunner`,
`BindValidationException`), Spring Framework 7.1 profile documentation/Javadoc,
Spring Boot 4.0 Migration Guide, and Spring Boot 4.2 release notes. The subagent had
no local file access, so the claim list and relevant evidence were supplied inline;
it verified the technical assertions, API names, defaults, and version changes
against live sources.

Because the agent could not read local files, the author separately checked local
evidence: the chapter's book citations against the local extracted texts at the cited
PDF pages; normalized snippet-to-file parity for all nine code blocks against
`code/java-configuration-and-profiles/`; the Gradle build/test report (9 tests, 0
failures); generated metadata under
`build/classes/java/main/META-INF/spring-configuration-metadata.json`; and the
chapter length (9,859 total words, about 7,754 prose words excluding code, tables, and
frontmatter/sources, within the 6,000–10,000 prose target).

## Claims checked

| # | Claim group | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | Boot 4.2 property-source order: defaults, `@PropertySource` (refresh-time; too late for `logging.*`/`spring.main.*`), config data, `random.*`, OS env, JVM system properties, JNDI, servlet init params, `SPRING_APPLICATION_JSON`, CLI args, test `properties`, `@DynamicPropertySource`, `@TestPropertySource`, devtools; later overrides earlier | Boot 4.2: Externalized Configuration | yes | Confirmed verbatim against live reference |
| 2 | Config-data file order (packaged base, packaged profile, external base, external profile); one-format recommendation; `.properties` beats YAML in same location | Boot 4.2: Externalized Configuration | yes | Confirmed |
| 3 | `spring.config.name`/`location`/`additional-location` early environment properties; `location` replaces defaults; `additional-location` adds; `optional:`; wildcard last segment; `spring.config.on-not-found=ignore`; trailing `/`; imports inserted below importer and take precedence, processed once; multi-doc `#---`/`!---`/`---`; activation on-profile/on-cloud-platform; canonical kebab placeholders; no built-in encryption; `EnvironmentPostProcessor` hook; Vault; YAML flattening/index; config tree; `env`/`configprops` diagnostics | Boot 4.2: Externalized Configuration | yes, wording fixed | Config-tree sentence reworded to "folder and file names under a directory form the property name". Verifier suggested also citing Actuator endpoints reference; the exact quote is in Externalized Configuration. |
| 4 | `@ConfigurationProperties`: class or `@Bean` method; setter or constructor binding; SpEL not evaluated; dot-separated prefix; `ignoreInvalidFields=false`; `ignoreUnknownFields=true`; single-parameter constructor implies constructor binding unless `@Autowired`; `-parameters` required; cannot use constructor binding on regular `@Component`/`@Bean`/`@Import` beans; scan vs enable; `@DefaultValue` missing-only, arrays, nested, placeholders | Boot 4.2.1: ConfigurationProperties/DefaultValue Javadoc; Boot 4.2: Externalized Configuration | yes, caveat resolved | Live verifier could not confirm the "present but empty" sentence; the 4.2.1 `DefaultValue` Javadoc in the packet explicitly states the default "will not be used even if the property value is empty", so the chapter keeps that exact source-backed wording. |
| 5 | Relaxed binding formats (kebab/camel/underscore/upper underscore env); kebab prefix; list replacement across sources/profiles; map key merge with highest priority; env map key lower-cased but value case preserved; relaxed-binding cache immutable sources only | Boot 4.2: Externalized Configuration | yes | Confirmed |
| 6 | `@Validated` triggers config validation; Jakarta constraints; JSR-303 implementation on classpath (`spring-boot-starter-validation` / Hibernate Validator); validation on `@Bean` method; `@Valid` cascades; method-validation auto-enable reference | Boot 4.2: Externalized Configuration; Validation; Build Systems | yes | Confirmed |
| 7 | `@ConfigurationProperties` vs `@Value` table: relaxed binding Yes/Limited; metadata Yes/No; SpEL No/Yes; canonical kebab names recommended for `@Value` | Boot 4.2: Externalized Configuration | yes | Confirmed |
| 8 | Profiles: `@Profile` targets; placement with `@EnableConfigurationProperties` vs scanned properties; active/default; non-profile-specific restriction; highest PropertySource wins; name characters and `spring.profiles.validate=false`; include ordering and per-source processing; groups only non-profile-specific; programmatic APIs; profile-specific files | Boot 4.2: Profiles; Application Properties | yes | Confirmed |
| 9 | Framework 7.1 profile expressions `!`, `&`, `|`; cannot mix `&`/`|` without parentheses; `@Profile` meta-annotation | Spring Framework 7.1: Bean Definition Profiles; Framework Javadoc | yes | Confirmed; chapter cites the Framework 7.1 reference page |
| 10 | Application Properties appendix: `spring.profiles.active/default/group/include/validate`; `spring.config.additional-location/import/location/name`; `spring.properties.migrator.fail` default `never` | Boot 4.2: Application Properties | pass with clarification | Only `spring.config.name` lists default `application`; chapter does not assign `application` to all four keys. |
| 11 | Annotation processor: Gradle `annotationProcessor`; generated metadata; `@ConfigurationProperties`/`@ConfigurationPropertiesSource`; no custom meta-annotation support; constructor vs getter/setter discovery; Javadoc descriptions; record class-level `@param`; inner-class nested properties; defaults only from source-compiled statically determinable values | Boot 4.2: Annotation Processor; Boot 4.2 release notes | yes | Confirmed; chapter does not overstate collection default extraction; lab metadata is verified from the actual build output. |
| 12 | Test utilities: `ConfigDataApplicationContextInitializer` loads `application.properties` without `@SpringBootTest`; no `@Value` support alone; `TestPropertyValues` adds properties; `ApplicationContextRunner` is a non-web `ConfigurableApplicationContext` runner with `withUserConfiguration`/`withPropertyValues`/`withInitializer`/`withSystemProperties` | Boot 4.2: Test Utilities; ApplicationContextRunner Javadoc | yes | Confirmed |
| 13 | `BindValidationException` is thrown when validation fails during binding and exposes `getValidationErrors()` | Boot 4.2.1: BindValidationException Javadoc | yes | Confirmed |
| 14 | Boot 4.0 migration: properties migrator diagnoses/migrates then must be removed; `EnvironmentPostProcessor` moved to `org.springframework.boot`; `@PropertyMapping` moved; validation starter pair; test starters bring `spring-boot-starter-test` transitively | Boot 4.0 Migration Guide; Boot 4.2 release notes; Boot 4.2 Build Systems | pass with fix | For the 4.2 target, updated §4 and packet to say the old 4.0 form was deprecated and Boot 4.2 removes APIs deprecated in 4.0; use `org.springframework.boot.EnvironmentPostProcessor`. |
| 15 | Boot 4.2 release notes: `@DefaultValue` placeholders; Boot-shipped Set/Map binder implementations preserve config-file order; properties migrator fail support (`spring.properties.migrator.fail` default `never`); `SPRING_APPLICATION_JSON` null/empty objects/arrays map to empty strings consistent with YAML | Boot 4.2 Release Notes; Application Properties | yes | Confirmed; chapter wording limits the Set/Map claim to Boot-shipped configuration properties. |
| 16 | Boot 4.2.1 manages Spring Framework 7.1.1; Java 27 is supported | Boot 4.2.1 release; Boot System Requirements; module build | yes | Confirmed; module resolves Framework 7.1.1 and builds on Java 27 |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml` (Java 27, Spring Framework 7.1.1, Spring Boot 4.2.1); Boot 4.2.1 release lists Framework 7.1.1; the module build confirms the resolved BOM line.
- [x] Deprecated/removed/changed list matches Boot 4.0 migration guide, Boot 4.2 release notes, and Boot 4.2 application properties (`spring.properties.migrator.fail` default `never`).
- [x] New 4.2 behavior checked: `@DefaultValue` placeholders, Set/Map harmonization, migrator fail support, `SPRING_APPLICATION_JSON` empty values.
- [x] Caveat recorded: `/4.2/` reference pages sometimes show in-development/stable-selector banners; those banners are not treated as version facts.
- [x] `spring.config.name` default `application` is stated only for that key; no default is assigned to the other `spring.config.*` keys.
- [x] `@DefaultValue` present-but-empty wording is backed by the quoted 4.2.1 Javadoc in the packet and chapter.

## Code checks

- [x] Nine code blocks in the chapter correspond to `code/java-configuration-and-profiles/` files (full property files checked line-for-line; excerpts checked in order ignoring the excerpt's relative indentation).
- [x] Module files include `ConfigLabApplication`, `NotificationProperties`, `AuditSink`, `AuditConfiguration`, three resource property files, `build.gradle.kts`, `settings.gradle.kts`, Gradle 9.9.4 wrapper, and four test classes.
- [x] Build/test output captured: `(cd code/java-configuration-and-profiles && ./gradlew clean build --console=plain)` -> BUILD SUCCESSFUL; JUnit XML reports 9 tests (3 `NotificationPropertiesBindingTest` + 4 `ProfileSelectionTest` + 1 `ConfigDataAndPrecedenceTest` + 1 `ConfigurationMetadataTest`), 0 failures, 0 errors, 0 skipped, on the Java 27 toolchain / Gradle 9.9.4.
- [x] Deterministic assertions only; no network, no timing, no mutation of real OS environment variables (simulated `SystemEnvironmentPropertySource` map inside the test context).
- [x] Tests cover record/default/nested/list/map/`Duration`/relaxed binding, env-style names and test-property override, invalid startup root cause `BindValidationException` with field errors, profile selection/exclusion (`default`, `dev`, `prod`, `prod+staging`), profile group + profile file + CLI precedence + map merge, and generated metadata with Javadoc description.
- [x] Generated metadata inspected: 2 groups, 9 properties; nested `Retry` fields currently lack descriptions because the nested record has no class-level `@param` tags, documented as a teaching note in §9.

## Findings

1. [minor, fixed] C14 `EnvironmentPostProcessor`: the migration guide says the old package form is deprecated in 4.0, but the target is 4.2 and the 4.2 release notes remove APIs deprecated in 4.0. Updated §4 table, packet, and verification note to direct Boot 4.2 users to `org.springframework.boot.EnvironmentPostProcessor`.
2. [minor, fixed] C3 config-tree wording implied a simpler file-name-to-key rule than the reference establishes. Reworded §2.2 to say folder and file names under the directory form the property name and file contents form the value.
3. [minor, fixed] Cloud Native Spring in Action listing locator: `@Component @Profile("testdata") BookDataLoader` starts on PDF p. 155 and continues on p. 156, not p. 156 only. Corrected packet locator; chapter's broad pp. 154-157 citation remains correct.
4. [minor, resolved] C4 `@DefaultValue` present-but-empty case: the live verifier could not confirm the sentence; the packet's quoted 4.2.1 `DefaultValue` Javadoc explicitly states the default is not used even if the property value is empty. Kept the source-backed wording and recorded the evidence.
5. [minor, no change] C10 appendix defaults: verified chapter text states `application` only as the default for `spring.config.name`, not for all `spring.config.*` keys; packet quote is scoped the same way.
6. [minor, no change] Actuator `env`/`configprops`: verifier suggested also citing the Actuator endpoints reference; the chapter's exact claim (the endpoints are useful to diagnose unexpected values) is quoted from Externalized Configuration, so no extra source is required.
7. [minor, fixed] Packet had a stale `p. 156` locator and a missing explicit verification note; corrected and appended the verifier outcome.

## Verdict

pass — no blocking findings. The fresh-context verifier found no invented API or substantive version/default mismatch across the 16 claim groups; the `EnvironmentPostProcessor` Boot 4.2 context, config-tree wording, and book locator were fixed in the chapter and packet. Local book locators were re-checked at every cited PDF page, all nine code blocks match the module files (normalized for excerpt indentation), and the Java 27 / Boot 4.2.1 module builds with 9 passing tests. Chapter marked `verified` with `verified_at: 2026-12-22`.

## Latest-only revision verification (2026-12-23)

- **Direction:** latest-only migration to Java 27 and Spring Boot 4.2.1 / Framework
  7.1.1, current APIs only.
- **Sources checked (2026-12-23):** Spring Framework 7.1.1 and Spring Boot 4.2.1
  reference docs/Javadoc/release notes plus official JEP facts for Java 27. Independent
  web verifier confirmed the pinned baseline; verifier fixes were applied (JEP 533
  `Joiner` defaults; Boot Set/Map binding claim limited to indexed property
  harmonization in chapter 05).
- **Code:** `./gradlew test build` passes on Temurin 27.0.1.1; 9 tests.
- **Result:** pass; chapter and packet updated in place for re-verification.
