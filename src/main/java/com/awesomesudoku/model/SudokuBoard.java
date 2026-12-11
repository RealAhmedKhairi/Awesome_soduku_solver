package com.awesomesudoku.model;

public class SudokuBoard {
    public static final int SIZE = 9;
    private static final int BOX = 3;

    private final int[][] grid = new int[SIZE][SIZE];

    public SudokuBoard(int[][] values) {
        if (values == null || values.length != SIZE) {
            throw new IllegalArgumentException("Board must have 9 rows");
        }
        for (int r = 0; r < SIZE; r++) {
            if (values[r] == null || values[r].length != SIZE) {
                throw new IllegalArgumentException("Row " + r + " must have 9 columns");
            }
            for (int c = 0; c < SIZE; c++) {
                if (values[r][c] < 0 || values[r][c] > 9) {
                    throw new IllegalArgumentException("Cell (" + r + "," + c + ") must be 0-9");
                }
                grid[r][c] = values[r][c];
            }
        }
    }

    private static void checkBounds(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException(
                    "Cell (" + row + "," + col + ") is outside the 9x9 board");
        }
    }

    public int get(int row, int col) {
        checkBounds(row, col);
        return grid[row][col];
    }

    public void set(int row, int col, int value) {
        checkBounds(row, col);
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Value must be between 0 and 9");
        }
        grid[row][col] = value;
    }

    public boolean isValidMove(int row, int col, int value) {
        checkBounds(row, col);
        if (value < 1 || value > 9)
            return false;

        for (int c = 0; c < SIZE; c++) {
            if (grid[row][c] == value)
                return false;
        }
        for (int r = 0; r < SIZE; r++) {
            if (grid[r][col] == value)
                return false;
        }
        int boxRow = (row / BOX) * BOX;
        int boxCol = (col / BOX) * BOX;
        for (int r = boxRow; r < boxRow + BOX; r++) {
            for (int c = boxCol; c < boxCol + BOX; c++) {
                if (grid[r][c] == value)
                    return false;
            }
        }
        return true;
    }

    public boolean isComplete() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int v = grid[r][c];
                if (v == 0)
                    return false;
                grid[r][c] = 0;
                boolean ok = isValidMove(r, c, v);
                grid[r][c] = v;
                if (!ok)
                    return false;
            }
        }
        return true;
    }

    @Override
    public SudokuBoard clone() {  
        return new SudokuBoard(grid);
    }
}
