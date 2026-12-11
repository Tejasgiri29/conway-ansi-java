import java.io.PrintStream;

public final class AnsiRenderer {
    private static final String ESC = "\u001B";
    private static final String RESET = ESC + "[0m";
    private static final String CLEAR_SCREEN = ESC + "[2J";
    private static final String CURSOR_HOME = ESC + "[H";
    private static final String HIDE_CURSOR = ESC + "[?25l";
    private static final String SHOW_CURSOR = ESC + "[?25h";

    private static final String LIVE_COLOR = ESC + "[1;32m";
    private static final String DEAD_COLOR = ESC + "[2;90m";
    private static final String BAR_COLOR = ESC + "[1;36m";

    private final PrintStream out;
    private final boolean colorEnabled;
    private boolean initialized;
    private boolean cursorHidden;

    public AnsiRenderer(PrintStream out, boolean colorEnabled) {
        this.out = out;
        this.colorEnabled = colorEnabled;
    }

    public void initScreen() {
        out.print(HIDE_CURSOR);
        cursorHidden = true;
        out.print(CLEAR_SCREEN + CURSOR_HOME);
        out.flush();
        initialized = true;
    }

    public void render(Grid grid, String modeLabel, int targetFps) {
        if (!initialized) {
            initScreen();
        }

        int width = grid.getWidth();
        int height = grid.getHeight();
        int playfieldRows = Math.max(1, height - 1);

        StringBuilder sb = new StringBuilder(width * (playfieldRows + 2) + 256);
        sb.append(CURSOR_HOME);

        String status = String.format(
                " // CONWAY 199X // MODE: %-11s | GEN: %06d | ALIVE: %05d | FPS: %2d | CTRL+C EXIT ",
                modeLabel.toUpperCase(),
                grid.getGeneration(),
                grid.getLiveCount(),
                targetFps
        );
        if (status.length() > width) {
            status = status.substring(0, width);
        } else if (status.length() < width) {
            status = status + " ".repeat(width - status.length());
        }

        if (colorEnabled) {
            sb.append(BAR_COLOR).append(status).append(RESET);
        } else {
            sb.append(status);
        }
        sb.append('\n');

        for (int y = 0; y < playfieldRows; y++) {
            for (int x = 0; x < width; x++) {
                boolean alive = grid.isAlive(x, y);
                if (colorEnabled) {
                    if (alive) {
                        sb.append(LIVE_COLOR).append('#').append(RESET);
                    } else {
                        sb.append(DEAD_COLOR).append('.').append(RESET);
                    }
                } else {
                    sb.append(alive ? '#' : '.');
                }
            }
            if (y < playfieldRows - 1) {
                sb.append('\n');
            }
        }

        out.print(sb.toString());
        out.flush();
    }

    public void cleanup() {
        out.print(RESET);
        if (cursorHidden) {
            out.print(SHOW_CURSOR);
            cursorHidden = false;
        }
        out.print('\n');
        out.flush();
    }
}
