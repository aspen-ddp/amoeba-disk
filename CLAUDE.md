## Project Overview

amoeba-disk provides virtual block devices stored in Aspen, and a daemon that serves them to the Linux kernel's TCMU target,
to be exported over iSCSI. It is written in Scala 3. `README.md` describes it for users.

## Aspen
- Aspen is a library here: `sbt publishLocal` in an Aspen checkout (normally `../aspen`) publishes its classes and its test
  fixtures. **Rerun it after every Aspen change**, or this repository keeps building against the old jars
- This is an ordinary user of Aspen, with no special access to its internals. If something needed is `private[aspen]`, it
  has to become public API in Aspen. Do not put code in a package under `io.github.aspen_ddp.aspen`.
  `AspenBoundarySuite` enforces this, and that neither Aspen's server nor the `aspen` program is used
- Aspen's invariants apply to every transaction. Read its root `CLAUDE.md` first (the pin rule, one update per object per
  transaction, storing the pointer of every object allocated), then its `client/CLAUDE.md` and `client/tkvl/CLAUDE.md`
- Shared libraries (scaffeine, scribe, scopt, os-lib) come with Aspen, in its versions. `build.sbt` lists only what Aspen
  does not use

## Layout
Package root: `src/main/scala/io/github/aspen_ddp/amoebadisk/`. **Read `CLAUDE.md` there before working on the code**, and
`DESIGN.md` beside it for the full design, file map included.

| Path | Holds |
|---|---|
| `src/main/java/.../tcmu/dbus` | The D-Bus interface, in Java because dbus-java needs Java generic signatures |
| `docs/amoeba-disk-tcmu-setup.md` | The operator guide |
| `scripts/amoeba-disk-e2e/` | Root-only end-to-end scripts for a real kernel |
| `deploy/dbus/` | The D-Bus policy |
| `submodules/tcmu-runner` | Reference for kernel interaction and SCSI behavior. Not built |
| `docs/superpowers/specs/archive/` | Dated designs (`vdisk` is the project's former name) |

## Building and Testing
- `sbt test`, or `sbt 'testOnly *TestName -- -z "test substring"'` for one test
- Tests run a whole Aspen system in memory with Aspen's fixtures (`IntegrationTestSuite`, `TestNetwork`, `LaggingStores`,
  `PinAudit`), which come from its test jar
- `scripts/amoeba-disk-e2e` needs root and a kernel with TCMU, so nothing runs it automatically

## Development Rules
- Prefer Scala 3 "quiet mode" syntax. Braces should still be used when they clearly enhance readability
- Prefer indented if/then/else syntax. Avoid single lines e.g. "if a == 1 then value" unless it enhances readability
- Use Scaffeine for caching and os-lib for filesystem operations
- Crash-only: there is no clean shutdown process
- Aspen's `cmdline` toolkit (`CommandLineProgram`, `ClientSession`) is a work in progress; treat it as unstable
