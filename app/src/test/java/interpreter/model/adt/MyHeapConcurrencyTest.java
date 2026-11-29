package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/* Submit 10k allocation tasks to a pool of 8 threads. so kinda 10k / 8 ~= 1250 tasks per threads (ish)*/
class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) { // Executor = Java object, manages threads, receives tasks and runs them in parallel
            IntStream.range(0, 10_000).forEach(i -> // 10k tasks
                                                        // IntStream = a stream of primitive int values.
                                                        //IntStream.range(0, 10_000) = produces integers from 0 to 9_999.
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        } // waits for all the tasks
        assertEquals(10_000, heap.getContent().size()); // no allocation is lost
    }
}
