# Contoso Inventory Service

A stock-and-reorder service for Contoso Outdoor stores, originally written in 2021 and modernized for Java 25 and Spring Boot 4.2.0. It is the application used by the session **Modernize Legacy Java with the GitHub Copilot App and IntelliJ IDEA**.

Spring Boot's dependency management supplies compatible framework, database, JSON, logging, and test-library versions. Direct library versions are not pinned in the project POM. [CVES.md](CVES.md) records the historical CVE inventory for the original Spring Boot 2.5.6 baseline; it is not a current dependency scan. [DEMO.md](DEMO.md) is the run of show.

## Quick start

1. Install JDK 25 and point `JAVA_HOME` at it.
2. Start the app: `./mvnw spring-boot:run` (on Windows, `.\mvnw.cmd spring-boot:run`).
3. Open http://localhost:8080.
4. To reset the demo to the untouched app, run `./reset-demo.sh`.

## What's in it

| File | What it does | Why it's interesting for the upgrade |
|---|---|---|
| `model/Product.java`, `model/Setting.java` | Jakarta Persistence entities | `Setting` quotes its `key` and `value` columns for H2 2.x compatibility |
| `config/SecurityConfig.java` | Basic auth, admin-only endpoints | `SecurityFilterChain` retains public GET access and admin-only writes |
| `web/TimingInterceptor.java` | Adds `X-Response-Time` | Implements Spring MVC's `HandlerInterceptor` |
| `web/RequestIdFilter.java` | Adds `X-Request-Id` | Jakarta Servlet filter |
| `web/ProductController.java` | REST API | Jakarta validation; explicitly supports the legacy `/api/products/` trailing slash |
| `service/SeedDataLoader.java` | Loads `seed.yml` at startup | Uses SnakeYAML `LoaderOptions` with the Boot-managed 2.x library |
| `service/ReorderService.java` | Reorder messages from an admin-editable template | Uses Spring Boot-managed Commons Text |
| `audit/AuditLogger.java` | Audit trail | Uses Log4j API routed through Boot's logging bridge |

## Run it

Use JDK 25 and point `JAVA_HOME` at it, then:

```bash
./mvnw clean verify           # builds and runs all 9 tests
./mvnw spring-boot:run        # http://localhost:8080
```

On Windows, use `.\mvnw.cmd`. The home page lists the six products, the reorder messages, and the Java and Spring Boot versions it runs on.

API:

| Call | Who |
|---|---|
| `GET /api/products`, `GET /api/products/{sku}`, `GET /api/reorders`, `GET /api/version` | Anyone |
| `POST /api/admin/products`, `PUT /api/admin/products/{sku}/stock?stock=N` | `admin` / `admin` (basic auth) |

## Reset to the start

The untouched app is tagged `legacy-start`. To throw away an upgrade and start again:

```bash
./reset-demo.sh
```

It runs `git reset --hard legacy-start`, removes untracked files (including `.github/modernize/` and any `target/`), and deletes any branches that an upgrade made.
