# The-BALL

A four-paddle arcade game ("Vivace") built with libGDX. Originally written in 2016;
revived and brought up to current dependencies.

Keep the ball inside the border. Each of the four paddles follows the mouse when you
drag inside it, every bounce scores, and paddles shrink as they are hit. Power-ups
(speed / freeze / teleport) appear periodically.

## Requirements

- JDK 21 (JDK 17+ works; 21 is what the build targets)

Nothing else — the Gradle wrapper fetches Gradle 9.6.1 and all dependencies.

## Run

```bash
./gradlew desktop:run
```

## Build a standalone jar

```bash
./gradlew desktop:dist
java -jar desktop/build/libs/ball-1.0.jar
```

The jar bundles its assets, so it runs from any directory. On macOS it relaunches
itself with `-XstartOnFirstThread` (required by LWJGL3/GLFW) via `StartupHelper`.

## Layout

| Module | Contents |
|---|---|
| `core` | Game logic — screens, entities, collision |
| `desktop` | LWJGL3 launcher |
| `android` | Not in the build (see below) |
| `html` | Not in the build (see below) |

Assets live in `android/assets` and are put on the desktop classpath by
`desktop/build.gradle`.

### Inactive modules

`android` and `html` are excluded from `settings.gradle`. Their sources are still in
the repo:

- **android** — needs an Android SDK, a jump from AGP 2.1.2 to 8.x, `minSdk` 8 → 21,
  and `arm64-v8a` natives (libGDX dropped `armeabi` in 1.10.0). `AndroidLauncher` also
  sets `config.hideStatusBar`, removed in libGDX 1.11.0.
- **html** — cannot GWT-compile. `core` uses `java.util.Timer`, `SecureRandom` and
  gdx-freetype, none of which GWT can emulate. This was already true in 2016.

## Revival notes (2026)

- libGDX 1.6.2 → **1.14.2**. Note libGDX only gained macOS `arm64` natives in 1.11.0,
  so this project could never have run on Apple Silicon before this upgrade.
- Gradle 2.10 → **9.6.1**; Java 1.6 → **21**; `compile` → `implementation`/`api`;
  dropped the dead `jcenter()` repository.
- Desktop backend LWJGL2 → **LWJGL3** (`Lwjgl3Application`).
- Dropped Box2D, Ashley, gdx-ai, box2dlights and RoboVM — all were declared in the
  2016 build but never imported by a single source file. Collision is hand-rolled in
  `CollisionUtils`/`GeometryUtil`.
- `Vector2.setAngle` → `setAngleDeg` (deprecated in 1.9.12).

### Pre-existing bugs fixed while reviving

- `Magic` loaded its own `TextureAtlas` per instance, and power-ups respawn every few
  seconds — a texture was uploaded and never disposed each time. Now shared.
- `Magic.drawMagic` allocated a new `SpriteBatch` every frame and used it inside an
  active `ShapeRenderer` block, which is not a valid way to interleave the two
  batchers. It now draws into the batch the caller already opened.
- The power-up `Timer` was never cancelled, so it kept mutating a dead screen and
  stacked another timer on every restart. Cancelled in `hide()`/`dispose()`.
- `MenuScreen.dispose()` called `generator.dispose()` on a field that was never
  assigned — a guaranteed NPE on menu teardown.

### Known remaining issues

- `Registry` caches the launch resolution and `resize()` is a no-op, so the window is
  fixed at 640x480 rather than resizable.
- `BallGame.reset()` recreates the `SpriteBatch`, font and `GlyphLayout` on every
  round, leaking the previous ones.
- `BallGame.show()` calls `reset()` before `setUpScreenBounds()`, so the first round
  is immediately ended and `gameCount` starts at 1 instead of 0.
- `SplashScreen` is dead code — never instantiated.
