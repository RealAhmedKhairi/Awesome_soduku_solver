# Awesome Sudoku Solver

A Java 21 implementation of a `9x9` Sudoku solver comparing single-threaded recursive backtracking against a parallel Fork/Join solver, complete with a CLI benchmark runner and a JavaFX desktop interface.

## What's Inside

- **Unified solver interface (`SudokuSolver`)**: Both solvers implement `Optional<SudokuBoard> solve(SudokuBoard board)`, validating initial clues up front and returning `Optional.empty()` on conflicting or unsolvable boards without mutating the input grid.
- **Sequential backtracking (`SequentialSudokuSolver`)**: Depth-first trial of digits `1-9` on empty cells with row, column, and `3x3` box validation (`isValidMove`) and in-place backtracking.
- **Fork/Join parallel search (`ParallelSudokuSolver`)**: Uses `ForkJoinPool.commonPool()` and `RecursiveTask<SudokuBoard>` to fork valid candidate branches across cloned boards up to `THRESHOLD = 3`, then switches to sequential search with a shared `AtomicBoolean` early-exit flag.
- **JavaFX GUI (`SudokuGuiApp`)**: Side-by-side Sequential and Parallel solver views with a preset puzzle selector, shaded initial clues, reset support, and millisecond solve timing.
- **Benchmark & threshold runner (`SudokuExperiment`)**: Runs JVM warmup iterations, averages solve times over 5 `System.nanoTime()` runs across 11 puzzles (`easy1-3`, `medium1-3`, `hard1-5`), verifies `isComplete()` on every output, and compares cutoff thresholds `0..3` on `hard3`.

## Project Structure

```text
.
├── pom.xml
└── src
    ├── main
    │   ├── java/com/awesomesudoku
    │   │   ├── model/SudokuBoard.java                # 9x9 grid state, rule checks, and deep clone()
    │   │   ├── io/SudokuIO.java                      # File, classpath resource, and array loaders
    │   │   ├── solver/SudokuSolver.java              # Common solver interface
    │   │   ├── solver/SequentialSudokuSolver.java    # Single-threaded backtracking + cutoff worker
    │   │   ├── solver/ParallelSudokuSolver.java      # ForkJoinPool RecursiveTask solver (THRESHOLD = 3)
    │   │   ├── gui/SudokuGuiApp.java                 # JavaFX entry point and mode switcher
    │   │   ├── gui/SolverPageView.java               # 9x9 board view, controls, and ms timer
    │   │   ├── gui/PuzzlePreset.java                 # Built-in puzzle presets for the GUI
    │   │   └── experiment/SudokuExperiment.java      # Warmup, runtime benchmarks, and threshold tuning
    │   └── resources/puzzles                         # 11 text puzzles (3 easy, 3 medium, 5 hard)
    └── test/java/com/awesomesudoku                   # JUnit 5 tests for board rules, I/O, and solvers
```

## Getting Started

Requires **Java 21 (JDK)** and **Apache Maven 3.8.6+**.

```bash
git clone https://github.com/RealAhmedKhairi/Awesome_soduku_solver.git
cd Awesome_soduku_solver
mvn compile
```

### Running the GUI & Benchmarks

Launch the JavaFX desktop app:

```bash
mvn javafx:run
```

Run the CLI benchmark and threshold-tuning suite:

```bash
mvn compile exec:java
```

### Running Tests

Execute the JUnit 5 test suite (`SudokuBoardTest`, `SudokuIOTest`, `SudokuSolverTest`):

```bash
mvn test
```

## How the Parallel Solver Works

Splitting every recursive call into a separate thread creates far more scheduling and memory-copying overhead than actual search work. `ParallelSudokuSolver` controls this with two mechanisms:

1. **Depth Cutoff (`THRESHOLD = 3`)**:
   At `depth < 3`, each valid digit on the next empty cell is placed on a deep-cloned `SudokuBoard` and forked as a child `SolveTask` (computing the last branch inline on the current worker thread before joining forked subtasks). Once `depth >= 3`, the worker stops cloning boards and runs `SequentialSudokuSolver.solveFrom(board, solved)` in place.

2. **Cross-Thread Early Termination (`AtomicBoolean`)**:
   Sudoku only needs one valid completion if the puzzle is well-formed. Workers check `solved.get()` before expanding new candidates and bail out immediately once another thread claims a complete board via `solved.compareAndSet(false, true)`.

In our benchmarks, Easy and Medium puzzles finish in under `0.6 ms` sequentially, so Fork/Join scheduling and board cloning make parallel runs slower (`0.09x-0.81x`). On deep backtracking trees where early sequential branches hit long dead ends, parallel workers explore alternative top-level digits concurrently, reaching `2.50x` speedup on `hard2` (`5.97 ms` vs `2.39 ms`) and `154.10x` on `hard3` (`4287.97 ms` vs `27.83 ms`).

## Documentation

Class design, UML diagrams, backtracking details, and benchmark tables are available in the [Project Documentation (Google Doc)](https://docs.google.com/document/d/1FHt4Dtqy8Q8RHJ4qPbu5aA72Vjs9vOJFcTb-DkeRKiI/edit).
