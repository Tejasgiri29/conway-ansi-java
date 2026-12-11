import java.util.Locale;

public final class Patterns {
    private static final int[][] GLIDER = {
        {0, 1, 0},
        {0, 0, 1},
        {1, 1, 1}
    };

    private static final int[][] BLINKER = {
        {1, 1, 1}
    };

    private static final int[][] BEACON = {
        {1, 1, 0, 0},
        {1, 1, 0, 0},
        {0, 0, 1, 1},
        {0, 0, 1, 1}
    };

    private static final int[][] R_PENTOMINO = {
        {0, 1, 1},
        {1, 1, 0},
        {0, 1, 0}
    };

    private Patterns() {
    }

    public static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        return name.trim()
                .toLowerCase(Locale.ROOT)
                .replace("-", "")
                .replace("_", "");
    }

    public static boolean isKnownPattern(String name) {
        return switch (normalizeName(name)) {
            case "glider", "blinker", "beacon", "rpentomino" -> true;
            default -> false;
        };
    }

    public static void placePattern(Grid grid, String name, Integer customX, Integer customY) {
        int[][] matrix = switch (normalizeName(name)) {
            case "glider" -> GLIDER;
            case "blinker" -> BLINKER;
            case "beacon" -> BEACON;
            case "rpentomino" -> R_PENTOMINO;
            default -> throw new IllegalArgumentException("Unknown pattern: " + name);
        };

        int patHeight = matrix.length;
        int patWidth = matrix[0].length;

        int startX = (customX != null) ? customX : (grid.getWidth() - patWidth) / 2;
        int startY = (customY != null) ? customY : (grid.getHeight() - patHeight) / 2;

        for (int dy = 0; dy < patHeight; dy++) {
            for (int dx = 0; dx < patWidth; dx++) {
                if (matrix[dy][dx] == 1) {
                    grid.setCell(startX + dx, startY + dy, true);
                }
            }
        }
    }
}
