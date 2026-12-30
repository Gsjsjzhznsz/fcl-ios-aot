package android.util;
import java.util.*;
public class SparseArray<E> {
    private final TreeMap<Integer, E> map = new TreeMap<>();
    public SparseArray() {}
    public SparseArray(int cap) {}
    public void put(int key, E value) { map.put(key, value); }
    public E get(int key) { return map.get(key); }
    public E get(int key, E defaultValue) { return map.getOrDefault(key, defaultValue); }
    public void remove(int key) { map.remove(key); }
    public void delete(int key) { map.remove(key); }
    public void clear() { map.clear(); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new ArrayList<>(map.keySet()).get(index); }
    public E valueAt(int index) { return new ArrayList<>(map.values()).get(index); }
    public int indexOfKey(int key) { return new ArrayList<>(map.keySet()).indexOf(key); }
    public boolean contains(int key) { return map.containsKey(key); }
}
