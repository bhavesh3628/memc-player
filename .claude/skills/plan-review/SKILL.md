---
name: plan-review
description: "Engineering review of a plan, spec, ticket or diff before building: scope challenge, then architecture, code quality, tests and performance, with every change put to the user as a decision. Use for /plan-review, 'review this plan', 'review the architecture'."
---

# Plan Review

Review the selected target. Do not build anything, and do not edit the target until the user approves each change.

## 1. Pick the target

If the user named one (a path such as `PLAN.md`, a spec under `docs/specs/`, a ticket, or "the diff"), use it. Otherwise ask, once:

- A) `PLAN.md`
- B) A spec or ticket (path)
- C) The current uncommitted diff

Keep the target fixed for the whole review.

## 2. Scope challenge (before any section)

Answer each in writing, citing `file:line` or a source URL for every claim:

- **What already solves each sub-problem?** Existing code, the platform (Android, Media3, Vulkan), or a maintained library. Prefer built-ins; explain any departure from standard practice.
- **What is the minimum change that reaches the goal?** Flag work that can be deferred without blocking it.
- **Complexity count.** Count proposed changed files and new modules. At 8+ files or 2+ new modules, stop and offer the user a smaller arrangement that keeps the same features. Wait for the answer.
- **Search check.** For each new pattern, infrastructure piece or concurrency approach, look up the framework's built-in, current best practice and known pitfalls before judging it. If search is unavailable, say so.
- **Premises.** List the facts the plan rests on. Mark each verified (with evidence) or unverified. Unverified premises are findings.

## 3. Review sections, in order: never skip one

After each section, list findings most severe first (or "No issues found"), each with severity, confidence and evidence. Put each proposed change to the user as one question with your recommended answer.

### Architecture

- Module seams, dependencies and coupling; data flow; single points of failure.
- Security: data access, API keys, file and URI permissions, what leaves the device.
- One realistic failure per new path or integration, and whether the plan handles it.
- **Two shapes before one.** When the plan adds a new module or seam, require a structurally different second shape (another owner for the state, another split, another seam location). If the plan has none, sketch one in five lines. Pick the shape that hides more behaviour behind a smaller interface.
- **Screen the chosen shape for these red flags:** shallow module; one decision living in two modules (leakage); modules split by execution order instead of knowledge; pass-through methods; two modules writing the same state; two ways to do one task; importable internals; the same list maintained by hand in two places.

### Code quality

- Organisation and module structure; error-handling gaps; missing edge cases; needless complexity.
- **Shared code:** propose extraction only with at least two real callers (`file:line`) whose behaviour truly matches, and state lines removed vs added.
- Check against the project rules in `.claude/rules/` and the user's global coding rules.

### Tests

- Every behaviour has a test that would fail if that behaviour broke; no test without a regression it would catch.
- Name the seam each test uses. Prefer the highest seam that still reaches the behaviour.
- Golden-image tests for generated frames; instrumented tests only for what needs the real device.
- Stateful code (player state, frame queues, caches, retries): name the invariants and the interleavings to cover (seek during interpolation, pause/resume, surface loss, thermal step-down).

### Performance

- Frame budget: 8.3 ms per frame at 120 Hz, 16.7 ms at 60 Hz. Name what runs on the main thread, the render thread and the GPU per frame.
- Allocations and copies on per-frame paths; GPU memory; thermal and battery cost over a two-hour movie.
- Give each finding a scale (ms, MB, frames, requests) or mark it unknown. Never invent benchmarks: anything unmeasured is unmeasured.

## 4. Required outputs

1. Findings per section, with the user's decision on each (accepted, rejected, deferred).
2. **NOT in scope:** work considered and deferred, one sentence each.
3. **What already exists:** what is reused versus rebuilt, and why.
4. **Diagrams:** ASCII diagrams for non-trivial flows, states and pipelines.
5. **Failure modes:** for each new path, a realistic failure, its test or error handling, and whether the user sees a clear error or a silent failure. No test, no handling and silent = **critical gap**.
6. **Test plan:** what to test, at which seam, on which device.
7. **Unresolved decisions.**

Apply only the changes the user accepted, then show the summary.
