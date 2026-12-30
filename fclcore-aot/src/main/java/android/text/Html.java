package android.text;
public class Html {
    public static final int FROM_HTML_MODE_LEGACY = 0;
    public static final int FROM_HTML_MODE_COMPACT = 63;
    public static Spanned fromHtml(String source) { return fromHtml(source, 0); }
    public static Spanned fromHtml(String source, int flags) {
        final String plain = source == null ? "" : source.replaceAll("<[^>]+>", "");
        return new Spanned() {
            @Override public <T> T[] getSpans(int s, int e, Class<T> t) { return null; }
            @Override public int length() { return plain.length(); }
            @Override public char charAt(int i) { return plain.charAt(i); }
            @Override public CharSequence subSequence(int s, int e) { return plain.subSequence(s, e); }
            @Override public String toString() { return plain; }
        };
    }
}
