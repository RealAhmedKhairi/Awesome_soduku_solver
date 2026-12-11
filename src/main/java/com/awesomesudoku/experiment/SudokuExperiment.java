package com.awesomesudoku.experiment;

import com.awesomesudoku.io.SudokuIO;
import com.awesomesudoku.model.SudokuBoard;
import com.awesomesudoku.solver.ParallelSudokuSolver;
import com.awesomesudoku.solver.SequentialSudokuSolver;
import com.awesomesudoku.solver.SudokuSolver;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SudokuExperiment {

    private static final int WARMUP_RUNS = 3;
    private static final int BENCHMARK_RUNS = 5;

    private static final ArrayList<String> easyPaths = new ArrayList<>(List.of(
            "src/main/resources/puzzles/easy/easy1.txt",
            "src/main/resources/puzzles/easy/easy2.txt",
            "src/main/resources/puzzles/easy/easy3.txt"));

    private static final ArrayList<String> mediumPaths = new ArrayList<>(List.of(
            "src/main/resources/puzzles/medium/medium1.txt",
            "src/main/resources/puzzles/medium/medium2.txt",
            "src/main/resources/puzzles/medium/medium3.txt"));

    private static final ArrayList<String> hardPaths = new ArrayList<>(List.of(
            "src/main/resources/puzzles/hard/hard1.txt",
            "src/main/resources/puzzles/hard/hard2.txt",
            "src/main/resources/puzzles/hard/hard3.txt",
            "src/main/resources/puzzles/hard/hard4.txt",
            "src/main/resources/puzzles/hard/hard5.txt"));

    private static long measureRunTime(SudokuSolver solver, SudokuBoard board) {
        long totalNanos = 0;

        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long start = System.nanoTime();
            Optional<SudokuBoard> solved = solver.solve(board);
            long end = System.nanoTime();

            if (solved.isEmpty() || !solved.get().isComplete()) {
                throw new IllegalStateException("Solver failed to produce a valid complete solution!");
            }
            totalNanos += (end - start);
        }

        return totalNanos / BENCHMARK_RUNS;
    }

    private static void warmUp(SudokuSolver sequential, SudokuSolver parallel, SudokuBoard board) {
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sequential.solve(board);
            parallel.solve(board);
        }
    }

    private static void runDifficultyGroup(
            String difficulty,
            List<String> paths,
            SudokuSolver sequential,
            SudokuSolver parallel) {

        for (String path : paths) {
            String puzzleName = new File(path).getName().replace(".txt", "");
            SudokuBoard board = SudokuIO.loadFromFile(path);

            long seqNanos = measureRunTime(sequential, board);
            long parNanos = measureRunTime(parallel, board);

            double seqMs = seqNanos / 1_000_000.0;
            double parMs = parNanos / 1_000_000.0;
            double speedup = (double) seqNanos / parNanos;

            System.out.printf("%-12s | %-10s | %15.3f | %15.3f | %9.2fx%n",
                    puzzleName, difficulty, seqMs, parMs, speedup);
        }
    }

    public static void main(String[] args) {
        SudokuSolver sequentialSolver = new SequentialSudokuSolver();
        SudokuSolver parallelSolver = new ParallelSudokuSolver();

        SudokuBoard samplePuzzle = SudokuIO.loadFromFile(hardPaths.get(0));
        System.out.println("=== Sample Puzzle (hard1) - Initial Board ===");
        SudokuIO.printBoard(samplePuzzle);

        Optional<SudokuBoard> sampleSolution = parallelSolver.solve(samplePuzzle);
        System.out.println("\n=== Sample Puzzle (hard1) - Solved Board ===");
        sampleSolution.ifPresent(SudokuIO::printBoard);

        warmUp(sequentialSolver, parallelSolver, samplePuzzle);

        System.out.println("\n=== Runtime Comparison (Average of " + BENCHMARK_RUNS + " runs) ===");
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-12s | %-10s | %15s | %15s | %10s%n",
                "Puzzle", "Difficulty", "Sequential (ms)", "Parallel (ms)", "Speedup");
        System.out.println("--------------------------------------------------------------------------");

        runDifficultyGroup("Easy", easyPaths, sequentialSolver, parallelSolver);
        runDifficultyGroup("Medium", mediumPaths, sequentialSolver, parallelSolver);
        runDifficultyGroup("Hard", hardPaths, sequentialSolver, parallelSolver);

        System.out.println("--------------------------------------------------------------------------");

        SudokuBoard hardestBoard = SudokuIO.loadFromFile(hardPaths.get(2));
        long baseSeqNanos = measureRunTime(sequentialSolver, hardestBoard);

        System.out.println("\n=== Parallel Threshold Tuning on hard3 ===");
        System.out.println("--------------------------------------------------------");
        System.out.printf("%-10s | %15s | %15s%n", "Threshold", "Parallel (ms)", "Speedup vs Seq");
        System.out.println("--------------------------------------------------------");

        for (int threshold = 0; threshold <= ParallelSudokuSolver.THRESHOLD; threshold++) {
            SudokuSolver tunedParallel = new ParallelSudokuSolver(threshold);
            long parNanos = measureRunTime(tunedParallel, hardestBoard);
            double parMs = parNanos / 1_000_000.0;
            double speedup = (double) baseSeqNanos / parNanos;
            System.out.printf("%-10d | %15.3f | %14.2fx%n", threshold, parMs, speedup);
        }
        System.out.println("--------------------------------------------------------");
    }
}
