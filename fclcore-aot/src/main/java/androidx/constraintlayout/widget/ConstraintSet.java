package androidx.constraintlayout.widget;
public class ConstraintSet {
    public static final int TOP = 3, BOTTOM = 4, START = 6, END = 7, LEFT = 1, RIGHT = 2, PARENT_ID = 0;
    public void clone(ConstraintLayout layout) {}
    public void applyTo(ConstraintLayout layout) {}
    public void connect(int startID, int startSide, int endID, int endSide) {}
    public void connect(int startID, int startSide, int endID, int endSide, int margin) {}
    public void clear(int viewId, int anchor) {}
    public void setHorizontalBias(int viewId, float bias) {}
    public void setVerticalBias(int viewId, float bias) {}
    public void constrainWidth(int viewId, int width) {}
    public void constrainHeight(int viewId, int height) {}
    public void constrainPercentWidth(int viewId, float percent) {}
    public void constrainPercentHeight(int viewId, float percent) {}
    public void setMargin(int viewId, int anchor, int value) {}
}
