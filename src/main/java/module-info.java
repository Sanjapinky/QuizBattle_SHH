module at.technikum.quizbattle {
    requires javafx.controls;
    requires javafx.fxml;


    opens at.technikum.quizbattle to javafx.fxml;
    exports at.technikum.quizbattle;
    exports at.technikum.quizbattle.controller;
    opens at.technikum.quizbattle.controller to javafx.fxml;
    exports at.technikum.quizbattle.game;
    opens at.technikum.quizbattle.game to javafx.fxml;
}