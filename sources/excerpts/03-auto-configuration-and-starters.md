---
id: packet.03-auto-configuration-and-starters
chapter: 02.auto-configuration-and-starters
created: 2026-12-22
updated: 2026-12-22
versions: { java: "25", spring-framework: "7.1.1", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Auto-Configuration and Starters

## Questions to answer

1. What does Spring Boot auto-configuration do, and how is it opted in with
   `@EnableAutoConfiguration` or `@SpringBootApplication`?
2. How are auto-configuration candidates discovered (`@AutoConfiguration`,
   `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`,
   `ImportCandidates`), ordered, replaced, and kept out of component scanning?
3. Which condition annotations exist, and what are their match and back-off rules
   (class, bean, property, boolean property, resource, web application, SpEL)?
4. How do users replace, exclude, or disable auto-configuration (`exclude`,
   `excludeName`, `spring.autoconfigure.exclude`, user-defined beans, `--debug`
   conditions report)?
5. What changed in Spring Boot 4.0 and 4.2 for auto-configuration packaging, package
   organization, starters, test starters, classic starters, and deprecated features?
6. What are starter conventions, custom starter structure, configuration-key rules, and
   annotation-processor metadata?
7. How should auto-configuration be tested (`ApplicationContextRunner`,
   `AutoConfigurations`, `FilteredClassLoader`, web runners, native-image caveat)?
8. What deterministic Java 27 / Spring Boot 4.2.1 example proves discovery, property
   binding, conditional back-off, exclusions, and metadata generation?

## Version pin

- Spring Boot 4.2.1 (18 December 2026) manages Spring Framework 7.1.1
  (`spring-boot-dependencies-4.2.1.pom`, checked 2026-12-22; release notes
  `https://github.com/spring-projects/spring-boot/releases/tag/v4.2.1`).
- Java 27 LTS; Boot 4.2 supports Java 17 through 27 (system requirements, checked
  2026-12-22).
- Spring Boot 4.2 reference pages at `/4.2/` and API pages at `/4.2.1/api/java/`
  returned HTTP 200 on 2026-12-22. The `/4.2/` reference banner says the version is in
  development and links to `4.2.0-M2` API pages; the `/4.2.1/api/java/` pages respond
  and are titled "Spring Boot 4.2.0 API". Claims below use the 4.2.1 API URLs and 4.2
  reference URLs; do not quote the banner as a version fact.

## Official sources (tier 1)

### spring-boot-4-2-auto-configuration: Auto-configuration (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/auto-configuration.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Auto-configuration; Gradually Replacing Auto-configuration; Disabling
  Specific Auto-configuration Classes; Auto-configuration Packages
- Verbatim excerpts:
  > "Spring Boot auto-configuration attempts to automatically configure your Spring
  > application based on the jar dependencies that you have added."
  > "You need to opt-in to auto-configuration by adding the `@EnableAutoConfiguration`
  > or `@SpringBootApplication` annotations to one of your `@Configuration` classes."
  > "You should only ever add one `@SpringBootApplication` or `@EnableAutoConfiguration`
  > annotation. We generally recommend that you add one or the other to your primary
  > `@Configuration` class only."
  > "Auto-configuration is non-invasive. At any point, you can start to define your own
  > configuration to replace specific parts of the auto-configuration. For example, if
  > you add your own `DataSource` bean, the default embedded database support backs away."
  > "If you need to find out what auto-configuration is currently being applied, and why,
  > start your application with the `--debug` switch. Doing so enables debug logs for a
  > selection of core loggers and logs a conditions report to the console."
  > "If you find that specific auto-configuration classes that you do not want are
  > being applied, you can use the exclude attribute of `@SpringBootApplication` to
  > disable them"
  > "If the class is not on the classpath, you can use the `excludeName` attribute ...
  > Finally, you can also control the list of auto-configuration classes to exclude by
  > using the `spring.autoconfigure.exclude` property."
  > "Even though auto-configuration classes are `public`, the only aspect of the class
  > that is considered public API is the name of the class which can be used for
  > disabling the auto-configuration. The actual contents of those classes, such as
  > nested configuration classes or bean methods are for internal use only"
  > "Auto-configuration packages are the packages that various auto-configured features
  > look in by default when scanning for things such as entities and Spring Data
  > repositories. The `@EnableAutoConfiguration` annotation ... determines the default
  > auto-configuration package. Additional packages can be configured using the
  > `@AutoConfigurationPackage` annotation."

### spring-boot-4-2-developing-auto-configuration: Creating Your Own Auto-configuration (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/features/developing-auto-configuration.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Understanding Auto-configured Beans; Locating Auto-configuration Candidates;
  Deprecating and Replacing Auto-configuration Classes; Condition Annotations; Testing
  your Auto-configuration; Creating Your Own Starter
- Verbatim excerpts:
  > "Classes that implement auto-configuration are annotated with `@AutoConfiguration`.
  > This annotation itself is meta-annotated with `@Configuration`, making
  > auto-configurations standard `@Configuration` classes."
  > "Usually, auto-configuration classes use `@ConditionalOnClass` and
  > `@ConditionalOnMissingBean` annotations. This ensures that auto-configuration
  > applies only when relevant classes are found and when you have not declared your
  > own `@Configuration`."
  > "Spring Boot checks for the presence of a
  > `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
  > file within your published jar. The file should list your configuration classes,
  > with one class name per line"
  > "You can add comments to the imports file using the `#` character."
  > "In the unusual case that an auto-configuration class is not a top-level class, its
  > class name should use `$` to separate it from its containing class"
  > "Auto-configurations must be loaded *only* by being named in the imports file. Make
  > sure that they are defined in a specific package space and that they are never the
  > target of component scanning. Furthermore, auto-configuration classes should not
  > enable component scanning to find additional components. Specific `@Import`
  > annotations should be used instead."
  > "If your configuration needs to be applied in a specific order, you can use the
  > `before`, `beforeName`, `after` and `afterName` attributes on the `@AutoConfiguration`
  > annotation or the dedicated `@AutoConfigureBefore` and `@AutoConfigureAfter`
  > annotations."
  > "If you want to order certain auto-configurations that should not have any direct
  > knowledge of each other, you can also use `@AutoConfigureOrder`."
  > "As with standard `@Configuration` classes, the order in which auto-configuration
  > classes are applied only affects the order in which their beans are defined. The
  > order in which those beans are subsequently created is unaffected and is determined
  > by each bean's dependencies and any `@DependsOn` relationships."
  > "To define replacements, create a
  > `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.replacements`
  > file indicating the link between the old class and the new one."
  > "The `AutoConfiguration.imports` file should also be updated to *only* reference the
  > replacement class."
  > "Spring Boot includes a number of `@Conditional` annotations that you can reuse in
  > your own code by annotating `@Configuration` classes or individual `@Bean` methods.
  > These annotations include: Class Conditions; Bean Conditions; Property Conditions;
  > Resource Conditions; Web Application Conditions; SpEL Expression Conditions"
  > "The `@ConditionalOnClass` and `@ConditionalOnMissingClass` annotations let
  > `@Configuration` classes be included based on the presence or absence of specific
  > classes. Due to the fact that annotation metadata is parsed by using ASM, you can
  > use the `value` attribute to refer to the real class, even though that class might
  > not actually appear on the running application classpath. You can also use the
  > `name` attribute if you prefer to specify the class name by using a `String` value."
  > "This mechanism does not apply the same way to `@Bean` methods where typically the
  > return type is the target of the condition: before the condition on the method
  > applies, the JVM will have loaded the class and potentially processed method
  > references which will fail if the class is not present. To handle this scenario, a
  > separate `@Configuration` class can be used to isolate the condition"
  > "If you use `@ConditionalOnClass` or `@ConditionalOnMissingClass` as a part of a
  > meta-annotation to compose your own composed annotations, you must use `name` as
  > referring to the class in such a case is not handled."
  > "The `@ConditionalOnBean` and `@ConditionalOnMissingBean` annotations let a bean be
  > included based on the presence or absence of specific beans. You can use the `value`
  > attribute to specify beans by type or `name` to specify beans by name. The `search`
  > attribute lets you limit the `ApplicationContext` hierarchy that should be considered
  > when searching for beans."
  > "When placed on a `@Bean` method, the target type defaults to the return type of
  > the method"
  > "You need to be very careful about the order in which bean definitions are added, as
  > these conditions are evaluated based on what has been processed so far. For this
  > reason, we recommend using only `@ConditionalOnBean` and `@ConditionalOnMissingBean`
  > annotations on auto-configuration classes (since these are guaranteed to load after
  > any user-defined bean definitions have been added)."
  > "`@ConditionalOnBean` and `@ConditionalOnMissingBean` do not prevent `@Configuration`
  > classes from being created. The only difference between using these conditions at
  > the class level and marking each contained `@Bean` method with the annotation is
  > that the former prevents registration of the `@Configuration` class as a bean if the
  > condition does not match."
  > "When declaring a `@Bean` method, provide as much type information as possible in
  > the method's return type. ... Providing as much type information as possible in
  > `@Bean` methods is particularly important when using bean conditions as their
  > evaluation can only rely upon type information that is available in the method
  > signature."
  > "The `@ConditionalOnProperty` annotation lets configuration be included based on a
  > Spring Environment property. Use the `prefix` and `name` attributes to specify the
  > property that should be checked. By default, any property that exists and is not
  > equal to `false` is matched. There is also a dedicated `@ConditionalOnBooleanProperty`
  > annotation specifically made for boolean properties. With both annotations you can
  > also create more advanced checks by using the `havingValue` and `matchIfMissing`
  > attributes. If multiple names are given in the `name` attribute, all of the
  > properties have to pass the test for the condition to match."
  > "The `@ConditionalOnResource` annotation lets configuration be included only when
  > a specific resource is present."
  > "The `@ConditionalOnWebApplication` and `@ConditionalOnNotWebApplication`
  > annotations let configuration be included depending on whether the application is
  > a web application."
  > "The `@ConditionalOnExpression` annotation lets configuration be included based on
  > the result of a SpEL expression. Referencing a bean in the expression will cause
  > that bean to be initialized very early in context refresh processing. As a result,
  > the bean won't be eligible for post-processing"
  > "An auto-configuration can be affected by many factors: user configuration (`@Bean`
  > definition and `Environment` customization), condition evaluation (presence of a
  > particular library), and others. Concretely, each test should create a well defined
  > `ApplicationContext` that represents a combination of those customizations.
  > `ApplicationContextRunner` provides a great way to achieve that."
  > "`ApplicationContextRunner` doesn't work when running the tests in a native image."
  > "`ApplicationContextRunner` is usually defined as a field of the test class to
  > gather the base, common configuration."
  > "If you need to test an auto-configuration that only operates in a servlet or
  > reactive web application context, use the `WebApplicationContextRunner` or
  > `ReactiveWebApplicationContextRunner` respectively."
  > "Spring Boot ships with a `FilteredClassLoader` that can easily be used by the
  > runner."
  > "A typical Spring Boot starter contains code to auto-configure and customize the
  > infrastructure of a given technology, let's call that "acme". To make it easily
  > extensible, a number of configuration keys in a dedicated namespace can be exposed
  > to the environment. Finally, a single "starter" dependency is provided to help
  > users get started as easily as possible."
  > "Concretely, a custom starter can contain the following: The `acme-spring-boot`
  > module that contains the auto-configuration code for "acme" as well as any API to
  > use the feature. The `acme-spring-boot-starter` module that provides a dependency to
  > the other starters required by "acme", `acme-spring-boot`, and potentially
  > additional dependencies that are typically useful."
  > "This separation in two modules is in no way necessary. ... If the auto-configuration
  > is relatively straightforward and does not have optional features, merging the two
  > modules in the starter is definitely an option."
  > "Do not start your module names with `spring-boot`, even if you use a different
  > Maven `groupId`."
  > "As a rule of thumb, you should name a combined module after the starter. ... If you
  > only have one module that combines the two, name it `acme-spring-boot-starter`."
  > "If your starter provides configuration keys, use a unique namespace for them. In
  > particular, do not include your keys in the namespaces that Spring Boot uses (such
  > as `server`, `management`, `spring`, and so on)."
  > "You should only use plain text with `@ConfigurationProperties` field Javadoc, since
  > they are not processed before being added to the JSON."
  > "Spring Boot uses an annotation processor to collect the conditions on
  > auto-configurations in a metadata file (`META-INF/spring-autoconfigure-metadata.properties`).
  > If that file is present, it is used to eagerly filter auto-configurations that do
  > not match, which will improve startup time."
  > "With Gradle, the dependency should be declared in the `annotationProcessor`
  > configuration, as shown in the following example: `annotationProcessor
  > "org.springframework.boot:spring-boot-autoconfigure-processor"`"
  > "The starter is really an empty jar. Its only purpose is to provide the necessary
  > dependencies to work with the library. You can think of it as an opinionated view of
  > what is required to get started."
  > "Either way, your starter must reference the core Spring Boot starter
  > (`spring-boot-starter`) directly or indirectly"
  > "You should mark the dependencies to the library as optional so that you can
  > include the `autoconfigure` module in your projects more easily. If you do it that
  > way, the library is not provided and, by default, Spring Boot backs off."

### spring-boot-4-2-build-systems: Build Systems (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html
- Version: Spring Boot 4.2 reference
- Accessed: 2026-12-22
- Locator: Dependency Management; Starters
- Verbatim excerpts:
  > "Each release of Spring Boot provides a curated list of dependencies that it supports.
  > In practice, you do not need to provide a version for any of these dependencies in
  > your build configuration, as Spring Boot manages that for you."
  > "The list is available as a standard Bills of Materials (`spring-boot-dependencies`)
  > that can be used with both Maven and Gradle."
  > "All **official** starters follow a similar naming pattern; `spring-boot-starter-*`,
  > where `*` is a particular type of application."
  > "`spring-boot-starter` | Core starter, including auto-configuration support, logging
  > and YAML"
  > "`spring-boot-starter-webmvc` | Starter for using Spring MVC and Tomcat"
  > "`spring-boot-starter-webmvc-test` | Starter for testing Spring MVC and Tomcat"
  > "`spring-boot-starter-classic` | Core classic starter, including full
  > auto-configuration support, logging and YAML"
  > "`spring-boot-starter-test-classic` | Classic starter for testing Spring Boot
  > applications with libraries including JUnit Jupiter, Hamcrest and Mockito"
  > "`spring-boot-starter-web` | Starter for building web, including RESTful,
  > applications using Spring MVC. Uses Tomcat as the default embedded container
  > (deprecated in favor of `spring-boot-starter-webmvc`)"
  > "`spring-boot-starter-oauth2-client` | ... (deprecated in favor of
  > `spring-boot-starter-security-oauth2-client`)"
  > "`spring-boot-starter-pulsar` | Starter for using Spring for Apache Pulsar"

### spring-boot-4-2-1-autoconfiguration-javadoc: AutoConfiguration (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/AutoConfiguration.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface AutoConfiguration
- Verbatim excerpts:
  > "Indicates that a class provides configuration that can be automatically applied by
  > Spring Boot."
  > "Auto-configuration classes are regular `@Configuration` with the exception that
  > `proxyBeanMethods` is always `false`. They are located using `ImportCandidates`."
  > "Generally, auto-configuration classes are top-level classes that are marked as
  > `@Conditional` (most often using `@ConditionalOnClass` and `@ConditionalOnMissingBean`
  > annotations)."
  > "Since: 2.7.0"
  > `after`, `afterName`, `before`, `beforeName`: ordering attributes; `value`: explicit
  > bean definition name.
  > "Since this annotation is parsed by loading class bytecode, it is safe to specify
  > classes here that may ultimately not be on the classpath, but only if this
  > annotation is directly on the affected component and **not** if this annotation is
  > used as a composed, meta-annotation. In order to use this annotation as a
  > meta-annotation, only use the `beforeName()` attribute." (ordering caveat)

### spring-boot-4-2-1-enableautoconfiguration-javadoc: EnableAutoConfiguration (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/EnableAutoConfiguration.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface EnableAutoConfiguration
- Verbatim excerpts:
  > "Enable auto-configuration of the Spring Application Context, attempting to guess
  > and configure beans that you are likely to need. Auto-configuration classes are
  > usually applied based on your classpath and what beans you have defined."
  > "When using `@SpringBootApplication`, the auto-configuration of the context is
  > automatically enabled and adding this annotation has therefore no additional effect."
  > "Auto-configuration tries to be as intelligent as possible and will back-away as
  > you define more of your own configuration. You can always manually `exclude()` any
  > configuration that you never want to apply (use `excludeName()` if you don't have
  > access to them). You can also exclude them through the
  > `spring.autoconfigure.exclude` property. Auto-configuration is always applied after
  > user-defined beans have been registered."
  > "The package of the class that is annotated with `@EnableAutoConfiguration`,
  > usually through `@SpringBootApplication`, has specific significance and is often
  > used as a 'default'. For example, it will be used when scanning for `@Entity`
  > classes. It is generally recommended that you place `@EnableAutoConfiguration`
  > ... in a root package so that all sub-packages and classes can be searched."
  > "Auto-configuration classes are regular Spring `@Configuration` beans. They are
  > located using `ImportCandidates`."
  > `exclude`: "Exclude specific auto-configuration classes such that they will never
  > be applied." `excludeName`: same by class name; `ENABLED_OVERRIDE_PROPERTY`:
  > "Environment property that can be used to override when auto-configuration is
  > enabled."

### spring-boot-4-2-1-conditional-on-boolean-property-javadoc: ConditionalOnBooleanProperty (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnBooleanProperty.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface ConditionalOnBooleanProperty
- Verbatim excerpts:
  > "`@Conditional` that checks if the specified properties have a specific boolean
  > value."
  > "By default the properties must be present in the `Environment` and equal to `true`.
  > The `havingValue()` and `matchIfMissing()` attributes allow further customizations."
  > "If the property is not contained in the `Environment` at all, the `matchIfMissing()`
  > attribute is consulted. By default missing attributes do not match."
  > "Since: 3.5.0"

### spring-boot-4-2-1-conditional-on-property-javadoc: ConditionalOnProperty (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnProperty.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface ConditionalOnProperty
- Verbatim excerpts:
  > "`@Conditional` that checks if the specified properties have a specific value."
  > "By default the properties must be present in the `Environment` and **not** equal
  > to `false`. The `havingValue()` and `matchIfMissing()` attributes allow further
  > customizations."
  > "The `havingValue()` attribute can be used to specify the value that the property
  > should have."
  > "If the property is not contained in the `Environment` at all, the
  > `matchIfMissing()` attribute is consulted. By default missing attributes do not
  > match."
  > "This condition cannot be reliably used for matching collection properties. ...
  > It is better to use a custom condition for such cases."
  > "If multiple names are specified, all of the properties have to pass the test for
  > the condition to match."

### spring-boot-4-2-1-conditional-on-class-javadoc: ConditionalOnClass (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnClass.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface ConditionalOnClass
- Verbatim excerpts:
  > "`@Conditional` that only matches when the specified classes are on the classpath."
  > "A `Class` `value` can be safely specified on `@Configuration` classes as the
  > annotation metadata is parsed by using ASM before the class is loaded. If a class
  > reference cannot be used then a `name` `String` attribute can be used."
  > "**Note:** Extra care must be taken when using `@ConditionalOnClass` on `@Bean`
  > methods where typically the return type is the target of the condition. Before the
  > condition on the method applies, the JVM will have loaded the class and potentially
  > processed method references which will fail if the class is not present. To handle
  > this scenario, a separate `@Configuration` class should be used to isolate the
  > condition."
  > "Since this annotation is parsed by loading class bytecode, it is safe to specify
  > classes here that may ultimately not be on the classpath, but only if this
  > annotation is directly on the affected component and **not** if this annotation is
  > used as a composed, meta-annotation. In order to use this annotation as a
  > meta-annotation, only use the `name()` attribute."

### spring-boot-4-2-1-conditional-on-missing-bean-javadoc: ConditionalOnMissingBean (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/autoconfigure/condition/ConditionalOnMissingBean.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Annotation Interface ConditionalOnMissingBean
- Verbatim excerpts:
  > "`@Conditional` that only matches when no beans meeting the specified requirements
  > are already contained in the `BeanFactory`. None of the requirements must be met for
  > the condition to match and the requirements do not have to be met by the same bean."
  > "When placed on a `@Bean` method and none of `value()`, `type()`, `name()`, or
  > `annotation()` has been specified, the bean type to match defaults to the return type
  > of the `@Bean` method"
  > "The condition can only match the bean definitions that have been processed by the
  > application context so far and, as such, it is strongly recommended to use this
  > condition on auto-configuration classes only. If a candidate bean may be created by
  > another auto-configuration, make sure that the one using this condition runs after."
  > "Beans that are not autowire candidates or that are not default candidates are
  > ignored."
  > `search` default `ALL`; `parameterizedContainer` can detect types inside generic
  > containers.

### spring-boot-4-2-1-application-context-runner-javadoc: ApplicationContextRunner (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html
- Version: Spring Boot 4.2.1 API page (title: Spring Boot 4.2.0 API)
- Accessed: 2026-12-22
- Locator: Class ApplicationContextRunner
- Verbatim excerpts:
  > "An `ApplicationContext runner` for a standard, non-web environment
  > `ConfigurableApplicationContext`. See `AbstractApplicationContextRunner` for details."
  > "Create a new `ApplicationContextRunner` instance using an
  > `AnnotationConfigApplicationContext` as the underlying source."
  > Inherited operations include `withUserConfiguration`, `withConfiguration`,
  > `withPropertyValues`, `withClassLoader`, `withBean`, `withInitializer`, `run`.
  > "Since: 3.4.0" (constructor with `additionalContextInterfaces`)

### spring-boot-4-0-migration-guide: Spring Boot 4.0 Migration Guide (GitHub wiki)
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Version: Spring Boot 4.0 migration guide (applies to the 4.x line)
- Accessed: 2026-12-22
- Locator: Module Dependencies; Package Organization; Classic Starters; Deprecated
  Starters; Considerations For Projects Building Their Own Starters; Features Removed
  From This Release
- Verbatim excerpts:
  > "Spring Boot 4.0 has a new modular design and now ships smaller focused modules
  > rather than several large jars. As a result, this release has a more consistent set
  > of "starter" POMs, and features that only relied on a third-party dependency to work
  > can require an additional starter."
  > "The new modules and "starter" POMs follow a convention that lets you identify where
  > the support for a given technology comes from: All Spring Boot modules are named
  > `spring-boot-<technology>`. The root package of each module is
  > `org.springframework.boot.<technology>`. All "starter" POMs are named
  > `spring-boot-starter-<technology>`."
  > "To illustrate the above, support for GraphQL is in `spring-boot-graphql` with a root
  > package of `org.springframework.boot.graphql`. The "starter" POM is
  > `spring-boot-starter-graphql`."
  > "For instance, if you are using Flyway or Liquibase you used to only have the
  > relevant third-party dependency. You now need to replace that with
  > `spring-boot-starter-flyway` or `spring-boot-starter-liquibase`, respectively."
  > "The modularity also applies to the test infrastructure. ... All Spring Boot test
  > modules are named `spring-boot-<technology>-test`. ... All test "starter" POMs are
  > named `spring-boot-starter-<technology>-test`."
  > "Each starter has a test starter companion."
  > "Given that all test "starter" POMs bring `spring-boot-starter-test` transitively,
  > you don't need to define this starter anymore. Rather, you should list the starters
  > of the technologies that are under test for the module."
  > "If you're upgrading an existing application and just want to get running quickly,
  > you can use "Classic Starter POMs". The classic starters provide all modules, but
  > exclude all of their transitive dependencies. This provides a setup very similar to
  > the previous generation of Spring Boot where all auto-configuration classes are
  > available."
  > `spring-boot-starter` -> `spring-boot-starter-classic`;
  > `spring-boot-starter-test` -> `spring-boot-starter-test-classic`.
  > "We recommend that you eventually migrate your application away from using the
  > classic starters."
  > "Several starter POMs have been renamed to provide better alignment with their
  > corresponding module. The older starters remain, but should be considered deprecated
  > and will be removed in a future release."
  > `spring-boot-starter-web` -> `spring-boot-starter-webmvc`;
  > `spring-boot-starter-web-services` -> `spring-boot-starter-webservices`;
  > `spring-boot-starter-oauth2-client` -> `spring-boot-starter-security-oauth2-client`;
  > `spring-boot-starter-oauth2-resource-server` ->
  > `spring-boot-starter-security-oauth2-resource-server`;
  > `spring-boot-starter-oauth2-authorization-server` ->
  > `spring-boot-starter-security-oauth2-authorization-server`.
  > "The modularization also has an impact on the package structure of the project.
  > Each module now starts with a dedicated `org.springframework.boot.<module>`."
  > "Due to the modularization effort, supporting both Spring Boot 3 and Spring Boot 4
  > within the same artifact is strongly discouraged."

### spring-boot-modularizing-blog: Modularizing Spring Boot (Spring blog, 2025-10-28)
- URL: https://spring.io/blog/2025/10/28/modularizing-spring-boot
- Version: Spring Boot 4 modularization announcement
- Accessed: 2026-12-22
- Locator: A Modular Spring Boot 4; Test Support; How to Migrate; Classic Modules
- Verbatim excerpts:
  > "In Spring Boot 4, we are introducing a fundamental change in how
  > auto-configurations are packaged, delivered, and consumed. Instead of a single,
  > monolithic `spring-boot-autoconfigure` jar, we are now splitting functionality into
  > small and more focused modules."
  > "Every technology supported by Spring Boot now has its own starter, some of which
  > are new in Spring Boot 4."
  > "For our example above, the annotation moved to a `spring-boot-data-jdbc-test` jar.
  > To help keep things simple, we've also made sure there's a test starter POM for
  > every regular starter that we ship. For example, if your app depends on
  > `spring-boot-starter-webmvc` then it should also have a test-scoped dependency on
  > `spring-boot-starter-webmvc-test`."
  > "In Spring Boot 3, Flyway would be auto-configured when the Flyway jar was present.
  > With Spring Boot 4, you'll now need to include the Flyway starter to make sure you
  > have the `spring-boot-flyway` module."
  > "If your project or any custom starter previously depended on
  > `spring-boot-autoconfigure` or pulled in auto-configuration classes manually, you
  > will need to replace those imports/dependencies with the new modular equivalents.
  > You'll also need to update package names if you reference Spring Boot's packages.
  > Because modules now begin with `org.springframework.boot.<module>`, imports of
  > auto-configuration support classes may need to change."
  > "If your organization maintains custom Spring Boot starters or shared dependencies,
  > you should reevaluate them in light of modularization. We strongly discourage
  > supporting both Spring Boot 3 and 4 within the same artifact"
  > "To ease the transition, Spring Boot 4 retains Classic Starter POMs. These "classic
  > starters" bundle all the (modular) auto-configuration modules without their
  > transitive dependencies. In effect, the classic starters act as a helpful tool if
  > you have problems upgrading."

### spring-boot-4-2-release-notes: Spring Boot 4.2 Release Notes (GitHub wiki)
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Version: Spring Boot 4.2.0 release notes
- Accessed: 2026-12-22
- Locator: Upgrading from Spring Boot 4.1 — Deprecation of (Test)RestTemplate Support;
  Deprecated Apache Pulsar Support; AMQP 0.9 Support Moved; New and Noteworthy —
  AMQP 1.0 Support; Startup Performance Improvements
- Verbatim excerpts:
  > "With Spring Framework 7.1 deprecating `RestTemplate` for removal, Spring Boot's
  > supporting infrastructure has been deprecated as well, in favor of `RestClient`:
  > `RestTemplateAutoConfiguration` and `RestTemplateObservationAutoConfiguration`."
  > "As a result, Spring Boot's Apache Pulsar support, including
  > `spring-boot-starter-pulsar`, has been deprecated."
  > "The `spring-boot-amqp` module is now `spring-boot-rabbitmq`. Classes have moved
  > from `org.springframework.boot.amqp` to `org.springframework.boot.rabbitmq`.
  > `spring-boot-starter-amqp` and `spring-boot-starter-amqp-test` now provide generic
  > AMQP 1.0 support."
  > "`spring.rabbitmq.*` properties are unchanged."
  > "Stay on AMQP 0.9 support, which requires migrating from `spring-boot-starter-amqp`
  > to `spring-boot-starter-rabbitmq`."
  > "Use RabbitMQ's AMQP 1.0 support, which requires migrating from
  > `spring-boot-starter-amqp` to `spring-boot-starter-amqp-rabbitmq`."
  > "Spring for Apache Pulsar 2.0.8 is its final release under the Spring umbrella."
  > "Sorting of auto-configuration classes and DevTools restarts are now faster as well."
  > "Deprecations in Spring Boot 4.2.0: `RestTemplate` and `TestRestTemplate` support, in
  > favor of `RestClient` and `RestTestClient`; Apache Pulsar support, in favor of
  > Apache Pulsar support for Spring"

### Existing registry entries reused by the chapter
- `spring-boot-4-2-system-requirements` (System Requirements) — Java 17–27, Spring
  Framework 7.1.0+, Gradle 8.14+/9.x.
- `spring-boot-4-2-springbootapplication` — `@SpringBootApplication` enables
  `@EnableAutoConfiguration`, `@ComponentScan`, and `@SpringBootConfiguration`.
- `spring-boot-4-2-application-properties` — `spring.autoconfigure.exclude`,
  `spring.main.*` defaults.
- `spring-boot-4-2-1-release-notes` — patch release facts.

## Books (tier 2)

### 1e6da264347e — Pro Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 2, PDF pp. 57-59.
- Excerpt/paraphrase:
  > "@EnableAutoConfiguration: This is where the real magic happens. It tells Spring
  > Boot to "guess" how you want to configure your application based on the jar
  > dependencies that you have added."
  > "In Spring Boot 4, auto-configuration is more modular than ever. ... When the
  > application starts, @EnableAutoConfiguration triggers a search for files named
  > META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
  > inside all the jar files on your classpath."
  > "For each candidate configuration class, Spring Boot checks a series of conditions
  > (using @Conditional annotations) to decide whether to load it or not."
  > Traces startup with `spring-boot-starter-webmvc`, Tomcat auto-configuration,
  > `WebMvcAutoConfiguration`, then component scanning; "convention over configuration"
  > backs away when the user defines their own configuration.
- Locator: Ch. 17, PDF pp. 490-500.
- Excerpt/paraphrase:
  > Custom starter uses two modules: `crm-assistant-autoconfigure` for auto-configuration
  > logic, properties, and beans, and `crm-assistant-spring-boot-starter` as the
  > dependency wrapper users add. Benefits: decoupling and clarity.
  > `@AutoConfiguration`, `@ConditionalOnClass(ChatClient.class)`,
  > `@EnableConfigurationProperties(CrmAssistantProperties.class)`, and
  > `@ConditionalOnProperty(prefix = "crm.assistant", name = "enabled",
  > havingValue = "true", matchIfMissing = true)`; `@ConditionalOnMissingBean` lets users
  > replace the bean.
  > Registration file `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
  > lists the fully qualified class name; "This is the modern, preferred mechanism for
  > auto-configuration discovery since Spring Boot 2.7 (replacing spring.factories)."
  > Also describes the `@EnableXxx` annotation pattern as an alternative to automatic
  > discovery.

### cb5f0f7eb327 — Learning Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 1, PDF pp. 35-36.
- Excerpt/paraphrase:
  > "Rather than forcing you to memorize or maintain a long list of individual
  > dependency coordinates, Spring Boot provides starters in the form of curated,
  > logical groupings of dependencies that represent a specific area of functionality."
  > `spring-boot-starter-webmvc` activates Spring MVC and brings Spring MVC, shared
  > Spring Web, Jackson JSON support, and an embedded container. Choosing `webmvc` vs
  > `webflux` "eliminates ambiguity"; test starters follow the same pairing.
- Locator: Ch. 15, PDF pp. 497 and 515.
- Excerpt/paraphrase:
  > "Spring Boot 4 restructures its starters to make application dependencies more
  > explicit." `spring-boot-starter-web` -> `spring-boot-starter-webmvc`,
  > `spring-boot-starter-web-services` -> `spring-boot-starter-webservices`,
  > `spring-boot-starter-aop` -> `spring-boot-starter-aspectj`; technology-specific test
  > starters; technologies that previously auto-configured from a library jar now have
  > dedicated starters (Flyway example); classic starters for migration.
  > "To ease migration from Spring Boot 3.x, Spring Boot 4 provides
  > spring-boot-starter-classic and spring-boot-starter-test-classic. These starters
  > provide a setup closer to previous Spring Boot generations ... They are intended as
  > temporary migration aids and should eventually be replaced with the focused starters
  > that match the technologies your application actually uses."

### ea537ad8d955 — Spring Start Here (2021)
- Locator: Ch. 7, PDF pp. 192-193.
- Excerpt/paraphrase:
  > A dependency starter is "a group of dependencies you add to configure your app for a
  > specific purpose"; name usually starts with "spring-boot-starter-" followed by the
  > capability. Starters let you request capabilities instead of individual
  > dependencies, with Spring Boot choosing compatible versions.
  > Book-era caveat: the examples use `spring-boot-starter-web` from the Spring Boot 2.x
  > era and a Maven POM; Boot 4 uses `spring-boot-starter-webmvc` for Servlet MVC (see
  > migration guide and Learning Spring Boot 4 Ch. 15 PDF p. 497).

## Verification notes / open questions

- The Boot 4.2 reference page banner says the version is in development and points to
  `4.2.0-M2` API links, while `/4.2.1/api/java/` URLs return 200 and pages are titled
  "Spring Boot 4.2.0 API". Use 4.2.1 API URLs and 4.2 reference pages; state dates
  explicitly in the packet and chapter source table.
- Boot 4 migration guide states all modules follow `spring-boot-<technology>` and
  `org.springframework.boot.<technology>`, but the 4.2.1 distribution still includes a
  `spring-boot-autoconfigure` jar with core annotation support and condition classes.
  Do not claim that jar was deleted; say the monolithic auto-configuration jar was
  split into focused modules and package names moved to module-specific packages.
- `spring-boot-starter-test` remains usable in this chapter's module (the existing
  `spring-boot-starter-test` artifact resolves); Boot 4 recommends technology test
  starters for technology-specific test support, and classic starters for migration.
- Code module `code/java-auto-configuration-and-starters/` was built after this packet
  and proves: imports-file discovery, `@ConditionalOnClass` back-off with
  `FilteredClassLoader`, `@ConditionalOnMissingBean` back-off, property binding with
  `@ConditionalOnBooleanProperty`, `spring.autoconfigure.exclude`, annotation
  `@EnableAutoConfiguration(exclude=...)`, and generated
  `META-INF/spring-autoconfigure-metadata.properties` via
  `spring-boot-autoconfigure-processor`.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1 with
  current APIs only; section 4 rewritten as a current capability map. Spring Boot
  4.2.1 reference/Javadoc/release notes checked 2026-12-23 with current citations.
- Lab code stays on Boot 4.2.1 BOM; tests pass on Temurin 27.0.1.1.
