---
id: packet.02-configuration-and-profiles
chapter: 02.configuration-and-profiles
created: 2026-12-22
updated: 2026-12-22
versions: { java: "25", spring-framework: "7.1.1", spring-boot: "4.2.1" }
status: complete
---

# Research Packet: Configuration Properties, Profiles, and Validation

## Questions to answer

1. What is the property-source precedence order in Spring Boot 4.2, and how do
   profile-specific files, external files, command-line arguments, environment
   variables, and test properties override one another?
2. How do `@ConfigurationProperties`, constructor binding, Java records, relaxed
   binding, nested groups, lists, maps, and `@DefaultValue` work?
3. How do profiles select beans and configuration data (`@Profile`, active/default
   profiles, include, groups, expressions, profile-specific files, imported trees)?
4. How is configuration validated at startup, what exception chain reports a failure,
   and how do configuration metadata and IDE completion work?
5. What are the production and security concerns (startup failure diagnostics,
   secrets, `env`/`configprops`, config drift, refresh/restart semantics)?
6. How should configuration be tested deterministically with
   `ApplicationContextRunner`, `SpringApplicationBuilder`, and test property sources?
7. What changed in Spring Boot 4.0/4.2 that affects configuration properties, starters,
   `@DefaultValue`, and the properties migrator?

## Version pin

- Spring Boot 4.2.1 (released 2026-12-18) with Spring Framework 7.1.1 and Java 27
  LTS, matching `sources/registry/versions.yaml`.
- Pinned reference pages are `/spring-boot/4.2/` and Javadoc `/spring-boot/4.2.1/`
  API paths. On 2026-12-22 some `/4.2/` pages showed an in-development banner or a
  "Spring Boot Stable 4.2.0" selector; do not quote those banners as version facts.
  Use the pinned URLs below.
- The lab module `code/java-configuration-and-profiles/` builds with the Boot 4.2.1
  BOM and Java 27 toolchain. `./gradlew clean build` passes with 9 tests, 0 failures.

## Official sources (tier 1)

### spring-boot-4-2-externalized-configuration: Externalized Configuration (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/features/external-config.html
- Accessed: 2026-12-22
- Locator: Externalized Configuration; PropertySource order; Config data; Importing
  Additional Data; Profile Specific Files; Importing Additional Data; Activation
  Properties; Property Placeholders; Encrypting Properties; Working With YAML;
  Config Tree; Configuration Properties; Constructor Binding; Relaxed Binding;
  Merging Complex Types; Validation; @ConfigurationProperties vs. @Value
- Verbatim excerpts:
  > "Spring Boot lets you externalize your configuration so that you can work with
  > the same application code in different environments. You can use a variety of
  > external configuration sources including Java properties files, YAML files,
  > environment variables, and command-line arguments. Property values can be
  > injected directly into your beans by using the `@Value` annotation, accessed
  > through Spring's `Environment` abstraction, or be bound to structured objects
  > through `@ConfigurationProperties`."
  > "Spring Boot uses a very particular `PropertySource` order that is designed to
  > allow sensible overriding of values. Later property sources can override the
  > values defined in earlier ones. Sources are considered in the following order:
  > Default properties (specified by setting `SpringApplication.setDefaultProperties(Map)`).
  > `@PropertySource` annotations on your `@Configuration` classes. Please note that
  > such property sources are not added to the `Environment` until the application
  > context is being refreshed. This is too late to configure certain properties such
  > as `logging.*` and `spring.main.*` which are read before refresh begins.
  > Config data (such as `application.properties` files).
  > A `RandomValuePropertySource` that has properties only in `random.*`.
  > OS environment variables.
  > Java System properties (`System.getProperties()`).
  > JNDI attributes from `java:comp/env`.
  > `ServletContext` init parameters.
  > `ServletConfig` init parameters.
  > Properties from `SPRING_APPLICATION_JSON` (inline JSON embedded in an environment
  > variable or system property).
  > Command line arguments.
  > `properties` attribute on your tests. Available on `@SpringBootTest` and the test
  > annotations for testing a particular slice of your application.
  > `@DynamicPropertySource` annotations in your tests.
  > `@TestPropertySource` annotations on your tests.
  > Devtools global settings properties in the `$HOME/.config/spring-boot` directory
  > when devtools is active."
  > "Config data files are considered in the following order:
  > Application properties packaged inside your jar (`application.properties` and YAML variants).
  > Profile-specific application properties packaged inside your jar (`application-{profile}.properties` and YAML variants).
  > Application properties outside of your packaged jar (`application.properties` and YAML variants).
  > Profile-specific application properties outside of your packaged jar (`application-{profile}.properties` and YAML variants)."
  > "It is recommended to stick with one format for your entire application. If you
  > have configuration files with both `.properties` and YAML format in the same
  > location, `.properties` takes precedence."
  > "If you do not like `application` as the configuration file name, you can switch
  > to another file name by specifying a `spring.config.name` environment property."
  > "`spring.config.name`, `spring.config.location`, and
  > `spring.config.additional-location` are used very early to determine which files
  > have to be loaded. They must be defined as an environment property (typically an
  > OS environment variable, a system property, or a command-line argument)."
  > "Locations configured by using `spring.config.location` replace the default
  > locations. ... If you prefer to add additional locations, rather than replacing
  > them, you can use `spring.config.additional-location`. Properties loaded from
  > additional locations can override those in the default locations."
  > "Application properties may import further config data from other locations using
  > the `spring.config.import` property. Imports are processed as they are
  > discovered, and are treated as additional documents inserted immediately below
  > the one that declares the import. ... Values from the imported `dev.properties`
  > will take precedence over the file that triggered the import. ... An import will
  > only be imported once no matter how many times it is declared."
  > "You can use the `optional:` prefix with the `spring.config.location` and
  > `spring.config.additional-location` properties, as well as with
  > `spring.config.import` declarations."
  > "If you want to ignore all `ConfigDataLocationNotFoundException` errors and
  > always continue to start your application, you can use the
  > `spring.config.on-not-found` property. Set the value to `ignore` using
  > `SpringApplication.setDefaultProperties(…)` or with a system/environment variable."
  > "If a config file location includes the `*` character for the last path segment,
  > it is considered a wildcard location. Wildcards are expanded when the config is
  > loaded so that immediate subdirectories are also checked."
  > "Spring Boot allows you to split a single physical file into multiple logical
  > documents which are each added independently. Documents are processed in order,
  > from top to bottom. Later documents can override the properties defined in
  > earlier ones. ... For `application.properties` files a special `#---` or `!---`
  > comment is used to mark the document splits."
  > "You can conditionally activate a properties document using
  > `spring.config.activate.*`. ... `on-profile`: A profile expression that must
  > match for the document to be active, or a list of profile expressions of which at
  > least one must match for the document to be active. ... `on-cloud-platform`: The
  > `CloudPlatform` that must be detected for the document to be active."
  > "You should always refer to property names in the placeholder using their
  > canonical form (kebab-case using only lowercase letters). This will allow Spring
  > Boot to use the same logic as it does when relaxed binding
  > `@ConfigurationProperties`."
  > "Spring Boot does not provide any built-in support for encrypting property
  > values, however, it does provide the hook points necessary to modify values
  > contained in the Spring `Environment`. The `EnvironmentPostProcessor` interface
  > allows you to manipulate the `Environment` before the application starts. ... If
  > you need a secure way to store credentials and passwords, the Spring Cloud Vault
  > project provides support for storing externalized configuration in HashiCorp
  > Vault."
  > "YAML documents need to be converted from their hierarchical format to a flat
  > structure that can be used with the Spring `Environment`. ... YAML lists also need
  > to be flattened. They are represented as property keys with `[index]`
  > dereferencers. ... Properties that use the `[index]` notation can be bound to Java
  > `List` or `Set` objects using Spring Boot's `Binder` class."
  > "The names of the folders and files under the config tree form the property name.
  > ... you can set `spring.config.import` to `optional:configtree:/etc/config/myapp`.
  > Filenames with dot notation are also correctly mapped."
  > "Using the `@Value("${property}")` annotation to inject configuration properties
  > can sometimes be cumbersome, especially if you are working with multiple
  > properties or your data is hierarchical in nature. Spring Boot provides an
  > alternative method of working with properties that lets strongly typed beans
  > govern and validate the configuration of your application."
  > "If the class has a single parameterized constructor, one property is created per
  > constructor parameter, unless the constructor is annotated with `@Autowired`. ...
  > To use constructor binding the class must be compiled with `-parameters`. This
  > will happen automatically if you use Spring Boot's Gradle plugin or if you use
  > Maven and `spring-boot-starter-parent`."
  > "You cannot use constructor binding with beans that are created by the regular
  > Spring mechanisms (for example `@Component` beans, beans created by using `@Bean`
  > methods or beans loaded by using `@Import`)."
  > "If `@ConfigurationProperties` beans are registered through
  > `@EnableConfigurationProperties` instead of automatic scanning, the `@Profile`
  > annotation needs to be specified on the `@Configuration` class that has the
  > `@EnableConfigurationProperties` annotation."
  > "Spring Boot uses some relaxed rules for binding `Environment` properties to
  > `@ConfigurationProperties` beans, so there does not need to be an exact match
  > between the `Environment` property name and the bean property name. Common
  > examples where this is useful include dash-separated environment properties (for
  > example, `context-path` binds to `contextPath`), and capitalized environment
  > properties (for example, `PORT` binds to `port`)."
  > Relaxed binding table: `my.main-project.person.first-name` (kebab case, recommended
  > for `.properties` and YAML), `my.main-project.person.firstName` (standard camel
  > case), `my.main-project.person.first_name` (underscore notation, alternative for
  > `.properties` and YAML), `MY_MAINPROJECT_PERSON_FIRSTNAME` (upper case format,
  > recommended for system environment variables). "The prefix value for the
  > annotation must be in kebab case (lowercase and separated by `-`, such as
  > `my.main-project.person`)."
  > "When lists are configured in more than one place, overriding works by replacing
  > the entire list. ... When a `List` is specified in multiple profiles, the one with
  > the highest priority (and only that one) is used."
  > "For `Map` properties, you can bind with property values drawn from multiple
  > sources. However, for the same property in multiple sources, the one with the
  > highest priority is used."
  > "When setting `MY_PROPS_VALUES_KEY=value`, the `values` `Map` contains a
  > `{"key"="value"}` entry. Only the environment variable name is lower-cased, not
  > the value. When setting `MY_PROPS_VALUES_KEY=VALUE`, the `values` `Map` contains a
  > `{"key"="VALUE"}` entry."
  > "Relaxed binding uses a cache to improve performance. By default, this caching is
  > only applied to immutable property sources. To customize this behavior, for
  > example to enable caching for mutable property sources, use
  > `ConfigurationPropertyCaching`."
  > "Spring Boot attempts to validate `@ConfigurationProperties` classes whenever they
  > are annotated with Spring's `@Validated` annotation. You can use JSR-303
  > `jakarta.validation` constraint annotations directly on your configuration class.
  > To do so, ensure that a compliant JSR-303 implementation is on your classpath and
  > then add constraint annotations to your fields ... You can also trigger validation
  > by annotating the `@Bean` method that creates the configuration properties with
  > `@Validated`. To cascade validation to nested properties the associated field must
  > be annotated with `@Valid`."
  > Table `@ConfigurationProperties` vs. `@Value`: relaxed binding Yes vs. Limited;
  > metadata support Yes vs. No; SpEL evaluation No vs. Yes. "If you do want to use
  > `@Value`, we recommend that you refer to property names using their canonical
  > form (kebab-case using only lowercase letters)."
  > "The `env` and `configprops` endpoints can be useful in determining why a property
  > has a particular value. You can use these two endpoints to diagnose unexpected
  > property values."

### spring-boot-4-2-profiles: Profiles (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/features/profiles.html
- Accessed: 2026-12-22
- Locator: Profiles; Adding Active Profiles; Profile Groups; Programmatically Setting
  Profiles; Profile-specific Configuration Files
- Verbatim excerpts:
  > "Spring Profiles provide a way to segregate parts of your application configuration
  > and make it be available only in certain environments. Any `@Component`,
  > `@Configuration` or `@ConfigurationProperties` can be marked with `@Profile` to
  > limit when it is loaded."
  > "If `@ConfigurationProperties` beans are registered through
  > `@EnableConfigurationProperties` instead of automatic scanning, the `@Profile`
  > annotation needs to be specified on the `@Configuration` class that has the
  > `@EnableConfigurationProperties` annotation. In the case where
  > `@ConfigurationProperties` are scanned, `@Profile` can be specified on the
  > `@ConfigurationProperties` class itself."
  > "You can use a `spring.profiles.active` `Environment` property to specify which
  > profiles are active. ... You could also specify it on the command line by using the
  > following switch: `--spring.profiles.active=dev,hsqldb`. If no profile is active, a
  > default profile is enabled. The name of the default profile is `default` and it can
  > be tuned using the `spring.profiles.default` `Environment` property."
  > "`spring.profiles.active` and `spring.profiles.default` can only be used in
  > non-profile-specific documents. This means they cannot be included in profile
  > specific files or documents activated by `spring.config.activate.on-profile`."
  > "The `spring.profiles.active` property follows the same ordering rules as other
  > properties. The highest `PropertySource` wins. This means that you can specify
  > active profiles in `application.properties` and then replace them by using the
  > command line switch."
  > "By default, profile names in Spring Boot may contain letters, numbers, or
  > permitted characters (`-`, `_`, `.`, `+`, `@`). In addition, they can only start
  > and end with a letter or number. ... you can set `spring.profiles.validate` to
  > `false` in your `application.properties` or `application.yaml` file."
  > "The `spring.profiles.include` property can be used to add active profiles on top
  > of those activated by the `spring.profiles.active` property. ... Included profiles
  > are added before any `spring.profiles.active` profiles."
  > "A profile group allows you to define a logical name for a related group of
  > profiles. ... `spring.profiles.group.production[0]=proddb`
  > `spring.profiles.group.production[1]=prodmq` ... Our application can now be
  > started using `--spring.profiles.active=production` to activate the `production`,
  > `proddb` and `prodmq` profiles in one hit. Similar to `spring.profiles.active` and
  > `spring.profiles.include`, `spring.profiles.group` can only be used in
  > non-profile-specific documents."
  > "You can programmatically set active profiles by calling
  > `SpringApplication.setAdditionalProfiles(…)` before your application runs. It is
  > also possible to activate profiles by using Spring's `ConfigurableEnvironment`
  > interface."
  > "Profile-specific variants of both `application.properties` (or `application.yaml`)
  > and files referenced through `@ConfigurationProperties` are considered as files
  > and loaded."

### spring-boot-4-2-application-properties: Spring Boot 4.2 Application Properties
- URL: https://docs.spring.io/spring-boot/4.2/appendix/application-properties/index.html
- Accessed: 2026-12-22
- Locator: Core Properties (`spring.config.*`, `spring.profiles.*`, `spring.properties.migrator.fail`)
- Verbatim excerpts:
  > "`spring.profiles.active` Comma-separated list of active profiles. Can be
  > overridden by a command line switch."
  > "`spring.profiles.default` Name of the profile to enable if no profile is active.
  > `default`"
  > "`spring.profiles.group.*` Profile groups to define a logical name for a related
  > group of profiles."
  > "`spring.profiles.include` Unconditionally activate the specified comma-separated
  > list of profiles (or list of profiles if using YAML)."
  > "`spring.profiles.validate` Whether profiles should be validated to ensure
  > sensible names are used. `true`"
  > "`spring.config.additional-location` Config file locations used in addition to the
  > defaults."
  > "`spring.config.import` Import additional config data."
  > "`spring.config.location` Config file locations that replace the defaults."
  > "`spring.config.name` Config file name. `application`"
  > "`spring.properties.migrator.fail` When the application should fail to start
  > because of configuration keys that need to be migrated. `never`"

### spring-boot-4-2-1-configuration-properties-javadoc: Spring Boot 4.2.1 API: ConfigurationProperties
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/ConfigurationProperties.html
- Accessed: 2026-12-22
- Locator: Annotation Interface ConfigurationProperties; value/prefix; ignoreInvalidFields; ignoreUnknownFields
- Verbatim excerpts:
  > "Annotation for externalized configuration. Add this to a class definition or a
  > `@Bean` method in a `@Configuration` class if you want to bind and validate some
  > external Properties (e.g. from a `.properties` file). Binding is either performed
  > by calling setters on the annotated class or, if `@ConstructorBinding` is in use,
  > by binding to the constructor parameters. Note that contrary to `@Value`, SpEL
  > expressions are not evaluated since property values are externalized."
  > "A valid prefix is defined by one or more words separated with dots (e.g.
  > `"acme.system.feature"`)."
  > "`ignoreInvalidFields`: Flag to indicate that when binding to this object invalid
  > fields should be ignored. ... Default: `false`"
  > "`ignoreUnknownFields`: Flag to indicate that when binding to this object unknown
  > fields should be ignored. An unknown field could be a sign of a mistake in the
  > Properties. ... Default: `true`"

### spring-boot-4-2-1-default-value-javadoc: Spring Boot 4.2.1 API: DefaultValue
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/DefaultValue.html
- Accessed: 2026-12-22
- Locator: Annotation Interface DefaultValue; value
- Verbatim excerpts:
  > "Annotation that can be used to specify the default value when binding to an
  > immutable property. This annotation can also be used with nested properties to
  > indicate that a value should always be bound (rather than binding null). The value
  > from this annotation will only be used if the property is not found in the
  > property sources used by the `Binder`. For example, if the property is present in
  > the `Environment` when binding to `@ConfigurationProperties`, the default value for
  > the property will not be used even if the property value is empty. Property
  > placeholders in the default value are resolved using the Binder's
  > `PlaceholdersResolver` before the value is converted to the property's type."
  > "The default value of the property. Can be an array of values for collection or
  > array-based properties."

### spring-boot-4-2-configuration-metadata-annotation-processor: Generating Your Own Metadata by Using the Annotation Processor (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/specification/configuration-metadata/annotation-processor.html
- Accessed: 2026-12-22
- Locator: Configuring the Annotation Processor; Automatic Metadata Generation; Javadoc;
  Nested Properties
- Verbatim excerpts:
  > "You can easily generate your own configuration metadata file from items
  > annotated with `@ConfigurationProperties` by using the
  > `spring-boot-configuration-processor` jar. The jar includes a Java annotation
  > processor which is invoked as your project is compiled."
  > "With Gradle, a dependency should be declared in the `annotationProcessor`
  > configuration, as shown in the following example: `annotationProcessor
  > "org.springframework.boot:spring-boot-configuration-processor"`"
  > "The annotation processor automatically considers inner classes as nested
  > properties."
  > "The Javadoc on fields is used to populate the `description` attribute. ... If you
  > use `@ConfigurationProperties` with record class then record components'
  > descriptions should be provided via class-level Javadoc tag `@param` (there are
  > no explicit instance fields in record classes to put regular field-level Javadocs
  > on)."
  > "The annotation processor applies a number of heuristics to extract the default
  > value from the source model. Default values can only be extracted when the type is
  > available as source code that is being compiled. They will not be extracted when
  > the type is only available as a compiled class from a dependency. Furthermore,
  > default values have to be provided statically."
  > "If the class has a single parameterized constructor, one property is created per
  > constructor parameter, unless the constructor is annotated with `@Autowired`. If
  > the class has a constructor explicitly annotated with `@ConstructorBinding`, one
  > property is created per constructor parameter for that constructor. Otherwise,
  > properties are discovered through the presence of standard getters and setters
  > with special handling for collection and map types."
  > "The processor picks up both classes and methods that are annotated with
  > `@ConfigurationProperties`. It also picks classes that are annotated with
  > `@ConfigurationPropertiesSource`. Custom annotations that are meta-annotated with
  > either of those annotations are not supported."

### spring-boot-4-2-test-utilities: Test Utilities (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/test-utilities.html
- Accessed: 2026-12-22
- Locator: ConfigDataApplicationContextInitializer; TestPropertyValues
- Verbatim excerpts:
  > "`ConfigDataApplicationContextInitializer` is an `ApplicationContextInitializer`
  > that you can apply to your tests to load Spring Boot `application.properties`
  > files. You can use it when you do not need the full set of features provided by
  > `@SpringBootTest`."
  > "Using `ConfigDataApplicationContextInitializer` alone does not provide support
  > for `@Value("${…}")` injection. Its only job is to ensure that
  > `application.properties` files are loaded into Spring's `Environment`. For `@Value`
  > support, you need to either additionally configure a
  > `PropertySourcesPlaceholderConfigurer` or use `@SpringBootTest`, which
  > auto-configures one for you."
  > "`TestPropertyValues` lets you quickly add properties to a
  > `ConfigurableEnvironment` or `ConfigurableApplicationContext`."

### spring-boot-4-2-1-application-context-runner-javadoc: Spring Boot 4.2.1 API: ApplicationContextRunner
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/context/runner/ApplicationContextRunner.html
- Accessed: 2026-12-22
- Locator: Class ApplicationContextRunner; inherited methods
- Verbatim excerpts:
  > "An `ApplicationContext` runner for a standard, non-web environment
  > `ConfigurableApplicationContext`."
  > Inherited methods include `run`, `withUserConfiguration`, `withConfiguration`,
  > `withPropertyValues`, `withSystemProperties`, `withInitializer`, `withBean`,
  > `withClassLoader`, and `withAllowBeanDefinitionOverriding`.

### spring-boot-4-2-1-bind-validation-exception-javadoc: Spring Boot 4.2.1 API: BindValidationException
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/context/properties/bind/validation/BindValidationException.html
- Accessed: 2026-12-22
- Locator: Class BindValidationException; getValidationErrors
- Verbatim excerpts:
  > "Error thrown when validation fails during a bind operation."
  > "`getValidationErrors()` — Return the validation errors that caused the exception."

### spring-boot-4-2-build-systems: Build Systems (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/using/build-systems.html
- Accessed: 2026-12-22
- Locator: Starters
- Verbatim excerpts:
  > "`spring-boot-starter-validation` | Starter for using Java Bean Validation with
  > Hibernate Validator"
  > "`spring-boot-starter-validation-test` | Starter for testing Java Bean Validation
  > with Hibernate Validator"

### spring-boot-4-0-migration-guide: Spring Boot 4.0 Migration Guide
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Accessed: 2026-12-22
- Locator: Configuration Properties Migration; Test Code; Starters; Upgrading Core
  Features (EnvironmentPostProcessor package changes)
- Verbatim excerpts:
  > "Configuration properties were renamed/removed and developers need to update their
  > `application.properties` / `application.yml` accordingly. To help you with that,
  > Spring Boot provides a `spring-boot-properties-migrator` module. Once added as a
  > dependency to your project, this will not only analyze your application's
  > environment and print diagnostics at startup, but also temporarily migrate
  > properties at runtime for you. ... Once you're done with the migration, please make
  > sure to remove this module from your project's dependencies."
  > "The `EnvironmentPostProcessor` interface has also moved from
  > `org.springframework.boot.env` to `org.springframework.boot`. If you have deep
  > integrations with Spring Boot you may need to update both your code and your
  > `spring.factories` files. The deprecated form of the `EnvironmentPostProcessor` is
  > still available in Spring Boot 4.0, but will be removed at a later date."
  - Boot 4.2 context (verifier finding): Boot 4.2 release notes state that classes,
    methods, and properties deprecated in 4.0 are removed in 4.2. A Boot 4.2 target
    must use `org.springframework.boot.EnvironmentPostProcessor`; the 4.0 migration
    quote is historical about 4.0.
  > "All Spring Boot test modules are named `spring-boot-<technology>-test`. ... All
  > test "starter" POMs are named `spring-boot-starter-<technology>-test`."
  > "Given that all test "starter" POMs bring `spring-boot-starter-test` transitively,
  > you don't need to define this starter anymore. Rather, you should list the starters
  > of the technologies that are under test for the module."
  > "Jakarta Validation | `spring-boot-starter-validation` |
  > `spring-boot-starter-validation-test`"

### spring-boot-4-2-release-notes: Spring Boot 4.2 Release Notes
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Accessed: 2026-12-22
- Locator: Harmonization of Sets and Maps in Configuration Properties; Property
  Placeholders and @DefaultValue; Properties Migrator Fail Support; Miscellaneous
- Verbatim excerpts:
  > "Configuration properties that are shipped by Spring Boot now use the same
  > implementation as the binder for consistency. Binding to those types now keeps
  > the order specified in the configuration file consistently. You may be impacted if
  > you were relying on the order by reading the raw `Set` or `Map`."
  > "`@DefaultValue` now supports property placeholders. Any placeholders in default
  > values will be resolved as part of the property binding process."
  > "The `spring-boot-properties-migrator` now includes a property that can be set to
  > fail the application on errors or warnings. See the updated documentation for
  > details."
  > "`null` values, empty objects, and empty arrays in `SPRING_APPLICATION_JSON` are
  > now mapped to empty strings, consistent with YAML."

### spring-framework-7-1-bean-definition-profiles: Bean Definition Profiles (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/7.1/core/beans/environment.html
- Accessed: 2026-12-22
- Locator: Bean Definition Profiles; profile expressions
- Verbatim excerpts:
  > "The profile string may contain a simple profile name (for example,
  > `production`) or a profile expression. A profile expression allows for more
  > complicated profile logic to be expressed (for example, `production & us-east`).
  > The following operators are supported in profile expressions: `!`: A logical NOT of
  > the profile; `&`: A logical AND of the profiles; `|`: A logical OR of the
  > profiles. You cannot mix the `&` and `|` operators without using parentheses. For
  > example, `production & us-east | eu-central` is not a valid expression. It must be
  > expressed as `production & (us-east | eu-central)`."
  > "You can use `@Profile` as a meta-annotation for the purpose of creating a custom
  > composed annotation."

### spring-boot-4-2-validation: Validation (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/io/validation.html
- Accessed: 2026-12-22
- Locator: Validation
- Verbatim excerpts:
  > "The method validation feature supported by Bean Validation 1.1 is automatically
  > enabled as long as a JSR-303 implementation (such as Hibernate Validator,
  > typically provided by `spring-boot-starter-validation`) is on the classpath."
  - Scope note: this page covers Spring's method-validation feature; the
    `@ConfigurationProperties` `@Validated` binding behavior is documented in the
    Externalized Configuration page above.

## Books (tier 2)

### 1e6da264347e — Pro Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 2 "Spring Boot Internals and Features", PDF pp. 61-66.
- Excerpts/paraphrases:
  > p. 61: "One of the most powerful features of Spring Boot is its support for
  > externalized configuration. This allows you to run the same application code in
  > different environments (development, testing, production) without modification.
  > You can use properties files, YAML files, environment variables, and command-line
  > arguments to manage your configuration." "Spring Boot uses a very specific order
  > of precedence to resolve properties, but most of the time you will work with
  > `application.properties` or `application.yaml` located in
  > `src/main/resources`."
  > p. 62: "While you can use the `@Value` annotation to inject individual
  > properties, Spring Boot encourages the use of type-safe configuration properties.
  > This involves creating a class (or a record) that maps to a specific prefix in
  > your configuration file."
  > p. 63: `@ConfigurationProperties(prefix = "crm") public record CrmProperties(String
  > welcomeMessage, int maxResults) {}`; `crm.welcome-message` and
  > `crm.max-results=50`; `@ConfigurationPropertiesScan` "tells Spring to scan for
  > any class annotated with `@ConfigurationProperties`", then the properties can be
  > injected like any other bean.
  > p. 64: "`@ConfigurationProperties`: Maps external properties to a Java object. It
  > supports relaxed binding, meaning `crm.welcome-message`, `crm.welcome_message`,
  > and `crm.WELCOME_MESSAGE` all map to the same field."
  > p. 65: "Spring Profiles provide a way to segregate parts of your application
  > configuration and make it available only in certain environments. You can have
  > separate bean definitions or property files for development, testing, and
  > production." `application-{profile}.properties` overrides defaults; activate with
  > `spring.profiles.active` or `-Dspring-boot.run.profiles=dev`; restrict beans with
  > `@Profile`.
  > p. 66: `@Configuration` + `@Profile("!prod")` on `CustomerConfiguration`; "The
  > `!prod` expression means this bean will be created in any profile except 'prod'."

### cb5f0f7eb327 — Learning Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 1 "Core Features of Spring Boot", PDF pp. 38-42 (plus p. 40 tip).
- Excerpts/paraphrases:
  > p. 38: "Spring Boot introduces configuration properties as a way to plug property
  > settings into any Spring bean. Spring Boot may load certain properties with
  > default values, but we have the opportunity to override them." Shows
  > `server.port=9000` in `application.properties`; file format is key-value pairs
  > separated by `=`.
  > p. 39: custom properties example with `@Component` and
  > `@ConfigurationProperties(prefix = "my.app")`; "configuration properties can be
  > applied to any Spring bean ... not just to Spring Boot's autoconfigured beans, but
  > to our own Spring beans!"
  > p. 40: "When using records with `@ConfigurationProperties`, it should not be
  > annotated with `@Component`. Instead, it must be registered using either
  > `@ConfigurationPropertiesScan` or `@EnableConfigurationProperties(MyCustomProperties.class)`
  > on the Spring Boot application class." Also shows `app.security` prefix for a
  > value that should not be baked into the app.
  > p. 41: "Spring Boot not only looks for that application.properties tucked inside
  > our JAR file upon startup. It will also look directly in the folder from where we
  > run the application ... We can deliver our JAR file along with an
  > application.properties file right beside it as an immediate way to override
  > pre-baked properties"; tip: control locations with `SPRING_CONFIG_LOCATION`.
  > p. 42: "Profiles are named sets of configurations that allow an application to
  > change its behavior based on the environment in which it runs." Shows
  > `application-dev.properties` and `application-test.properties`;
  > `-Dspring.profiles.active=test`; internal and external profile-specific files are
  > also scanned. Note: "it's usually best practice to let application.properties be
  > the production version of property settings. Use other profiles for other
  > environments or configurations."

### 7989556559b4 — Cloud Native Spring in Action (2023)
- Locator: Ch. 4 "Externalized configuration management", PDF pp. 149-157.
- Excerpts/paraphrases:
  > p. 149: prioritized list of common property sources (highest priority first):
  > `@TestPropertySource` on tests; command-line arguments; JVM system properties;
  > OS environment variables; configuration data files; `@PropertySource` on
  > `@Configuration` classes; default properties from
  > `SpringApplication.setDefaultProperties`. Configuration data file priority:
  > profile-specific outside JAR; non-specific outside JAR; profile-specific inside
  > JAR; non-specific inside JAR. "The beauty of property handling in Spring is that
  > you don't need to know the specific property source to get a value: the
  > Environment abstraction lets you access any property defined in any source through
  > a unified interface."
  > pp. 150-151: compares `Environment.getProperty(...)`, `@Value("${server.port}")`,
  > and `@ConfigurationProperties`; recommends configuration properties because keys
  > stay in one typed object instead of being hardcoded across code.
  > p. 151: add `@ConfigurationPropertiesScan` to the Spring Boot application class;
  > note that `@EnableConfigurationProperties` can name the classes directly.
  > p. 152: `@ConfigurationProperties(prefix = "polar")` with Javadoc on fields;
  > "That will automatically generate metadata for the new properties and store them
  > in `META-INF/spring-configuration-metadata.json` when building the project. The
  > IDE can pick them up, show you the description message for each property, and help
  > you with autocompletion and type checks." Shows
  > `annotationProcessor 'org.springframework.boot:spring-boot-configuration-processor'`.
  > p. 154: profiles are feature flags and configuration groups; "Beans assigned to
  > the default profile are only activated when no other profile is active."
  > p. 155: recommends naming profiles for functionality (for example `testdata` or
  > `kubernetes`) rather than deployment environment; pp. 155-156 show
  > `@Component @Profile("testdata") BookDataLoader` (listing starts on p. 155 and
  > continues on p. 156).
  > p. 157: "Profile-specific property files take precedence over the non-specific
  > property files, so the value defined in `application-dev.yml` would take
  > precedence over the one in `application.yml`." Warns against packaging
  > environment-named profile files with the application (15-Factor).
  > Book-era caveat: 2023 Boot 3 example uses `javax.validation` in other chapters;
  > this chapter uses `jakarta.validation` for Boot 4.2/Spring Framework 7.1.

### ea537ad8d955 — Spring Start Here (2021)
- Locator: Ch. 11 "Consuming REST endpoints", PDF p. 278.
- Excerpts/paraphrases:
  > p. 278: `@Value("${name.service.url}") private String paymentsServiceUrl;` with
  > the margin note "We take the URL to the payment service from the properties
  > file."
  > Book-era caveat: Boot 2.x-era example; use the `@Value` idea, not its old
  > dependencies. The chapter contrasts this single-value injection with typed
  > `@ConfigurationProperties`.

## Lab evidence and verification notes

- `code/java-configuration-and-profiles/` lab cases:
  1. `NotificationPropertiesBindingTest.bindsDefaultsAndRelaxedNames()` binds
     `app.notification.welcome_message`, `max_retries`, `channels`, `headers.team`,
     and `retry.*` into the `NotificationProperties` record; `enabled` defaults to
     `true`, `timeout` defaults to `PT2S`, `channels` defaults to `[email]` when not
     overridden, and camel-case record components receive kebab/underscore names.
  2. `bindsEnvironmentStyleNamesAndTestPropertiesOverrideThem()` replaces the
     test context's `systemEnvironment` property source with
     `APP_NOTIFICATION_WELCOME_MESSAGE`, `APP_NOTIFICATION_MAX_RETRIES`, and
     `APP_NOTIFICATION_HEADERS_TEAM`; the test property source overrides the env
     value, env values bind through relaxed rules, and the map key is lower-cased.
  3. `failsStartupWhenValidationFails()` supplies an empty welcome message,
     `max-retries=20`, and `backoff-ms=50`; startup fails with
     `ConfigurationPropertiesBindException`, whose root cause is
     `BindValidationException` ("Binding validation errors on app.notification") with
     field errors for `welcomeMessage`, `maxRetries`, and `backoffMs`.
  4. `ProfileSelectionTest` covers `default` -> console sink, `dev` -> console sink,
     `prod` -> durable sink, and `prod,staging` -> no sink (`@Profile("prod & !staging")`).
  5. `ConfigDataAndPrecedenceTest` starts the full non-web Spring Boot application
     with `spring.profiles.active=production`. The `production` group activates
     `prod` and `metrics`; `application-prod.properties` overrides packaged
     `application.properties`; command-line `--app.notification.max-retries=9`
     overrides profile data; `application-metrics.properties` contributes a merged
     `headers.metrics-enabled` map entry; the durable audit sink is selected.
  6. `ConfigurationMetadataTest` reads generated
     `META-INF/spring-configuration-metadata.json` and asserts
     `app.notification.welcome-message` with description `user-facing greeting`, and
     nested `app.notification.retry.backoff-ms`.
- Build output (2026-12-22): `(cd code/java-configuration-and-profiles && ./gradlew
  clean build --console=plain)` -> `BUILD SUCCESSFUL`; 9 tests, 0 failures, on
  Gradle 9.9.4 and the Java 27 toolchain. Generated metadata (from the build)
  contains 9 properties and 2 groups; nested `retry` fields are flattened into
  `app.notification.retry.*`.
- Precedence caveat observed from official order: test property sources
  (`properties` attribute, `@DynamicPropertySource`, `@TestPropertySource`) sit
  above command-line arguments and environment variables; in `ApplicationContextRunner`,
  `withPropertyValues` maps to test properties, so it overrides a simulated
  `systemEnvironment` source, while a full `SpringApplication` run lets command-line
  arguments override config data files and environment/default properties.
- `@Profile` expression note: Boot docs show `@Profile("production")`; the lab uses
  Spring profile expressions (`dev | default`, `prod & !staging`) and tests both
  selection and exclusion. Spring profile expressions are supported by Spring
  Framework's `Profiles.of(...)` condition; cite the Boot profiles page for the
  annotation and active-profile mechanics, and the lab for expression behavior.
- `@ConfigurationPropertiesScan` vs `@EnableConfigurationProperties`: constructor-bound
  records are not `@Component` beans; the lab uses `@ConfigurationPropertiesScan` on
  the application and `@EnableConfigurationProperties(NotificationProperties.class)`
  on the isolated test configuration.
- Official-source caveat: Boot 4.2 pages show stable 4.2.0 wording and an
  in-development banner on some pages; the module resolves 4.2.1 via BOM. No banner
  text is used as a fact.
- Metadata note: generated descriptions come from lowercase record Javadoc
  `@param`; nested `Retry` record fields currently have no `@param` descriptions in
  the generated JSON (defaults and types are present). The chapter states this
  limitation and shows the class-level `@param` pattern.
- Independent verification (2026-12-22): fresh-context `researcher-web` verifier
  checked 16 claim groups against live official Spring Framework/Boot 4.2/4.2.1
  sources: pass with fixes. Fixes applied: (a) clarified `EnvironmentPostProcessor`
  for the 4.2 target (old 4.0 form deprecated; Boot 4.2 removes APIs deprecated in
  4.0); (b) reworded config-tree wording to folder/file names form the property
  name; (c) corrected the Cloud Native listing locator to pp. 155-156. The verifier
  could not confirm the "present but empty" `@DefaultValue` sentence live, but the
  4.2.1 `DefaultValue` Javadoc quote in this packet explicitly states "the default
  value for the property will not be used even if the property value is empty"; the
  chapter keeps that verifiable wording. Only `spring.config.name` has default
  `application` in the appendix; the chapter states it only for that key.

## 2026-12-23 latest-only revision

- Chapter updated to Java 27 / Spring Framework 7.1.1 / Spring Boot 4.2.1 with
  current APIs only; section 4 rewritten as a current capability map. Spring Boot
  4.2.1 reference/Javadoc/release notes checked 2026-12-23 with current citations.
- Lab code stays on Boot 4.2.1 BOM; tests pass on Temurin 27.0.1.1.
