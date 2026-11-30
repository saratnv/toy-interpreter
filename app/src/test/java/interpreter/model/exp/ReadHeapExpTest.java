package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {
    private IDictionary<String, IValue> symTable;
    private IHeap heap;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
        heap = new MyHeap();

        int address = heap.allocate(new IntValue(42));
        symTable.put("v", new RefValue(address, new IntType()));
        symTable.put("nullRef", new RefValue(0, new IntType()));
    }

    @Test
    void readsTheValueFromTheHeap() throws MyException {
        assertEquals(new IntValue(42), new ReadHeapExp(new VarExp("v")).eval(symTable, heap));
    }

    @Test
    void nonReferenceExpressionThrows() {
        IExp exp = new ReadHeapExp(new ValueExp(new IntValue(10)));
        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }

    @Test
    void addressNotInTheHeapThrows() {
        IExp exp = new ReadHeapExp(new VarExp("nullRef"));
        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }
}
