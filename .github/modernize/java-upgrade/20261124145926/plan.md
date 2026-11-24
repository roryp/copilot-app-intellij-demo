# Upgrade Plan: Contoso Inventory Service (20261124145926)

- **Generated**: 2026-11-24 16:58 +02:00
- **HEAD Branch**: upgrade/java25-boot4
- **HEAD Commit ID**: N/A (repository status tool did not return the commit ID)

## Available Tools

**JDKs**
- JDK 8: not available (baseline will be skipped)
- JDK 25.0.5: /workspace/jdk/jdk-25.0.5+8/bin (target JDK, used for all upgrade builds and tests)

**Build Tools**
- Maven Wrapper: 3.9.11 (from `.mvn/wrapper/maven-wrapper.properties`; use `./mvnw`)
- Maven 3.10.1: /home/box/.maven/maven-3.10.1/bin (available; wrapper preferred)

## Guidelines

- Use the installed JDK 25.
- Fix all dependencies with known CVEs.
- Preserve all nine existing tests and their assertions; do not delete, skip, or weaken any test.

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: appmod/java-upgrade-20261124145926
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java 25
- Spring Boot 4.2.0 (latest release verified in Maven Central metadata on 2026-11-24)

## Technology Stack

| Technology/Dependency | Current | Min Compatible Version | Why Incompatible |
| --------------------- | ------- | ---------------------- | ---------------- |
| Java | 8 | 25 | User requested Java 25 |
| Spring Boot parent | 2.5.6 | 4.2.0 | User requested latest Spring Boot 4; 2.5.6 is EOL and has known CVEs |
| Spring MVC starter | spring-boot-starter-web | spring-boot-starter-webmvc | Boot 4 modularizes the web starter |
| Spring Security | 5.5.3 (Boot-managed) | Boot 4.2.0-managed | Existing adapter and matcher APIs were removed; existing version has known CVEs |
| Spring Framework | 5.3.12 (Boot-managed) | Boot 4.2.0-managed | Jakarta migration and multiple known CVEs |
| Hibernate/JPA | Hibernate 5.4 (Boot-managed) | Boot 4.2.0-managed | Jakarta Persistence migration and H2 2.x schema compatibility |
| H2 | 1.4.200 (Boot-managed) | Boot 4.2.0-managed | Current version has known critical/high CVEs |
| jackson-databind | 2.12.5 (pinned) | Boot 4.2.0 Jackson 3 managed | Pin is vulnerable and obsolete; app code does not use this direct API |
| commons-text | 1.9 (pinned) | 1.15.0 | Current version is affected by CVE-2022-42889; Boot 4.2.0 does not manage Commons Text |
| SnakeYAML | 1.28 (pinned) | Boot 4.2.0-managed 2.x | Current version has known CVEs and its constructor API changed |
| Log4j API/Core | 2.14.1 (pinned) | Boot 4.2.0-managed API; remove Core | Current versions include Log4Shell and later CVEs; Boot's Log4j-to-SLF4J bridge is used |
| Logback/Tomcat | 1.2.6 / 9.0.54 (Boot-managed) | Boot 4.2.0-managed | Current versions have known CVEs |
| Maven Wrapper | 3.9.11 distribution; wrapper 3.3.4 | 3.9.11 | Compatible and meets recommended Maven 3.9+ baseline; no wrapper change needed |
| Maven compiler/test plugins | Boot-parent-managed | Boot 4.2.0-parent-managed | Let target parent manage JDK 25-compatible plugin versions |

## Derived Upgrades

- Boot 4 requires the Jakarta EE namespaces, Spring Framework 7 / Spring Security 7 APIs, and Boot 4's modular web MVC test support.
- Boot 4 replaces `spring-boot-starter-web` with `spring-boot-starter-webmvc`; add `spring-boot-starter-webmvc-test` for MockMvc test support.
- Java 25 requires compiling and testing with the installed JDK 25. Maven Wrapper 3.9.11 is already compatible and is retained.
- Remove obsolete direct dependency version overrides so Boot's BOM supplies patched compatible versions; remove unused Jackson 2 and Log4j Core dependencies.
- H2 2.x treats the existing `key` and `value` entity columns as reserved identifiers; quote the identifiers without changing the Java model or behavior.

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|------------|---------|--------|--------|--------|
| `pom.xml` | `spring-boot-starter-parent` | 2.5.6 | upgrade | 4.2.0 | Latest Spring Boot 4 release and fixed framework dependency baseline |
| `pom.xml` | `java.version` | 1.8 | upgrade | 25 | User requested |
| `pom.xml` | `spring-boot-starter-web` | Boot 2 web starter | replace | `spring-boot-starter-webmvc` | Boot 4 modular web starter |
| `pom.xml` | web MVC test support | absent | add | `spring-boot-starter-webmvc-test` (test scope) | Boot 4 moved MockMvc test support; retain existing API tests |
| `pom.xml` | `jackson-databind` / `jackson-databind.version` | Jackson 2.12.5 | remove | Boot-managed Jackson 3 | Known CVEs, no direct Jackson API use in source, and avoids conflicting Jackson major versions |
| `pom.xml` | `commons-text` | 1.9 | upgrade | 1.15.0 | CVE-2022-42889; latest version in Maven Central metadata because Boot 4.2.0 does not manage it |
| `pom.xml` | `snakeyaml` / version property | 1.28 | upgrade/remove pin | Boot 4.2.0-managed 2.x | Known CVEs; retain direct dependency but use BOM version |
| `pom.xml` | `log4j-api` / version property | 2.14.1 | upgrade/remove pin | Boot 4.2.0-managed | Known advisories; direct API remains used by audit logger |
| `pom.xml` | `log4j-core` | 2.14.1 | remove | N/A | Not required; use Boot's Log4j-to-SLF4J bridge and avoid vulnerable Core |
| `pom.xml` | H2, Spring, Security, Logback, Tomcat, test libraries | Boot 2.5.6 managed | upgrade | Boot 4.2.0-managed patched versions | Address known CVEs across the inherited runtime and test dependency graph |

### Source Code Changes

| File | Location | Current | Required Change | Reason |
|------|----------|---------|----------------|--------|
| `src/main/java/com/contoso/inventory/config/SecurityConfig.java` | class and configuration methods | `WebSecurityConfigurerAdapter`, `antMatchers`, adapter-managed users | Define `SecurityFilterChain` and `InMemoryUserDetailsManager` beans using `authorizeHttpRequests` / `requestMatchers`; preserve HTTP Basic, disabled CSRF, public GET paths, and admin-only writes | APIs removed in Spring Security 6+; preserve authorization behavior |
| `src/main/java/com/contoso/inventory/model/Product.java` | persistence and validation imports | `javax.persistence` / `javax.validation` | Change to `jakarta.persistence` / `jakarta.validation` | Jakarta migration |
| `src/main/java/com/contoso/inventory/model/Setting.java` | imports and entity fields | `javax.persistence`; unquoted `key` / `value` columns | Use Jakarta imports and explicitly quote the two column identifiers | Jakarta migration; H2 2.x reserved-word compatibility |
| `src/main/java/com/contoso/inventory/web/RequestIdFilter.java` | servlet imports | `javax.servlet.*` | Change to `jakarta.servlet.*` | Jakarta Servlet migration |
| `src/main/java/com/contoso/inventory/web/ProductController.java` | validation import and products mapping | `javax.validation.Valid`; only `/products` | Change to `jakarta.validation.Valid`; map both `/products` and `/products/` explicitly | Jakarta migration and preserve the existing trailing-slash test under newer MVC matching |
| `src/main/java/com/contoso/inventory/web/TimingInterceptor.java` | implemented interface and servlet imports | `HandlerInterceptorAdapter`, `javax.servlet` | Implement `HandlerInterceptor` with Jakarta request/response types | Adapter removed in Spring Framework 6 |
| `src/main/java/com/contoso/inventory/service/SeedDataLoader.java` | SnakeYAML construction | `new Constructor(SeedData.class)` | Pass `LoaderOptions` to the SnakeYAML 2.x constructor | SnakeYAML API/security upgrade |
| `src/test/java/com/contoso/inventory/ProductApiTest.java` | imports | Boot 3-era MockMvc auto-configuration package | Move only the `AutoConfigureMockMvc` import to its Boot 4 package if required by compilation; preserve all seven test methods and assertions | Boot 4 test module/package split |
| All other test files | test methods/assertions | Existing nine checks | No deletions, skips, weaker assertions, or behavior-reducing edits | User constraint |

### Configuration Changes

| File | Property/Setting | Current | Required Change | Reason |
|------|------------------|---------|----------------|--------|
| `.mvn/wrapper/maven-wrapper.properties` | Maven distribution | 3.9.11 | No change | Already compatible and preferred |
| `src/main/resources/application.properties` | JPA schema generation | `create-drop` | No change planned; verify against Hibernate 7 and H2 2.x | Keep current in-memory demo behavior |
| `src/main/resources/log4j2.component.properties` | logging bridge | Log4j API routed through Logback | Keep and verify with managed Log4j API/bridge | Preserve audit logging behavior |
| `CVES.md` | introductory scope | Reads like a current vulnerability inventory | Label as a historical baseline for the legacy stack | Keep CVE evidence while avoiding claims that old vulnerable versions remain in use |
| `CVES.md` | post-upgrade scan result | No current scan recorded | Record the exact dependency scan outcome | Document whether any known CVEs remain |
| `README.md` | versions, setup, and implementation notes | Describes Java 8 / Boot 2.5.6 and vulnerabilities as current | Update for Java 25 / Boot 4.2.0 and current implementation; label `CVES.md` as historical | Prevent stale upgrade and run instructions |

### CI/CD Changes

No CI/CD files or runtime images with hardcoded JDK versions were found. No CI/CD changes are required.

### Risks & Warnings

- **Boot 4 migration breadth**: Boot 2.5 to 4 crosses the Jakarta namespace and Spring Security/MVC API changes. **Mitigation**: Make source and dependency migration together, then compile tests and run the entire suite.
- **H2/Hibernate schema naming**: `key` and `value` can be reserved by the H2 2.x version managed by Boot. **Mitigation**: Explicitly quote those mapped columns and exercise persistence through existing integration tests.
- **Legacy URL behavior**: newer Spring MVC no longer assumes optional trailing slash mappings. **Mitigation**: map both API paths explicitly and retain the existing trailing-slash test unchanged.
- **CVE data may evolve**: the legacy CVE inventory is a historical point-in-time list; newly published advisories or Boot-managed transitive versions require a fresh dependency scan. **Mitigation**: scan all resolved dependencies after the upgrade and fix/re-scan any reported CVE.
- **Baseline unavailable**: JDK 8 is not installed, so a baseline run on the original JDK cannot be performed. **Mitigation**: do not install it; preserve test sources and run all nine tests on the requested JDK 25 after migration.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: Confirm the requested JDK 25 and build tool are available before changing the project.
  - **Changes to Make**: Use installed JDK 25.0.5 and the existing Maven Wrapper 3.9.11; no installation or wrapper edit is needed.
  - **Verification**: List JDKs; JDK 25 path `/workspace/jdk/jdk-25.0.5+8/bin`; wrapper `./mvnw -version`.

- Step 2: Setup Baseline
  - **Rationale**: Establish original test baseline when the current JDK exists.
  - **Changes to Make**: None; skip because JDK 8 is not installed.
  - **Verification**: Skipped with reason recorded; test baseline cannot be measured on JDK 8.

- Step 3: Upgrade Java, Spring Boot, and application compatibility
  - **Rationale**: Apply the requested platform versions and all source/API adjustments together so the project compiles as a coherent Boot 4 application.
  - **Changes to Make**: Apply the dependency, source, configuration, and documentation changes listed above. Leave all nine test methods and their checks intact; only adapt the Boot 4 test import if necessary.
  - **Verification**: `./mvnw clean test-compile -q` using JDK 25; production and test compilation succeed.

- Step 4: Validate and remediate dependency CVEs
  - **Rationale**: Check the entire resolved direct dependency set after Boot's BOM and the explicit dependency changes are in place.
  - **Changes to Make**: Scan exact resolved dependency versions; update/remove any vulnerable pin or dependency that remains and is not already covered by the Boot BOM. Record the scan outcome in `CVES.md`. Do not remove test coverage or disable scanning.
  - **Verification**: Dependency CVE scan reports no known vulnerable dependency; after any fix, run `./mvnw clean test-compile -q` and re-scan.

- Step 5: Final Validation
  - **Rationale**: Prove the requested versions, compilation, unchanged test coverage, and runtime checks.
  - **Changes to Make**: Resolve any failures without weakening or deleting tests; confirm all nine tests remain present.
  - **Verification**: `./mvnw clean test` and `./mvnw clean verify` on JDK 25; all nine tests pass and the build succeeds.
