# Android and Compose: MEMC Player

Project-authored playbook (not from Uizze). It replaces the upstream iOS, web-audit and operate playbooks for this app: Jetpack Compose, Material 3, Media3, Samsung S24 FE at 1080p 120 Hz. Project rules in `CLAUDE.md` win over anything here.

Where another playbook names an Expo/React Native API, SF Symbols, Dynamic Type, Reduce Motion or a simulator, read it as the Android equivalent below. Never copy its timing constants (`Easing.bezier(...)`, `{ duration: 400, dampingRatio: 1 }`) into Kotlin; use the app's motion vocabulary (section 2).

Every API named here must be checked against the version pinned in `gradle/libs.versions.toml` before use (CLAUDE.md: "No hallucination"). Items marked **unverified** have only community sources so far.

## 1. Visual system

- Build on Material 3 components and `MaterialTheme` tokens (colour, typography, shapes). Don't hand-roll a component Material 3 already has; restyle it through the theme or its `colors`/`shape` parameters.
- The theme currently uses Android dynamic colour (`MemcPlayerTheme`). The anti-slop "one accent, locked" law means: the accent is `colorScheme.primary`, used only for the primary action, active state and progress. No extra hard-coded hues. Whether the player chrome should stay neutral/dark over video instead of dynamic colour is an **open product decision**: ask, don't decide.
- Tokens live in the theme's constants/types files (global rule 3): spacing scale, shape scale, motion specs. No `16.dp`, `Color(0xFF...)` or duration literals at call sites.
- Icons: Material Symbols imported as vector drawable resources. Adding an icon library needs the user's approval. **Unverified:** `material-icons-extended` is reported to have stopped publishing after Compose 1.7, so don't add it as the default.
- Touch targets are at least 48 × 48 dp ([Android accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps)); Material 3 components already enforce this through `minimumInteractiveComponentSize`. Don't shrink hit areas on player controls to make icons look tighter.

## 2. Motion vocabulary

Use the Compose animation APIs ([overview](https://developer.android.com/develop/ui/compose/animation/introduction)): `AnimatedVisibility` (things that appear and disappear), `AnimatedContent` (one state replaces another), `animate*AsState` (single value), `updateTransition` (several values driven by one state), `Animatable` (gesture-driven, interruptible).

- Define the app's specs **once** in the theme's motion constants: one spring for gesture settle, one for press feedback, one enter/exit pair for overlays. Every call site uses those names.
- Material's `MotionScheme.standard()`/`expressive()` are marked `@ExperimentalMaterial3ExpressiveApi` in the [API reference](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme). Opting into an experimental API needs a written reason and the user's approval; until then the project vocabulary stands in for it.
- Apply the anti-slop frequency gate: things that happen often (seek, play/pause, scrolling) get platform defaults or near-instant feedback; occasional things (dialogs, sheets, errors) get standard motion; nothing loops for decoration.
- Animate with `Modifier.graphicsLayer { alpha = …; translationY = … }` (lambda form) so the value is read in the draw phase, not in composition ([defer reads](https://developer.android.com/develop/ui/compose/performance/bestpractices#defer-reads)).
- Reduced motion: Android has no "Reduce Motion" flag; users turn on **Remove animations**, which sets the animator duration scale to 0. **Unverified (community sources only):** Compose animations follow that scale since 1.2. Check it on the phone (section 6). Any custom motion keeps an equally usable cross-fade or instant path.

## 3. Errors

- Errors are sealed types (CLAUDE.md). Map each error type to its message, action and presentation through **one** lookup in the UI layer (global rules 2 and 4); never `when` chains duplicated per screen. Strings come from resources.
- Pick the presentation by meaning:
  - blocks the screen's task (no access, file can't be read) → inline state in place of the content, with the one action that fixes it;
  - transient, playback continues (audio unsupported, track switched) → `Snackbar` via `SnackbarHostState`, with an action only if one exists;
  - needs a decision → dialog (section 4).
- Entrance: fade plus a short expand or slide from the edge it belongs to, using the overlay spec. No shaking, bouncing or red flashes. The error must be readable without motion.
- Every error a user sees also appears in the diagnostics state (CLAUDE.md "Observability").

## 4. Dialogs and sheets

- A dialog asks one question with clear, specific buttons (Material 3 `AlertDialog`). Options or pickers (later: audio and subtitle tracks, profiles) → `ModalBottomSheet`. Use their built-in motion; don't rebuild the scrim or the enter animation.
- Back: predictive back is on by default for apps targeting Android 16 / API 36 ([guide](https://developer.android.com/guide/navigation/predictive-back-gesture)). Never override `onBackPressed` or listen for `KEYCODE_BACK`. Use `BackHandler`, or `PredictiveBackHandler` when the UI follows the gesture's progress, and enable it only while there is something to close. Screen-level back belongs to Navigation 3.
- Back is blocked only by an irreversible operation in progress or unsaved changes in a dialog (anti-slop navigation law 4).

## 5. Player controls

- Build controls from `media3-ui-compose` state holders (play/pause, progress, presentation state) so they stay in sync with the `Player`. Customise by composing your own layout around them, not by forking Media3 UI or using the old View-based `PlayerView`.
- The controls overlay shows and hides with the overlay fade, and hides itself after a delay that comes from configuration, not a literal. Showing the controls must not recompose or resize the video surface.
- Press feedback starts the moment the finger touches the control, within the press spec. Seek gestures use `Animatable` with velocity and stay interruptible.
- Customisation (which controls show, their order, seek step) is user data: model it as a domain type, keep it in the same store as video profiles, and render it through one renderer. Never use per-control `if` flags in the composable.
- The video frame budget comes first: 8.3 ms per frame at 120 Hz, with MEMC sharing the GPU. While video plays, overlay animations change alpha and translation only: no blur, no animated shadows, no full-screen redraws. Trace overlay work as `memc.ui.<step>` and check it in Perfetto on the phone before calling it smooth.

## 6. Verifying on the phone

There is no emulator; all visual evidence comes from the S24 FE over adb. Captures go to the session scratchpad, never the repo.

- Screenshot: `adb exec-out screencap -p > <scratch>/shot.png`. Recording: `adb shell screenrecord /sdcard/<name>.mp4`, then `adb pull` and delete it from the phone (the `adb shell rm` permission prompt will ask).
- States to check, with each setting put back afterwards:
  - dark/light: `adb shell cmd uimode night yes|no`
  - large text: `adb shell settings put system font_scale 1.3` (back to `1.0`)
  - Remove animations: `adb shell settings put global animator_duration_scale 0` (back to `1`)
  - portrait and landscape, and every loading, empty, error and denied state
- Behaviour goes in Compose UI tests at the spec's seams. Screenshots and recordings show how it looks and moves; they don't replace tests.
- Motion is judged from a recording, not stills. Frame-rate claims need a Perfetto trace from a release build on the phone.

## 7. Audit checklist (replaces the web and iOS audits)

Report findings as P0 to P3, as the polish playbook does. Check:

- tokens only, no literal colours, sizes or durations;
- one accent, one shape scale;
- 48 dp targets;
- content descriptions on icon-only controls;
- TalkBack order;
- contrast in both themes;
- text at font scale 1.3 and above;
- predictive back on every dialog and sheet;
- every error routed through the lookup and shown in diagnostics;
- overlays animate only alpha and translation while video plays;
- no new dependency or experimental opt-in without approval.
