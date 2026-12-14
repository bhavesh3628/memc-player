# Folder structure (MEMC Player)

Project-specific addition to codebase-design. Goal: anyone, human or agent, can guess where a file lives from what it does, without searching. If a file's place isn't obvious from the table in section 3, the layout is wrong: fix the layout or the table, don't improvise.

## 1. Layout

Feature first, then layer. Package root: `io.github.bhavesh3628.memcplayer`.

```
memcplayer/
├── MainActivity.kt, MemcPlayerApplication.kt   app entry points only, no logic
├── navigation/        routes and the Navigation 3 host (the app shell)
├── core/              shared by two or more features, owned by none
│   ├── logging/       the one project logger
│   ├── tracing/       memc.<module>.<step> trace helpers
│   ├── concurrency/   injected dispatchers
│   └── designsystem/  theme, colour, type, shape, spacing and motion tokens
└── feature/
    └── <feature>/     library, player, display, diagnostics, windoweffects
        ├── domain/    pure Kotlin: models, interfaces, rules. No Android, Media3 or JNI imports
        ├── data/      adapters that implement domain interfaces (MediaStore, ExoPlayer, ...)
        ├── ui/        screens, ViewModels, UI state
        └── di/        the feature's Hilt module
```

Mirror trees:

- Tests live in `src/androidTest/` under the **same package path** as the code they test.
- Debug-only code (the diagnostics overlay) lives in `src/debug/` under the same package path.
- Native code (milestone 2 onward) goes in `src/main/cpp/<feature>/`.

## 2. Rules

1. **A layer only looks inward.** `ui` → `domain` ← `data`. `domain` imports nothing from `data`, `ui`, Android, Media3 or JNI.
2. **Features talk only through `domain`.** A feature may import another feature's `domain` package, never its `data`, `ui` or `di`. Two features that need the same thing → move it to `core/`.
3. **`core/` must earn its place.** Code moves to `core/` only when a second feature really uses it. One user → it stays in that feature (no premature abstraction).
4. **Types and constants files** (global rule 3), one pair per layer that needs them, named after the feature: `domain/LibraryTypes.kt` and `domain/LibraryConstants.kt`; `ui/LibraryUiTypes.kt` and `ui/LibraryUiConstants.kt` for UI-only values such as `Dp` or durations. Split by layer so domain files stay free of Android types. Extend the existing file; never create a second one.
5. **One main declaration per file, file named after it** (`PlaybackSession.kt` holds `PlaybackSession`). Small private helpers may share its file.
6. **Names say the job.** Folders are lowercase single words (`windoweffects`). Adapter files are named after their source (`MediaStoreVideoLibrary`, `FakeVideoLibrary`). No `utils`, `helpers`, `misc`, `common` or `manager` folders or files.
7. **Shallow is fine, deep nesting is not.** At most 2 folders inside a layer. If you need a third, the feature is too big: split the feature.
8. **The map stays true.** Any change that adds, renames, moves or deletes a folder updates `docs/CODEMAP.md` in the same change.

## 3. Where does it go?

| It is… | It goes in |
|---|---|
| A domain model, sealed state or error type | `feature/<f>/domain/<F>Types.kt` |
| An interface other code depends on (e.g. `VideoLibrary`) | `feature/<f>/domain/` |
| Code that talks to Android, MediaStore, ExoPlayer, the file system | `feature/<f>/data/` |
| A fake used in tests | `src/androidTest/` at the same package as the interface's feature |
| A screen, ViewModel or UI state | `feature/<f>/ui/` |
| A string the user sees | `res/values/strings.xml`, never in Kotlin |
| A colour, spacing, shape or animation spec | `core/designsystem/` |
| A Hilt `@Module` | `feature/<f>/di/` (or `core/<c>/` for core bindings) |
| A route key or the nav host | `navigation/` |
| A dependency or tool version | `gradle/libs.versions.toml` only |

## 4. When the app outgrows one module

Milestone 1 is one `:app` module (spec decision). Moving a feature into its own Gradle module (likely the MEMC engine with JNI in milestone 2) is a `PLAN.md` change and needs the user's approval. Because rules 1 and 2 already keep features apart, that move is a cut along existing lines, not a rewrite.
