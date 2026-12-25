package interpreter.view.gui;

import interpreter.controller.Controller;
import interpreter.model.value.IValue;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import interpreter.model.PrgState;
import java.util.Collection;
import java.util.List;
import interpreter.exceptions.MyException;
import javafx.scene.control.Alert;

import java.util.Map;

public class ProgramViewController {
    @FXML private TextField stateCount;
    @FXML private ListView<Integer> prgStateIds;
    @FXML private ListView<String> exeStack, out, fileTable;
    @FXML private TableView<Map.Entry<String, IValue>> symTable;
    @FXML private TableColumn<Map.Entry<String, IValue>, String> symName, symValue;
    @FXML private TableView<Map.Entry<Integer, IValue>> heap;
    @FXML private TableColumn<Map.Entry<Integer, IValue>, Integer> heapAddress;
    @FXML private TableColumn<Map.Entry<Integer, IValue>, String> heapValue;
    @FXML private Button runButton;

    private Controller controller;

    @FXML
    private void initialize() {
        symName.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getKey()));
        symValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getValue().toString()));
        heapAddress.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getKey()));
        heapValue.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getValue().toString()));
        // a new id is selected -> show the SymTable and the ExeStack of that thread
        prgStateIds.getSelectionModel().selectedItemProperty().subscribe(this::showState);
    }

    public void setController(Controller controller) {
        this.controller = controller;
        controller.addChangeListener(this::refresh);
        refresh();
    }

    @FXML
    private void handleRunOneStep() {
        try{
            controller.runOneRound();
        } catch (MyException e) {
            runButton.setDisable(true);
            new Alert(Alert.AlertType.ERROR, "Execution error: " + e.getMessage()).showAndWait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (controller.isFinished() && !runButton.isDisabled()) {
            runButton.setDisable(true);
            controller.shutdown();
            new Alert(Alert.AlertType.INFORMATION, "The program has finished.").showAndWait();
        }
    }

    private void refresh(){
        List<PrgState> states = controller.getPrgList();
        stateCount.setText(String.valueOf(states.size()));

        Integer selected = prgStateIds.getSelectionModel().getSelectedItem();
        prgStateIds.getItems().setAll(states.stream().map(PrgState::getId).toList());

        if (!states.isEmpty()) {
            PrgState any = states.getFirst(); //heap , out and filetable are shared
            heap.getItems().setAll(any.getHeap().getContent().entrySet());
            out.getItems().setAll(strings(any.getOut().toList()));
            fileTable.getItems().setAll(strings(any.getFileTable().toMap().keySet()));
        }

        if (selected !=null && prgStateIds.getItems().contains(selected))
            prgStateIds.getSelectionModel().select(selected);
        else
            prgStateIds.getSelectionModel().selectFirst();

        //the same id stays selected -> no selection event, sow new state here

        showState(prgStateIds.getSelectionModel().getSelectedItem());

    }

    private void showState(Integer id) {
        symTable.getItems().clear();
        exeStack.getItems().clear();
        if (id == null) return; //nothing selected
        controller.getPrgList().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .ifPresent(p -> {
                    symTable.getItems().setAll(p.getSymTable().toMap().entrySet());
                    exeStack.getItems().setAll(strings(p.getExeStack().toList()));
                });
    }

    private static List<String> strings(Collection<?> values) {
        return values.stream().map(Object::toString).toList();
    }
}