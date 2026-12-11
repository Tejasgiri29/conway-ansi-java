import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GameOfLifeApp {
    private static final int DEFAULT_WIDTH = 80;
    private static final int DEFAULT_HEIGHT = 24;
    private static final int DEFAULT_FPS = 20;
    private static final double DEFAULT_DENSITY = 0.28;

    private static final class Config {
        int width = DEFAULT_WIDTH;
        int height = DEFAULT_HEIGHT;
        int fps = DEFAULT_FPS;
        String pattern = null;
        boolean randomMode = false;
        Integer x = null;
        Integer y = null;
        boolean color = true;
        Long seed = null;
        boolean showHelp = false;
    }

    public static void main(String[] args) {
        Config config;
        try {
            config = parseArgs(args);
        } catch (IllegalArgumentException ex) {
            System.err.println("Argument error: " + ex.getMessage());
            printUsage();
            System.exit(1);
            return;
        }

        if (config.showHelp) {
            printUsage();
            return;
        }

        Grid grid = new Grid(config.width, config.height);
        String modeLabel;

        if (config.pattern != null && !config.randomMode) {
            Patterns.placePattern(grid, config.pattern, config.x, config.y);
            modeLabel = Patterns.normalizeName(config.pattern);
        } else {
            Random random = (config.seed != null) ? new Random(config.seed) : new Random();
            grid.randomize(random, DEFAULT_DENSITY);
            modeLabel = "random";
        }

        AnsiRenderer renderer = new AnsiRenderer(System.out, config.color);
        AtomicBoolean running = new AtomicBoolean(true);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            running.set(false);
            renderer.cleanup();
        }, "ansi-cleanup-hook"));

        long frameDurationMs = Math.max(1L, 1000L / config.fps);
        renderer.initScreen();

        try {
            while (running.get()) {
                long frameStart = System.nanoTime();

                renderer.render(grid, modeLabel, config.fps);
                grid.step();

                long elapsedMs = (System.nanoTime() - frameStart) / 1_000_000L;
                long sleepMs = frameDurationMs - elapsedMs;
                if (sleepMs > 0 && running.get()) {
                    Thread.sleep(sleepMs);
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } finally {
            renderer.cleanup();
        }
    }

    private static Config parseArgs(String[] args) {
        Config cfg = new Config();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> cfg.showHelp = true;
                case "-w", "--width" -> cfg.width = parsePositiveInt(nextValue(args, ++i, arg), arg);
                case "-H", "--height" -> cfg.height = parsePositiveInt(nextValue(args, ++i, arg), arg);
                case "--fps" -> cfg.fps = parsePositiveInt(nextValue(args, ++i, arg), arg);
                case "-p", "--pattern" -> {
                    String pat = nextValue(args, ++i, arg);
                    if (!Patterns.isKnownPattern(pat)) {
                        throw new IllegalArgumentException(
                                "Unknown pattern '" + pat + "'. Expected: glider, blinker, beacon, rpentomino");
                    }
                    cfg.pattern = pat;
                    cfg.randomMode = false;
                }
                case "-r", "--random" -> {
                    cfg.randomMode = true;
                    cfg.pattern = null;
                }
                case "-x" -> cfg.x = Integer.parseInt(nextValue(args, ++i, arg));
                case "-y" -> cfg.y = Integer.parseInt(nextValue(args, ++i, arg));
                case "--seed" -> cfg.seed = Long.parseLong(nextValue(args, ++i, arg));
                case "--color" -> cfg.color = true;
                case "--no-color" -> cfg.color = false;
                default -> {
                    if (arg.startsWith("--width=")) {
                        cfg.width = parsePositiveInt(arg.substring("--width=".length()), "--width");
                    } else if (arg.startsWith("--height=")) {
                        cfg.height = parsePositiveInt(arg.substring("--height=".length()), "--height");
                    } else if (arg.startsWith("--fps=")) {
                        cfg.fps = parsePositiveInt(arg.substring("--fps=".length()), "--fps");
                    } else if (arg.startsWith("--pattern=")) {
                        String pat = arg.substring("--pattern=".length());
                        if (!Patterns.isKnownPattern(pat)) {
                            throw new IllegalArgumentException(
                                    "Unknown pattern '" + pat + "'. Expected: glider, blinker, beacon, rpentomino");
                        }
                        cfg.pattern = pat;
                        cfg.randomMode = false;
                    } else if (arg.startsWith("--x=")) {
                        cfg.x = Integer.parseInt(arg.substring("--x=".length()));
                    } else if (arg.startsWith("--y=")) {
                        cfg.y = Integer.parseInt(arg.substring("--y=".length()));
                    } else if (arg.startsWith("--seed=")) {
                        cfg.seed = Long.parseLong(arg.substring("--seed=".length()));
                    } else {
                        throw new IllegalArgumentException("Unrecognized option: " + arg);
                    }
                }
            }
        }
        return cfg;
    }

    private static String nextValue(String[] args, int index, String flag) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing value for " + flag);
        }
        return args[index];
    }

    private static int parsePositiveInt(String raw, String flag) {
        try {
            int val = Integer.parseInt(raw);
            if (val <= 0) {
                throw new IllegalArgumentException(flag + " must be greater than 0");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for " + flag + ": " + raw);
        }
    }

    private static void printUsage() {
        System.out.println("""
                Conway's Game of Life (1990s ANSI Console Edition)

                Usage:
                  java GameOfLifeApp [options]

                Options:
                  -w, --width <n>       Grid width in columns (default: 80)
                  -H, --height <n>      Grid height in rows (default: 24)
                  --fps <n>             Target frames per second (default: 20)
                  -p, --pattern <name>  Starter pattern: glider, blinker, beacon, rpentomino
                  -r, --random          Random noise mode (default if no pattern is given)
                  -x <n>                Pattern X coordinate (defaults to centered)
                  -y <n>                Pattern Y coordinate (defaults to centered)
                  --seed <n>            Optional RNG seed for --random mode
                  --color               Enable ANSI colors (default)
                  --no-color            Disable ANSI colors
                  -h, --help            Show this help message
                """);
    }
}
