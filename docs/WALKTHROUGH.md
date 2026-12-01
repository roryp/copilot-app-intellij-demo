# Better Together: The GitHub Copilot App and IntelliJ IDEA

A short, stage-ready walkthrough. The app on `main` (tag `better-together-start`) already builds and all tests pass. You will add one feature, test and profile it in IntelliJ, then let Copilot fix what turns up.

**What you will learn**

- Build features with agents in the GitHub Copilot app
- Test and profile your code in IntelliJ IDEA
- Let Copilot debug with IntelliJ's tools

## Before you start

Open [roryp/legacy-java-modernize-demo](https://github.com/roryp/legacy-java-modernize-demo) in the GitHub Copilot app **and** in IntelliJ IDEA (JDK 21 or later). If you want a clean reset first:

```bash
./reset-demo.sh
```

On Windows, `.eset-demo.ps1`. Confirm the baseline is green:

```bash
./mvnw test
./mvnw spring-boot:run
```

Open http://localhost:8080. You should see eight Contoso Outdoor items. Point at two of them and leave them in mind for later:

- **Trail Mix 500g** (`CNT-MIX-500`) — quantity **20**, reorder level **20**
- **Headlamp** (`CNT-LAMP-01`) — quantity **15**, reorder level **15**

Stop the app before the Copilot app starts editing, or let it use a branch.

---

## Step 1 — Build a feature in the GitHub Copilot app

In the Copilot app, start a new agent task on this repo and paste:

```
Add a GET /api/items/restock-summary endpoint that uses the existing PricingCalculator and InventoryStore.

It should return every item that needs restocking, with sku, name, current quantity, reorder level, restock quantity, discounted unit price, and line restock cost, plus a total restock cost for the plan. Use PricingCalculator.summarize so the existing restock rules and supplier discounts stay in one place.

Add a focused test for the new endpoint, keep GET /api/items/{sku} working, and open a pull request with the changes.
```

Wait for the agent to open the PR. You do not need to merge it yet.

---

## Step 2 — Test and profile in IntelliJ IDEA

In IntelliJ, check out the PR branch (Git → Fetch, then checkout the Copilot branch, or *Get from VCS* on the PR).

1. **Run the tests.** Right-click the project → Run 'All Tests' (or `./mvnw test`). The baseline tests should still pass. If the new endpoint test only covers items clearly below their reorder level, it will pass too.

2. **Call the new endpoint.** Start the app in IntelliJ and run the *Restock summary* request in [`src/http/api.http`](../src/http/api.http) (or `curl http://localhost:8080/api/items/restock-summary`).

   You should see four items (Trail Tent, Camp Stove, Trekking Poles, Energy Bar 12-pk) and a total of **$3111.62**.

   **Trail Mix 500g and Headlamp are missing.** Both are exactly at their reorder level, and the calculator Javadoc says an item needs restocking when quantity is *at or below* the reorder level. They should be on the plan:

   | Item | Qty | Reorder | Restock qty | Discounted unit price | Line cost |
   |---|---:|---:|---:|---:|---:|
   | Trail Mix 500g | 20 | 20 | 20 | $7.64 | $152.80 |
   | Headlamp | 15 | 15 | 15 | $22.79 | $341.85 |

3. **Profile the hotspot.** Right-click [`ProfileDemoTest`](../src/test/java/com/contoso/inventory/ProfileDemoTest.java) → **More Run/Debug → Profile 'ProfileDemoTest'**. In the CPU flame graph, `PricingCalculator.discountRate` (and `Pattern.compile` / `String.matches`) should be the tall bar: the supplier price book is re-parsed and every SKU regex is compiled on every lookup.

---

## Step 3 — Debug and fix with Copilot + IntelliJ's tools

In IntelliJ's Copilot chat, paste:

```
The restock summary is wrong: Trail Mix 500g (CNT-MIX-500, qty 20, reorder 20) and Headlamp (CNT-LAMP-01, qty 15, reorder 15) are missing. The rule is that an item needs restocking when quantity is at or below its reorder level, and PricingCalculator's Javadoc already says that.

ProfileDemoTest also shows a CPU hotspot in PricingCalculator.discountRate: it re-parses the supplier price book and compiles every SKU regex on every call.

Use IntelliJ's built-in tools (run tests, inspect code, debugger) to find the root cause. Fix both the restock check and the discount-lookup hotspot, add a regression test for quantity == reorderLevel, then run the tests and confirm they all pass.
```

What you should see after the fix:

- `needsRestock` uses `<=` instead of `<`
- The discount table is parsed and compiled once (for example in a constructor or a static lookup) and reused
- A new test covers an item whose quantity equals its reorder level (Trail Mix or Headlamp)
- `GET /api/items/restock-summary` now returns **six** items and a total of **$3606.27**
- Re-profiling `ProfileDemoTest` should show `discountRate` no longer dominating the flame graph

Commit the fix, push the branch, then review and merge the PR in the Copilot app.

---

## Reset

To throw away the branch and start again from the known-good baseline:

```bash
./reset-demo.sh
```

On Windows, `.eset-demo.ps1`. This is a hard reset to the `better-together-start` tag:

```bash
git checkout main
git reset --hard better-together-start
```

The original Java 8 modernization starting point is still tagged `legacy-start` and is not used in this session.
