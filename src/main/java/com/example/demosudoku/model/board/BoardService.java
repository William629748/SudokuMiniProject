package com.example.demosudoku.model.board;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class that holds the board state (List<Cell>) and provides
 * validation helpers (rows/columns/blocks) using collections rather than arrays.
 *
 * This replaces matrix-based implementations: all logic uses Lists, Maps and Sets.
 */
public class BoardService {

    private final List<Cell> cells; // length 36
    private final Map<Position,Integer> solution; // the correct solution values
    private final Random random = new Random();

    /**
     * Generate a new puzzle with unique solution and numbersPerBlock clues.
     * The constructor uses Generator internally.
     *
     * @param numbersPerBlock number of initial numbers to leave in each 2x3 block
     */
    public BoardService(int numbersPerBlock) {
        Generator.Pair<List<Cell>, Map<Position,Integer>> r = new Generator().generate(numbersPerBlock);
        this.cells = r.first;
        this.solution = r.second;
    }

    public List<Cell> getCells() { return cells; }
    public Map<Position,Integer> getSolution() { return solution; }

    /** Return a cell by (row,col) using stream lookup. */
    public Optional<Cell> getCell(int row, int col) {
        return cells.stream().filter(c -> c.getRow()==row && c.getCol()==col).findFirst();
    }

    /** Return current value at position, 0 if empty */
    public int getValue(int row, int col) {
        return getCell(row,col).map(Cell::getValue).orElse(0);
    }

    /** Check if a value can be placed at row,col without violating Sudoku rules.
     * Uses collections rather than direct matrix indexing. */
    public boolean canPlace(int row, int col, int value) {
        // row check
        boolean inRow = cells.stream()
                .filter(c -> c.getRow() == row)
                .anyMatch(c -> c.getValue() == value && !(c.getRow()==row && c.getCol()==col));
        if (inRow) return false;
        // col check
        boolean inCol = cells.stream()
                .filter(c -> c.getCol() == col)
                .anyMatch(c -> c.getValue() == value && !(c.getRow()==row && c.getCol()==col));
        if (inCol) return false;
        // block check
        int sr = (row / 2) * 2;
        int sc = (col / 3) * 3;
        boolean inBlock = cells.stream()
                .filter(c -> c.getRow() >= sr && c.getRow() < sr+2 && c.getCol() >= sc && c.getCol() < sc+3)
                .anyMatch(c -> c.getValue() == value && !(c.getRow()==row && c.getCol()==col));
        return !inBlock;
    }

    /** Returns list of candidate values (1..6) for a position (row,col). */
    public List<Integer> getCandidates(int row, int col) {
        if (getValue(row,col) != 0) return Collections.emptyList();
        List<Integer> candidates = new ArrayList<>();
        for (int v=1; v<=6; v++) if (canPlace(row,col,v)) candidates.add(v);
        return candidates;
    }

    /** True if board has no empty cells and all placements are valid */
    public boolean isCompleteAndValid() {
        boolean noEmpty = cells.stream().allMatch(c -> c.getValue() >= 1 && c.getValue() <= 6);
        if (!noEmpty) return false;
        // verify uniqueness in rows/cols/blocks
        for (Cell c : cells) {
            int v = c.getValue();
            if (!canPlace(c.getRow(), c.getCol(), v)) return false;
        }
        return true;
    }

    /** Reset to initial puzzle: keep fixed values, clear others */
    public void resetToInitial() {
        // fixed flag was set by generator
        for (Cell c : cells) {
            if (!c.isFixed()) c.setValue(0);
        }
    }

    /** Fill a position with solution value (used by help) */
    public void fillWithSolution(int row, int col) {
        Position p = new Position(row, col);
        Integer val = solution.get(p);
        if (val != null) {
            getCell(row,col).ifPresent(cell -> {
                cell.setValue(val);
            });
        }
    }

    /** Pick a random empty cell that has at least one candidate; return Optional<Position> */
    public Optional<Position> pickRandomEmptyWithCandidates() {
        List<Position> possibles = cells.stream()
                .filter(c -> c.getValue() == 0)
                .filter(c -> !getCandidates(c.getRow(), c.getCol()).isEmpty())
                .map(c -> new Position(c.getRow(), c.getCol()))
                .collect(Collectors.toList());
        if (possibles.isEmpty()) return Optional.empty();
        return Optional.of(possibles.get(random.nextInt(possibles.size())));
    }
}
