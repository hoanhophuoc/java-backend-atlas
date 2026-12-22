---
id: 02.auto-configuration-and-starters
title: Auto-Configuration and Starters
part: 02-spring-boot-4-2
chapter: 3
level: middle
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-boot-4-2-auto-configuration
    type: official
    locator: "Auto-configuration; Gradually Replacing Auto-configuration; Disabling Specific Auto-configuration Classes; Auto-configuration Packages"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html"
  - id: spring-boot-4-2-developing-auto-configuration
    type: official
    locator: "Understanding Auto-configured Beans; Locating Auto-configuration Candidates; Deprecating and Replacing Auto-configuration Classes; Condition Annotations; Testing your Auto-configuration; Creating Your Own Starter"
    url: "https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html"
  - id: spring-boot-4-2-build-systems
    type: official
    locator: "Dependency Management; Starters"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html"
  - id: spring-boot-4-2-1-autoconfiguration-javadoc
    type: official
    locator: "AutoConfiguration"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html"
  - id: spring-boot-4-2-1-enableautoconfiguration-javadoc
    type: official
    locator: "EnableAutoConfiguration"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html"
  - id: spring-boot-4-2-1-conditional-on-boolean-property-javadoc
    type: official
    locator: "ConditionalOnBooleanProperty"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html"
  - id: spring-boot-4-2-1-conditional-on-property-javadoc
    type: official
    locator: "ConditionalOnProperty"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html"
  - id: spring-boot-4-2-1-conditional-on-class-javadoc
    type: official
    locator: "ConditionalOnClass"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html"
  - id: spring-boot-4-2-1-conditional-on-missing-bean-javadoc
    type: official
    locator: "ConditionalOnMissingBean"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html"
  - id: spring-boot-4-2-1-application-context-runner-javadoc
    type: official
    locator: "ApplicationContextRunner"
    url: "https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html"
  - id: spring-boot-4-0-migration-guide
    type: official
    locator: "Module Dependencies; Starters; Classic Starters; Deprecated Starters; Package Organization; Features Removed From This Release"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide"
  - id: spring-boot-4-2-release-notes
    type: official
    locator: "Deprecation of (Test)RestTemplate Support; Deprecated Apache Pulsar Support; AMQP 0.9 Support Moved; New and Noteworthy — AMQP 1.0 Support; Startup Performance Improvements; Deprecations in Spring Boot 4.2.0"
    url: "https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes"
  - id: spring-boot-modularizing-blog
    type: official
    locator: "A Modular Spring Boot 4; Test Support; How to Migrate; Classic Modules"
    url: "https://spring.io/blog/2025/10/28/modularizing-spring-boot"
  - id: spring-boot-4-2-springbootapplication
    type: official
    locator: "Using the @SpringBootApplication Annotation"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html"
  - id: spring-boot-4-2-application-properties
    type: official
    locator: "spring.autoconfigure.exclude; spring.main defaults"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: spring-boot-system-requirements
    type: official
    locator: "System Requirements"
    url: "https://docs.spring.io/spring-boot/system-requirements.html"
  - id: 1e6da264347e
    type: book
    locator: "Ch. 2 PDF pp. 57-59; Ch. 17 PDF pp. 490-500"
  - id: cb5f0f7eb327
    type: book
    locator: "Ch. 1 PDF pp. 35-36; Ch. 15 PDF pp. 497, 515"
  - id: ea537ad8d955
    type: book
    locator: "Ch. 7 PDF pp. 192-193"
prerequisites:
  - 01.java-25-overview
  - 02.spring-7-1-boot-4-2-overview
  - 02.ioc-container-and-beans
related:
  - 02.web-mvc-and-rest
  - 02.configuration-and-profiles
  - 02.migration-spring-boot-3-to-4
tags:
  - spring-boot
  - auto-configuration
  - starters
  - conditions
---

# Auto-Configuration and Starters

> **TL;DR** — Spring Boot auto-configuration adds beans when the classpath, existing
> beans, and property values match conditions declared on `@AutoConfiguration` classes.
> It stays non-invasive: define your own bean and the default backs away. Boot discovers
> candidates through `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`,
> not through component scanning. In Spring Boot 4, auto-configurations are split into
> focused technology modules and starters are more explicit (`spring-boot-starter-webmvc`
> replaces `spring-boot-starter-web`, with `-test` companions). A custom starter is a
> conditional auto-configuration class, an imports file, optional configuration keys, and
> an optional dependency-only starter module.

## 1. Why it matters / mental model

Spring Boot auto-configuration tries to configure your application automatically from
the jars on the classpath. If HSQLDB is on the classpath and you have not configured a
`DataSource` yourself, Spring Boot can configure an in-memory database for you
([Spring Boot: Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
That is the core promise: a small dependency list produces a working, convention-based
application without manual wiring for every library.

The mental model has three inputs and one rule:

1. **Opt-in** — you enable auto-configuration with `@SpringBootApplication` or
   `@EnableAutoConfiguration` on one primary `@Configuration` class
   ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
   `@SpringBootApplication` already includes `@EnableAutoConfiguration`, along with
   `@ComponentScan` and `@SpringBootConfiguration`
   ([Using `@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html);
   [EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html)).
2. **Classpath and user state** — candidate auto-configurations are ranked and filtered
   by conditions over the classpath, the beans you already defined, and the
   `Environment` (   [Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html);
   Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 2 PDF pp. 57-59).
3. **Back-off** — auto-configuration is non-invasive and backs away as you define your
   own configuration; adding your own `DataSource` bean, for example, makes the default
   embedded database support back off
   ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
   Auto-configuration is always applied after user-defined beans have been registered
   ([EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html)).

A **starter** is the usage layer on top of that model. Rather than asking you to list
individual library coordinates, a starter is a curated, capability-oriented set of
dependencies that activates a feature area (Book: Learning Spring Boot 4, 4th ed., 2026,
Ch. 1 PDF pp. 35-36; Book: Spring Start Here, 2021, Ch. 7 PDF pp. 192-193). The Spring
Boot reference describes a custom starter as auto-configuration code plus a
dependency-only starter jar (or one merged module when the feature is simple)
([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

Keep these terms distinct:

- **Auto-configuration** — a `@Configuration` class applied conditionally, usually
  discovered from an imports file, that contributes beans unless you override them.
- **Starter** — a POM (or Gradle dependency) that pulls in a focused set of modules and
  third-party libraries; a starter can be an empty jar that exists only to declare
  dependencies ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- **Auto-configuration package** — the default package auto-configured features use
  when scanning for entities and repositories; `@EnableAutoConfiguration` in a root
  package sets it, and `@AutoConfigurationPackage` can add more packages
  ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).

## 2. How it works (deep dive)

### 2.1 Enabling and locating candidates

`@EnableAutoConfiguration` is the switch. Its Javadoc shows that it is annotated with
`@AutoConfigurationPackage` and imports Spring Boot's auto-configuration import
selector; auto-configuration classes are regular Spring `@Configuration` beans located
through `ImportCandidates`
([EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html)).
`@AutoConfiguration` is the annotation for authoring those classes. It is meta-annotated
with `@Configuration(proxyBeanMethods = false)` and has been available since Spring Boot
2.7.0 ([AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html)).

Discovery is file-based, not scan-based. Spring Boot looks in each jar for
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` and
reads one fully qualified class name per line; `#` starts a comment, and a nested class
uses `$` in its name, for example `com.example.Outer$NestedAutoConfiguration`
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
The reference is strict about isolation: auto-configuration classes must be loaded only
through the imports file, must not be targets of component scanning, and must not enable
component scanning for additional components; use explicit `@Import` instead
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
This is why a custom auto-configuration usually lives in its own package separate from
the application's scanned packages (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 17 PDF
pp. 499-500).

The imports file replaced the older `spring.factories` mechanism. Pro Spring Boot 4
explicitly notes that `AutoConfiguration.imports` is the modern auto-configuration
discovery mechanism since Spring Boot 2.7 (Book: Pro Spring Boot 4, 4th ed., 2026,
Ch. 17 PDF pp. 499-500).

### 2.2 Ordering and replacement

Auto-configuration classes can declare ordering with `before`, `after`, `beforeName`,
and `afterName` on `@AutoConfiguration`, or with `@AutoConfigureBefore`,
`@AutoConfigureAfter`, and `@AutoConfigureOrder`
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html);
[AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html)).
Two points are easy to miss:

- The class attributes `before`/`after` are parsed from bytecode and can name classes
  that might not be on the classpath, but when you use `@AutoConfiguration` as a
  meta-annotation on a composed annotation, you must use the string attributes
  `beforeName`/`afterName` ([AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html)).
- Ordering affects only the order in which *bean definitions* are added. Bean creation
  order is controlled by dependencies and `@DependsOn`, not by auto-configuration order
  ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

If you move an auto-configuration class to a new package or rename it while keeping
backward compatibility, create a
`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements`
file mapping the old class name to the new one, and list only the replacement class in
`AutoConfiguration.imports`
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

### 2.3 Conditions: when does a candidate apply?

Spring Boot ships reusable `@Conditional` annotations for `@Configuration` classes and
individual `@Bean` methods. The reference groups them as class, bean, property,
resource, web-application, and SpEL expression conditions
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
Use the narrowest condition that expresses the intent, and combine conditions on the
same class or method.

| Condition | What it checks | Key rules and caveats |
|---|---|---|
| `@ConditionalOnClass` / `@ConditionalOnMissingClass` | Presence or absence of classes | Annotation metadata is parsed with ASM, so `value = SomeClass.class` works even if the class is not on the runtime classpath; use `name` in composed annotations ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html); [ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html)). Do not put it directly on a `@Bean` method whose return type is the condition target; isolate it in a separate `@Configuration` class ([ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html)). |
| `@ConditionalOnBean` / `@ConditionalOnMissingBean` | Presence or absence of beans | `value` matches by type, `name` by bean name, `search` limits parent-context lookup, and on a `@Bean` method the type defaults to the method return type ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html); [ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)). These conditions see only definitions processed so far; use them on auto-configuration classes and order dependent auto-configurations with `after` ([ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)). |
| `@ConditionalOnProperty` | A property value | By default the property must exist and not equal `false`; `havingValue` changes the expected value; `matchIfMissing` handles absence; multiple names must all pass ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)). Do not rely on it for collection properties ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)). |
| `@ConditionalOnBooleanProperty` | A boolean property | Available since Boot 3.5.0; by default the property must exist and equal `true`; `havingValue` and `matchIfMissing` customize it; absent properties use `matchIfMissing`, which defaults to `false` ([ConditionalOnBooleanProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html)). |
| `@ConditionalOnResource` | Presence of a resource | Uses standard Spring resource locations ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| `@ConditionalOnWebApplication` / `@ConditionalOnNotWebApplication` | Servlet or reactive web application type | Servlet detection includes `WebApplicationContext`, a `session` scope, or `ConfigurableWebEnvironment`; reactive detection uses reactive context or environment ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| `@ConditionalOnExpression` | SpEL expression | Referencing a bean in the expression initializes it very early during refresh, before post-processing such as configuration-properties binding ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |

Two bean-condition details matter in real code. First, declaring as much type
information as possible in a `@Bean` method's return type matters because bean
conditions can only rely on the method signature
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
Second, `@ConditionalOnBean`/`@ConditionalOnMissingBean` at class level versus on each
`@Bean` method have the same bean-creation effect, but a class-level condition also
prevents the `@Configuration` class itself from being registered as a bean
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

### 2.4 Replacing, excluding, and inspecting auto-configuration

The first way to override a default is to define your own bean. Auto-configuration
backs off because it is applied after user-defined beans and usually guards its
defaults with `@ConditionalOnMissingBean`
([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html);
[EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html)).
When you need to remove a candidate entirely:

- `@SpringBootApplication(exclude = SomeAutoConfiguration.class)` or
  `@EnableAutoConfiguration(exclude = ...)` disables specific classes
  ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
- `excludeName` disables a class by fully qualified name when the class is not on the
  classpath ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
- `spring.autoconfigure.exclude` does the same through configuration properties; the
  annotation attributes and the property can be combined
  ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html);
  [Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).

Only the class name of a built-in auto-configuration is public API. The reference
warns that nested configuration classes and bean methods inside Spring Boot's
auto-configuration classes are internal and should not be used directly
([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).

To see what applied and why, start the application with `--debug`; Spring Boot enables
debug logging for selected core loggers and logs a conditions report to the console
([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
The same report is available in tests through
`ConditionEvaluationReportLoggingListener`
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

### 2.5 Auto-configuration packages and component scanning

The package of the class annotated with `@EnableAutoConfiguration` is the default
auto-configuration package; it is used, for example, when scanning for `@Entity` classes
and Spring Data repositories, so place the main class in a root package above the rest
of the application ([EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html);
[Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
`@AutoConfigurationPackage` adds extra packages to that default
([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
This is separate from component scanning: user components are found by
`@ComponentScan`, while auto-configuration candidates are loaded from the imports file
and must stay outside component scanning
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

## 3. Modern usage (Java 25 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

### 3.1 A conditional auto-configuration class

The verified example models a small library that auto-configures a `GreetingService`
and a `GreetingBanner`. This mirrors
`code/java-auto-configuration-and-starters/src/main/java/bible/autoconfig/autoconfigure/GreetingAutoConfiguration.java`:

```java
@AutoConfiguration
@EnableConfigurationProperties(GreetingProperties.class)
public class GreetingAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(GreetingService.class)
    static class GreetingServiceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        GreetingService greetingService(GreetingProperties properties) {
            return new GreetingService(properties.getMessage());
        }
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBooleanProperty(
            prefix = "bible.greeting", name = "banner-enabled", matchIfMissing = true)
    GreetingBanner greetingBanner(GreetingProperties properties) {
        return new GreetingBanner("[" + properties.getMessage() + "]");
    }
}
```

Why each piece is there:

- `@AutoConfiguration` makes the class an auto-configuration with
  `proxyBeanMethods = false` ([AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html)).
- `@ConditionalOnClass(GreetingService.class)` is placed on a nested `@Configuration`
  class rather than on the `@Bean` method returning `GreetingService`, following the
  documented pattern for class conditions whose target is a bean return type
  ([ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html);
  [Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
  With a `FilteredClassLoader` that hides `GreetingService`, this nested configuration is
  skipped while the context still starts.
- `@ConditionalOnMissingBean` makes the default bean back off when the application
  defines its own `GreetingService`; the condition defaults to the `@Bean` return type
  ([ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)).
- `@ConditionalOnBooleanProperty(..., matchIfMissing = true)` keeps the banner bean
  enabled when the property is absent and disables it when
  `bible.greeting.banner-enabled=false`
  ([ConditionalOnBooleanProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html)).
- `@EnableConfigurationProperties(GreetingProperties.class)` registers the bound
  properties bean used by both bean methods. The property class uses the dedicated
  `bible.greeting` namespace and plain-text field Javadoc for metadata
  ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)):

```java
@ConfigurationProperties(prefix = "bible.greeting")
public class GreetingProperties {

    /**
     * Message prefix used when greeting a user.
     */
    private String message = "Hello";

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
```

### 3.2 Registering the auto-configuration in a starter jar

A candidate is discovered only if its class name is listed in the imports file. The
example module ships
`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
with:

```text
bible.autoconfig.autoconfigure.GreetingAutoConfiguration
```

The imports file must be on the published jar's classpath; classes are listed one per
line, comments start with `#`, and nested classes use `$`
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html);
Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 17 PDF pp. 499-500). Keep the
auto-configuration package out of the application's component scan; in this module the
demo application lives in `bible.autoconfig.demo`, auto-configuration lives in
`bible.autoconfig.autoconfigure`, and the public API lives in `bible.autoconfig.api`.

For Gradle, add the auto-configuration metadata processor to `annotationProcessor` so
Spring Boot can build `META-INF/spring-autoconfigure-metadata.properties` and eagerly
filter non-matching candidates at startup
([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
This mirrors `code/java-auto-configuration-and-starters/build.gradle.kts`:

```kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter")
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    annotationProcessor("org.springframework.boot:spring-boot-autoconfigure-processor")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
```

The dependency-management BOM manages Spring modules and curated third-party versions so
that application builds omit individual versions
([Build Systems: Dependency Management](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)).
The generated metadata in the verified build contains the auto-configuration class and
its nested class condition, for example:

```properties
bible.autoconfig.autoconfigure.GreetingAutoConfiguration=
bible.autoconfig.autoconfigure.GreetingAutoConfiguration$GreetingServiceConfiguration=
bible.autoconfig.autoconfigure.GreetingAutoConfiguration$GreetingServiceConfiguration.ConditionalOnClass=bible.autoconfig.api.GreetingService
```

### 3.3 Starter structure, naming, and configuration keys

A typical custom starter separates the auto-configuration module (`acme-spring-boot`)
from the dependency-only starter module (`acme-spring-boot-starter`), but the reference
states that this split is optional: if the feature has no optional features, merge the
auto-configuration code into a single `acme-spring-boot-starter` module
([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
The starter is an empty jar whose purpose is dependency management; it should pull in
`spring-boot-starter` directly or indirectly, should not include optional dependencies
that a typical user does not need, and any library dependencies in the auto-configuration
module should be optional so Boot can back off when the library is absent
([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

Naming and namespace rules are explicit in the reference:

- Do not start module names with `spring-boot`, even under a different Maven `groupId`;
  official starters follow `spring-boot-starter-*`
  ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html);
  [Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)).
- Name a combined module after the starter, for example `acme-spring-boot-starter`; a
  test-scoped starter is `acme-spring-boot-starter-test`
  ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- Give configuration keys a unique namespace you own (for example `acme`), never
  `server`, `management`, or `spring`, because Boot may change those namespaces
  ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- Use plain-text Javadoc on `@ConfigurationProperties` fields, and for records put
  descriptions in class-level `@param` Javadoc tags
  ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

### 3.4 Spring Boot 4 modular packaging and starters

Spring Boot 4 replaces the single monolithic `spring-boot-autoconfigure` packaging
model with smaller technology-focused modules
([Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot);
[Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
The 4.0 migration guide defines the convention:

- Module names: `spring-boot-<technology>`.
- Module root packages: `org.springframework.boot.<technology>`.
- Starter POM names: `spring-boot-starter-<technology>`.
- Test modules: `spring-boot-<technology>-test`.
- Test starter POMs: `spring-boot-starter-<technology>-test`.

The core auto-configuration annotations and condition classes remain in
`spring-boot-autoconfigure` (the example module compiles against it), while
technology-specific auto-configurations now live in the focused modules.

A feature that previously worked merely because a third-party jar was present may now
require its dedicated starter; the migration guide gives Flyway and Liquibase as
examples, where you now add `spring-boot-starter-flyway` or
`spring-boot-starter-liquibase`
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide);
[Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot)).
Package names moved with the modules; for example, the 4.2 auto-configuration reference
imports `org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration` in
its exclusion example
([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
Custom starters should not try to support Spring Boot 3 and Spring Boot 4 in the same
artifact because of these package and module changes
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide);
[Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot)).

The exceptions are the **classic starters**. `spring-boot-starter-classic` and
`spring-boot-starter-test-classic` bundle the 4.x modules without their transitive
dependencies to reproduce the broader classpath of earlier Boot generations. The
migration guide and reference describe them as temporary migration aids, not the target
state for new applications
([Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide);
Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 15 PDF p. 515).
The chapter's module deliberately uses the focused `spring-boot-starter` and plain core
test starter for a small library example; a production starter serving a technology
should document its corresponding `-test` starter.

## 4. What changed, deprecated, or removed

The chapter targets Java 25, Spring Framework 7.1.1 (managed by Boot 4.2.1), and Spring
Boot 4.2.1. The table covers changes that affect auto-configuration and starters in
this line.

| Feature / behavior | Status | Since | Replacement / notes |
|---|---|---|---|
| Modular auto-configuration packaging and module package convention (`spring-boot-<technology>`, `org.springframework.boot.<technology>`, `spring-boot-starter-<technology>`) | **New** | Boot 4.0 | Replace dependencies/imports on technology auto-configuration classes with modular equivalents and update package names; add starters for technologies that previously needed only their library jar ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide); [Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot)). |
| Technology-specific test starters and test modules (`-test`) | **New** | Boot 4.0 | Most technologies have a dedicated starter plus a test starter companion; add `spring-boot-starter-<technology>-test` for the technologies under test ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `spring-boot-starter-classic`, `spring-boot-starter-test-classic` | **New (migration aid)** | Boot 4.0 | Temporary bridge to a Boot 3-like auto-configuration classpath; migrate back to focused starters ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `spring-boot-starter-web` | **Deprecated** | Boot 4.0 | Use `spring-boot-starter-webmvc` for Servlet Spring MVC; `spring-boot-starter-webflux` remains the reactive path ([Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html); Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 15 PDF p. 497). |
| `spring-boot-starter-web-services` | **Deprecated** | Boot 4.0 | Use `spring-boot-starter-webservices` ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `spring-boot-starter-aop` | **Renamed** | Boot 4.0 | Use `spring-boot-starter-aspectj` ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide); Book: Learning Spring Boot 4, 4th ed., 2026, Ch. 15 PDF p. 497). |
| `spring-boot-starter-oauth2-client`, `spring-boot-starter-oauth2-resource-server`, `spring-boot-starter-oauth2-authorization-server` | **Deprecated** | Boot 4.0 | Use the `spring-boot-starter-security-oauth2-*` equivalents ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide); [Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)). |
| Undertow support and starter | **Removed** | Boot 4.0 | Boot 4 requires Servlet 6.1, which Undertow did not support at the time of the migration guide; use Tomcat or Jetty ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| `spring-boot-amqp` module and `spring-boot-starter-amqp` semantics | **Changed** | Boot 4.2 | AMQP 0.9 support moved to module `spring-boot-rabbitmq` with packages under `org.springframework.boot.rabbitmq`; use `spring-boot-starter-rabbitmq` for AMQP 0.9. `spring-boot-starter-amqp` and `spring-boot-starter-amqp-test` now provide generic AMQP 1.0 support, RabbitMQ AMQP 1.0 uses `spring-boot-starter-amqp-rabbitmq`, and `spring.rabbitmq.*` properties are unchanged ([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |
| `RestTemplate` / `TestRestTemplate` auto-configuration and support | **Deprecated** | Boot 4.2 | Use `RestClient`, `RestTestClient`, and `RestClientCustomizer` equivalents; `RestTemplateAutoConfiguration` and related classes are deprecated ([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |
| Apache Pulsar support, including `spring-boot-starter-pulsar` | **Deprecated** | Boot 4.2 | Spring for Apache Pulsar 2.0.8 is the final release under the Spring umbrella; follow the Apache Pulsar support for Spring migration guide ([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes)). |
| Auto-configuration sorting and DevTools restart sorting | **Faster** | Boot 4.2 | Startup performance improvement; no code change required, but keep the metadata processor enabled so eager filtering stays effective ([Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes); [Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| `@ConditionalOnBooleanProperty` | **Available** | Boot 3.5.0 | Modern companion to `@ConditionalOnProperty` for boolean properties; defaults require the property to exist and equal `true` unless `matchIfMissing = true` ([ConditionalOnBooleanProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html)). |
| `@AutoConfiguration` and `AutoConfiguration.imports` discovery | **Available** | Boot 2.7.0 | Still the discovery mechanism in 4.2.1; list one class per line in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` ([AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html); [Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |

## 5. Alternatives and trade-offs

- **Auto-configuration vs explicit `@Configuration`.** Auto-configuration gives library
  users sensible defaults that back off when they define their own bean
  ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
  Application-specific wiring is usually clearer as explicit `@Configuration` and `@Bean`
  methods; reserve auto-configuration for reusable libraries, shared starters, or
  cross-cutting defaults with multiple optional integrations.
- **Starter vs direct module dependency.** A starter is an opinionated dependency set;
  direct modules let a team choose exact dependencies and versions through the BOM.
  Boot 4's starter and module tables make both paths explicit
  ([Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
  [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
  Use a starter for normal application code, and direct modules when you need to control
  the dependency graph precisely.
- **Focused starter vs classic starter.** Focused starters keep the classpath small and
  make capabilities explicit; classic starters exist only to shorten a Boot 3 to 4
  migration ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
  New applications should start with focused starters.
- **Single starter module vs autoconfigure + starter split.** A single module is less
  ceremony for a small library. Split when the library has optional features or several
  starter flavors, so users can depend on the auto-configuration module and choose their
  own optional dependencies ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- **Auto-configuration vs explicit import (`@Import`, `@EnableXxx`).** Auto-configuration
  is discovered automatically and backs off for user beans. The `@EnableXxx` annotation
  pattern imports a configuration explicitly and is appropriate when the feature must
  be opted in deliberately (Book: Pro Spring Boot 4, 4th ed., 2026, Ch. 17 PDF
  pp. 496-498). Both can coexist: provide an auto-configuration for zero-config use and
  a dedicated `@EnableXxx` for explicit, isolated activation.
- **Built-in conditions vs custom `Condition`.** Built-in annotations cover class,
  bean, property, resource, web, and SpEL checks
  ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
  Write a custom `Condition` only when the rule cannot be expressed with those
  annotations, for example collection-property matching where
  `@ConditionalOnProperty` is documented as unreliable
  ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)).
- **`ApplicationContextRunner` vs full `@SpringBootTest`.** The runner builds small,
  focused contexts and is fast for condition and back-off tests; it does not run in a
  native image ([Testing your Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
  Use a full application test when you need the real auto-configuration set and web
  server behavior.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| You maintain a shared library that should integrate with Boot apps | `@AutoConfiguration` + imports file + `@ConditionalOnClass`/`@ConditionalOnMissingBean` | Component scanning inside or over the auto-configuration package ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| A user may want to replace your default bean | `@ConditionalOnMissingBean` on the `@Bean` method | Unconditional bean that collides with user configuration, or relying on bean-definition overriding ([ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)). |
| Optional dependency may be absent at runtime | `@ConditionalOnClass` on a separate nested `@Configuration` | Putting `@ConditionalOnClass` directly on a `@Bean` method whose return type is that class ([ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html)). |
| A boolean feature flag should expose a bean | `@ConditionalOnBooleanProperty` with explicit `matchIfMissing` | Forgetting that `@ConditionalOnBooleanProperty` requires the property to exist and be `true` by default ([ConditionalOnBooleanProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html)). |
| A property exists and must not be `false` to activate | `@ConditionalOnProperty` | Using it for collection-valued properties ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)). |
| One auto-configuration must react to another's bean | Order it with `@AutoConfiguration(after = ...)` or `@AutoConfigureAfter` | Assuming annotation declaration order defines bean creation order ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| You need to turn off a specific auto-configuration | `exclude`/`excludeName` on the annotation or `spring.autoconfigure.exclude` | Importing or subclassing internal nested classes of Boot's auto-configurations ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)). |
| A technology previously auto-configured from a library jar | Add its Boot 4 starter (for example `spring-boot-starter-flyway`) | Assuming presence of the third-party jar alone still activates the feature ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)). |
| Choosing web dependencies for a Servlet MVC service | `spring-boot-starter-webmvc` (+ `spring-boot-starter-webmvc-test`) | `spring-boot-starter-web`, now deprecated in favor of `spring-boot-starter-webmvc` ([Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)). |
| Testing auto-configuration conditions | `ApplicationContextRunner` + `AutoConfigurations.of(...)` + `withUserConfiguration`/`withPropertyValues`/`FilteredClassLoader` | Only testing with `AutoConfigurations.of(...)` and never checking real imports-file discovery; remember native-image limitation ([Testing your Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |
| Renaming an existing auto-configuration class | Add `AutoConfiguration.replacements` and update imports file to the new class | Silently removing the old name and breaking users' `before`/`after`/`exclude` references ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)). |

## 7. Production checklist

- [ ] Auto-configuration is enabled once (`@SpringBootApplication` or
      `@EnableAutoConfiguration`) on a root-package class, not in the default package
      ([EnableAutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html)).
- [ ] Every custom auto-configuration class is listed in
      `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
      and is outside component-scan roots
      ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] Auto-configuration classes use `@AutoConfiguration` and do not enable component
      scanning; explicit `@Import` is used for collaborators
      ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] Optional dependencies are guarded by a class condition isolated in a nested
      `@Configuration` when the target is a bean return type
      ([ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html)).
- [ ] Default beans use `@ConditionalOnMissingBean` and return the most specific type
      available in the method signature
      ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] Conditions that depend on other auto-configuration beans declare ordering
      explicitly (`after`/`afterName` or `@AutoConfigureAfter`)
      ([ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)).
- [ ] Configuration keys use a unique namespace you own and have plain-text field
      Javadoc; metadata generation is enabled with `spring-boot-autoconfigure-processor`
      ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] The starter depends on `spring-boot-starter` directly or indirectly, includes
      only dependencies a typical user needs, and the auto-configuration module marks
      library dependencies optional
      ([Creating Your Own Starter](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] Boot 4 starter names are used: `spring-boot-starter-webmvc` instead of
      `spring-boot-starter-web`, technology-specific `-test` companions, and no classic
      starter in new code
      ([Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html);
      [Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)).
- [ ] `AutoConfiguration.replacements` is published when an existing auto-configuration
      class is renamed or moved
      ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] Auto-configuration tests cover present/missing classes, user-bean back-off,
      property values, exclusions, and imports-file discovery; `ApplicationContextRunner`
      tests are not expected in native images
      ([Testing your Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
- [ ] `--debug` conditions reports are used during troubleshooting, not as permanent
      production configuration
      ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).

## 8. Pitfalls

1. **Putting auto-configuration classes under `@ComponentScan`.** The reference says
   auto-configurations must be loaded only from    the imports file and never be the target
   of component scanning; a scanned `@AutoConfiguration` class breaks that contract and
   can bypass the documented discovery and ordering guarantees
   ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
2. **Forgetting the imports file.** `@AutoConfiguration` alone is not discovered.
   Without
   `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
   the class is ignored by `@EnableAutoConfiguration`
   ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
3. **Putting `@ConditionalOnClass` on a `@Bean` method returning the target class.**
   The JVM can load the return type before the condition is evaluated and fail when the
   class is absent; isolate the condition in a nested `@Configuration`
   ([ConditionalOnClass Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html)).
4. **Misordering bean conditions.** `@ConditionalOnMissingBean` sees only bean
   definitions processed so far; if another auto-configuration may contribute the bean,
   order the consumer after it
   ([ConditionalOnMissingBean Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html)).
5. **Assuming `@ConditionalOnProperty` matches when missing.** It requires the property
   to exist (and not be `false`) unless `matchIfMissing = true` is set
   ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)).
   `@ConditionalOnBooleanProperty` also defaults to missing = no match
   ([ConditionalOnBooleanProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html)).
6. **Using `@ConditionalOnProperty` for a collection property.** The Javadoc warns that
   it cannot reliably match collection properties such as `example.values`; write a
   custom `Condition` for that case
   ([ConditionalOnProperty Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html)).
7. **Relying on `@Bean` method calls inside `@AutoConfiguration`.** `@AutoConfiguration`
   forces `proxyBeanMethods = false`; direct calls between `@Bean` methods are ordinary
   Java calls and can create separate instances. Inject collaborators as method
   parameters like the example does
   ([AutoConfiguration Javadoc](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html)).
8. **Using `@ConditionalOnExpression` that references beans.** The referenced bean is
   initialized very early during refresh and is not eligible for normal post-processing
   such as configuration-properties binding
   ([Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).
9. **Copying Boot 3 starter names or imports into Boot 4.** `spring-boot-starter-web`,
   `spring-boot-starter-web-services`, `spring-boot-starter-aop`, and the old
   `spring-boot-starter-oauth2-*` names are deprecated or renamed; module packages moved
   under `org.springframework.boot.<technology>`
   ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide);
   [Build Systems: Starters](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html)).
10. **Building one artifact that supports Boot 3 and Boot 4.** The modularization and
    package changes make dual support strongly discouraged; publish separate lines if
    needed
    ([Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide);
    [Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot)).
11. **Excluding an auto-configuration by importing its internals.** Only the class name
    is public API; nested configuration classes and bean methods inside Boot's
    auto-configuration classes are internal and unsupported
    ([Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html)).
12. **Testing only through `AutoConfigurations.of(...)`.** That runner configuration
    proves conditions but bypasses the imports file; add a test with
    `@EnableAutoConfiguration` to prove registration, and remember the runner does not
    work in native images
    ([Testing your Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html)).

## 9. Verified example

Path: `code/java-auto-configuration-and-starters/`

Main files:

- `src/main/java/bible/autoconfig/autoconfigure/GreetingAutoConfiguration.java` —
  `@AutoConfiguration`, nested `@ConditionalOnClass` configuration,
  `@ConditionalOnMissingBean`, `@ConditionalOnBooleanProperty`.
- `src/main/java/bible/autoconfig/autoconfigure/GreetingProperties.java` —
  `@ConfigurationProperties(prefix = "bible.greeting")` with `message` defaulting to
  `Hello`.
- `src/main/java/bible/autoconfig/api/GreetingService.java`,
  `GreetingBanner.java` — public API beans.
- `src/main/java/bible/autoconfig/demo/AutoConfigurationDemoApplication.java` —
  `@SpringBootApplication` in a separate `bible.autoconfig.demo` package, so the
  auto-configuration package is not component-scanned.
- `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` —
  lists `bible.autoconfig.autoconfigure.GreetingAutoConfiguration`.
- `build.gradle.kts` — Boot 4.2.1 BOM, `spring-boot-starter`,
  `spring-boot-autoconfigure-processor`, test starter; Java 25 toolchain.

Tests (`GreetingAutoConfigurationTest.java`, 9 total):

1. `createsDefaultServiceAndBanner` — default back-off produces one
   `GreetingService` and one `GreetingBanner`.
2. `bindsMessageProperty` — `bible.greeting.message=Hola` changes both beans' output.
3. `backsOffWhenUserDefinesGreetingService` — a user `@Bean` wins and only one
   `GreetingService` exists.
4. `disablesBannerWhenBooleanPropertyIsFalse` —
   `bible.greeting.banner-enabled=false` removes the banner bean.
5. `backsOffWhenGreetingServiceClassIsMissing` — `FilteredClassLoader` hides
   `GreetingService`; the context starts and only the banner remains.
6. `isDiscoveredThroughImportsFileWithEnableAutoConfiguration` — real
   `@EnableAutoConfiguration` context discovers the class from the imports file.
7. `exclusionPropertyDisablesAutoConfiguration` — `spring.autoconfigure.exclude`
   removes both beans.
8. `annotationExclusionDisablesAutoConfiguration` —
   `@EnableAutoConfiguration(exclude = GreetingAutoConfiguration.class)` removes both
   beans.
9. `importsAndAutoconfigureMetadataResourcesAreGenerated` — both the imports resource
   and `META-INF/spring-autoconfigure-metadata.properties` contain the auto-configuration
   class name.

Build (run on 2026-12-22 with Eclipse Temurin 25.0.5.1+2-LTS and Gradle 9.9.4; the Boot
4.2.1 BOM resolves Spring Framework 7.1.1; test count verified in the JUnit XML report):

```bash
cd code/java-auto-configuration-and-starters
./gradlew clean build --console=plain    # BUILD SUCCESSFUL — 9 tests, 0 failures
```

## 10. Self-check

1. What are the three inputs of Spring Boot auto-configuration, and which annotation
   enables it?
2. Why is the package of the `@EnableAutoConfiguration` class significant?
3. What file lists auto-configuration candidates, where does it live, and how are
   comments and nested classes written in it?
4. Why must an auto-configuration class not be a target of component scanning?
5. How do `before`/`after` and `@AutoConfigureBefore`/`@AutoConfigureAfter` affect bean
   definition order versus bean creation order?
6. What does the `AutoConfiguration.replacements` file do, and which class goes into the
   imports file after a replacement?
7. What are the default match rules for `@ConditionalOnProperty` and
   `@ConditionalOnBooleanProperty`?
8. Why is `@ConditionalOnClass` on a `@Bean` method risky, and how do you structure the
   configuration instead?
9. Why must `@ConditionalOnMissingBean` be used carefully with auto-configuration
   ordering, and how do you fix an ordering problem?
10. What changed in Spring Boot 4 for starter names, test starters, classic starters, and
    package organization?
11. Which Boot 4.2 items in this chapter are deprecated or moved (RestTemplate
    auto-configuration, Pulsar starter, AMQP/RabbitMQ)?
12. How do you test auto-configuration with `ApplicationContextRunner`, including a
    missing-class test and a real imports-file discovery test?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Boot 4.2: Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html) | official | Auto-configuration; Gradually Replacing; Disabling; Packages | 2026-12-22 |
| 2 | [Spring Boot 4.2: Creating Your Own Auto-configuration](https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html) | official | Auto-configured beans; imports; ordering; conditions; testing; starter | 2026-12-22 |
| 3 | [Spring Boot 4.2: Build Systems](https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html) | official | Dependency Management; Starters | 2026-12-22 |
| 4 | [AutoConfiguration Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html) | official | Annotation contract; ordering; meta-annotation caveat | 2026-12-22 |
| 5 | [EnableAutoConfiguration Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html) | official | Back-off; exclusions; package significance | 2026-12-22 |
| 6 | [ConditionalOnBooleanProperty Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html) | official | Match rules; `since 3.5.0` | 2026-12-22 |
| 7 | [ConditionalOnProperty Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html) | official | Match table; collection caveat | 2026-12-22 |
| 8 | [ConditionalOnClass Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html) | official | ASM parsing; `@Bean` caveat; composed annotations | 2026-12-22 |
| 9 | [ConditionalOnMissingBean Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html) | official | Bean conditions; ordering; default return type | 2026-12-22 |
| 10 | [ApplicationContextRunner Javadoc (4.2.1 API)](https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html) | official | Standard non-web runner; inherited methods | 2026-12-22 |
| 11 | [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) | official | Module Dependencies; Starters; Classic Starters; Package Organization | 2026-12-22 |
| 12 | [Spring Boot 4.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes) | official | Deprecations; AMQP; Pulsar; startup performance | 2026-12-22 |
| 13 | [Modularizing Spring Boot (Spring blog)](https://spring.io/blog/2025/10/28/modularizing-spring-boot) | official | Modular design; test support; migration; classic modules | 2026-12-22 |
| 14 | [Spring Boot 4.2: Using `@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html) | official | Annotation features | 2026-12-22 |
| 15 | [Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) | official | `spring.autoconfigure.exclude` | 2026-12-22 |
| 16 | [Spring Boot System Requirements](https://docs.spring.io/spring-boot/system-requirements.html) | official | Supported Java and Framework versions | 2026-12-22 |
| 17 | Pro Spring Boot 4, 4th Edition (2026) | book | Ch. 2 PDF pp. 57-59; Ch. 17 PDF pp. 490-500 | 2026-12-22 |
| 18 | Learning Spring Boot 4, 4th Edition (2026) | book | Ch. 1 PDF pp. 35-36; Ch. 15 PDF pp. 497, 515 | 2026-12-22 |
| 19 | Spring Start Here (2021) | book | Ch. 7 PDF pp. 192-193 | 2026-12-22 |
| 20 | Research packet `sources/excerpts/03-auto-configuration-and-starters.md` | internal | full excerpts and locators | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: research packet authored; draft written; runnable Gradle module
  `code/java-auto-configuration-and-starters/` built with 9 passing tests.
- 2026-12-22: independently verified against live official sources and the code build;
  `status: verified`.
