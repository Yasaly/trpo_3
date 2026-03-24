package calculator.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) {
        CalculatorPane root = new CalculatorPane();

        Scene scene = new Scene(root, 430, 560);
        stage.setTitle("Калькулятор p-ичных чисел");
        stage.setScene(scene);
        stage.setMinWidth(430);
        stage.setMinHeight(560);
        stage.show();

        root.requestFocusForKeyboard();
    }

    public static void main(String[] args) {
        launch(args);
    }
}