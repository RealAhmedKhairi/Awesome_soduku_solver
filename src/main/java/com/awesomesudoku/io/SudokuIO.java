package com.awesomesudoku.io;

import com.awesomesudoku.model.SudokuBoard;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Reads Sudoku puzzles from text files and prints boards. */
public class SudokuIO {

    // loadFromFile method reads a Sudoku puzzle from a text file and returns a SudokuBoard object
    public static SudokuBoard loadFromFile(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file).stream() //reads all lines from the file and returns a List of Strings, where each String is a line from the file
                .map(String::trim)          // removes leading and trailing whitespace from each line
                .filter(s -> !s.isEmpty())  // filters out any empty lines from the list of lines
                .toList();
        if (lines.size() != 9) {
            throw new IllegalArgumentException(file + ": expected 9 lines but found " + lines.size());
        }
        int[][] values = new int[9][9]; // this is a temporary 2D array to convert the lines of text into a 2D array of integers
        for (int r = 0; r < 9; r++) {
            String line = lines.get(r); // get the line that contains the values for the current row
            if (line.length() != 9) {
                throw new IllegalArgumentException(file + ": line " + (r + 1) + " must have 9 digits");
            }
            for (int c = 0; c < 9; c++) {
                char ch = line.charAt(c); // get each character in the line and convert it to an integer
                if (ch < '0' || ch > '9') {
                    throw new IllegalArgumentException(file + ": bad character '" + ch + "' on line " + (r + 1));
                }
                values[r][c] = ch - '0'; //put conversion of character to integer into the temporary 2D array
            }
        }
        return new SudokuBoard(values); //start the constructor of SudokuBoard class and pass the temporary 2D array to it
    }


    // loadFromArray method if you already have an array, you don't need to convert anything like in loadfromfile method
    public static SudokuBoard loadFromArray(int[][] values) {
        return new SudokuBoard(values);
    }


    // print method prints a SudokuBoard object to the console
    public static void print(SudokuBoard board) {
        System.out.print(format(board));
    }


    // format method returns a string representation of a SudokuBoard object
    public static String format(SudokuBoard board) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 9; r++) {
            if (r % 3 == 0 && r != 0) sb.append("------+-------+------\n"); // add a horizontal line after every 3 rows
            for (int c = 0; c < 9; c++) {
                if (c % 3 == 0 && c != 0) sb.append("| ");  // add a vertical line after every 3 columns
                int v = board.get(r, c);
                sb.append(v == 0 ? "." : String.valueOf(v));
                if (c != 8) sb.append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}