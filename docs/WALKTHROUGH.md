# Better Together: The GitHub Copilot App and IntelliJ IDEA

A short, stage-ready walkthrough. The app on `main` (tag `better-together-v9`) already builds and all tests pass. See the GitHub Copilot app and IntelliJ IDEA work as a team on a Java app: kick off **two concurrent agent changes** in the Copilot app, bring the feature into IntelliJ IDEA to test and profile it, then watch Copilot inside IntelliJ drive IntelliJ's debugger to track down and fix two bugs live.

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

---

## Step 1 — Build two features concurrently in the GitHub Copilot app

In the **GitHub Copilot desktop app**, show concurrency by launching **two agent sessions back-to-back** on `copilot-app-intellij-demo` without waiting for the first one to finish (each runs in its own isolated git worktree):

1. Click **+ New**, confirm the repo is `copilot-app-intellij-demo`, and submit **Session 1** (the main feature you will bring into IntelliJ):

   ```
   Add a GET /api/items/restock-summary endpoint that returns the items where PricingCalculator.needsRestock(item) is true, along with itemCount and totalRestockCost (calculated using PricingCalculator.restockCost for each item), plus a Spring Boot test in ItemApiTest that verifies the endpoint returns HTTP 200 and a positive total.
   ```

2. Immediately click **+ New** again and submit **Session 2** in parallel while Session 1 is still running:

   ```
   Add a GET /api/items/search?q= endpoint that does a case-insensitive substring search across SKU, name, and category and returns matching items sorted by SKU, plus a focused Spring Boot test.
   ```

![Two concurrent agent sessions running side-by-side in the GitHub Copilot app](images/02-copilot-app-concurrent-agents.png)

Both sessions run simultaneously in separate worktrees (`roryp-restock-summary` and `roryp-item-search`) and finish in ~1–2 minutes with passing tests and an automated review pass. Click **Create PR** on Session 1 (you do not need to merge it yet).

![Pull request opened by the GitHub Copilot app](images/03-copilot-app-step1-pr.png)

---

## Step 2 — Test and profile in IntelliJ IDEA

The GitHub Copilot app checks out each session's branch in a local git worktree (under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/...`), so running `git checkout <branch>` in your main clone will fail with a worktree-lock error. Instead, **open Session 1's worktree folder (`roryp-restock-summary`) directly in IntelliJ IDEA** (choosing **This Window**).

1. **Run `ItemApiTest` once in IntelliJ.** Open `ItemApiTest.java` and click the green gutter icon to run it. This confirms the baseline tests pass **and** creates a saved `ItemApiTest` JUnit run configuration that Copilot's debugger tools can launch in Step 3.

2. **Call the new endpoint.** Start the app in IntelliJ and run the *Restock summary* request in [`src/http/api.http`](../src/http/api.http) (or `curl http://localhost:8080/api/items/restock-summary`).

   You should see **four** items (Trail Tent, Camp Stove, Trekking Poles, Energy Bar 12-pk) and a total of **$3,111.62**.

   **Trail Mix 500g and Headlamp are missing.** Both are exactly at their reorder level, and `PricingCalculator.needsRestock` Javadoc says an item needs restocking when quantity is *at or below* its reorder level. They should be on the plan:

   | Item | Qty | Reorder | Restock qty | Discounted unit price | Line cost |
   |---|---:|---:|---:|---:|---:|
   | Trail Mix 500g | 20 | 20 | 20 | $7.64 | $152.80 |
   | Headlamp | 15 | 15 | 15 | $22.79 | $341.85 |

3. **Profile the hotspot.** Right-click [`ProfileDemoTest`](../src/test/java/com/contoso/inventory/ProfileDemoTest.java) → **More Run/Debug → Profile 'ProfileDemoTest'**. In the CPU flame graph, `PricingCalculator.discountRate` (and `Pattern.compile` / `String.matches`) is the tall bar: the supplier price book is re-parsed and every SKU regex is compiled on every lookup. *(Fallback if Profiler isn't available: a plain run of `ProfileDemoTest` takes ~1.2–3.8s before the fix and drops to ~0.16–0.19s after.)*

![ProfileDemoTest baseline run in IntelliJ IDEA before the fix](images/04-intellij-step2-baseline.png)

---

## Step 3 — Debug and fix live in IntelliJ IDEA with Copilot and IntelliJ's debugger

Stay inside **IntelliJ IDEA**, open **GitHub Copilot Chat** in **Agent** mode in the open project (not in a Copilot worktree session, where the debugger tools aren't available), and paste this single-paragraph prompt:

```
Use IntelliJ IDEA's built-in debugger tools to debug two issues: first, GET /api/items/restock-summary returns only 4 items ($3,111.62) and skips Trail Mix 500g (qty 20, reorderLevel 20) and Headlamp (qty 15, reorderLevel 15) - set a breakpoint in PricingCalculator.needsRestock, start a debug session on ItemApiTest, inspect the runtime values, and fix the bug; second, PricingCalculator.discountRate is slow under load in ProfileDemoTest - fix the performance hotspot too. Add a regression test for boundary items where quantity == reorderLevel, run all tests to confirm they pass, and list which IntelliJ debugger tools you used along with before and after results.
```

Click **Allow Once** or **Allow All** when prompted for debugger tool calls, and watch **IntelliJ IDEA's live Debugger** pause right on line 88 of `PricingCalculator.needsRestock` with `item = Trail Mix 500g (quantity=20, reorderLevel=20)`:

- `ide_debug_list_run_configs` & `ide_debug_set_breakpoint` — finds `ItemApiTest` and sets a breakpoint in `PricingCalculator.needsRestock`
- `ide_debug_run`, `ide_debug_session_state`, & `ide_debug_stack_trace` — launches the live JVM debug session and pauses on each item
- `ide_debug_evaluate` — evaluates `item.quantity() < item.reorderLevel()` (`false`) vs `<=` (`true`) on `CNT-MIX-500`
- `ide_debug_resume`, `ide_debug_stop`, & `ide_debug_remove_breakpoint` — steps through, stops the session, and cleans up the breakpoint

![Copilot Agent inside IntelliJ IDEA paused live on PricingCalculator.needsRestock at CNT-MIX-500](images/05-intellij-copilot-debugger.png)

What you should see after the fix (about 3–5 minutes):

- `needsRestock` uses `<=` instead of `<`
- `discountRate` parses the supplier price book and compiles each SKU `Pattern` once (`PRICE_RULES`) instead of on every call
- New boundary regression tests in `PricingCalculatorTest` cover `quantity == reorderLevel`, one above, and discount precedence
- `GET /api/items/restock-summary` now returns **6 items** and a total of **$3,606.27**
- Re-running or re-profiling `ProfileDemoTest` drops runtime from **~1.23 s** down to **~0.16–0.19 s** (~7× faster), with all **14 tests passing**

![Fixed PricingCalculator, Copilot summary, and fast ProfileDemoTest run in IntelliJ IDEA](images/06-intellij-after-fix.png)

Commit the fix, push the branch, then review and merge both PRs in the GitHub Copilot app.

---

## Reset

To throw away the branch and start again from the known-good baseline:

```bash
./reset-demo.sh
```

On Windows, run `.\reset-demo.ps1`. This is a hard reset to the `better-together-v9` tag:

```bash
git checkout main
git reset --hard better-together-v9
```

The original Java 8 modernization starting point is still tagged `legacy-start` and is not used in this session.
