package com.example.demosudoku.model.game;

import com.example.demosudoku.model.board.BoardService;
import com.example.demosudoku.model.board.Cell;
import com.example.demosudoku.model.board.Position;
import com.example.demosudoku.utils.AlertBox;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

/**
 * Concrete Game class that renders the board into a GridPane, attaches event handlers,
 * enforces input rules (1..6), provides help, restart and victory handling.
 *
 * Uses collections (List<Cell> and Map<Position,Integer>) internally instead of matrices.
 */
public class Game extends GameAbstract {

    private final GridPane grid;
    private BoardService boardService;
    private int selectedRow = -1, selectedCol = -1;

    public Game(GridPane grid) {
        this.grid = grid;
    }

    /**
     * Initialize a new board, render TextFields and start the timer.
     * The generator will produce puzzle with 2 numbers per 2x3 block.
     */
    @Override
    public void startGame() {
        // generate puzzle
        this.boardService = new BoardService(2); // 2 numbers per block
        List<Cell> cells = boardService.getCells();
        // clear grid
        grid.getChildren().clear();

        // create TextFields and bind to cells
        for (Cell cell : cells) {
            TextField tf = new TextField();
            tf.setPrefWidth(90);
            tf.setPrefHeight(90);
            tf.setBackground(Background.EMPTY);
            tf.setAlignment(Pos.CENTER);
            tf.getStyleClass().add("cell");

            int r = cell.getRow();
            int c = cell.getCol();
            if (cell.getValue() != 0) {
                tf.setText(String.valueOf(cell.getValue()));
                tf.setEditable(false);
            } else {
                tf.setText("");
                tf.setEditable(true);
            }
            cell.setTextField(tf);

            // block separators via style classes
            if ((c + 1) % 3 == 0 && c != 5) tf.getStyleClass().add("block-sep-right");
            if ((r + 1) % 2 == 0 && r != 5) tf.getStyleClass().add("block-sep-bottom");

            // click to select
            tf.setOnMouseClicked(e -> selectCell(r, c));

            // key handling
            tf.setOnKeyReleased(ev -> {
                KeyCode code = ev.getCode();
                handleKeyInput(tf, r, c, code);
            });

            grid.add(tf, c, r);
        }

        // reset stats and start timer
        hintsUsed = 0;
        mistakes = 0;
        startTimer();
    }

    private void selectCell(int row, int col) {
        // remove previous selected style
        if (selectedRow != -1 && selectedCol != -1) {
            boardService.getCell(selectedRow, selectedCol)
                    .flatMap(cell -> Optional.ofNullable(cell.getTextField()))
                    .ifPresent(tf -> tf.getStyleClass().remove("selected"));
        }
        selectedRow = row; selectedCol = col;
        boardService.getCell(row, col).flatMap(cell -> Optional.ofNullable(cell.getTextField()))
                .ifPresent(tf -> { if (!tf.getStyleClass().contains("selected")) tf.getStyleClass().add("selected"); } );
    }

    private void handleKeyInput(TextField tf, int row, int col, KeyCode code) {
        String input = tf.getText().trim();

        if (input.isEmpty()) {
            boardService.getCell(row, col).ifPresent(cell -> {
                if (!cell.isFixed()) cell.setValue(0);
            });
            tf.getStyleClass().removeAll("invalid","correct","incorrect");
            return;
        }

        // restrict to single char and digits
        if (input.length() > 1) {
            input = input.substring(0,1);
            tf.setText(input);
        }

        if (!input.matches("[1-6]")) {
            if (!tf.getStyleClass().contains("invalid")) tf.getStyleClass().add("invalid");
            mistakes++;
            return;
        } else {
            tf.getStyleClass().removeAll("invalid");
        }

        int val = Integer.parseInt(input);
        boardService.getCell(row, col).ifPresent(cell -> {
            if (cell.isFixed()) return; // ignore editing fixed cells
            cell.setValue(val);
            // validation: does it break rules?
            boolean ok = boardService.canPlace(row, col, val);
            if (!ok) {
                if (!tf.getStyleClass().contains("incorrect")) tf.getStyleClass().add("incorrect");
                mistakes++;
            } else {
                tf.getStyleClass().removeAll("incorrect");
            }
            // color correct vs incorrect vs neutral
            Integer solVal = boardService.getSolution().get(new Position(row,col));
            if (solVal != null && solVal == val) {
                tf.getStyleClass().removeAll("incorrect");
                if (!tf.getStyleClass().contains("correct")) tf.getStyleClass().add("correct");
            } else {
                tf.getStyleClass().removeAll("correct");
            }
        });

        // if board is complete and valid -> win
        if (boardService.isCompleteAndValid()) {
            onWin();
        }
    }

    /** Inserts a help in a random empty cell (fills with the correct solution value). */
    public boolean insertHelp() {
        Optional<Position> pos = boardService.pickRandomEmptyWithCandidates();
        if (pos.isEmpty()) return false;
        Position p = pos.get();
        boardService.fillWithSolution(p.row(), p.col());
        // update UI field
        boardService.getCell(p.row(), p.col()).ifPresent(cell -> {
            TextField tf = cell.getTextField();
            int value = cell.getValue();
            tf.setText(String.valueOf(value));
            if (!tf.getStyleClass().contains("hint")) tf.getStyleClass().add("hint");
        });
        hintsUsed++;
        // check win
        if (boardService.isCompleteAndValid()) onWin();
        return true;
    }

    /** Restart the game by resetting to initial puzzle (keeps givens) and resets timer & stats. */
    public void restart() {
        stopTimer();
        boardService.resetToInitial();
        // update UI texts and style classes
        for (Cell c : boardService.getCells()) {
            TextField tf = c.getTextField();
            if (c.getValue() == 0) {
                tf.setText("");
                tf.setEditable(!c.isFixed());
            } else {
                tf.setText(String.valueOf(c.getValue()));
                tf.setEditable(c.isFixed() ? false : true);
            }
            tf.getStyleClass().removeAll("invalid","hint","correct","incorrect","selected");
        }
        hintsUsed = 0;
        mistakes = 0;
        startTimer();
    }

    private void onWin() {
        stopTimer();
        // delegate to controller to show stats screen (controller can query game state)
        // but Game cannot directly load new scenes here; it will expose getters
    }

    // getters used by controller to build stats screen
    public int getSecondsElapsed() { return secondsElapsed; }
    public int getHintsUsed() { return hintsUsed; }
    public int getMistakes() { return mistakes; }
    public BoardService getBoardService() { return boardService; }
}
