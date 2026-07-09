# Documentation Sync Hooks

This folder contains the deterministic side of the documentation sync workflow.

## What is supported

The workspace can support two separate pieces:

1. Git hooks that detect documentation-relevant changes on commit, push, and pull or merge.
2. Custom AI instructions that run inside Copilot or Claude to perform the actual README and Javadoc edits.

What is not supported here is a direct, headless invocation of the VS Code Copilot custom agent from a git hook. Without a separately callable model surface, a git hook cannot automatically execute the chat agent itself.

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

- `pre-commit`: checks staged changes. If implementation files changed but `README.md` did not, the hook fails and writes `run-logs/doc-sync-context.md`.
- `pre-push`: performs the same check across the outgoing push range.
- `post-merge`: writes the context report after a pull or merge, but does not fail because the merge already happened.

## Using the generated context

When a hook reports documentation drift:

```powershell
Get-Content .\run-logs\doc-sync-context.md
```

Then either:

- In Copilot Chat, select the `Documentation Sync` custom agent and ask it to sync docs for `run-logs/doc-sync-context.md`.
- In Claude, run `/doc-sync` and point it at `run-logs/doc-sync-context.md`.

## Bypass

If you need to bypass the check temporarily:

```powershell
$env:DOC_SYNC_BYPASS = "1"
git commit ...
```

That bypass only affects the current shell session.

