package com.awesomesudoku.gui;

import com.awesomesudoku.io.SudokuIO;
import com.awesomesudoku.model.SudokuBoard;

public enum PuzzlePreset {
    EASY_1("easy1", "Easy", "/puzzles/easy/easy1.txt"),
    EASY_2("easy2", "Easy", "/puzzles/easy/easy2.txt"),
    EASY_3("easy3", "Easy", "/puzzles/easy/easy3.txt"),
    MEDIUM_1("medium1", "Medium", "/puzzles/medium/medium1.txt"),
    MEDIUM_2("medium2", "Medium", "/puzzles/medium/medium2.txt"),
    MEDIUM_3("medium3", "Medium", "/puzzles/medium/medium3.txt"),
    HARD_1("hard1", "Hard", "/puzzles/hard/hard1.txt"),
    HARD_2("hard2", "Hard", "/puzzles/hard/hard2.txt"),
    HARD_3("hard3", "Hard", "/puzzles/hard/hard3.txt"),
    HARD_4("hard4", "Hard", "/puzzles/hard/hard4.txt"),
    HARD_5("hard5", "Hard", "/puzzles/hard/hard5.txt");

    private final String id;
    private final String difficulty;
    private final String resourcePath;

    PuzzlePreset(String id, String difficulty, String resourcePath) {
        this.id = id;
        this.difficulty = difficulty;
        this.resourcePath = resourcePath;
    }

    public String getId() {
        return id;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public SudokuBoard loadBoard() {
        return SudokuIO.loadFromFile("src/main/resources" + resourcePath);
    }

    @Override
    public String toString() {
        return id + " (" + difficulty + ")";
    }
}
