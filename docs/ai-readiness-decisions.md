# AI Readiness Decisions

This file records one-time tooling decisions for this repository that the ThinkAI readiness
scanner cannot infer from the repository tree. Fill each section before re-queuing a fix for
a decisions-dependent criterion (B8, C4, D3, D4, D5, D6, F1, F4, F6, G4, H1, H2).

Leave any field as `TODO` when the decision has not yet been made. The auto-fix agent will
stop and open a stub PR so a human can complete the TODOs before re-queuing.

---

## Repository context

- **Primary archetype**: `mobile-android`
  <!-- backend-api | frontend-spa | mobile-ios | mobile-android | data-pipeline | library | other -->
- **Default branch**: `master`
  <!-- main | master | develop -->
- **Primary language / stack**: `Kotlin/Android (Gradle)`
  <!-- e.g. Node.js/TypeScript, Python/FastAPI, Java/Spring Boot, Go/Gin, PHP/Laravel -->

---

## H3–H7 — Delivery roots

<!-- Used when creating Kubernetes manifests, GitOps config, Terraform, or deployment runbooks. -->

- **K8s manifests directory**: `none`
  <!-- e.g. k8s/, deploy/k8s/, infrastructure/k8s/ — or "none" if not applicable -->
- **GitOps controller**: `none`
  <!-- ArgoCD | FluxCD | none -->
- **Terraform directory**: `none`
  <!-- e.g. infrastructure/terraform/, terraform/ — or "none" if not applicable -->
- **Terraform remote state backend**: `none`
  <!-- S3 | GCS | AzureBlob | TerraformCloud | none -->

---

## F6 — DB migrations

- **Owns DB migrations**: `no`
  <!-- yes | no — if "no", remaining fields are N/A -->
- **Migration tool**: `N/A`
  <!-- Flyway | Liquibase | Alembic | golang-migrate | Knex | Prisma | other -->
- **Changeset location**: `N/A`
  <!-- e.g. src/main/resources/db/migration, migrations/, db/migrations/ -->
- **Baseline strategy**: `N/A`
  <!-- baseline_existing_schema | fresh_schema_only | no_baseline -->

---

## C4 / G4 — Coverage & Sonar

- **Sonar project key**: `TODO`
  <!-- e.g. myorg_my-service -->
- **Sonar host URL**: `TODO`
  <!-- e.g. https://sonarcloud.io or https://sonar.internal.example.com -->
- **Sonar organization** *(SonarCloud only)*: `TODO`
- **Line coverage threshold %**: `TODO`
  <!-- e.g. 80 -->
- **Branch coverage threshold %**: `TODO`
  <!-- e.g. 75 -->

---

## D3 — BDD

- **Adopt BDD in this repo**: `TODO`
  <!-- yes | no — if "no", criterion is N/A -->
- **BDD runner**: `TODO`
  <!-- cucumber-jvm | serenity-bdd | pytest-bdd | behat | other -->
- **Feature files location**: `TODO`
  <!-- e.g. src/test/resources/features/, features/, tests/features/ -->

---

## D5 — Load / performance tests

- **Load test tool**: `TODO`
  <!-- k6 | Gatling | JMeter | Locust | Artillery | other -->
- **CI cadence**: `TODO`
  <!-- nightly | weekly | manual | per-pr -->
- **Traffic-model source**: `TODO`
  <!-- prod-logs | synthetic | none -->
- **Baseline environment**: `TODO`
  <!-- staging | dedicated-perf | local -->

---

## D6 — Chaos / resilience

- **Chaos approach**: `TODO`
  <!-- toxiproxy | chaos_monkey | litmus | documented_drill_only -->
- **Target environment**: `TODO`
  <!-- staging | production | local-only -->
- **Chaos test directory**: `TODO`
  <!-- e.g. chaos/, tests/chaos/ — or leave TODO for documented_drill_only -->

---

## D4 — API E2E tests

- **E2E tool**: `TODO`
  <!-- rest-assured | playwright | cypress | karate | other -->
- **Staging base URL** *(env var name)*: `TODO`
  <!-- e.g. STAGING_BASE_URL, E2E_API_URL — agent will use this as an env var reference -->

---

## F1 / F4 — Contracts (OpenAPI + AsyncAPI)

- **OpenAPI source**: `none`
  <!-- springdoc_runtime | committed_spec | ci_generated | none -->
- **OpenAPI spec path** *(if committed_spec or ci_generated)*: `N/A`
  <!-- e.g. api/openapi.yaml, openapi/openapi.yaml, docs/openapi.yaml -->
- **Has async messaging**: `no`
  <!-- yes | no -->
- **AsyncAPI spec path** *(if has async messaging)*: `N/A`
  <!-- e.g. api/asyncapi.yaml, docs/asyncapi.yaml -->

---

## H1 / H2 — Container publish

- **Image build method**: `TODO`
  <!-- dockerfile | buildpacks | jib | kaniko -->
- **Registry host**: `TODO`
  <!-- e.g. ghcr.io, registry.digitalocean.com, docker.io/myorg, gcr.io/myproject -->
- **CI auth method**: `TODO`
  <!-- oidc | registry_secret -->
- **Image name** *(optional — inferred from repo name if blank)*: `TODO`
  <!-- e.g. myorg/my-service -->

---

## G1–G3 — Platform (not PR-only)

<!-- These settings require GitHub API / org admin actions — no file commit can satisfy them.
     Fill these so the guidance PR includes your exact desired configuration. -->

- **Required CI status checks** *(comma-separated)*: `TODO`
  <!-- e.g. build,test,lint — checks that must pass before merge -->
- **Protected branches**: `TODO`
  <!-- e.g. main — or "main,develop" for multiple -->
- **Repo visibility target**: `TODO`
  <!-- private | internal | public -->

---

## B8 — Dependency automation

- **Dependency bot choice**: `TODO`
  <!-- dependabot | renovate -->
- **Auto-merge minor/patch**: `TODO`
  <!-- yes | no -->
- **Target branches**: `TODO`
  <!-- e.g. main — leave blank to use default branch -->

---

## Sign-off

- **Filled by**: `auto-agent (inferred from .gitignore / git branch)`
- **Date**: `2026-06-03`
- **Notes**: `Repository scaffold is Android-oriented (.gitignore); no application source present yet. Complete TODO fields before re-queuing security and other decisions-dependent fixes.`
