---
id: 02.configuration-and-profiles
title: Configuration Properties, Profiles, and Validation
part: 02-spring-boot-4-2
chapter: 5
level: middle
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-boot-4-2-externalized-configuration
    type: official
    locator: "Externalized Configuration; PropertySource order; Config data; Importing Additional Data; Profile Specific Files; Activation Properties; Property Placeholders; Encrypting Properties; Working With YAML; Config Tree; Configuration Properties; Constructor Binding; Relaxed Binding; Merging Complex Types; Validation; @ConfigurationProperties vs. @Value"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html"
  - id: spring-boot-4-2-profiles
    type: official
    locator: "Profiles; Adding Active Profiles; Profile Groups; Programmatically Setting Profiles; Profile-specific Configuration Files"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html"
  - id: spring-boot-4-2-application-properties
    type: official
    locator: "Core Properties: spring.config.*, spring.profiles.*, spring.properties.migrator.fail"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: spring-boot-4-2-build-systems
    type: official
    locator: "Starters: validation, validation-test"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: spring-boot-4-2-1-configuration-properties-javadoc
    type: official
    locator: "ConfigurationProperties; prefix; ignoreInvalidFields; ignoreUnknownFields"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html"
  - id: spring-boot-4-2-1-default-value-javadoc
    type: official
    locator: "DefaultValue; value"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/DefaultValue.html"
  - id: spring-boot-4-2-configuration-metadata-annotation-processor
    type: official
    locator: "Configuring the Annotation Processor; Automatic Metadata Generation; Javadoc; Nested Properties"
    url: "https://docs.spring.io/spring-boot/4.2/specification/configuration-metadata/annotation-processor.html"
  - id: spring-boot-4-2-test-utilities
    type: official
    locator: "ConfigDataApplicationContextInitializer; TestPropertyValues"
    url: "https://docs.spring.io/spring-boot/4.2/reference/testing/test-utilities.html"
  - id: spring-boot-4-2-1-application-context-runner-javadoc
    type: official
    locator: "ApplicationContextRunner; inherited runner configuration methods"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html"
  - id: spring-boot-4-2-1-bind-validation-exception-javadoc
    type: official
    locator: "BindValidationException; getValidationErrors"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/validation/BindValidationException.html"
  - id: spring-boot-4-2-validation
    type: official
    locator: "Validation: method validation and JSR-303 implementation on classpath"
    url: "https://docs.spring.io/spring-boot/4.2/reference/io/validation.html"
  - id: spring-framework-7-1-bean-definition-profiles
    type: official
    locator: "Bean Definition Profiles; profile expressions"
    url: "https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html"
  - id: spring-boot-4-0-migration-guide
    type: official
    locator: "Configuration Properties Migration; Test Code; Starters; EnvironmentPostProcessor package changes; @PropertyMapping"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "Harmonization of Sets and Maps in Configuration Properties; Property Placeholders and @DefaultValue; Properties Migrator Fail Support; Miscellaneous"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: 1e6da264347e
    type: book
    locator: "Pro Spring Boot 4 (4th ed., 2026), Ch. 2 PDF pp. 61-66"
  - id: cb5f0f7eb327
    type: book
    locator: "Learning Spring Boot 4 (4th ed., 2026), Ch. 1 PDF pp. 38-42"
  - id: 7989556559b4
    type: book
    locator: "Cloud Native Spring in Action (2023), Ch. 4 PDF pp. 149-157"
  - id: ea537ad8d955
    type: book
    locator: "Spring Start Here (2021), Ch. 11 PDF p. 278"
  - id: research-packet-02-configuration-and-profiles
    type: internal
    locator: "sources/excerpts/02-configuration-and-profiles.md"
prerequisites:
  - 02.ioc-container-and-beans
  - 02.auto-configuration-and-starters
related:
  - 02.web-mvc-and-rest
  - 02.spring-boot-testing-overview
  - 02.migration-spring-boot-3-to-4
  - 07.cryptography-and-secrets
tags:
  - spring-boot
  - config
  - profiles
  - validation
---

# Configuration Properties, Profiles, and Validation

> **TL;DR** — Spring Boot merges external configuration from an ordered list of
> property sources into the `Environment`. Profiles decide which configuration
> documents and beans are active; the binder maps environment text into typed,
> validated `@ConfigurationProperties` objects; and startup should fail when required
> values are missing or invalid. Prefer one typed configuration bean per prefix over
> scattered `@Value` fields, keep secrets out of the repository, and test overrides
> with isolated Spring contexts on the pinned Java 25 / Spring Boot 4.2.1 toolchain.

## 1. Why it matters / mental model

Configuration is the boundary between one immutable application artifact and many
runtime environments. A production outage rarely starts with a syntax error in Java.
More often it starts with a property that was never overridden, an environment
variable with a typo, a profile that did not activate, a list that was replaced instead
of merged, or a string that stayed empty because nobody validated it. Spring Boot's
externalized configuration model is powerful because it lets the same JAR run in
development, CI, staging, and production. That flexibility is also a risk: the
effective configuration is the result of many property sources and conditional
documents, so "it works on my machine" proves very little about the deployed process.

The central mental model is a pipeline, not a lookup table:

1. **Property sources** contribute key/value pairs. Each source has a priority. Later
   sources override earlier ones, and the order is fixed by Spring Boot
   ([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
2. **The `Environment`** holds those sources and the active profiles. It is the
   unified view used by `@Value("${...}")`, `Environment.getProperty(...)`, and the
   binder.
3. **Profiles** are activation conditions. They decide which property documents and
   which beans exist in the context; they do not change the relative priority of two
   sources for the same property.
4. **The binder** converts source text into Java types (including records, nested
   objects, lists, maps, and `Duration`) and runs Bean Validation when the properties
   class is annotated with `@Validated`.
5. **Startup** is the first and best validation gate. A missing or invalid value should
   stop the application before it serves traffic, not surface as a null pointer on the
   first request.

```text
lower priority                                                            higher priority
    │                                                                            │
    ▼                                                                            ▼
defaults → @PropertySource → config data → random.* → OS env → JVM sys props
         → JNDI / Servlet init params → SPRING_APPLICATION_JSON → CLI args
         → test properties → @DynamicPropertySource → @TestPropertySource → devtools
                                     │
                                     ▼
                    Environment (PropertySources + active profiles)
                         │                                  │
                         │ getProperty / @Value             │ Binder + relaxed binding
                         ▼                                  ▼
                 untyped string lookup        @ConfigurationProperties bean
                                              → Bean Validation → typed object
```

The actual order is longer than a typical interview answer, and the details matter.
For example, OS environment variables override packaged `application.properties`, JVM
system properties override OS environment variables, command-line arguments override
both, and test property sources override command-line arguments
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
That ordering is intentional: operators can override the JAR, the deployment platform
can override defaults, a test can override everything, and no layer needs to rewrite a
file baked into the artifact. Cloud Native Spring in Action summarizes the same idea:
the `Environment` abstraction lets code read a property without knowing which source
supplied it, and the highest-priority definition wins
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF p. 149). Pro Spring Boot 4 makes
the same point: externalized configuration lets one codebase run in different
environments without modification, using properties, YAML, environment variables, and
command-line arguments
(Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 2 PDF p. 61).

### Learning outcomes

After working through this chapter, you should be able to:

- Explain the Spring Boot 4.2 property-source precedence order and predict which value
  wins for a given key.
- Load base and profile-specific configuration files, including external locations,
  imports, multi-document files, and config trees.
- Design profile activation with `@Profile`, `spring.profiles.active`,
  `spring.profiles.default`, `spring.profiles.include`, and profile groups, and avoid
  environment-coupled profile sprawl.
- Bind configuration into immutable records or JavaBean classes with
  `@ConfigurationProperties`, `@DefaultValue`, nested objects, lists, and maps.
- Validate configuration at startup with Jakarta Bean Validation, use `@Valid` to
  cascade into nested groups, and diagnose the resulting exception chain.
- Generate and read configuration metadata with `spring-boot-configuration-processor`.
- Test binding, profile selection, precedence, validation failure, and metadata
  deterministically without touching real OS environment variables.
- Decide when to use `@ConfigurationProperties`, `@Value`, profiles, conditional
  properties, external config services, config trees, or secret managers.

### Prerequisites and artifact

You should already understand the IoC container and bean lifecycle
([IoC Container and Beans](02-ioc-container-and-beans.md)) and how Boot starters and
auto-configuration create beans
([Auto-configuration and Starters](03-auto-configuration-and-starters.md)). The
runnable artifact for this chapter is `code/java-configuration-and-profiles/`, a Gradle
module pinned to Java 25, Spring Framework 7.1.1, and Spring Boot 4.2.1. It contains a
validated configuration record, a profile-selected bean, profile-specific property
files, a profile group, and nine deterministic tests covering binding, validation,
profile conditions, config-data precedence, environment-variable style names, and
generated metadata.

## 2. How it works (deep dive)

### 2.1 Property sources and precedence

Spring Boot's documentation describes externalized configuration as a "very
particular `PropertySource` order" designed to allow sensible overriding: later
property sources override values defined in earlier ones
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
From lowest to highest priority, the order in Spring Boot 4.2 is:

| Priority (low → high) | Property source | What it is for |
|---|---|---|
| 1 | Default properties (`SpringApplication.setDefaultProperties(Map)`) | Fallback values set by the application entry point or builder. |
| 2 | `@PropertySource` on `@Configuration` classes | Java-configured property files; added only when the context refreshes, so too late for `logging.*` and `spring.main.*`. |
| 3 | Config data (`application.properties`, YAML variants, profile-specific files, imports) | The main packaged and external file configuration. |
| 4 | `RandomValuePropertySource` | Values only under the `random.*` prefix. |
| 5 | OS environment variables | Deployment-platform overrides (for example container env vars). |
| 6 | Java System properties (`System.getProperties()`) | JVM flags such as `-Dspring.profiles.active=...`. |
| 7 | JNDI attributes from `java:comp/env` | Traditional application-server configuration. |
| 8 | `ServletContext` init parameters | Servlet application context configuration. |
| 9 | `ServletConfig` init parameters | Servlet configuration. |
| 10 | `SPRING_APPLICATION_JSON` | Inline JSON in an environment variable or system property. |
| 11 | Command-line arguments | `--key=value` arguments passed to the application. |
| 12 | `properties` attribute on tests | `@SpringBootTest` and test-slice annotations. |
| 13 | `@DynamicPropertySource` | Programmatic test properties. |
| 14 | `@TestPropertySource` | Test property files or inlined values. |
| 15 | Devtools global settings | Properties in `$HOME/.config/spring-boot` when devtools is active. |

A useful simplification for everyday work is: **command-line arguments > JVM system
properties > OS environment variables > config data > default properties**, with test
sources sitting above command-line arguments during tests. Do not stop at the
simplified list when debugging: the exact positions of `SPRING_APPLICATION_JSON`,
JNDI, and test sources explain behavior that otherwise looks impossible. For example,
a test that sets `properties = "app.notification.welcome-message=..."` will override
a command-line argument, because the test `properties` source is later in the list.
The same page warns that `@PropertySource` sources are not added to the `Environment`
until the context is refreshed, which is too late for properties such as `logging.*` and
`spring.main.*` that are read before refresh begins
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Use config data for those early properties, not `@PropertySource`.

Config data itself has an internal order. From lowest to highest priority:

1. `application.properties` (or YAML) packaged inside the JAR.
2. Profile-specific `application-{profile}.properties` packaged inside the JAR.
3. `application.properties` outside the packaged JAR.
4. Profile-specific `application-{profile}.properties` outside the packaged JAR.

The reference recommends sticking to one format for the whole application. If both
`.properties` and YAML files exist in the same location, `.properties` takes precedence
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
This is why a packaged `application.properties` can hold safe defaults, a packaged
`application-prod.properties` can hold production-flavored overrides, and an external
`application-prod.properties` next to the JAR can override both without rebuilding the
artifact. Learning Spring Boot 4 shows the same pattern: the application looks inside
the JAR and also in the directory from which the application runs, and a property file
placed beside the JAR can override pre-baked values
(Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 1 PDF p. 41).

### 2.2 The config-data lifecycle

Before the application context refreshes, Boot resolves config data using a small set
of early properties. `spring.config.name` changes the base filename from `application`
to another name. `spring.config.location` **replaces** the default locations, while
`spring.config.additional-location` **adds** locations whose properties override the
default locations. These properties must be supplied as environment properties
(typically an OS environment variable, JVM system property, or command-line argument)
because they are read very early
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
A directory location should end with `/`; comma-separated locations are processed in
order, and later locations can override earlier ones. The `optional:` prefix prevents a
missing location from failing startup, and a `*` in the last path segment enables
wildcard expansion of immediate subdirectories. `spring.config.on-not-found=ignore`
globally ignores `ConfigDataLocationNotFoundException` errors, but using `optional:`
on the specific location is usually safer than making every missing location silent
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).

`spring.config.import` composes configuration. Imports are processed as they are
discovered and are treated as additional documents inserted immediately below the
document that declares the import. Values from the imported document take precedence
over the importing document, and an import is processed only once no matter how many
times it is declared
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
That precedence direction surprises people: if `application.properties` imports
`dev.properties`, the imported value overrides the value in `application.properties`.
The mental model is "inserted after the importer in the document stream", and later
documents override earlier ones. An import can point to properties, YAML, or a config
tree, and the `optional:` prefix works for imports too. Imports also explain how a base
file can pull in environment-specific fragments without making the fragment the highest
priority source in the entire system: an OS environment variable or CLI argument still
overrides both files.

Multi-document files let one physical file contain several logical documents. In YAML,
three hyphens (`---`) separate documents; in `.properties`, `#---` or `!---` separates
them. Documents are processed top to bottom, and later documents override earlier ones.
Activation properties decide whether a document applies:
`spring.config.activate.on-profile` takes a profile expression (or a list of
expressions, at least one of which must match), and
`spring.config.activate.on-cloud-platform` requires a detected cloud platform
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
This is the file-level equivalent of `@Profile`, and it is often the cleanest way to
keep a small environment override next to the defaults it modifies.

Property placeholders use `${name}` or `${name:default}` and are resolved through the
`Environment` when used. The reference recommends canonical kebab-case names in
placeholders, because `${demo.item-price}` can resolve `demo.item-price`,
`demo.itemPrice`, and `DEMO_ITEMPRICE` from the system environment, while
`${demo.itemPrice}` will not consider `demo.item-price`
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Placeholders are evaluated lazily against the current environment; they are not a
license to put secrets in defaults. Remember that `@ConfigurationProperties` does not
evaluate SpEL expressions, unlike `@Value`, because configuration values are
externalized and must be bindable without executing arbitrary expressions
([ConfigurationProperties Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html)).

YAML is hierarchical input that Boot flattens into property keys. A YAML list becomes
keys with `[index]` dereferencers, and the resulting properties can bind to Java `List`
or `Set` objects. YAML support is activated when SnakeYAML is on the classpath, which
starters provide automatically
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
A config tree works in the opposite style: folder and file names under a directory form
the property name, and the file content becomes the value. Importing
`optional:configtree:/etc/config/myapp` exposes files as properties; dot notation in
file names is mapped correctly. This is a natural fit for Kubernetes-mounted secrets
and ConfigMaps, where one file per key is easier to rotate than rewriting a
`.properties` file.

### 2.3 Profiles: selecting configuration and beans

Profiles answer "which parts of the application should exist or apply in this run?"
The Boot reference defines profiles as a way to segregate configuration and make it
available only in certain environments. Any `@Component`, `@Configuration`, or
`@ConfigurationProperties` can be annotated with `@Profile` to limit when it is loaded
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).
Activation comes from `spring.profiles.active`, which can be set in
`application.properties`, as a JVM system property, as an environment variable, or on
the command line (`--spring.profiles.active=dev,hsqldb`). If no profile is active, the
default profile named `default` is enabled; `spring.profiles.default` changes that
name. Both `spring.profiles.active` and `spring.profiles.default` can be used only in
non-profile-specific documents, so putting `spring.profiles.active=prod` inside
`application-prod.properties` or inside a document activated by
`spring.config.activate.on-profile` is invalid
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).
The active-profile property follows normal precedence, so a value in
`application.properties` is replaced by a higher source such as the command line.

Profile names have a validation rule: by default they may contain letters, numbers, or
`-`, `_`, `.`, `+`, `@`, and must start and end with a letter or number.
`spring.profiles.validate=false` relaxes that rule, with all the parsing risk that
implies ([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html);
[Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).
For normal applications, keep profile names short, lowercase, and meaningful.

There are three ways to add profiles, and their ordering differs:

- `spring.profiles.include` adds profiles on top of those from
  `spring.profiles.active`; included profiles are added **before** active profiles.
  It is processed per property source, so the usual complex-type merging rules for
  lists do not apply to it.
- Profile groups give a logical name to several profiles. For example,
  `spring.profiles.group.production[0]=proddb` and
  `spring.profiles.group.production[1]=prodmq` let
  `--spring.profiles.active=production` activate `production`, `proddb`, and `prodmq`
  together. Like `active` and `include`, groups can only be defined in
  non-profile-specific documents.
- Programmatically, `SpringApplication.setAdditionalProfiles(...)` adds profiles
  before the application runs, and `ConfigurableEnvironment` can set active profiles
  directly ([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).

The placement of `@Profile` with `@ConfigurationProperties` deserves attention. If
the properties bean is registered through `@EnableConfigurationProperties`, put
`@Profile` on the `@Configuration` class that carries the
`@EnableConfigurationProperties` annotation. If properties beans are discovered by
`@ConfigurationPropertiesScan`, `@Profile` can be placed on the
`@ConfigurationProperties` class itself
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).

Spring's `@Profile` also accepts expressions. Spring Framework 7.1 documents `!` as
logical NOT, `&` as logical AND, and `|` as logical OR, and warns that `&` and `|`
cannot be mixed without parentheses; `production & us-east | eu-central` is invalid
and must be written as `production & (us-east | eu-central)`
([Bean Definition Profiles](https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html)).
The verified lab uses `dev | default` and `prod & !staging` to prove both positive
selection and negation. Expressions are compact, but they make the condition harder to
see from the profile name alone; test each combination that matters, especially the
"no matching bean" case.

Profiles also affect configuration data. Profile-specific variants of
`application.properties` (or YAML) and files referenced through
`@ConfigurationProperties` are loaded when the matching profile is active
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).
Cloud Native Spring in Action makes the key precedence statement explicit:
profile-specific property files take precedence over non-specific files, so a value in
`application-dev.yml` overrides the same key in `application.yml`
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF p.157). The book also warns
against packaging environment-named profile files with the application as a long-term
strategy: as environments multiply, those groups do not scale, and the 15-Factor
methodology favors external configuration. Its recommended use of profiles is
functionality-oriented feature flags such as `testdata` or `kubernetes`, with
`@ConditionalOnProperty` as a scalable alternative for toggling functionality
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF pp. 154-157). Pro Spring Boot 4
covers the basic mechanics: create `application-dev.properties`, activate the profile
with `spring.profiles.active`, and restrict beans with `@Profile`; it also shows
`@Profile("!prod")` on a configuration class to exclude a bean in production
(Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 2 PDF pp. 65-66). Learning Spring Boot 4
summarizes profiles as named sets of configurations that let an application change
behavior by environment and shows `application-dev.properties` and
`application-test.properties` selected with `-Dspring.profiles.active=test`
(Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 1 PDF p. 42).

### 2.4 Binding internals: from text to typed configuration

`@ConfigurationProperties` is the type-safe configuration mechanism. The annotation
can be placed on a class definition or a `@Bean` method in a `@Configuration` class;
binding either calls setters on a JavaBean or binds constructor parameters when
constructor binding is in use. Unlike `@Value`, SpEL expressions are not evaluated
([ConfigurationProperties Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html)).
The `prefix` (or alias `value`) must be a valid prefix: one or more words separated by
dots, such as `app.notification` or `acme.system.feature`. Two defaults are important
when diagnosing silent mistakes: `ignoreInvalidFields` defaults to `false`, so a value
that cannot be converted to the target type fails binding; `ignoreUnknownFields`
defaults to `true`, so a misspelled key that does not map to a known property is
silently ignored unless you catch it with tests, tooling, or validation
([ConfigurationProperties Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html)).

#### Registration and constructor binding

Constructor-bound classes are not ordinary `@Component` beans. The reference states
that you cannot use constructor binding with beans created by regular Spring
mechanisms such as `@Component`, `@Bean` methods, or `@Import`
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Instead, register the type through `@ConfigurationPropertiesScan` on the application
(scanning starts from the package of the declaring class) or list it explicitly with
`@EnableConfigurationProperties`. Learning Spring Boot 4 gives the record-specific
advice directly: when using records with `@ConfigurationProperties`, do not annotate
the record with `@Component`; register it with `@ConfigurationPropertiesScan` or
`@EnableConfigurationProperties(MyCustomProperties.class)` on the Spring Boot
application class (Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 1 PDF p. 40).
Cloud Native Spring in Action shows both `@ConfigurationPropertiesScan` and the
`@EnableConfigurationProperties` alternative
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF pp. 151-152), and Pro Spring Boot 4
shows a record with `@ConfigurationProperties(prefix = "crm")` plus
`@ConfigurationPropertiesScan` (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 2 PDF p. 63).

Constructor binding has one compiler requirement: the class must be compiled with
`-parameters` so parameter names survive reflection. The Boot Gradle plugin (and the
Maven `spring-boot-starter-parent`) configure this automatically. If a class has a
single parameterized constructor, Boot uses constructor binding; if there are multiple
constructors, annotate the chosen one with `@ConstructorBinding`, or annotate a
constructor with `@Autowired` to opt out of constructor binding. An immutable record
with a single canonical constructor therefore needs no `@ConstructorBinding` annotation,
and the record's components become the bound property names.

`@DefaultValue` is the annotation for defaults on constructor parameters and record
components. The Javadoc says it applies when binding to an immutable property, can be
used with nested properties to force a value to always be bound instead of `null`, and
is used only when the property is not found in any property source; if the property is
present but empty, the default is **not** used. The value may be an array for
collection or array properties, and property placeholders in the default are resolved
before conversion to the target type
([DefaultValue Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/DefaultValue.html)).
That "absent versus present-but-empty" distinction is a common source of production
surprises: `APP_NOTIFICATION_MAX_RETRIES=` in the environment counts as present and
can fail conversion or validation rather than falling back to the default. Spring Boot
4.2 added placeholder resolution in `@DefaultValue`
([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).

#### Relaxed binding rules

Relaxed binding means the property name in a source does not need an exact character
match with the Java property name. The official table uses `firstName` on
`my.main-project.person` as the example:

| Source form | Example | Where it is recommended |
|---|---|---|
| Kebab case | `my.main-project.person.first-name` | `.properties` and YAML files, and the annotation prefix. |
| Camel case | `my.main-project.person.firstName` | Programmatic sources and `.properties`/YAML where already used. |
| Underscore notation | `my.main-project.person.first_name` | Alternative in `.properties` and YAML. |
| Upper-case environment variable | `MY_MAINPROJECT_PERSON_FIRSTNAME` | System environment variables (underscore delimiter, upper case). |

The prefix on `@ConfigurationProperties` itself must be kebab case (lower case,
separated by `-`). The rules differ slightly by source: properties files and YAML
accept camel, kebab, and underscore names; environment variables use upper case with
underscores and remove dashes when converting the canonical name
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Pro Spring Boot 4 expresses the same idea for a `crm` prefix:
`crm.welcome-message`, `crm.welcome_message`, and `crm.WELCOME_MESSAGE` all bind to
the same field (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 2 PDF p.64). In the lab,
`app.notification.welcome_message` and `APP_NOTIFICATION_WELCOME_MESSAGE` both bind
to the record component `welcomeMessage`.

Two special rules matter for complex types:

- **Lists replace.** When a list is configured in more than one place, overriding
  replaces the entire list; it does not append or merge items. If a profile defines a
  one-element list, the result is that one element, even if the base file defined two
  elements ([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
- **Maps merge keys.** Map properties can be drawn from multiple sources; for the same
  key the highest-priority source wins, while keys present only in lower-priority
  sources remain. Environment-variable map keys are lower-cased, but map values keep
  their case: `MY_PROPS_VALUES_KEY=VALUE` produces the entry
  `{"key"="VALUE"}` ([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).

Relaxed binding caches lookups for performance. By default, caching applies only to
immutable property sources; mutable sources can opt in with
`ConfigurationPropertyCaching`. Do not rely on mutating a property source at runtime
and expecting cached bindings to change unless you understand the cache and refresh
mechanism ([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).

#### Conversion, validation, and failure diagnostics

Boot's binder converts textual property values to the declared Java types. `Duration`
is a good example: properties can use a plain long (milliseconds by default) or a
human-readable suffix such as `2s`, and ISO-8601 values also work. The lab binds
`app.notification.timeout` with `@DefaultValue("2s") Duration timeout` and asserts
`Duration.ofSeconds(2)` when no value is supplied. Conversion failures are binding
errors; they fail startup because `ignoreInvalidFields` defaults to `false`.

Validation is separate from type conversion. Boot attempts to validate
`@ConfigurationProperties` classes whenever they are annotated with Spring's
`@Validated`. You can put Jakarta Bean Validation constraints (`@NotBlank`, `@Min`,
`@Max`, and so on) directly on the class's fields or record components, provided a
compliant JSR-303 implementation is on the classpath; `spring-boot-starter-validation`
brings Hibernate Validator. You can also trigger validation by annotating the `@Bean`
method that creates the properties object with `@Validated`, and you must annotate a
nested field or component with `@Valid` to cascade validation into nested properties
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Boot's validation reference adds that bean validation support is available as soon as
a JSR-303 implementation such as Hibernate Validator is on the classpath
([Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html)).

Validation failures have a specific exception shape worth knowing during incident
response. Binding a `@ConfigurationProperties` bean creates a
`ConfigurationPropertiesBindException`; its cause chain contains a `BindException`
and, for constraint violations, a `BindValidationException`. The Javadoc describes
`BindValidationException` as the error thrown when validation fails during a bind
operation and exposes the validation errors through `getValidationErrors()`
([BindValidationException Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/validation/BindValidationException.html)).
In the verified lab, invalid values fail startup with the root cause message
`Binding validation errors on app.notification` and field errors for `welcomeMessage`,
`maxRetries`, and `backoffMs`. The top-level log line often shows only "Could not bind
properties"; when diagnosing a failure, inspect the full cause chain, or write a test
that asserts the root cause, rather than relying on the first line of the stack trace.

#### Configuration metadata

The `spring-boot-configuration-processor` artifact provides a Java annotation
processor that runs during compilation and generates configuration metadata for
`@ConfigurationProperties` types. With Gradle, declare it in the `annotationProcessor`
configuration:

```kotlin
annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
```

The processor picks up classes and methods annotated with `@ConfigurationProperties`
(and classes annotated with `@ConfigurationPropertiesSource`) and generates properties
based on constructor parameters for single-constructor/`@ConstructorBinding` classes or
getters/setters for JavaBean binding. Javadoc on fields populates the `description`
attribute; for records, component descriptions must be supplied through class-level
`@param` Javadoc tags because records have no explicit instance fields. The processor
automatically treats inner classes as nested properties, and default values are
extracted only when the source is being compiled and the default can be determined
statically ([Annotation Processor](https://docs.spring.io/spring-boot/4.2/specification/configuration-metadata/annotation-processor.html)).
Cloud Native Spring in Action notes that the generated file is
`META-INF/spring-configuration-metadata.json` and that IDEs use it to show
descriptions, autocompletion, and type checks
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF p.152). The lab's
`ConfigurationMetadataTest` verifies that the generated JSON contains
`app.notification.welcome-message` with the `user-facing greeting` description and the
nested `app.notification.retry.backoff-ms` property.

### 2.5 `@ConfigurationProperties` versus `@Value`

`@Value` is a core container feature for injecting a single property or SpEL
expression. `@ConfigurationProperties` is designed for groups of related properties.
The official comparison table is short and decisive: relaxed binding is supported by
`@ConfigurationProperties` and only limited by `@Value`; metadata support exists for
`@ConfigurationProperties` but not for `@Value`; SpEL evaluation is available in
`@Value` but not in `@ConfigurationProperties`
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
If you do use `@Value`, refer to property names in canonical kebab-case form so the
same relaxed-binding logic can resolve environment variables and alternative spellings.

Cloud Native Spring in Action shows the trade-off through three access paths:
`Environment.getProperty("server.port")`, `@Value("${server.port}")` on a field, and a
typed bean annotated with `@ConfigurationProperties`. It recommends the typed bean
because the property key is no longer hardcoded in multiple places, and the Spring team
recommends the same approach
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF pp. 150-151). Spring Start Here
shows the `@Value` style in a `PaymentsProxy` component:
`@Value("${name.service.url}") private String paymentsServiceUrl;` with a comment that
the URL comes from the properties file (Book: Spring Start Here, 2021, Ch. 11 PDF
p. 278). That style is fine for a single value, especially in a small example. It
becomes fragile when twenty related settings are injected into five classes: the keys
are duplicated, there is no central validation, and no metadata tells an operator
which values are legal.

A practical rule is: use `@ConfigurationProperties` for any prefix that represents a
feature or subsystem, and use `@Value` only for isolated, genuinely one-off values
(and never for secrets that would be better represented in a validated configuration
group). Keep configuration classes focused on configuration rather than business
logic; injecting repositories or services into a properties class makes the
configuration object harder to test and can introduce early-initialization cycles.

## 3. Modern usage (Java 25 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

The verified module uses the Boot 4.2.1 BOM, Java 25 toolchain, the core starter, the
validation starter, the configuration processor, and the validation test companion
([Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
[Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)):

```kotlin
// code/java-configuration-and-profiles/build.gradle.kts (excerpt)
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

The application class opts into scanning for `@ConfigurationProperties` types:

```java
// code/java-configuration-and-profiles/src/main/java/bible/config/ConfigLabApplication.java (excerpt)
@SpringBootApplication
@ConfigurationPropertiesScan
public class ConfigLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigLabApplication.class, args);
    }
}
```

#### A validated, nested configuration record

The record below is the center of the lab. It deliberately combines defaults, relaxed
name binding, a list, a map, a `Duration`, a nested record, and Bean Validation:

```java
// code/java-configuration-and-profiles/src/main/java/bible/config/NotificationProperties.java (excerpt)
@ConfigurationProperties(prefix = "app.notification")
@Validated
public record NotificationProperties(
        @DefaultValue("true") boolean enabled,
        @NotBlank String welcomeMessage,
        @Min(1) @Max(10) @DefaultValue("3") int maxRetries,
        @DefaultValue("2s") Duration timeout,
        @DefaultValue("email") List<String> channels,
        Map<String, String> headers,
        @Valid Retry retry) {

    /** Retry backoff settings. */
    public record Retry(
            @Min(100) @DefaultValue("500") long backoffMs,
            @DecimalMin("1.0") @DefaultValue("1.5") double multiplier) {
    }
}
```

The class-level Javadoc `@param` tags are not decoration: the annotation processor
reads them into the generated metadata descriptions for the record components
([Annotation Processor](https://docs.spring.io/spring-boot/4.2/specification/configuration-metadata/annotation-processor.html)).
`@DefaultValue` supplies values only when the key is absent, `@NotBlank` rejects a
missing or empty welcome message, `@Min(1) @Max(10)` bounds retries, and `@Valid` on
`retry` cascades validation to `backoffMs` and `multiplier`. The nested `Retry` record
is automatically a nested property group; in the generated metadata its properties are
flattened to `app.notification.retry.backoff-ms` and
`app.notification.retry.multiplier`.

#### Profile-selected beans

Profile selection is tested separately from property binding so failures have one
cause. `AuditConfiguration` declares two alternative `AuditSink` beans:

```java
// code/java-configuration-and-profiles/src/main/java/bible/config/AuditConfiguration.java (excerpt)
@Configuration(proxyBeanMethods = false)
public class AuditConfiguration {

    @Bean
    @Profile("dev | default")
    AuditSink consoleAuditSink() {
        return new AuditSink("console");
    }

    @Bean
    @Profile("prod & !staging")
    AuditSink durableAuditSink() {
        return new AuditSink("durable");
    }
}
```

`dev | default` selects the console sink in development or when no profile is active;
`prod & !staging` selects the durable sink in production unless the `staging` profile is
also active. The expressions follow Spring Framework's profile expression rules
([Bean Definition Profiles](https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html)),
and `@Profile` is placed on the bean methods because this is an ordinary
`@Configuration` class, not a scanned properties class
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).
The fourth test case activates `prod` and `staging` together and asserts that **no**
`AuditSink` exists, proving the negation rather than only the happy path.

#### Config data files and a profile group

Three packaged property files demonstrate defaults, profile-specific override, map
merging, and a profile group:

```properties
# code/java-configuration-and-profiles/src/main/resources/application.properties
spring.application.name=config-lab
app.notification.welcome-message=Hello from packaged base
app.notification.max-retries=2
app.notification.channels=email,webhook
app.notification.headers.team=core
app.notification.retry.backoff-ms=400
app.notification.retry.multiplier=1.5
spring.profiles.group.production[0]=prod
spring.profiles.group.production[1]=metrics
```

```properties
# code/java-configuration-and-profiles/src/main/resources/application-prod.properties
app.notification.welcome-message=Hello from prod
app.notification.max-retries=4
```

```properties
# code/java-configuration-and-profiles/src/main/resources/application-metrics.properties
app.notification.headers.metrics-enabled=true
```

Activating `production` expands to `production`, `prod`, and `metrics` through the
profile group; this is the documented group behavior where one logical profile name
activates several profiles in one switch
([Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html)).
`application-prod.properties` overrides the welcome message and retry count from the
packaged base file, while `application-metrics.properties` adds a new map key. Because
maps merge keys and only conflicting keys are replaced, the final `headers` map contains
both `team=core` from the base file and `metrics-enabled=true` from the metrics profile
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
If `channels` had been overridden in a profile, it would have replaced the whole list,
not appended to it.

#### Testing the binding contract

`ApplicationContextRunner` is Boot's non-web runner for isolated contexts
([ApplicationContextRunner Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html)).
The binding test registers only `NotificationProperties` through
`@EnableConfigurationProperties`, then drives it with test properties:

```java
// code/java-configuration-and-profiles/src/test/java/bible/config/NotificationPropertiesBindingTest.java (excerpt)
private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withUserConfiguration(PropertiesTestConfiguration.class);

@Test
void bindsDefaultsAndRelaxedNames() {
    runner.withPropertyValues(
                    "app.notification.welcome_message=Hello from relaxed names",
                    "app.notification.max_retries=5",
                    "app.notification.channels=email,webhook",
                    "app.notification.headers.team=core",
                    "app.notification.retry.backoff-ms=750",
                    "app.notification.retry.multiplier=2.0")
            .run(context -> {
                assertThat(context).hasNotFailed();
                NotificationProperties properties = context.getBean(NotificationProperties.class);
                assertThat(properties.enabled()).isTrue();
                assertThat(properties.welcomeMessage()).isEqualTo("Hello from relaxed names");
                assertThat(properties.maxRetries()).isEqualTo(5);
                assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(2));
                assertThat(properties.channels()).containsExactly("email", "webhook");
                assertThat(properties.headers()).containsExactlyEntriesOf(Map.of("team", "core"));
                assertThat(properties.retry().backoffMs()).isEqualTo(750);
                assertThat(properties.retry().multiplier()).isEqualTo(2.0);
            });
}

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(NotificationProperties.class)
static class PropertiesTestConfiguration {
}
```

The second test simulates environment-variable style names without mutating the real
process environment. It replaces the test context's `systemEnvironment` property
source with a `SystemEnvironmentPropertySource` backed by a map containing
`APP_NOTIFICATION_WELCOME_MESSAGE`, `APP_NOTIFICATION_MAX_RETRIES`, and
`APP_NOTIFICATION_HEADERS_TEAM`, then adds a higher-priority test property for the
welcome message. The test asserts that env-var names bind through relaxed rules, the
map key is lower-cased to `team`, and the test property source overrides the
environment value. This is deterministic and safe in parallel test runs; mutating
`System.getenv()` is not portable and can leak between tests. Replacing a simulated
source is a lab technique, while the real precedence rule comes from the official
property-source order
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).

The third test supplies an empty welcome message, `max-retries=20`, and
`backoff-ms=50`. It asserts that the context fails and that the root cause is
`BindValidationException` with `Binding validation errors on app.notification` and
field errors for `welcomeMessage`, `maxRetries`, and `backoffMs`. That single test
covers empty-string validation, range validation, nested validation cascading, and the
exception chain operators see in logs.

Profile selection uses the same runner with `withInitializer` to set active profiles on
the test environment: default (no active profile) and `dev` select `console`; `prod`
selects `durable`; and `prod,staging` contains no `AuditSink`. Setting profiles through
the initializer avoids ambiguity about when a `spring.profiles.active` property is
processed in an isolated test context, and lets each case assert the exact bean set.

#### Testing real config-data loading and precedence

For the end-to-end config-data case, the lab uses a real `SpringApplicationBuilder`
with `WebApplicationType.NONE` so the full Boot config-data lifecycle runs without
starting a web server:

```java
// code/java-configuration-and-profiles/src/test/java/bible/config/ConfigDataAndPrecedenceTest.java (excerpt)
class ConfigDataAndPrecedenceTest {

    @Test
    void profileGroupLoadsProfileFilesAndCommandLineOverridesThem() {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(ConfigLabApplication.class)
                .web(WebApplicationType.NONE)
                .properties(
                        "spring.main.banner-mode=off",
                        "logging.level.root=WARN",
                        "app.notification.welcome-message=Hello from default properties")
                .run("--spring.profiles.active=production", "--app.notification.max-retries=9")) {
            assertThat(context.getEnvironment().getActiveProfiles())
                    .containsExactlyInAnyOrder("production", "prod", "metrics");

            NotificationProperties properties = context.getBean(NotificationProperties.class);
            assertThat(properties.welcomeMessage()).isEqualTo("Hello from prod");
            assertThat(properties.maxRetries()).isEqualTo(9);
            assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(2));
            assertThat(properties.channels()).containsExactly("email", "webhook");
            assertThat(properties.headers())
                    .containsEntry("team", "core")
                    .containsEntry("metrics-enabled", "true");
            assertThat(context.getBean(AuditSink.class).name()).isEqualTo("durable");
        }
    }
}
```

This one test proves four precedence facts at once. `app.notification.welcome-message`
in `.properties(...)` is a default property, so both the packaged base property file and
`application-prod.properties` override it. `application-prod.properties` overrides the
packaged `application.properties`. A command-line argument,
`--app.notification.max-retries=9`, overrides the profile file value of 4. The
profile-specific metrics file adds a map key without removing the base key. The test
also proves that the profile group activates both secondary profiles and that the
durable audit sink is selected under `prod`.

For lighter config-file tests, Boot provides
`ConfigDataApplicationContextInitializer`, which loads `application.properties` without
`@SpringBootTest`. The reference warns that the initializer alone does not provide
`@Value("${...}")` injection; its only job is loading config data into the
`Environment`. You need a `PropertySourcesPlaceholderConfigurer` or `@SpringBootTest` for
`@Value` support ([Test Utilities](https://docs.spring.io/spring-boot/4.2/reference/testing/test-utilities.html)).
`TestPropertyValues` is the utility for quickly adding properties to a
`ConfigurableEnvironment` or `ConfigurableApplicationContext`. The lab uses the full
builder for profile groups and command-line overrides because those depend on the
normal `SpringApplication` startup path; using the right harness for each behavior makes
the test intent clear.

Finally, `ConfigurationMetadataTest` reads
`META-INF/spring-configuration-metadata.json` from the test runtime classpath and
asserts that the generated file includes `app.notification.welcome-message`, its
`user-facing greeting` description, and `app.notification.retry.backoff-ms`. The
metadata is generated during `compileJava` by the annotation processor, so this test
catches removal of the processor dependency or of the record's Javadoc `@param` tags.

## 4. What changed, deprecated, or removed

Configuration is one of the areas most affected by Spring Boot 4.0's modularization and
by 4.2's binding refinements. If you upgrade from Boot 3.x, check the following items
before debugging application code.

| Area | Change in Boot 4.0 / 4.2 | What to do |
|---|---|---|
| Renamed/removed properties | Boot 4.0 renamed or removed configuration properties; the migration guide expects updates to `application.properties` / `application.yml`. | Add `runtimeOnly("org.springframework.boot:spring-boot-properties-migrator")` temporarily, read startup diagnostics, migrate keys, then remove the migrator. In 4.2 the migrator can be configured to fail on errors or warnings via `spring.properties.migrator.fail` (default `never`). |
| `EnvironmentPostProcessor` package | Moved from `org.springframework.boot.env` to `org.springframework.boot`. The old form was deprecated in 4.0, and Boot 4.2 removes APIs that were deprecated in 4.0. | Update imports and `spring.factories` registrations to `org.springframework.boot.EnvironmentPostProcessor` for a Boot 4.2 target. |
| Validation starters | Boot 4 separates `spring-boot-starter-validation` and its test companion `spring-boot-starter-validation-test`; test starter companions bring `spring-boot-starter-test` transitively. | Declare the technology starter under test; do not rely on the old monolithic test starter alone. |
| `@PropertyMapping` | Moved from `org.springframework.boot.test.autoconfigure.properties` to `org.springframework.boot.test.context`; the `skip` enum type moved too. | Update test infrastructure imports. |
| `@DefaultValue` | Boot 4.2 resolves property placeholders in default values during binding. | You can use placeholders in defaults, but remember defaults apply only when a property is absent. |
| Sets and Maps in Boot properties | Boot 4.2 ships configuration properties using the binder's Set/Map implementations, preserving configuration-file order consistently. | Recheck code that relied on the previous raw Set/Map iteration order. |
| `SPRING_APPLICATION_JSON` empty values | Boot 4.2 maps `null`, empty objects, and empty arrays in `SPRING_APPLICATION_JSON` to empty strings, consistent with YAML. | Adjust parsers/tests that expected an exception or a non-string representation. |
| Property encryption | Boot still provides no built-in property-value encryption; it provides `EnvironmentPostProcessor` hooks and integration points such as Spring Cloud Vault. | Use a secret manager or vault, not a home-grown encryption scheme, and keep secrets out of git. |

Sources for the table: the Boot 4.0 migration guide's Configuration Properties
Migration, Test Code, Starters, and `EnvironmentPostProcessor` sections
([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide));
Boot 4.2 release notes for placeholders in `@DefaultValue`, migrator fail support,
Set/Map harmonization, and `SPRING_APPLICATION_JSON`
([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes));
the 4.2 application properties appendix for `spring.properties.migrator.fail` and the
`spring.profiles.*` / `spring.config.*` keys
([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html));
and the externalized configuration reference for encryption hooks and config data
behavior ([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).

Do not confuse the properties migrator with a permanent feature. It analyzes the
environment and prints diagnostics at startup and can temporarily migrate properties at
runtime, but the migration guide explicitly says to remove it once migration is done
([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
It buys time to find renamed keys; it is not a substitute for updating configuration
and tests. Boot 4.2's `spring.properties.migrator.fail` can make migration debt fail
startup instead of scrolling past as a warning; choose a strict setting in CI after the
initial migration pass.

The persistence of these changes across patch releases matters for this book's pinned
line: Java 25, Spring Framework 7.1.1, and Spring Boot 4.2.1. The configuration
mechanics in this chapter are documented for the `/4.2/` reference; the Boot 4.0
migration guide explains why older imports and starter names may fail to resolve. When
upgrading another application, consult the migration guide and the Boot configuration
changelog rather than copying old property names from memory
([Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)).

## 5. Alternatives and trade-offs

There is no single "right" configuration mechanism for every key. The useful question
is how many related values a feature needs, who owns them, how often they change, and
how costly a wrong value is.

### `@ConfigurationProperties` vs `@Value` vs `Environment`

`@ConfigurationProperties` wins when a feature has a prefix with several related keys,
when values need types or validation, or when other teams and operators need metadata
for autocompletion and documentation. It gives one object to inject, one place to
validate, and one class to test. Its costs are an extra class, a registration step, and
a need to keep the class aligned with the prefix. `@Value` wins for one isolated value,
especially a framework-style value with a SpEL expression; its costs are duplicated
keys, limited relaxed binding, and no generated metadata. `Environment.getProperty`
wins when code must inspect values dynamically or enumerate sources, such as a
configuration diagnostic or a library that cannot know its keys at compile time; its
cost is untyped strings and scattering key names through code. Cloud Native Spring in
Action's comparison is a good default: `Environment` and `@Value` still hardcode the
property key, while `@ConfigurationProperties` moves configuration into a dedicated
bean and is recommended by the Spring team
(Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF pp. 150-151).

### Profiles vs conditional properties vs separate builds

Profiles are simple and built in. They can select whole configuration files and whole
beans with one activation switch, and they are easy to understand in a small
application. The cost is that profiles are ambient: every bean and every file in the
process sees the active profile, conditions can overlap, and environment-named profiles
(`dev`, `test`, `prod`) tend to multiply. Cloud Native Spring in Action recommends
using profiles for feature-flag-style groups of beans, named for functionality such as
`testdata` or `kubernetes`, and using custom properties with
`@ConditionalOnProperty` for functionality that should be toggled independently of the
deployment environment (Book: Cloud Native Spring in Action, 2023, Ch. 4 PDF
pp. 154-157). Use profile-specific files for infrastructure defaults that genuinely
vary by environment; prefer `@ConditionalOnProperty` or explicit strategy beans for
business variants. Separate builds per environment amplify the problem because the
artifact stops being immutable and promotion between environments becomes a rebuild,
not a configuration change.

### YAML vs properties vs config trees

Properties files are flat, explicit, and easy to diff; they also accept relaxed names
and comma-separated lists. YAML is hierarchical and reads well for nested groups, but
it flattens to the same property keys and introduces indentation and type-coercion
pitfalls. The Boot reference recommends one format for the entire application and
notes that `.properties` wins if both formats exist in the same location
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Pick the format your team can review safely; do not mix them casually in one service.
Config trees are a third format, not a replacement for the first two: one file per key
fits Kubernetes ConfigMaps/Secrets and rotation workflows, and `spring.config.import`
with `configtree:` exposes those files as properties
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
The cost is many small files and file-system assumptions, which are fine inside a
container but awkward for local development unless documented.

### Files and environment variables vs external configuration services

Packaged files plus environment variables are the simplest deployment model: no extra
network hop, no additional service to operate, and configuration travels with the
artifact as defaults. For many teams this is enough, and it keeps failure modes local.
Centralized configuration services or secret managers add runtime flexibility, audit
trails, centralized rotation, and environment-independent artifacts. They also add a
network dependency at startup, a new authentication path, more failure modes, and a
place where a mistake affects many services. Spring Boot provides extension hooks for
modifying the `Environment` before startup and integrates conceptually with solutions
such as Spring Cloud Vault, but it does not provide built-in property encryption
([Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html)).
Choose an external service when rotation, audit, or scale justify operating it; do not
build one into a small application just because the pattern exists.

### Startup binding vs runtime refresh

`@ConfigurationProperties` and `@Value` are normally bound during startup. Changing a
file or environment variable of a running JVM does not retroactively update existing
beans. Restart or an explicit refresh mechanism is required, and refresh support has
its own scope and lifecycle caveats depending on the component. Treat configuration
as a startup input unless you deliberately design for dynamic refresh, and make the
rollout and rollback steps explicit: update the source, restart or refresh, verify the
actuator/health surface and logs, and keep the previous value ready for rollback.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| A group of related settings for one feature or integration | A validated `@ConfigurationProperties` record/class with a descriptive prefix | Dozens of scattered `@Value` fields and duplicated keys. |
| A single isolated value, or a value needing SpEL evaluation | `@Value` in canonical kebab-case form | Using `@Value` for a large nested group; `@ConfigurationProperties` does not evaluate SpEL. |
| Missing or invalid critical configuration | Fail fast at startup with `@NotBlank`, `@Min`, etc., and a startup test | Silent defaults that hide a bad deployment, or logging a secret while failing. |
| Environment-specific infrastructure defaults | Profile-specific property files with the same keys; profile groups for related profiles | Environment-named `@Profile` conditions on core business beans, or profile files layered into an unmanageable matrix. |
| Toggling a feature independent of environment | Explicit property plus `@ConditionalOnProperty` or strategy bean | Encoding every customer or feature variant as a profile. |
| Secrets in production | External secret manager or mounted config tree/secret volume, injected as environment or files | Committing secrets to YAML/properties, using `@DefaultValue` for secrets, or exposing unrestricted actuator `env`/`configprops`. |
| Complex nested or indexed configuration | Typed record with nested records, `List`, `Map`, `Duration`; document defaults with Javadoc | Blindly assuming lists merge across profiles; remember lists are replaced wholesale. |
| Centralized dynamic configuration across many services | External config service or vault with a clear ownership, rotation, and startup-failure plan | Adding a network dependency with no fallback or ownership; expecting Boot to refresh arbitrary beans automatically. |
| Build-tool and IDE support for custom keys | `spring-boot-configuration-processor` and Javadoc `@param`/field comments | Shipping undocumented keys that operators must discover by trial and error. |

## 7. Production checklist

- [ ] **Every configuration group is typed.** Related keys live in a
  `@ConfigurationProperties` bean with a clear prefix and a single naming style
  (lower-case kebab-case is the safest canonical form).
- [ ] **Every required key is validated.** Use `@Validated` plus Jakarta constraints
  and `@Valid` on nested groups; test at least one invalid startup.
- [ ] **Defaults are safe and documented.** Prefer non-secret safe defaults; remember
  `@DefaultValue` applies only when the property is absent, not when it is present and
  empty.
- [ ] **Secrets never live in git or defaults.** Load secrets from a secret manager,
  mounted secret files/config trees, or environment injection; never log their values
  or return them from health endpoints.
- [ ] **Profile activation is explicit and small.** Keep profile count low; put
  `spring.profiles.active/default/include/group` only in non-profile-specific
  documents; test each profile combination that selects or excludes a bean.
- [ ] **Precedence is understood.** Verify the effective source of critical keys with
  a startup test or with restricted actuator `env`/`configprops`; do not rely on a
  remembered ordering.
- [ ] **External config is intentional.** Decide whether you need `spring.config.location`
  (replace) or `spring.config.additional-location` (add), and use `optional:` only for
  locations that are truly optional; avoid making every missing location silent with
  `spring.config.on-not-found=ignore` unless that is deliberate.
- [ ] **Secrets and sensitive actuator endpoints are protected.** Restrict exposure,
  authentication, and sanitization of `env`, `configprops`, and any config-related
  health/details endpoints; review diagnostics before enabling them in production.
- [ ] **Config changes have a rollout and rollback plan.** Know whether a change needs
  a restart, which instances pick it up, how you will verify the effective value, and
  how you will revert it.
- [ ] **Tests cover defaults, overrides, profiles, invalid input, and metadata.** Run
  them on the pinned Java 25 toolchain and Boot 4.2.1 BOM; do not depend on the real
  machine's environment variables or external network.
- [ ] **Migration debt is visible.** If migrating from Boot 3.x, run the properties
  migrator in a controlled pass, remove it after migration, and check renamed keys in
  CI with `spring.properties.migrator.fail` if desired.
- [ ] **Configuration is observed without leaking secrets.** Log the active profiles and
  effective safe values at startup if useful; include configuration failures in
  alerting/runbooks, and mask credentials in logs and error reports.

## 8. Pitfalls

1. **Silent unknown-property mistakes.** `ignoreUnknownFields` defaults to `true`, so
   `app.notification.max-retires` (typo) does not fail binding; the field keeps its
   default or stays null. Use metadata, tests that assert bound values, and validation
   on required fields. If a prefix must reject unknown keys, consider controlling the
   binding configuration deliberately and testing it; do not rely on startup to catch
   a typo.
2. **Empty string defeats `@DefaultValue`.** A property present with an empty value is
   still found in the environment, so the default is not used. In the lab, an empty
   welcome message fails `@NotBlank`; an empty numeric value fails conversion. Treat
   empty environment variables from deployment manifests as a common cause of startup
   failures, and remove the variable rather than setting it to empty if you want the
   default.
3. **Assuming lists merge across profiles.** Lists replace the entire value when
   defined in a higher-priority source or profile; maps merge keys. A profile that
   redefines one channel silently drops the rest unless it repeats the whole list.
   Test profile overrides of list-valued properties explicitly.
4. **Environment-variable map keys change case.** Only the environment variable name
   is lower-cased when binding map keys; the value keeps its case. If application code
   looks up `headers.get("Team")` after setting `APP_NOTIFICATION_HEADERS_TEAM`, it
   will miss the lower-cased `team` key. Prefer canonical lower-case keys and document
   map-key normalization.
5. **Putting `@Profile` in the wrong place.** With `@EnableConfigurationProperties`,
   put `@Profile` on the `@Configuration` class carrying the annotation; with
   `@ConfigurationPropertiesScan`, put it on the properties class. A profile on a record
   that is manually enabled from a non-profile configuration may not do what you
   expect.
6. **Profile activation inside a profile-specific document.** `spring.profiles.active`,
   `spring.profiles.default`, `spring.profiles.include`, and profile groups are only
   valid in non-profile-specific documents. Putting them inside an
   `application-prod.properties` or a document guarded by
   `spring.config.activate.on-profile` is invalid. Keep activation controls in the base
   document, environment, JVM flags, or command line.
7. **Profile explosion and environment coupling.** Naming profiles after every
   environment and attaching them to business beans makes the bean graph depend on
   deployment topology, and adding staging later forces source changes. Use profiles
   for infrastructure and genuinely conditional bean groups; use `@ConditionalOnProperty`
   or strategy beans for feature variants.
8. **Secret leakage through configuration surfaces.** Secrets committed to git,
   printed in startup logs, returned by unrestricted actuator endpoints, or included in
   exception messages are compromised. Use a dedicated secret source, restrict actuator
   exposure and authentication, configure sanitization carefully, and never put a secret
   in `@DefaultValue` or in a test fixture that is committed.
9. **Expecting hot reload of arbitrary beans.** Binding happens at startup; editing an
   external file or environment variable of a running JVM does not automatically update
   a `@ConfigurationProperties` bean or an `@Value` field. Plan restart or an explicit
   refresh mechanism, and verify the actual effective value after deployment.
10. **Hiding missing imports and locations with `optional:` everywhere.** The
    `optional:` prefix and `spring.config.on-not-found=ignore` are useful, but making
    every file optional can hide a missing production configuration file until a
    runtime feature fails. Make required files required, fail at startup, and reserve
    `optional:` for truly optional overlays.
11. **Reading only the top of a binding exception.** Logs often show
    `ConfigurationPropertiesBindException: Could not bind properties...`; the useful
    field errors are deeper in the cause chain (`BindException` ->
    `BindValidationException`). When diagnosing, search for the root cause and field
    errors; when automating, assert the root cause in a test so regressions fail clearly.
12. **Testing against real environment variables or external config directories.**
    Real env vars leak between tests, external directories differ on developer
    machines, and parallel tests can race. Use `ApplicationContextRunner` with isolated
    property sources, simulate environment-style maps when needed, set profiles through
    the environment/initializer, and use the full `SpringApplicationBuilder` only for
    lifecycle behaviors such as config-data loading, profile groups, and CLI overrides.

## 9. Verified example

Path: `code/java-configuration-and-profiles/`

Main files:

- `src/main/java/bible/config/ConfigLabApplication.java` —
  `@SpringBootApplication` plus `@ConfigurationPropertiesScan`.
- `src/main/java/bible/config/NotificationProperties.java` — immutable record bound
  from `app.notification`; nested `Retry` record; `@Validated`; `@NotBlank`,
  `@Min`, `@Max`, `@DecimalMin`, `@Valid`; `@DefaultValue` for `enabled`,
  `maxRetries`, `timeout`, `channels`, and nested retry defaults; `List<String>`
  channels and `Map<String, String>` headers.
- `src/main/java/bible/config/AuditConfiguration.java` — `@Configuration` with
  `@Profile("dev | default")` console sink and `@Profile("prod & !staging")`
  durable sink.
- `src/main/java/bible/config/AuditSink.java` — `record AuditSink(String name)`.
- `src/main/resources/application.properties` — base defaults, list, map, nested
  retry values, and the `production` profile group (`prod`, `metrics`).
- `src/main/resources/application-prod.properties` — overrides welcome message and
  retry count.
- `src/main/resources/application-metrics.properties` — adds
  `app.notification.headers.metrics-enabled=true`.
- `build.gradle.kts` — Boot 4.2.1 BOM, Java 25 toolchain, core and validation
  starters, configuration processor, test and validation-test starters.

Tests (9 total, all deterministic, no network, no real environment mutation):

1. `bindsDefaultsAndRelaxedNames` — verifies `enabled=true`, `timeout=PT2S`, list
   binding, map binding, nested retry values, and relaxed names
   (`welcome_message`, `max_retries`).
2. `bindsEnvironmentStyleNamesAndTestPropertiesOverrideThem` — replaces the test
   `systemEnvironment` property source with env-style names; verifies relaxed
   env binding, lower-cased map key, and higher-priority test property override.
3. `failsStartupWhenValidationFails` — invalid welcome message, max retries, and
   nested backoff fail startup; root cause is `BindValidationException` with all
   three field errors.
4. `defaultProfileSelectsConsoleAuditSink` — no active profile selects `console`.
5. `devProfileSelectsConsoleAuditSink` — `dev` selects `console`.
6. `prodProfileSelectsDurableAuditSink` — `prod` selects `durable`.
7. `stagingProfileDisablesDurableAuditSink` — `prod,staging` contains no
   `AuditSink`.
8. `profileGroupLoadsProfileFilesAndCommandLineOverridesThem` — full non-web Boot
   application with `production` active: group expands to `production`, `prod`,
   `metrics`; profile file overrides base file; CLI overrides profile file; map
   merges base and metrics keys; durable sink is selected.
9. `annotationProcessorWritesPropertyMetadata` — generated
   `META-INF/spring-configuration-metadata.json` contains
   `app.notification.welcome-message` with the `user-facing greeting` description
   and the nested `app.notification.retry.backoff-ms` property.

Build (run on 2026-12-22 with the Java 25 toolchain and Gradle 9.9.4; counts checked
in the JUnit XML reports):

```bash
cd code/java-configuration-and-profiles
./gradlew clean build --console=plain    # BUILD SUCCESSFUL — 9 tests, 0 failures
```

The generated metadata contains two groups (`app.notification` and
`app.notification.retry`) and nine properties. Top-level descriptions come from the
record's class-level `@param` Javadoc tags; the nested `Retry` record currently yields
correct names, types, and defaults but empty descriptions in the generated JSON because
it has no `@param` tags. That is a useful demonstration of the processor rule: record
component descriptions require class-level `@param` Javadoc on the record that declares
them. Add `@param backoffMs` and `@param multiplier` to the nested record if IDE
completion descriptions matter.

This example proves the core mechanics but is intentionally a lab, not a production
configuration platform. It uses packaged `.properties` files rather than external
`spring.config.location`, YAML, imports, config trees, or a secret manager; those
mechanisms are described in the deep dive and should be added with tests appropriate
to the deployment environment. It also does not implement runtime refresh; restart
semantics remain the default.

## 10. Self-check

1. List the property-source precedence order from lowest to highest in Spring Boot 4.2,
   and explain where command-line arguments, OS environment variables, JVM system
   properties, and test properties sit.
2. Why is `@PropertySource` a poor place for `logging.*` and `spring.main.*`?
3. What is the precedence order of config data files inside and outside the JAR, and
   what happens when both `.properties` and YAML files exist in the same location?
4. What is the difference between `spring.config.location` and
   `spring.config.additional-location`? What does `optional:` change?
5. How does `spring.config.import` affect precedence, and how many times is an import
   processed?
6. How do multi-document files activate a document, and what is the rule for
   `spring.profiles.active` inside a profile-specific document?
7. Compare `spring.profiles.active`, `spring.profiles.include`, and profile groups:
   which order do included profiles use, and where can each be declared?
8. When `@EnableConfigurationProperties` is used, where must `@Profile` go, and what
   changes when properties are discovered by `@ConfigurationPropertiesScan`?
9. What are the relaxed binding formats for a property such as `firstName` in files,
   environment variables, and system properties? What rule applies to the annotation
   prefix?
10. How do lists and maps behave when defined in multiple property sources or
    profiles?
11. When does `@DefaultValue` apply, and what happens when a property exists with an
    empty value?
12. How does constructor binding differ from JavaBean binding, and why must a
    constructor-bound class be compiled with `-parameters`?
13. What makes `@Validated` trigger config validation, how does `@Valid` change nested
    validation, and what exception chain appears when validation fails?
14. What does `spring-boot-configuration-processor` add, where does it write metadata,
    and how do records provide property descriptions?
15. What is the main difference between `@ConfigurationProperties` and `@Value` with
    respect to relaxed binding, metadata, and SpEL?
16. Which Boot 4.0/4.2 changes affect configuration properties, validation test
    starters, `EnvironmentPostProcessor`, `@DefaultValue`, and the properties migrator?
17. Why can testing with real environment variables produce flaky tests, and how does
    the lab avoid that?
18. How do `env` and `configprops` help diagnose unexpected values, and what security
    controls must surround them in production?

### Practice exercises

1. Add an external `application-prod.properties` location test using
   `spring.config.additional-location` and `SpringApplicationBuilder`. Prove that the
   external file overrides the packaged profile file while a command-line argument
   still wins.
2. Convert the notification settings to YAML, including a list and nested retry group,
   and write a test showing that YAML list syntax replaces the whole list when a
   profile overrides it.
3. Add a custom `@ConfigurationPropertiesBinding` converter for a small value type
   (for example `Channel`), keep the bean method static, and test relaxed input values.
4. Add `@param` descriptions to the nested `Retry` record, assert them in
   `ConfigurationMetadataTest`, and verify the generated JSON in the build output.
5. Design a safe configuration rollout for a service that reads a database password:
   choose the secret source, profile strategy, validation rules, actuator exposure,
   restart/refresh plan, and rollback check. Write the decision as an ADR.

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2: Externalized Configuration](https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html) | official | PropertySource order; config data; imports; activation; placeholders; YAML; config tree; binding; relaxed binding; merging; validation; `@Value` comparison; encryption; `env`/`configprops` | 2026-12-22 |
| 2 | [Spring Boot 4.2: Profiles](https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html) | official | `@Profile` placement; active/default; name rules; include; groups; programmatic profiles; profile-specific files | 2026-12-22 |
| 3 | [Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) | official | `spring.profiles.*`; `spring.config.*`; `spring.properties.migrator.fail` | 2026-12-22 |
| 4 | [Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Validation and validation-test starters | 2026-12-22 |
| 5 | [Spring Boot 4.2.1 API: ConfigurationProperties](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html) | official | Annotation contract; prefix; `ignoreInvalidFields`; `ignoreUnknownFields`; SpEL | 2026-12-22 |
| 6 | [Spring Boot 4.2.1 API: DefaultValue](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/DefaultValue.html) | official | Absent vs empty; arrays; placeholders; nested defaults | 2026-12-22 |
| 7 | [Spring Boot 4.2: Annotation Processor for Configuration Metadata](https://docs.spring.io/spring-boot/4.2/specification/configuration-metadata/annotation-processor.html) | official | Gradle `annotationProcessor`; generated metadata; Javadoc and record `@param`; nested properties; default extraction | 2026-12-22 |
| 8 | [Spring Boot 4.2: Test Utilities](https://docs.spring.io/spring-boot/4.2/reference/testing/test-utilities.html) | official | `ConfigDataApplicationContextInitializer`; `@Value` caveat; `TestPropertyValues` | 2026-12-22 |
| 9 | [Spring Boot 4.2.1 API: ApplicationContextRunner](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html) | official | Non-web `ApplicationContext` runner; runner configuration methods | 2026-12-22 |
| 10 | [Spring Boot 4.2.1 API: BindValidationException](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/validation/BindValidationException.html) | official | Binding validation failure exception and validation errors | 2026-12-22 |
| 11 | [Spring Boot 4.2: Validation](https://docs.spring.io/spring-boot/4.2/reference/io/validation.html) | official | JSR-303 implementation on classpath; Spring validation support | 2026-12-22 |
| 12 | [Spring Framework 7.1: Bean Definition Profiles](https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html) | official | Profile expressions; `!`, `&`, `|`; parentheses rule; meta-annotation | 2026-12-22 |
| 13 | [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) | official | Properties migrator; starter names; test starters; `EnvironmentPostProcessor` move; `@PropertyMapping` move | 2026-12-22 |
| 14 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | `@DefaultValue` placeholders; Set/Map harmonization; migrator fail support; `SPRING_APPLICATION_JSON` empty values | 2026-12-22 |
| 15 | Pro Spring Boot 4, 4th Edition (2026) | book | Ch. 2 PDF pp. 61-66 | 2026-12-22 |
| 16 | Learning Spring Boot 4, 4th Edition (2026) | book | Ch. 1 PDF pp. 38-42 (record registration tip p. 40; external files p. 41; profiles p. 42) | 2026-12-22 |
| 17 | Cloud Native Spring in Action (2023) | book | Ch. 4 PDF pp. 149-157 (precedence p. 149; property access pp. 150-151; metadata p. 152; profiles pp. 154-157) | 2026-12-22 |
| 18 | Spring Start Here (2021) | book | Ch. 11 PDF p. 278 (`@Value` property injection) | 2026-12-22 |
| 19 | Research packet `sources/excerpts/02-configuration-and-profiles.md` | internal | Full excerpts, locators, lab evidence, caveats | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only).
- 2026-12-22: research packet authored; draft written; runnable Gradle module
  `code/java-configuration-and-profiles/` built with 9 passing tests.
- 2026-12-22: independently verified against live official sources and local book
  extracts/code build; `status: verified`. Verifier minor fixes applied: clarified
  `EnvironmentPostProcessor` for a Boot 4.2 target, corrected config-tree wording,
  and fixed the Cloud Native Spring in Action listing locator.
