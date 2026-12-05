package com.awesomesudoku.solver;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import com.awesomesudoku.model.SudokuBoard;

public class SequentialSudokuSolver implements SudokuSolver{

    
    protected static boolean hasValidClues(SudokuBoard board){
        for(int row = 0; row < SudokuBoard.SIZE; row++){
            for(int column = 0; column < SudokuBoard.SIZE; column++){
                int tempValue = board.get(row, column);
                if (tempValue == 0){
                    continue;
                }
                board.set(row, column, 0);
                boolean allowed = board.isValidMove(row, column, tempValue);
                board.set(row, column, tempValue);
                if (!allowed) {
                    return false;
                }
            }
            
        }
        
        return true;
    }
    
    @Override
    public Optional<SudokuBoard> solve(SudokuBoard board){
        SudokuBoard copy = board.clone();

        if(!hasValidClues(copy)){
            return Optional.empty();
        }

        if(solveFrom(copy)){
            return Optional.of(copy);
        }

        return Optional.empty();
    }
    
    protected static boolean solveFrom(SudokuBoard board){

        int[] cell = findAnEmptyCell(board);

        if(cell == null){
            return true;
        }

        int row = cell[0];
        int column = cell[1];

        for(int numberTrial = 1; numberTrial <= SudokuBoard.SIZE; numberTrial++){
            if(board.isValidMove(row, column, numberTrial)){
                board.set(row, column, numberTrial);
                
                if(solveFrom(board)){
                    return true;
                }
                else{
                    board.set(row, column, 0);
                }
            }
        }
        return false;

    }

    protected static boolean solveFrom(SudokuBoard board, AtomicBoolean solved) {
        
        if(solved.get()) {
            return false;
        }
        
        int[] cell = findAnEmptyCell(board);

        if (cell == null) {
            // @Mahmoud don't call compareAndSet another time when coding compute()
            // at depth >= threshold return board 
            return solved.compareAndSet(false, true);
        }

        int row = cell[0];
        int column = cell[1];

        for(int numberTrial = 1; numberTrial <= SudokuBoard.SIZE; numberTrial++) {

            if(solved.get()) {
                return false;
            }

            if(board.isValidMove(row, column, numberTrial)){
                board.set(row, column, numberTrial);
                
                if(solveFrom(board, solved)){
                    return true;
                }
                else{
                    board.set(row, column, 0);
                }
            }
        }

        return false;
    }

    protected static int[] findAnEmptyCell(SudokuBoard board){
        for(int row = 0; row < SudokuBoard.SIZE; row++){
            for(int column = 0; column < SudokuBoard.SIZE; column++){
                if(board.get(row, column) == 0){
                    return new int[] {row, column};
                }
            }
        }
        return null;
    }

    

}
