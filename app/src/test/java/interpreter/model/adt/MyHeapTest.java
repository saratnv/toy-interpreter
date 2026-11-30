package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    private IHeap heap;

    @BeforeEach
    void setUp() {
        heap = new MyHeap();
    }

    @Test
    void allocateReturnsConsecutiveAddresses() {
        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));
    }

    @Test
    void getReturnsTheAllocatedValue() throws ADTException {
        int address = heap.allocate(new IntValue(20));
        assertEquals(new IntValue(20), heap.get(address));
    }

    @Test
    void updateChangesTheValue() throws ADTException {
        int address = heap.allocate(new IntValue(20));
        heap.update(address, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(address));
    }

    @Test
    void getMissingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.get(999));
    }

    @Test
    void updateMissingAddressThrows() {
        assertThrows(ADTException.class, () -> heap.update(999, new IntValue(1)));
    }
}
