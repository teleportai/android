# Agent scope and platform limitations

This repository is an Android project (`teleportai/android`). Agents should prefer minimal, targeted changes and match existing conventions.

## Platform governance — repo access visibility

| Capability | Status in this workspace |
|------------|---------------------------|
| Git remote | `origin` → `github.com/teleportai/android` |
| GitHub CLI (`gh`) | **Not available** — install and run `gh auth login` on a machine with network access to audit collaborators and teams |
| Live permission audit | Requires **GitHub admin UI** or **REST API** (`repos/.../collaborators`, `repos/.../teams`, `orgs/.../teams`) — not inferable from git clone alone |
| In-repo ownership map | [`.github/CODEOWNERS`](.github/CODEOWNERS) — update team handles to match org; does not enforce access |
| Admin procedures | [docs/github-governance.md](docs/github-governance.md) — branch protection, required checks, access visibility |

Agents **cannot** verify current collaborators, team membership, or org roles from the local tree. Do not claim branch protection or required status checks are active unless confirmed on GitHub. Document or propose CODEOWNERS and governance docs; administrators apply settings on the host.

## Other tooling

| Tool | Status |
|------|--------|
| SonarQube / `sonar-project.properties` | Not configured in this repo |
| MCP servers | Placeholder only — see [`.cursor/mcp.json`](.cursor/mcp.json) |
| CI workflows (`.github/workflows`) | Not present |

## References

- GitHub governance (admin): [docs/github-governance.md](docs/github-governance.md)
- MCP configuration: [Cursor MCP docs](https://docs.cursor.com/context/model-context-protocol)
