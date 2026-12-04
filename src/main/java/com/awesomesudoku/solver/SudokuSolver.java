package com.awesomesudoku.solver;

import com.awesomesudoku.model.SudokuBoard;
import java.util.Optional;

public interface SudokuSolver {
    
/**
 * Solves the puzzle without changing the original board.
 * Returns empty if the puzzle has no solution.
 */
    Optional<SudokuBoard> solve(SudokuBoard board);
}