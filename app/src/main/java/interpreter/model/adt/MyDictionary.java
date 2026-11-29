package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    /*
     ~Final vs Immutable~

        final = the variable can't be reassigned

        immutable = the object's state can't be changed after creation ("object's state" = the data inside the object)
            ~> rule of thumb for immutable:  private final fields, no mutating methods(setters), and immutable field values

    */
    private final HashMap<K, V> dictionary = new HashMap<>();

    @Override public synchronized boolean isDefined(K key){ return dictionary.containsKey(key);}

    @Override public synchronized V lookup(K key) throws ADTException{
        if(!dictionary.containsKey(key)){
            throw new ADTException("No dictionary entry with given key");
        }
        return dictionary.get(key);
    }

    @Override public synchronized void put(K key, V value){ dictionary.put(key, value); }

    @Override public synchronized void update(K key, V value) throws ADTException{
        if(!dictionary.containsKey(key)){
            throw new ADTException("No dictionary entry with given key");
        }
        // The key exists, so put() only updates its value. It doesn't add a new entry
        dictionary.put(key, value);

    }
    @Override public synchronized void remove(K key) throws ADTException{
        if(!dictionary.containsKey(key)){
            throw new ADTException("No dictionary entry with given key");
        }
        dictionary.remove(key);
    }
    @Override
    public synchronized Map<K, V> toMap(){
        return Map.copyOf(dictionary);
    }

    // Create a shallow copy of the SymTable.
    // Shallow is enough cus IValue records are immutable (immutable = object's state(data) can't be modified)
    //                  Updating a variable replaces its value in that map; it doesn't modify the shared value object.
    // With mutable values, we would need a deep copy
    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> dictCopy = new MyDictionary<>();
        dictCopy.dictionary.putAll(this.dictionary);
        return dictCopy;  // we don't have a constructor for MyDict, so new MyDictionary<>(dictionary) wouldn't work directly (option 2 was adding that constructor)
    }

    @Override public synchronized String toString() {return dictionary.toString();}
}
