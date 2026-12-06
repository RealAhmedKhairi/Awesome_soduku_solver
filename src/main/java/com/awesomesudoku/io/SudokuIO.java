package com.awesomesudoku.io;
import com.awesomesudoku.model.SudokuBoard;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class SudokuIO {

    public static SudokuBoard loadFromFile(String path) {
        
        int[][] values = new int[9][9];
        try {
            File puzzle = new File(path);
            Scanner Reader = new Scanner(puzzle);

            int r = 0;
            while(Reader.hasNextLine() && r < 9) {
                String s = Reader.nextLine().trim();
                if(s.isEmpty()) 
                    continue;
                for (int i = 0; i < 9; i++) {
                    values[r][i] = s.charAt(i) - '0';
                }   
                r++;
            }
            Reader.close();
        }
        catch (IOException e) {
            System.err.println("An error occure: " + e);
        }

        SudokuBoard Board = new SudokuBoard(values);
        return Board;
    } 

    public static SudokuBoard loadFromArray(int[][] grid) {
        SudokuBoard Board = new SudokuBoard(grid);
        return Board;
    }

    public static void printBoard(SudokuBoard Board) {
        
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                System.out.print(Board.get(r, c));
            }
            System.out.println();
        }
    }
}
