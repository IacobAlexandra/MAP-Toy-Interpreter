package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;
import java.util.HashMap;
import java.util.Map;

public class MyHeap implements IHeap {
    // <Integer = address = key, IValue = the value stored at that address(5, "text",true, another address)>
    private Map<Integer, IValue> heap = new HashMap<>();
    private int nextFree = 1; // address 0 means null

    @Override
    public synchronized int allocate(IValue value) { // sync -> concurrent allocations get distinct addresses
        int address = nextFree++;
        heap.put(address, value);

        return address;
    }

    @Override
    public synchronized IValue get(int address) throws ADTException{
        if(!heap.containsKey(address)){
            throw new ADTException("No value with given address");
        }
        return heap.get(address);
    }

    @Override
    // update oldValue at address `address` with newValue (IValue value)
    public synchronized void update(int address, IValue value) throws ADTException{
        if(!heap.containsKey(address)){
            throw new ADTException("No value with given address");
        }
        // The key exists, so put() only updates its value!, it doesn't add a new entry
        heap.put(address, value);
    }

    @Override
    public synchronized boolean isDefined(int address){ return heap.containsKey(address);}

    @Override
    // getContent (Map.copyOf(heap))
    public synchronized Map<Integer, IValue> getContent(){ return Map.copyOf(heap);}

    // NOTE: the heap in MyHeap is NOT final
    // for the Garbage Collector
    @Override
    public synchronized void setContent(Map<Integer, IValue> content) { heap = new HashMap<>(content);}

    @Override public synchronized String toString() { return heap.toString(); }

}