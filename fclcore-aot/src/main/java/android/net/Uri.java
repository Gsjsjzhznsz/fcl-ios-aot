package android.net;
public class Uri implements android.os.Parcelable {
    @Override public int describeContents() { return 0; }
    @Override public void writeToParcel(android.os.Parcel dest, int flags) {}
    private final String raw;
    public Uri(String raw) { this.raw = raw; }
    public static Uri parse(String uriString) { return new Uri(uriString); }
    public String getPath() { return raw; }
    @Override public String toString() { return raw; }


    public static final Uri EMPTY = new Uri("");
    public static class Builder {
        private String scheme = "", authority = "", path = "";
        public Builder scheme(String s) { this.scheme = s; return this; }
        public Builder authority(String a) { this.authority = a; return this; }
        public Builder path(String p) { this.path = p; return this; }
        public Builder appendPath(String seg) { this.path += "/" + seg; return this; }
        public Builder appendQueryParameter(String k, String v) { return this; }
        public Uri build() { return Uri.parse(scheme + "://" + authority + path); }
    }
    public String getLastPathSegment() {
        String p = getPath();
        if (p == null) return null;
        int idx = p.lastIndexOf('/');
        return idx >= 0 ? p.substring(idx + 1) : p;
    }
    public String getScheme() {
        String s = toString();
        int idx = s.indexOf("://");
        return idx > 0 ? s.substring(0, idx) : "file";
    }
    public String getHost() { return ""; }
    public String getQueryParameter(String key) { return null; }
    public Builder buildUpon() { return new Builder(); }



    public static Uri fromParts(String scheme, String ssp, String fragment) {
        return Uri.parse(scheme + ":" + ssp);
    }



    public static Uri fromFile(java.io.File file) { return file != null ? parse("file://" + file.getAbsolutePath()) : parse(""); }
    public static String decode(String s) {
        if (s == null) return null;
        try { return java.net.URLDecoder.decode(s, "UTF-8"); } catch (Exception e) { return s; }
    }



    public java.util.List<String> getPathSegments() {
        String p = getPath();
        if (p == null || p.isEmpty()) return java.util.Collections.emptyList();
        java.util.List<String> res = new java.util.ArrayList<>();
        for (String s : p.split("/")) if (!s.isEmpty()) res.add(s);
        return res;
    }

}
