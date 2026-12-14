# Code map

One line per folder: what lives there. The rules for where things go are in `.claude/skills/codebase-design/FOLDER-STRUCTURE.md`. Update this file in the same change as any folder you add, rename, move or delete.

Package root: `app/src/main/java/io/github/bhavesh3628/memcplayer/`

## Today

| Path | What it holds |
|---|---|
| `MainActivity.kt` | The only activity; starts the Compose UI |
| `ui/MemcPlayerApp.kt` | Placeholder app screen (to be replaced by the navigation host) |
| `ui/theme/` | App theme (dynamic colour) |

Not yet in the target layout. Milestone 1's first ticket moves `ui/theme/` → `core/designsystem/` and `ui/MemcPlayerApp.kt` → `navigation/`.

## Planned for milestone 1

| Path | What it will hold |
|---|---|
| `navigation/` | Route keys (Library, Player) and the Navigation 3 host |
| `core/logging/` | The one project logger |
| `core/tracing/` | `memc.<module>.<step>` trace helpers |
| `core/concurrency/` | Injected coroutine dispatchers |
| `core/designsystem/` | Theme and design tokens (colour, type, shape, spacing, motion) |
| `feature/library/` | Video list, media permissions, MediaStore, thumbnails, sort |
| `feature/player/` | Playback session (ExoPlayer), player screen and controls, playback errors |
| `feature/display/` | Watches the screen's actual refresh rate |
| `feature/diagnostics/` | Diagnostics state; overlay in `src/debug/` |
| `feature/windoweffects/` | Immersive mode, keep screen on, orientation lock |
