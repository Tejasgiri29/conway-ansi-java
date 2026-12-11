import java.util.Random;

public final class Grid {
    private final int width;
    private final int height;
    private boolean[][] cells;
    private boolean[][] nextCells;
    private int generation;
    private int liveCount;

    public Grid(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.cells = new boolean[height][width];
        this.nextCells = new boolean[height][width];
        this.generation = 0;
        this.liveCount = 0;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getGeneration() {
        return generation;
    }

    public int getLiveCount() {
        return liveCount;
    }

    public boolean isAlive(int x, int y) {
        int wx = wrap(x, width);
        int wy = wrap(y, height);
        return cells[wy][wx];
    }

    public void setCell(int x, int y, boolean alive) {
        int wx = wrap(x, width);
        int wy = wrap(y, height);
        if (cells[wy][wx] != alive) {
            cells[wy][wx] = alive;
            liveCount += alive ? 1 : -1;
        }
    }

    public void clear() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = false;
            }
        }
        generation = 0;
        liveCount = 0;
    }

    public void randomize(Random random, double aliveProbability) {
        clear();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean alive = random.nextDouble() < aliveProbability;
                cells[y][x] = alive;
                if (alive) {
                    liveCount++;
                }
            }
        }
    }

    public void step() {
        int nextLiveCount = 0;

        for (int y = 0; y < height; y++) {
            int yUp = (y - 1 + height) % height;
            int yDown = (y + 1) % height;

            for (int x = 0; x < width; x++) {
                int xLeft = (x - 1 + width) % width;
                int xRight = (x + 1) % width;

                int neighbors = 0;
                if (cells[yUp][xLeft]) neighbors++;
                if (cells[yUp][x]) neighbors++;
                if (cells[yUp][xRight]) neighbors++;
                if (cells[y][xLeft]) neighbors++;
                if (cells[y][xRight]) neighbors++;
                if (cells[yDown][xLeft]) neighbors++;
                if (cells[yDown][x]) neighbors++;
                if (cells[yDown][xRight]) neighbors++;

                boolean currentlyAlive = cells[y][x];
                boolean survivesOrBorn = currentlyAlive
                        ? (neighbors == 2 || neighbors == 3)
                        : (neighbors == 3);

                nextCells[y][x] = survivesOrBorn;
                if (survivesOrBorn) {
                    nextLiveCount++;
                }
            }
        }

        boolean[][] temp = cells;
        cells = nextCells;
        nextCells = temp;
        generation++;
        liveCount = nextLiveCount;
    }

    private static int wrap(int value, int bound) {
        int mod = value % bound;
        return mod < 0 ? mod + bound : mod;
    }
}
