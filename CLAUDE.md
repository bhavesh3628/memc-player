# MEMC Player

Android video player for the Samsung S24 FE (Exynos 2400e, Xclipse GPU, 1080p 120 Hz) with live frame interpolation (MEMC), subtitles and video profiles. Local files only.

These rules add to the global rules in `~/.claude/CLAUDE.md` and the principles in `.claude/rules/engineering-principles.md`. All of them apply on every task. IMPORTANT: when a rule here cannot be followed, stop and say so; never quietly work around it.

## Sources of truth

- `PLAN.md`: scope, tech stack, milestones. Changes to scope or stack need the user's approval first.
- `docs/specs/`, `docs/tickets/`: per-feature specs and tasks. `GLOSSARY.md`: domain terms. `docs/adr/`: decisions not to re-argue.
- `gradle/libs.versions.toml`: the only place for dependency versions.
- Status: Gradle project skeleton exists (single `:app` module, package `io.github.bhavesh3628.memcplayer`) but has **never been built**. Milestone 1 runs the first build and adds the build/test/lint commands here. Until then, never claim a build or test passed.
- Toolchain: AGP 9.4.1 + Kotlin 2.5.0 + Gradle 9.8.1 (a combination Kotlin documents as supported). Don't upgrade one without checking the compatibility tables for the others.

## Environment

- JDK 21 comes with Android Studio (`JAVA_HOME` is set). SDK in `~/Library/Android/sdk`, NDK 28.
- No emulator. Test on the real phone over adb; MEMC, decoding and Vulkan behave differently anywhere else.
- Disk space is tight: build for `arm64-v8a` only and keep temporary build trees out of the repo.

## Workflow: use the project skills

IMPORTANT: before starting work on any prompt, begin the reply with one line naming the skills that apply, e.g. `Skills: diagnosing-bugs, blast-radius` (or `Skills: none` for a plain question). Then use the automatic ones. For a manual one, give the command and ask the user to run it; never skip the step silently.

| Situation | Skill | How it starts |
|---|---|---|
| New milestone or feature | `/to-spec`, then `plan-review`, then `/to-tickets`; build one ticket at a time, test first (`tdd`) | `/to-spec`, `/to-tickets`: manual |
| Reviewing a plan, spec or ticket before building | `plan-review` | automatic |
| Non-trivial design or new module | `architect`, `codebase-design` (module, interface, seam, depth) | automatic |
| Creating, moving or naming any file, folder or feature | `codebase-design` → `FOLDER-STRUCTURE.md`; update `docs/CODEMAP.md` | automatic |
| New domain term or hard-to-reverse decision | `domain-modeling`: update `GLOSSARY.md`, offer an ADR | automatic |
| Any bug, crash, jank or artifact | `diagnosing-bugs`: a red-capable feedback loop first, no hypothesis without one | automatic |
| Change to shared code, JNI, shaders, persisted data | `blast-radius` before calling it done | automatic |
| Any UI work: screens, player controls, dialogs, sheets, error/empty states, animation, visual review | `ui-taste-android` (not the personal `ui-taste`, which targets web/iOS): no AI-default styling, motion with a purpose, checked on the phone | automatic |
| Periodic design health check (e.g. after each milestone) | `/improve-codebase-architecture` | manual |

## Before writing code

- **Reuse first.** Search the codebase and the libraries already in use for an existing function, type, constant or pattern that does the job, and use or extend it. Write new code only when nothing fits, and say what you searched for. Never add a second way to do the same task.
- **Match the codebase.** Follow the structure, naming, file layout and patterns already used in the module you touch. If an existing pattern is wrong, raise it; don't start a parallel one.
- **Folder structure.** Start from `docs/CODEMAP.md` to find code. Every file goes where `FOLDER-STRUCTURE.md` (codebase-design skill) says: feature first, then layer (`domain` / `data` / `ui` / `di`); features talk only through `domain`; no `utils`/`helpers`/`common`. If you can't tell where something goes, stop and ask; never improvise a new folder. Keep the code map true in the same change.
- **Optimized and idiomatic.** Use the library's documented, idiomatic approach (global rule 7) and the efficient choice for the path the code runs on. Per-frame and I/O paths get measured on the phone, not guessed.

## Bug fixes: root cause only

IMPORTANT: these count as quick fixes and are forbidden unless the user approves one by name:
- catching and ignoring exceptions, or `runCatching` with the failure dropped
- `delay`/`sleep`/`postDelayed` to dodge a race; retries without a known transient cause
- clamping or defaulting a value that should never be wrong; `!!`; null checks that hide how the null got there
- disabling, loosening or deleting a test; `@Suppress` or lint baselines without a written reason
- commented-out code, or debug logs left behind (tag them `[DEBUG-xxxx]` and grep them out)

Every fix ships with a regression test at a seam that reaches the real bug, or a written note on why no such seam exists.

## No hallucination, no misdirection

- Read a file before you change or describe it. Never assume contents, paths or APIs.
- Check every library API against the pinned version's source or official docs before using it. Cite `file:line` or a URL for claims about library or platform behaviour.
- Mark anything unverified as **unverified**. "I don't know" beats a guess. Never invent numbers: performance, heat and battery claims need a measurement on the phone.
- Report exactly what ran and what it printed. If a step was skipped or failed, say so first.
- Stay on the asked task. Mention unrelated problems you find; don't fix them unasked.

## Code rules specific to this project

- **Layers:** domain (pure Kotlin, no Android imports) ← data ← UI. Android, Media3 and JNI types stay out of domain interfaces.
- **Kotlin:** structured concurrency only (no `GlobalScope`); inject dispatchers; UI state is an immutable `StateFlow` model; states and errors are sealed types; no blocking work on the main thread.
- **C++/Vulkan:** RAII for every Vulkan and AHardwareBuffer handle; check every `VkResult`; validation layers on in debug builds; keep the JNI layer thin and return errors to Kotlin, never abort.
- **Per-frame paths** (decode → engine → present): no allocations, no per-frame logging, no locks shared with the UI thread. Budget: 8.3 ms per frame at 120 Hz.
- **Warnings are errors** for Android Lint, detekt/ktlint and clang-tidy once milestone 1 sets them up.

## Observability: every failure must be visible

- Log through one project logger with per-module tags. Never log API keys or subtitle-account details.
- Name trace sections `memc.<module>.<step>` so Perfetto traces stay searchable.
- The player and engine expose one diagnostics state (input/output fps, dropped frames, thermal status, decoder name, MEMC mode). A debug overlay shows it.
- Turn errors into typed results where data enters the system; users see a clear message. A silent failure is a bug.
- StrictMode on in debug builds.

## Safety

- No commits or pushes unless the user asks (Claude Code asks first; force-push is blocked). There is no git repo yet.
- Keep explanations short and in plain language.
