package android.graphics;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
public class BitmapFactory {
    public static Bitmap decodeStream(InputStream is) {
        if (is == null) return null;
        try {
            BufferedImage img = ImageIO.read(is);
            if (img == null) return null;
            int w = img.getWidth();
            int h = img.getHeight();
            Bitmap bmp = new Bitmap(w, h);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    bmp.setPixel(x, y, img.getRGB(x, y));
                }
            }
            return bmp;
        } catch (Throwable t) {
            return new Bitmap(64, 64);
        }
    }


    public static class Options {
        public boolean inJustDecodeBounds = false;
        public int inSampleSize = 1;
        public int inTargetDensity = 0;
        public int inDensity = 0;
        public int outWidth = 0;
        public int outHeight = 0;
        public String outMimeType = "";
        public Bitmap.Config inPreferredConfig = Bitmap.Config.ARGB_8888;
        public boolean inScaled = true;
    }
    public static Bitmap decodeFile(String pathName) { return decodeFile(pathName, null); }
    public static Bitmap decodeFile(String pathName, Options opts) {
        if (pathName == null) return null;
        try {
            byte[] data = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(pathName));
            return decodeByteArray(data, 0, data.length, opts);
        } catch (Exception e) { return null; }
    }
    public static Bitmap decodeByteArray(byte[] data, int offset, int length) { return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); }
    public static Bitmap decodeByteArray(byte[] data, int offset, int length, Options opts) {
        Bitmap b = decodeByteArray(data, offset, length);
        if (opts != null && b != null) { opts.outWidth = b.getWidth(); opts.outHeight = b.getHeight(); }
        return opts != null && opts.inJustDecodeBounds ? null : b;
    }
    public static Bitmap decodeStream(java.io.InputStream is, Rect outPadding, Options opts) {
        Bitmap b = decodeStream(is);
        if (opts != null && b != null) { opts.outWidth = b.getWidth(); opts.outHeight = b.getHeight(); }
        return opts != null && opts.inJustDecodeBounds ? null : b;
    }
    public static Bitmap decodeResource(android.content.res.Resources res, int id) { return null; }
    public static Bitmap decodeResource(android.content.res.Resources res, int id, Options opts) { return null; }

}
