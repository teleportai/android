# android

Android application sources for [teleportai/android](https://github.com/teleportai/android).

## Platform governance and readiness scope

This working tree is a **minimal clone** (initial commit plus `.gitignore` only). The following cannot be verified or enforced from files in the repo alone:

| Limitation | Detail |
|------------|--------|
| Default branch protection | Rulesets and classic protection live in GitHub **Settings** / API, not in git. Use [docs/github-governance.md](docs/github-governance.md) for admin steps and `gh api` verification. |
| `gh` CLI | Not required for builds; install locally or in CI to audit `repos/teleportai/android/rulesets` and `branches/master/protection`. |
| CI status checks | No `.github/workflows/` present—required status checks must be configured after workflows exist. |
| SonarQube | No `sonar-project.properties` or Sonar workflow in this snapshot; add when a Sonar project key and host are defined for the org. |
| MCP (Cursor) | No MCP servers are pre-wired; see [.cursor/mcp.json](.cursor/mcp.json) for optional setup. |

Default branch: **`master`** (see `git symbolic-ref refs/remotes/origin/HEAD`).
