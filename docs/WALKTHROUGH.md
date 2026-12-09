# Better Together: The GitHub Copilot App and IntelliJ IDEA

A short, stage-ready walkthrough. The app on `main` (tag `better-together-v19`) already builds and all tests pass. See the GitHub Copilot app and IntelliJ IDEA work as a team on a Java app: kick off **two concurrent agent changes** in the Copilot app, bring the feature into IntelliJ IDEA to test and profile it, then watch Copilot inside IntelliJ drive IntelliJ's debugger to track down and fix two bugs live.

**What you will learn**

- Build features with agents in the GitHub Copilot app (including concurrent sessions)
- Test and profile your code in IntelliJ IDEA
- Debug and fix bugs with Copilot driving IntelliJ's debugger

## Before you start

### 1. Open the repo in IntelliJ IDEA

Open [roryp/copilot-app-intellij-demo](https://github.com/roryp/copilot-app-intellij-demo) in **IntelliJ IDEA Ultimate** 2026.3 (JDK 21 or later) with an up-to-date **GitHub Copilot** plugin. Copilot's **Agent** mode comes with built-in debugger tools (`ide_debug_*`) that drive IntelliJ IDEA's own debugger, so there is nothing else to set up for them. Sign IntelliJ IDEA in to GitHub (**Settings → Version Control → GitHub**), so it shows Session 1's pull request in Step 2 and can push the fix in Step 3 without a sign-in prompt.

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

Skip this if `copilot-app-intellij-demo` is already in the repository list of the **GitHub Copilot desktop app**.

1. Select **+ New**.
2. Select the workspace chip under the prompt box, then **Add local folder or repository**, and choose your local clone of `copilot-app-intellij-demo`.
3. If the app asks **Trust this repository?** (it can appear again the first time a session starts in a new worktree), trust it.

---

## Step 1 — Build two features concurrently in the GitHub Copilot app

In the **GitHub Copilot desktop app**, show concurrency by launching **two agent sessions back-to-back** on `copilot-app-intellij-demo` without waiting for the first one to finish (each runs in its own isolated git worktree):

1. Select **+ New** and check that the chips under the prompt box show `copilot-app-intellij-demo` and a worktree chip, **Worktree main** or **New worktree** (either means the session gets its own worktree), before you submit. The workspace chip starts on the last workspace you used (for example an older copy such as `legacy-java-modernize-demo`), so if it shows another one, select it and choose `copilot-app-intellij-demo`. Then submit **Session 1** (the main feature you will bring into IntelliJ):

   ```
   Add a GET /api/items/restock-summary endpoint that returns the items where PricingCalculator.needsRestock(item) is true, along with itemCount and totalRestockCost (calculated using PricingCalculator.restockCost for each item), plus a Spring Boot test in ItemApiTest that verifies the endpoint returns HTTP 200 and a positive total.
   ```

2. Immediately select **+ New** again, check that the workspace chip still reads `copilot-app-intellij-demo`, and submit **Session 2** in parallel while Session 1 is still running:

   ```
   Add a GET /api/items/search?q= endpoint that does a case-insensitive substring search across SKU, name, and category and returns matching items sorted by SKU, plus a focused Spring Boot test.
   ```

![Two concurrent agent sessions running side-by-side in the GitHub Copilot app](images/02-copilot-app-concurrent-agents.png)

Both sessions run simultaneously, each in its own git worktree, and finish in ~1–3 minutes with passing tests and an automated review pass. The app gives each worktree **folder** a random name (for example `roryp-congenial-happiness` and `roryp-psychic-train`) and puts the session on a **branch** named after the task (for example `roryp-restock-summary-endpoint` and `roryp-item-search` or `roryp-items-search-endpoint`). Exact names vary from run to run. Click **Create PR** on Session 1 (you do not need to merge it yet). This pushes the Session 1 branch to GitHub and opens a pull request on this repo.

![Pull request opened by the GitHub Copilot app](images/03-copilot-app-step1-pr.png)

---

## Step 2 — Test and profile in IntelliJ IDEA

The GitHub Copilot app checks out each session's branch in a local git worktree (under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/...`), so running `git checkout <branch>` in your main clone will fail with a worktree-lock error. Instead, **open the worktree straight from Session 1**: in the session's header, select the arrow beside the IntelliJ IDEA icon, then **IntelliJ IDEA** under **Open in...**. The worktree opens in a new IntelliJ IDEA window, and its branch widget shows the pull request and Session 1's branch (for example **#12 on roryp-restock-summary-endpoint**). If **Open in...** doesn't list IntelliJ IDEA (as on Linux), select **File → Open** in IntelliJ IDEA, open the worktree folder, and choose **New Window** if asked: the session's **Worktree ready** line shows its name. You will use this same window in Step 3.

1. **Run `ItemApiTest` once in IntelliJ.** Open `ItemApiTest.java` and click the green gutter icon to run it (the icon itself: a click on the line number beside it sets a breakpoint). This confirms the baseline tests pass **and** creates a saved `ItemApiTest` JUnit run configuration that Copilot's debugger tools can launch in Step 3.

2. **Call the new endpoint.** Start the app in IntelliJ and run the *Restock summary* request in [`src/http/api.http`](../src/http/api.http) (or `curl http://localhost:8080/api/items/restock-summary`).

   You should see **four** items (Trail Tent, Camp Stove, Trekking Poles, Energy Bar 12-pk) and a total of **$3,111.62**. In IntelliJ's **Services** tool window the response opens at its end, so scroll up to see the items.

   **Trail Mix 500g and Headlamp are missing.** Both are exactly at their reorder level, and `PricingCalculator.needsRestock` Javadoc says an item needs restocking when quantity is *at or below* its reorder level. They should be on the plan:

   | Item | Qty | Reorder | Restock qty | Discounted unit price | Line cost |
   |---|---:|---:|---:|---:|---:|
   | Trail Mix 500g | 20 | 20 | 20 | $7.64 | $152.80 |
   | Headlamp | 15 | 15 | 15 | $22.79 | $341.85 |

3. **Profile the hotspot.** Click the green run icon next to `class` [`ProfileDemoTest`](../src/test/java/com/contoso/inventory/ProfileDemoTest.java) (or right-click it → **More Run/Debug**) → **Profile 'ProfileDemoTest' with 'IntelliJ Profiler'**. When the run finishes, click **Show Results**. In the CPU flame graph, `PricingCalculator.discountRate` (with `String.matches` and `String.split` on top of it) is the widest bar: the supplier price book is re-parsed and every SKU regex is compiled on every lookup. *(Fallback if Profiler isn't available: a plain run of `ProfileDemoTest` takes about 1–1.2 s before the fix and drops to about 0.2–0.3 s after.)*

![IntelliJ Profiler flame graph for ProfileDemoTest, with PricingCalculator.discountRate as the widest bar](images/09-intellij-profiler-flame-graph.png)

---

## Step 3 — Debug and fix live in IntelliJ IDEA with Copilot and IntelliJ's debugger

Stay inside **IntelliJ IDEA**, in the window you opened in Step 2 (Session 1's worktree), with the app still running. Use IntelliJ's own **GitHub Copilot Chat**, not a session in the GitHub Copilot desktop app: the debugger tools are only available in IntelliJ's Copilot Chat.

1. **Turn on auto-approve.** Set **Settings → GitHub Copilot → Chat → Auto Approve → Default permissions for new agent sessions** to **Bypass Approvals**, confirm if IntelliJ asks, and select **OK**, so Copilot runs the debugger tools without stopping for an approval each time.
2. **Start a new chat.** Open the **GitHub Copilot Chat** tool window, point at its **Chat** tab bar, and select **+ New Chat** when it appears. Check that the mode picker reads **Agent**, and that the last icon in the row under the chat box, after **This computer**, **Copilot** and **Workspace**, is a warning triangle rather than a shield: that shows Bypass Approvals is on. Set the model to **Copilot Fusion · Standard**, because a new chat can start on **High**. Standard is the lowest reasoning level IntelliJ's model picker offers: it lists only Copilot Fusion with **Standard**, **High** or **Max**, with no Low level and no smaller model.
3. **Paste this single-paragraph prompt** and send it:

   ```
   Use IntelliJ IDEA's debugger tools to find why GET /api/items/restock-summary skips Trail Mix 500g (qty 20, reorderLevel 20): set one breakpoint on the return line of PricingCalculator.needsRestock and debug the ItemApiTest run configuration. Each time it pauses, evaluate item.sku() and resume until it is CNT-MIX-500, then evaluate item.quantity() < item.reorderLevel() and item.quantity() <= item.reorderLevel(), stop debugging and remove the breakpoint. Fix needsRestock, and fix the slow PricingCalculator.discountRate by parsing the price book and compiling its patterns once. Add one regression test for quantity == reorderLevel, run all tests once, and finish with a short summary of the debugger tools you used and the before and after results.
   ```

> **Presenter tip: approvals.** Bypass Approvals also runs terminal commands and file edits without asking, so set the default back to **Default Approvals** right after the demo. If the picker says "This permission mode is disabled by your organization.", approve each call by hand instead: debugger tools offer only **Allow Once** or **Skip**, and if Copilot asks to run a terminal command, choose **Allow All Commands in this Session** from the **Allow Once** dropdown.

Watch **IntelliJ IDEA's live debugger**. Copilot sets a breakpoint on line 88, the return line of `PricingCalculator.needsRestock`, and debugs `ItemApiTest`. The debugger pauses on several items in turn: at each pause Copilot evaluates `item.sku()` and resumes, until it reaches `CNT-MIX-500`. There IntelliJ shows the live values inline (`item: "Item[id=4, sku=CNT-MIX-500, ...`, and `= false` beside the comparison), and Copilot evaluates both comparisons: `item.quantity() < item.reorderLevel()` is `false`, but `item.quantity() <= item.reorderLevel()` is `true`. Each pause lasts only a few seconds.

In the chat, the calls fold into a row that lists the steps, such as **Ran 1 command, read 5 files, searched 5 times, 23 other steps** (it can end in **1 failed** when one call fails; Copilot carries on): expand it to see each call. Copilot's message after it reports the two results. These are the `ide_debug_*` tools the prompt uses:

- **Set Breakpoint** (`ide_debug_set_breakpoint`) — sets a breakpoint on the return line of `PricingCalculator.needsRestock`
- **Start Debugging** (`ide_debug_run`) — debugs the `ItemApiTest` run configuration
- **Evaluate Expression** (`ide_debug_evaluate`) — evaluates `item.sku()` at each pause, then `item.quantity() < item.reorderLevel()` (`false`) and `item.quantity() <= item.reorderLevel()` (`true`) on `CNT-MIX-500`
- **Resume** (`ide_debug_resume`) — carries on after each pause until the debugger reaches `CNT-MIX-500`
- **Stop Debugging** (`ide_debug_stop`) and **Remove Breakpoint** (`ide_debug_remove_breakpoint`) — stop the session and clean up the breakpoint

Copilot's own summary can also list the session state, the stack trace and the run-configuration lookup (`ide_debug_session_state`, `ide_debug_stack_trace`, `ide_debug_list_run_configs`). These calls only read the debugger's state.

![Copilot Agent inside IntelliJ IDEA paused live on PricingCalculator.needsRestock at CNT-MIX-500](images/05-intellij-copilot-debugger.png)

*Captured in an earlier run with manual approvals, so an **Allow Once** card is showing.*

> **Presenter note: timing.** With this prompt, **Bypass Approvals** and **Copilot Fusion · Standard**, the step took about **2–3 minutes** and **19 to 31 credits** in the test runs. It can take longer depending on the model and the load. For a live talk, a **prerecorded video** of this step is the safe option.

What you should see after the fix:

- `needsRestock` uses `<=` instead of `<`
- `discountRate` parses the supplier price book and compiles each SKU `Pattern` once, in a static rule list such as `PRICE_RULES` or `DISCOUNT_RULES` (the name varies), instead of on every call
- One new regression test for `quantity == reorderLevel` (in the test runs, in `ItemApiTest` or in `PricingCalculatorTest`)
- `GET /api/items/restock-summary` now returns **6 items** and a total of **$3,606.27**, once you rerun the app
- Re-running `ProfileDemoTest` drops runtime from about **1 s** down to about **0.2–0.3 s**, with all **11 tests passing**

In the test runs Copilot changed 2 to 4 files: `PricingCalculator.java` and the test class with the new regression test, sometimes a comment in `ProfileDemoTest.java`, and Session 1's test in `ItemApiTest.java` if it pinned the buggy **4 items / $3,111.62** (Copilot updates it to **6 items / $3,606.27**). The exact files and test count can vary from run to run, and Copilot's first test run may fail on its own wrong assertion before it fixes it. That is expected. Review the changed files and select **Keep All**.

![Fixed PricingCalculator, Copilot summary, and fast ProfileDemoTest run in IntelliJ IDEA](images/06-intellij-after-fix.png)

*From an earlier run with an older prompt, so its summary mentions a breakpoint condition added by hand.*

To check the fix in the running app, open the **Run** tool window, select the **InventoryApplication** tab and select **Rerun**, and wait for a new `Started InventoryApplication` line. If none appears, the old app is still running: select the red **Stop** button, wait for **Process finished**, and select **Rerun** again. Then run the *Restock summary* request in `api.http` again.

Commit the fix and push it to Session 1's branch: in the **Commit** tool window, select the **Changes** checkbox, enter a message, then select **Commit and Push...** and **Push**. In the GitHub Copilot app, Session 1's **View PR** → **Commits** shows the fix on top of the agent's commit, ready to review and merge. To merge the search endpoint too, select **Create PR** on Session 2.

---

## Reset

To throw away the branch and start again from the known-good baseline:

```bash
./reset-demo.sh
```

On Windows, run `.\reset-demo.ps1`. This is a hard reset to the `better-together-v19` tag:

```bash
git checkout main
git reset --hard better-together-v19
```

Untracked and ignored files are removed too, except `.idea/` and your local `scripts/` folder.

The scripts then also clean up after a rehearsal, so a second run does not collide with the first one. They look only at this repo's GitHub Copilot app worktrees, under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/` (`%USERPROFILE%\.copilot\repos\copilot-worktrees\copilot-app-intellij-demo\` on Windows):

- A demo session's worktree (its branch name contains `-restock` or `-search`, such as `roryp-restock-summary-endpoint` or `roryp-items-search-endpoint`) is removed with `git worktree remove --force`, so any uncommitted work in it is lost.
- Any other worktree there is removed only if it holds nothing: no uncommitted changes and no commits that `main` doesn't have, like the ones the app creates ahead of time.
- Worktrees with other work in them, such as an unrelated session's, are kept, and the scripts say which ones.
- A worktree that a program has open is kept too, so the scripts never leave it half deleted. That includes the one the GitHub Copilot app keeps ready for its next session, and a demo worktree still open in IntelliJ IDEA: close its window and run the reset again.

Then the scripts run `git worktree prune`, delete the local `*-restock*` and `*-search*` branches (except any checked out in a worktree they kept), and print what they did.

Remote branches and open pull requests are **not** touched. After a rehearsal, close the pull request and delete the pushed branch in GitHub yourself, or a new run may collide with the old one. In the GitHub Copilot app, archive the rehearsal's sessions too (right-click a session, then **Archive**), so the sidebar shows only the new run.

The original Java 8 modernization starting point is still tagged `legacy-start` and is not used in this session.
