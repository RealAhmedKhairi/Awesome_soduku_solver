package com.awesomesudoku.solver;
import java.util.Optional;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ForkJoinPool;
import java.util.ArrayList;
import java.util.List;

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

        if(!SequentialSudokuSolver.hasValidClues(copy)) 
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
            if (solved.get()) 
                return null ;
            if (depth>=threshold){
                if(SequentialSudokuSolver.solveFrom(board, solved)){
                    solved.set(true) ;
                    return board;
                }
                return null ;
            }
            int[] cell = SequentialSudokuSolver.findAnEmptyCell(board);
            if (cell == null ){
                solved.set(true) ;
                return board ;
            }
            
            int row = cell[0] ;
            int col = cell[1] ;
            List<SolveTask> subTasks = new ArrayList<>();

            for (int digit = 1 ; digit <= SudokuBoard.SIZE ; digit ++ ){
                if (board.isValidMove(row, col, digit)){
                    SudokuBoard next = board.clone();
                    next.set(row, col, digit);
                    subTasks.add(new SolveTask(next, depth+1 ));

                }
            }
            if (subTasks.isEmpty()){
                return null ;
            }
            for (int i = 0 ; i < subTasks.size()-1 ; i++ ){ 
                subTasks.get(i).fork();
            }
            SudokuBoard result = subTasks.get(subTasks.size()-1).compute();

            for (int i = 0 ; i < subTasks.size()-1 ; i++){
                SudokuBoard subresult = subTasks.get(i).join();
                if (result==null && subresult!= null)
                    result = subresult;
            }
            return result ;

        }
    }
}
