package app.ui;

import app.GridData;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public class GridCanvas extends Canvas {

    // Current square cell size in pixels
    private int cell = 20;
    private int offX = 0, offY = 0;
    private int rows = 0, cols = 0;

    @FunctionalInterface
    public interface CellClick {
        void onCell(int row, int col);
    }

    private CellClick clickHandler, dragHandler;

    public GridCanvas() {
        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            int[] rc = toCell(e.getX(), e.getY());
            if (rc != null && clickHandler != null) {
                clickHandler.onCell(rc[0], rc[1]);
            }
        });

        addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            int[] rc = toCell(e.getX(), e.getY());
            if (rc != null && dragHandler != null) {
                dragHandler.onCell(rc[0], rc[1]);
            }
        });
    }

    public void onClick(CellClick cb) {
        this.clickHandler = cb;
    }

    public void onDrag(CellClick cb) {
        this.dragHandler = cb;
    }

    public int getCellSize() {
        return cell;
    }

    // Turn mouse x/y into row/col, or null if outside the grid
    private int[] toCell(double x, double y) {
        if (cell <= 0) {
            return null;
        }
        int c = (int) Math.floor((x - offX) / cell);
        int r = (int) Math.floor((y - offY) / cell);
        if (r < 0 || c < 0 || r >= rows || c >= cols) {
            return null;
        }
        return new int[] { r, c };
    }

    public void draw(GridData g, int[][] overlay) {
        this.rows = g.rows;
        this.cols = g.cols;

        var gc = getGraphicsContext2D();
        double W = getWidth(), H = getHeight();
        gc.clearRect(0, 0, W, H);

        // Pick a square cell that fits and center the grid
        cell = (int) Math.max(6, Math.floor(Math.min(W / g.cols, H / g.rows)));
        int drawW = cell * g.cols;
        int drawH = cell * g.rows;
        offX = (int) Math.floor((W - drawW) / 2);
        offY = (int) Math.floor((H - drawH) / 2);

        Color teal = Color.web("#14b8a6");
        Color teal2 = Color.web("#0ea5a4");

        gc.setLineWidth(1);
        for (int r = 0; r < g.rows; r++) {
            for (int c = 0; c < g.cols; c++) {
                double x = offX + c * cell;
                double y = offY + r * cell;

                if (g.walls[r][c]) {
                    gc.setFill(Color.color(0.2, 0.2, 0.25, 0.75));
                    gc.fillRect(x, y, cell - 1, cell - 1);
                } else {
                    gc.setStroke(Color.color(0, 0, 0, 0.12));
                    gc.strokeRect(x + 0.5, y + 0.5, cell - 1, cell - 1);
                }

                if (overlay != null) {
                    int code = overlay[r][c];
                    if (code == 1) {
                        // frontier cells
                        gc.setStroke(teal2);
                        gc.strokeRect(x + 2, y + 2, cell - 4, cell - 4);
                    } else if (code == 2) {
                        // visited cells
                        gc.setFill(Color.color(0, 0, 0, 0.18));
                        gc.fillRect(x + 2, y + 2, cell - 4, cell - 4);
                    } else if (code == 3) {
                        // final path
                        gc.setFill(teal);
                        gc.fillRect(x + cell * 0.2, y + cell * 0.2, cell * 0.6, cell * 0.6);
                    }
                }
            }
        }

        // Start = ring, goal = filled dot
        double sx = offX + g.sx * cell + cell / 2.0;
        double sy = offY + g.sy * cell + cell / 2.0;
        double gx = offX + g.gx * cell + cell / 2.0;
        double gy = offY + g.gy * cell + cell / 2.0;

        gc.setStroke(teal2);
        gc.strokeOval(sx - cell * 0.35, sy - cell * 0.35, cell * 0.7, cell * 0.7);
        gc.setFill(teal);
        gc.fillOval(gx - cell * 0.3, gy - cell * 0.3, cell * 0.6, cell * 0.6);
    }
}