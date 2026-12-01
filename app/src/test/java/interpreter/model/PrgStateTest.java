package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void idsAreDistinct(){
        PrgState other = PrgState.of(new NopStmt());
        assertNotEquals(state.getId(), other.getId());
    }

    @Test
    void isNotCompletedWhileTheStackHasStatements(){
        assertTrue(state.isNotCompleted());
    }

    @Test
    void isCompletedWhenTheStackIsEmpty() throws MyException {
        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrows() throws MyException {
        state.oneStep();
        StatementException ex = assertThrows(StatementException.class,
                () -> state.oneStep());
        assertTrue(ex.getMessage().contains("stack is empty"));
    }

    @Test
    void idIsPrintedFirst(){
        assertTrue(state.toString().startsWith("Id: " + state.getId()));
        assertTrue(state.toLogString().startsWith("Id: " + state.getId()));
    }
}
