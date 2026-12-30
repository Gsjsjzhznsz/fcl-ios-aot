package android.content;
public class ClipboardManager {
    private ClipData primaryClip;
    public void setPrimaryClip(ClipData clip) { this.primaryClip = clip; }
    public ClipData getPrimaryClip() { return primaryClip; }
    public boolean hasPrimaryClip() { return primaryClip != null; }
    public ClipDescription getPrimaryClipDescription() { return new ClipDescription(); }


    public interface OnPrimaryClipChangedListener { void onPrimaryClipChanged(); }
    public void addPrimaryClipChangedListener(OnPrimaryClipChangedListener listener) {}
    public void removePrimaryClipChangedListener(OnPrimaryClipChangedListener listener) {}

}
