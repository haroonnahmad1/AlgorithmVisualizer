package app;

import app.algorithms.BFS;
import app.algorithms.DFS;
import app.algorithms.Dijkstra;
import app.algorithms.MazeGenerator;
import app.ui.GridCanvas;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

    // UI pieces
    private GridCanvas canvas;
    private TextField rowsField, colsField;
    private Slider densitySlider, speedSlider;
    private ChoiceBox<String> algoChoice;
    private Label infoLabel, measureLabel;

    private enum EditMode {
        WALLS, SET_START, SET_GOAL
    }

    private EditMode mode = EditMode.WALLS;

    // Grid and recorded animation frames
    private GridData grid;
    private final List<int[][]> frames = new ArrayList<>();
    private AnimationTimer timer;

    @Override
    public void start(Stage stage) {
        // Start with a small random map
        grid = GridData.random(21, 31, 0.20);

        // Canvas where we draw the grid
        canvas = new GridCanvas();
        canvas.setWidth(920);
        canvas.setHeight(560);
        canvas.onClick(this::handleCell);
        canvas.onDrag(this::handleCellDrag);

        // Controls
        algoChoice = new ChoiceBox<>();
        algoChoice.getItems().addAll("BFS", "DFS", "Dijkstra");
        algoChoice.setValue("BFS");

        rowsField = new TextField("21");
        colsField = new TextField("31");
        rowsField.setPrefColumnCount(4);
        colsField.setPrefColumnCount(4);

        densitySlider = new Slider(0, 0.6, 0.20); // wall density for randomize
        speedSlider = new Slider(0.05, 2.0, 0.9); // playback speed

        Button applySizeBtn = new Button("Apply Size");
        Button resetBtn = new Button("Random Obstacles");
        Button mazeBtn = new Button("Maze");
        Button runBtn = new Button("Run");

        // Edit mode radio buttons
        ToggleGroup tg = new ToggleGroup();
        RadioButton rbWalls = new RadioButton("Walls");
        rbWalls.setToggleGroup(tg);
        rbWalls.setSelected(true);
        RadioButton rbStart = new RadioButton("Set Start");
        rbStart.setToggleGroup(tg);
        RadioButton rbGoal = new RadioButton("Set Goal");
        rbGoal.setToggleGroup(tg);

        tg.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == rbStart) {
                mode = EditMode.SET_START;
            } else if (b == rbGoal) {
                mode = EditMode.SET_GOAL;
            } else {
                mode = EditMode.WALLS;
            }
        });

        // First row of controls
        GridPane row1 = new GridPane();
        row1.setHgap(10);
        row1.setVgap(6);
        row1.add(new Label("Algorithm"), 0, 0);
        row1.add(algoChoice, 0, 1);
        row1.add(new Label("Rows"), 1, 0);
        row1.add(rowsField, 1, 1);
        row1.add(new Label("Cols"), 2, 0);
        row1.add(colsField, 2, 1);
        row1.add(new Label("Obstacles"), 3, 0);
        row1.add(densitySlider, 3, 1);
        row1.add(new Label("Speed"), 4, 0);
        row1.add(speedSlider, 4, 1);

        FlowPane modes = new FlowPane(10, 8, rbWalls, rbStart, rbGoal);
        FlowPane actions = new FlowPane(10, 10, applySizeBtn, resetBtn, mazeBtn, runBtn);
        modes.setPrefWrapLength(600);
        actions.setPrefWrapLength(700);

        Label legend = new Label("Legend: teal outline = frontier, gray = visited, teal box = path");
        legend.getStyleClass().add("legend");

        measureLabel = new Label(measureText());
        infoLabel = new Label("Ready.");
        infoLabel.getStyleClass().add("results");

        // Help box that explains the run results
        TextArea resultsHelpText = new TextArea(
                """
                        What the results mean

                        • Time (ms): Raw algorithm time for the search only (not animation).
                        • Visited (nodes): Count of grid cells processed by the algorithm.
                        • Path length: # of cells in the final path (includes start + goal).
                        • Relaxations: Dijkstra-only — how many times a shorter distance was found.
                          Each time the algorithm discovers a better (shorter) route to a node, it updates that node’s distance.
                          In other words, it measures how often Dijkstra improves its current best paths during the search.

                        Notes:
                        • The Speed slider changes playback speed, not measured time.
                        • If no path exists, Path length = 0.
                        """);
        resultsHelpText.setEditable(false);
        resultsHelpText.setWrapText(true);
        resultsHelpText.setPrefRowCount(7);
        resultsHelpText.setMaxWidth(Double.MAX_VALUE);

        TitledPane resultsHelp = new TitledPane("What the results mean", resultsHelpText);
        resultsHelp.setExpanded(false);
        resultsHelp.setMaxWidth(Double.MAX_VALUE);

        VBox toolbar = new VBox(10, row1, modes, actions, legend, measureLabel, infoLabel, resultsHelp);
        toolbar.setPadding(new Insets(12));
        toolbar.getStyleClass().add("toolbar");

        // Card wrapper for the canvas so it resizes nicely
        StackPane card = new StackPane();
        card.setPadding(new Insets(12));
        card.getStyleClass().add("card");

        Pane surface = new Pane();
        surface.setMinSize(0, 0);
        surface.setPrefSize(920, 560);
        surface.prefWidthProperty().bind(
                card.widthProperty().subtract(card.getPadding().getLeft() + card.getPadding().getRight()));
        surface.prefHeightProperty().bind(
                card.heightProperty().subtract(card.getPadding().getTop() + card.getPadding().getBottom()));

        canvas.setManaged(false);
        canvas.setLayoutX(0);
        canvas.setLayoutY(0);
        surface.getChildren().add(canvas);
        card.getChildren().add(surface);

        // Keep canvas size in sync with the surface
        surface.widthProperty().addListener((o, a, b) -> {
            double w = b.doubleValue();
            if (w > 0 && Math.abs(canvas.getWidth() - w) > 0.5) {
                canvas.setWidth(w);
                canvas.draw(grid, null);
            }
        });
        surface.heightProperty().addListener((o, a, b) -> {
            double h = b.doubleValue();
            if (h > 0 && Math.abs(canvas.getHeight() - h) > 0.5) {
                canvas.setHeight(h);
                canvas.draw(grid, null);
            }
        });

        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(card);
        root.setPadding(new Insets(12));

        Scene scene = new Scene(root, 1120, 760);
        var css = getClass().getResource("/app.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Algorithm Visualizer");
        stage.setScene(scene);
        stage.show();

        // First paint
        canvas.draw(grid, null);

        // Button actions
        applySizeBtn.setOnAction(e -> {
            stopTimer();
            applySize();
        });
        resetBtn.setOnAction(e -> {
            stopTimer();
            randomize();
        });
        mazeBtn.setOnAction(e -> {
            stopTimer();
            maze();
        });
        runBtn.setOnAction(e -> {
            stopTimer();
            runAlgo();
        });
    }

    // ----- mouse handlers -----

    private void handleCell(int r, int c) {
        if (r < 0 || c < 0 || r >= grid.rows || c >= grid.cols) {
            return;
        }

        switch (mode) {
            case SET_START -> {
                grid.sy = r;
                grid.sx = c;
                grid.walls[r][c] = false;
            }
            case SET_GOAL -> {
                grid.gy = r;
                grid.gx = c;
                grid.walls[r][c] = false;
            }
            case WALLS -> flipWall(r, c);
        }
        frames.clear();
        canvas.draw(grid, null);
        updateMeasurements();
    }

    private void handleCellDrag(int r, int c) {
        if (mode == EditMode.WALLS) {
            paintWall(r, c);
        }
    }

    private void flipWall(int r, int c) {
        if ((r == grid.sy && c == grid.sx) || (r == grid.gy && c == grid.gx)) {
            return;
        }
        grid.walls[r][c] = !grid.walls[r][c];
    }

    private void paintWall(int r, int c) {
        if (r < 0 || c < 0 || r >= grid.rows || c >= grid.cols) {
            return;
        }
        if ((r == grid.sy && c == grid.sx) || (r == grid.gy && c == grid.gx)) {
            return;
        }
        if (!grid.walls[r][c]) {
            grid.walls[r][c] = true;
            canvas.draw(grid, null);
        }
    }

    // ----- grid actions -----

    private void applySize() {
        int r = clamp(parseIntOr(rowsField.getText(), 21), 5, 151);
        int c = clamp(parseIntOr(colsField.getText(), 31), 5, 151);
        grid = GridData.random(r, c, densitySlider.getValue());
        frames.clear();
        canvas.draw(grid, null);
        updateMeasurements();
    }

    private void randomize() {
        grid = GridData.random(grid.rows, grid.cols, densitySlider.getValue());
        frames.clear();
        canvas.draw(grid, null);
        updateMeasurements();
    }

    private void maze() {
        // Use odd sizes so maze corridors look clean
        grid = MazeGenerator.carve(grid.rows | 1, grid.cols | 1);
        frames.clear();
        canvas.draw(grid, null);
        updateMeasurements();
    }

    private void runAlgo() {
        // Start and goal must always be open
        grid.walls[grid.sy][grid.sx] = false;
        grid.walls[grid.gy][grid.gx] = false;

        frames.clear();
        int[][] overlay = new int[grid.rows][grid.cols];
        Runnable push = () -> frames.add(copyOf(overlay));

        String which = algoChoice.getValue();
        long t0 = System.nanoTime();

        final int[] visited = { 0 };
        final int[] pathLen = { 0 };
        final int[] relax = { 0 }; // Dijkstra only

        if ("BFS".equals(which)) {
            BFS.run(grid,
                    (r, c) -> {
                        overlay[r][c] = 1;
                        push.run();
                    },
                    (r, c) -> {
                        overlay[r][c] = 2;
                        push.run();
                        visited[0]++;
                    },
                    (r, c) -> {
                        overlay[r][c] = 3;
                        push.run();
                        pathLen[0]++;
                    });
        } else if ("DFS".equals(which)) {
            DFS.run(grid,
                    (r, c) -> {
                        overlay[r][c] = 1;
                        push.run();
                    },
                    (r, c) -> {
                        overlay[r][c] = 2;
                        push.run();
                        visited[0]++;
                    },
                    (r, c) -> {
                        overlay[r][c] = 3;
                        push.run();
                        pathLen[0]++;
                    });
        } else {
            Dijkstra.run(grid,
                    (r, c) -> {
                        overlay[r][c] = 1;
                        push.run();
                    },
                    (r, c) -> {
                        overlay[r][c] = 2;
                        push.run();
                        visited[0]++;
                    },
                    (r, c) -> {
                        overlay[r][c] = 3;
                        push.run();
                        pathLen[0]++;
                    },
                    () -> relax[0]++);
        }

        long t1 = System.nanoTime();
        double elapsed = (t1 - t0) / 1e6;

        infoLabel.setText(String.format(
                "Run complete – %.1f ms | visited %d | path length %d | relaxations %d",
                elapsed, visited[0], pathLen[0], relax[0]));

        updateMeasurements();

        // Playback timer based on speed slider
        final double baseMs = 45.0;
        final double minMs = 5.0;
        final double delay = Math.max(minMs, baseMs / Math.max(0.05, speedSlider.getValue()));
        final long delayNs = (long) (delay * 1_000_000L);

        timer = new AnimationTimer() {
            int idx = 0;
            long last = 0;

            @Override
            public void handle(long now) {
                if (last == 0) {
                    last = now;
                }
                if (now - last < delayNs) {
                    return;
                }
                last = now;
                if (idx >= frames.size()) {
                    stopTimer();
                    return;
                }
                canvas.draw(grid, frames.get(idx++));
            }
        };
        timer.start();
    }

    // ----- helpers -----

    private void updateMeasurements() {
        measureLabel.setText(measureText());
    }

    private String measureText() {
        int r = (grid != null ? grid.rows : 0);
        int c = (grid != null ? grid.cols : 0);
        int cells = r * c;
        int px = canvas.getCellSize();
        return "Grid: " + r + " × " + c + " (" + cells + " cells) • cell ≈ " + px + " px";
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private static int parseIntOr(String s, int fb) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fb;
        }
    }

    private static int clamp(int n, int a, int b) {
        return Math.max(a, Math.min(b, n));
    }

    private static int[][] copyOf(int[][] src) {
        int[][] o = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            o[i] = src[i].clone();
        }
        return o;
    }

    public static void main(String[] args) {
        launch(args);
    }
}