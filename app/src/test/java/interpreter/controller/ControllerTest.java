package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }
    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() throws MyException{
        //init a state and clear the stack to test the error
        PrgState state = PrgState.of(Examples.EX1);
        state.getExeStack().pop();

        Controller controller = new Controller(new Repository(state, dir.resolve("log.txt").toString()), false);
        StatementException ex = assertThrows(StatementException.class, () -> controller.oneStep(state));
        assertTrue(ex.getMessage().contains("stack is empty"));
    }



    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        IStmt program = new PrintStmt(new ValueExp(new IntValue(5)));
        PrgState state = PrgState.of(program);

        Path logPath =  dir.resolve("log.txt");
        Repository repo = new Repository(state, logPath.toString());
        Controller controller = new Controller(repo, false);

        controller.allStep();
        //read the generated log file
        String log = Files.readString(logPath);

        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");

        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void example1PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX1);
        assertEquals("[2]", state.getOut().toString());
    }

    @Test
    void example3PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX3);
        assertEquals("[2]", state.getOut().toString());
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals("[0, 0]", state.getOut().toString());
    }

    @Test
    void example5PrintsFive() throws MyException {
        PrgState state = run(Examples.ex5());
        assertEquals("[5]", state.getOut().toString());
    }

    @Test
    void example6AllocatesOnTheHeap() throws MyException {
        PrgState state = run(Examples.ex6());
        assertEquals("[(1, int), (2, Ref(int))]", state.getOut().toString());
        assertEquals(new IntValue(20), state.getHeap().getContent().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().getContent().get(2));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
    }

    @Test
    void example7ReadsFromTheHeap() throws MyException {
        PrgState state = run(Examples.ex7());
        assertEquals("[20, 25]", state.getOut().toString());
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
    }

    @Test
    void example8WritesToTheHeap() throws MyException {
        PrgState state = run(Examples.ex8());
        assertEquals("[20, 35]", state.getOut().toString());
        assertEquals(new IntValue(30), state.getHeap().getContent().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
    }

    @Test
    void example9PrintsTwentyWithTheSafeGarbageCollector() throws MyException {
        PrgState state = run(Examples.ex9());
        assertEquals("[20]", state.getOut().toString());
    }

    @Test
    void example10RunsTheLoopSeveralTimes() throws MyException {
        PrgState state = run(Examples.ex10());
        assertEquals("[4, 3, 2, 1, 0]", state.getOut().toString());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }
}
