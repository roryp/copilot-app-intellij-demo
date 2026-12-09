# Better Together: The GitHub Copilot App and IntelliJ IDEA

A short, stage-ready walkthrough. The app on `main` (tag `better-together-v15`) already builds and all tests pass. See the GitHub Copilot app and IntelliJ IDEA work as a team on a Java app: kick off **two concurrent agent changes** in the Copilot app, bring the feature into IntelliJ IDEA to test and profile it, then watch Copilot inside IntelliJ drive IntelliJ's debugger to track down and fix two bugs live.

**What you will learn**

- Build features with agents in the GitHub Copilot app (including concurrent sessions)
- Test and profile your code in IntelliJ IDEA
- Debug and fix bugs with Copilot driving IntelliJ's debugger

## Before you start

### 1. Open the repo in IntelliJ IDEA

Open [roryp/copilot-app-intellij-demo](https://github.com/roryp/copilot-app-intellij-demo) in **IntelliJ IDEA Ultimate** 2026.3 (JDK 21 or later) with an up-to-date **GitHub Copilot** plugin. Copilot's **Agent** mode comes with built-in debugger tools (`ide_debug_*`) that drive IntelliJ IDEA's own debugger, so there is nothing else to set up.

### 2. Verify the clean baseline

If you want a clean reset first:

```bash
./reset-demo.sh
```

On Windows, run `.\reset-demo.ps1`. Confirm the baseline is green:

```bash
./mvnw test
./mvnw spring-boot:run
```

Open http://localhost:8080. You should see eight Contoso Outdoor items. Point at two of them and leave them in mind for later:

- **Trail Mix 500g** (`CNT-MIX-500`) — quantity **20**, reorder level **20**
- **Headlamp** (`CNT-LAMP-01`) — quantity **15**, reorder level **15**

![Baseline Contoso Outdoor catalog at localhost:8080](images/01-baseline-app.png)

Stop the app before the Copilot app starts editing, or let each Copilot agent use its own worktree branch.

### 3. Add the repo to the GitHub Copilot app (one time)

Skip this if `copilot-app-intellij-demo` is already listed under **Projects** in the **GitHub Copilot desktop app**.

1. Click **+** next to **Projects**.
2. Choose **Start with one or more repositories**, then **Browse local folders and repositories...**.
3. Pick your local clone of `copilot-app-intellij-demo` and click **Continue**. The app answers that `copilot-app-intellij-demo` is ready and lists it under **Projects**.
4. If the app asks **Trust this repository?** (it can appear again the first time a session starts in a new worktree), trust it.

---

## Step 1 — Build two features concurrently in the GitHub Copilot app

In the **GitHub Copilot desktop app**, show concurrency by launching **two agent sessions back-to-back** on `copilot-app-intellij-demo` without waiting for the first one to finish (each runs in its own isolated git worktree):

1. Click **+ New** and check that the repo picker shows `copilot-app-intellij-demo` before you submit. It defaults to the last repo you used (for example an older copy such as `legacy-java-modernize-demo`), so a prompt can land in the wrong repo. Then submit **Session 1** (the main feature you will bring into IntelliJ):

   ```
   Add a GET /api/items/restock-summary endpoint that returns the items where PricingCalculator.needsRestock(item) is true, along with itemCount and totalRestockCost (calculated using PricingCalculator.restockCost for each item), plus a Spring Boot test in ItemApiTest that verifies the endpoint returns HTTP 200 and a positive total.
   ```

2. Immediately click **+ New** again, check the repo picker shows `copilot-app-intellij-demo` again, and submit **Session 2** in parallel while Session 1 is still running:

   ```
   Add a GET /api/items/search?q= endpoint that does a case-insensitive substring search across SKU, name, and category and returns matching items sorted by SKU, plus a focused Spring Boot test.
   ```

![Two concurrent agent sessions running side-by-side in the GitHub Copilot app](images/02-copilot-app-concurrent-agents.png)

Both sessions run simultaneously, each in its own git worktree, and finish in ~1–2 minutes with passing tests and an automated review pass. The app gives each worktree **folder** a random name (for example `roryp-congenial-happiness` and `roryp-psychic-train`) and puts the session on a **branch** named after the task (for example `roryp-restock-summary` and `roryp-item-search-endpoint`). Exact names vary from run to run. Click **Create PR** on Session 1 (you do not need to merge it yet). This pushes the Session 1 branch to GitHub and opens a pull request on this repo.

![Pull request opened by the GitHub Copilot app](images/03-copilot-app-step1-pr.png)

---

## Step 2 — Test and profile in IntelliJ IDEA

The GitHub Copilot app checks out each session's branch in a local git worktree (under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/...`), so running `git checkout <branch>` in your main clone will fail with a worktree-lock error. Instead, **open Session 1's worktree folder directly in IntelliJ IDEA** (choosing **This Window**). The folder has a random name (for example `roryp-congenial-happiness`; its branch is `roryp-restock-summary`), so copy its path from Session 1 in the Copilot app. You will use this same IntelliJ project in Step 3.

1. **Run `ItemApiTest` once in IntelliJ.** Open `ItemApiTest.java` and click the green gutter icon to run it. This confirms the baseline tests pass **and** creates a saved `ItemApiTest` JUnit run configuration that Copilot's debugger tools can launch in Step 3.

2. **Call the new endpoint.** Start the app in IntelliJ and run the *Restock summary* request in [`src/http/api.http`](../src/http/api.http) (or `curl http://localhost:8080/api/items/restock-summary`).

   You should see **four** items (Trail Tent, Camp Stove, Trekking Poles, Energy Bar 12-pk) and a total of **$3,111.62**.

   **Trail Mix 500g and Headlamp are missing.** Both are exactly at their reorder level, and `PricingCalculator.needsRestock` Javadoc says an item needs restocking when quantity is *at or below* its reorder level. They should be on the plan:

   | Item | Qty | Reorder | Restock qty | Discounted unit price | Line cost |
   |---|---:|---:|---:|---:|---:|
   | Trail Mix 500g | 20 | 20 | 20 | $7.64 | $152.80 |
   | Headlamp | 15 | 15 | 15 | $22.79 | $341.85 |

3. **Profile the hotspot.** Click the green run icon next to `class` [`ProfileDemoTest`](../src/test/java/com/contoso/inventory/ProfileDemoTest.java) (or right-click it → **More Run/Debug**) → **Profile 'ProfileDemoTest' with 'IntelliJ Profiler'**. When the run finishes, click **Show Results**. In the CPU flame graph, `PricingCalculator.discountRate` (with `String.matches` and `String.split` on top of it) is the widest bar: the supplier price book is re-parsed and every SKU regex is compiled on every lookup. *(Fallback if Profiler isn't available: a plain run of `ProfileDemoTest` takes ~1.2–3.8s before the fix and drops to ~0.16–0.28s after.)*

![IntelliJ Profiler flame graph for ProfileDemoTest, with PricingCalculator.discountRate as the widest bar](images/09-intellij-profiler-flame-graph.png)

---

## Step 3 — Debug and fix live in IntelliJ IDEA with Copilot and IntelliJ's debugger

Stay inside **IntelliJ IDEA**, in the project you opened in Step 2 (the Session 1 worktree folder). Open IntelliJ's own **GitHub Copilot Chat**, switch it to **Agent** mode, and pick the model **Copilot Fusion · Standard**. That is the lowest reasoning level IntelliJ's model picker offers: it lists only Copilot Fusion with **Standard**, **High** or **Max**, with no Low level and no smaller model. Then paste this single-paragraph prompt. Use IntelliJ's chat, not a session in the GitHub Copilot desktop app: the debugger tools are only available in IntelliJ's Copilot Chat.

> **Presenter tip: auto-approve the debugger tools.** The **Allow Once** dropdown has no session option for debugger tools, so turn on auto-approve before you paste the prompt: click the shield icon under the chat box (its tooltip reads **Permissions: Default Approvals**), choose **Bypass Approvals**, and confirm **Enable Bypass Approvals?** if it asks. Pick **Bypass Approvals**, not **Autopilot**: Autopilot tells Copilot you aren't available to answer, so it won't wait for you to add the breakpoint condition. To make it the default for new sessions, set **Settings → GitHub Copilot → Chat → Auto Approve → Default permissions for new agent sessions** to **Bypass Approvals**. If the picker says "This permission mode is disabled by your organization.", approve each call by hand instead. Bypass Approvals also runs terminal commands and file edits without asking, so switch back to **Default Approvals** (and reset the default) right after the demo.

```
Use IntelliJ IDEA's debugger tools to find why GET /api/items/restock-summary skips Trail Mix 500g (qty 20, reorderLevel 20): set one breakpoint in PricingCalculator.needsRestock with the condition item.sku().equals("CNT-MIX-500"), debug the ItemApiTest run configuration, and when it pauses evaluate item.quantity() < item.reorderLevel() and item.quantity() <= item.reorderLevel(), then stop debugging and remove the breakpoint. Fix needsRestock, and fix the slow PricingCalculator.discountRate by parsing the price book and compiling its patterns once. Add one regression test for quantity == reorderLevel, run all tests once, and finish with a short summary of the debugger tools you used and the before and after results.
```

Unless you turned on **Bypass Approvals**, click **Allow Once** when Copilot asks to use a debugger tool (debugger tools offer only **Allow Once** or **Skip**). Watch **IntelliJ IDEA's live Debugger** pause right on line 88 of `PricingCalculator.needsRestock` with `item = Trail Mix 500g (quantity=20, reorderLevel=20)`:

> **Presenter tip: add the breakpoint condition yourself.** The breakpoint tool has no condition parameter, so Copilot sets a plain breakpoint on line 88 and asks you to add the condition `item.sku().equals("CNT-MIX-500")` by hand. Right-click the breakpoint in the gutter, choose **Condition**, paste the condition, and confirm so Copilot can carry on.
>
> **Presenter tip: with manual approvals, every Evaluate Expression needs its own Allow Once.** Copilot evaluates the two expressions several times (about six approvals in the test run), and each one waits for you. This was about 7 of the 14 minutes, so stay at the keyboard. **Bypass Approvals** (see the tip before the prompt) removes these pauses. If you approve by hand and Copilot also asks to run a terminal command (for example `git status`), choose **Allow All Commands in this Session** from the **Allow Once** dropdown.

The approval prompts use friendly names. The tools this prompt uses map to these `ide_debug_*` tools:

- **Set Breakpoint** (`ide_debug_set_breakpoint`) — sets a breakpoint in `PricingCalculator.needsRestock`; you add the condition by hand
- **Start Debugging** (`ide_debug_run`) — debugs the `ItemApiTest` run configuration and pauses on line 88 for `CNT-MIX-500`
- **Evaluate Expression** (`ide_debug_evaluate`), about 6 times — evaluates `item.quantity() < item.reorderLevel()` (`false`) and `item.quantity() <= item.reorderLevel()` (`true`) on `CNT-MIX-500`
- **Stop Debugging** (`ide_debug_stop`) and **Remove Breakpoint** (`ide_debug_remove_breakpoint`) — stop the session and clean up the breakpoint

Copilot's own summary also lists the run-configuration lookup, the session state and the stack trace (`ide_debug_list_run_configs`, `ide_debug_session_state`, `ide_debug_stack_trace`). These read-only calls did not ask for approval in the test run.

![Copilot Agent inside IntelliJ IDEA paused live on PricingCalculator.needsRestock at CNT-MIX-500](images/05-intellij-copilot-debugger.png)

> **Presenter note: timing.** With this trimmed prompt on **Copilot Fusion · Standard**, the step took about **14 minutes** with manual approvals and about **21 credits** in the test run. With **Bypass Approvals** on, it should take about **7 minutes** (an estimate, not yet timed), because about 7 of those 14 minutes were spent waiting for approvals. The original, longer prompt took about **28 minutes** on High or Standard (about 31 credits on Standard). It can take longer depending on the model and the load. For the live talk, still play the **prerecorded video** of this step instead of running it live.

What you should see after the fix:

- `needsRestock` uses `<=` instead of `<`
- `discountRate` parses the supplier price book and compiles each SKU `Pattern` once (a static `PRICE_RULES` list) instead of on every call
- One new regression test for `quantity == reorderLevel` (in the test run, `restockSummaryIncludesItemsExactlyAtReorderLevel` in `ItemApiTest`, expecting 6 items and $3,606.27)
- `GET /api/items/restock-summary` now returns **6 items** and a total of **$3,606.27**
- Re-running `ProfileDemoTest` drops runtime from **~1.2–1.7 s** down to **~0.16–0.28 s**, with all **11 tests passing**

In the test run Copilot changed **3 files**: `PricingCalculator.java`, `ItemApiTest.java` (the new regression test) and a comment in `ProfileDemoTest.java`. If Session 1's test pinned the buggy **4 items / $3,111.62**, Copilot also updates it to **6 items / $3,606.27**. The exact files and test count can vary from run to run, and Copilot's first test run may fail on its own wrong assertion before it fixes it. That is expected.

![Fixed PricingCalculator, Copilot summary, and fast ProfileDemoTest run in IntelliJ IDEA](images/06-intellij-after-fix.png)

Commit the fix, push the branch, then review and merge both PRs in the GitHub Copilot app.

---

## Reset

To throw away the branch and start again from the known-good baseline:

```bash
./reset-demo.sh
```

On Windows, run `.\reset-demo.ps1`. This is a hard reset to the `better-together-v15` tag:

```bash
git checkout main
git reset --hard better-together-v15
```

Untracked and ignored files are removed too, except `.idea/` and your local `scripts/` folder.

The scripts then also clean up after a rehearsal, so a second run does not collide with the first one. They remove this repo's GitHub Copilot app worktrees (only those under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/`, or `%USERPROFILE%\.copilot\repos\copilot-worktrees\copilot-app-intellij-demo\` on Windows) with `git worktree remove --force`, run `git worktree prune`, and delete the local branches `roryp-restock-summary*` and `roryp-item-search*`. They print what they removed. Any uncommitted work in those worktrees is lost.

Remote branches and open pull requests are **not** touched. After a rehearsal, close the pull request and delete the pushed branch in GitHub yourself, or a new run may collide with the old one.

The original Java 8 modernization starting point is still tagged `legacy-start` and is not used in this session.
