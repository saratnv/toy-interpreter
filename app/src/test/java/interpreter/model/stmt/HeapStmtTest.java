package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HeapStmtTest {
    @TempDir
    Path dir;

    private PrgState state;

    // int x; Ref int v
    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(state);
        new VarDeclStmt("v", new RefType(new IntType())).execute(state);
    }

    private PrgState run(IStmt program) throws MyException, InterruptedException {
        PrgState prg = PrgState.of(program);
        Repository repo = new Repository(prg, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return prg;
    }

    // int v; v = start; while (v > 0) (print(v); v = v - 1)
    private static IStmt countDownFrom(int start) {
        return new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt("v", new ValueExp(new IntValue(start))),
                        new WhileStmt(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))
                                )
                        )
                )
        );
    }

    //NEW

    @Test
    void newAllocatesAndUpdatesTheVariable() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newWithUndeclaredVariableThrows() {
        IStmt stmt = new NewStmt("missing", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void newWithNonReferenceVariableThrows() {
        IStmt stmt = new NewStmt("x", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void newWithValueOfTheWrongTypeThrows() {
        IStmt stmt = new NewStmt("v", new ValueExp(new BoolValue(true)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    //WH

    @Test
    void writeHeapChangesTheHeapLocation() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void writeHeapWithUndeclaredVariableThrows() {
        IStmt stmt = new WriteHeapStmt("missing", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapWithNonReferenceVariableThrows() {
        IStmt stmt = new WriteHeapStmt("x", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapAtAddressNotInTheHeapThrows() {
        IStmt stmt = new WriteHeapStmt("v", new ValueExp(new IntValue(10)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void writeHeapWithValueOfTheWrongTypeThrows() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        IStmt stmt = new WriteHeapStmt("v", new ValueExp(new BoolValue(false)));
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    //WHILE

    @Test
    void whileRunsZeroTimes() throws Exception {
        PrgState result = run(countDownFrom(0));
        assertEquals("[]", result.getOut().toString());
        assertEquals(new IntValue(0), result.getSymTable().lookup("v"));
    }

    @Test
    void whileRunsOneTime() throws Exception {
        PrgState result = run(countDownFrom(1));
        assertEquals("[1]", result.getOut().toString());
        assertEquals(new IntValue(0), result.getSymTable().lookup("v"));
    }

    @Test
    void whileWithNonBooleanConditionThrows() {
        IStmt loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(state));
    }

    @Test
    void heapAndWhileStatementsReturnOptionalEmpty() throws MyException {
        ValueExp twenty = new ValueExp(new IntValue(20));
        ValueExp no = new ValueExp(new BoolValue(false));

        assertEquals(Optional.empty(), new NewStmt("v", twenty).execute(state));
        assertEquals(Optional.empty(), new WriteHeapStmt("v", twenty).execute(state));
        assertEquals(Optional.empty(), new WhileStmt(no, new NopStmt()).execute(state));
    }
}
