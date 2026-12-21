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
}
