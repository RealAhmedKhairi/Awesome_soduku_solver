package com.awesomesudoku.solver;
import java.lang.classfile.ClassFile.Option;
import java.util.Optional;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ForkJoinPool;

import com.awesomesudoku.model.SudokuBoard;

public class ParallelSudokuSolver implements SudokuSolver {

    public static final int THRESHOLD = 3;
    private final int threshold;
    private final AtomicBoolean solved = new AtomicBoolean(false); 
    
    public ParallelSudokuSolver() {
        this(THRESHOLD);
    }

    public ParallelSudokuSolver(int threshold){
        if (threshold < 0 || threshold > 3){
            throw new IllegalArgumentException("Threshold must be >= 0 and less <= 3");
        }
        this.threshold = threshold;
    }

    public Optional<SudokuBoard> solve(SudokuBoard board) {
        SudokuBoard copy = board.clone();

        if(!SequentialSudokuSolver.hasValidClues(board)) 
            return Optional.empty();

        solved.set(false);

        SudokuBoard result = ForkJoinPool.commonPool().invoke(new SolveTask(copy, 0));
        return Optional.ofNullable(result);            
    }

    private class SolveTask extends RecursiveTask<SudokuBoard>{
        private final SudokuBoard board;
        private final int depth;

        public SolveTask (SudokuBoard board , int depth){
            this.board = board;
            this.depth = depth;
        }
        @Override 
        protected SudokuBoard compute(){
            return null ;
        }
    }
}
