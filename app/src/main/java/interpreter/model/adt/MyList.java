package interpreter.model.adt;


import interpreter.exceptions.ADTException;

import java.util.ArrayList;
import java.util.List;

public class MyList<T> implements IList<T> {
    private final List<T> list  =  new ArrayList<T>();

    @Override
    public synchronized void add(T item){
        list.add(item);
    }

    @Override
    public synchronized T get(int index) throws ADTException{
        if(index< 0 || index >= list.size()){
            throw new ADTException("Index out of bounds");
        }
        return list.get(index);
    }

    @Override
    public synchronized int size(){
        return list.size();
    }

    @Override
    public synchronized String toString(){
        return list.toString();
    }

    @Override
    public synchronized java.util.List<T> toList(){
        return java.util.List.copyOf(list);
    }
}
