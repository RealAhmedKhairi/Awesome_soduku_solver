package com.awesomesudoku.solver;
import java.util.Optional;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicBoolean;

import com.awesomesudoku.model.SudokuBoard;

public class ParallelSudokuSolver implements SudokuSolver {

    public static final int THRESHOLD = 3;
    private final int threshold ;
    private final AtomicBoolean solved = new AtomicBoolean(false); 
    
    public ParallelSudokuSolver() {
        this(THRESHOLD);
    }

    public ParallelSudokuSolver(int threshold){
        if (threshold < 0){
            throw new IllegalArgumentException("Threshold must be >= 0");
        }
        this.threshold = threshold;
    }

    public Optional<SudokuBoard> solve(SudokuBoard board) {
        return Optional.empty();
    }

    private class SolveTask extends RecursiveTask<SudokuBoard>{
        private final SudokuBoard board ;
        private final int depth ;

        public SolveTask (SudokuBoard board , int depth){
            this.board = board ;
            this.depth = depth ;
        }
        @Override 
        protected SudokuBoard compute(){
            return null ;
        }
    }
}
