# Run of show: Modernize Legacy Java with the GitHub Copilot App and IntelliJ IDEA

The Copilot app plans the upgrade and files an issue. IntelliJ does the upgrade and fixes what breaks. Then the app opens the PR, reviews it and merges it.

Rehearsed 24 Nov 2026. Hands-on time was about 25 minutes, of which the IntelliJ upgrade was about 14. The screenshot walkthrough, with the exact prompts, is in [docs/WALKTHROUGH.md](docs/WALKTHROUGH.md). The upgraded end state from that rehearsal is on the branch [`rehearsal-2026-11-24`](https://github.com/roryp/legacy-java-modernize-demo/tree/rehearsal-2026-11-24).

| Step | Tool | Time on stage |
|---|---|---|
| 1. Plan the upgrade and file an issue | GitHub Copilot app | ~2 min |
| 2. Find the CVEs and run the upgrade | IntelliJ IDEA + GitHub Copilot modernization | ~14 min |
| 3. Open, review and merge the PR | GitHub Copilot app | ~4 min |

## Before the session

- [ ] JDK 8 and JDK 25 installed, and both added in IntelliJ (File → Project Structure → SDKs).
- [ ] IntelliJ IDEA 2026.3, GitHub Copilot plugin 1.21.1 or later, GitHub Copilot modernization plugin **1.14.3** or later. Check the version after a restart.
- [ ] GitHub Copilot app 1.5.0 installed and signed in, with this folder added. Set tool permissions to **Approve all**.
- [ ] Paste prompts. Don't type them: the app can lag and send a half-typed prompt.
- [ ] Do one full rehearsal of step 2, then run `./reset-demo.sh`. That fills `~/.m2` with the Spring Boot 4 libraries, so the live upgrade doesn't wait on downloads.
- [ ] `./mvnw verify` on JDK 8 passes: 9 tests.
- [ ] Open the project in IntelliJ with **Project SDK = 1.8**, then open `pom.xml` and `SecurityConfig.java` in tabs.
- [ ] In the Copilot chat, Configure tools (sliders icon) → search `appmod` → **appmod-mcp-server** started and ticked.
- [ ] In Settings → GitHub Copilot, sandbox off for new sessions, so the agent can run Maven.

## Step 1: Plan the upgrade and file an issue

Show the app running at `http://localhost:8080` first (`./mvnw spring-boot:run`): six products, three reorder messages, and the footer line **Java 1.8 · Spring Boot 2.5.6**. Stop it.

In the Copilot app, start a new session on this folder, stay in **Plan** mode, and paste:

```
Plan an upgrade of this app to Java 25 and the latest Spring Boot 4. List the vulnerable dependencies and their CVEs, the code changes the upgrade will force, and the tests likely to break. Don't change any code.
```

The rehearsal's plan took about 70 seconds. Point at:

- **CVEs:** log4j-core 2.14.1 (Log4Shell, CVE-2021-44228), commons-text 1.9 (Text4Shell, CVE-2022-42889), snakeyaml 1.28 (CVE-2022-1471), jackson-databind, H2, and Spring Framework (Spring4Shell, CVE-2022-22965), plus Tomcat.
- **Forced changes:** `javax.*` → `jakarta.*` in 5 files; `WebSecurityConfigurerAdapter` → a `SecurityFilterChain` bean; `HandlerInterceptorAdapter` → `HandlerInterceptor`; SnakeYAML needs `LoaderOptions`; H2 2.x reserves the `key` and `value` columns; trailing slash on `/api/products/`.
- **Tests at risk:** all 9.

Choose **Exit plan mode and I will prompt myself**. Do not approve the plan in the app. Then paste:

```
Create a GitHub issue on roryp/legacy-java-modernize-demo titled "Upgrade to Java 25 and Spring Boot 4" with this plan as the body, as a checklist. Tell me the issue number and URL.
```

The rehearsal created issue #4 in about 55 seconds. The issue is now the shared to-do list for the upgrade.

## Step 2: Find the CVEs and run the upgrade

1. In IntelliJ, open `pom.xml`. The vulnerable dependencies are highlighted; hover `log4j-core` to show CVE-2021-44228.
2. Code → Analyze Code → **Vulnerable Dependencies**. The **Security** tab lists every vulnerable library, including the ones Spring Boot brings in. The rehearsal showed 34 issues. [CVES.md](CVES.md) has the full list if you want a slide.
3. Start a new Copilot Chat in **Agent** mode, choose the **modernize-java-upgrade** agent, and leave the model on **Copilot Fusion** Standard (selecting the agent resets the model to Fusion). Paste:

```
Upgrade this app to Java 25 and the latest Spring Boot 4. Use the JDK 25 that's installed. Fix every library with known CVEs. Keep all 9 tests and what they check; don't delete or weaken any test.
```

It writes a plan under `.github/modernize/java-upgrade/`, asks you to confirm, then upgrades in steps and builds and tests after each one. Confirm the plan. Approve Maven with **Allow Once**, then **Allow all commands in this Session** for `mvnw`.

The rehearsal ran from 16:58 to 17:12 (Africa/Johannesburg), about 14 minutes, and used 8.2 credits. It hit one test-compile failure and fixed it, then reported a clean CVE scan.

What usually breaks (checked on Spring Boot 4.2.0, Java 25):

| # | Failure | Where | Fix Copilot should make |
|---|---|---|---|
| 1 | `package javax.persistence does not exist` (and `javax.validation`, `javax.servlet`) | 5 files | `jakarta.*` imports |
| 2 | `cannot find symbol WebSecurityConfigurerAdapter` | `SecurityConfig` | `SecurityFilterChain` bean, `authorizeHttpRequests`, `requestMatchers` |
| 3 | `cannot find symbol HandlerInterceptorAdapter` | `TimingInterceptor` | `implements HandlerInterceptor` |
| 4 | `Class<SeedData> cannot be converted to LoaderOptions` | `SeedDataLoader` | `new Constructor(SeedData.class, new LoaderOptions())` |
| 5 | `package org.springframework.boot.test.autoconfigure.web.servlet does not exist` | `ProductApiTest` | `AutoConfigureMockMvc` from `spring-boot-starter-webmvc-test` |
| 6 | `Syntax error in SQL statement "create table setting ([*]key ..."` | `Setting` entity, H2 2.x | Rename the columns, e.g. `@Column(name = "setting_key")` |
| 7 | `oldStoreTillsThatAddATrailingSlashStillWork`: expected 200, was 404 | `ProductController` | Map both paths: `@GetMapping({"/products", "/products/"})` |

At the end, 9 of 9 tests pass, the home page footer is **Java 25.0.5 · Spring Boot 4.2.0**, and the CVE scan is clean. Set the Project SDK to 25, run the app, and refresh `http://localhost:8080`.

The agent works on `appmod/java-upgrade-<timestamp>` and commits each step. Squash that onto `upgrade/java25-boot4` and push, so step 3 can open a PR into `main`:

```bash
git checkout main
git checkout -b upgrade/java25-boot4
git merge --squash appmod/java-upgrade-<timestamp>
git commit -m "Upgrade to Java 25 and Spring Boot 4"
git push -u origin upgrade/java25-boot4
```

## Step 3: Open the PR, review it and merge it

In the Copilot app, start a new session and switch from **Plan** to **Interactive**. Paste, with your issue number:

```
Open a pull request on roryp/legacy-java-modernize-demo from branch upgrade/java25-boot4 into main. Title "Upgrade to Java 25 and Spring Boot 4". In the body, summarize the changes, the CVEs fixed and the test results, and add "Closes #<issue>". Tell me the PR number.
```

If the app says its PR tool cannot pick a source branch and asks to use `gh`, say **Yes**. The rehearsal opened PR #5 in about 2 minutes.

Then paste:

```
Review that PR's diff and tell me anything risky before merging. Keep it short.
```

The rehearsal's review (about 1 minute) flagged that only `/api/products/` keeps the trailing slash, that Commons Text disables some lookups, and that there are no CI checks.

If you are happy, paste:

```
Squash merge the PR and delete the branch.
```

That took about 1 minute. `Closes #<issue>` auto-closes the issue only when the PR merges into `main`. If you merged into another branch, paste `Close issue #<issue> as completed.`

## If something goes wrong

- **A half-typed prompt created a duplicate issue:** close the duplicate and keep going. Paste, don't type.
- **Copilot tries to download a JDK, and it fails:** tell it to use the installed JDK 25 for every step.
- **A compile fails with `Cannot load from object array because "this.hashes" is null`:** that's javac crashing inside Maven on JDK 25 while it reports compile errors. Tell Copilot to run Maven with `-Dmaven.compiler.fork=true`. It did not happen in the 24 Nov rehearsal.
- **`Access is denied` or Maven won't run:** the Copilot sandbox is on. Turn it off and start a new chat.
- **It deletes or `@Disabled`s the trailing-slash test:** tell it the store tills can't change, so the test stays, and the app must answer on both paths.
- **Out of time:** run `./reset-demo.sh` afterwards.

## Reset

```bash
./reset-demo.sh        # or .\reset-demo.ps1 on Windows
```

Back to the tag `demo-start`: Java 8, Spring Boot 2.5.6, 9 passing tests, plus these docs. Local `appmod/*` and `upgrade/*` branches are deleted. The original code-only tag `legacy-start` is left in place.
