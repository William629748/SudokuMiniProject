package com.example.demosudoku.model.board;

import java.util.*;

/**
 * Generator for 6x6 Sudoku puzzles (blocks 2x3). It generates a full solution
 * then removes numbers trying to keep a unique solution while leaving a
 * specified number of clues per block.
 *
 * The generator uses List<Cell> (no matrices) as intermediate and returns
 * a list and a Map<Position,Integer> solution to be consumed by BoardService.
 */
public class Generator {
    private final Random rnd = new Random();
    private final Solver solver = new Solver();

    /**
     * Generates a puzzle and the solution.
     *
     * @param numbersPerBlock how many clues to leave in each 2x3 block (e.g. 2)
     * @return a pair: first = list of Cell (puzzle with 0 for empties),
     *         second = Map<Position,Integer> full solution values.
     */
    public Pair<java.util.List<Cell>, Map<Position,Integer>> generate(int numbersPerBlock) {
        // We'll attempt multiple times until success
        for (int attempt = 0; attempt < 30; attempt++) {
            int[][] full = new int[6][6];
            if (!fillFullSolution(full)) continue;
            // convert full into cells & solution map
            java.util.List<Cell> cells = new ArrayList<>();
            Map<Position,Integer> solution = new HashMap<>();
            for (int r=0;r<6;r++){
                for (int c=0;c<6;c++){
                    Cell cell = new Cell(r,c);
                    cell.setValue(full[r][c]);
                    cell.setFixed(true); // temporarily mark
                    cells.add(cell);
                    solution.put(new Position(r,c), full[r][c]);
                }
            }
            // Now remove per block, ensuring uniqueness
            if (removeToPerBlock(cells, numbersPerBlock)) {
                // mark fixed based on remaining clues
                for (Cell cell : cells) cell.setFixed(cell.getValue() != 0);
                return new Pair<>(cells, solution);
            }
        }
        // fallback: return full board as puzzle (rare)
        java.util.List<Cell> fallback = new ArrayList<>();
        Map<Position,Integer> sol = new HashMap<>();
        for (int r=0;r<6;r++) for (int c=0;c<6;c++){
            Cell cell = new Cell(r,c);
            cell.setValue((r*3 + c) % 6 + 1); // deterministic fallback
            cell.setFixed(true);
            fallback.add(cell);
            sol.put(new Position(r,c), cell.getValue());
        }
        return new Pair<>(fallback, sol);
    }

    /** Remove cells in each 2x3 block trying to keep uniqueness. */
    private boolean removeToPerBlock(java.util.List<Cell> cells, int numbersPerBlock) {
        // helper map from pos->cell for quick access
        Map<String, Cell> map = new HashMap<>();
        for (Cell cell : cells) map.put(cell.key(), cell);

        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 2; bc++) {
                int startR = br * 2, startC = bc * 3;
                List<Cell> blockCells = new ArrayList<>();
                for (int r = startR; r < startR + 2; r++)
                    for (int c = startC; c < startC + 3; c++)
                        blockCells.add(map.get(r + "," + c));
                Collections.shuffle(blockCells, rnd);
                int toRemove = 6 - numbersPerBlock;
                for (Cell candidate : blockCells) {
                    if (toRemove <= 0) break;
                    int old = candidate.getValue();
                    candidate.setValue(0);
                    // count solutions
                    int sols = solver.countSolutions(cells, 2);
                    if (sols != 1) {
                        candidate.setValue(old); // revert
                    } else {
                        toRemove--;
                    }
                }
                if (toRemove > 0) return false; // failed for this block
            }
        }
        return true;
    }

    /** Fill a full valid 6x6 solution using backtracking */
    private boolean fillFullSolution(int[][] board) {
        for (int r=0;r<6;r++) for (int c=0;c<6;c++) board[r][c]=0;
        return backtrackFill(board, 0, 0);
    }

    private boolean backtrackFill(int[][] board, int row, int col) {
        if (row == 6) return true;
        int nextR = (col == 5) ? row + 1 : row;
        int nextC = (col == 5) ? 0 : col + 1;
        List<Integer> values = new ArrayList<>();
        for (int v=1; v<=6; v++) values.add(v);
        Collections.shuffle(values, rnd);
        for (int v : values) {
            if (isValid(board, row, col, v)) {
                board[row][col] = v;
                if (backtrackFill(board, nextR, nextC)) return true;
                board[row][col] = 0;
            }
        }
        return false;
    }

    private boolean isValid(int[][] board, int row, int col, int val) {
        for (int c=0;c<6;c++) if (board[row][c]==val) return false;
        for (int r=0;r<6;r++) if (board[r][col]==val) return false;
        int sr = (row/2)*2, sc = (col/3)*3;
        for (int r=sr;r<sr+2;r++) for (int c=sc;c<sc+3;c++) if (board[r][c]==val) return false;
        return true;
    }

    /** Simple pair container */
    public static class Pair<A,B>{
        public final A first;
        public final B second;
        public Pair(A a,B b){ this.first=a; this.second=b; }
    }
}
