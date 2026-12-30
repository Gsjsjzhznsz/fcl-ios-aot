package android.util;
import java.util.*;
public class SparseIntArray {
    private final TreeMap<Integer, Integer> map = new TreeMap<>();
    public SparseIntArray() {}
    public SparseIntArray(int cap) {}
    public void put(int key, int value) { map.put(key, value); }
    public int get(int key) { return map.getOrDefault(key, 0); }
    public int get(int key, int defaultValue) { return map.getOrDefault(key, defaultValue); }
    public void delete(int key) { map.remove(key); }
    public void clear() { map.clear(); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new ArrayList<>(map.keySet()).get(index); }
    public int valueAt(int index) { return new ArrayList<>(map.values()).get(index); }
    public int indexOfKey(int key) { return new ArrayList<>(map.keySet()).indexOf(key); }
}
