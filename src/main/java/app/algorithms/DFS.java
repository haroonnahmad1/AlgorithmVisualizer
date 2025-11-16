package app.algorithms;

import app.GridData;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Depth-first search using an explicit stack.
 * Not guaranteed to find the shortest path, but good for contrast with BFS.
 */
public class DFS {

    @FunctionalInterface
    public interface Step {
        void apply(int r, int c);
    }

    public static BFS.Result run(GridData g, Step onFrontier, Step onVisit, Step onPath) {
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

        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[] { g.sy, g.sx });
        onFrontier.apply(g.sy, g.sx);

        int visited = 0;
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!stack.isEmpty()) {
            int[] cur = stack.pop();
            int r = cur[0], c = cur[1];

            if (seen[r][c]) {
                continue;
            }
            seen[r][c] = true;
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
                if (pr[nr][nc] == -1) {
                    pr[nr][nc] = r;
                    pc[nr][nc] = c;
                }
                stack.push(new int[] { nr, nc });
                onFrontier.apply(nr, nc);
            }
        }

        // Build path
        int r = g.gy, c = g.gx;
        if (pr[r][c] == -1 && !(r == g.sy && c == g.sx)) {
            return new BFS.Result(null, visited);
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
        return new BFS.Result(path, visited);
    }
}