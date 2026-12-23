---
id: packet.02-spring-boot-testing-overview
chapter: 02.spring-boot-testing-overview
created: 2026-12-23
updated: 2026-12-23
versions: { java: "25", spring-framework: "7.1.1", spring-boot: "4.2.1", junit: "6.1.3", testcontainers: "2.0.5" }
status: complete
---

# Research Packet: Spring Boot Testing Slices

## Questions to answer

1. How does Spring Boot's test bootstrap find configuration, load context, and cache it?
   What changes the cache key, what does `@DirtiesContext` do, and how do
   `@TestConfiguration`, profiles, and test properties fit in?
2. What exactly does each test slice load and exclude: `@WebMvcTest`, `@DataJpaTest`,
   `@JsonTest`, `@RestClientTest`, `@JdbcTest`, and `@WebFluxTest`? Which Boot 4
   module/starter and which package owns each annotation in 4.2.1?
3. How do `MockMvc`, `MockMvcTester`, and `RestTestClient` test HTTP behavior without
   and with a running server? How are validation, ProblemDetail, 404, 406, 415, and
   `Location` assertions written in Boot 4.2?
4. How do `@MockitoBean` and `@MockitoSpyBean` replace beans, what changed from
   `@MockBean`/`@SpyBean`, and how do bean overrides interact with context caching?
5. How do Testcontainers containers start and stop, how does `@ServiceConnection`
   bind a container to Spring Boot connection details, and why is lifecycle ownership
   a real test-suite concern? What is the minimal deterministic PostgreSQL lab?
6. What changed in Boot 4.0/4.2, JUnit 6, and Testcontainers 2.x that breaks or
   changes familiar Boot 3 / JUnit 5 / Testcontainers 1.x testing code?
7. What are the trade-offs, anti-patterns, production/CI checks, and decision rules
   for choosing unit, slice, full-context, or container-backed tests?

## Version pin

- Spring Boot 4.2.1 (BOM) with Spring Framework 7.1.1, Java 27 toolchain, JUnit
  Jupiter 6.1.3, Testcontainers 2.0.5, Jackson 3.1.9 (`tools.jackson.core:jackson-databind`),
  H2 2.5.252 (test-only), PostgreSQL JDBC 42.7.15, Gradle 9.9.4, matching
  `sources/registry/versions.yaml`.
- Pinned reference pages are under `/spring-boot/4.2/` and Javadoc under
  `/spring-boot/4.2.1/`; Spring Framework reference pages are the stable 7.1 pages.
  Some `/4.2/` pages display a version selector such as "Spring Boot Stable 4.2.0";
  do not quote selector banners as version facts. The project resolves 4.2.1 through
  the Boot 4.2.1 BOM.
- Boot 4.2.1 BOM properties observed in the resolved dependency cache:
  `junit-jupiter.version=6.1.3`, `testcontainers.version=2.0.5`,
  `postgresql.version=42.7.15`, `h2.version=2.5.252`. Boot 4.2 release notes list
  JUnit Jupiter 6.1.3 and Jackson 3.1.9 in the managed dependency table.
- Lab module: `code/java-spring-boot-test-slices/`. `./gradlew clean test` passes:
  21 tests, 0 skipped, 0 failures, 0 errors. The PostgreSQL Testcontainers test uses
  the locally cached `postgres:19-alpine` image and Testcontainers Ryuk
  `testcontainers/ryuk:0.14.0`, so it does not require a registry pull.

## Official sources (tier 1)

### spring-boot-4-2-testing-index: Testing (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/index.html
- Accessed: 2026-12-23
- Locator: Testing; test support modules; starter; JUnit 4 vintage engine
- Verbatim excerpts:
  > "Spring Boot provides a number of utilities and annotations to help when testing
  > your application. Test support is provided by two general-purpose modules –
  > `spring-boot-test` contains core items and `spring-boot-test-autoconfigure`
  > supports auto-configuration for tests – and several focused `-test` modules that
  > provide testing support for a particular feature."
  > "Most developers use the `spring-boot-starter-test` starter, which imports both
  > general-purpose Spring Boot test modules as well as JUnit Jupiter, AssertJ,
  > Hamcrest, and a number of other useful libraries, and the focused `-test` modules
  > that are applicable to their particular application."
  > "If you have tests that use JUnit 4, JUnit 6's vintage engine can be used to run
  > them. To use the vintage engine, add a dependency on `junit-vintage-engine`..."
  > "`hamcrest-core` is excluded in favor of `org.hamcrest:hamcrest` that is part of
  > `spring-boot-starter-test`."

### spring-boot-4-2-test-modules: Test Modules (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html
- Accessed: 2026-12-23
- Locator: Test Modules table
- Verbatim excerpts:
  > "Spring Boot offers several focused, feature-specific `-test` modules:"
  > Table rows relevant to this chapter:
  > "`spring-boot-data-jpa-test` | Testing applications that use Spring Data JPA.
  > Provides the `@DataJpaTest` test slice."
  > "`spring-boot-jdbc-test` | Testing applications that using Spring JDBC. Provides
  > the `@JdbcTest` test slice."
  > "`spring-boot-restclient-test` | Testing applications that use REST clients.
  > Provides the `@RestClientTest` test slice."
  > "`spring-boot-webclient-test` | Testing applications that use `WebClient`.
  > Provides the `@WebClientTest` test slice."
  > "`spring-boot-webflux-test` | Testing applications that use Spring WebFlux.
  > Provides the `@WebFluxTest` test slice."
  > "`spring-boot-webmvc-test` | Testing applications that use Spring Web MVC.
  > Provides the `@WebMvcTest` test slice."
  > "`spring-boot-webserver-test` | Testing applications that use `WebServer`
  > implementations. Provides the `@AutoconfigureWebServer` annotation."
  - Note: the table does not list a separate Jackson/JSON `-test` module; Boot 4.2
    `@JsonTest` still comes from `spring-boot-test-autoconfigure` (below).

### spring-boot-4-2-test-scope-dependencies: Test Scope Dependencies (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/test-scope-dependencies.html
- Accessed: 2026-12-23
- Locator: starter-provided test libraries
- Verbatim excerpts:
  > "The `spring-boot-starter-test` starter (in the test scope) contains the following
  > provided libraries:"
  > "JUnit: The de-facto standard for unit testing Java applications."
  > "Spring Test & Spring Boot Test: Utilities and integration test support for Spring
  > Boot applications."
  > "AssertJ: A fluent assertion library."
  > "Hamcrest: A library of matcher objects (also known as constraints or predicates)."
  > "Mockito: A Java mocking framework."
  > "JSONassert: An assertion library for JSON."
  > "JsonPath: XPath for JSON."
  > "Awaitility: A library for testing asynchronous systems."

### spring-boot-4-2-testing-spring-boot-applications: Testing Spring Boot Applications (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
- Accessed: 2026-12-23
- Locator: Detecting Test Configuration; Using the Test Configuration Main Method;
  Testing With a Mock Environment; Testing With a Running Server; Customizing
  RestTestClient; Mocking and Spying Beans; Auto-configured Tests; Auto-configured
  JSON Tests; Auto-configured Spring MVC Tests; Auto-configured Data JPA Tests;
  Auto-configured JDBC Tests; Auto-configured REST Clients; Additional
  Auto-configuration and Slicing; User Configuration and Slicing
- Verbatim excerpts:
  > "Spring Boot's `@*Test` annotations search for your primary configuration
  > automatically whenever you do not explicitly define one. The search algorithm
  > works up from the package that contains the test until it finds a class annotated
  > with `@SpringBootApplication` or `@SpringBootConfiguration`."
  > "If you use a test annotation to test a more specific slice of your application,
  > you should avoid adding configuration settings that are specific to a particular
  > area on the main method's application class. The underlying component scan
  > configuration of `@SpringBootApplication` defines exclude filters that are used
  > to make sure slicing works as expected. If you are using an explicit
  > `@ComponentScan` directive on your `@SpringBootApplication`-annotated class, be
  > aware that those filters will be disabled."
  > "Spring's test framework caches application contexts between tests. Therefore, as
  > long as your tests share the same configuration (no matter how it is discovered),
  > the potentially time-consuming process of loading the context happens only once."
  > "By default, `@SpringBootTest` does not start the server but instead sets up a
  > mock environment for testing web endpoints. With Spring MVC, we can query our web
  > endpoints using `MockMvc`. The following integrations are available: The regular
  > `MockMvc` that uses Hamcrest. `MockMvcTester` that wraps `MockMvc` and uses
  > AssertJ. `RestTestClient` where `MockMvc` is plugged in as the server to handle
  > requests with. `WebTestClient` where `MockMvc` is plugged in as the server to
  > handle requests with."
  > "You can use the `webEnvironment` attribute of `@SpringBootTest` to further
  > refine how your tests run: `MOCK` (Default): Loads a web `ApplicationContext` and
  > provides a mock web environment. Embedded servers are not started when using
  > this annotation. If a web environment is not available on your classpath, this
  > mode transparently falls back to creating a regular non-web `ApplicationContext`.
  > It can be used in conjunction with `@AutoConfigureMockMvc`,
  > `@AutoConfigureRestTestClient`, or `@AutoConfigureWebTestClient` for mock-based
  > testing of your web application. `RANDOM_PORT`: Loads a
  > `WebServerApplicationContext` and provides a real web environment. Embedded
  > servers are started and listen on a random port. `DEFINED_PORT`: Loads a
  > `WebServerApplicationContext` and provides a real web environment. Embedded
  > servers are started and listen on a defined port (from your `application.properties`)
  > or on the default port of `8080`. `NONE`: Loads an `ApplicationContext` by using
  > `SpringApplication` but does not provide any web environment (mock or otherwise)."
  > "If your test is `@Transactional`, it rolls back the transaction at the end of
  > each test method by default. However, as using this arrangement with either
  > `RANDOM_PORT` or `DEFINED_PORT` implicitly provides a real servlet environment,
  > the HTTP client and server run in separate threads and, thus, in separate
  > transactions. Any transaction initiated on the server does not roll back in this
  > case."
  > "If you need to start a full running server, we recommend that you use random
  > ports. If you use `@SpringBootTest(webEnvironment=WebEnvironment.RANDOM_PORT)`,
  > an available port is picked at random each time your test runs. The
  > `@LocalServerPort` annotation can be used to inject the actual port used into
  > your test. Tests that need to make REST calls to the started server can autowire
  > a `RestTestClient` by annotating the test class with
  > `@AutoConfigureRestTestClient`. The configured client resolves relative links to
  > the running server and comes with a dedicated API for verifying responses..."
  > "Spring Framework includes a `@MockitoBean` annotation that can be used to define
  > a Mockito mock for a bean inside your `ApplicationContext`. Additionally,
  > `@MockitoSpyBean` can be used to define a Mockito spy. Learn more about these
  > features in the Spring Framework documentation."
  > "Spring Boot's auto-configuration system works well for applications but can
  > sometimes be a little too much for tests. It often helps to load only the parts
  > of the configuration that are required to test a 'slice' of your application."
  > "When combined with `spring-boot-test-autoconfigure`, Spring Boot's test modules
  > include a number of annotations that can be used to automatically configure such
  > 'slices'. Each of them works in a similar way, providing a `@…Test` annotation
  > that loads the `ApplicationContext` and one or more `@AutoConfigure…` annotations
  > that can be used to customize auto-configuration settings. Each slice restricts
  > component scan to appropriate components and loads a very restricted set of
  > auto-configuration classes."
  > "Including multiple 'slices' by using several `@…Test` annotations in one test is
  > not supported. If you need multiple 'slices', pick one of the `@…Test` annotations
  > and include the `@AutoConfigure…` annotations of the other 'slices' by hand. It is
  > also possible to use the `@AutoConfigure…` annotations with the standard
  > `@SpringBootTest` annotation."
  > "Additional auto-configurations can be added on a test-by-test basis by creating a
  > custom `@AutoConfigure…` annotation or by adding `@ImportAutoConfiguration` to the
  > test... Make sure to not use the regular `@Import` annotation to import
  > auto-configurations as they are handled in a specific way by Spring Boot."
  > "Alternatively, additional auto-configurations can be added for any use of a
  > slice annotation by registering them in a file stored in `META-INF/spring` as
  > shown in the following example: `META-INF/spring/org.springframework.boot.jdbc.test.autoconfigure.JdbcTest.imports`
  > `com.example.IntegrationAutoConfiguration`"
  > "To test that object JSON serialization and deserialization is working as
  > expected, you can use the `@JsonTest` annotation from the
  > `spring-boot-test-autoconfigure` module. `@JsonTest` auto-configures the available
  > supported JSON mapper, which can be one of the following libraries: Jackson
  > `JsonMapper`, any `@JacksonComponent` beans and any Jackson `JacksonModule`;
  > Jackson 2 (deprecated) `ObjectMapper`, any `@JsonComponent` beans and any Jackson
  > `Module`; Gson; Jsonb. A list of the auto-configurations that are enabled by
  > `@JsonTest` can be found in the appendix. If you need to configure elements of
  > the auto-configuration, you can use the `@AutoConfigureJsonTesters` annotation.
  > Spring Boot includes AssertJ-based helpers that work with the JSONAssert and
  > JsonPath libraries to check that JSON appears as expected. The `JacksonTester`,
  > `GsonTester`, `JsonbTester`, and `BasicJsonTester` classes can be used for
  > Jackson, Gson, Jsonb, and Strings respectively. Any helper fields on the test
  > class can be `@Autowired` when using `@JsonTest`."
  > Snippet imports for the JSON example:
  > `import org.springframework.boot.test.autoconfigure.json.JsonTest;`
  > `import org.springframework.boot.test.json.JacksonTester;`
  > "To test whether Spring MVC controllers are working as expected, use the
  > `@WebMvcTest` annotation from the `spring-boot-webmvc-test` module. `@WebMvcTest`
  > auto-configures the Spring MVC infrastructure and limits scanned beans to
  > `@Controller`, `@ControllerAdvice`, `@JacksonComponent`, `@JsonComponent`
  > (deprecated), `Converter`, `GenericConverter`, `Filter`, `HandlerInterceptor`,
  > `WebMvcConfigurer`, `WebMvcRegistrations`, and `HandlerMethodArgumentResolver`.
  > Regular `@Component` and `@ConfigurationProperties` beans are not scanned when
  > the `@WebMvcTest` annotation is used. `@EnableConfigurationProperties` can be
  > used to include `@ConfigurationProperties` beans."
  > "Often, `@WebMvcTest` is limited to a single controller and is used in
  > combination with `@MockitoBean` to provide mock implementations for required
  > collaborators. `@WebMvcTest` also auto-configures `MockMvc`. Mock MVC offers a
  > powerful way to quickly test MVC controllers without needing to start a full
  > HTTP server. If AssertJ is available, the AssertJ support provided by
  > `MockMvcTester` is auto-configured as well."
  > Snippet imports for the MVC example:
  > `import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;`
  > `import org.springframework.test.context.bean.override.mockito.MockitoBean;`
  > `import org.springframework.test.web.servlet.assertj.MockMvcTester;`
  > "You can use the `@DataJpaTest` annotation from the
  > `spring-boot-data-jpa-test` module to test Data JPA applications. By default, it
  > scans for `@Entity` classes and configures Spring Data JPA repositories. If an
  > embedded database is available on the classpath, it configures one as well. SQL
  > queries are logged by default by setting the `spring.jpa.show-sql` property to
  > `true`. This can be disabled using the `showSql` attribute of the annotation.
  > Regular `@Component` and `@ConfigurationProperties` beans are not scanned when
  > the `@DataJpaTest` annotation is used. `@EnableConfigurationProperties` can be
  > used to include `@ConfigurationProperties` beans. A list of the auto-configuration
  > settings that are enabled by `@DataJpaTest` can be found in the appendix."
  > "By default, data JPA tests are transactional and roll back at the end of each
  > test. See the relevant section in the Spring Framework Reference Documentation
  > for more details. If that is not what you want, you can disable transaction
  > management for a test or for the whole class as follows:"
  > `@DataJpaTest`
  > `@Transactional(propagation = Propagation.NOT_SUPPORTED)`
  > "Data JPA tests may also inject a `TestEntityManager` bean, which provides an
  > alternative to the standard JPA `EntityManager` that is specifically designed for
  > tests. `TestEntityManager` can also be auto-configured to any of your Spring-based
  > test class by adding `@AutoConfigureTestEntityManager`. When doing so, make sure
  > that your test is running in a transaction, for instance by adding `@Transactional`
  > on your test class or method. A `JdbcTemplate` is also available if you need that."
  > Snippet imports for the Data JPA example:
  > `import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;`
  > `import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;`
  > "In-memory embedded databases generally work well for tests, since they are fast
  > and do not require any installation. If, however, you prefer to run tests against
  > a real database you can use the `@AutoConfigureTestDatabase` annotation, as shown
  > in the following example:"
  > `@DataJpaTest`
  > `@AutoConfigureTestDatabase(replace = Replace.NONE)`
  > Snippet import: `import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;`
  > "You can use the `@RestClientTest` annotation from the
  > `spring-boot-restclient-test` module to test REST clients. By default, it
  > auto-configures Jackson, GSON, and Jsonb support, configures a
  > `RestClient.Builder`, and adds support for `MockRestServiceServer`. Regular
  > `@Component` and `@ConfigurationProperties` beans are not scanned when the
  > `@RestClientTest` annotation is used. `@EnableConfigurationProperties` can be
  > used to include `@ConfigurationProperties` beans."
  > "The specific beans that you want to test should be specified by using the value
  > or `components` attribute of `@RestClientTest`. When using a `RestClient.Builder`
  > in the beans under test, the full URI must be used in the `MockRestServiceServer`
  > expectations as shown in the following example:"
  > Snippet imports for the REST client example:
  > `import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;`
  > `import org.springframework.test.web.client.MockRestServiceServer;`
  > "If you structure your code in a sensible way, your `@SpringBootApplication` class
  > is used by default as the configuration of your tests. It then becomes important
  > not to litter the application's main class with configuration settings that are
  > specific to a particular area of its functionality."
  > "A recommended approach is to move that area-specific configuration to a
  > separate `@Configuration` class at the same level as your application..."

### spring-boot-4-2-testcontainers: Testcontainers (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/reference/testing/testcontainers.html
- Accessed: 2026-12-23
- Locator: Using Spring Beans; Using the JUnit Extension; Lifecycle of Managed
  Containers; Importing Container Configuration Interfaces; Service Connections;
  Dynamic Properties
- Verbatim excerpts:
  > "The Testcontainers library provides a way to manage services running inside
  > Docker containers. It integrates with JUnit, allowing you to write a test class
  > that can start up a container before any of the tests run. Testcontainers is
  > especially useful for writing integration tests that talk to a real backend
  > service such as MySQL, MongoDB, Cassandra and others."
  > "The containers provided by Testcontainers can be managed by Spring Boot as
  > beans. To declare a container as a bean, add a `@Bean` method to your test
  > configuration..."
  > "Testcontainers provides a JUnit extension which can be used to manage containers
  > in your tests. The extension is activated by applying the `@Testcontainers`
  > annotation from Testcontainers to your test class. You can then use the
  > `@Container` annotation on static container fields."
  > "If you have used the annotations and extensions provided by Testcontainers,
  > then the lifecycle of container instances is managed entirely by Testcontainers.
  > Please refer to the official Testcontainers documentation for the information.
  > When the containers are managed by Spring as beans, then their lifecycle is
  > managed by Spring: Container beans are created and started before all other
  > beans. Container beans are stopped after the destruction of all other beans. This
  > process ensures that any beans, which rely on functionality provided by the
  > containers, can use those functionalities. It also ensures that they are cleaned
  > up whilst the container is still available."
  > "When your application beans rely on functionality of containers, prefer
  > configuring the containers as Spring beans to ensure the correct lifecycle
  > behavior. Having containers managed by Testcontainers instead of as Spring beans
  > provides no guarantee of the order in which beans and containers will shutdown.
  > It can happen that containers are shutdown before the beans relying on container
  > functionality are cleaned up. This can lead to exceptions being thrown by client
  > beans, for example, due to loss of connection."
  > "When the application context should remain usable for as long as it is cached,
  > prefer managing containers as Spring beans or importing container declarations
  > with `@ImportTestcontainers`..."
  > "When the application context should remain usable for as long as it is cached...
  > Spring's TestContext Framework may cache the `ApplicationContext` beyond that
  > point and reuse it for another test class or method with the same configuration.
  > If the cached application context contains beans that depend on a container that
  > has already been stopped, later tests or bean destruction callbacks may fail."
  > "A service connection is a connection to any remote service. Spring Boot's
  > auto-configuration can consume the details of a service connection and use them
  > to establish a connection to a remote service. When doing so, the connection
  > details take precedence over any connection-related configuration properties."
  > "When using Testcontainers, connection details can be automatically created for
  > a service running in a container by annotating the container field in the test
  > class."
  > `@Testcontainers`
  > `@SpringBootTest`
  > `class MyIntegrationTests {`
  > `    @Container`
  > `    @ServiceConnection`
  > `    static Neo4jContainer neo4j = new Neo4jContainer("neo4j:5");`
  > `}`
  > "Thanks to `@ServiceConnection`, the above configuration allows Neo4j-related
  > beans in the application to communicate with Neo4j running inside the
  > Testcontainers-managed Docker container. This is done by automatically defining
  > a `Neo4jConnectionDetails` bean which is then used by the Neo4j
  > auto-configuration, overriding any connection-related configuration properties.
  > You'll need to add the `spring-boot-testcontainers` module as a test dependency
  > in order to use service connections with Testcontainers. Service connection
  > annotations are processed by `ContainerConnectionDetailsFactory` classes
  > registered with `spring.factories`. A `ContainerConnectionDetailsFactory` can
  > create a `ConnectionDetails` bean based on a specific `Container` subclass, or
  > the Docker image name. The following service connection factories are provided in
  > the `spring-boot-testcontainers` jar:"
  > Table row: "`JdbcConnectionDetails` Containers of type `JdbcDatabaseContainer`"
  > "A slightly more verbose but also more flexible alternative to service
  > connections is `@DynamicPropertySource`. A static `@DynamicPropertySource`
  > method allows adding dynamic property values to the Spring `Environment`."
  > `@DynamicPropertySource`
  > `static void neo4jProperties(DynamicPropertyRegistry registry) {`
  > `    registry.add("spring.neo4j.uri", neo4j::getBoltUrl);`
  > `}`

### spring-boot-4-2-test-auto-configuration-slices: Test Slices appendix (Spring Boot 4.2 reference)
- URL: https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html
- Accessed: 2026-12-23
- Locator: Test Slices table (`@DataJpaTest`, `@JdbcTest`, `@JsonTest`, `@RestClientTest`, `@WebMvcTest`, `@WebFluxTest`)
- Verbatim excerpts:
  > "The following table lists the various `@…Test` annotations that can be used to
  > test slices of your application and the auto-configuration that they import by
  > default:"
  > `spring-boot-data-jpa-test | @DataJpaTest | org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration ...`
  > Note: the appendix lists imported auto-configurations per slice; the exact table
  > is long. The chapter names only the slices and visible auto-configurations; it
  > does not enumerate the full import list.

### spring-boot-4-2-1-webmvctest-javadoc / spring-boot-4-2-1-datajpatest-javadoc / spring-boot-4-2-1-json-test-javadoc / spring-boot-4-2-1-restclienttest-javadoc: API package confirmations
- URLs:
  - https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html
  - https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/data/jpa/test/autoconfigure/DataJpaTest.html
  - https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/test/autoconfigure/json/JsonTest.html
  - https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/restclient/test/autoconfigure/RestClientTest.html
- Accessed: 2026-12-23
- Locator: annotation interface pages and their packages
- Evidence:
  > HTTP 200 for all four 4.2.1 Javadoc URLs.
  > Package/FQCN verified by URL and by the 4.2 reference snippets above:
  > `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`,
  > `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`,
  > `org.springframework.boot.test.autoconfigure.json.JsonTest`,
  > `org.springframework.boot.restclient.test.autoconfigure.RestClientTest`.
  - Notable Boot 4 exception: `@JsonTest` remains in the older
    `org.springframework.boot.test.autoconfigure.json` package and
    `spring-boot-test-autoconfigure` module, while `@WebMvcTest`, `@DataJpaTest`,
    and `@RestClientTest` live in technology-specific `-test` modules/packages.

### spring-boot-4-2-1-serviceconnection-javadoc: ServiceConnection (Spring Boot 4.2.1 API)
- URL: https://docs.spring.io/spring-boot/4.2.1/api/java/org/springframework/boot/testcontainers/service/connection/ServiceConnection.html
- Accessed: 2026-12-23
- Locator: Annotation Interface ServiceConnection; target; value/name; type
- Verbatim excerpts:
  > "`@Retention(RUNTIME)` `@Target({FIELD, METHOD, ANNOTATION_TYPE})` public
  > @interface ServiceConnection"
  > "Indicates that a field or method is a `ContainerConnectionSource` which
  > provides a service that can be connected to. If the underlying connection
  > supports SSL, the `@PemKeyStore`, `@PemTrustStore`, `@JksKeyStore`,
  > `@JksTrustStore`, `@Ssl` annotations may be used to provide additional
  > configuration."
  > "`value`: The name of the service being connected to. Container names are used to
  > determine the connection details that should be created when a
  > technology-specific `Container` subclass is not available. If not specified, and
  > if the `Container` instance is available, the repository part of the docker image
  > name will be used. Note that `Container` instances are not available early enough
  > when the container is defined as a `@Bean` method. All `@ServiceConnection`
  > `@Bean` methods that need to match on the connection name must declare this
  > attribute."
  - Practical lab consequence: `PostgreSQLContainer` is a technology-specific
    `JdbcDatabaseContainer` subclass, so a `@Bean @ServiceConnection
    PostgreSQLContainer` method works without a name; if matching relies on a
    container name, a `@Bean` method must declare `value`/`name`.

### spring-framework-7-1-test-context-caching: Context Caching (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/ctx-management/caching.html
- Accessed: 2026-12-23
- Locator: Context Caching; cache key; test suites and forked processes
- Verbatim excerpts:
  > "Once the TestContext framework loads an `ApplicationContext` (or
  > `WebApplicationContext`) for a test, that context is cached and reused for all
  > subsequent tests that declare the same unique context configuration within the
  > same test suite. To understand how caching works, it is important to understand
  > what is meant by 'unique' and 'test suite.' An `ApplicationContext` can be
  > uniquely identified by the combination of configuration parameters that is used
  > to load it. Consequently, the unique combination of configuration parameters is
  > used to generate a key under which the context is cached."
  > "The TestContext framework uses the following configuration parameters to build
  > the context cache key: locations (from `@ContextConfiguration`); classes (from
  > `@ContextConfiguration`); `contextInitializerClasses` (from
  > `@ContextConfiguration`); contextCustomizers (from `ContextCustomizerFactory`) –
  > this includes `@DynamicPropertySource` methods, bean overrides (such as
  > `@TestBean`, `@MockitoBean`, `@MockitoSpyBean` etc.), as well as various features
  > from Spring Boot's testing support; `contextLoader` (from `@ContextConfiguration`);
  > parent (from `@ContextHierarchy`); activeProfiles (from `@ActiveProfiles`);
  > propertySourceDescriptors (from `@TestPropertySource`); propertySourceProperties
  > (from `@TestPropertySource`); resourceBasePath (from `@WebAppConfiguration`)."
  > "Test suites and forked processes: The Spring TestContext framework stores
  > application contexts in a static cache. This means that the context is literally
  > stored in a static variable. In other words, if tests run in separate processes,
  > the static cache is cleared between each test execution, which effectively
  > disables the caching mechanism. To benefit from the caching mechanism, all tests
  > must run within the same process or test suite."
  > "The size of the context cache is bounded with a ..." (the page continues with
  > the cache-size limit and eviction details; not needed for the chapter's main
  > claims).

### spring-framework-7-1-test-dirtiescontext: @DirtiesContext (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/testing/annotations/integration-spring/annotation-dirtiescontext.html
- Accessed: 2026-12-23
- Locator: @DirtiesContext; class/method modes; cache eviction and context rebuild
- Verbatim excerpts:
  > "`@DirtiesContext` indicates that the underlying Spring `ApplicationContext` has
  > been dirtied during the execution of a test (that is, the test modified or
  > corrupted it in some manner — for example, by changing the state of a singleton
  > bean) and should be closed. When an application context is marked as dirty, it is
  > removed from the testing framework's cache and closed. As a consequence, the
  > underlying Spring container is rebuilt for any subsequent test that requires a
  > context with the same configuration metadata."
  > "You can use `@DirtiesContext` as both a class-level and a method-level
  > annotation within the same test class or test class hierarchy. In such scenarios,
  > the `ApplicationContext` is marked as dirty before or after any such annotated
  > method as well as before or after the current test class, depending on the
  > configured `methodMode` and `classMode`."
  > "After the current test class, when declared on a class with class mode set to
  > `AFTER_CLASS` (i.e., the default class mode)."

### spring-framework-7-1-test-bean-overriding: Bean Overriding in Tests (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html
- Accessed: 2026-12-23
- Locator: Bean Overriding in Tests; @TestBean / @MockitoBean / @MockitoSpyBean; strategies; AOP proxies
- Verbatim excerpts:
  > "Bean overriding in tests refers to the ability to override specific beans in
  > the `ApplicationContext` for a test class, by annotating the test class, one or
  > more non-static fields in the test class, or one or more parameters in the
  > constructor for the test class. This feature is intended as a less risky
  > alternative to the practice of registering a bean via `@Bean` with the
  > `DefaultListableBeanFactory` `setAllowBeanDefinitionOverriding` flag set to
  > `true`."
  > "The Spring TestContext framework provides two sets of annotations for bean
  > overriding. `@TestBean` [and] `@MockitoBean` and `@MockitoSpyBean`. The former
  > relies purely on Spring, while the latter set relies on the Mockito third-party
  > library."
  > "The three annotations mentioned above build upon the `@BeanOverride`
  > meta-annotation and associated infrastructure..."
  > "The `spring-test` module registers implementations of the latter two
  > (`BeanOverrideContextCustomizerFactory` and
  > `BeanOverrideTestExecutionListener`) in its `META-INF/spring.factories`
  > properties file."
  > "The bean overriding infrastructure searches for annotations on test classes,
  > non-static fields in test classes, and parameters in test class constructors
  > that are meta-annotated with `@BeanOverride`, and instantiates the corresponding
  > `BeanOverrideProcessor` which is responsible for creating an appropriate
  > `BeanOverrideHandler`. The internal `BeanOverrideBeanFactoryPostProcessor` then
  > uses bean override handlers to alter the test's `ApplicationContext` by creating,
  > replacing, or wrapping beans as defined by the corresponding
  > `BeanOverrideStrategy`: `REPLACE` Replaces the bean. Throws an exception if a
  > corresponding bean does not exist. `REPLACE_OR_CREATE` Replaces the bean if it
  > exists. Creates a new bean if a corresponding bean does not exist. `WRAP`
  > Retrieves the original bean and wraps it."
  > "When replacing a non-singleton bean, the non-singleton bean will be replaced
  > with a singleton bean corresponding to bean override instance created by the
  > applicable `BeanOverrideHandler`, and the corresponding bean definition will be
  > converted to a singleton. Consequently, if a handler overrides a prototype or
  > scoped bean, the overridden bean will be treated as a singleton."
  > "For a `WRAP`-based override such as `@MockitoSpyBean`, the 'wrapping' performed
  > by the AOP proxy is unrelated to the manner in which the resulting Mockito spy
  > itself 'wraps' the original bean instance it was created from."

### spring-framework-7-1-test-transactions: Transaction Management (Spring Framework 7.1 reference)
- URL: https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/tx.html
- Accessed: 2026-12-23
- Locator: Test-managed Transactions; Enabling and Disabling Transactions
- Verbatim excerpts:
  > "Test-managed transactions are transactions that are managed declaratively by
  > using the `TransactionalTestExecutionListener` or programmatically by using
  > `TestTransaction`..."
  > "Annotating a test method with `@Transactional` causes the test to be run within
  > a transaction that is, by default, automatically rolled back after completion of
  > the test. If a test class is annotated with `@Transactional`, each test method
  > within that class hierarchy runs within a transaction. Test methods that are not
  > annotated with `@Transactional` (at the class or method level) are not run
  > within a transaction. Note that `@Transactional` is not supported on test
  > lifecycle methods — for example, methods annotated with JUnit Jupiter's
  > `@BeforeAll`, `@BeforeEach`, etc."
  > "Furthermore, tests that are annotated with `@Transactional` but have the
  > propagation attribute set to `NOT_SUPPORTED` or `NEVER` are not run within a
  > transaction."
  > "Spring's testing support binds transaction state to the current thread (via a
  > `java.lang.ThreadLocal` variable) before the current test method is invoked. If
  > a testing framework invokes the current test method in a new thread in order to
  > support a preemptive timeout, any actions performed within the current test
  > method will not be invoked within the test-managed transaction."
  - Lab note: `BookRepositoryTest` relies on the `@DataJpaTest` default rollback and
    verifies it with ordered tests; the lab does not use preemptive timeouts.

### boot-4-0-migration-guide: Spring Boot 4.0 Migration Guide
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide
- Accessed: 2026-12-23
- Locator: Test Code; Starters; Upgrading Core Features; MockMvc and @SpringBootTest; Using WebClient or TestRestTemplate and @SpringBootTest; @MockBean and @SpyBean Removal; @PropertyMapping Annotation
- Verbatim excerpts:
  > "Test Code: The modularity also applies to the test infrastructure. A similar
  > convention is applied: All Spring Boot test modules are named
  > `spring-boot-<technology>-test`. The root package of each such module is
  > `org.springframework.boot.<technology>.test`. All test 'starter' POMs are named
  > `spring-boot-starter-<technology>-test`."
  > "Tip: Given that all test 'starter' POMs bring `spring-boot-starter-test`
  > transitively, you don't need to define this starter anymore. Rather, you should
  > list the starters of the technologies that are under test for the module."
  > "Jakarta Validation | `spring-boot-starter-validation` |
  > `spring-boot-starter-validation-test`"
  > "Jackson | `spring-boot-starter-jackson` | `spring-boot-starter-jackson-test`"
  > "Spring Data JPA (using Hibernate) | `spring-boot-starter-data-jpa` |
  > `spring-boot-starter-data-jpa-test`"
  > "Spring Web MVC | `spring-boot-starter-webmvc` |
  > `spring-boot-starter-webmvc-test`"
  > "Spring's Imperative RestClient and RestTemplate |
  > `spring-boot-starter-restclient` | `spring-boot-starter-restclient-test`"
  > "Using MockMVC and `@SpringBootTest`: Using the `@SpringBootTest` annotation will
  > no longer provide any MockMVC support. If you want to use MockMVC in your tests
  > you should now add an `@AutoConfigureMockMvc` annotation to the test class. In
  > addition, HtmlUnit specific settings have now moved under an `htmlUnit` attribute."
  > "Using WebClient or TestRestTemplate and `@SpringBootTest`: Using the
  > `@SpringBootTest` annotation will no longer provide any WebClient or
  > TestRestTemplate beans. If you want to use a TestRestTemplate you should add an
  > `@AutoConfigureTestRestTemplate` annotation to the test class. Dependencies on
  > `org.springframework.boot:spring-boot-resttestclient` and
  > `org.springframework.boot:spring-boot-restclient` are also required. In addition,
  > you might want to consider replacing any use of TestRestTemplate with the new
  > `RestTestClient` class. To configure this, add an `@AutoConfigureRestTestClient`
  > annotation to the test class."
  > "`@PropertyMapping` Annotation: The `@PropertyMapping` annotation has been
  > relocated from the `org.springframework.boot.test.autoconfigure.properties`
  > package to `org.springframework.boot.test.context`."
  > "`@MockBean` and `@SpyBean` Removal: Spring Boot's `@MockBean` and `@SpyBean`
  > support has been removed in this release, in favor of `@MockitoBean` and
  > `@MockitoSpyBean` support."
  > "There is a key difference between `@MockBean` / `@SpyBean` and `@MockitoBean` /
  > `@MockitoSpyBean`. The new annotations are allowed to be used as fields in test
  > classes, but not in `@Configuration` classes."
  > "Package Organization: The modularization also has an impact on the package
  > structure of the project. Each module now starts with a dedicated
  > `org.springframework.boot.<module>`."
  > "Adding `spring-boot-starter-classic` (and `spring-boot-starter-test-classic`
  > for tests) gets you back to a classpath where all the infrastructure is
  > available."

### spring-boot-4-2-release-notes: Spring Boot 4.2 Release Notes
- URL: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.2-Release-Notes
- Accessed: 2026-12-23
- Locator: RestTemplate deprecation / RestTestClient; Miscellaneous managed versions (JUnit Jupiter 6.1.3, Jackson 3.1.9)
- Verbatim excerpts:
  > "For tests, `TestRestTemplate` is deprecated as well. There are several options
  > for replacements, but `RestTestClient` is an obvious choice. You can annotate
  > your test class with `@AutoConfigureRestTestClient` and get a `RestTestClient`
  > injected that uses a mock transport or issues requests against a live server,
  > depending on the type of test. The API is very similar to `RestClient` and has
  > built-in assertions."
  > Managed versions table includes: "JUnit Jupiter 6.1.3" and "Jackson 3.1.9".

### junit-6-upgrading-guide: Upgrading to JUnit 6.0
- URL: https://github.com/junit-team/junit-framework/wiki/Upgrading-to-JUnit-6.0
- Accessed: 2026-12-23
- Locator: Overview; New Baselines; New Versioning Scheme; Removed Modules; Null Safety; Deprecated APIs
- Verbatim excerpts:
  > "This page provides guidance on upgrading from JUnit 5.x to 6.0"
  > "Migrating from JUnit 5.x.y to 6.0.0 should be much easier than migrating from
  > 4.x to 5.x. Only APIs that have been deprecated for over two years have been
  > removed. All other APIs continue to be supported, making version 6.0.0 a drop-in
  > replacement in most cases."
  > "New Baselines: JUnit 6.0.0 increases the following baselines: Java 17 (was 8) ..."
  > "New Versioning Scheme: To simplify dependency management, all modules of JUnit
  > Platform, Jupiter, and Vintage now use the same version number: `6.0.0`."
  > "Removed Modules: `junit-platform-jfr` (now included in `junit-platform-launcher`
  > ...), `junit-platform-runner` (without replacement), `junit-platform-suite-commons`
  > (now integrated into `junit-platform-suite`)."
  > "Null Safety: Starting with version 6.0.0, JUnit has adopted JSpecify. Its
  > annotations are used to mark which of the types used in the API are nullable."
  > "Due to the baseline change from Java 8 to 17, some usages of Jupiter's
  > JRE-related conditional execution annotations (`@EnabledOnJre`, `@DisabledOnJre`,
  > `@EnabledForJreRange`, or `@DisabledForJreRange`) are redundant or even invalid
  > after upgrading to 6.0."

### junit-6-1-3-release-notes: JUnit 6.1.3 Release Notes
- URL: https://docs.junit.org/6.1.3/release-notes.html
- Accessed: 2026-12-23
- Locator: 6.1.3; 6.1.0 highlights
- Verbatim excerpts:
  > "6.1.3 Date of Release: August 7, 2026. Scope: Bug fixes and enhancements since
  > 6.1.0 ... JUnit Platform: Provide reachability metadata for
  > `junit-platform-engine` to restore compatibility with GraalVM 25. JUnit Jupiter:
  > No changes. JUnit Vintage: No changes."
  > "6.1.0 Date of Release: May 19, 2026. Scope: New `@DefaultLocale` and
  > `@DefaultTimeZone` built-in extensions; New built-in extension for
  > clearing/setting/restoring system properties; Configurable deletion strategy for
  > `@TempDir` that allows ignoring failures; New `org.junit.start` module for ..."
  - Version mapping: `sources/registry/versions.yaml` pins JUnit Jupiter 6.1.3; Boot
    4.2.1 BOM sets `junit-jupiter.version=6.1.3`.

### testcontainers-2-0-0-release-notes: Testcontainers 2.0.0 Release Notes
- URL: https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.0
- Accessed: 2026-12-23
- Locator: Main changes
- Verbatim excerpts:
  > "Testcontainers 2.0.0 Main changes: Removed JUnit 4 support; Updated transitive
  > dependencies; All modules are now prefixed with `testcontainers-`. For example,
  > `org.testcontainers:mysql` is now `org.testcontainers:testcontainers-mysql`;
  > Container classes relocated to `org.testcontainers.<module-name>` package. For
  > example, new `MySQLContainer` class is under `org.testcontainers.mysql`."
  - Verified in the resolved 2.0.5 jar: PostgreSQL container class is
    `org.testcontainers.postgresql.PostgreSQLContainer` (legacy
    `org.testcontainers.containers.PostgreSQLContainer` is also present in the jar
    while providers migrate). In 2.0.5 the class is not generic; the lab declares
    `static PostgreSQLContainer postgres` / `@Bean PostgreSQLContainer postgres()`.
  - Version mapping: Boot 4.2.1 BOM sets `testcontainers.version=2.0.5`.

### testcontainers-java-junit-5-docs: Jupiter / JUnit 5 (Testcontainers for Java)
- URL: https://java.testcontainers.org/test_framework_integration/junit_5/
- Accessed: 2026-12-23
- Locator: Extension; lifecycle modes; sequential execution caveat
- Verbatim excerpts:
  > "This module provides an API that is based on the JUnit Jupiter extension
  > model. The extension supports two modes: containers that are restarted for every
  > test method; containers that are shared between all methods of a test class."
  > "Jupiter integration is provided by means of the `@Testcontainers` annotation.
  > The extension finds all fields that are annotated with `@Container` and calls
  > their container lifecycle methods (methods on the `Startable` interface).
  > Containers declared as static fields will be shared between test methods. They
  > will be started only once before any test method is executed and stopped after
  > the last test method has executed. Containers declared as instance fields will
  > be started and stopped for every test method."
  > "Note: This extension has only been tested with sequential test execution. Using
  > it with parallel test execution is unsupported and may have unintended side
  > effects."

### testcontainers-java-postgres-module-docs: Postgres Module (Testcontainers for Java)
- URL: https://java.testcontainers.org/modules/databases/postgres/
- Accessed: 2026-12-23
- Locator: Usage example; Adding this module to your project dependencies
- Verbatim excerpts:
  > "PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:9.6.12")"
  > "Add the following dependency to your pom.xml / build.gradle file:
  > `testImplementation "org.testcontainers:testcontainers-postgresql:2.0.5"`"
  > "Adding this Testcontainers library JAR will not automatically add a database
  > driver JAR to your project. You should ensure that your project also has a
  > suitable database driver as a dependency."
  - The lab uses image tag `postgres:19-alpine` (PostgreSQL 19, matching
    `sources/registry/versions.yaml`) and adds the PostgreSQL JDBC driver as a main
    `runtimeOnly` dependency so the container module does not need to supply it.

### testcontainers-java-startup-and-waits: Waiting for containers to start or be ready
- URL: https://java.testcontainers.org/features/startup_and_waits
- Accessed: 2026-12-23
- Locator: Wait strategies vs startup strategies; Wait Strategies; HTTP wait strategy
- Verbatim excerpts:
  > "Wait strategy: is the container in a state that is useful for testing. This is
  > generally approximated as 'can we talk to this container over the network'.
  > However, there are quite a few variations and nuances. Startup strategy: did a
  > container reach the desired running state. Almost always this just means 'wait
  > until the container is running'..."
  > "Ordinarily Testcontainers will wait for up to 60 seconds for the container's
  > first mapped network port to start listening. This simple measure provides a
  > basic check whether a container is ready for use. ... If the default 60s timeout
  > is not sufficient, it can be altered with the `withStartupTimeout()` method. If
  > waiting for a listening TCP port is not sufficient to establish whether the
  > container is ready, you can use the `waitingFor()` method with other
  > `WaitStrategy` implementations as shown below."
  > Example: `.waitingFor(Wait.forHttp("/"))`; HTTP wait supports status codes,
  > predicates, TLS; Docker healthcheck wait strategies are also documented.

### testcontainers-java-reuse: Reusable Containers (Experimental)
- URL: https://java.testcontainers.org/features/reuse/
- Accessed: 2026-12-23
- Locator: Reusable Containers (Experimental); How to use it
- Verbatim excerpts:
  > "The Reusable feature keeps the containers running and next executions with the
  > same container configuration will reuse it. To use it, start the container
  > manually by calling `start()` method, do not call `stop()` method directly or
  > indirectly via `try-with-resources` or `JUnit integration`, and enable it
  > manually through an opt-in mechanism per environment. To reuse a container, the
  > container configuration must be the same."
  > "Note: Reusable containers are not suited for CI usage and as an experimental
  > feature not all Testcontainers features are fully working (e.g., resource
  > cleanup or networking)."
  > "Enable Reusable Containers through environment variable
  > `TESTCONTAINERS_REUSE_ENABLE=true` [or] through user property file
  > `~/.testcontainers.properties`, by adding `testcontainers.reuse.enable=true` —
  > not through classpath properties file ... Define a container and subscribe to
  > reuse the container using `withReuse(true)` ... Start the container manually by
  > using `container.start()`"

### testcontainers-java-docker-environment: General Container runtime requirements
- URL: https://java.testcontainers.org/supported_docker_environment/
- Accessed: 2026-12-23
- Locator: Podman; Docker environment discovery; Ryuk cleanup
- Verbatim excerpts:
  > "If you're running Podman in rootless mode, ensure to include the following
  > line to disable Ryuk: `export TESTCONTAINERS_RYUK_DISABLED=true`"
  > "Docker environment discovery: Testcontainers will try to connect to a Docker
  > daemon using the following strategies in order: Environment variables:
  > `DOCKER_HOST`, `DOCKER_TLS_VERIFY`, `DOCKER_CERT_PATH` ..."
  - Observe that the page documents `TESTCONTAINERS_RYUK_DISABLED=true` for
    rootless Podman; the lab logs show the Ryuk container image used is
    `testcontainers/ryuk:0.14.0`.

### testcontainers-java-configuration: Custom configuration
- URL: https://java.testcontainers.org/features/configuration
- Accessed: 2026-12-23
- Locator: Customizing Ryuk resource reaper; Disabling Ryuk
- Verbatim excerpts:
  > "The resource reaper is responsible for container removal and automatic cleanup
  > of dead containers at JVM shutdown"
  > "Disabling Ryuk: Ryuk must be started as a privileged container. If your
  > environment already implements automatic cleanup of containers after the
  > execution, but does not allow starting privileged containers, you can turn off
  > the Ryuk container by setting `TESTCONTAINERS_RYUK_DISABLED` environment
  > variable to true. Tip: Note that Testcontainers will continue doing the cleanup
  > at JVM's shutdown, unless you kill -9 your JVM process."

## Books (tier 2)

### 1e6da264347e — Pro Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 10 "Advanced Testing with Spring Boot", PDF pp. 282-295.
- Excerpts/paraphrases:
  > p. 282: Granular test starters example includes `spring-boot-starter-webflux-test`,
  > `spring-boot-starter-data-r2dbc-test`, and `spring-boot-testcontainers`;
  > "By splitting the starters, Spring Boot avoids loading the entire WebMvc
  > infrastructure if you are only testing a Data R2DBC repository."
  > p. 283: "Test slices allow you to test a specific 'slice' of the application by
  > auto-configuring only the necessary components. Behind the scenes, this is
  > powered by `@TypeExcludeFilter`, which prevents the regular component scanning
  > from loading your entire application logic."
  > p. 284: `@WebMvcTest(CustomerController.class)`; "Starter Required: To use this
  > slice, you must include the `spring-boot-starter-webmvc-test` dependency";
  > comment says the slice loads DispatcherServlet, Jackson, ControllerAdvice and
  > does not load `@Service`, `@Repository`, `@Component`.
  > p. 285: `@JsonTest` auto-configures `JacksonTester`; "This slice is included in
  > the core `spring-boot-starter-test`." `@RestClientTest` provides a mock server
  > (`MockRestServiceServer`) to verify client outgoing requests.
  > p. 286: `@DataR2dbcTest` configures R2DBC infrastructure and
  > `R2dbcEntityTemplate`; starter `spring-boot-starter-data-r2dbc-test`.
  > p. 287: `@MockitoBean` is the replacement for `@MockBean`; RestTestClient is
  > shown with `@SpringBootTest(webEnvironment = RANDOM_PORT)` and
  > `@AutoConfigureRestTestClient`.
  > p. 288: RestTestClient described as a non-blocking API inspired by reactive
  > WebClient, safer and more expressive than TestRestTemplate. (Lab note: the
  > Spring Framework 7.1.1 `RestTestClient.BodySpec` has typed `isEqualTo`, `value`,
  > `consumeWith`, and `returnResult`, not a `jsonPath` method on `BodySpec`; the lab
  > asserts a typed `BookResponse` equality instead of copying the book's jsonPath
  > phrasing.)
  > pp. 290-293: `@MockitoBean` replaces `@MockBean` and `@MockitoSpyBean` replaces
  > `@SpyBean`; package shifts to
  > `org.springframework.test.context.bean.override.mockito`; `@MockitoSpyBean`
  > requires the bean to exist and will not create one for you.
  > p. 294: "Spring Boot 4 features deep integration with Testcontainers 2.0";
  > `@ServiceConnection` eliminates manual property mapping for standard
  > containers. p. 295 mentions `SpringApplication.from(...)` for development-time
  > Testcontainers and a Docker Engine v29 networking caution observed by the book's
  > author; treat the Docker version note as an author observation, not an official
  > requirement.
  - Book caveat: the book's `@RestClientTest` starter sentence on p. 285 names
    `spring-boot-starter-webmvc-test`/`webflux-test`; the official Boot 4.2
    migration table and test-modules page identify
    `spring-boot-restclient-test` / `spring-boot-starter-restclient-test`. The
    chapter follows the official Boot 4.2 source.

### cb5f0f7eb327 — Learning Spring Boot 4 (4th ed., 2026)
- Locator: Ch. 5 "Testing with Spring Boot", PDF pp. 187-206.
- Excerpts/paraphrases:
  > p. 187: `@WebMvcTest(controllers = HomeController.class)` with
  > `@Autowired MockMvc mvc` and `@MockitoBean VideoService videoService`; test
  > calls `mvc.perform(get("/"))` and asserts status and HTML content.
  > p. 188: "`@WebMvcTest`: A Spring Boot test annotation that enables Spring MVC's
  > machinery. The `controllers` parameter constrains this test suite to only the
  > `HomeController`." Tip: in Spring Boot 4, `@WebMvcTest` is imported from
  > `org.springframework.boot.webmvc.test.autoconfigure`.
  > p. 196: `@DataJpaTest` "indicates that we want it to perform all of its automated
  > scanning of entity class definitions and Spring Data JPA repositories"; example
  > injects the repository and seeds data in `@BeforeEach`.
  > p. 202: Shows Testcontainers BOM and a PostgreSQL test setup:
  > `@Testcontainers`, `@DataJpaTest`,
  > `@AutoConfigureTestDatabase(replace = Replace.NONE)`,
  > `@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=create-drop"})`,
  > `@Container`, `@ServiceConnection`, and a static `PostgreSQLContainer` with
  > `postgres:17-alpine`, database name, username, and password.
  > p. 203: "`@ServiceConnection`: A Spring Boot 4 annotation that automatically
  > binds a Testcontainers-managed service to the Spring application context";
  > "Because it is static, the container is started once per test class rather than
  > per test method."
  > p. 204-205: Testcontainers can be reused across different test classes; the
  > chapter closes with verifying repository queries against real PostgreSQL.
  - Book caveat: 2026 book uses `postgres:17-alpine` and the older generic
    `PostgreSQLContainer` usage from the Testcontainers 1.x/early-2.x transition.
    For Boot 4.2.1 + Testcontainers 2.0.5, the lab uses `postgres:19-alpine` and
    the non-generic `org.testcontainers.postgresql.PostgreSQLContainer`.

### cd2a7b721de5 — Testing Spring Boot Applications Demystified (2023, Leanpub)
- Locator: "Spring Boot Testing Pitfalls" / "Tips & Tricks" / "Recipes", PDF pp. 53-82 (printed pages 49-78).
- Excerpts/paraphrases:
  > p. 54: Shows meta-annotations of `@WebMvcTest`:
  > `@BootstrapWith(WebMvcTestContextBootstrapper.class)` and
  > `@ExtendWith({SpringExtension.class})`; `@SpringBootTest` uses
  > `@BootstrapWith(SpringBootTestContextBootstrapper.class)` and
  > `@ExtendWith(SpringExtension.class)`. Manual `@ExtendWith(SpringExtension.class)`
  > is unnecessary with Boot test annotations.
  > p. 55: A custom slice can use `@ExtendWith(SpringExtension.class)` +
  > `@ImportAutoConfiguration(...)`; example also shows
  > `@Testcontainers(disabledWithoutDocker = true)`.
  > p. 65: "Following Spring Boot's autoconfiguration principle, we only need to
  > annotate our test with `@WebMvcTest`. This annotation not only ensures to
  > auto-configure MockMvc but also creates a sliced Spring context containing only
  > MVC-related beans. To keep the sliced test context small, we can pass the class
  > name of the controller we want to test."
  > pp. 65-68: MockMvc tests with `@WebMvcTest(UserController.class)`,
  > `@Autowired MockMvc`, and a mocked service (the book uses Boot 3 `@MockBean`;
  > Boot 4.2 uses `@MockitoBean`).
  > p. 78: "Spring Boot provides a test annotation that allows us to start a sliced
  > Spring Context with only relevant JPA components: `@DataJpaTest`. By default,
  > this would start an in-memory database like H2 or Derby. As long as our project
  > doesn't use an in-memory database, starting one for our tests is
  > counterproductive. Our Flyway migration scripts might use database-specific
  > features that are not compatible with the in-memory database."
  > pp. 81-82: `@DataJpaTest` + `@Testcontainers` +
  > `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)`
  > + static `@Container PostgreSQLContainer` + `@DynamicPropertySource` for URL,
  > username, and password; p. 82 also shows the Testcontainers JDBC URL shortcut
  > `jdbc:tc:postgresql:12:///springboot`.
  - Book-era caveat: 2023 Boot 3 examples use `@MockBean`, old Testcontainers
    packages/generic types, and PostgreSQL 12. Use only the concepts and test
    patterns; Boot 4.2.1 lab code uses `@MockitoBean`, `@ServiceConnection`, and
    Testcontainers 2.0.5 packages.

### 7989556559b4 — Cloud Native Spring in Action (2023)
- Locator: Ch. 3 "Getting started with cloud native development", PDF pp. 133-135; Ch. 8 "Reactive Spring: Resilience and scalability", PDF pp. 322-325.
- Excerpts/paraphrases:
  > p. 133: "Slice tests don't use the `@SpringBootTest` annotation, but one of a set
  > of annotations dedicated to particular parts of an application: Web MVC, Web
  > Flux, REST client, JDBC, JPA, Mongo, Redis, JSON, and others. Each of those
  > annotations initializes an application context, filtering out all the beans
  > outside that slice." `@WebMvcTest` "loads a Spring application context in a mock
  > web environment (no running server), configures the Spring MVC infrastructure,
  > and includes only the beans used by the MVC layer, like `@RestController` and
  > `@RestControllerAdvice`."
  > p. 134: "`MockMvc` is a utility class that lets you test web endpoints without
  > loading a server like Tomcat." p. 135: `@JsonTest` with
  > `@Autowired JacksonTester<Book> json`, `extractingJsonPathStringValue` and
  > `extractingJsonPathNumberValue`.
  > p. 322: Notes that test results can depend on test execution order and mentions
  > `@TestMethodOrder(MethodOrderer.Random.class)` to randomize order; introduces
  > `@DataR2dbcTest` + explicit PostgreSQL test container.
  > p. 323: `@DataR2dbcTest` + `@Testcontainers` + static
  > `@Container PostgreSQLContainer<?>` + `@DynamicPropertySource` for a reactive
  > PostgreSQL test.
  > p. 324: `@WebFluxTest(OrderController.class)` and `@MockBean OrderService`
  > (Boot 3-era; Boot 4.2 uses `@MockitoBean`).
  > p. 325: Mentions full integration tests with `@SpringBootTest` and JSON slice
  > tests with `@JsonTest`.
  - Book-era caveat: 2023 Boot 3 code uses old packages/generic container types and
    `@MockBean`; use for the slice/testing rationale, not for Boot 4.2 imports.

## Lab evidence and verification notes

- Module: `code/java-spring-boot-test-slices/` (Gradle 9.9.4 wrapper, Java 27
  toolchain, Spring Boot 4.2.1 plugin and BOM).
- Main code:
  - `bible.testing.BookApiApplication` — `@SpringBootApplication`.
  - `bible.testing.book.Book` — JPA entity (`books` table, `isbn` unique,
    `id` identity).
  - `BookRepository` — `JpaRepository<Book, Long>` with
    `findByAuthorIgnoreCaseOrderByTitleAsc`, `findByIsbn`, `existsByIsbn`.
  - `CreateBookRequest` — record with `@NotBlank`, `@Pattern(\d{13})`, `@Min(1)`,
    `@Max(5000)`.
  - `BookResponse` — record returned by API.
  - `BookService` — `@Transactional` create/find/get; throws
    `BookNotFoundException`/`DuplicateIsbnException`.
  - `BookController` — `GET /api/books`, `GET /api/books/{id}`,
    `POST /api/books` returning 201 + `Location` via
    `ServletUriComponentsBuilder.fromCurrentRequest()`.
  - `ApiExceptionHandler` — `@RestControllerAdvice extends
    ResponseEntityExceptionHandler`; custom 404/409 `ProblemDetail` handlers and
    overridden `handleMethodArgumentNotValid` returning 400
    `application/problem+json` with `title=Validation failed` and `errors` list.
  - `bible.testing.catalog.CatalogClient` — `@Component` using
    `RestClient.Builder` + `@Value("${app.catalog.base-url:http://localhost:8081}")`.
  - Main `application.properties`: `spring.application.name`,
    `spring.jpa.open-in-view=false`.
  - Test `src/test/resources/application.properties`:
    `spring.jpa.hibernate.ddl-auto=create-drop`, `spring.jpa.show-sql=false`
    (lab-only schema management; production should use Flyway/Liquibase).
- Test suite and counts (run 2026-12-23):
  - `BookControllerTest` (`@WebMvcTest(controllers = BookController.class)`,
    `@Autowired MockMvc`, `@MockitoBean BookService`): 8 tests, 0 skipped, 0
    failures, 0 errors. Covers 200 JSON body, list-by-author delegation, 201 with
    `Location` ending `/api/books/7`, 400 validation ProblemDetail
    (`title=Validation failed`, `status=400`, `errors[*].field` contains
    `title`, `author`, `isbn`, `pages`, service never called), 404 ProblemDetail
    (`title=Book not found`, `bookId=999`), 409 duplicate ISBN ProblemDetail,
    406 unsupported `Accept` header (after stubbing a non-null service result so
    content negotiation is actually reached), and 415 unsupported request
    content type ProblemDetail (`status=415`).
  - `BookRepositoryTest` (`@DataJpaTest`, H2 embedded, `TestEntityManager`,
    `@TestMethodOrder(OrderAnnotation.class)`): 4 tests, 0 failures. Order 1 saves
    a probe ISBN and order 2 proves the prior test rolled back; another test proves
    case-insensitive author lookup sorted by title; another persists through
    `TestEntityManager`, flushes, clears, and finds via the repository.
  - `BookJsonTest` (`@JsonTest`): 3 tests, 0 failures. Autowires two
    `JacksonTester` fields with different target records; asserts serialized JSON
    paths/numbers, deserializes `CreateBookRequest`, and round-trips
    `BookResponse`. Confirms `@JsonTest` still uses
    `org.springframework.boot.test.autoconfigure.json.JsonTest` and
    `org.springframework.boot.test.json.JacksonTester` with Jackson 3.
  - `CatalogClientTest` (`@RestClientTest(CatalogClient.class)`): 2 tests, 0
    failures. Uses `MockRestServiceServer` with full URI
    `http://localhost:8081/catalog/...` because the bean under test uses
    `RestClient.Builder`; asserts GET/Accept header and JSON response, plus a
    404 `RestClientResponseException` path and `server.verify()`.
  - `BookApiIntegrationTest` (`@SpringBootTest` default MOCK environment +
    `@AutoConfigureMockMvc`): 2 tests, 0 failures. Exercises full context with
    embedded H2, MockMvc create/get, repository persistence, and
    `CatalogClient` bean present; second test proves validation 400 does not
    persist. Confirms Boot 4 requires `@AutoConfigureMockMvc` when using MockMvc
    with `@SpringBootTest`.
  - `PostgresIntegrationTest`
    (`@SpringBootTest(webEnvironment = RANDOM_PORT)` +
    `@AutoConfigureRestTestClient` + nested `@TestConfiguration` with
    `@Bean @ServiceConnection PostgreSQLContainer postgres()` using
    `postgres:19-alpine`): 2 tests, 0 skipped, 0 failures. Confirms
    `DataSource` metadata product name is `PostgreSQL` and URL starts with
    `jdbc:postgresql://` (`@ServiceConnection` overrides embedded/H2 defaults);
    creates a book via `RestTestClient` over a real random port and reads it back
    as an equal `BookResponse`.
  - Aggregate from `build/test-results/test/TEST-*.xml`: 21 tests, 0 skipped,
    0 failures, 0 errors. Gradle output: `BUILD SUCCESSFUL` in 24s on
    2026-12-23 with `./gradlew clean test --console=plain`.
- Observations that shaped the chapter:
  - First run used the classic `@Testcontainers` + `@Container @ServiceConnection`
    static field. All tests except the 406 case passed, but the test JVM logged
    Hikari validation warnings and a 30-second connection timeout during shutdown
    because Testcontainers stopped the container before the cached Spring context
    closed. This matches Boot's documented lifecycle warning. Switching the lab to
    a Spring-managed `@Bean @ServiceConnection PostgreSQLContainer` (nested
    `@TestConfiguration`, imported by the test) removed the warnings and produced
    a clean shutdown; Boot docs explicitly recommend Spring-managed containers when
    cached contexts outlive a test class.
  - The 406 test initially returned 200 because the unstubbed mock service
    returned `null`, so Spring MVC had no body to negotiate. Stubbing a non-null
    `BookResponse` made the `Accept: application/xml` request correctly return 406.
  - Resolved versions observed through Gradle: Spring Framework `spring-test`
    7.1.1, Testcontainers `testcontainers-postgresql` 2.0.5, Jackson
    `tools.jackson.core:jackson-databind` 3.1.9, Boot test starters 4.2.1
    (`spring-boot-starter-webmvc-test`, `-data-jpa-test`, `-jackson-test`,
    `-validation-test`, `-restclient-test`); `spring-boot-starter-restclient-test`
    POM brings `spring-boot-starter-restclient`,
    `spring-boot-starter-jackson-test`, `spring-boot-starter-test`, and
    `spring-boot-restclient-test` transitively.
  - Testcontainers 2.0.5 logs show `tc.postgres:19-alpine` starting in about 7s and
    `tc.testcontainers/ryuk:0.14.0`; all images were available locally.
  - Online docs caveat: Boot 4.2 pages show stable 4.2.0 wording/selector while the
    module uses 4.2.1 BOM; do not quote selector banners as facts.
- Official BOM check (after verifier return): fetched Maven Central
  `spring-boot-dependencies-4.2.1.pom` on 2026-12-23; properties:
  `spring-framework.version=7.1.1`, `junit-jupiter.version=6.1.3`,
  `testcontainers.version=2.0.5`, `jackson-bom.version=3.1.9`, `h2.version=2.5.252`,
  `postgresql.version=42.7.15`.
- Independent verification (2026-12-23): fresh-context `researcher-web` subagent
  checked 14 claim groups against live official Spring Boot 4.2/4.2.1, Spring
  Framework 7.1, JUnit 6, and Testcontainers 2.x sources. Outcome: pass after fixes.
  The verifier's environment saw 4.2.0-M2 preview pages and could not confirm the
  published 4.2.1 BOM or a few 4.2.1 Javadoc details; the author resolved those with
  the official Maven Central 4.2.1 POM, quoted 4.2.1 Javadoc in this packet, and
  local Gradle resolution. Fixes applied: clarified that `RestTestClient.BodySpec`
  has typed operations and JSONPath lives on `BodyContentSpec` (no-arg
  `expectBody()`); made the `@WebMvcTest` scanned-type list explicitly non-exhaustive
  with the 4.2.1 Javadoc; attributed the starter-test transitive and JUnit 6
  removed-module lists to the migration/upgrade guides; scoped managed versions to
  the 4.2.1 BOM. Full record:
  `meta/verifications/06-spring-boot-testing-overview.md`.
- Latest-only revision (2026-12-23): Spring Boot 4.2 system requirements state that
  Boot 4.2 requires Java 17 and is compatible with versions up to and including
  Java 27; the 4.2 Build Systems page lists focused test starters such as
  `spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, and
  `spring-boot-starter-jackson-test`; Maven Central 4.2.1 BOM properties remain as
  verified above. Chapter 06 was refreshed to Java 27 and now cites only current
  official docs/Javadoc, two 2026 books (`Pro Spring Boot 4`, `Learning Spring Boot 4`),
  and this packet (25 official sources + 2 books + 1 internal). Earlier migration,
  upgrade, 2.0.0 release-note, and 2023-book excerpts remain above as historical
  research provenance only and are no longer cited by the chapter.
- Revision verification (2026-12-23): fresh-context `researcher-web` verifier checked
  16 revision claim groups; outcome PASS WITH FIX (1 blocking, 6 minor). Blocking fix:
  Testcontainers 2.0.5 `PostgreSQLContainer` uses a log-message wait for `database
  system is ready to accept connections` (two matches, 60s timeout) and overrides
  `waitUntilContainerStarted()` to run that wait strategy; verified from the 2.0.5
  source and added as chapter source. Also fixed reuse experimental/CI status,
  self-typed `PostgreSQLContainer` wording, JSON mapper wording, bean-override
  wording, and added RestTestClient.BodySpec 7.1.1 Javadoc. Chapter now has 30
  sources (27 official, 2 books, 1 internal) and ~9,056 prose words; Java 27 Gradle
  run passed 21 tests. Full record: `meta/verifications/06-spring-boot-testing-overview.md`.
