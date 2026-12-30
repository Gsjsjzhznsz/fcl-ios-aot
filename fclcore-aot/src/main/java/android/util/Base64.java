package android.util;
public class Base64 {
    public static final int DEFAULT = 0, NO_PADDING = 1, NO_WRAP = 2, URL_SAFE = 8;
    public static byte[] decode(String str, int flags) { return java.util.Base64.getMimeDecoder().decode(str); }
    public static byte[] decode(byte[] input, int flags) { return java.util.Base64.getMimeDecoder().decode(input); }
    public static String encodeToString(byte[] input, int flags) { return java.util.Base64.getEncoder().encodeToString(input); }
    public static byte[] encode(byte[] input, int flags) { return java.util.Base64.getEncoder().encode(input); }
}
