---
name: "Documentation Sync Rules"
description: "Use when updating README.md, architecture docs, or Javadoc after Java, config, API, Docker, or script changes. Covers doc-sync expectations for this repository."
---
# Documentation Sync Rules

- Keep the root `README.md` aligned with actual service responsibilities, ports, auth flow, observability, and run instructions.
- Prefer verifying facts from source files, `pom.xml`, `docker-compose.yml`, and Spring `application*.yml` before editing docs.
- When public Java controllers, DTOs, services, or cross-service contracts change, check whether nearby Javadoc should be added or refreshed.
- Update only the sections affected by the change set. Avoid full-document rewrites.
- Preserve the current README structure and tone unless the existing section is clearly incorrect.
- If a change is implementation-only and does not affect public behavior, setup, architecture, or public Java API documentation, explain that no doc edit is needed.
- **MANDATORY — Port changes:** When `server.port` changes in any `application*.yml` or `application*.properties`, always update the matching row in the `## 1. Services & Ports` table in `README.md`. Read the current table value and the new config value and confirm they match before reporting no-op. Never skip this check.