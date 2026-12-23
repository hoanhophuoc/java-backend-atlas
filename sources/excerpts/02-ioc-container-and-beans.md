---
id: packet.02-ioc-container-and-beans
chapter: 02.ioc-container-and-beans
created: 2026-12-22
updated: 2026-12-22
versions: { java: "25", spring-framework: "7.1.1", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: IoC Container, Dependency Injection, and Bean Lifecycle

## Questions to answer

1. What do Inversion of Control, the Spring IoC container, and dependency injection
   mean, and how do `BeanFactory` and `ApplicationContext` differ?
2. How does the container turn bean definitions and configuration metadata into wired
   objects? What is in a `BeanDefinition`, and how are beans named?
3. How do constructor and setter injection compare, and how does `@Autowired` resolve
   dependencies (`@Primary`, `@Fallback`, `@Qualifier`, collection/map injection,
   `required=false`, circular dependencies)?
4. How do component scanning, stereotypes, `@Configuration`, and `@Bean` register
   beans in Spring Framework 7.1 and Spring Boot 4.2?
5. What are the bean scopes, and what are the lifecycle callback order and gotchas
   (singleton/prototype interaction, prototype destruction, eager/lazy creation)?
6. What changed, was deprecated, or was removed for this topic in Spring Framework 7.0,
   7.1, 7.1.1, Spring Boot 4.2.1, and Java 27 (`jakarta.*` vs `javax.*`,
   `BeanRegistrar`, bean overriding, `PropertyAccessorUtils`)?
7. What Boot defaults matter for bean definitions and circular references?
8. What deterministic example can verify constructor/qualifier wiring, bean naming,
   scopes, lifecycle order, and Boot component scanning on Java 27?

## Version pin

- Spring Boot 4.2.1 (18 December 2026) manages Spring Framework 7.1.1
  (`<spring-framework.version>7.1.1</spring-framework.version>` in
  `https://repo1.maven.org/maven2/org/springframework/boot/spring-boot-dependencies/4.2.1/spring-boot-dependencies-4.2.1.pom`,
  checked 2026-12-22; release notes
  `https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1`).
- Spring Framework 7.1.1 (17 December 2026) live reference pages report
  `<meta name="version" content="7.1.1">`; accessed 2026-12-22.
- Java 27 LTS; Boot 4.2 supports Java 17 through 27.

## Official sources (tier 1)

### spring-framework-beans-introduction: Introduction to the Spring IoC Container and Beans
- URL: https://docs.spring.io/spring-framework/reference/core/beans/introduction.html
- Version: Spring Framework 7.1.1 reference (page meta version 7.1.1)
- Accessed: 2026-12-22
- Locator: Introduction
- Verbatim excerpts:
  > "Dependency injection (DI) is a specialized form of IoC, whereby objects define
  > their dependencies (that is, the other objects they work with) only through
  > constructor arguments, arguments to a factory method, or properties that are set
  > on the object instance after it is constructed or returned from a factory method.
  > The IoC container then injects those dependencies when it creates the bean."
  > "It is a POJO that has no dependencies on container specific interfaces, base
  > classes, or annotations."
  > `ApplicationContext` is a sub-interface of `BeanFactory` and adds: "Easier
  > integration with Spring's AOP features"; "Message resource handling"; "Event
  > publication"; "Application-layer specific contexts such as the
  > `WebApplicationContext` for use in web applications."
  > "A bean is an object that is instantiated, assembled, and managed by a Spring IoC
  > container."

### spring-framework-beans-basics: Container Overview
- URL: https://docs.spring.io/spring-framework/reference/core/beans/basics.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Container Overview; Configuration Metadata
- Verbatim excerpts:
  > "The `org.springframework.context.ApplicationContext` interface represents the
  > Spring IoC container and is responsible for instantiating, configuring, and
  > assembling the beans. The container gets its instructions on the components to
  > instantiate, configure, and assemble by reading configuration metadata."
  > "The configuration metadata can be represented as annotated component classes,
  > configuration classes with factory methods, or external XML files or Groovy
  > scripts."
  > "In a Spring Boot scenario, the application context is implicitly bootstrapped for
  > you based on common setup conventions."
  > "Java configuration typically uses `@Bean`-annotated methods within a
  > `@Configuration` class, each corresponding to one bean definition."

### spring-framework-bean-definition: Bean Overview
- URL: https://docs.spring.io/spring-framework/reference/core/beans/definition.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Bean Overview; Overriding Beans; Naming Beans; Aliasing a Bean outside the Bean Definition
- Verbatim excerpts:
  > `BeanDefinition` metadata properties table: Class; Name; Scope; Constructor
  > arguments; Properties; Autowiring mode; Lazy initialization mode; Initialization
  > method; Destruction method.
  > "Bean overriding occurs when a bean is registered using an identifier that is
  > already allocated. While bean overriding is possible, it makes the configuration
  > harder to read."
  > "WARNING: Bean overriding will be deprecated in a future release."
  > "To disable bean overriding altogether, you can set the
  > `allowBeanDefinitionOverriding` flag to `false` on the `ApplicationContext`
  > before it is refreshed. In such a setup, an exception is thrown if bean
  > overriding is used."
  > "If you use Java Configuration, a corresponding `@Bean` method always silently
  > overrides a scanned bean class with the same component name as long as the return
  > type of the `@Bean` method matches that bean class."
  > "The convention is to use the standard Java convention for instance field names
  > when naming beans. That is, bean names start with a lowercase letter and are
  > camel-cased from there."
  > "With component scanning in the classpath, Spring generates bean names for unnamed
  > components ... taking the simple class name and turning its initial character to
  > lower-case ... in the (unusual) special case when there is more than one character
  > and both the first and second characters are upper case, the original casing gets
  > preserved. These are the same rules as defined by
  > `java.beans.Introspector.decapitalize`."
  > "While overriding existing metadata and existing singleton instances is supported
  > to some degree, the registration of new beans at runtime (concurrently with live
  > access to the factory) is not officially supported and may lead to concurrent
  > access exceptions, inconsistent state in the bean container, or both."

### spring-framework-di-collaborators: Dependency Injection
- URL: https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Dependency Injection; Constructor-based Dependency Injection; Constructor-based or setter-based DI?; Circular dependencies; Dependency Resolution Process
- Verbatim excerpts:
  > "Since you can mix constructor-based and setter-based DI, it is a good rule of
  > thumb to use constructors for mandatory dependencies and setter methods or
  > configuration methods for optional dependencies."
  > "The Spring team generally advocates constructor injection, as it lets you
  > implement application components as immutable objects and ensures that required
  > dependencies are not `null`. Furthermore, constructor-injected components are
  > always returned to the client (calling) code in a fully initialized state."
  > "Setter injection should primarily only be used for optional dependencies that
  > can be assigned reasonable default values within the class."
  > "If you use predominantly constructor injection, it is possible to create an
  > unresolvable circular dependency scenario ... the Spring IoC container detects
  > this circular reference at runtime, and throws a
  > `BeanCurrentlyInCreationException`."
  > "although it is not recommended, you can configure circular dependencies with
  > setter injection."
  > "`ApplicationContext` implementations by default pre-instantiate singleton beans.
  > At the cost of some upfront time and memory to create these beans before they are
  > actually needed, you discover configuration issues when the `ApplicationContext`
  > is created, not later."

### spring-framework-annotation-config: Annotation-based Container Configuration
- URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Annotation-based Container Configuration
- Verbatim excerpts:
  > "Spring uses `BeanPostProcessors` in conjunction with annotations to make the core
  > IOC container aware of specific annotations."
  > "Spring provides support for JSR-250 annotations, such as `@PostConstruct` and
  > `@PreDestroy`, as well as support for JSR-330 (Dependency Injection for Java)
  > annotations contained in the `jakarta.inject` package such as `@Inject` and
  > `@Named`."
  > "Annotation injection is performed before external property injection. Thus,
  > external configuration (for example, XML-specified bean properties) effectively
  > overrides the annotations for properties when wired through mixed approaches."
  > "Technically, you can register the post-processors as individual bean definitions,
  > but they are implicitly registered in an `AnnotationConfigApplicationContext`
  > already."

### spring-framework-autowired: Using `@Autowired`
- URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Using `@Autowired`; Self Injection; Constructor resolution
- Verbatim excerpts:
  > "An `@Autowired` annotation on such a constructor is not necessary if the target
  > bean defines only one constructor. However, if several constructors are available
  > and there is no primary or default constructor, at least one of the constructors
  > must be annotated with `@Autowired` in order to instruct the container which one
  > to use."
  > "You can apply `@Autowired` to methods with arbitrary names and multiple
  > arguments".
  > "You can apply `@Autowired` to fields as well and even mix it with constructors".
  > "Even typed `Map` instances can be autowired as long as the expected key type is
  > `String`. The map values are all beans of the expected type, and the keys are the
  > corresponding bean names".
  > "By default, autowiring fails when no matching candidate beans are available for
  > a given injection point. In the case of a declared array, collection, or map, at
  > least one matching element is expected."
  > "setting the `required` attribute to `false` indicates that the corresponding
  > property is optional for autowiring purposes, and the property will be ignored if
  > it cannot be autowired."
  > Constructor/factory arguments are "effectively required by default but with a few
  > special rules in a single-constructor scenario, such as multi-element injection
  > points (arrays, collections, maps) resolving to empty instances if no matching
  > beans are available."
  > "Only one constructor of any given bean class may declare `@Autowired` with the
  > `required` attribute set to `true` ... If a class only declares a single
  > constructor to begin with, it will always be used, even if not annotated."
  > "`@Autowired` also considers self references for injection ... self injection is
  > a fallback mechanism. Regular dependencies on other components always have
  > precedence."
- Note: `jakarta.inject.Inject` can be used in place of `@Autowired`.

### spring-framework-autowired-primary: `@Primary` or `@Fallback`
- URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Fine-tuning Annotation-based Autowiring with `@Primary` or `@Fallback`
- Verbatim excerpts:
  > "`@Primary` indicates that a particular bean should be given preference when
  > multiple beans are candidates to be autowired to a single-valued dependency. If
  > exactly one primary bean exists among the candidates, it becomes the autowired
  > value."
  > "Alternatively, as of 6.2, there is a `@Fallback` annotation for demarcating any
  > beans other than the regular ones to be injected. If only one regular bean is
  > left, it is effectively primary as well."

### spring-framework-autowired-qualifiers: Qualifiers
- URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Fine-tuning Annotation-based Autowiring with Qualifiers
- Verbatim excerpts:
  > "`@Primary` and `@Fallback` are effective ways to use autowiring by type with
  > several instances when one primary (or non-fallback) candidate can be determined.
  > When you need more control over the selection process, you can use Spring's
  > `@Qualifier` annotation."
  > "You can also specify the `@Qualifier` annotation on individual constructor
  > arguments or method parameters".
  > "For a fallback match, the bean name is considered a default qualifier value."
  > "Qualifiers also apply to typed collections ... all matching beans, according to
  > the declared qualifiers, are injected as a collection. This implies that
  > qualifiers do not have to be unique. Rather, they constitute filtering criteria."
  > "If there is no other resolution indicator (such as a qualifier, a primary marker,
  > or a fallback marker), for a non-unique dependency situation, Spring matches the
  > injection point name (that is, the field name or parameter name) against the
  > target bean names and chooses the same-named candidate".
  > "Since version 6.1, this requires the `-parameters` Java compiler flag to be
  > present."

### spring-framework-postconstruct-predestroy: Using `@PostConstruct` and `@PreDestroy`
- URL: https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/postconstruct-and-predestroy-annotations.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Using `@PostConstruct` and `@PreDestroy`
- Verbatim excerpts:
  > "The `CommonAnnotationBeanPostProcessor` not only recognizes the `@Resource`
  > annotation but also the JSR-250 lifecycle annotations:
  > `jakarta.annotation.PostConstruct` and `jakarta.annotation.PreDestroy`."
  > "a method carrying one of these annotations is invoked at the same point in the
  > lifecycle as the corresponding Spring lifecycle interface method or explicitly
  > declared callback method."
  > "the entire `javax.annotation` package got separated from the core Java modules
  > in JDK 9 and eventually removed in JDK 11. As of Jakarta EE 9, the package lives
  > in `jakarta.annotation` now. If needed, the `jakarta.annotation-api` artifact
  > needs to be obtained via Maven Central now".

### spring-framework-bean-lifecycle: Customizing the Nature of a Bean
- URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Lifecycle Callbacks; Combining Lifecycle Mechanisms; Startup and Shutdown Callbacks
- Verbatim excerpts:
  > "Multiple lifecycle mechanisms configured for the same bean, with different
  > initialization methods, are called as follows:
  > 1. Methods annotated with `@PostConstruct`
  > 2. `afterPropertiesSet()` as defined by the `InitializingBean` callback interface
  > 3. A custom configured `init()` method
  > Destroy methods are called in the same order:
  > 1. Methods annotated with `@PreDestroy`
  > 2. `destroy()` as defined by the `DisposableBean` callback interface
  > 3. A custom configured `destroy()` method"
  > "if the same method name is configured ... for more than one of these lifecycle
  > mechanisms, that method is run once".
  > "The regular `org.springframework.context.Lifecycle` interface is a plain
  > contract for explicit start and stop notifications and does not imply
  > auto-startup at context refresh time."

### spring-framework-bean-scopes: Bean Scopes
- URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Bean Scopes; The Singleton Scope; The Prototype Scope; Singleton Beans with Prototype-bean Dependencies; Scoped Beans as Dependencies
- Verbatim excerpts:
  > Scope table: "singleton" is the default and "Scopes a single bean definition to a
  > single object instance for each Spring IoC container."; "prototype" scopes a
  > single bean definition to any number of object instances; "request", "session",
  > "application", "websocket" are "Only valid in the context of a web-aware Spring
  > `ApplicationContext`."
  > "The scope of the Spring singleton is best described as being per-container and
  > per-bean." ... "if you define one bean for a particular class in a single Spring
  > container, the Spring container creates one and only one instance of the class
  > defined by that bean definition."
  > "The non-singleton prototype scope of bean deployment results in the creation of
  > a new bean instance every time a request for that specific bean is made."
  > "As a rule, you should use the prototype scope for all stateful beans and the
  > singleton scope for stateless beans."
  > "although initialization lifecycle callback methods are called on all objects
  > regardless of scope, in the case of prototypes, configured destruction lifecycle
  > callbacks are not called. The client code must clean up prototype-scoped objects
  > and release expensive resources that the prototype beans hold."
  > "if you dependency-inject a prototype-scoped bean into a singleton-scoped bean,
  > a new prototype bean is instantiated and then dependency-injected into the
  > singleton bean. The prototype instance is the sole instance that is ever supplied
  > to the singleton-scoped bean."
  > "You may also declare your injection point ... as `ObjectFactory<MyTargetBean>`,
  > allowing for a `getObject()` call to retrieve the current instance on demand
  > every time it is needed".
  > "As an extended variant, you may declare `ObjectProvider<MyTargetBean>` which
  > delivers several additional access variants, including `getIfAvailable` and
  > `getIfUnique`."
  > "The JSR-330 variant of this is called `Provider`".

### spring-framework-java-basic-concepts: Basic Concepts: `@Bean` and `@Configuration`
- URL: https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Basic Concepts: `@Bean` and `@Configuration`
- Verbatim excerpts:
  > "The `@Bean` annotation is used to indicate that a method instantiates,
  > configures, and initializes a new object to be managed by the Spring IoC
  > container."
  > "Annotating a class with `@Configuration` indicates that its primary purpose is
  > as a source of bean definitions. Furthermore, `@Configuration` classes let
  > inter-bean dependencies be defined by calling other `@Bean` methods in the same
  > class."
  > "When `@Bean` methods are declared within classes that are not annotated with
  > `@Configuration`, or when `@Configuration(proxyBeanMethods=false)` is declared,
  > they are referred to as being processed in a \"lite\" mode ... A custom Java call
  > to such a method will not get intercepted by the container and therefore behaves
  > just like a regular method call, creating a new instance every time rather than
  > reusing an existing singleton (or scoped) instance for the given bean."

### spring-framework-configuration-annotation: Using `@Configuration`
- URL: https://docs.spring.io/spring-framework/reference/core/beans/java/configuration-annotation.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Injecting Inter-bean Dependencies; Further Information About How Java-based Configuration Works Internally
- Verbatim excerpts:
  > "Calls to `@Bean` methods on `@Configuration` classes can also be used to define
  > inter-bean dependencies."
  > "This method of declaring inter-bean dependencies works only when the `@Bean`
  > method is declared within a `@Configuration` class. You cannot declare inter-bean
  > dependencies by using plain `@Component` classes."
  > `@Configuration` classes with `proxyBeanMethods` enabled (the default) subclass
  > the configuration class so calls between `@Bean` methods are intercepted and
  > redirected to the container's lifecycle management; with `proxyBeanMethods=false`
  > or non-`@Configuration` classes, cross-method calls are not intercepted.

### spring-framework-bean-annotation: Using the `@Bean` Annotation
- URL: https://docs.spring.io/spring-framework/reference/core/beans/java/bean-annotation.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Declaring a Bean; Customizing Bean Naming; Receiving Lifecycle Callbacks; Using the `@Scope` Annotation; Further Information About How Java-based Configuration Works Internally
- Verbatim excerpts:
  > "By default, the bean name is the same as the method name (unless a different bean
  > name generator is configured)."
  > "By default, configuration classes use a `@Bean` method's name as the name of the
  > resulting bean. However, as of Spring Framework 7.0, you can change this default
  > strategy by configuring a custom `ConfigurationBeanNameGenerator` ... For
  > individual `@Bean` methods, the default or generator-derived name can be
  > overridden with the `name` attribute".
  > "You can use the `@Bean` annotation in a `@Configuration`-annotated or in a
  > `@Component`-annotated class."
  > "The `@Bean` annotation supports specifying arbitrary initialization and
  > destruction callback methods, much like Spring XML's `init-method` and
  > `destroy-method` attributes".
  > "By default, beans defined with Java configuration that have a public `close` or
  > `shutdown` method are automatically enlisted with a destruction callback. If you
  > have a public `close` or `shutdown` method and you do not wish for it to be called
  > when the container shuts down, you can add `@Bean(destroyMethod = \"\")` to your
  > bean definition to disable the default `(inferred)` mode."
  > "The default scope is `singleton`, but you can override this with the `@Scope`
  > annotation".
  > "regular `@Bean` methods in `@Configuration` classes need to be overridable --
  > that is, they must not be declared as `private` or `final`."

### spring-framework-classpath-scanning: Classpath Scanning and Managed Components
- URL: https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: `@Component` and Further Stereotype Annotations; Automatically Detecting Classes and Registering Bean Definitions; Using Filters to Customize Scanning
- Verbatim excerpts:
  > "`@Component` is a generic stereotype for any Spring-managed component.
  > `@Repository`, `@Service`, and `@Controller` are specializations of `@Component`
  > for more specific use cases (in the persistence, service, and presentation
  > layers, respectively)."
  > "To autodetect these classes and register the corresponding beans, you need to add
  > `@ComponentScan` to your `@Configuration` class, where the `basePackages`
  > attribute is configured with a common parent package for the two classes."
  > "Many of the annotations provided by Spring can be used as meta-annotations in your
  > own code."

### spring-framework-standard-annotations: Using JSR-330 Standard Annotations
- URL: https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Dependency Injection with `@Inject` and `@Named`; `@Named`: Standard Equivalent to the `@Component` Annotation
- Verbatim excerpts:
  > "Spring offers support for JSR-330 standard Dependency Injection annotations which
  > are available in the `jakarta.inject` package. These annotations may optionally be
  > used as alternatives to Spring annotations."
  > "As with `@Autowired`, you can use `@Inject` at the field level, method level, and
  > constructor-argument level."
  > "as an alternative to Spring's `ObjectProvider` mechanism, you may choose to
  > declare your injection point as a `jakarta.inject.Provider`, allowing for
  > on-demand access to beans of shorter scopes or lazy access to other beans through
  > a `Provider.get()` call."
  > "Instead of `@Component` or other Spring stereotype annotations, you may
  > optionally choose to use `@jakarta.inject.Named`".

### spring-framework-programmatic-bean-registration: Programmatic Bean Registration
- URL: https://docs.spring.io/spring-framework/reference/core/beans/java/programmatic-bean-registration.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Programmatic Bean Registration
- Verbatim excerpts:
  > "As of Spring Framework 7, a first-class support for programmatic bean
  > registration is provided via the `BeanRegistrar` interface that can be
  > implemented to register beans programmatically in a flexible and efficient way."
  > "Those bean registrar implementations are typically imported with an `@Import`
  > annotation on `@Configuration` classes."
  > "The bean registrar implementation uses `BeanRegistry` and `Environment` APIs to
  > register beans programmatically in a concise and flexible way. For example, it
  > allows custom registration through an `if` expression, a `for` loop, etc."
  > "Bean registrars are supported with Ahead of Time Optimizations".
- API check (javadoc 7.1.1, accessed 2026-12-22):
  `https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistrar.html`
  > `void register(BeanRegistry registry, Environment env)`; "BeanRegistrar
  > implementations are not Spring components: they must have a no-arg constructor
  > and cannot rely on dependency injection". Must be imported via `@Import` on a
  > `@Configuration` class (or registered on a `GenericApplicationContext`); since
  > 7.0.
  `https://docs.spring.io/spring-framework/docs/7.1.1/javadoc-api/org/springframework/beans/factory/BeanRegistry.html`
  > `registerBean(String name, Class<T> beanClass, Consumer<Spec<T>> customizer)`,
  > `registerBean(Class<T> beanClass)`, `containsBean(...)`; since 7.0.
  Context7 (`/websites/spring_io_spring-framework_reference`, queried 2026-12-22)
  shows the same `registerBean("bar", Bar.class, spec -> spec.prototype()...
  .supplier(...))` pattern and `@Import(MyBeanRegistrar.class)`.

### spring-framework-factory-extension: Container Extension Points
- URL: https://docs.spring.io/spring-framework/reference/core/beans/factory-extension.html
- Version: Spring Framework 7.1.1 reference
- Accessed: 2026-12-22
- Locator: Customizing Beans by Using a `BeanPostProcessor`
- Verbatim excerpts:
  > "`BeanPostProcessor` instances operate on bean (or object) instances. That is,
  > the Spring IoC container instantiates a bean instance and then
  > `BeanPostProcessor` instances do their work."
  > "`BeanPostProcessor` instances are scoped per-container."
  > "To change the actual bean definition (that is, the blueprint that defines the
  > bean), you instead need to use a `BeanFactoryPostProcessor`".

### spring-framework-7-0-release-notes: Spring Framework 7.0 Release Notes
- URL: https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes
- Version: Spring Framework 7.0
- Accessed: 2026-12-22
- Locator: Removed support for `javax.annotation` and `javax.inject` annotations; Programmatic Bean Registration; Bean Overrides for non-singleton Beans
- Verbatim excerpts:
  > "Annotations in the `javax.annotation` and `javax.inject` packages are no longer
  > supported. This includes annotations such as `@javax.annotation.Resource`,
  > `@javax.annotation.PostConstruct`, `@javax.inject.Inject`, etc. If your
  > application still uses annotations from those packages, you will need to migrate
  > to their equivalents in the `jakarta.annotation` and `jakarta.inject` packages."
  > "Applications should never attempt to register several beans within a single
  > `@Bean` method in a `@Configuration` class. Similarly, `@Bean` methods should
  > declare the most concrete type as their return type. ... This major version
  > introduces a new programmatic bean registration mechanism with the
  > `BeanRegistrar` contract".
  > "Bean Overrides such as `@MockitoBean`, `@MockitoSpyBean` and `@TestBean` can now
  > be applied to non-singleton beans such as `prototype` or custom scoped beans."

### spring-framework-7-1-release-notes: Spring Framework 7.1 Release Notes
- URL: https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.1-Release-Notes
- Version: Spring Framework 7.1
- Accessed: 2026-12-22
- Locator: Deprecations; Bean presence checks in `BeanRegistrar` implementations; Hibernate Validator 9.2 support
- Verbatim excerpts:
  > "`org.springframework.beans.PropertyAccessorUtils` has been deprecated in favor
  > of the new `PropertyPath` type and its dedicated parser. This introduces a
  > tighter grammar and parsing for bean property paths in general."
  > "`BeanRegistry` exposes various `containsBean` methods for potential use in
  > custom `BeanRegistrar` implementations. This enables simple conditional
  > registration checks in reusable registrars".
  > "Spring Framework 7.1.1 supports the just-released Hibernate Validator 9.2
  > including its new `BeanProvider` mechanism, automatically adapted to the
  > containing `ApplicationContext`".

### spring-boot-4-2-spring-beans-di: Spring Beans and Dependency Injection (Boot 4.2)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/spring-beans-and-dependency-injection.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Spring Beans and Dependency Injection
- Verbatim excerpts:
  > "We generally recommend using constructor injection to wire up dependencies and
  > `@ComponentScan` to find beans."
  > "If you structure your code as suggested above (locating your application class
  > in a top package), you can add `@ComponentScan` without any arguments or use the
  > `@SpringBootApplication` annotation which implicitly includes it. All of your
  > application components (`@Component`, `@Service`, `@Repository`, `@Controller`,
  > and others) are automatically registered as Spring Beans."
  > "If a bean has more than one constructor, you will need to mark the one you want
  > Spring to use with `@Autowired`".
  > "constructor injection lets the `riskAssessor` field be marked as `final`,
  > indicating that it cannot be subsequently changed."

### spring-boot-4-2-springbootapplication: Using the `@SpringBootApplication` Annotation (Boot 4.2)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/using-the-springbootapplication-annotation.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Using the `@SpringBootApplication` Annotation
- Verbatim excerpts:
  > "A single `@SpringBootApplication` annotation can be used to enable those three
  > features, that is:
  > - `@EnableAutoConfiguration`: enable Spring Boot's auto-configuration mechanism
  > - `@ComponentScan`: enable `@Component` scan on the package where the
  >   application is located
  > - `@SpringBootConfiguration`: enable registration of extra beans in the context
  >   or the import of additional configuration classes."
  > "None of these features are mandatory and you may choose to replace this single
  > annotation by any of the features that it enables."

### spring-boot-4-2-structuring-your-code: Structuring Your Code (Boot 4.2)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/structuring-your-code.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Using the "default" Package; Locating the Main Application Class
- Verbatim excerpts:
  > "The use of the \"default package\" is generally discouraged and should be
  > avoided. It can cause particular problems for Spring Boot applications that use
  > the `@ComponentScan`, `@ConfigurationPropertiesScan`, `@EntityScan`, or
  > `@SpringBootApplication` annotations, since every class from every jar is read."
  > "We generally recommend that you locate your main application class in a root
  > package above other classes. The `@SpringBootApplication` annotation is often
  > placed on your main class, and it implicitly defines a base \"search package\" for
  > certain items."

### spring-boot-4-2-application-properties: Application Properties Appendix (Boot 4.2)
- URL: https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: `spring.main.*` properties
- Verbatim excerpts:
  > "`spring.main.allow-bean-definition-overriding` Whether bean definition
  > overriding, by registering a definition with the same name as an existing
  > definition, is allowed. false"
  > "`spring.main.allow-circular-references` Whether to allow circular references
  > between beans and automatically try to resolve them. false"
  > "`spring.main.lazy-initialization` Whether initialization should be performed
  > lazily. false"

## Books (tier 2)

Locators below are PDF page numbers in the extracted editions (not printed page numbers).

- **Pro Spring Boot 4** (`1e6da264347e`, 4th ed., 2026), Ch. 1, PDF pp. 34–36:
  constructor injection lets Spring "automatically inject" the repository bean; page
  35–36 shows `@Configuration` marking a class as a source of bean definitions and
  an `@Bean` method receiving a `Repository<Customer, UUID>` parameter.
- **Learning Spring Boot 4** (`cb5f0f7eb327`, 4th ed., 2026), Ch. 1 PDF pp. 31–32:
  the application context asks for dependencies, creates or finds a `DataSource`, and
  registers `bookRepository`; DI lets tests swap stubbed or mocked beans. Ch. 2
  PDF pp. 62–64: the component scanner finds `@Component`-based stereotypes such as
  `@Service`; constructor injection is how Spring supplies dependencies from the
  context; `@Autowired` can mark constructors, setters, and fields; a single
  constructor does not need `@Autowired`.
- **Spring Start Here** (`ea537ad8d955`, 2021), Ch. 2 PDF pp. 57–69: `@Bean` methods and
  stereotype annotations add beans to the context; `@PostConstruct` runs after the
  constructor; its PDF pp. 68–69 example adds `javax.annotation-api` because it predates
  Jakarta EE 9 naming (do not copy that dependency on Framework 7). Ch. 3
  PDF pp. 90–92: circular constructor dependencies throw
  `BeanCurrentlyInCreationException`; multiple candidates are resolved by parameter
  name, `@Primary`, or `@Qualifier`. Ch. 5 PDF pp. 124–126: Spring singleton means one
  instance per bean name in the context, not the GoF singleton pattern; prototype
  creates a new instance per request.
- Book caveat: Spring Start Here is Framework 5-era and uses `javax.annotation`;
  Framework 7.0 removed `javax.annotation`/`javax.inject` support, so all current
  code uses `jakarta.*` (release notes above).

## Open questions / contradictions

- The chapter 02 outline pinned `spring-framework: 7.1.0` and `spring-boot: 4.2.0`.
  Current registry and the refreshed chapter 01 pin `7.1.1` / `4.2.1`; the draft
  uses `7.1.1` / `4.2.1`.
- No blocking contradictions between tier-1 sources. The 2021 Spring Start Here
  `javax.annotation` example is superseded by Jakarta EE 9+ and Framework 7.0
  removal.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1 with
  current APIs only; section 4 rewritten as a current capability map. Spring Boot
  4.2.1 reference/Javadoc/release notes checked 2026-12-23 with current citations.
- Lab code stays on Boot 4.2.1 BOM; tests pass on Temurin 27.0.1.1.
