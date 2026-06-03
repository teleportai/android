# Agent instructions

## Repository context

- **Remote**: `teleportai/android` — default branch `master`.
- **Snapshot**: Sparse tree (`.gitignore` only); no `.github/` workflows, no Sonar config, no branch-protection metadata in git.

## Platform governance (default branch)

Branch protection, required reviews, push restrictions, and force-push blocks are **GitHub admin settings**, not enforced by this repo. Follow [docs/github-governance.md](docs/github-governance.md) and verify with:

```bash
gh api repos/teleportai/android/rulesets
gh api repos/teleportai/android/branches/master/protection
```

`gh` is not assumed in every environment; install and authenticate before auditing.

## Tooling limits

| Tool | Status in this repo |
|------|---------------------|
| GitHub CLI (`gh`) | Required for protection audit; not bundled here |
| CI / required checks | No workflows; configure checks after adding `.github/workflows/` |
| SonarQube | Not configured |
| MCP | [.cursor/mcp.json](.cursor/mcp.json) is empty — add servers per [Cursor MCP docs](https://docs.cursor.com/context/model-context-protocol) |

Do not claim branch protection or quality gates are active based on repository files alone.
