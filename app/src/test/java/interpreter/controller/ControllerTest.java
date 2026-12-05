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
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException, InterruptedException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }
    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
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
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertEquals("[2]", state.getOut().toString());
    }

    @Test
    void example3PrintsTwo() throws Exception {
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
    void example5PrintsFive() throws Exception {
        PrgState state = run(Examples.ex5());
        assertEquals("[5]", state.getOut().toString());
    }

    @Test
    void example6AllocatesOnTheHeap() throws Exception {
        PrgState state = run(Examples.ex6());
        assertEquals("[(1, int), (2, Ref(int))]", state.getOut().toString());
        assertEquals(new IntValue(20), state.getHeap().getContent().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().getContent().get(2));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
    }

    @Test
    void example7ReadsFromTheHeap() throws Exception {
        PrgState state = run(Examples.ex7());
        assertEquals("[20, 25]", state.getOut().toString());
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
    }

    @Test
    void example8WritesToTheHeap() throws Exception {
        PrgState state = run(Examples.ex8());
        assertEquals("[20, 35]", state.getOut().toString());
        assertEquals(new IntValue(30), state.getHeap().getContent().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
    }

    @Test
    void example9PrintsTwentyWithTheSafeGarbageCollector() throws Exception {
        PrgState state = run(Examples.ex9());
        assertEquals("[20]", state.getOut().toString());
    }

    @Test
    void example10RunsTheLoopSeveralTimes() throws Exception {
        PrgState state = run(Examples.ex10());
        assertEquals("[4, 3, 2, 1, 0]", state.getOut().toString());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws MyException {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();

        Controller controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, completed)));

    }

    @Test
    void example11GivesTheResultOfBothThreads() throws Exception {
        PrgState main =  PrgState.of(Examples.ex11());
        Repository repo = new Repository(main, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();

        PrgState child = repo.getPrgList().getFirst();
        assertNotEquals(main.getId(), child.getId());

        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("a"));
        assertEquals(new IntValue(30), main.getHeap().get(1));
        assertEquals(List.of(10, 30, 30, 32), sortedOut(main));
    }

    @Test
    void locationReachableOnlyFromAChildThreadIsKept() throws Exception{
        // Ref int a; new(a, 20); fork(nop; nop; nop; print(rH(a))); new(a, 30); print(rH(a))
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(20))),
                        new CompStmt(new ForkStmt(
                                new CompStmt(new NopStmt(),
                                        new CompStmt(new NopStmt(),
                                                new CompStmt(new NopStmt(),
                                                        new PrintStmt(new ReadHeapExp(new VarExp("a"))))))),
                                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(30))),
                                        new PrintStmt(new ReadHeapExp(new VarExp("a")))))));

        PrgState state = run(program);

        assertEquals(List.of(20, 30), sortedOut(state));
    }

    private static List<Integer> sortedOut(PrgState state) {
        return state.getOut().toList().stream()
                .map(v -> ((IntValue) v).val())
                .sorted()
                .toList();
    }
}
