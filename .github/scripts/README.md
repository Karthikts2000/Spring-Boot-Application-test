# Documentation Sync Hooks

This folder contains the deterministic side of the documentation sync workflow.

## What is supported

The workspace supports two pieces:

1. Git hooks that detect documentation-relevant changes on commit, push, and pull or merge.
2. Automatic README sync in `pre-commit` using GitHub Copilot CLI.

The VS Code chat custom agent cannot be invoked headlessly from a git hook, but the hook can now invoke `copilot` CLI directly.

## Files

- `.github/scripts/install-doc-sync-hooks.ps1`: installs `pre-commit`, `pre-push`, and `post-merge` hooks.
- `.github/scripts/run-doc-sync-check.ps1`: detects changed files, flags possible README drift, and writes a context report.
- `.github/scripts/doc-sync-agent-prompt.md`: reusable prompt text for Copilot or Claude.
- `.github/agents/doc-sync.agent.md`: Copilot custom agent.
- `.claude/skills/doc-sync/SKILL.md`: Claude skill with the same workflow.

## Install

From the project root:

```powershell
.\.github\scripts\install-doc-sync-hooks.ps1
```

Use `-Force` if you want to replace existing hooks.

## Hook behavior

- `pre-commit`: checks staged changes. If implementation files changed but `README.md` is not staged, it runs Copilot CLI to update `README.md` automatically and stages it when changed.
- `pre-commit` fallback: if auto-sync is disabled, Copilot fails, or `README.md` has unstaged local edits, the hook reports drift and blocks the commit.
- `pre-push`: performs a validation check across the outgoing push range and fails when docs drift is detected.
- `post-merge`: writes the context report after a pull or merge, but does not fail because the merge already happened.

## Using the generated context

When a hook reports documentation drift:

```powershell
Get-Content .\run-logs\doc-sync-context.md
```

Fallback options:

- In Copilot Chat, select the `Documentation Sync` custom agent and ask it to sync docs for `run-logs/doc-sync-context.md`.
- In Claude, run `/doc-sync` and point it at `run-logs/doc-sync-context.md`.

## Bypass

If you need to bypass the check temporarily:

```powershell
$env:DOC_SYNC_BYPASS = "1"
git commit ...
```

That bypass only affects the current shell session.

## Auto-sync controls

- Disable automatic pre-commit README sync for one shell session:

```powershell
$env:DOC_SYNC_DISABLE_AUTOFIX = "1"
```

- If Copilot CLI is missing, install with:

```powershell
winget install GitHub.Copilot
```

