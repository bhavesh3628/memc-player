---
name: ui-taste-android
description: Design, build, polish or review any Compose UI in MEMC Player (screens, player controls, dialogs, sheets, error and empty states, animation) so it looks deliberate rather than AI-generated, with purposeful motion, verified on the phone. Use for new screens, restyling, motion for errors, dialogs and controls, controls customisation, or a visual review.
license: Apache-2.0; see LICENSE and NOTICE for third-party attribution
metadata:
  upstream: "ui-taste 0.3.0 (uizze-design-v14) by UIZZE, adapted for Android/Compose; see MODIFICATIONS.md"
---

# UI taste for MEMC Player (Android / Compose)

Adapted from Uizze's anti-slop `ui-taste` skill. The web and iOS parts were swapped for [Android and Compose](reference/android-compose.md). Read that playbook first for any UI task: it maps the generic playbooks onto Material 3, Compose, Media3 and the S24 FE.

The user's request, `CLAUDE.md`, `PLAN.md` and the spec in `docs/specs/` outrank this skill. A skill never authorises new dependencies, experimental API opt-ins, paid services, publishing or destructive actions.

## Work from the product

Read the brief, the spec's user stories, the existing theme (`ui/theme`), components and strings before designing. Keep the established visual system when extending or polishing; replace it only for a redesign the user approved. Find the audience, the main task, the important states (loading, empty, error, denied, playing) and the intended result. Ask only about choices that would change the result. A precise request is enough to start.

## Research before choosing the target

For a new screen, an approved redesign or a substantial improvement, use [research](reference/research.md). Turn what you learn into a target someone can check. Small technical fixes need no research.

Apply [anti-slop craft](reference/anti-slop-craft.md) for consistency, navigation and motion. Read its Expo/React Native examples as the Compose equivalents given in [Android and Compose](reference/android-compose.md).

Load supporting playbooks only when the task needs them:

- Inputs, sheets, menus: [mobile controls](reference/mobile-controls.md)
- Data-backed flows, recovery, measured latency: [state and performance](reference/mobile-state-performance.md)
- New illustrations or imagery: [image assets](reference/image-assets.md)
- Screen, gesture and full-flow checks on the phone: [native verification](reference/native-verification.md)

## Image first, when a tool exists

Follow [image-to-UI](references/uizze-image-to-ui.md) only when an authorised image-generation tool is actually available. Otherwise say so and work from the spec, the existing theme and the research target. Never pretend an image was generated or inspected. The optional paid Uizze MCP (`find_ui_references`, `find_ui_materials`) is not set up in this project: don't call it, and don't claim it was used. Its [reference policy](references/uizze-reference-policy.md) applies only if the user sets it up.

## Select the workflow

- New screen or major redesign: [new-work](reference/new-work.md)
- Refinement and polish: [polish](reference/polish.md)
- Simplification: [distill](reference/distill.md)
- Audit (read-only unless fixes were asked for): checklist in [Android and Compose](reference/android-compose.md#7-audit-checklist-replaces-the-web-and-ios-audits)
- Explicit request for exceptional interaction work: [Overdrive](reference/overdrive.md). Opt-in only, and the frame budget still applies.

For implementation, use [craft](reference/craft.md) once the direction is settled. Load only the relevant files.

## Finish

Build the requested scope and go through its important states on the S24 FE over adb, using the steps in [Android and Compose](reference/android-compose.md#6-verifying-on-the-phone). Include dark and light themes, large text, Remove animations, and both orientations where they apply. Compare the result with the chosen direction, not just with "no crash".

Fix material problems in one batch, then capture and inspect again. Stop once the requested result is verified. If an issue can't be fixed within a bounded pass, report it rather than claiming a pass. Without a connected phone, say that only code checks ran and the visual result is **unverified**.

Record captures, tested states and source hashes as described in [visual verification](references/uizze-visual-verification.md), with `platform: "android"`. Keep captures in the scratchpad, not the repo. The handoff is short: what changed, what was actually tested on the phone, and what is still open.
