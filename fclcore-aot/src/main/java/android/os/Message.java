package android.os;
public class Message {
    public int what, arg1, arg2;
    public Object obj;
    public static Message obtain() { return new Message(); }
    public static Message obtain(Handler h, int what, Object obj) { Message m = new Message(); m.what = what; m.obj = obj; return m; }
}
