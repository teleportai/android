# GitHub platform governance (admin guide)

This document describes **how repository administrators configure** GitHub settings. Nothing in this repository enforces branch protection, required checks, or access permissions—those are applied only on GitHub (Settings UI or REST API).

**Repository:** `teleportai/android` (default branch: `master`)

---

## 1. Repo access visibility and permission model

Use these steps to audit and document who can access the repository and at what level.

### 1.1 Prerequisites

- GitHub organization or repository **admin** role
- [GitHub CLI (`gh`)](https://cli.github.com/) installed and authenticated (`gh auth login`), **or** access to the GitHub web UI with admin rights

### 1.2 View repository visibility and base permissions

1. Open **Settings → General** for `teleportai/android`.
2. Note **Visibility** (public / private / internal).
3. Open **Settings → Collaborators and teams** (or **Manage access**).
4. Record:
   - Direct collaborators and their roles
   - Teams granted access and their roles
   - Whether **base permissions** come from the org default or repo overrides

**Role reference (collaborator / team on repo):**

| Role      | Typical capabilities                          |
|-----------|-----------------------------------------------|
| Read      | Clone, pull, open issues                      |
| Triage    | Read + manage issues/PRs without write        |
| Write     | Push to unprotected branches, manage issues   |
| Maintain  | Write + manage some repo settings (not all)   |
| Admin     | Full repo settings, collaborators, branches   |

### 1.3 Audit collaborators (API)

With `gh` authenticated:

```bash
OWNER=teleportai
REPO=android

# Direct collaborators and permission levels
gh api "repos/${OWNER}/${REPO}/collaborators" --paginate \
  -q '.[] | "\(.login)\t\(.role_name // .permissions)"'

# Invitations pending acceptance
gh api "repos/${OWNER}/${REPO}/invitations" --paginate 2>/dev/null || true
```

Without `gh`, use the GitHub UI: **Settings → Collaborators and teams**.

### 1.4 Audit org teams with repo access (API)

For organization-owned repos:

```bash
OWNER=teleportai
REPO=android

# Teams with access to this repository
gh api "repos/${OWNER}/${REPO}/teams" --paginate \
  -q '.[] | "\(.slug)\t\(.permission)"'

# List all org teams (cross-check membership in GitHub UI or Teams API)
gh api "orgs/${OWNER}/teams" --paginate \
  -q '.[] | "\(.slug)\t\(.privacy)"'
```

To inspect members of a specific team:

```bash
TEAM_SLUG=your-team-slug
gh api "orgs/${OWNER}/teams/${TEAM_SLUG}/members" --paginate \
  -q '.[] | .login'
```

### 1.5 Document the access model

Maintain a short internal record (wiki or ticket) that includes:

- Repo visibility
- Teams and roles on the repo
- Named admins / maintainers
- How access changes are requested and approved
- Link to in-repo ownership: [`.github/CODEOWNERS`](../.github/CODEOWNERS) (code review routing, not permission enforcement)

### 1.6 Ownership visibility in this repo

[CODEOWNERS](../.github/CODEOWNERS) maps paths to GitHub users or `@org/team` handles for **automatic review requests**. Update handles to match real teams in the `teleportai` org. CODEOWNERS does not grant or revoke repository access.

---

## 2. Branch protection (default branch)

Applied in GitHub only: **Settings → Branches → Branch protection rules** (or Rulesets).

Recommended baseline for `master`:

1. **Require a pull request before merging**
   - Required approvals: ≥ 1
   - Dismiss stale approvals when new commits are pushed (optional)
   - Require review from Code Owners (if CODEOWNERS is populated)
2. **Require status checks to pass** (see section 3)
3. **Require branches to be up to date before merging** (when using required checks)
4. **Restrict who can push** — limit direct pushes; use PRs from branches or forks
5. **Do not allow bypassing the above settings** (except documented break-glass admins)

API example (adjust IDs and contexts to your org):

```bash
OWNER=teleportai
REPO=android
BRANCH=master

gh api "repos/${OWNER}/${REPO}/branches/${BRANCH}/protection" -X PUT \
  -f required_status_checks='{"strict":true,"contexts":[]}' \
  -F enforce_admins=true \
  -F required_pull_request_reviews='{"required_approving_review_count":1}' \
  -F restrictions=null
```

Verify:

```bash
gh api "repos/${OWNER}/${REPO}/branches/${BRANCH}/protection"
```

---

## 3. Required status checks

1. Ensure CI/workflows publish check names to GitHub (e.g. GitHub Actions).
2. In **Settings → Branches →** rule for `master` → **Require status checks to pass before merging**.
3. Select the exact check contexts (names must match what Actions report).
4. Enable **Require branches to be up to date before merging** when using strict protection.

List existing check contexts on recent commits:

```bash
OWNER=teleportai
REPO=android
SHA=$(gh api "repos/${OWNER}/${REPO}/commits/master" -q .sha)
gh api "repos/${OWNER}/${REPO}/commits/${SHA}/check-runs" --paginate \
  -q '.check_runs[] | "\(.name)\t\(.conclusion)"'
```

Add chosen contexts to the branch protection rule in the UI or extend the protection API payload `required_status_checks.contexts`.

---

## 4. Operational checklist

| Task                         | UI path / action                                      |
|-----------------------------|--------------------------------------------------------|
| Access audit                | §1 + collaborators/teams API                           |
| Update CODEOWNERS           | PR to `.github/CODEOWNERS`                             |
| Branch protection           | Settings → Branches / Rulesets                         |
| Required checks             | Branch rule + CI check names                           |
| Confirm not bypassable      | Protection rule: include administrators                |

Re-audit access and protection after org membership or CI workflow changes.
