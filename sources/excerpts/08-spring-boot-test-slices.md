---
id: packet.08.spring-boot-test-slices
chapter: 08.spring-boot-test-slices
created: 2026-12-23
updated: 2026-12-23
versions: { java: "27", spring-framework: "7.1.1", spring-boot: "4.2.1", junit: "6.1.3" }
status: complete
---

# Research Packet: Spring Boot Test Slices and Mocking

## Official excerpts (accessed 2026-12-23)

- Spring Boot 4.2 Reference: Testing — https://docs.spring.io/spring-boot/4.2/reference/testing/index.html
  - `spring-boot-test` contains core test items; `spring-boot-test-autoconfigure` supports auto-configuration for tests; focused `-test` modules cover feature-specific slices.
  - `spring-boot-starter-test` imports the general test modules plus JUnit Jupiter, AssertJ, Hamcrest, Mockito, JSONassert, JsonPath, and Awaitility.
- Spring Boot 4.2 Reference: Test Modules — https://docs.spring.io/spring-boot/4.2/reference/testing/test-modules.html
  - `spring-boot-webmvc-test` provides `@WebMvcTest`; `spring-boot-data-jpa-test` provides `@DataJpaTest`; `spring-boot-restclient-test` provides `@RestClientTest`; `spring-boot-webflux-test` provides `@WebFluxTest`.
- Spring Boot 4.2 Reference: Testing Spring Boot Applications — https://docs.spring.io/spring-boot/4.2/reference/testing/spring-boot-applications.html
  - `@SpringBootTest` defaults to a mock web environment; `webEnvironment = RANDOM_PORT` starts a real embedded server. `@AutoConfigureMockMvc` or `@AutoConfigureRestTestClient` enables mock-based or real-server HTTP testing.
  - `RestTestClient` is auto-configured with `@AutoConfigureRestTestClient`; it resolves relative links to the running server and provides a dedicated response verification API. `MockMvcTester` provides AssertJ-based MockMvc assertions when AssertJ is present.
  - `@WebMvcTest` (from `spring-boot-webmvc-test`) auto-configures Spring MVC and scans `@Controller`, `@ControllerAdvice`, `@JacksonComponent`, converters, filters, interceptors, `WebMvcConfigurer`, and argument resolvers; regular `@Component` and `@ConfigurationProperties` beans are not scanned. It auto-configures `MockMvc` and often uses `@MockitoBean` for collaborators.
  - `@DataJpaTest` (from `spring-boot-data-jpa-test`) scans `@Entity` classes and configures Spring Data JPA repositories; it uses an embedded database when available, enables SQL logging by default, and rolls back tests by default. `TestEntityManager` is available for JPA tests.
  - `@RestClientTest` (from `spring-boot-restclient-test`) auto-configures Jackson/Gson/Jsonb support, a `RestClient.Builder`, and `MockRestServiceServer`; specify the bean(s) under test with `value` or `components`, and use the full URI in `MockRestServiceServer` expectations when using `RestClient.Builder`.
  - `@JsonTest` (from `spring-boot-test-autoconfigure`) auto-configures the available JSON mapper (Jackson `JsonMapper`, `@JacksonComponent` beans and `JacksonModule`s; Gson; Jsonb) and provides `JacksonTester`/`BasicJsonTester`.
  - Including multiple `@…Test` slice annotations in one test class is not supported; pick one slice and add the needed `@AutoConfigure…` annotations.
  - Spring Framework's `@MockitoBean` defines a Mockito mock for a bean in the `ApplicationContext`; `@MockitoSpyBean` defines a spy. These annotations are in `org.springframework.test.context.bean.override.mockito`.
- Spring Boot 4.2 Appendix: Test Slices — https://docs.spring.io/spring-boot/4.2/appendix/test-auto-configuration/slices.html
  - The appendix lists the auto-configuration imported by each `@…Test` slice, making slice boundaries inspectable.
- Spring Framework 7.1 Reference: Context Caching — https://docs.spring.io/spring-framework/reference/7.1/testing/testcontext-framework/ctx-management/caching.html
  - The cache key includes `contextCustomizers` (including `@MockitoBean` overrides and Boot test features), active profiles, property sources, and context configuration. The default cache holds 32 contexts with LRU eviction.
  - A static context cache is local to one JVM; forked test JVMs do not share cached contexts.
- Spring Framework 7.1 Reference: Bean Overriding in Tests — https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/bean-overriding.html
  - `@MockitoBean`, `@MockitoSpyBean`, and `@TestBean` override beans in tests; each override becomes part of the context cache key.

## Lab evidence (`code/java-testing/`, 2026-12-23)

- `BookControllerSliceTest` (6 tests): `@WebMvcTest(controllers = BookController.class)` with `@MockitoBean BookService`; success 200, create 201 + `Location` + captured request, validation 400 `ProblemDetail` with field errors and no service interaction, 404, duplicate 409, and 415.
- `BookRepositorySliceTest` (4 tests): `@DataJpaTest` with H2; save/find/exists, case-insensitive author query ordered by title, unique ISBN violation on flush, and `TestTransaction.end()` verification of rollback.
- `BookJsonSliceTest` (3 tests): `@JsonTest` with `JacksonTester` for response serialization, request deserialization, and round-trip.
- `CatalogClientSliceTest` (2 tests): `@RestClientTest(CatalogClient.class)` with `MockRestServiceServer` for full-URI GET success and 404 propagation.
