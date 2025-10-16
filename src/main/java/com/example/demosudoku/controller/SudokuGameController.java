package com.example.demosudoku.controller;

import com.example.demosudoku.model.game.Game;
import com.example.demosudoku.model.game.GameAbstract;
import com.example.demosudoku.model.game.GameAbstract;
import com.example.demosudoku.model.game.Game;
import com.example.demosudoku.model.board.Position;
import com.example.demosudoku.view.SudokuWelcomeStage;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.Parent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for sudoku-game-view.fxml.
 * Initializes Game, wires buttons (help, restart, exit) and navigates to stats scene on win.
 */
public class SudokuGameController implements Initializable {

    @FXML private GridPane boardGridPane;
    @FXML private Label timeLabel;
    @FXML private Button btnHelp;
    @FXML private Button btnRestart;
    @FXML private Button btnExit;

    private Game game;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        game = new Game(boardGridPane);
        // pass label for timer updates
        game.setTimeLabel(timeLabel);
        game.startGame();

        // wire buttons
        btnHelp.setOnAction(e -> {
            boolean ok = game.insertHelp();
            if (!ok) {
                new com.example.demosudoku.utils.AlertBox().showAlert("Ayuda", "No hay celdas vacías con candidatos válidos", javafx.scene.control.Alert.AlertType.INFORMATION);
            }
        });

        btnRestart.setOnAction(e -> game.restart());

        btnExit.setOnAction(e -> {
            // close this stage and show welcome stage again
            try {
                SudokuWelcomeStage.getInstance();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            // close current stage
            Stage s = (Stage) boardGridPane.getScene().getWindow();
            s.close();
        });
    }

    /**
     * Called by external code (if needed) to show stats screen.
     * We will open a modal stats window when the board becomes complete: the Game currently
     * stops the timer but the controller may be the one to navigate to stats.
     */
    public void showStatsScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/demosudoku/stats-view.fxml"));
            Parent root = loader.load();
            StatsController ctrl = loader.getController();
            ctrl.setData(/* playerName */ "Player", game.getSecondsElapsed(), game.getHintsUsed(), game.getMistakes());
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Statistics");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
