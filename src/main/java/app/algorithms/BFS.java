package app.algorithms;

import app.GridData;
import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Breadth-first search on the grid.
 * Uses callbacks so the UI can highlight frontier, visited cells, and final
 * path.
 */
public class BFS {

    @FunctionalInterface
    public interface Step {
        void apply(int r, int c);
    }

    public static Result run(GridData g, Step onFrontier, Step onVisit, Step onPath) {
        int R = g.rows, C = g.cols;

        boolean[][] seen = new boolean[R][C];
        int[][] pr = new int[R][C]; // parent row
        int[][] pc = new int[R][C]; // parent col

        for (int r = 0; r < R; r++) {
            for (int c = 0; c < C; c++) {
                pr[r][c] = -1;
                pc[r][c] = -1;
            }
        }

        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[] { g.sy, g.sx });
        seen[g.sy][g.sx] = true;
        onFrontier.apply(g.sy, g.sx);

        int visited = 0;
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!q.isEmpty()) {
            int[] cur = q.remove();
            int r = cur[0], c = cur[1];

            onVisit.apply(r, c);
            visited++;

            if (r == g.gy && c == g.gx) {
                break;
            }

            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (!GridData.inBounds(nr, nc, R, C)) {
                    continue;
                }
                if (g.walls[nr][nc] || seen[nr][nc]) {
                    continue;
                }
                seen[nr][nc] = true;
                pr[nr][nc] = r;
                pc[nr][nc] = c;
                q.add(new int[] { nr, nc });
                onFrontier.apply(nr, nc);
            }
        }

        // Reconstruct path
        int r = g.gy, c = g.gx;
        if (pr[r][c] == -1 && !(r == g.sy && c == g.sx)) {
            return new Result(null, visited);
        }

        java.util.List<int[]> path = new java.util.ArrayList<>();
        while (!(r == g.sy && c == g.sx)) {
            path.add(new int[] { r, c });
            onPath.apply(r, c);
            int tr = pr[r][c], tc = pc[r][c];
            r = tr;
            c = tc;
        }
        path.add(new int[] { g.sy, g.sx });
        java.util.Collections.reverse(path);
        return new Result(path, visited);
    }

    public static class Result {
        public final java.util.List<int[]> path;
        public final int visited;

        public Result(java.util.List<int[]> path, int visited) {
            this.path = path;
            this.visited = visited;
        }
    }
}