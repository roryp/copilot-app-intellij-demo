# Contoso Inventory Service (legacy)

A small stock-and-reorder service for Contoso Outdoor stores, written in 2021 and never upgraded. It's the starting point for the session **Modernize Legacy Java with the GitHub Copilot App and IntelliJ IDEA**.

It runs, and its 9 tests pass, but it sits on an old stack with well-known vulnerabilities:

| | Version |
|---|---|
| Java | 8 |
| Spring Boot | 2.5.6 (Spring Framework 5.3.12, Spring Security 5.5.3, Hibernate 5.4, Tomcat 9.0.54) |
| H2 | 1.4.200 |
| jackson-databind | 2.12.5 (pinned) |
| commons-text | 1.9 (pinned) |
| snakeyaml | 1.28 (pinned) |
| log4j-core / log4j-api | 2.14.1 (pinned) |

[CVES.md](CVES.md) lists the known CVEs for each library, with sources. [DEMO.md](DEMO.md) is the run of show. [docs/WALKTHROUGH.md](docs/WALKTHROUGH.md) is the screenshot walkthrough from the 24 Nov 2026 rehearsal.

## Quick start

1. Install JDK 8 and point `JAVA_HOME` at it.
2. Start the app: `./mvnw spring-boot:run` (on Windows, `.\mvnw.cmd spring-boot:run`).
3. Open http://localhost:8080.
4. To reset the demo to the untouched app, run `./reset-demo.sh`.

## What's in it

| File | What it does | Why it's interesting for the upgrade |
|---|---|---|
| `model/Product.java`, `model/Setting.java` | JPA entities | `javax.persistence` and `javax.validation` imports. `Setting` has columns named `key` and `value`, which H2 2.x treats as reserved words |
| `config/SecurityConfig.java` | Basic auth, admin-only endpoints | Extends `WebSecurityConfigurerAdapter` and uses `antMatchers`, both removed in Spring Security 6 |
| `web/TimingInterceptor.java` | Adds `X-Response-Time` | Extends `HandlerInterceptorAdapter`, removed in Spring Framework 6 |
| `web/RequestIdFilter.java` | Adds `X-Request-Id` | `javax.servlet` filter |
| `web/ProductController.java` | REST API | `javax.validation.Valid`; old store tills call `/api/products/` with a trailing slash |
| `service/SeedDataLoader.java` | Loads `seed.yml` at startup | `new Yaml(new Constructor(Class))`, removed in SnakeYAML 2.0 (the CVE-2022-1471 fix) |
| `service/ReorderService.java` | Reorder messages from an admin-editable template | `StringSubstitutor.createInterpolator()` on commons-text 1.9 is the Text4Shell pattern (CVE-2022-42889) |
| `audit/AuditLogger.java` | Audit trail | Calls Log4j 2.14.1 directly (Log4Shell, CVE-2021-44228) |

## Run it

You need JDK 8. Point `JAVA_HOME` at it, then:

```bash
./mvnw verify                 # builds and runs the 9 tests
./mvnw spring-boot:run        # http://localhost:8080
```

On Windows, use `.\mvnw.cmd`. The home page lists the six products, the reorder messages, and the Java and Spring Boot versions it runs on.

API:

| Call | Who |
|---|---|
| `GET /api/products`, `GET /api/products/{sku}`, `GET /api/reorders`, `GET /api/version` | Anyone |
| `POST /api/admin/products`, `PUT /api/admin/products/{sku}/stock?stock=N` | `admin` / `admin` (basic auth) |

It also builds and passes on JDK 25, because it compiles for Java 8.

## Reset to the start

The demo starting point is tagged `demo-start` (legacy Java 8 / Spring Boot 2.5.6, plus the docs). To throw away an upgrade and start again:

```bash
./reset-demo.sh
```

It runs `git reset --hard demo-start`, removes untracked files (including `.github/modernize/` and any `target/`), and deletes local `appmod/*` and `upgrade/*` branches. The original code-only tag `legacy-start` is left in place.
