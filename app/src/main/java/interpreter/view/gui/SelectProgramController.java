package interpreter.view.gui;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.view.Examples;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;

public class SelectProgramController {
    @FXML private ListView<IStmt> programs;
    @FXML private Button runButton;

    @FXML
    private void initialize(){
        programs.getItems().setAll(Examples.all());
        runButton.disableProperty().bind( programs.getSelectionModel().selectedItemProperty().isNull());
        programs.setOnMouseClicked( e -> {
            if (e.getClickCount() == 2 && !programs.getSelectionModel().isEmpty()) handleRun();
        });
    }

    @FXML
    private void handleRun() {
        IStmt program = programs.getSelectionModel().getSelectedItem();
        try{
            program.typecheck(new MyDictionary<>());
        } catch (MyException e) {
            new Alert(Alert.AlertType.ERROR,
                    "The program is not well typed:\n" + e.getMessage()).showAndWait();
        }
    }
}
