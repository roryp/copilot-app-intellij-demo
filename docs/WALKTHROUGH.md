# Better Together: The GitHub Copilot App and IntelliJ IDEA

A short, stage-ready walkthrough. The app on `main` (tag `better-together-v4`) already builds and all tests pass. You will enable IntelliJ IDEA's built-in **MCP Server**, add a feature in the **GitHub Copilot app**, test and profile it in **IntelliJ IDEA**, then let the **GitHub Copilot app** drive IntelliJ IDEA's live debugger over MCP to track down and fix two bugs.

**What you will learn**

- Connect the GitHub Copilot app to [IntelliJ IDEA's built-in MCP Server](https://www.jetbrains.com/help/idea/mcp-server.html)
- Build features with agents in the GitHub Copilot app
- Test and profile your code in IntelliJ IDEA
- Let the GitHub Copilot app debug live inside IntelliJ IDEA using MCP debugger tools (`xdebug_*`)

## Before you start

### 1. Enable IntelliJ IDEA's built-in MCP Server (one-time setup)

Open [roryp/legacy-java-modernize-demo](https://github.com/roryp/legacy-java-modernize-demo) in **IntelliJ IDEA Ultimate** (2025.2+ / 2026.3, JDK 21 or later, with the bundled **MCP Server** plugin enabled):

1. Open **Settings → AI → MCP Server** (`Ctrl+Alt+S` / `Cmd+,`).
2. Check **Enable MCP Server** and click **Enable** on the confirmation dialog (default port `64342`, Streamable HTTP endpoint `http://127.0.0.1:64342/stream`).
3. Under **Clients Auto-Configuration → GitHub Copilot CLI**, open the dropdown next to **Auto-Configure** and pick **Configure with Streamable HTTP transport**. This writes `~/.copilot/mcp-config.json`, which both the GitHub Copilot CLI and the **GitHub Copilot desktop app** load automatically:

   ```json
   {
     "mcpServers": {
       "idea": {
         "url": "http://127.0.0.1:64342/stream",
         "type": "http"
       }
     }
   }
   ```

4. Under **Command execution**, check **Run shell commands or run configurations without confirmation (brave mode)** so live stage demos don't stall on per-call popups.
5. Click **Apply** and **OK**, then restart the **GitHub Copilot desktop app** if it was already open so it connects to the `idea` MCP server (exposing IntelliJ's `idea-xdebug_*`, `idea-get_run_configurations`, `idea-execute_run_configuration`, and code-insight tools).

![Enabling IntelliJ IDEA's built-in MCP Server and auto-configuring GitHub Copilot](images/00-intellij-mcp-server-setup.png)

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

Stop the app before the Copilot app starts editing, or let it use its own worktree branch.

---

## Step 1 — Build a feature in the GitHub Copilot app

In the **GitHub Copilot app**, start a new session on `legacy-java-modernize-demo` (confirm the composer is empty) and paste this single-paragraph prompt:

```
Add a GET /api/items/restock-summary endpoint that returns the items where PricingCalculator.needsRestock(item) is true, along with itemCount and totalEstimatedRestockCost (calculated using PricingCalculator.estimatedRestockCost for each item), plus a Spring Boot test that verifies the endpoint returns HTTP 200 and a positive total.
```

![Step 1 completed in the GitHub Copilot app](images/02-copilot-app-step1.png)

Wait for the agent to finish implementing and running the tests (about 1–2 minutes including the built-in review pass), then click **Create PR** (you do not need to merge it yet).

![Pull request opened by the GitHub Copilot app](images/03-copilot-app-step1-pr.png)

---

## Step 2 — Test and profile in IntelliJ IDEA

The GitHub Copilot app checks out its branch in a local git worktree (under `~/.copilot/repos/copilot-worktrees/legacy-java-modernize-demo/...`), so running `git checkout <branch>` in your main clone will fail with a worktree-lock error. Instead, **open the Copilot app's worktree folder directly in IntelliJ IDEA** (choosing **This Window** so IntelliJ's MCP Server targets the worktree unambiguously).

1. **Run `ItemApiTest` once in IntelliJ.** Open `ItemApiTest.java` and click the green gutter icon to run it. This confirms the baseline tests pass **and** creates a saved `ItemApiTest` JUnit run configuration that IntelliJ's MCP Server (`idea-xdebug_start_debugger_session`) can launch directly in Step 3.

2. **Call the new endpoint.** Start the app in IntelliJ and run the *Restock summary* request in [`src/http/api.http`](../src/http/api.http) (or `curl http://localhost:8080/api/items/restock-summary`).

   You should see **four** items (Trail Tent, Camp Stove, Trekking Poles, Energy Bar 12-pk) and a total of **$3,111.62**.

   **Trail Mix 500g and Headlamp are missing.** Both are exactly at their reorder level, and `PricingCalculator.needsRestock` Javadoc says an item needs restocking when quantity is *at or below* its reorder level. They should be on the plan:

   | Item | Qty | Reorder | Restock qty | Discounted unit price | Line cost |
   |---|---:|---:|---:|---:|---:|
   | Trail Mix 500g | 20 | 20 | 20 | $7.64 | $152.80 |
   | Headlamp | 15 | 15 | 15 | $22.79 | $341.85 |

3. **Profile the hotspot.** Right-click [`ProfileDemoTest`](../src/test/java/com/contoso/inventory/ProfileDemoTest.java) → **More Run/Debug → Profile 'ProfileDemoTest'**. In the CPU flame graph, `PricingCalculator.discountRate` (and `Pattern.compile` / `String.matches`) is the tall bar: the supplier price book is re-parsed and every SKU regex is compiled on every lookup. *(Fallback if Profiler isn't available: a plain run of `ProfileDemoTest` takes ~1.4–3.8s before the fix and drops to ~0.2–0.3s after.)*

![ProfileDemoTest baseline run in IntelliJ IDEA before the fix](images/04-intellij-step2-baseline.png)

---

## Step 3 — Debug and fix from the GitHub Copilot app using IntelliJ IDEA's MCP Server

Keep the worktree project open in **IntelliJ IDEA**, switch back to the **GitHub Copilot desktop app** (same session), and paste this single-paragraph prompt:

```
Use the IntelliJ IDEA MCP Server (idea) debugger tools on the project open in IntelliJ IDEA to debug two issues: first, GET /api/items/restock-summary returns only 4 items ($3,111.62) and skips Trail Mix 500g (qty 20, reorderLevel 20) and Headlamp (qty 15, reorderLevel 15) - set a breakpoint in PricingCalculator.needsRestock using idea-xdebug_set_breakpoints, start a debug session in IntelliJ IDEA with idea-xdebug_start_debugger_session, inspect the runtime frame values, and fix the bug; second, PricingCalculator.discountRate is slow under load in ProfileDemoTest - fix the performance hotspot too. Add a regression test for boundary items where quantity == reorderLevel, verify all tests pass, and list which idea MCP tools you used along with the before and after results.
```

Watch **IntelliJ IDEA's Debugger tool window** light up live while the **GitHub Copilot app** drives it over MCP (`http://127.0.0.1:64342/stream`):

- `idea-get_run_configurations` & `idea-execute_run_configuration` — discovers and runs the IntelliJ test configuration
- `idea-xdebug_set_breakpoints` & `idea-xdebug_list_breakpoints` — sets a breakpoint inside `PricingCalculator.needsRestock`
- `idea-xdebug_start_debugger_session` & `idea-xdebug_control_session` — launches the live JVM debugger in IntelliJ and steps/resumes until the breakpoint hits
- `idea-xdebug_get_stack`, `idea-xdebug_get_frame_values`, & `idea-xdebug_evaluate_expression` — pauses on Trail Mix (`20 / 20`), evaluates `quantity < reorderLevel` (`false`) vs `quantity <= reorderLevel` (`true`)
- `idea-xdebug_remove_breakpoints` — cleans up the breakpoint once verified

![GitHub Copilot desktop app driving IntelliJ IDEA's MCP Server debugger](images/05-copilot-app-mcp-debugging.png)

What you should see after the fix (about 3–5 minutes):

- `needsRestock` uses `<=` instead of `<`
- `discountRate` parses the supplier price book and compiles each SKU `Pattern` once at class load (`DISCOUNT_RULES`) instead of on every call
- New boundary regression tests cover Trail Mix 500g (`20 / 20`) and Headlamp (`15 / 15`)
- `GET /api/items/restock-summary` now returns **6 items** and a total of **$3,606.27**
- Re-running or re-profiling `ProfileDemoTest` drops runtime by ~5× (from ~1.36–1.59s down to ~0.27–0.30s)

![Fixed PricingCalculator and fast ProfileDemoTest re-run in IntelliJ IDEA](images/06-intellij-after-mcp-fix.png)

Commit the fix, push the branch, then review and merge the PR in the Copilot app.

---

## Reset

To throw away the branch and start again from the known-good baseline:

```bash
./reset-demo.sh
```

On Windows, run `.\reset-demo.ps1`. This is a hard reset to the `better-together-v4` tag:

```bash
git checkout main
git reset --hard better-together-v4
```

The original Java 8 modernization starting point is still tagged `legacy-start` and is not used in this session.
