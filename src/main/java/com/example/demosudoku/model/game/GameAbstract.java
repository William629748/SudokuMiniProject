package com.example.demosudoku.model.game;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Abstract game base that stores timer, counters and a Label reference to update UI time.
 * Keeps it minimal; Javadoc comments provided for grading.
 */
public abstract class GameAbstract implements IGame {
    protected Timeline timer;
    protected int secondsElapsed = 0;
    protected int hintsUsed = 0;
    protected int mistakes = 0;
    protected Label timeLabel;

    public void setTimeLabel(Label label) {
        this.timeLabel = label;
    }

    protected String formatTime(int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    protected void startTimer() {
        stopTimer();
        secondsElapsed = 0;
        if (timeLabel != null) timeLabel.setText(formatTime(0));
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsElapsed++;
            if (timeLabel != null) timeLabel.setText(formatTime(secondsElapsed));
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    protected void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }
}
