package interpreter.view.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;


public class InterpreterApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        stage.setScene(new Scene(new VBox(), 760, 420)); //empty window for step 1
        stage.setTitle("Toy interpreter - select a program");
        stage.show();
    }
}
