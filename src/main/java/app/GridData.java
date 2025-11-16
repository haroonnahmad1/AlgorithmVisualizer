package app;

import java.util.Random;

/**
 * Holds the grid for the visualizer.
 * rows/cols define size, walls[r][c] marks blocked cells.
 * (sx, sy) = start, (gx, gy) = goal.
 */
public class GridData {
    public final int rows, cols;
    public final boolean[][] walls;
    public int sx, sy, gx, gy;

    public GridData(int rows, int cols, boolean[][] walls) {
        this.rows = rows;
        this.cols = cols;
        this.walls = walls;

        // Default: start in top-left, goal in bottom-right
        this.sx = 0;
        this.sy = 0;
        this.gx = cols - 1;
        this.gy = rows - 1;

        // Make sure start and goal are open
        this.walls[sy][sx] = false;
        this.walls[gy][gx] = false;
    }

    // Build a random grid with a given wall density (0.0–1.0)
    public static GridData random(int rows, int cols, double density) {
        boolean[][] w = new boolean[rows][cols];
        Random rnd = new Random();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                w[r][c] = rnd.nextDouble() < density;
            }
        }
        GridData g = new GridData(rows, cols, w);
        // Keep endpoints clear
        g.walls[g.sy][g.sx] = false;
        g.walls[g.gy][g.gx] = false;
        return g;
    }

    // Simple bounds check
    public static boolean inBounds(int r, int c, int rows, int cols) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }
}