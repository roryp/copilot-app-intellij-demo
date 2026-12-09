# Contoso Inventory Service

A small stock-and-restock service for Contoso Outdoor stores. It is the starting point for the session **Better Together: The GitHub Copilot App and IntelliJ IDEA**.

> See the GitHub Copilot app and IntelliJ IDEA work as a team on a Java app. We build a feature with the Copilot app, then bring it into IntelliJ to test and profile it. When a bug turns up, watch Copilot drive IntelliJ's own debugger to track it down and fix it.

**You will learn**

- Build features with agents in the GitHub Copilot app
- Test and profile your code in IntelliJ IDEA
- Let Copilot debug with IntelliJ's tools

The app is deliberately small: Java 21, Spring Boot 4.2, and an in-memory inventory (no database to install). The end-to-end speaker walkthrough is in [docs/WALKTHROUGH.md](docs/WALKTHROUGH.md). To follow it you also add the repo to the GitHub Copilot desktop app (see *Before you start* in the walkthrough).

## Quick start

Pick one — you do not need a local JDK if you use Docker or Codespaces.

```bash
# Local (JDK 21 or later)
./mvnw test
./mvnw spring-boot:run

# Docker
docker build -t contoso-inventory .
docker run --rm -p 8080:8080 contoso-inventory
```

On Windows, use `.\mvnw.cmd` instead of `./mvnw`. Then open http://localhost:8080.

Or open the repo in GitHub Codespaces / a Dev Container — [`.devcontainer/devcontainer.json`](.devcontainer/devcontainer.json) provides JDK 21 and runs the tests on create.

## What's in it

Eight Contoso Outdoor items, each with an id, SKU, name, category, quantity, reorder level, and unit price.

| Call | What it does |
|---|---|
| `GET /api/items` | List the catalog |
| `GET /api/items/restock-summary` | Items needing restock, item count, and total discounted restock cost |
| `GET /api/items/{sku}` | Look up one item |
| `GET /api/version` | Java and Spring Boot versions |

[`PricingCalculator`](src/main/java/com/contoso/inventory/service/PricingCalculator.java) is the helper you will use in the demo. It knows whether an item needs restocking, how many units to order (up to twice the reorder level), and the discounted restock cost from the supplier price book. [`src/http/api.http`](src/http/api.http) is an IntelliJ HTTP Client file for exercising the API.

Items at or below their reorder level need restocking. The seeded catalog produces six restock lines totaling 3606.27, including Trail Mix 500g and Headlamp at their reorder levels. Supplier rates and regex patterns are loaded once, and the highest matching discount wins.

All baseline tests pass, including [`ProfileDemoTest`](src/test/java/com/contoso/inventory/ProfileDemoTest.java), which you will profile in IntelliJ.

## Reset to the start

The demo starting point is tagged `better-together-v18`. To throw away in-progress work and start again:

```bash
./reset-demo.sh
```

On Windows, use `.\reset-demo.ps1`. It checks out `main`, runs `git reset --hard better-together-v18`, and removes untracked and ignored files, except `.idea/` and your local `scripts/` folder.

After the hard reset, the scripts also clean up this repo's GitHub Copilot app worktrees, under `~/.copilot/repos/copilot-worktrees/copilot-app-intellij-demo/`. They remove the demo sessions' worktrees (branch names containing `-restock` or `-search`, such as `roryp-restock-summary-endpoint` or `roryp-items-search-endpoint`) even if they have uncommitted changes, and any other worktree there that holds nothing: no changes and no commits that `main` doesn't have. Worktrees with other work in them are kept, and so is any worktree a program has open, such as the one the GitHub Copilot app keeps ready for its next session. The scripts then delete the local `*-restock*` and `*-search*` branches, except any that are checked out in a worktree they kept, and print what they did. Remote branches and open pull requests are not touched: close them in GitHub.

The original Java 8 modernization starting point is still tagged `legacy-start` and is left untouched.
