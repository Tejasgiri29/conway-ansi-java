# Conway's Game of Life (1990s ANSI Console Edition)

A zero-dependency Java console implementation of Conway's Game of Life with a 1990s demoscene status bar, ANSI cursor positioning, toroidal border wrapping, classic starter patterns, and live keyboard controls.

## Features

- **Toroidal Grid (Grid.java)**: Configurable width and height (default 80x24) with wrapped edges so gliders and spaceships travel continuously across borders.
- **Classic Patterns (Patterns.java)**: glider, blinker, beacon, rpentomino, acorn, pulsar, and gosperglidergun (also accepts glidergun).
- **Flicker-Free ANSI Rendering (AnsiRenderer.java)**: Clears once on startup, homes the cursor each frame without scrolling, hides and restores the cursor, and supports optional ANSI terminal colors.
- **Clean Shutdown & Live Controls (GameOfLifeApp.java)**: Uses Thread.sleep for frame pacing, a shutdown hook for clean Ctrl+C terminal recovery, and live keyboard controls.

## Build and Run

Requires JDK 17+.

javac *.java
java GameOfLifeApp --pattern gosperglidergun -w 100 -H 30 --fps 24

## CLI Options

- -w, --width <n>: Grid width in columns (default: 80)
- -H, --height <n>: Grid height in rows (default: 24)
- --fps <n>: Target frames per second, 1 to 60 (default: 20)
- -p, --pattern <name>: glider, blinker, beacon, rpentomino, acorn, pulsar, gosperglidergun
- -r, --random: Random noise mode (default if no pattern is given)
- -x <n>, -y <n>: Custom pattern coordinates (defaults to centered)
- --seed <n>: Seed for --random mode
- --color / --no-color: Toggle ANSI colors (default: --color)
- -h, --help: Show help text

## Live Keyboard Controls

- Space or p: Pause / Resume
- n: Single-step 1 generation (pauses)
- + or =: Increase speed (+2 FPS)
- - or _: Decrease speed (-2 FPS)
- r: Re-randomize grid
- q or Ctrl+C: Quit and restore cursor and colors