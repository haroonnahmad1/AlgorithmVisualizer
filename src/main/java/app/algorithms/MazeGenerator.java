package app.algorithms;

import app.GridData;
import java.util.Random;

/**
 * Recursive backtracker maze.
 * We start fully blocked and carve by turning walls[r][c] = false.
 * Works best with odd rows/cols so corridors are 1-cell wide.
 */
public class MazeGenerator {

    public static GridData carve(int rows, int cols) {
        boolean[][] w = new boolean[rows][cols];

        // Start with everything blocked
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                w[r][c] = true;
            }
        }

        GridData g = new GridData(rows, cols, w);

        // Put start/goal inside the border
        g.sy = 1;
        g.sx = 1;
        g.gy = rows - 2;
        g.gx = cols - 2;

        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        Random rnd = new Random();

        carveFrom(g, g.sy, g.sx, dirs, rnd);

        // Ensure endpoints are open
        g.walls[g.sy][g.sx] = false;
        g.walls[g.gy][g.gx] = false;
        return g;
    }

    private static void carveFrom(GridData g, int r, int c, int[][] dirs, Random rnd) {
        g.walls[r][c] = false;

        // Shuffle directions
        for (int i = dirs.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int[] t = dirs[i];
            dirs[i] = dirs[j];
            dirs[j] = t;
        }

        // Step 2 cells at a time so walls stay thick and knock down wall between
        for (int[] d : dirs) {
            int nr = r + d[0] * 2;
            int nc = c + d[1] * 2;
            if (nr <= 0 || nr >= g.rows - 1 || nc <= 0 || nc >= g.cols - 1) {
                continue;
            }
            if (!g.walls[nr][nc]) {
                continue; // already carved
            }
            g.walls[r + d[0]][c + d[1]] = false;
            carveFrom(g, nr, nc, dirs, rnd);
        }
    }
}