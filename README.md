# Butler ES mod (code for review)

Unofficial mod of [Butler](https://github.com/CherrysButler/Butler) 0.5.3 (Apache 2.0), package `com.cherry.butler.es`, versionCode 30.

**Note:** the APK was patched directly. These `.java` files were decompiled with jadx 1.5.1, so they are not original source and will not compile as they are. The files are kept flat for easy upload.

## Model pools (not a per-message randomizer for chat)
Normal chat replies are not touched. You can tick proxy presets for three tasks only:

| Pool | Used for |
|---|---|
| Write for me | writing the user's turn |
| Summaries | the chat summary / memory, including compact |
| Agent mode | the checks/fixes ("Checks use"); the first draft still uses the chat model |

- None ticked: Butler's own setting is used.
- One ticked: always that preset.
- Several: they take turns in order (round-robin). Only the starting point is random, on each app start.

## Files
- `Pool`, `PoolActivity`, `OpenPool`: model pools
- `MatrixActivity`, `Env`, `Gen`, `Store`, `Card`, `Compose`, `Graph*`, `Open`: Memory Matrix
- `Ctx`, `CtxActivity`, `OpenCtx`: context usage meter
- `Hook`: startup and entry points
- `Net`: connection fix (resets the pooled HTTP connections)

## Network added by the mod
- `https://openrouter.ai/api/v1/models` (model window catalog)
- Memory Matrix calls the endpoint configured for it, with its key kept in app preferences

## Patched Butler methods (obfuscated names, compared with the official 0.5.3 APK)
- `ButlerApp.onCreate`: `Pool.init`, `Hook.init`
- `ApiSettingsDto.<init>`: `Pool.seen` (reads the preset list)
- `S2.A2.a`: `Pool.pickWrite`
- `S2.Q0.c`, `S2.Q0.d`: `Pool.pickMemory`, plus a changed constructor call
- `S2.j.e`: `Pool.pickAgent`
- `S2.I.a`: `Hook.compose` (Memory Matrix)
- `S2.P1.i`, `S2.Y.a`, `S2.a0.a`, `S2.f0.d`: context meter
- `H2.i.get`, `J2.f.c`: connection fix
- `f3.J.invoke`: entries that open the mod screens
- `S2.f0.f`, `n3.M5.invoke`, `p3.n.invoke`, `q3.S2.b`: other small changes

This comparison covers method calls and strings in the code (plus `H2.i.get`), not resources, the manifest or every instruction.
