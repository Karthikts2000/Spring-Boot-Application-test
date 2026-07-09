# Auto-Documentation Sync Workflow Guide

## Overview

This document explains how the automatic documentation synchronization system works, why we implemented it, and how to use it.

---

## The Problem We Solved

**Original Requirement:**
> When users commit/push code, automatically update README.md if implementation changes require documentation updates.

**The Challenge:**
- VS Code Copilot Chat agents cannot be invoked headlessly from git hooks
- Need a solution that works without external API keys
- Must sync docs automatically on every commit

---

## The Solution: Git Hooks + Copilot CLI

We built a hybrid system that combines:
- **Git Hooks**: Scripts that intercept git operations (commit, push, pull)
- **GitHub Copilot CLI**: Local command-line tool that reviews code changes
- **Automated Staging**: README.md changes are auto-staged if needed

---

## How It Works: The Flow

### Simple Visual Flow

```
You make code changes
        ↓
git add <files>
        ↓
git commit -m "message"
        ↓
PRE-COMMIT HOOK RUNS
  ├─ Detects implementation changes
  ├─ Creates context file with change summary
  ├─ Invokes Copilot CLI
  ├─ Copilot reviews: does README need updates?
  ├─ If YES: auto-updates + auto-stages README.md
  └─ If NO: leaves README unchanged
        ↓
Commit succeeds with updated docs
```

---

## The Four Main Components

### 1. Git Hooks (`.git/hooks/`)

Three PowerShell scripts that automatically trigger during git operations:

| Hook | Triggered When | Behavior | Location |
|------|---|---|---|
| **pre-commit** | Before you commit | Auto-syncs README; blocks commit if docs need review | `.git/hooks/pre-commit` |
| **pre-push** | Before pushing to remote | Reports doc drift; doesn't block | `.git/hooks/pre-push` |
| **post-merge** | After pulling/merging | Reports doc drift; informational | `.git/hooks/post-merge` |

**Note:** Hooks are local (in `.git/hooks/`) and not committed to the repository.

---

### 2. Hook Orchestrator Script

**File:** `.github/scripts/run-doc-sync-check.ps1`

**What it does:**
1. Detects which files you're committing
2. Filters for "documentation-relevant" files:
   - `*.java` files
   - `pom.xml`
   - `Dockerfile`
   - `docker-compose.yml`
   - `.ps1` scripts
   - YAML configuration files

3. Creates a summary context file: `run-logs/doc-sync-context.md`
4. Invokes Copilot CLI with the context
5. If Copilot updates README.md, auto-stages it

**Key Function:** `Invoke-CopilotReadmeSync()` (lines 272–340)

---

### 3. Hook Installer Script

**File:** `.github/scripts/install-doc-sync-hooks.ps1`

**What it does:**
- Creates the three git hook files in `.git/hooks/`
- Points them to the orchestrator script
- Sets proper permissions

**How to run it:**
```powershell
powershell -ExecutionPolicy Bypass -File .github/scripts/install-doc-sync-hooks.ps1
```

---

### 4. Copilot Custom Agent (UI Fallback)

**File:** `.github/agents/doc-sync.agent.md`

**What it is:**
- Manual fallback when pre-commit hook is bypassed
- Available in VS Code Copilot Chat
- User can trigger manually if needed

**How to use in VS Code:**
1. Open Copilot Chat (Ctrl+Shift+I)
2. Select the "Documentation Sync" agent
3. Say: "sync docs for run-logs/doc-sync-context.md"

---

## Real-World Example: Changing a Port

### Scenario
You want to change the Eureka Server port from 8761 to 9999 in `docker-compose.yml`.

### What Happens

**Step 1: You make the change**
```yaml
# docker-compose.yml
eureka-server:
  ports:
    - "9999:8080"  # Changed from 8761
```

**Step 2: You commit**
```bash
git add docker-compose.yml
git commit -m "changed eureka port to 9999"
```

**Step 3: Pre-commit hook triggers**
- Hook detects: `docker-compose.yml` changed
- Hook recognizes: This is docs-relevant (configuration file)
- Hook creates: `run-logs/doc-sync-context.md`
- Hook invokes: Copilot CLI

**Step 4: Copilot reviews**
- Copilot reads the change
- Copilot searches README.md for "8761" or "port"
- Copilot finds: "Eureka Server runs on port 8761"
- Copilot decides: README needs updating
- Copilot updates: "Eureka Server runs on port 9999"

**Step 5: Auto-staging**
- Hook detects: README.md was modified
- Hook runs: `git add README.md`
- Hook outputs: "README.md was auto-updated and staged by Copilot CLI"

**Step 6: Commit succeeds**
```
[main 7d8c3a1] changed eureka port to 9999
 2 files changed, 3 insertions(+)
 modify:   docker-compose.yml
 modify:   README.md
```

Both files are committed together!

---

## Why We Implemented Hooks

### Problem 1: Manual Intervention Required
**Before:** Developer manually runs doc-sync agent after every change
**After:** Hook automatically syncs on every commit ✅

### Problem 2: Documentation Drift
**Before:** README can get out of sync with code
**After:** Hook prevents commits with stale docs ✅

### Problem 3: Forgotten Updates
**Before:** Easy to forget updating README
**After:** Hook catches and fixes automatically ✅

### Problem 4: Non-Atomic Changes
**Before:** Code and docs committed separately
**After:** Together in the same commit ✅

### Problem 5: Headless Automation
**Before:** Only VS Code Chat agents available (interactive only)
**After:** Copilot CLI runs non-interactively ✅

---

## Design Decisions

### Decision 1: Why Pre-Commit Hook?

| Aspect | Pre-Commit | Pre-Push |
|--------|-----------|----------|
| When | Locally, before commit | Locally, before push |
| Purpose | Catch drift early | Catch drift before remote |
| Block? | Yes (if needed) | No |
| Amend Cost | Easy (local) | Hard (may need force push) |
| **Better?** | ✅ YES | ❌ No |

**Conclusion:** Pre-commit catches issues earliest and allows easy local fixes.

---

### Decision 2: Why Copilot CLI?

| Aspect | Copilot CLI | ChatGPT | Claude |
|--------|-----------|---------|--------|
| Auth | GitHub account | API key | API key |
| Headless | ✅ Yes | ✅ Yes | ✅ Yes |
| Local | ✅ Yes | ❌ No | ❌ No |
| Git Context | ✅ Excellent | ❌ No | ❌ No |
| Cost | ✅ Free tier | $ | $ |
| **Better?** | ✅ YES | ❌ No | ❌ No |

**Conclusion:** Copilot CLI is free, authenticated locally, and understands git context.

---

### Decision 3: Why Block Commits?

**Question:** Should the hook block commits if docs are out of sync?

**Options:**
- **Option A:** Block commit (require doc review)
- **Option B:** Report only (allow commit)

**We chose Option A because:**
- Forces awareness that README is important
- Prevents accidentally shipping with stale docs
- Easy to bypass if needed: `DOC_SYNC_BYPASS=1 git commit`
- Fits enterprise workflows that care about documentation

---

### Decision 4: Why Only Root README.md?

**Question:** Should we auto-update service-level READMEs too?

**Options:**
- Update `service-name/README.md` for each service
- Update only root `README.md`

**We chose: Root README.md only**

**Reasons:**
- Root README is the single source of truth
- Architecture and setup are centralized there
- Service-specific docs belong in Javadoc or service docs
- Keeps scope manageable
- Can extend later if needed

---

## Control Flags

You can override the hook behavior using environment variables:

### Flag 1: Bypass the Entire Check

```powershell
# Skip doc sync completely (not recommended!)
$env:DOC_SYNC_BYPASS=1
git commit -m "emergency fix"
```

**Use case:** Emergency hotfix where you can't wait for docs

---

### Flag 2: Disable Auto-Update Only

```powershell
# Check for drift but don't auto-update
$env:DOC_SYNC_DISABLE_AUTOFIX=1
git commit -m "my change"

# Commit will block. You must then:
# 1. Run doc-sync agent manually
# 2. Review and stage README.md
# 3. Retry commit
```

**Use case:** Complex changes where you want manual review

---

## File Structure

```
.git/hooks/
├── pre-commit          (Generated by installer)
├── pre-push            (Generated by installer)
└── post-merge          (Generated by installer)

.github/
├── agents/
│   └── doc-sync.agent.md              (Copilot custom agent)
├── instructions/
│   └── documentation-sync.instructions.md
└── scripts/
    ├── run-doc-sync-check.ps1         (Main orchestrator)
    ├── install-doc-sync-hooks.ps1     (Hook installer)
    ├── doc-sync-agent-prompt.md       (Copilot prompt)
    └── README.md                      (Workflow documentation)

.claude/
└── skills/
    └── doc-sync/
        └── SKILL.md                   (Claude skill)

run-logs/
└── doc-sync-context.md                (Generated by hook)
```

---

## What Files Trigger Documentation Updates?

The hook monitors changes to these file types:

| File Type | Pattern | Why Matters |
|-----------|---------|-----------|
| Java Files | `*.java` | Public APIs, class changes |
| Maven Config | `pom.xml` | Dependencies, versions |
| Docker Config | `Dockerfile`, `docker-compose.yml` | Ports, environment, setup |
| Scripts | `.github/scripts/*.ps1` | Workflow changes |
| Config | `*.yml`, `*.yaml` | Server ports, features |

If only other files change (e.g., tests, logs), the hook skips doc-sync.

---

## Common Scenarios

### Scenario 1: Change Java Code

```bash
# Modified: auth-service/src/main/java/AuthService.java
git add auth-service/
git commit -m "refactor auth logic"
```

**Hook Decision:**
- ✅ Detects Java change
- ✅ Invokes Copilot
- Copilot checks: "Does README need updating for this refactor?"
- Result: Usually no (internal refactoring)
- Commit: ✅ Proceeds immediately

---

### Scenario 2: Change docker-compose.yml

```bash
# Modified: docker-compose.yml (added new service)
git add docker-compose.yml
git commit -m "added notification service"
```

**Hook Decision:**
- ✅ Detects docker-compose change
- ✅ Invokes Copilot
- Copilot checks: "Does README mention services?"
- Copilot finds: "Services: auth, employee, department, payroll, leave, notification"
- Copilot adds: notification to the list
- Auto-stages: README.md
- Commit: ✅ Proceeds with both files

---

### Scenario 3: Change Only Test Files

```bash
# Modified: auth-service/src/test/java/AuthServiceTest.java
git add auth-service/
git commit -m "add more test cases"
```

**Hook Decision:**
- ❌ Only test files changed (not docs-relevant)
- ⏭️ Skips doc-sync entirely
- Commit: ✅ Proceeds immediately

---

## Troubleshooting

### Problem: Commit Blocked with Doc-Sync Message

```
Doc sync check: implementation changes may require README.md or Javadoc updates.
```

**What it means:** You changed docs-relevant files, but Copilot CLI couldn't auto-sync.

**Solutions:**

1. **Option A - Let Copilot Review (Recommended)**
   ```powershell
   # Copilot will auto-update README if needed
   git commit -m "your message"  # Retry
   ```

2. **Option B - Manual Review**
   ```powershell
   # Open Copilot Chat in VS Code
   # Select "Documentation Sync" agent
   # Say: "sync docs for run-logs/doc-sync-context.md"
   # Then: git add README.md
   # Then: git commit -m "your message"
   ```

3. **Option C - Bypass (Not Recommended)**
   ```powershell
   $env:DOC_SYNC_BYPASS=1
   git commit -m "your message"
   ```

---

### Problem: Hook Not Running

**Check 1: Are hooks installed?**
```powershell
ls .git/hooks/pre-commit
```

If missing, run:
```powershell
powershell -ExecutionPolicy Bypass -File .github/scripts/install-doc-sync-hooks.ps1
```

**Check 2: Is Copilot CLI installed?**
```powershell
copilot --version
```

If missing:
```powershell
npm install -g @github/copilot
```

**Check 3: Are you authenticated?**
```powershell
copilot login
```

---

## How to Test the System

### Test 1: Verify Hook Triggers

```powershell
# Make a real change to a docs-relevant file
# Example: Edit docker-compose.yml, change a port

git add docker-compose.yml
git commit -m "test: changed port"

# Watch for hook output:
# "Doc sync check: ..."
```

### Test 2: Verify Auto-Update

```powershell
# After commit succeeds, check if README was updated
git log -1 -p -- README.md

# Look for changes in the README
# Or: git diff HEAD~1 HEAD -- README.md
```

### Test 3: Verify Auto-Stage

```powershell
# Check git log to see which files were committed
git log -1 --name-status

# Should show both your code file AND README.md
```

---

## Best Practices

### ✅ DO

- ✅ Commit code and docs together (hook handles this)
- ✅ Use descriptive commit messages
- ✅ Test locally before pushing
- ✅ Let Copilot auto-sync when possible
- ✅ Review the hook output after commits

### ❌ DON'T

- ❌ Bypass the hook without reason (`DOC_SYNC_BYPASS`)
- ❌ Manually edit README.md for implementation changes (let Copilot do it)
- ❌ Commit stale docs (hook will block this anyway)
- ❌ Assume README doesn't need updates (let Copilot decide)

---

## Summary

| Aspect | Details |
|--------|---------|
| **What** | Automatic README.md sync using git hooks + Copilot CLI |
| **When** | Before every commit (pre-commit hook) |
| **How** | Hook detects changes, invokes Copilot, auto-stages README if needed |
| **Why** | Prevent stale docs, ensure consistency, reduce manual work |
| **Where** | `.github/scripts/run-doc-sync-check.ps1` (main logic) |
| **Who** | All developers (automatic, no action needed) |

---

## Questions?

For detailed implementation:
- **Hook logic**: See `.github/scripts/run-doc-sync-check.ps1`
- **Agent definition**: See `.github/agents/doc-sync.agent.md`
- **Workflow docs**: See `.github/scripts/README.md`

---

*Generated: July 9, 2026*
