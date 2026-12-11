package com.awesomesudoku.solver;
import com.awesomesudoku.model.SudokuBoard;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SudokuSolverTest {



    private final SudokuSolver solver = new SequentialSudokuSolver();

    private static final int[][] EASY_1 = {
        {0, 0, 3, 0, 2, 0, 6, 0, 0},
        {9, 0, 0, 3, 0, 5, 0, 0, 1},
        {0, 0, 1, 8, 0, 6, 4, 0, 0},
        {0, 0, 8, 1, 0, 2, 9, 0, 0},
        {7, 0, 0, 0, 0, 0, 0, 0, 8},
        {0, 0, 6, 7, 0, 8, 2, 0, 0},
        {0, 0, 2, 6, 0, 9, 5, 0, 0},
        {8, 0, 0, 2, 0, 3, 0, 0, 9},
        {0, 0, 5, 0, 1, 0, 3, 0, 0}
    };

    private static final int[][] MEDIUM_1 = {
        {5, 3, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] HARD_1 = {
        {4, 0, 0, 0, 0, 0, 8, 0, 5},
        {0, 3, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 7, 0, 0, 0, 0, 0},
        {0, 2, 0, 0, 0, 0, 0, 6, 0},
        {0, 0, 0, 0, 8, 0, 4, 0, 0},
        {0, 0, 0, 0, 1, 0, 0, 0, 0},
        {0, 0, 0, 6, 0, 3, 0, 7, 0},
        {5, 0, 0, 2, 0, 0, 0, 0, 0},
        {1, 0, 4, 0, 0, 0, 0, 0, 0}
    };

    private static final int[][] HARD_2 = {
        {8, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 3, 6, 0, 0, 0, 0, 0},
        {0, 7, 0, 0, 9, 0, 2, 0, 0},
        {0, 5, 0, 0, 0, 7, 0, 0, 0},
        {0, 0, 0, 0, 4, 5, 7, 0, 0},
        {0, 0, 0, 1, 0, 0, 0, 3, 0},
        {0, 0, 1, 0, 0, 0, 0, 6, 8},
        {0, 0, 8, 5, 0, 0, 0, 1, 0},
        {0, 9, 0, 0, 0, 0, 4, 0, 0}
    };

    @Test
    void solvesEasy1() {
        assertPuzzleSolvesCorrectly(EASY_1);
    }

    @Test
    void solvesMedium1() {
        assertPuzzleSolvesCorrectly(MEDIUM_1);
    }

    @Test
    void solvesHard1() {
        assertPuzzleSolvesCorrectly(HARD_1);
    }

    @Test
    void solvesHard2() {
        assertPuzzleSolvesCorrectly(HARD_2);
    }

    @Test
    void doesNotChangeInputBoard() {
        SudokuBoard input = new SudokuBoard(EASY_1);
        SudokuBoard before = input.clone();

        Optional<SudokuBoard> result = solver.solve(input);
        assertTrue(result.isPresent());

        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                assertEquals(before.get(row, col), input.get(row, col));
            }
        }
    }

    @Test
    void returnsEmptyWhenNoSolution() {
        SudokuBoard conflictingClues = new SudokuBoard(EASY_1);
        conflictingClues.set(0, 0, 3);
        assertTrue(solver.solve(conflictingClues).isEmpty());

        int[][] deadEndGrid = new int[SudokuBoard.SIZE][SudokuBoard.SIZE];
        for (int col = 0; col < 8; col++) {
            deadEndGrid[0][col] = col + 1;
        }
        deadEndGrid[1][8] = 9;
        SudokuBoard deadEndBoard = new SudokuBoard(deadEndGrid);
        assertTrue(solver.solve(deadEndBoard).isEmpty());
    }
    


    private void assertPuzzleSolvesCorrectly(int[][] puzzleValues) {

    SudokuBoard original =new SudokuBoard(puzzleValues);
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
                assertFalse(seen[digit]);
                seen[digit]= true ;
            }
        }
        for (int col = 0; col < SudokuBoard.SIZE; col++){
          boolean[] seen = new boolean[10];
            for (int row = 0; row < SudokuBoard.SIZE; row++){
                int digit = solved.get(row,col);
                assertTrue(digit>0 && digit<=9);
                assertFalse(seen[digit]);
                seen[digit]= true ;

         }

    }
        for(int boxRow = 0; boxRow<SudokuBoard.SIZE; boxRow+=3){
            for(int boxCol = 0; boxCol<SudokuBoard.SIZE; boxCol+=3){
                boolean[] seen = new boolean [10];
                  for (int r = boxRow; r < boxRow+3; r++){
                    for (int c= boxCol; c < boxCol+3; c++){
                        int digit = solved.get(r,c);
                        assertTrue(digit>0 && digit<=9);
                        assertFalse(seen[digit]);
                        seen[digit]= true ;

                }
            }
        }
    }
}

    private static void assertCluesUnchanged(SudokuBoard original, SudokuBoard solved) {
                for (int row = 0; row < SudokuBoard.SIZE; row++){
                    for (int col = 0; col < SudokuBoard.SIZE; col++){
                        int clue =original.get(row,col);
                        if(clue !=0)
                          assertEquals(clue,solved.get(row,col));

                    }
                }



    }





}
