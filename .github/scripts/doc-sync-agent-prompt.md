# Documentation Sync Prompt

Review the change set described in `run-logs/doc-sync-context.md` and the current git diff.

Then:

1. Update the root `README.md` only where the implementation changes affect architecture, setup, configuration, APIs, ports, scripts, or user-visible behavior.
2. Add or refresh Javadoc only for changed public Java types and methods that are missing documentation or now have stale documentation.
3. Keep edits minimal and accurate.
4. If no documentation changes are required, explain why.

Do not invent behavior that is not present in the code.