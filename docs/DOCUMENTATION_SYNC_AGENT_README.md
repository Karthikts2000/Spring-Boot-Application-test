# Documentation Sync Agent - Team Explainer

This document is a short, presentation-friendly explanation of our Documentation Sync Agent.

## 1) What this agent is

The Documentation Sync Agent is an automation assistant in this repository that keeps implementation and documentation aligned.

In practical terms, it helps ensure that when code or configuration changes, the related documentation (mainly the root README and relevant Javadocs) is reviewed and updated when needed.

It works with:
- Git hooks (pre-commit, pre-push, post-merge)
- A sync orchestrator script
- Copilot-based review and update logic
- Context/report logs under `run-logs/`

## 2) Why we implemented it

We implemented this agent to solve a common problem: documentation drift.

Before this flow, teams could easily change ports, APIs, scripts, or behavior in code without updating docs in the same change. That caused:
- Incorrect setup instructions
- Confusion during onboarding
- Extra PR review comments about missing doc updates
- Operational mistakes caused by stale information

Business/engineering value:
- Keeps code and docs consistent in one workflow
- Reduces manual follow-up work
- Improves trust in the root README as a source of truth
- Makes reviews faster and cleaner

## 3) How it works (architecture flow)

### High-level flow

1. Developer changes code/config and stages files.
2. Developer runs `git commit`.
3. `pre-commit` hook triggers documentation sync check.
4. The orchestrator script inspects changed files.
5. If changes are docs-relevant, it generates context in `run-logs/doc-sync-context.md`.
6. Copilot-based logic evaluates whether README/Javadocs need updates.
7. If required, documentation is updated and staged.
8. Commit completes with synchronized implementation + documentation.

### Simple flow diagram

```text
Code/config change
      |
      v
git commit
      |
      v
pre-commit hook
      |
      v
run-doc-sync-check.ps1
      |
      +--> no docs impact -> continue commit
      |
      +--> docs impact detected
               |
               v
      build doc-sync-context.md
               |
               v
      Copilot evaluates changes
               |
      +--------+--------+
      |                 |
      v                 v
No update needed    Update needed
      |                 |
      v                 v
continue commit     update + stage docs
                          |
                          v
                    continue commit
```

## 4) Key components in this repository

- Hook installer:
  - `.github/scripts/install-doc-sync-hooks.ps1`
- Hook orchestrator:
  - `.github/scripts/run-doc-sync-check.ps1`
- Runtime context log:
  - `run-logs/doc-sync-context.md`
- Runtime report log:
  - `run-logs/doc-sync-report.md`
- Manual fallback agent:
  - `.github/agents/doc-sync.agent.md`

## 5) What kinds of changes trigger doc checks

Typical documentation-relevant changes include:
- Java source changes affecting public behavior/API
- `application.yml` / `application.properties` changes (especially `server.port`)
- `docker-compose.yml` or Dockerfile changes
- Build/runtime script changes
- `pom.xml` changes with user-visible impact

## 6) Example to explain to the team

Example: employee-service port changes from `9082` to `7082`.

What happens:
1. Change is committed.
2. Hook detects docs-relevant config update.
3. Context file is generated from git diff.
4. Agent checks whether README service/port references are still correct.
5. If needed, README is updated/staged automatically.
6. Commit includes both implementation and docs alignment.

Outcome: no stale port information left behind.

## 7) How to use it daily

Normal developer flow:
1. Make change.
2. `git add ...`
3. `git commit -m "..."`
4. Let hook/agent handle doc sync automatically.

Manual fallback in VS Code:
1. Open Copilot Chat.
2. Select the `Documentation Sync` agent.
3. Run prompt like: `sync docs for run-logs/doc-sync-context.md`.

## 8) Talking points for your presentation

- "This is not just a chatbot; it is part of our commit workflow."
- "It protects us from stale docs by checking changes before commit completes."
- "It keeps docs and code atomic in the same commit."
- "It improves onboarding and operational reliability."
- "It reduces review churn caused by missing README updates."

## 9) Limits and guardrails

- It only updates docs when changes actually affect documented behavior/configuration.
- It is intentionally minimal: no full README rewrites.
- Emergency bypass is possible (for exceptional cases), but standard flow should remain enabled.

## 10) One-line summary

The Documentation Sync Agent is our quality gate for documentation: it ensures implementation changes and documentation changes move together, automatically and consistently.
