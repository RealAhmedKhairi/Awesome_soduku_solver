package com.awesomesudoku.gui;

import com.awesomesudoku.model.SudokuBoard;
import com.awesomesudoku.solver.ParallelSudokuSolver;
import com.awesomesudoku.solver.SequentialSudokuSolver;
import com.awesomesudoku.solver.SudokuSolver;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class SolverPageView extends VBox {

    private final boolean parallel;
    private final TextField[][] cells = new TextField[SudokuBoard.SIZE][SudokuBoard.SIZE];
    private final ComboBox<PuzzlePreset> puzzleBox = new ComboBox<>();
    private final Label timeLabel = new Label("Time: - ms");
    private final Label statusLabel = new Label("");

    private SudokuBoard currentInitialBoard;

    public SolverPageView(boolean parallel) {
        this.parallel = parallel;

        setSpacing(12);
        setPadding(new Insets(16));
        setAlignment(Pos.TOP_CENTER);

        Label title = new Label(parallel ? "Parallel Solver Page" : "Sequential Solver Page");
        title.setFont(new Font(18));

        puzzleBox.getItems().addAll(PuzzlePreset.values());
        puzzleBox.setOnAction(e -> loadSelectedPuzzle());

        Button solveBtn = new Button("Solve");
        solveBtn.setOnAction(e -> solvePuzzle());

        Button resetBtn = new Button("Reset");
        resetBtn.setOnAction(e -> loadSelectedPuzzle());

        HBox controls = new HBox(10, new Label("Puzzle:"), puzzleBox, solveBtn, resetBtn);
        controls.setAlignment(Pos.CENTER);

        GridPane boardGrid = createBoardGrid();

        HBox infoBar = new HBox(16, timeLabel, statusLabel);
        infoBar.setAlignment(Pos.CENTER);

        getChildren().addAll(title, controls, boardGrid, infoBar);

        puzzleBox.setValue(PuzzlePreset.EASY_1);
        loadSelectedPuzzle();
    }

    private GridPane createBoardGrid() {
        GridPane outerGrid = new GridPane();
        outerGrid.setHgap(6);
        outerGrid.setVgap(6);
        outerGrid.setAlignment(Pos.CENTER);

        GridPane[][] boxes = new GridPane[3][3];
        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 3; bc++) {
                GridPane box = new GridPane();
                box.setHgap(2);
                box.setVgap(2);
                boxes[br][bc] = box;
                outerGrid.add(box, bc, br);
            }
        }

        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                TextField tf = new TextField();
                tf.setPrefSize(38, 38);
                tf.setAlignment(Pos.CENTER);
                tf.setEditable(false);
                cells[r][c] = tf;
                boxes[r / 3][c / 3].add(tf, c % 3, r % 3);
            }
        }

        return outerGrid;
    }

    private void loadSelectedPuzzle() {
        PuzzlePreset preset = puzzleBox.getValue();
        if (preset == null) {
            return;
        }
        currentInitialBoard = preset.loadBoard();
        displayBoard(currentInitialBoard);
        timeLabel.setText("Time: - ms");
        statusLabel.setText("");
    }

    private void displayBoard(SudokuBoard board) {
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                int val = board.get(r, c);
                cells[r][c].setText(val == 0 ? "" : String.valueOf(val));

                if (currentInitialBoard != null && currentInitialBoard.get(r, c) != 0) {
                    cells[r][c].setStyle("-fx-control-inner-background: #cccccc; -fx-font-weight: bold;");
                } else {
                    cells[r][c].setStyle("");
                }
            }
        }
    }

    private void solvePuzzle() {
        if (currentInitialBoard == null) {
            return;
        }

        SudokuSolver solver = parallel
                ? new ParallelSudokuSolver()
                : new SequentialSudokuSolver();

        SudokuBoard copy = currentInitialBoard.clone();

        long start = System.nanoTime();
        Optional<SudokuBoard> solved = solver.solve(copy);
        long end = System.nanoTime();

        double timeMs = (end - start) / 1_000_000.0;
        timeLabel.setText(String.format("Time: %.3f ms", timeMs));

        if (solved.isPresent()) {
            displayBoard(solved.get());
            statusLabel.setText("Solved!");
        } else {
            statusLabel.setText("No solution");
        }
    }
}
