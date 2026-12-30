package android.content;
import android.net.Uri;
import java.util.*;
public class ClipData {
    public static class Item {
        private final CharSequence text;
        private final Uri uri;
        public Item(CharSequence text) { this.text = text; this.uri = null; }
        public Item(Uri uri) { this.text = null; this.uri = uri; }
        public CharSequence getText() { return text; }
        public Uri getUri() { return uri; }
        public CharSequence coerceToText(Context context) { return text != null ? text : ""; }
    }
    private final List<Item> items = new ArrayList<>();
    public ClipData(Item item) { items.add(item); }
    public static ClipData newPlainText(CharSequence label, CharSequence text) { return new ClipData(new Item(text)); }
    public int getItemCount() { return items.size(); }
    public Item getItemAt(int index) { return items.get(index); }


    public static ClipData newHtmlText(CharSequence label, CharSequence text, String htmlText) { return newPlainText(label, text); }

}
