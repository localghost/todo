# ADR 12: The settings are in config.yaml, and the shortest password has 8 characters

- **Date:** 2026-10-02
- **Status:** accepted, released
- **Sources:** commits 3416b46, 0646de6, a5d9428, 6084fd7, f4fcfc2
- **Written:** 2026-12-26, after the release, from the implementation plan and the commits

## Context

The shortest password was 10 characters, fixed in the code. The owner wanted to set it in a file that
is also part of the deployment.

## Decisions

1. **One file, `config.yaml`, for local runs and for Fly.io** (owner). A change needs a new deploy.
2. **The default is 8 characters** (owner). This is a weaker rule than before. A person who runs the app
   can set a larger number.
3. **The rule applies to a new or changed password.** Existing passwords still work.
4. **A mistake in the file stops the app with an error.** Examples are an unknown key or a number that is
   not allowed. The app must not use the default without telling anyone.
5. **If the path is given with `-config`, the file must exist.** Without the flag, a missing file means the
   defaults.
