# Agent Guide

This file is the primary entry point for AI agents working in this repository. It maps where long-lived project context lives and how the codebase is organized.

## Project Context Map

| Location | Purpose |
|----------|---------|
| `AGENTS.md` (this file) | Architecture overview, module map, config paths, and agent workflow |
| `docs/` | Design notes, ADRs, and extended documentation (create as the project grows) |
| `README.md` | Human-facing project overview, setup, and quick start |
| `<module>/README.md` | Per-module context: responsibilities, APIs, and local conventions |

When adding new modules or significant subsystems, add or update the corresponding `README.md` and link it from the Module Map below.

## Architecture Overview

This is an **Android application** repository (`teleportai/android`). The project is in early setup: the root currently contains only `.gitignore` (standard Android/Gradle exclusions). Application code, Gradle build files, and module structure will be added under the conventional Android layout.

Expected high-level layout as the project matures:

```
.
├── AGENTS.md              # Agent entry point (this file)
├── README.md              # Project overview for humans
├── docs/                  # Extended documentation
├── app/                   # Main application module
│   └── README.md          # App module context
├── build.gradle           # Root Gradle build
├── settings.gradle        # Module registration
└── gradle/                # Gradle wrapper
```

## Module Map

| Module | Path | README | Description |
|--------|------|--------|-------------|
| *(none yet)* | — | — | No Gradle modules checked in. When `app/` or library modules are added, register them here with a link to each module's `README.md`. |

## Config Paths

| Path | Purpose |
|------|---------|
| `.gitignore` | VCS exclusions (build artifacts, IDE files, secrets) |
| `local.properties` | Local SDK path and machine-specific settings (gitignored; not committed) |
| `build.gradle` / `settings.gradle` | Root Gradle configuration (to be added) |
| `app/build.gradle` | App module build config (to be added) |
| `gradle.properties` | Project-wide Gradle properties (to be added) |
| `google-services.json` | Firebase/Google Services config (gitignored; obtain locally) |
| `*.jks` | Signing keystores (gitignored; never commit) |

## Agent Workflow

1. Read this file first for orientation.
2. Check `docs/` and module `README.md` files for subsystem-specific context.
3. Follow existing conventions in the module you are editing.
4. Update this map when adding modules, config files, or new documentation locations.
