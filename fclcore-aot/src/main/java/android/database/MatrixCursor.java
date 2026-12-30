package android.database;
import java.util.*;
public class MatrixCursor implements Cursor {
    private final String[] cols;
    private final List<Object[]> rows = new ArrayList<>();
    private int pos = -1;
    public MatrixCursor(String[] columnNames) { this.cols = columnNames; }
    public MatrixCursor(String[] columnNames, int initialCapacity) { this.cols = columnNames; }
    public class RowBuilder {
        private final Object[] row;
        private int idx = 0;
        RowBuilder(Object[] row) { this.row = row; }
        public RowBuilder add(Object val) { if (idx < row.length) row[idx++] = val; return this; }
        public RowBuilder add(String col, Object val) { int i = getColumnIndex(col); if (i >= 0) row[i] = val; return this; }
    }
    public RowBuilder newRow() { Object[] r = new Object[cols.length]; rows.add(r); return new RowBuilder(r); }
    public void addRow(Object[] columnValues) { rows.add(columnValues); }
    @Override public boolean moveToFirst() { pos = 0; return !rows.isEmpty(); }
    @Override public boolean moveToNext() { pos++; return pos < rows.size(); }
    @Override public int getColumnIndex(String name) { for (int i = 0; i < cols.length; i++) if (cols[i].equals(name)) return i; return -1; }
    @Override public int getColumnIndexOrThrow(String name) { return getColumnIndex(name); }
    @Override public String getString(int i) { Object v = rows.get(pos)[i]; return v != null ? v.toString() : null; }
    @Override public int getInt(int i) { Object v = rows.get(pos)[i]; return v instanceof Number ? ((Number)v).intValue() : 0; }
    @Override public long getLong(int i) { Object v = rows.get(pos)[i]; return v instanceof Number ? ((Number)v).longValue() : 0L; }
    @Override public int getCount() { return rows.size(); }
    @Override public void close() {}
}
