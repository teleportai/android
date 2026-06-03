# GitHub platform governance

Administrative steps for **teleportai/android** (default branch: `master`). These settings are enforced in GitHub repository settings or via the API—they are not applied by files in this repository.

## Prerequisites

1. Clone the full repository (not a bare snapshot): `git clone https://github.com/teleportai/android.git`
2. Install and authenticate the GitHub CLI: [cli.github.com](https://cli.github.com/)
   ```bash
   gh auth login
   gh auth status
   ```

## Verify current default-branch protection

Replace `OWNER`/`REPO` with `teleportai`/`android`, or rely on `gh repo view --json nameWithOwner,defaultBranchRef`.

### Rulesets (recommended on GitHub)

```bash
gh api repos/teleportai/android/rulesets --jq '.[] | {id, name, target, enforcement, rules}'
```

Look for a ruleset whose `target` includes the default branch (`master`) and whose `rules` include pull-request requirements, required status checks, and restrictions on force-push or deletion.

### Classic branch protection (legacy)

```bash
gh api repos/teleportai/android/branches/master/protection
```

A `404` means no classic protection is configured. An empty or minimal response may mean protection is handled only via rulesets.

## Enable default branch protection

Choose **one** approach: repository rulesets (preferred) or classic branch protection.

### Option A — Repository ruleset (UI)

1. Open **Settings → Rules → Rulesets → New branch ruleset**.
2. **Enforcement status**: Active.
3. **Target branches**: Include default branch `master` (or “Default branch”).
4. Enable at minimum:
   - **Require a pull request before merging** — at least 1 approving review; dismiss stale approvals on new commits; require review from Code Owners if `CODEOWNERS` exists.
   - **Block force pushes**.
   - **Restrict deletions** (or equivalent “prevent branch deletion”).
   - **Require status checks to pass** — add checks once CI workflows exist (see below).
5. Optional but recommended:
   - **Restrict who can push** — limit direct pushes to `master` to admins or a named team; everyone else merges via PR.
   - **Require linear history** or **require signed commits** if your org policy requires them.
6. Save and confirm the ruleset appears in `gh api repos/teleportai/android/rulesets`.

### Option B — Classic protection (UI)

1. Open **Settings → Branches → Branch protection rules → Add rule**.
2. Branch name pattern: `master`.
3. Enable:
   - **Require a pull request before merging** (required approvals ≥ 1).
   - **Require status checks to pass before merging** (select checks after CI is configured).
   - **Require conversation resolution before merging** (optional).
   - **Do not allow bypassing the above settings** (except for documented break-glass admins).
   - **Restrict who can push to matching branches** (blocks direct pushes except allowed actors).
   - **Block force pushes**.
   - **Block deletions** of the protected branch.
4. Save and re-run:
   ```bash
   gh api repos/teleportai/android/branches/master/protection
   ```

### Option C — API (automation / break-glass)

Example classic protection payload (adjust `contexts` when CI exists):

```bash
gh api -X PUT repos/teleportai/android/branches/master/protection \
  --input - <<'EOF'
{
  "required_status_checks": { "strict": true, "contexts": [] },
  "enforce_admins": true,
  "required_pull_request_reviews": {
    "dismiss_stale_reviews": true,
    "require_code_owner_reviews": false,
    "required_approving_review_count": 1
  },
  "restrictions": null,
  "allow_force_pushes": false,
  "allow_deletions": false,
  "block_creations": false,
  "required_linear_history": false
}
EOF
```

For rulesets, use `gh api` with the rulesets endpoints and a JSON body matching your org template. Prefer org-level rulesets when **teleportai** manages policy centrally.

## Required status checks

Status checks can only be required after workflows report checks to GitHub.

1. Add or restore CI under `.github/workflows/` (this repo currently has no workflows).
2. Run CI on a pull request and wait for checks to appear under the PR **Checks** tab.
3. In the branch ruleset or classic rule, under **Require status checks**, select the stable check names (e.g. `build`, `lint`).
4. Enable **Require branches to be up to date before merging** (`strict: true` in classic API) when you want PRs rebased on latest `master`.

Verify:

```bash
gh api repos/teleportai/android/branches/master/protection \
  --jq '.required_status_checks.contexts // empty'
```

## Access and visibility

1. **Settings → General → Danger Zone → Change repository visibility** — confirm `private`/`internal`/`public` matches org policy.
2. **Settings → Collaborators and teams** — grant least privilege; prefer team access over individual collaborators.
3. **Settings → Actions → General** — restrict workflow permissions (read-only `GITHUB_TOKEN` by default; approve third-party Actions per org policy).
4. **Settings → Code security and analysis** — enable Dependabot alerts and secret scanning if available for the org.
5. Audit effective access:
   ```bash
   gh api repos/teleportai/android/collaborators --jq '.[].login'
   gh api orgs/teleportai/teams --jq '.[].slug'   # if org-managed
   ```

## Readiness verification checklist

After configuration, all of the following should succeed from an authenticated environment:

| Check | Command / signal |
|-------|------------------|
| Default branch | `gh repo view teleportai/android --json defaultBranchRef -q .defaultBranchRef.name` → `master` |
| Rulesets or classic protection | `gh api repos/teleportai/android/rulesets` non-empty **or** `gh api repos/teleportai/android/branches/master/protection` not `404` |
| Reviews required | Protection/rules include `required_pull_request_reviews` or PR rule |
| Force push blocked | `allow_force_pushes: false` or ruleset force-push rule |
| Push restrictions | `restrictions` populated or ruleset “restrict who can push” |

Document any org-level rulesets that supersede repository settings so auditors do not treat a missing repo-level rule as unprotected.
