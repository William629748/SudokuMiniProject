package com.example.demosudoku.model.board;

import javafx.scene.control.TextField;

/**
 * Represents a single cell in the 6x6 Sudoku. This class is a container for
 * the cell's row/column position, current value, whether it is fixed (given),
 * and a reference to its associated TextField for UI updates.
 *
 * This class intentionally avoids using primitive arrays to comply with the
 * requirement to use data structures (List/Map) instead of matrices.
 */
public class Cell {
    private final int row;
    private final int col;
    private int value;         // 0 means empty, 1..6 are values
    private boolean fixed;     // true if the value is part of the initial puzzle
    private TextField textField; // UI binding (can be null until created)

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.value = 0;
        this.fixed = false;
    }

    // getters / setters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public boolean isFixed() { return fixed; }
    public void setFixed(boolean fixed) { this.fixed = fixed; }
    public TextField getTextField() { return textField; }
    public void setTextField(TextField textField) { this.textField = textField; }

    /**
     * Utility key string for maps ("r,c").
     */
    public String key() {
        return row + "," + col;
    }

    @Override
    public String toString() {
        return "Cell[" + row + "," + col + "]=" + value + (fixed ? " (fixed)" : "");
    }
}
