package android.graphics;
public class Bitmap {
    public enum Config { ARGB_8888, RGB_565 }
    private final int width;
    private final int height;
    private final int[] pixels;

    public Bitmap(int width, int height) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.pixels = new int[this.width * this.height];
    }

    public static Bitmap createBitmap(int width, int height, Config config) {
        return new Bitmap(width, height);
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getPixel(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return 0;
        return pixels[y * width + x];
    }
    public void setPixel(int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < width && y < height) {
            pixels[y * width + x] = color;
        }
    }
    public void getPixels(int[] dst, int offset, int stride, int x, int y, int w, int h) {
        for (int row = 0; row < h; row++) {
            for (int col = 0; col < w; col++) {
                dst[offset + row * stride + col] = getPixel(x + col, y + row);
            }
        }
    }


    public static Bitmap createBitmap(Bitmap source, int x, int y, int width, int height) {
        return createBitmap(width, height, Config.ARGB_8888);
    }
    public static Bitmap createBitmap(Bitmap source, int x, int y, int width, int height, Matrix m, boolean filter) {
        return createBitmap(width, height, Config.ARGB_8888);
    }
    public static Bitmap createScaledBitmap(Bitmap src, int dstW, int dstH, boolean filter) {
        return createBitmap(dstW, dstH, Config.ARGB_8888);
    }



    public enum CompressFormat { JPEG, PNG, WEBP, WEBP_LOSSY, WEBP_LOSSLESS }
    public void setPixels(int[] pixels, int offset, int stride, int x, int y, int width, int height) {}
    public void recycle() {}
    public boolean isRecycled() { return false; }
    public boolean compress(CompressFormat format, int quality, java.io.OutputStream stream) { return true; }

}
