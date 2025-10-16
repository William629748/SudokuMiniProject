package com.example.demosudoku.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Controller for stats-view.fxml. Displays time, hints used and mistakes.
 */
public class StatsController {

    @FXML private Label lblPlayer;
    @FXML private Label lblTime;
    @FXML private Label lblHints;
    @FXML private Label lblMistakes;
    @FXML private Button btnClose;

    public void setData(String player, int seconds, int hints, int mistakes) {
        lblPlayer.setText(player);
        int m = seconds / 60;
        int s = seconds % 60;
        lblTime.setText(String.format("%02d:%02d", m, s));
        lblHints.setText(String.valueOf(hints));
        lblMistakes.setText(String.valueOf(mistakes));
    }

    @FXML
    private void initialize() {
        btnClose.setOnAction(e -> {
            Stage s = (Stage) btnClose.getScene().getWindow();
            s.close();
        });
    }
}
