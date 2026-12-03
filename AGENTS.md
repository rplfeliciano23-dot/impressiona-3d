# AGENTS.md — Impressiona 3D

## Product and platform
- This repository is the native Android app **Impressiona 3D**.
- Android only. Do not create a web app, PWA, desktop app, or iOS app.
- Preserve Kotlin, Jetpack Compose, Gradle Kotlin DSL, the existing OpenGL ES renderer, and the current C++/JNI geometry prototype unless a measured, documented reason justifies a change.
- Keep code separated by responsibility. Do not concentrate features in MainActivity.kt.
- Before changing code, inspect the current implementation and existing documentation. Do not assume a feature is absent merely because it is not obvious from the UI.

## Source of truth
Read these documents before implementation:
1. docs/INVENTARIO_COMPLETO_RECURSOS_A_IMPLEMENTAR.md
2. docs/PESQUISA_GITHUB_COMPLEMENTAR_2026-12-01.md
3. docs/INTEGRACAO_COMPONENTES_EXTERNOS.md
4. docs/REFERENCIAS_INTERFACE_GITHUB.md
5. docs/LEVANTAMENTO_FUNCOES_E_COMPONENTES_3D.md

The inventory distinguishes FALTA, PARCIAL, VALIDAR and DECISÃO. Respect those classifications and update them as evidence changes.

## Required engineering workflow
- Work in small, independently reviewable milestones on a feature branch.
- Inspect git status and current branch before editing. Never overwrite unrelated user changes.
- For each milestone: implement, add/update tests, run the narrow tests, run the Android build, inspect logs, fix failures, then update documentation.
- Do not claim a feature is complete because a screen, button, class, dependency, mock, or prototype exists.
- Do not silently remove existing features or change project formats incompatibly.
- Preserve backward compatibility for saved projects, or implement a versioned migration.
- Add graceful loading, progress, cancellation, error recovery, and memory limits to expensive operations.
- Keep image decode, segmentation, mesh processing, and other heavy work off the main thread.
- Release Bitmap, ML Kit, OpenGL, native and temporary-file resources on every success/error/cancel path.
- Add tests for corrupt/large files, lifecycle interruption, permissions, geometry edge cases and regressions.
- Validate critical camera/photo flows and rendering on a physical Android device when possible. Clearly report what could not be physically tested.
- Keep secrets, API keys, signing credentials and private user data out of source control and logs.

## Geometry and printing correctness
- Distinguish mesh concatenation from true boolean union/difference/intersection.
- Do not expose Manifold boolean operations as functional until real user meshes can be converted in and out and robust tests pass.
- Do not claim a single photo produces a metrically accurate full 3D reconstruction.
- Distinguish 2.5D relief from volumetric multi-view reconstruction.
- Do not invent slicer times, material use, strength, or G-code. These require real slicing/calibrated calculations.
- Treat printer/material profiles as versioned data and clearly mark unverified profiles.
- Review every external library, model and weight license before adoption. Do not copy AGPL code into the app without an explicit licensing decision.

## Implementation priorities
1. Stop photo import/segmentation from crashing; unify gallery and camera image processing.
2. Complete the existing photo workflow (CameraX, editing/masks, scale calibration, guided multi-angle capture) in safe increments.
3. Complete existing mesh selection, symmetry, masking, extrusion, bevel and unified undo/redo without duplicate implementations.
4. Complete real Manifold mesh conversion and boolean operations; then mesh validation/repair/optimization.
5. Improve project persistence, file import/export and mobile modeling UI.
6. Add AI generation only after selecting a feasible model/provider and validating RAM, thermal load, latency, privacy, cost and licenses.
7. Add printer profiles and a real slicer/G-code workflow only after selecting a compatible engine and reviewing its license.

## Deliverables for every pull request
- Summary of implemented behavior and affected files.
- Tests/build commands and actual results.
- Known limitations and device tests not performed.
- Updated inventory: mark items complete only with evidence; otherwise retain PARTIAL/VALIDAR.
- No broad unrelated refactors.
