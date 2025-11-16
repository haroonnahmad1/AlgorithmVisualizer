package app.algorithms;

import app.GridData;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * Dijkstra's algorithm on the grid (unit weights).
 * Uses callbacks so the UI can mark frontier, visited cells, and path.
 */
public final class Dijkstra {

    @FunctionalInterface
    public interface CellCb {
        void apply(int r, int c);
    }

    private static final int INF = 1_000_000_000;

    public static void run(
            GridData g,
            CellCb frontier,
            CellCb visit,
            CellCb pathCell,
            Runnable onRelax) {
        int R = g.rows, C = g.cols;
        int[][] dist = new int[R][C];
        boolean[][] done = new boolean[R][C];
        int[][] pr = new int[R][C];
        int[][] pc = new int[R][C];

        for (int r = 0; r < R; r++) {
            Arrays.fill(dist[r], INF);
            Arrays.fill(pr[r], -1);
            Arrays.fill(pc[r], -1);
        }

        // Node stores distance and position
        record Node(int d, int r, int c) implements Comparable<Node> {
            @Override
            public int compareTo(Node o) {
                return Integer.compare(d, o.d);
            }
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();

        dist[g.sy][g.sx] = 0;
        pq.add(new Node(0, g.sy, g.sx));
        frontier.apply(g.sy, g.sx);

        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

        while (!pq.isEmpty()) {
            Node cur = pq.poll();
            int r = cur.r, c = cur.c;
            if (done[r][c]) {
                continue;
            }
            done[r][c] = true;
            visit.apply(r, c);

            if (r == g.gy && c == g.gx) {
                break;
            }

            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (!GridData.inBounds(nr, nc, R, C)) {
                    continue;
                }
                if (g.walls[nr][nc]) {
                    continue;
                }

                int nd = dist[r][c] + 1; // unit edge cost
                if (nd < dist[nr][nc]) {
                    dist[nr][nc] = nd;
                    pr[nr][nc] = r;
                    pc[nr][nc] = c;
                    pq.add(new Node(nd, nr, nc));
                    frontier.apply(nr, nc);
                    if (onRelax != null) {
                        onRelax.run();
                    }
                }
            }
        }

        // Rebuild path if goal is reachable
        if (pr[g.gy][g.gx] != -1 || (g.gy == g.sy && g.gx == g.sx)) {
            int r = g.gy, c = g.gx;
            while (!(r == g.sy && c == g.sx)) {
                pathCell.apply(r, c);
                int tr = pr[r][c], tc = pc[r][c];
                if (tr == -1) {
                    break;
                }
                r = tr;
                c = tc;
            }
            pathCell.apply(g.sy, g.sx);
        }
    }
}