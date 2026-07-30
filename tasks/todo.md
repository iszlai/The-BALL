# Revive The-BALL (2016 libGDX game)

Goal: get a 2016 libGDX 1.6.2 game building and running again on current dependencies.

## Plan

- [x] Survey the toolchain. No JDK existed on the machine at all — installed JDK 21 +
      Gradle via Homebrew.
- [x] Inventory the codebase (subagent): 19 core files, ~1300 LOC, no Scene2D, no
      camera, no audio. Assets in `android/assets`.
- [x] Identify libGDX 1.6.2 → 1.14.2 API breaks (subagent, verified against the
      official CHANGES file and 1.13.1 sources).
- [x] Establish the current canonical build setup (subagent, verified against
      gdx-liftoff v1.14.2.1 templates and Maven Central).
- [x] Modernise Gradle: wrapper 2.10 → 9.6.1, Java 1.6 → 21, `compile` →
      `implementation`/`api`, drop `jcenter()`, `application` plugin, fat-jar task.
- [x] Drop unused deps: Box2D, Ashley, gdx-ai, box2dlights, RoboVM.
- [x] Exclude `android` and `html` from the build (both unbuildable — see README).
- [x] Migrate sources: LWJGL2 → LWJGL3 launcher, `setAngle` → `setAngleDeg` (5 sites),
      add `StartupHelper` for macOS.
- [x] Fix asset resolution so both `gradlew desktop:run` and a standalone jar work.
- [x] Build clean and verify the game actually renders and plays.
- [x] Fix pre-existing bugs that break sustained play (texture leak, per-frame
      SpriteBatch, uncancelled timer, dispose NPE).
- [x] Update README with revival notes and remaining known issues.

## Review

**Outcome:** `./gradlew desktop:run` works; `java -jar desktop/build/libs/ball-1.0.jar`
works from any directory.

**Verification.** Screen-recording permission was not granted to the terminal, so
`screencapture` could not be used. Instead a temporary `ScreenshotProbe` harness ran
the real game and dumped its own framebuffer via `ScreenUtils.getFrameBufferPixmap`.
That confirmed, visually: the menu (FreeType TTF + atlas sprite), gameplay (four
paddles, ball, border, live score, paddle shrink-on-hit), and the power-up sprite
rendering. The probe was deleted afterwards; it is not in the repo.

The probe also disproved a false alarm — the power-up looked broken because two
fixed-frame screenshots happened to land in its INVISIBLE window. Instrumenting the
FSTM state showed a correct ~4s VISIBLE/INVISIBLE cycle.

**Scope note.** Four pre-existing bugs were fixed because they break sustained play,
not because they were asked for. Three further defects were left alone and documented
in the README instead, since they do not stop the game running.

**Not done:** reviving `android` and `html`. Both need substantially more than a
dependency bump, and neither is required to run the game. See README for specifics.
