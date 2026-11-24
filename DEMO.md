# Run of show: Modernize Legacy Java with the GitHub Copilot App and IntelliJ IDEA

One app, three beats, one for each "You will learn" point. You type prompts; the agents do the work.

| Beat | Tool | Time on stage |
|---|---|---|
| 1. Plan the upgrade | GitHub Copilot app | ~5 min |
| 2. Find the vulnerable dependencies | IntelliJ IDEA + GitHub Copilot modernization | ~5 min |
| 3. Run the upgrade and watch the fixes | IntelliJ IDEA + GitHub Copilot modernization | ~10 min agent time |

## Before the session

- [ ] JDK 8 and JDK 25 installed, and both added in IntelliJ (File → Project Structure → SDKs).
- [ ] IntelliJ IDEA 2026.3, GitHub Copilot plugin 1.21.1 or later, GitHub Copilot modernization plugin 1.14.3 or later.
- [ ] GitHub Copilot app installed and signed in, with this folder added (Add repository → local folder).
- [ ] Do one full rehearsal of beat 3, then run `./reset-demo.sh`. That fills `~/.m2` with the Spring Boot 4 libraries, so the live upgrade doesn't wait on downloads.
- [ ] `./mvnw verify` on JDK 8 passes: 9 tests.
- [ ] Open the project in IntelliJ with **Project SDK = 1.8**, then open `pom.xml` and `SecurityConfig.java` in tabs.
- [ ] In the Copilot chat, Configure tools (sliders icon) → search `appmod` → **appmod-mcp-server** started and ticked.
- [ ] In Settings → GitHub Copilot, sandbox off for new sessions, so the agent can run Maven.

## Beat 1: Plan the upgrade in the GitHub Copilot app

Show the app running `http://localhost:8080` first (`./mvnw spring-boot:run`): six products, three reorder messages, and the footer line **Java 1.8 · Spring Boot 2.5.6**. Stop it.

In the Copilot app, start a new session on this folder, choose **Plan** mode, and send:

> This is a 2021 Spring Boot 2.5 inventory service on Java 8. Plan an upgrade to Java 25 and the latest Spring Boot 4. Don't change any code. Give me one short plan with three parts: the libraries with known CVEs and the version that fixes each; the code the upgrade forces us to change, file by file; and which tests will probably break, and why.

What to point at in its plan:

- **CVEs:** log4j-core 2.14.1 (Log4Shell), commons-text 1.9 (Text4Shell), snakeyaml 1.28, jackson-databind 2.12.5, H2 1.4.200, and Spring Framework 5.3.12 (Spring4Shell).
- **Forced changes:** `javax.*` → `jakarta.*` in 5 files; `WebSecurityConfigurerAdapter` → a `SecurityFilterChain` bean; `HandlerInterceptorAdapter` → `HandlerInterceptor`; `new Constructor(SeedData.class)` → needs `LoaderOptions` in SnakeYAML 2.
- **Likely test breaks:** H2 2.x reserves `key` and `value` (the `Setting` entity); Spring 6+ no longer matches `/api/products/` to `/api/products`; `AutoConfigureMockMvc` moves package in Boot 4.

It may miss one or two of these. That's fine: say so, and let beat 3 find them.

Don't approve the plan in the app. The app plans; IntelliJ runs it.

## Beat 2: Find the vulnerable dependencies in IntelliJ IDEA

1. **In the editor.** Open `pom.xml`. The vulnerable dependencies are highlighted; hover `log4j-core` to show CVE-2021-44228 and its score.
2. **The whole list.** Code → Analyze Code → **Vulnerable Dependencies**. The **Security** tab lists every vulnerable library, including the ones Spring Boot brings in (Tomcat, Spring Framework, H2, Logback). The data comes from Mend.io and OSV.
3. **The modernization plugin's CVE scan.** In the Copilot chat, pick the **modernize-java-security** agent, and send:

   > Scan this project's dependencies for known CVEs. Only report them; don't change anything yet.

   It runs the plugin's `appmod-validate-cves-for-java` tool and lists the CVEs per library. Point out the difference: IntelliJ shows everything on the classpath; the plugin's check mainly looks at the libraries in `pom.xml`.

[CVES.md](CVES.md) has the full list with sources if you want a slide.

## Beat 3: Run the upgrade and watch Copilot fix what breaks

Start a new chat, choose the **modernize-java-upgrade** agent, check it says **Copilot** (not Local) under the box, and send:

> Upgrade this app to Java 25 and the latest Spring Boot 4. Use the JDK 25 that's installed. Fix every library with known CVEs. Keep all 9 tests and what they check; don't delete or weaken any test.

It writes `plan.md` under `.github/modernize/java-upgrade/`, asks you to confirm, then upgrades in steps and builds and tests after each one. Confirm the plan.

What breaks, in the order you'll usually see it (all checked on Spring Boot 4.2.0, Java 25):

| # | Failure | Where | Fix Copilot should make |
|---|---|---|---|
| 1 | Build: `package javax.persistence does not exist` (and `javax.validation`, `javax.servlet`) | 5 files | `jakarta.*` imports |
| 2 | Build: `cannot find symbol WebSecurityConfigurerAdapter`; `csrf()` can't be applied | `SecurityConfig` | `SecurityFilterChain` bean, `authorizeHttpRequests`, `requestMatchers`, `InMemoryUserDetailsManager` |
| 3 | Build: `cannot find symbol HandlerInterceptorAdapter` | `TimingInterceptor` | `implements HandlerInterceptor` |
| 4 | Build: `Class<SeedData> cannot be converted to LoaderOptions` | `SeedDataLoader` | `new Constructor(SeedData.class, new LoaderOptions())` |
| 5 | Test build: `package org.springframework.boot.test.autoconfigure.web.servlet does not exist` | `ProductApiTest` | `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc` and `spring-boot-starter-webmvc-test` |
| 6 | Tests: all 7 `ProductApiTest` tests error; `Syntax error in SQL statement "create table setting ([*]key ..."` | `Setting` entity, H2 2.x | Rename the columns, e.g. `@Column(name = "setting_key")` |
| 7 | Test: `oldStoreTillsThatAddATrailingSlashStillWork`: `expected:<200> but was:<404>` | `ProductController` | Map both paths: `@GetMapping({"/products", "/products/"})` |

At the end, `./mvnw verify` shows **Tests run: 9, Failures: 0**, and it writes `summary.md` next to the plan.

**Close the loop:**

1. Click **Keep All**, reload Maven (Ctrl+Shift+O), and run **Vulnerable Dependencies** again. If anything Spring Boot brings in is still flagged, send:

   > IntelliJ's Vulnerable Dependencies check still flags these: <names>. Override each with a fixed version, or exclude it if there's no fix, and keep the tests passing.

2. Set the Project SDK to 25, run the app, and refresh `http://localhost:8080`: same six products and reorders, footer now **Java 25 · Spring Boot 4.x**.

## If something goes wrong

- **Copilot tries to download a JDK, and it fails:** tell it to use the installed JDK 25 for every step.
- **A compile fails with `Cannot load from object array because "this.hashes" is null`:** that's javac crashing inside Maven on JDK 25 while it reports compile errors, not a real error message. Tell Copilot to run Maven with `-Dmaven.compiler.fork=true` to see the real errors.
- **`Access is denied` or Maven won't run:** the Copilot sandbox is on. Turn it off and start a new chat.
- **It deletes or `@Disabled`s the trailing-slash test:** tell it the store tills can't change, so the test stays, and the app must answer on both paths.
- **Out of time:** `git stash` isn't needed; just run `./reset-demo.sh` afterwards.

## Reset

```bash
./reset-demo.sh        # or .\reset-demo.ps1 on Windows
```

Back to the tag `legacy-start`: Java 8, Spring Boot 2.5.6, 9 passing tests, no `.github/modernize/` folder.
