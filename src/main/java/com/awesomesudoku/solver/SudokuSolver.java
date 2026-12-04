package com.awesomesudoku.solver;
import java.util.Optional;

import com.awesomesudoku.model.SudokuBoard;

public interface SudokuSolver{

    Optional<SudokuBoard> solve(SudokuBoard board);
    
}