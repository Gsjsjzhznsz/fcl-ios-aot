package android.text;
public interface Editable extends CharSequence, Appendable {
    Editable replace(int st, int en, CharSequence source);
    Editable insert(int where, CharSequence text);
    Editable delete(int st, int en);
    void clear();
    void setFilters(InputFilter[] filters);
    class SimpleEditable implements Editable {
        private final StringBuilder sb;
        public SimpleEditable(String s) { this.sb = new StringBuilder(s != null ? s : ""); }
        @Override public int length() { return sb.length(); }
        @Override public char charAt(int index) { return sb.charAt(index); }
        @Override public CharSequence subSequence(int start, int end) { return sb.subSequence(start, end); }
        @Override public String toString() { return sb.toString(); }
        @Override public Editable append(CharSequence csq) { sb.append(csq); return this; }
        @Override public Editable append(CharSequence csq, int s, int e) { sb.append(csq, s, e); return this; }
        @Override public Editable append(char c) { sb.append(c); return this; }
        @Override public Editable replace(int st, int en, CharSequence src) { sb.replace(st, en, src.toString()); return this; }
        @Override public Editable insert(int where, CharSequence text) { sb.insert(where, text); return this; }
        @Override public Editable delete(int st, int en) { sb.delete(st, en); return this; }
        @Override public void clear() { sb.setLength(0); }
        @Override public void setFilters(InputFilter[] filters) {}
    }
}
