package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyStackTest {
    private IStack<Integer> stack;

    @BeforeEach
    void setUp() {
        stack= new MyStack<>();
    }

    @Test
    void respectsLifoOrder() throws ADTException {
        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popOnEmptyStackThrowsException(){
        //assert that calling pop() triggers the ADTException
        var exception = assertThrows(ADTException.class, () -> stack.pop());
        assertEquals("Pop from an empty stack", exception.getMessage());
    }

    @Test
    void toListStartsAtTheTop() {
        stack.push(1);
        stack.push(2);
        assertEquals(List.of(2,1), stack.toList());
    }
}
