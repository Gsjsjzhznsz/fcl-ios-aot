package androidx.palette.graphics;
import android.graphics.Bitmap;
public class Palette {
    public interface PaletteAsyncListener { void onGenerated(Palette palette); }
    public static class Swatch {
        private final int rgb;
        public Swatch(int rgb) { this.rgb = rgb; }
        public int getRgb() { return rgb; }
    }
    public static class Builder {
        public Builder(Bitmap bitmap) {}
        public Palette generate() { return new Palette(); }
        public void generate(PaletteAsyncListener l) { if (l != null) l.onGenerated(new Palette()); }
    }
    public static Builder from(Bitmap bitmap) { return new Builder(bitmap); }
    public int getVibrantColor(int def) { return def; }
    public int getDominantColor(int def) { return def; }
    public int getMutedColor(int def) { return def; }
    public Swatch getVibrantSwatch() { return null; }
    public Swatch getDominantSwatch() { return null; }


    public int getLightVibrantColor(int defaultColor) { return defaultColor; }

}
