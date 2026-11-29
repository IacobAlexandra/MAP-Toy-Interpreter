package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T>{
    //OBS: ArrayList is indexed from 0, [0, size)
    private final ArrayList<T> list = new ArrayList<>();

    @Override public synchronized void add(T value){ list.add(value); }
    @Override public synchronized T get(int index) throws ADTException{
        if (index < 0 || index >= list.size())
            throw new ADTException("Index is not valid.");
        return list.get(index);
    }
    @Override public synchronized int size(){
        return list.size();
    }
    @Override public synchronized String toString() {return list.toString();}

    // "in insertion order" (so, its normal order)
    @Override public synchronized List<T> toList(){
        return List.copyOf(list);
    }
}
