# Third-party notices

The skills in this folder are copied from the repositories below, pinned to one commit each, and adapted for this project. They do not update automatically: to update, diff against a newer upstream commit and re-apply the local changes listed here.

## Sources and local changes

### mattpocock/skills — commit `665a2d04a818b88e57e5f535f958794134857c25`

| Skill | Local changes |
|---|---|
| `to-spec` | Saves to `docs/specs/` instead of an issue tracker; removed the `/setup-matt-pocock-skills` dependency; reads `PLAN.md` first. |
| `to-tickets` | Saves to `docs/tickets/<feature>/` only; removed tracker publishing and the issue template. |
| `diagnosing-bugs` | Feedback-loop list and perf branch rewritten for Android (Gradle tests, adb, golden frames, Perfetto, Vulkan validation); HITL template example changed to on-device playback. |
| `improve-codebase-architecture` | Calls the installed `grill-me` instead of upstream `grilling`. |
| `codebase-design` | TypeScript examples replaced with Kotlin ones. Added project-authored `FOLDER-STRUCTURE.md` (folder layout, layer rules, code map) and widened the description to cover file and folder placement. |
| `domain-modeling` | Unchanged. |

### Lauren Tan's pstack (mirror: backnotprop/pstack) — commit `dc4938dcef15a2b1417cc5457a2e3a5b1bdade37`

| Item | Local changes |
|---|---|
| `architect` | `arena` reference replaced with `codebase-design`'s Design It Twice. Claude may start it automatically (`disable-model-invocation` removed). |
| `blast-radius` | Claude may start it automatically (`disable-model-invocation` removed). Removed references to `how`, `why`, `arena`, `unslop` and PRs; timing and cross-language checks rewritten for Android, Kotlin, JNI and Vulkan. |
| `../rules/engineering-principles.md` | Condensed from eight `principle-*` skills: fix-root-causes, prove-it-works, attack-the-premise, test-behavior-not-implementation, model-the-domain, boundary-discipline, subtract-before-you-add, make-operations-idempotent. |

### garrytan/gstack — commit `b5ba2ab5f27695bec74e85df2db5ac9760f1e2a5`

| Item | Local changes |
|---|---|
| `plan-review` | New standalone skill distilled from `plan-eng-review` (scope challenge, review sections, red flags, required outputs). The gstack runtime, telemetry, brain cache, autoplan and review log were removed; the performance section was rewritten for 60/120 Hz video. |
| `../settings.json` | The protections of `careful` and `guard` are implemented as Claude Code permission `ask`/`deny` rules instead of gstack's hook scripts. |

### UIZZE ui-taste 0.3.0 (uizze-design-v14), from uizze.sh — itself adapted from pbakaus/impeccable (Apache-2.0), ehmo/platform-design-skills (MIT) and Appllama/appllama-skills (MIT)

| Skill | Local changes |
|---|---|
| `ui-taste-android` | Renamed from `ui-taste` so a personal install doesn't shadow it. Router rewritten for Android/Compose; iOS, web-audit and operate playbooks removed; project-authored `reference/android-compose.md` added (errors, dialogs, player controls, motion, adb verification). Full record, pinned digests and licences in the skill's own `MODIFICATIONS.md`, `NOTICE`, `LICENSE` and `MANIFEST.json`. |

## Licences

### mattpocock/skills

MIT License

Copyright (c) 2026 Matt Pocock

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

### pstack

MIT License

Copyright (c) 2026 Lauren Tan

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

### gstack

MIT License

Copyright (c) 2026 Garry Tan

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
