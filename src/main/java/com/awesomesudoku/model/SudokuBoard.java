package com.awesomesudoku.model;

public class SudokuBoard {
    public static final int SIZE = 9; // fields
    private static final int BOX = 3;

/*
2D array called grid with 9 Rows, 9 columns and ofcourse storing integers
becareful grid start from 0 to 8  forexample grid[0][0] is the first cell in the first row and first column
grid[8][8] is the last cell in the last row and last column
*/  
    private final int[][] grid = new int[SIZE][SIZE];   // array called grid with 9 rows and 9 columns to store the values of the Sudoku board



    // constructor
    public SudokuBoard(int[][] values) {                                        // receive 2D array 
        if (values == null || values.length != SIZE) {                          // check if the array is null or not 9 rows
            throw new IllegalArgumentException("Board must have 9 rows");     // illegalArgumentException we use it if the input is not valid and it is a class in java libray
        }
        for (int r = 0; r < SIZE; r++) {                                       
            if (values[r] == null || values[r].length != SIZE) {                    // check if there is null like r(row)=0 means first row doesn't appear or length of the rows is not equal to 9
                throw new IllegalArgumentException("Row " + r + " must have 9 columns"); 
            }
            for (int c = 0; c < SIZE; c++) {                                    //Nested loop to check each cell in the 2D array
                if (values[r][c] < 0 || values[r][c] > 9) {
                    throw new IllegalArgumentException("Cell (" + r + "," + c + ") must be 0-9");
                }
                grid[r][c] = values[r][c];   // values will come from the constructor and we will assign it to the grid array
            }
        }
    }

    // checkbounds method
    private static void checkBounds(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException(
                    "Cell (" + row + "," + col + ") is outside the 9x9 board");
        }
    }

    // get and set methods, by the way we will need these methods in sudokusolver class inshaAllah

    public int get(int row, int col) {      // gets the value of the cell at the specified row and column
        checkBounds(row, col);
        return grid[row][col];
    }

    public void set(int row, int col, int value) {  // int value is the difference between get and set method, set method is used to set the value of the cell at the specified row and column
        checkBounds(row, col);
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Value must be between 0 and 9");
        }
        grid[row][col] = value;
    }


    // isValidMove method
    public boolean isValidMove(int row, int col, int value) {
        checkBounds(row, col);
        if (value < 1 || value > 9)         // check if the value is between 1 and 9, because in Sudoku, the numbers used are from 1 to 9
            return false;

        for (int c = 0; c < SIZE; c++) {
            if (grid[row][c] == value)      // check if the value is already present in the same row because if it is present in the same row, then it is not a valid move
                return false;
        }
        for (int r = 0; r < SIZE; r++) {
            if (grid[r][col] == value)      // check if the value is already present in the same column because if it is present in the same column, then it is not a valid move
                return false;
        }
        int boxRow = (row / BOX) * BOX;         // boxRow, boxcol to find the starting row and column of the box 
        int boxCol = (col / BOX) * BOX;
        for (int r = boxRow; r < boxRow + BOX; r++) {       // for loop to check the row values inside 3*3 box
            for (int c = boxCol; c < boxCol + BOX; c++) {   //the nested for loop to check the column values inside 3*3 box
                if (grid[r][c] == value)                    // if the value is already present in the same box, then it is not a valid move
                    return false;
            }
        }
        return true; // if the value is not present in the same row, column and box, then it is a valid move  
    }


    // isComplete method
    public boolean isComplete() {            // to check if the Sudoku board is complete, we will check if all the cells are filled with values from 1 to 9 and if all the values are valid moves
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {    // we use nested loop to review each cell in the grid 
                int v = grid[r][c];             // v is a variable to store the value of the cell
                if (v == 0)                     // it means the cell is empty, so the board is not complete
                    return false;
                grid[r][c] = 0;             // temporarily empty the cell, because isValidMove would find v in this same cell and wrongly return false
                boolean ok = isValidMove(r, c, v);
                grid[r][c] = v;
                if (!ok)
                    return false;
            }
        }
        return true;
    }

    // clone method it is very important when we are solving the Sudoku board because we will need to create a copy of the board to try different moves without affecting the original board
    @Override
    public SudokuBoard clone() {  
        return new SudokuBoard(grid);
    }
}