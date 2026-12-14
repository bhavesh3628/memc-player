# Engineering principles

Condensed from pstack (Lauren Tan, MIT). See `.claude/skills/THIRD_PARTY_NOTICES.md`.
Where anything here conflicts with the user's global coding rules (`~/.claude/CLAUDE.md`), the global rules win.

- **Fix root causes.** Reproduce first. Fix the first place the system went wrong, not where it surfaced. A guard is a fix only when the state it handles is legitimate; otherwise find what produced that state. Fix every instance of the same fault.
- **Prove it works.** Check the real thing before saying done: run the feature on the phone, read the actual value, inspect the diff. "It compiles" and self-reports don't count. Script the check when you can.
- **Attack the premise.** When two fixes resting on the same assumption fail the same check, write the assumption down and test it before trying a third fix.
- **Test behaviour, not implementation.** A test must fail when observable behaviour breaks and keep passing when only internals change. Derive expected values from the requirement, not from the code under test.
- **Model the domain.** Put domain rules in data structures (sealed types, state machines, lookup maps) instead of scattered conditionals and booleans that must stay in sync. Make invalid states unrepresentable.
- **Boundary discipline.** Validate and convert raw data (files, URIs, network responses, JNI input, settings JSON) into domain types where it enters the system. Inside, trust the types. Keep logic in pure functions; keep Android, framework and transport types out of domain interfaces.
- **Subtract before you add.** Remove dead code and redundant checks first, then build on the simpler base. Design for observed usage, not speculative cases.
- **Make operations idempotent.** State-changing steps (downloads, caches, saved profiles, history writes) must reach the right end state however often they run and wherever a previous run stopped. Write to a temporary path, then rename into place.
