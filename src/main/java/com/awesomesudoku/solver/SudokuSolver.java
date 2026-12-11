package com.awesomesudoku.solver;

import com.awesomesudoku.model.SudokuBoard;
import java.util.Optional;

public interface SudokuSolver {
    Optional<SudokuBoard> solve(SudokuBoard board);
}
