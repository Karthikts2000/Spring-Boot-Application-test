# Doc Sync

Use this skill when code changes may have made `README.md`, architecture notes, or Java Javadoc stale.

Typical triggers:

- before commit when staged Java or config changes are present
- before push when multiple commits changed behavior or setup
- after pull or merge when upstream changed architecture, scripts, or APIs
- whenever `run-logs/doc-sync-context.md` exists

## What to do

1. Read `run-logs/doc-sync-context.md` if it exists.
2. Inspect the current git diff for the relevant range if more context is needed.
3. Update the root `README.md` only where implementation changes require it.
4. Add or refresh Javadoc for changed public Java types and public methods when comments are missing or stale.
5. Keep edits factual and minimal.

## Rules

- Do not invent endpoints, properties, ports, or workflows.
- Do not rewrite unrelated documentation for style alone.
- Prefer source-of-truth files over assumptions.
- If no documentation changes are required, say so clearly.

## Expected result

- Accurate `README.md` changes for user-visible or operational changes.
- Accurate Javadoc changes for changed public Java APIs.
- A short summary of what changed and why.