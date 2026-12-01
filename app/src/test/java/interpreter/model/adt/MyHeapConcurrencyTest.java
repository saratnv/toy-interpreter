package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses(){
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0,10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        }

        assertEquals(10_000, heap.getContent().size());
    }
}
