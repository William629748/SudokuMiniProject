package com.example.demosudoku.model.board;

/**
 * Backtracking solver used to count solutions up to a limit.
 * It works on a 6x6 board represented by Map<Position,Integer> or via List<Cell>
 * by converting to a temporary 2D integer representation inside the solver.
 *
 * Public method countSolutions returns number of solutions found (may be >= limit).
 */
public class Solver {

    private int count;

    /**
     * Counts solutions of the given board represented as a list of cells.
     * The method will stop early if the number of found solutions >= limit.
     *
     * @param cells list of 36 Cell objects representing the board (row 0..5, col 0..5)
     * @param limit stop counting when reach this value
     * @return number of solutions found (may be >= limit)
     */
    public int countSolutions(java.util.List<Cell> cells, int limit) {
        // convert to int board temporarily for performance in recursion
        int[][] board = new int[6][6];
        for (Cell cell : cells) {
            board[cell.getRow()][cell.getCol()] = cell.getValue();
        }
        count = 0;
        backtrack(board, limit);
        return count;
    }

    private void backtrack(int[][] board, int limit) {
        if (count >= limit) return;
        int[] next = findEmpty(board);
        if (next == null) {
            count++;
            return;
        }
        int r = next[0], c = next[1];
        for (int v = 1; v <= 6; v++) {
            if (isValid(board, r, c, v)) {
                board[r][c] = v;
                backtrack(board, limit);
                board[r][c] = 0;
                if (count >= limit) return;
            }
        }
    }

    private int[] findEmpty(int[][] board) {
        for (int r = 0; r < 6; r++) for (int c = 0; c < 6; c++) if (board[r][c] == 0) return new int[]{r, c};
        return null;
    }

    private boolean isValid(int[][] board, int row, int col, int val) {
        for (int c = 0; c < 6; c++) if (board[row][c] == val) return false;
        for (int r = 0; r < 6; r++) if (board[r][col] == val) return false;
        int sr = (row / 2) * 2, sc = (col / 3) * 3;
        for (int r = sr; r < sr + 2; r++) for (int c = sc; c < sc + 3; c++) if (board[r][c] == val) return false;
        return true;
    }
}
