---
id: 02.ioc-container-and-beans
title: "IoC Container, Dependency Injection, and Bean Lifecycle"
part: 02-spring-boot-4-2
chapter: 2
level: junior
status: verified
verified_at: "2026-12-22"
versions:
  java: "25"
  spring-framework: "7.1.1"
  spring-boot: "4.2.1"
sources:
  - id: spring-framework-beans-introduction
    type: official
    locator: "Introduction"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/introduction.html"
  - id: spring-framework-beans-basics
    type: official
    locator: "Container Overview; Configuration Metadata"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/basics.html"
  - id: spring-framework-bean-definition
    type: official
    locator: "Bean Overview; Overriding Beans; Naming Beans"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/definition.html"
  - id: spring-framework-di-collaborators
    type: official
    locator: "Dependency Injection; Constructor-based or setter-based DI?; Circular dependencies"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html"
  - id: spring-framework-annotation-config
    type: official
    locator: "Annotation-based Container Configuration"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html"
  - id: spring-framework-autowired
    type: official
    locator: "Using @Autowired; Constructor resolution"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html"
  - id: spring-framework-autowired-primary
    type: official
    locator: "Fine-tuning with @Primary or @Fallback"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html"
  - id: spring-framework-autowired-qualifiers
    type: official
    locator: "Fine-tuning with Qualifiers"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html"
  - id: spring-framework-postconstruct-predestroy
    type: official
    locator: "Using @PostConstruct and @PreDestroy"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html"
  - id: spring-framework-bean-lifecycle
    type: official
    locator: "Lifecycle Callbacks; Combining Lifecycle Mechanisms; Startup and Shutdown Callbacks"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html"
  - id: spring-framework-bean-scopes
    type: official
    locator: "Bean Scopes; The Singleton Scope; The Prototype Scope; Singleton Beans with Prototype-bean Dependencies"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html"
  - id: spring-framework-java-basic-concepts
    type: official
    locator: "Basic Concepts: @Bean and @Configuration"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html"
  - id: spring-framework-configuration-annotation
    type: official
    locator: "Using @Configuration"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html"
  - id: spring-framework-bean-annotation
    type: official
    locator: "Using the @Bean Annotation"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html"
  - id: spring-framework-classpath-scanning
    type: official
    locator: "Classpath Scanning and Managed Components"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html"
  - id: spring-framework-standard-annotations
    type: official
    locator: "Using JSR-330 Standard Annotations"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html"
  - id: spring-framework-programmatic-bean-registration
    type: official
    locator: "Programmatic Bean Registration"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html"
  - id: spring-framework-factory-extension
    type: official
    locator: "Container Extension Points"
    url: "https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html"
  - id: spring-framework-7-0-release-notes
    type: official
    locator: "Removed support for javax.annotation and javax.inject; Programmatic Bean Registration"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes"
  - id: spring-framework-7-1-release-notes
    type: official
    locator: "Deprecations; Bean presence checks; Hibernate Validator 9.2 support"
    url: "https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes"
  - id: spring-framework-7-1-1-bean-registrar-javadoc
    type: official
    locator: "BeanRegistrar"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html"
  - id: spring-framework-7-1-1-bean-registry-javadoc
    type: official
    locator: "BeanRegistry; BeanRegistry.Spec"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistry.html"
  - id: spring-framework-7-1-1-fallback-javadoc
    type: official
    locator: "Fallback"
    url: "https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/context/annotation/Fallback.html"
  - id: spring-boot-4-2-spring-beans-di
    type: official
    locator: "Spring Beans and Dependency Injection"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/spring-beans-and-dependency-injection.html"
  - id: spring-boot-4-2-springbootapplication
    type: official
    locator: "Using the @SpringBootApplication Annotation"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html"
  - id: spring-boot-4-2-structuring-your-code
    type: official
    locator: "Structuring Your Code"
    url: "https://docs.spring.io/spring-boot/4.2/reference/using/structuring-your-code.html"
  - id: spring-boot-4-2-application-properties
    type: official
    locator: "spring.main.allow-bean-definition-overriding; allow-circular-references; lazy-initialization"
    url: "https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html"
  - id: 1e6da264347e
    type: book
    locator: "Ch. 1 PDF pp. 34-36"
  - id: cb5f0f7eb327
    type: book
    locator: "Ch. 1 PDF pp. 31-32; Ch. 2 PDF pp. 62-64"
  - id: ea537ad8d955
    type: book
    locator: "Ch. 2 PDF pp. 57-69; Ch. 3 PDF pp. 90-92; Ch. 5 PDF pp. 124-126"
prerequisites:
  - 01.java-25-overview
  - 02.spring-7-1-boot-4-2-overview
related:
  - 02.auto-configuration-and-starters
  - 02.web-mvc-and-rest
  - 02.configuration-and-profiles
tags:
  - spring
  - spring-boot
  - di
  - ioc
  - beans
---

# IoC Container, Dependency Injection, and Bean Lifecycle

> **TL;DR** — In Spring, the IoC container (`ApplicationContext`, built on `BeanFactory`)
> instantiates, configures, and assembles beans from bean definitions. Prefer constructor
> injection for required collaborators, use `@Qualifier`, `@Primary`, or `@Fallback` only
> when multiple candidates exist, and remember that Spring singletons are per container
> and per bean definition while prototypes are not destroyed by the container. This
> chapter targets Java 25, Spring Framework 7.1.1, and Spring Boot 4.2.1; Framework 7.0
> removed `javax.annotation`/`javax.inject` support in favor of `jakarta.*` and added
> `BeanRegistrar` for programmatic registration, while Boot 4.2 forbids bean overriding
> and circular references by default.

## 1. Why it matters / mental model

Dependency injection (DI) is a form of Inversion of Control (IoC): objects declare what
they need (constructor arguments, factory method arguments, or properties), and the
container supplies those collaborators instead of the object creating them itself
([Spring Framework: Introduction](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html)).
A **bean** is an object that is instantiated, assembled, and managed by the Spring IoC
container; a well-designed bean is a plain object with no dependency on container
interfaces, base classes, or annotations
([Introduction](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html)).

Three terms are easy to blur as a junior developer:

- **IoC container** — the runtime that reads configuration metadata, creates bean
  definitions, instantiates beans, and wires them together.
- **`ApplicationContext`** — the interface that represents the Spring IoC container and
  is responsible for instantiating, configuring, and assembling beans
  ([Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)).
  It extends `BeanFactory` and adds enterprise features such as easier AOP integration,
  message resource handling, event publication, and web-aware contexts
  ([Introduction](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html)).
- **Bean definition** — the recipe (metadata) from which the container creates one or more
  bean instances. A definition carries the bean class, name, scope, constructor arguments,
  properties, autowiring mode, lazy-initialization flag, and init/destroy method names
  ([Bean Overview](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)).

The mental model is **recipe versus dish**: you write configuration metadata, Spring
turns it into bean definitions, and the container creates instances according to each
definition's scope. Dependency resolution becomes type-driven wiring instead of manual
`new` calls; for example, a `BookRepository` bean that asks for a `DataSource` causes the
application context to create or find a `DataSource` and inject it before the repository
is handed back to callers (Book: Learning Spring Boot 4, 4e, Ch. 1 PDF pp. 31-32). In Spring
Boot, the application context is implicitly bootstrapped for you based on common setup
conventions ([Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)).
That is why understanding the container still matters even though `SpringApplication.run`
hides the bootstrap code: every controller, service, repository, configuration class, and
test slice is a bean wired by these rules.

## 2. How it works (deep dive)

### 2.1 From configuration metadata to bean definitions

The container gets its instructions from configuration metadata, which can be represented
as annotated component classes, configuration classes with factory methods, or external
XML files or Groovy scripts ([Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)).
Java configuration typically uses `@Bean` methods inside `@Configuration` classes, each
corresponding to one bean definition ([Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)).
Annotations such as `@Autowired`, `@PostConstruct`, and `@PreDestroy` work because Spring
uses `BeanPostProcessor` instances in conjunction with annotations to make the core IoC
container aware of them ([Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html)).
`BeanPostProcessor` instances operate on bean instances after instantiation; to change
the bean definition itself (the blueprint), you need a `BeanFactoryPostProcessor`
([Container Extension Points](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html)).

Every bean has one or more identifiers, usually one name plus optional aliases; identifiers
must be unique within a container ([Naming Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)).
Naming defaults:

| Declaration | Default bean name | Example |
|---|---|---|
| `@Component`/stereotype scanned class | Decapitalized simple class name | `InventoryService` becomes `inventoryService` |
| Class with consecutive uppercase initials | First two characters upper case, original casing preserved | `URLMapping` stays `URLMapping` |
| `@Bean` method | Method name | `defaultName()` becomes `defaultName` |
| `@Bean(name = "explicit")` | Explicit attribute value | `custom()` becomes `explicit` |

The decapitalization rules are those of `java.beans.Introspector.decapitalize`
([Naming Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)).
As of Spring Framework 7.0, you can configure a custom
`ConfigurationBeanNameGenerator` (for example, `FullyQualifiedConfigurationBeanNameGenerator`)
when bootstrapping the context or configuring component scanning to change the default
name generated for `@Bean` methods; explicit `name` attributes still win for individual
methods ([Customizing Bean Naming](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).

Bean overriding occurs when a definition is registered with an identifier that is already
allocated. The reference documentation warns: "Bean overriding will be deprecated in a
future release," and notes that disabling it requires setting
`allowBeanDefinitionOverriding` to `false` before refresh, in which case an exception is
thrown if overriding is attempted
([Overriding Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)).
In Boot 4.2, bean overriding is disabled by default
([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).
One subtle exception when overriding is allowed: a `@Bean` method silently overrides a
scanned bean class with the same component name as long as the return type matches
([Overriding Beans](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)).

Since Spring Framework 7.0, **programmatic bean registration** has first-class support
through `BeanRegistrar`. A registrar implements
`register(BeanRegistry registry, Environment env)` and is typically imported with
`@Import` on a `@Configuration` class; it uses `BeanRegistry` to register beans and
`Environment` to inspect profiles/properties ([Programmatic Bean Registration](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html)).
Registrar implementations are not Spring components: they must have a no-arg constructor
and cannot rely on dependency injection ([BeanRegistrar Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html)).
`BeanRegistry.Spec` can mark a bean `prototype`, `lazyInit`, `primary`, `fallback`,
`description`, or supply an instance from a lambda receiving a `SupplierContext`; Spring
Framework 7.1 added `containsBean` methods for conditional registration
([BeanRegistry Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistry.html);
[Framework 7.1 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)).

### 2.2 Injection styles and resolution

The container supports constructor-based and setter-based DI. Use constructors for
mandatory dependencies and setters (or configuration methods) for optional dependencies
with reasonable defaults; constructor injection lets components be immutable and ensures
required dependencies are not `null` when the object is handed to callers
([Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
Setter injection is best reserved for optional dependencies
([Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
Boot's reference likewise recommends constructor injection and `@ComponentScan`
([Spring Beans and Dependency Injection](https://docs.spring.io/spring-boot/4.2/reference/using/spring-beans-and-dependency-injection.html)).
In practice, constructor injection lets Spring supply a repository bean to a service, and
`@Configuration` classes act as a source of bean definitions whose `@Bean` methods can
accept managed dependencies as parameters (Book: Pro Spring Boot 4, 4e, Ch. 1 PDF pp. 34-36).

How `@Autowired` behaves:

- You can annotate constructors, setters, methods with arbitrary names and multiple
  arguments, and fields ([Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
- If a bean has only one constructor, `@Autowired` on that constructor is not necessary;
  if multiple constructors exist and there is no primary or default constructor, at least
  one constructor must be annotated with `@Autowired` to tell the container which to use
  ([Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
  Only one constructor may mark `required = true`; any others must be optional
  ([Constructor resolution](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
- By default, autowiring fails when no matching candidate is available. `required = false`
  makes a field or method injection point optional
  ([Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
- Constructor and factory method arguments are effectively required by default, with a
  single-constructor exception: multi-element injection points (arrays, collections,
  maps) resolve to empty instances when no matching beans exist
  ([Constructor resolution](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
- Typed collections and arrays receive all matching beans; a `Map<String, T>` receives
  the matching beans keyed by bean name
  ([Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).
- `@Autowired` can also resolve self-references as a fallback, while regular dependencies
  on other components take precedence
  ([Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html)).

When one type has multiple candidate beans, decide the selection rule explicitly:

| Mechanism | Use it when | Behavior |
|---|---|---|
| `@Primary` | One candidate should be the default choice | If exactly one primary bean exists among candidates, it wins for single-valued injection ([`@Primary`/`@Fallback`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html)) |
| `@Fallback` | You want alternatives marked as last-resort candidates | Companion to `@Primary` (since 6.2); if all but one candidate are fallbacks, the remaining regular bean is selected ([`Fallback` Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/context/annotation/Fallback.html)) |
| `@Qualifier` | You need semantic narrowing at an injection point | Applies to fields, constructor arguments, and method parameters; qualifiers filter collections and maps rather than naming a unique bean id ([Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)) |

Qualifier matching is type-first: qualifiers narrow the type-matching candidate set. For
fallback matching, a bean name counts as a default qualifier value, but qualifier values
are still narrowing semantics, not direct references to a unique bean id
([Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)).
If there is no qualifier, primary marker, or fallback marker, Spring matches the injection
point name (field or parameter name) against target bean names; since 6.1 this requires
the `-parameters` compiler flag ([Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)).

For lazy or repeated lookups, inject `ObjectProvider<T>` (an extended variant of
`ObjectFactory<T>`) or `jakarta.inject.Provider<T>` instead of a direct bean reference.
`ObjectProvider` offers `getObject()`, `getIfAvailable()`, and `getIfUnique()`, and is the
standard way for a singleton to obtain fresh short-lived beans or prototype instances on
demand ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html);
[JSR-330 annotations](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html)).

JSR-330 annotations from `jakarta.inject` can replace Spring's equivalents:
`@jakarta.inject.Inject` works where `@Autowired` is used, `@jakarta.inject.Named` can
replace stereotype annotations, and `jakarta.inject.Provider` offers on-demand access
([JSR-330 annotations](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html)).
Do not confuse these with the removed `javax.*` packages discussed in section 4.

### 2.3 Component scanning, `@Configuration`, and `@Bean`

Component scanning discovers candidate classes on the classpath and registers bean
definitions for them. `@Component` is the generic stereotype; `@Repository`, `@Service`,
and `@Controller` are specializations for persistence, service, and presentation layers
([Classpath Scanning](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html)).
Annotations in Spring can themselves be meta-annotated, so custom composed stereotypes
work too ([Classpath Scanning](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html)).

For Java configuration:

- `@Bean` marks a method that instantiates, configures, and initializes an object to be
  managed by the container. It can be used in `@Configuration` or `@Component` classes,
  though it is most often used with `@Configuration`
  ([Basic Concepts](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html)).
- `@Configuration` marks a class whose primary purpose is to be a source of bean
  definitions; calls between `@Bean` methods inside a `@Configuration` class can define
  inter-bean dependencies
  ([Basic Concepts](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html)).
- By default, `@Configuration` classes are subclassed at startup with CGLIB so that one
  `@Bean` method calling another returns the container-managed singleton instead of a
  second instance. With `@Configuration(proxyBeanMethods = false)` or on plain
  `@Component` classes ("lite" mode), cross-method calls are not intercepted and create a
  new instance each time
  ([Using `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html)).
  Because CGLIB subclasses configuration classes, those classes must not be `final`, and
  regular `@Bean` methods in `@Configuration` classes must be overridable (not `private`
  or `final`) ([Using `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html);
  [Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).
- `@Bean` supports `initMethod` and `destroyMethod` attributes, and defaults the bean
  scope to `singleton` with `@Scope` available to override it
  ([Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).
  For beans with a public `close` or `shutdown` method, Java configuration infers a
  destruction callback; use `@Bean(destroyMethod = "")` to disable that inference
  ([Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).

In Spring Boot, `@SpringBootApplication` is a convenience annotation that enables three
things: `@EnableAutoConfiguration` (auto-configuration mechanism), `@ComponentScan`
(component scanning of the application's package), and `@SpringBootConfiguration`
(registration of extra beans or additional configuration classes)
([Using `@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html)).
Place the main application class in a root package above your other classes, and avoid
the default package because it makes component scanning read every class from every jar
([Structuring Your Code](https://docs.spring.io/spring-boot/4.2/reference/using/structuring-your-code.html)).
All application components (`@Component`, `@Service`, `@Repository`, `@Controller`, and
others in the scanned package) are automatically registered as Spring beans
([Spring Beans and Dependency Injection](https://docs.spring.io/spring-boot/4.2/reference/using/spring-beans-and-dependency-injection.html)).

### 2.4 Bean scopes

A bean definition is a recipe; its scope controls how many instances the container
creates from that recipe ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)):

| Scope | Instances | Notes |
|---|---|---|
| `singleton` | One per bean definition per Spring IoC container (default) | Best for stateless beans ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)) |
| `prototype` | New instance on every lookup or injection point | Use for stateful beans; container does not manage complete lifecycle ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)) |
| `request`, `session`, `application`, `websocket` | Web-aware contexts only | Valid only in a web-aware `ApplicationContext`; using them in a regular container throws `IllegalStateException` ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)) |

The "Spring singleton" is per container and per bean definition, not the GoF singleton
pattern and not one global JVM instance: because the scope is per bean definition, two
bean definitions of the same class each get their own instance, while a prototype
definition supplies a fresh object on each request
([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html);
Book: Spring Start Here, 2021, Ch. 5 PDF pp. 124-126). The container instantiates, configures,
and assembles a prototype object, hands it to the client, and keeps no further record of
it. Initialization callbacks run for prototypes, but destruction callbacks are not invoked
by the container; client code must release resources
([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).

A crucial consequence: injecting a prototype bean into a singleton resolves and injects
the prototype **once**, when the singleton is created. If the singleton needs a fresh
prototype on every call, inject `ObjectProvider`/`ObjectFactory` (or
`jakarta.inject.Provider`) and call it explicitly, or use method injection or a scoped
proxy for web scopes
([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).
The container pre-instantiates singleton beans by default, which surfaces configuration
errors when the context is created rather than at first use
([Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
Boot exposes `spring.main.lazy-initialization` (default `false`) when you deliberately
want lazy initialization of the whole context
([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).

Circular dependencies deserve a special mention. With constructor injection, an
unresolvable cycle is detected when the container tries to create the beans and results
in a `BeanCurrentlyInCreationException`; setter injection can resolve some cycles, but the
documentation recommends avoiding circular dependencies rather than relying on them
([Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
Boot 4.2's `spring.main.allow-circular-references` defaults to `false`, so circular
references fail fast unless you explicitly opt in
([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).

### 2.5 Bean lifecycle callbacks

Lifecycle callbacks let a bean react to the container creating it and shutting it down.
Spring recognizes Jakarta annotations through `CommonAnnotationBeanPostProcessor`:
`jakarta.annotation.PostConstruct` and `jakarta.annotation.PreDestroy` invoke methods at
the same lifecycle point as Spring's callback interfaces ([Using `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html)).
When multiple mechanisms are configured on the same bean, initializers run in this order:

1. Methods annotated with `@PostConstruct`
2. `afterPropertiesSet()` from `InitializingBean`
3. A custom configured `init()` method

Destruction callbacks run in the same order:

1. Methods annotated with `@PreDestroy`
2. `destroy()` from `DisposableBean`
3. A custom configured `destroy()` method

If the same method name is configured for more than one lifecycle mechanism, the method
runs once ([Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)).
`@PostConstruct` and `@PreDestroy` are the recommended annotation-based choices because
they keep bean classes independent of Spring interfaces; the interfaces remain available
when you need container-specific behavior or already have a class implementing them
([Using `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html)).
Annotation injection happens before external property injection, so external XML
configuration can override annotation-driven properties in mixed setups
([Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html)).

The separate `org.springframework.context.Lifecycle` interface is a plain contract for
explicit `start()` and `stop()` notifications; it does not imply auto-startup at context
refresh time. `ApplicationContext` cascades start/stop signals to `Lifecycle`
implementations through a `LifecycleProcessor` when the context receives those signals
([Startup and Shutdown Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)).

## 3. Modern usage (Java 25 / Spring Framework 7.1.1 / Spring Boot 4.2.1)

### 3.1 Constructor injection with an explicit qualifier and configuration bean

This snippet mirrors `code/java-ioc-container-and-beans/`:

```java
@Component
@Qualifier("formal")
public class FormalMessageFormatter implements MessageFormatter {
    @Override
    public String format(String name) {
        return "Hello, " + name;
    }
}

@Service
public class GreetingService {
    private final MessageFormatter formatter;
    private final Clock clock;

    public GreetingService(@Qualifier("formal") MessageFormatter formatter, Clock clock) {
        this.formatter = formatter;
        this.clock = clock;
    }

    public String greet(String name) {
        return formatter.format(name) + " (" + clock.instant() + ")";
    }
}

@Configuration
public class GreetingConfiguration {
    @Bean
    public Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-22T00:00:00Z"), ZoneOffset.UTC);
    }
}
```

`GreetingService` uses a single constructor without `@Autowired`, which is sufficient
for constructor injection; both dependencies are `final`, and the qualifier selects the
intended `MessageFormatter` implementation. The `Clock` bean is created by a `@Bean`
method whose bean name defaults to `clock` ([Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).

### 3.2 Boot application bootstrap and component scanning

```java
@SpringBootApplication
public class IocDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(IocDemoApplication.class, args);
    }
}
```

With the application class in the root package (`bible.ioc`), `@SpringBootApplication`
covers `bible.ioc.app` components and configuration classes automatically, as verified
by `BootContextTest` ([Using `@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html)).

### 3.3 Prototype lookup with `ObjectProvider`

```java
@Bean
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
PrototypeResource prototypeResource(EventLog eventLog) {
    return new PrototypeResource(eventLog);
}

@Bean
SingletonHolder singletonHolder(
        PrototypeResource prototypeResource, ObjectProvider<PrototypeResource> provider) {
    return new SingletonHolder(prototypeResource, provider);
}
```

`SingletonHolder` keeps the one prototype instance injected at creation time and calls
`provider.getObject()` whenever it needs a new instance. Do not inject the prototype
directly into a singleton and expect a new instance on each method call
([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).

### 3.4 Programmatic registration in Framework 7

```java
class GreetingRegistrar implements BeanRegistrar {
    @Override
    public void register(BeanRegistry registry, Environment env) {
        if (!registry.containsBean("registeredGreeting")) {
            registry.registerBean("registeredGreeting", String.class, spec -> spec
                    .description("Registered programmatically")
                    .supplier(context -> "registered:" + env.getProperty("bible.ioc.tag", "default")));
        }
        registry.registerBean("counter", AtomicInteger.class, spec -> spec
                .prototype()
                .description("New counter per lookup")
                .supplier(context -> new AtomicInteger()));
    }
}

@Configuration(proxyBeanMethods = false)
@Import(GreetingRegistrar.class)
class RegistrarConfiguration {
}
```

`BeanRegistrar` is not a component; import it with `@Import` on a `@Configuration` class
and register beans through `BeanRegistry` ([Programmatic Bean Registration](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html)).
`spec.prototype()` creates a new instance per lookup, and `registry.containsBean(...)` is
the conditional-registration check added in Framework 7.1
([BeanRegistry Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistry.html)).

### 3.5 Jakarta lifecycle annotations

From `ScopesAndLifecycleTest.ManagedResource`:

```java
static class ManagedResource implements InitializingBean, DisposableBean {
    @PostConstruct
    void postConstruct() { /* ... */ }

    @Override
    public void afterPropertiesSet() { /* ... */ }

    void customInit() { /* ... */ }

    @PreDestroy
    void preDestroy() { /* ... */ }

    @Override
    public void destroy() { /* ... */ }

    void customDestroy() { /* ... */ }
}
```

Configured with `@Bean(initMethod = "customInit", destroyMethod = "customDestroy")`, this
bean demonstrates the documented callback order
([Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)).
Use `jakarta.annotation.PostConstruct`/`PreDestroy`, not `javax.annotation.*`; Framework
7.0 no longer supports the `javax` annotations
([Framework 7.0 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)).

## 4. What changed, deprecated, or removed

The pinned versions are Java 25, Spring Framework 7.1.1 (managed by Boot 4.2.1), and
Spring Boot 4.2.1. The following items are specific to this line and to runtime defaults
that affect bean wiring:

| Feature / behavior | Status | Since | Replacement / notes |
|---|---|---|---|
| `javax.annotation` and `javax.inject` annotation support | **Removed** | Framework 7.0 | Use `jakarta.annotation` (`@PostConstruct`, `@PreDestroy`, `@Resource`) and `jakarta.inject` (`@Inject`, `@Named`); old `javax` annotations are no longer supported ([Release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)) |
| `BeanRegistrar` / `BeanRegistry` programmatic registration | **New** | Framework 7.0 | Implement `BeanRegistrar`, import via `@Import`, register through `BeanRegistry`; `BeanRegistry.Spec` supports `prototype()`, `lazyInit()`, `supplier(...)`, `description(...)`, etc. ([Reference](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html); [Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html)) |
| `ConfigurationBeanNameGenerator` for `@Bean` names | **New** | Framework 7.0 | Custom generator can replace the default method-name convention; `name` attribute still overrides individual methods ([Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)) |
| `BeanRegistry.containsBean(...)` overloads | **New** | Framework 7.1 | Enables conditional registration checks in reusable `BeanRegistrar` implementations ([Framework 7.1 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)) |
| `PropertyAccessorUtils` | **Deprecated** | Framework 7.1 | Replaced by `PropertyPath` and its dedicated parser for bean property paths ([Framework 7.1 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)) |
| Hibernate Validator 9.2 `BeanProvider` integration | **Supported** | Framework 7.1.1 | Framework 7.1.1 adapts Hibernate Validator 9.2's `BeanProvider` mechanism to the containing `ApplicationContext` ([Framework 7.1 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes)) |
| Bean overriding | **Warning: will be deprecated** | Documented in 7.x | Framework docs warn overriding will be deprecated; prefer unique names and explicit composition ([Bean definition](https://docs.spring.io/spring-framework/reference/core/beans/definition.html)) |
| `@Primary` / `@Qualifier` | **Available** | Existing | Still the standard selection tools; `@Fallback` (since 6.2) marks last-resort candidates ([`@Fallback` Javadoc](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/context/annotation/Fallback.html)) |

Current Spring Boot 4.2 defaults that shape bean creation:

| Property | Boot 4.2 default | Effect |
|---|---|---|
| `spring.main.allow-bean-definition-overriding` | `false` | Registering a duplicate bean name fails startup instead of silently replacing a definition ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)) |
| `spring.main.allow-circular-references` | `false` | Circular bean references are rejected; set to `true` only as a temporary migration escape hatch ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)) |
| `spring.main.lazy-initialization` | `false` | Singleton beans are eagerly initialized by default; `true` defers creation and can hide configuration errors until first use ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)) |

Book-era caveat: Spring Start Here (2021) is a Spring Framework 5-era book whose examples
import `javax.annotation` and add `javax.annotation-api` (Book: Spring Start Here, 2021,
Ch. 2 PDF pp. 68-69). Framework 7.0 no longer supports `javax.annotation`/`javax.inject`; use
`jakarta.annotation` and add the Jakarta API artifact if your build does not already
provide it ([Framework 7.0 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes);
[Using `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html)).

## 5. Alternatives and trade-offs

- **Constructor injection vs setter injection vs field injection.** Constructor injection
  makes dependencies mandatory and explicit, allows `final` fields, and guarantees a
  fully initialized object; setter injection suits optional collaborators; field injection
  is concise but hides dependencies, prevents `final` fields, and forces reflection-based
  tests when the class is used outside Spring. The reference documentation advocates
  constructor injection and reserves setters for optional dependencies
  ([Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
- **Component scanning vs explicit `@Bean` methods.** Scanning is convenient for your own
  `@Component`/`@Service`/`@Repository` classes ([Classpath Scanning](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html));
  `@Bean` methods give you explicit control when constructing third-party classes that
  cannot carry annotations or when several beans share one type
  ([Basic Concepts](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html)).
  Mixing both is normal; keep the scan root as narrow as practical.
- **Annotations vs XML/Groovy metadata.** Annotation-based configuration is the default
  style in Boot, but XML and other metadata formats remain supported options for external
  configuration and legacy systems ([Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html)).
  Annotation injection runs before external property injection, so external values can
  override annotation-driven properties in mixed approaches
  ([Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html)).
- **`@Bean`/`@Import` vs `BeanRegistrar`.** `@Bean` is simpler and more readable for a
  fixed set of beans; `BeanRegistrar` is designed for conditional or loop-driven
  programmatic registration and integrates with `Environment` and AOT processing
  ([Programmatic Bean Registration](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html)).
- **Singleton vs prototype vs web scopes.** Singletons minimize allocation and are easy
  to share, but they must be stateless or thread-safe; prototypes isolate mutable state
  per use at the cost of manual lifecycle cleanup; web scopes tie beans to request,
  session, application, or WebSocket lifetimes and require a web-aware context
  ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).
- **`@Primary` vs `@Fallback` vs `@Qualifier`.** Use `@Primary` when one bean is the
  obvious default, `@Fallback` to rank alternatives behind regular candidates, and
  `@Qualifier` when call sites should choose among peers by semantic label
  ([`@Primary`/`@Fallback`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html);
  [Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)).
- **Annotation lifecycle callbacks vs `InitializingBean`/`DisposableBean` vs XML/`@Bean`
  methods.** `@PostConstruct`/`@PreDestroy` keep code decoupled from Spring; interface
  callbacks are useful when the class already implements Spring contracts or needs
  programmatic ordering; custom `initMethod`/`destroyMethod` work well for third-party
  classes. All mechanisms can coexist in the documented order ([Lifecycle Callbacks](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)).

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| A required collaborator that must never be `null` | Constructor parameter with `final` field | Field injection; optional setters for required state |
| An optional collaborator with a safe default | Setter injection or `@Autowired(required = false)` with a default field value | Requiring a nullable dependency in the constructor |
| Multiple beans of one type | `@Qualifier` at injection points, or `@Primary`/`@Fallback` for defaults | Relying on bean-name matching without `-parameters` or without clear naming |
| Need a new instance of a stateful/prototype bean on demand | Inject `ObjectProvider<T>` or `jakarta.inject.Provider<T>` and call it per use | Injecting a prototype directly into a singleton and expecting fresh instances |
| Bean for a third-party class or configuration value | `@Bean` method in `@Configuration` | Trying to annotate a class you do not own |
| Conditional or loop-generated bean definitions | `BeanRegistrar` + `BeanRegistry` (+ `containsBean` in 7.1) | Copy-pasting many `@Bean` methods with duplicated conditions |
| Bean must react to container start/stop | `Lifecycle` (`start`/`stop`/`isRunning`) for explicit signals, `@PostConstruct`/`@PreDestroy` for lifecycle callbacks | Assuming `Lifecycle` auto-starts at refresh |
| Wiring fails on a circular dependency | Redesign to break the cycle (extract collaborator or use events) | Turning on `spring.main.allow-circular-references=true` permanently |
| New Boot project layout | Main class in a root package above components; `@SpringBootApplication` | Putting the main class in the default package |

## 7. Production checklist

- [ ] Required dependencies are constructor-injected into `final` fields; setters or
      `required = false` are only used for genuinely optional dependencies.
- [ ] Component scan root is a real package (never the default package) and contains only
      components you intend to register.
- [ ] Every ambiguous type has an explicit resolution rule: `@Primary`, `@Fallback`, or
      `@Qualifier` at injection points; parameter-name-based resolution is not assumed
      unless `-parameters` is enabled.
- [ ] No constructor dependency cycles; `spring.main.allow-circular-references` remains
      `false` in production unless a documented migration needs a temporary exception.
- [ ] Bean names and definitions are unique; do not rely on bean overriding, which Boot
      disables by default and Framework docs plan to deprecate.
- [ ] Stateful beans use prototype scope or web scopes appropriately; singletons are
      stateless or thread-safe.
- [ ] Prototype resources are released by caller code or a custom cleanup mechanism;
      do not rely on `@PreDestroy` for prototype beans.
- [ ] Lifecycle annotations use `jakarta.annotation.PostConstruct` / `@PreDestroy`, and
      expensive initialization is not hidden in constructors.
- [ ] Destruction side effects of `AutoCloseable`/`close`/`shutdown` methods are
      intentional; annotate with `destroyMethod = ""` when inference would be wrong.
- [ ] Boot context starts eagerly (`spring.main.lazy-initialization=false`) so missing
      dependencies fail at startup; switch to lazy only with a deliberate trade-off.
- [ ] Custom `@Configuration` classes with proxied `@Bean` methods are not `final` and do
      not declare `private`/`final` `@Bean` methods.
- [ ] Framework 7 migration removes every `javax.annotation` and `javax.inject` import
      and dependency in favor of `jakarta.*`.

## 8. Pitfalls

1. **Injecting a prototype into a singleton.** The prototype is resolved once when the
   singleton is created; the singleton keeps that single instance. Use `ObjectProvider` or
   method injection when each call needs a new object
   ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).
2. **Expecting prototype destruction callbacks.** Configuration destruction callbacks
   are not called for prototype-scoped beans; the container hands them off and forgets
   them ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).
3. **Calling one `@Bean` method directly from another in lite mode.** On plain
   `@Component` classes or with `@Configuration(proxyBeanMethods = false)`, a direct call
   is ordinary Java and creates a new instance instead of returning the container-managed
   singleton ([Using `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html)).
4. **Circular constructor dependencies.** The container throws
   `BeanCurrentlyInCreationException`; enabling circular references does not fix the
   design, it only reorders construction. Split responsibilities or inject a provider
   instead (Book: Spring Start Here, 2021, Ch. 3 PDF pp. 90-92;
   [Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)).
5. **Relying on parameter-name resolution.** Matching injection-point names to bean names
   requires the `-parameters` compiler flag; without it, rename or add `@Qualifier`
   ([Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)).
6. **Using `javax.annotation` on Framework 7.** `javax.annotation` and `javax.inject`
   annotations are no longer supported; use `jakarta.annotation`/`jakarta.inject`
   ([Framework 7.0 release notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)).
7. **Assuming `@Bean` overrides are always allowed.** Boot 4.2 disables bean definition
   overriding by default, and Framework docs warn overriding will be deprecated; give
   each bean a unique name or use a `@Primary`/qualifier design
   ([Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html)).
8. **Using web scopes outside a web context.** `request`, `session`, `application`, and
   `websocket` scopes are valid only in a web-aware `ApplicationContext`; a regular
   container throws `IllegalStateException`
   ([Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)).
9. **Unintended destruction via inferred `close`/`shutdown`.** Java configuration calls a
   public `close` or `shutdown` method automatically on context shutdown; disable with
   `@Bean(destroyMethod = "")` when that is not desired
   ([Using `@Bean`](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html)).
10. **Too much work in constructors or `@PostConstruct`.** Initialization should validate
    wiring and prepare cheap state; long-running startup work in a singleton blocks
    context refresh.

## 9. Verified example

Path: `code/java-ioc-container-and-beans/`

Main sources:

- `IocDemoApplication.java` — `@SpringBootApplication` entry point.
- `app/GreetingConfiguration.java` — `@Configuration` with a deterministic `Clock` bean.
- `app/GreetingService.java` — constructor injection with `@Qualifier("formal")` and no
  `@Autowired` on its single constructor.
- `app/FormalMessageFormatter.java` — `@Component` + `@Qualifier("formal")` implementation.
- `app/MessageFormatter.java` — dependency interface.

Tests (12 total):

- `BootContextTest.java` — Boot context scans components and injects the `Clock` bean.
- `InjectionTest.java` — `@Primary`/`@Fallback`/`@Qualifier`, collection and map injection,
  optional field injection, empty multi-element resolution, and circular dependency root
  cause `BeanCurrentlyInCreationException`.
- `BeanNamingAndOverrideTest.java` — `@Bean` method naming, explicit `name`, decapitalized
  component names including `URLMapping`, Framework override rejection, and Boot default
  bean-override rejection.
- `BeanRegistrarTest.java` — `BeanRegistrar` with `containsBean`, environment condition,
  and prototype supplier.
- `ScopesAndLifecycleTest.java` — exact `@PostConstruct` → `InitializingBean` →
  `initMethod` and `@PreDestroy` → `DisposableBean` → `destroyMethod` order, inferred
  `close`/`shutdown` callbacks with `destroyMethod = ""` opt-out, and prototype
  injection/lookup behavior.

Build (run on 2026-12-22 with Eclipse Temurin 25.0.5.1+2-LTS and Gradle 9.9.4; the Boot
4.2.1 BOM resolves Spring Framework 7.1.1, verified with `dependencyInsight` for
`spring-beans:7.1.1`):

```bash
cd code/java-ioc-container-and-beans
./gradlew build --console=plain    # BUILD SUCCESSFUL — 12 tests, 0 failures
```

## 10. Self-check

1. What is the difference between the Spring IoC container (`BeanFactory`/`ApplicationContext`)
   and dependency injection?
2. Name five metadata fields carried by a `BeanDefinition`.
3. How does Spring derive default bean names for `@Component` classes and `@Bean` methods?
   What special case applies to `URLMapping`?
4. Why is constructor injection recommended for mandatory dependencies, and when should
   you use setter injection instead?
5. What happens when a bean has multiple constructors and you want Spring to use a
   specific one?
6. What is the difference between `@Primary`, `@Fallback`, and `@Qualifier`?
7. How does `@Autowired` handle a missing dependency for a field versus a single-constructor
   collection parameter?
8. What is the scope of a Spring singleton, and why does injecting a prototype into a
   singleton produce only one prototype instance? How do you obtain fresh instances?
9. List the initialization callback order and the destruction callback order.
10. What changed in Framework 7.0 for `javax.annotation`/`javax.inject`, and what is
    `BeanRegistrar`?
11. What are the default values of `spring.main.allow-bean-definition-overriding`,
    `spring.main.allow-circular-references`, and `spring.main.lazy-initialization` in
    Boot 4.2?
12. Why must a `@Bean` method in a regular `@Configuration` class not be `private` or
    `final`?

## 11. Sources

| # | Source | Tier | Locator | Verified |
|---|---|---|---|---|
| 1 | [Spring Framework: Introduction to the IoC Container and Beans](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html) | official | Introduction | 2026-12-22 |
| 2 | [Spring Framework: Container Overview](https://docs.spring.io/spring-framework/reference/core/beans/basics.html) | official | Container Overview; Configuration Metadata | 2026-12-22 |
| 3 | [Spring Framework: Bean Overview](https://docs.spring.io/spring-framework/reference/core/beans/definition.html) | official | Bean Overview; Overriding Beans; Naming Beans | 2026-12-22 |
| 4 | [Spring Framework: Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html) | official | Dependency Injection; Circular dependencies | 2026-12-22 |
| 5 | [Spring Framework: Annotation-based Container Configuration](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html) | official | Annotation support; injection order | 2026-12-22 |
| 6 | [Spring Framework: Using `@Autowired`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html) | official | Using @Autowired; Constructor resolution | 2026-12-22 |
| 7 | [Spring Framework: `@Primary` or `@Fallback`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html) | official | Fine-tuning autowiring | 2026-12-22 |
| 8 | [Spring Framework: Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html) | official | Fine-tuning with Qualifiers | 2026-12-22 |
| 9 | [Spring Framework: `@PostConstruct` and `@PreDestroy`](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html) | official | Using @PostConstruct and @PreDestroy | 2026-12-22 |
| 10 | [Spring Framework: Customizing the Nature of a Bean](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html) | official | Lifecycle Callbacks; Combining Lifecycle Mechanisms; Startup and Shutdown Callbacks | 2026-12-22 |
| 11 | [Spring Framework: Bean Scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html) | official | Bean Scopes; Singleton; Prototype; Singleton with Prototype Dependencies | 2026-12-22 |
| 12 | [Spring Framework: Basic Concepts: `@Bean` and `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html) | official | @Bean; @Configuration; lite mode | 2026-12-22 |
| 13 | [Spring Framework: Using `@Configuration`](https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html) | official | Inter-bean dependencies; proxyBeanMethods | 2026-12-22 |
| 14 | [Spring Framework: Using the `@Bean` Annotation](https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html) | official | Bean naming; lifecycle callbacks; destroy inference; scope | 2026-12-22 |
| 15 | [Spring Framework: Classpath Scanning and Managed Components](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html) | official | Stereotypes; scanning | 2026-12-22 |
| 16 | [Spring Framework: JSR-330 Standard Annotations](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html) | official | @Inject; @Named; Provider | 2026-12-22 |
| 17 | [Spring Framework: Programmatic Bean Registration](https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html) | official | BeanRegistrar; BeanRegistry | 2026-12-22 |
| 18 | [Spring Framework: Container Extension Points](https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html) | official | BeanPostProcessor; BeanFactoryPostProcessor | 2026-12-22 |
| 19 | [Spring Framework 7.0 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes) | official | Removed javax.annotation/javax.inject; Programmatic Bean Registration | 2026-12-22 |
| 20 | [Spring Framework 7.1 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes) | official | Deprecations; Bean presence checks; Hibernate Validator 9.2 support | 2026-12-22 |
| 21 | [BeanRegistrar Javadoc (7.1.1)](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html) | official | BeanRegistrar contract | 2026-12-22 |
| 22 | [BeanRegistry Javadoc (7.1.1)](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistry.html) | official | BeanRegistry; Spec; containsBean | 2026-12-22 |
| 23 | [Fallback Javadoc (7.1.1)](https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/context/annotation/Fallback.html) | official | Fallback semantics | 2026-12-22 |
| 24 | [Spring Boot 4.2: Spring Beans and Dependency Injection](https://docs.spring.io/spring-boot/4.2/reference/using/spring-beans-and-dependency-injection.html) | official | Constructor injection; component scanning | 2026-12-22 |
| 25 | [Spring Boot 4.2: Using `@SpringBootApplication`](https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html) | official | Annotation features | 2026-12-22 |
| 26 | [Spring Boot 4.2: Structuring Your Code](https://docs.spring.io/spring-boot/4.2/reference/using/structuring-your-code.html) | official | Root package; default package | 2026-12-22 |
| 27 | [Spring Boot 4.2: Application Properties](https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html) | official | spring.main defaults | 2026-12-22 |
| 28 | Pro Spring Boot 4, 4th Edition (2026) | book | Ch. 1 PDF pp. 34-36 | 2026-12-22 |
| 29 | Learning Spring Boot 4, 4th Edition (2026) | book | Ch. 1 PDF pp. 31-32; Ch. 2 PDF pp. 62-64 | 2026-12-22 |
| 30 | Spring Start Here (2021) | book | Ch. 2 PDF pp. 57-69; Ch. 3 PDF pp. 90-92; Ch. 5 PDF pp. 124-126 | 2026-12-22 |
| 31 | Research packet `sources/excerpts/02-ioc-container-and-beans.md` | internal | full excerpts and locators | 2026-12-22 |

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: research packet authored; draft written; runnable Gradle module
  `code/java-ioc-container-and-beans/` built with 12 passing tests; fresh-context
  independent verification passed (5 minor findings fixed); status set to `verified`.
