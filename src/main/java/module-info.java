module com.example.demosudoku {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;


    opens com.example.demosudoku to javafx.fxml;
    opens com.example.demosudoku.controller to javafx.fxml;
    exports com.example.demosudoku;
    opens com.example.demosudoku.model.board to javafx.fxml;
    opens com.example.demosudoku.model.game to javafx.fxml;

}