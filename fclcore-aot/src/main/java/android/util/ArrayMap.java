package android.util;
public class ArrayMap<K, V> extends java.util.LinkedHashMap<K, V> {
    public ArrayMap() { super(); }
    public ArrayMap(int capacity) { super(capacity); }
    public K keyAt(int index) { return new java.util.ArrayList<>(keySet()).get(index); }
    public V valueAt(int index) { return new java.util.ArrayList<>(values()).get(index); }
}
