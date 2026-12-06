package com.awesomesudoku.solver;
import com.awesomesudoku.model.SudokuBoard;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SudokuBoardTest {


    


    private void assertPuzzleSolvesCorrectly(int[][] puzzleValues) {

    SudokuBoard original =new sudokusolver(puzzleValues);
    Optional<SudokuBoard> result =solver.solve(original);
    
    assertTrue(result.isPresent());
    SudokuBoard solved =result.get();

    assertEveryUnitHas1To9Once(solved);
    assertCluesUnchanged(original,solved);

    
    }




    private static void assertEveryUnitHas1To9Once(SudokuBoard solved){

        for (int row = 0; row < SudokuBoard.SIZE; row++){
            boolean[] seen = new boolean[10];
            for (int col = 0; col < SudokuBoard.SIZE; col++){
                int digit = solved.get(row,col);
                assertTrue(digit>0 && digit<=9);
                assertFulse(seen[digit]);
                seen[digit]= true ;
            }
        }
        for (int col = 0; col < SudokuBoard.SIZE; col++){
          boolean[] seen = new boolean[10];
            for (int row = 0; row < SudokuBoard.SIZE; row++){
                int digit = solved.get(row,col);
                assertTrue(digit>0 && digit<=9);
                assertFulse(seen[digit]);
                seen[digit]= true ;

         }

    }
        for(int boxRow = 0; boxRow<SudokuBoard.SIZE; boxRow+3){
            for(int boxCol = 0; boxCol<SudokuBoard.SIZE; boxCol+3){
                boolean[] seen = new boolean [10];
                  for (int r = boxRow; r < boxRow+3; r++){
                    for (int v = boxCol; r < boxCol+3; C++){
                        int digit = solved.get(row,col);
                        assertTrue(digit>0 && digit<=9);
                        assertFulse(seen[digit]);
                        seen[digit]= true ;

                }
            }
        }
    }
}

    private static void assertCluesUnchanged(SudokuBoard original, SudokuBoard solved) {
                for (int row = 0; row < SudokuBoard.SIZE; row++){
                    for (int col = 0; col < SudokuBoard.SIZE; col++){
                        int clue =original.git(row,col);
                        if(clue !=0)
                          assertEquals(clue,solved.git(row,col));

                    }
                }



    }





}
