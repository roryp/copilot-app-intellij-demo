# Walkthrough: plan in the Copilot app, upgrade in IntelliJ, merge in the app

The Copilot app plans the upgrade and files an issue. IntelliJ does the upgrade and fixes what breaks. Then the app opens the PR, reviews it and merges it.

Rehearsed 24 Nov 2026 (Africa/Johannesburg). Hands-on time was about 25 minutes, of which the IntelliJ upgrade was about 14. The upgraded end state is on the branch [`rehearsal-2026-11-24`](https://github.com/roryp/legacy-java-modernize-demo/tree/rehearsal-2026-11-24) (merge `af981ff`), left in place as a record. For a live run, target `main` instead of that branch.

[DEMO.md](../DEMO.md) is the short run of show. This page has the exact prompts, a screenshot per step, and what to say.

## Before you start

- GitHub Copilot app 1.5.0, signed in, this repo added.
- IntelliJ IDEA 2026.3, GitHub Copilot plugin 1.21.1 or later, GitHub Copilot modernization **1.14.3** or later. Check the version after a restart: the first 1.14.3 update in the rehearsal did not stick.
- JDK 8 and JDK 25 installed. In IntelliJ, open the project with Project SDK = 1.8.
- In the Copilot app, set tool permissions to **Approve all** before you go on stage.
- Paste prompts. Don't type them. The app's input can lag and send a half-typed prompt.
- New sessions in the app start in **Plan** mode. That is what you want for step 1. Switch to **Interactive** for step 3.
- Do one rehearsal of the upgrade, then run `./reset-demo.sh`. That fills `~/.m2` with the Spring Boot 4 libraries so the live run does not wait on downloads.

## 1. Plan the upgrade and file an issue — about 2 minutes

Start a new session in the Copilot app on this folder. Stay in **Plan** mode. Paste:

```
Plan an upgrade of this app to Java 25 and the latest Spring Boot 4. List the vulnerable dependencies and their CVEs, the code changes the upgrade will force, and the tests likely to break. Don't change any code.
```

![The plan prompt in the Copilot app, Plan mode, Copilot Fusion](images/rehearsal/01-app-plan-prompt.png)

The plan took about 70 seconds in the rehearsal. Point at three things:

- The CVE table: log4j 2.14.1 (CVE-2021-44228), commons-text (CVE-2022-42889), snakeyaml (CVE-2022-1471), jackson, Spring4Shell (CVE-2022-22965), Tomcat and H2.
- The forced code changes: `javax` to `jakarta` in 5 files, `SecurityFilterChain`, `HandlerInterceptor`, SnakeYAML `LoaderOptions`, the H2 reserved `key`/`value` columns, and the trailing slash on `/api/products/`.
- All 9 tests at risk.

![The Copilot app plan, with the CVE table](images/rehearsal/02-app-plan.png)

![The same plan, scrolled to the code changes and the tests likely to break](images/rehearsal/02b-app-plan-code-changes.png)

Choose **Exit plan mode and I will prompt myself**. Do not approve the plan in the app. The app plans; IntelliJ runs it.

Then paste:

```
Create a GitHub issue on roryp/legacy-java-modernize-demo titled "Upgrade to Java 25 and Spring Boot 4" with this plan as the body, as a checklist. Tell me the issue number and URL.
```

That created [issue #4](https://github.com/roryp/legacy-java-modernize-demo/issues/4) in about 55 seconds. On stage you will get a new number. Say the issue is now the shared to-do list for the upgrade.

![The Copilot app created issue #4, and also shows the accidental duplicate #3](images/rehearsal/03-app-issue.png)

![Issue #4 on GitHub, with the plan turned into a checklist](images/rehearsal/04-github-issue.png)

If a half-typed prompt slips out and creates a duplicate issue, close the duplicate and keep going. That is how issue #3 appeared in the rehearsal.

## 2. Find the CVEs and run the upgrade — about 14 minutes

In IntelliJ, open `pom.xml`. Run **Code → Analyze Code → Vulnerable Dependencies**. Point at the **Security** tab. The rehearsal showed 34 issues, including libraries Spring Boot brings in.

![IntelliJ's Security tab showing 34 vulnerable dependency issues, with the Java 8 / Boot 2.5.6 pom.xml open](images/rehearsal/05-intellij-vulnerable-deps.png)

Start a new Copilot Chat in **Agent** mode. Choose the **modernize-java-upgrade** agent. Selecting that agent resets the model to **Copilot Fusion**. Leave it on Fusion Standard. Claude Sonnet 5.5 cannot be combined with Fusion. Paste:

```
Upgrade this app to Java 25 and the latest Spring Boot 4. Use the JDK 25 that's installed. Fix every library with known CVEs. Keep all 9 tests and what they check; don't delete or weaken any test.
```

It writes a plan under `.github/modernize/java-upgrade/`, asks you to confirm, then migrates the code, builds and tests as it goes. Confirm the plan. Approve Maven with **Allow Once**, then **Allow all commands in this Session** for `mvnw`.

The rehearsal ran from 16:58 to 17:12 (Africa/Johannesburg), about 14 minutes, and used 8.2 credits. It hit one test-compile failure and fixed it on its own, then validated CVEs.

![The upgrade running in IntelliJ, with progress.md and the chat tool trace](images/rehearsal/07-intellij-upgrade-running.png)

![The upgrade finished. Chat summary: Java 25 and Spring Boot 4.2.0, CVE scan clean, all nine tests pass](images/rehearsal/09-intellij-tests-pass.png)

What you should see at the end:

- Java 25.0.5 and Spring Boot 4.2.0 in `pom.xml`.
- commons-text 1.15.0, and log4j-core removed.
- 9 of 9 tests pass.
- A clean CVE scan.
- The home page footer: **Java 25.0.5 · Spring Boot 4.2.0**.

Set the Project SDK to 25, run the app, and refresh http://localhost:8080.

![The running app, footer Java 25.0.5 · Spring Boot 4.2.0, with the same six products and three reorders](images/rehearsal/10-app-page-java25.png)

The agent works on its own branch, `appmod/java-upgrade-<timestamp>`, and makes a commit per step. Squash that onto `upgrade/java25-boot4` and push, so the Copilot app can open a PR into `main`. In the rehearsal that squash was commit `0f5ec9c`.

```bash
git checkout main
git checkout -b upgrade/java25-boot4
git merge --squash appmod/java-upgrade-<timestamp>
git commit -m "Upgrade to Java 25 and Spring Boot 4"
git push -u origin upgrade/java25-boot4
```

## 3. Open the PR, review it and merge it — about 4 minutes

Back in the Copilot app, start a new session and switch from **Plan** to **Interactive**. Paste this, using your issue number and branch names:

```
Open a pull request on roryp/legacy-java-modernize-demo from branch upgrade/java25-boot4 into main. Title "Upgrade to Java 25 and Spring Boot 4". In the body, summarize the changes, the CVEs fixed and the test results, and add "Closes #<issue>". Tell me the PR number.
```

The app may say its PR tool cannot pick a source branch, and ask to use `gh`. Say **Yes**. The rehearsal opened [PR #5](https://github.com/roryp/legacy-java-modernize-demo/pull/5) in about 2 minutes, into `rehearsal-2026-11-24` rather than `main`, so `main` stayed legacy.

![The Copilot app opened PR #5 after asking to use gh](images/rehearsal/11-app-pr.png)

Then paste:

```
Review that PR's diff and tell me anything risky before merging. Keep it short.
```

That took about 1 minute. In the rehearsal it flagged three things worth saying out loud:

- Only `/api/products/` keeps the trailing slash, so `/api/reorders/` may 404.
- Commons Text disables some lookups.
- There are no CI checks on the PR.

![The Copilot app's short PR review](images/rehearsal/12-app-review.png)

If you are happy, paste:

```
Squash merge the PR and delete the branch.
```

That took about 1 minute. The rehearsal merge is `af981ff`.

![The Copilot app squash-merged the PR and deleted the remote branch](images/rehearsal/13-app-merged.png)

![PR #5 on GitHub, marked Merged](images/rehearsal/14-github-pr-merged.png)

`Closes #<issue>` only auto-closes the issue when the PR merges into the default branch (`main`). If you merged into another branch, as the rehearsal did, paste:

```
Close issue #<issue> as completed.
```

![Issue #4 on GitHub, closed as completed](images/rehearsal/15-github-issue-closed.png)

## Gotchas

- **Paste prompts, don't type them.** The app can lag and submit a half-typed prompt. That is how duplicate issue #3 was created (it was closed).
- **Pick the repo folder from the list.** The app's folder picker can garble a path you type.
- **New sessions start in Plan mode.** Stay there for step 1. Switch to Interactive for step 3.
- **The PR tool may not pick a source branch.** When the app asks to use `gh`, say Yes.
- **Selecting the modernize-java-upgrade agent resets the model to Fusion.** Leave Fusion Standard on. Claude Sonnet 5.5 cannot be combined with Fusion.
- **Check modernization plugin 1.14.3 after a restart.** The first update in the rehearsal did not stick.
- **The agent creates `appmod/java-upgrade-<timestamp>`** and commits each step. Squash that onto `upgrade/java25-boot4` and push before you ask the app to open the PR.
- **`Closes #N` only closes the issue on the default branch.** If the PR target is not `main`, close the issue yourself.
- **If javac crashes on JDK 25** with `Cannot load from object array because "this.hashes" is null`, tell Copilot to run Maven with `-Dmaven.compiler.fork=true`. That crash did not happen in this rehearsal.

## Reset

```bash
./reset-demo.sh        # or .\reset-demo.ps1 on Windows
```

That returns the repo to the tag `demo-start`: legacy Java 8 / Spring Boot 2.5.6, plus these docs. It also deletes local `appmod/*` and `upgrade/*` branches. The original code-only tag `legacy-start` is left in place. The remote branch `rehearsal-2026-11-24` is also left in place, as a record of what the end state looks like.
