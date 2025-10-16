package com.example.demosudoku.model.board;

/**
 * Lightweight value object to represent a cell coordinate.
 * Used as a key for Maps storing the solution or other position-indexed data.
 */
public record Position(int row, int col) { }
