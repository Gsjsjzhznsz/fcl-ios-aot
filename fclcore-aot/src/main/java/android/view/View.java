package android.view;

import android.content.Context;
import android.graphics.Canvas;

/**
 * Real Android View measurement / layout / Canvas drawing / MotionEvent dispatch implementation
 * running natively inside OpenJDK 17 on iOS (Zero DEX).
 */
public class View {
    public static final int VISIBLE = 0x00000000;
    public static final int INVISIBLE = 0x00000004;
    public static final int GONE = 0x00000008;

    public static final class MeasureSpec {
        private static final int MODE_SHIFT = 30;
        private static final int MODE_MASK = 0x3 << MODE_SHIFT;
        public static final int UNSPECIFIED = 0 << MODE_SHIFT;
        public static final int EXACTLY = 1 << MODE_SHIFT;
        public static final int AT_MOST = 2 << MODE_SHIFT;

        public static int makeMeasureSpec(int size, int mode) {
            return (Math.max(0, size) & ~MODE_MASK) | (mode & MODE_MASK);
        }

        public static int getMode(int measureSpec) {
            return measureSpec & MODE_MASK;
        }

        public static int getSize(int measureSpec) {
            return measureSpec & ~MODE_MASK;
        }
    }

    public interface OnClickListener {
        void onClick(View v);
    }

    protected final Context context;
    protected ViewGroup.LayoutParams layoutParams;
    protected String stringId = "";
    protected int id = -1;
    protected int visibility = VISIBLE;

    protected int measuredWidth;
    protected int measuredHeight;
    protected int left, top, right, bottom;
    protected int paddingLeft, paddingTop, paddingRight, paddingBottom;

    protected int backgroundColor = 0;
    protected float backgroundCornerRadius = 0f;
    protected int borderColor = 0;
    protected float borderWidth = 0f;
    protected String backgroundDrawableName = null;

    protected boolean clickable = false;
    protected boolean pressed = false;
    protected boolean selected = false;
    protected OnClickListener onClickListener;

    public View(Context context) {
        this.context = context;
    }

    public Context getContext() { return context; }
    public void setStringId(String id) { this.stringId = id != null ? id : ""; }
    public String getStringId() { return stringId; }
    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public ViewGroup.LayoutParams getLayoutParams() { return layoutParams; }
    public void setLayoutParams(ViewGroup.LayoutParams lp) { this.layoutParams = lp; }

    public void setPadding(int l, int t, int r, int b) {
        paddingLeft = l; paddingTop = t; paddingRight = r; paddingBottom = b;
    }

    public int getPaddingLeft() { return paddingLeft; }
    public int getPaddingTop() { return paddingTop; }
    public int getPaddingRight() { return paddingRight; }
    public int getPaddingBottom() { return paddingBottom; }

    private android.graphics.drawable.GradientDrawable ensureGradientBackground() {
        if (this.backgroundDrawable instanceof android.graphics.drawable.GradientDrawable) {
            return (android.graphics.drawable.GradientDrawable) this.backgroundDrawable;
        }
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        if (this.backgroundColor != 0) gd.setColor(this.backgroundColor);
        if (this.backgroundCornerRadius > 0) gd.setCornerRadius(this.backgroundCornerRadius);
        if (this.borderColor != 0 && this.borderWidth > 0) gd.setStroke(Math.max(1, Math.round(this.borderWidth)), this.borderColor);
        this.backgroundDrawable = gd;
        return gd;
    }
    public void setBackgroundColor(int argb) {
        this.backgroundColor = argb;
        ensureGradientBackground().setColor(argb);
        invalidate();
    }
    public void setBackgroundCornerRadius(float r) {
        this.backgroundCornerRadius = r;
        if (this.backgroundDrawable instanceof android.graphics.drawable.GradientDrawable) {
            ((android.graphics.drawable.GradientDrawable) this.backgroundDrawable).setCornerRadius(r);
        }
        invalidate();
    }
    public void setBorder(int argb, float width) {
        this.borderColor = argb;
        this.borderWidth = width;
        if (this.backgroundDrawable instanceof android.graphics.drawable.GradientDrawable) {
            ((android.graphics.drawable.GradientDrawable) this.backgroundDrawable).setStroke(Math.max(1, Math.round(width)), argb);
        }
        invalidate();
    }
    public void setBackgroundDrawableName(String name) { this.backgroundDrawableName = name; invalidate(); }

    public void setVisibility(int v) { this.visibility = v; requestLayout(); }
    public int getVisibility() { return visibility; }

    public void setClickable(boolean c) { this.clickable = c; }
    public boolean isClickable() { return clickable || onClickListener != null; }
    public void setSelected(boolean s) { this.selected = s; invalidate(); }
    public boolean isSelected() { return selected; }

    public void setOnClickListener(OnClickListener l) {
        this.onClickListener = l;
        if (l != null) this.clickable = true;
    }

    public final int getMeasuredWidth() { return measuredWidth; }
    public final int getMeasuredHeight() { return measuredHeight; }
    public final int getWidth() { return Math.max(0, right - left); }
    public final int getHeight() { return Math.max(0, bottom - top); }
    public final int getLeft() { return left; }
    public final int getTop() { return top; }
    public final int getRight() { return right; }
    public final int getBottom() { return bottom; }

    protected final void setMeasuredDimension(int w, int h) {
        this.measuredWidth = Math.max(0, w);
        this.measuredHeight = Math.max(0, h);
    }

    public final void measure(int widthMeasureSpec, int heightMeasureSpec) {
        if (visibility == GONE) {
            setMeasuredDimension(0, 0);
            return;
        }
        onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = resolveSize(paddingLeft + paddingRight, widthMeasureSpec);
        int h = resolveSize(paddingTop + paddingBottom, heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    public static int resolveSize(int desired, int spec) {
        int mode = MeasureSpec.getMode(spec);
        int size = MeasureSpec.getSize(spec);
        if (mode == MeasureSpec.EXACTLY) return size;
        if (mode == MeasureSpec.AT_MOST) return Math.min(desired, size);
        return desired;
    }

    public void layout(int l, int t, int r, int b) {
        this.left = l;
        this.top = t;
        this.right = r;
        this.bottom = b;
        onLayout(true, l, t, r, b);
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) {}

    public void draw(Canvas canvas) {
        if (visibility != VISIBLE || alpha <= 0.01f) return;
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (backgroundDrawableName != null) {
            canvas.drawDrawable(backgroundDrawableName, 0, 0, w, h, Canvas.SCALE_CENTER_CROP, 0);
        }
        if (backgroundDrawable != null) {
            backgroundDrawable.setBounds(0, 0, w, h);
            backgroundDrawable.draw(canvas);
        } else if (backgroundColor != 0) {
            int col = pressed ? darken(backgroundColor) : backgroundColor;
            canvas.drawRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, col);
        }
        if (borderColor != 0 && borderWidth > 0) {
            canvas.strokeRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, borderColor, borderWidth);
        }
        onDraw(canvas);
    }

    protected void onDraw(Canvas canvas) {}

    public boolean dispatchTouchEvent(MotionEvent event) {
        if (visibility != VISIBLE) return false;
        if (onTouchListener != null && onTouchListener.onTouch(this, event)) return true;
        return onTouchEvent(event);
    }

    public boolean onTouchEvent(MotionEvent event) {
        if (!isClickable()) return false;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                pressed = true;
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                boolean wasPressed = pressed;
                pressed = false;
                invalidate();
                if (wasPressed && event.getX() >= 0 && event.getX() <= getWidth() && event.getY() >= 0 && event.getY() <= getHeight()) {
                    if (onClickListener != null) onClickListener.onClick(this);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressed = false;
                invalidate();
                return true;
            default:
                return pressed;
        }
    }

    public View findViewByStringId(String targetId) {
        if (targetId != null && targetId.equals(this.stringId)) return this;
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends View> T findViewById(int targetId) {
        if (this.id == targetId && targetId != -1) return (T) this;
        String name = com.tungsten.fcl.RMap.idToName(targetId);
        if (name != null) return (T) findViewByStringId(name);
        return null;
    }

    public void invalidate() {
        ViewRootImpl.requestGlobalRedraw();
    }

    public void requestLayout() {
        ViewRootImpl.requestGlobalRelayout();
    }

    private static int darken(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (int) (((argb >>> 16) & 0xFF) * 0.85f);
        int g = (int) (((argb >>> 8) & 0xFF) * 0.85f);
        int b = (int) ((argb & 0xFF) * 0.85f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static final int NO_ID = -1;
    public static final int FOCUS_BACKWARD = 1;
    public static final int FOCUS_FORWARD = 2;
    public static final int FOCUS_LEFT = 17;
    public static final int FOCUS_UP = 33;
    public static final int FOCUS_RIGHT = 66;
    public static final int FOCUS_DOWN = 130;
    public static final int LAYOUT_DIRECTION_LTR = 0;
    public static final int LAYOUT_DIRECTION_RTL = 1;
    public static final int SYSTEM_UI_FLAG_FULLSCREEN = 0x00000004;
    public static final int SYSTEM_UI_FLAG_HIDE_NAVIGATION = 0x00000002;
    public static final int SYSTEM_UI_FLAG_IMMERSIVE = 0x00000800;
    public static final int SYSTEM_UI_FLAG_IMMERSIVE_STICKY = 0x00001000;
    public static final int SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN = 0x00000400;
    public static final int SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION = 0x00000200;
    public static final int SYSTEM_UI_FLAG_LAYOUT_STABLE = 0x00000100;
    public static final int SYSTEM_UI_FLAG_LIGHT_STATUS_BAR = 0x00002000;
    public static final int SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR = 0x00000010;
    public static final int SYSTEM_UI_FLAG_LOW_PROFILE = 0x00000001;
    public static final int OVER_SCROLL_ALWAYS = 0;
    public static final int OVER_SCROLL_IF_CONTENT_SCROLLS = 1;
    public static final int OVER_SCROLL_NEVER = 2;
    public static final int IMPORTANT_FOR_ACCESSIBILITY_AUTO = 0;
    public static final int IMPORTANT_FOR_ACCESSIBILITY_YES = 1;
    public static final int IMPORTANT_FOR_ACCESSIBILITY_NO = 2;
    public static final int IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS = 4;
    public static final int TEXT_ALIGNMENT_INHERIT = 0;
    public static final int TEXT_ALIGNMENT_GRAVITY = 1;
    public static final int TEXT_ALIGNMENT_TEXT_START = 2;
    public static final int TEXT_ALIGNMENT_TEXT_END = 3;
    public static final int TEXT_ALIGNMENT_CENTER = 4;
    public static final int TEXT_ALIGNMENT_VIEW_START = 5;
    public static final int TEXT_ALIGNMENT_VIEW_END = 6;
    public static final int LAYER_TYPE_NONE = 0;
    public static final int LAYER_TYPE_SOFTWARE = 1;
    public static final int LAYER_TYPE_HARDWARE = 2;

    public interface OnLongClickListener { boolean onLongClick(View v); }
    public interface OnTouchListener { boolean onTouch(View v, MotionEvent event); }
    public interface OnFocusChangeListener { void onFocusChange(View v, boolean hasFocus); }
    public interface OnKeyListener { boolean onKey(View v, int keyCode, KeyEvent event); }
    public interface OnGenericMotionListener { boolean onGenericMotion(View v, MotionEvent event); }
    public interface OnLayoutChangeListener {
        void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom);
    }
    public interface OnAttachStateChangeListener {
        void onViewAttachedToWindow(View v);
        void onViewDetachedFromWindow(View v);
    }
    public interface OnApplyWindowInsetsListener {
        WindowInsets onApplyWindowInsets(View v, WindowInsets insets);
    }
    public interface OnScrollChangeListener {
        void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY);
    }

    private static final java.util.concurrent.atomic.AtomicInteger NEXT_VIEW_ID = new java.util.concurrent.atomic.AtomicInteger(0x00100000);
    public static int generateViewId() { return NEXT_VIEW_ID.getAndIncrement(); }

    protected ViewGroup parent;
    protected Object tag;
    protected final java.util.Map<Integer, Object> keyedTags = new java.util.HashMap<>();
    protected android.graphics.drawable.Drawable backgroundDrawable;
    protected android.graphics.drawable.Drawable foregroundDrawable;
    protected android.content.res.ColorStateList backgroundTintList;
    protected float alpha = 1f;
    protected float scaleX = 1f, scaleY = 1f;
    protected float translationX = 0f, translationY = 0f, translationZ = 0f;
    protected float rotation = 0f, elevation = 0f;
    protected float pivotX = 0f, pivotY = 0f;
    protected boolean enabled = true;
    private boolean mFocusable = false;
    protected boolean focused = false;
    protected boolean activated = false;
    protected boolean longClickable = false;
    protected boolean clipToOutline = false;
    protected int minWidth = 0, minHeight = 0;
    protected int scrollX = 0, scrollY = 0;
    protected int systemUiVisibility = 0;
    protected CharSequence contentDescription;
    protected OnLongClickListener onLongClickListener;
    protected OnTouchListener onTouchListener;
    protected OnFocusChangeListener onFocusChangeListener;
    protected OnKeyListener onKeyListener;
    protected OnGenericMotionListener onGenericMotionListener;
    protected final ViewTreeObserver viewTreeObserver = new ViewTreeObserver();
    protected final ViewPropertyAnimator viewPropertyAnimator = new ViewPropertyAnimator(this);

    public View(Context context, android.util.AttributeSet attrs) { this(context); }
    public View(Context context, android.util.AttributeSet attrs, int defStyleAttr) { this(context); }
    public View(Context context, android.util.AttributeSet attrs, int defStyleAttr, int defStyleRes) { this(context); }

    public android.content.res.Resources getResources() { return context != null ? context.getResources() : new android.content.res.Resources(); }
    public String getBackgroundDrawableName() { return backgroundDrawableName; }
    public void setCornerRadius(float r) { this.backgroundCornerRadius = r; invalidate(); }
    public ViewGroup getParent() { return parent; }
    public void setParentInternal(ViewGroup p) { this.parent = p; }
    public View getRootView() { View v = this; while (v.parent != null) v = v.parent; return v; }
    public android.os.IBinder getWindowToken() { return null; }
    public WindowInsets getRootWindowInsets() { return new WindowInsets(); }
    public Display getDisplay() { return new Display(); }
    public ViewTreeObserver getViewTreeObserver() { return viewTreeObserver; }
    public ViewPropertyAnimator animate() { return viewPropertyAnimator; }

    public boolean post(Runnable action) {
        if (action != null) ViewRootImpl.postWhenLaidOut(action);
        return true;
    }
    public boolean postDelayed(Runnable action, long delayMillis) {
        if (action != null) new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(action, delayMillis);
        return true;
    }
    public boolean removeCallbacks(Runnable action) { return true; }
    public void postInvalidate() { invalidate(); }
    public void forceLayout() { requestLayout(); }
    public void bringToFront() {}

    public void setTag(Object tag) { this.tag = tag; }
    public Object getTag() { return tag; }
    public void setTag(int key, Object tag) { keyedTags.put(key, tag); }
    public Object getTag(int key) { return keyedTags.get(key); }

    public void setBackground(android.graphics.drawable.Drawable background) {
        this.backgroundDrawable = background;
        if (background instanceof android.graphics.drawable.ColorDrawable) {
            this.backgroundColor = ((android.graphics.drawable.ColorDrawable) background).getColor();
        } else if (background instanceof android.graphics.drawable.GradientDrawable) {
            android.graphics.drawable.GradientDrawable gd = (android.graphics.drawable.GradientDrawable) background;
            this.backgroundColor = gd.getColorValue();
            if (gd.getCornerRadiusValue() > 0) this.backgroundCornerRadius = gd.getCornerRadiusValue();
        }
        invalidate();
    }
    public void setBackgroundDrawable(android.graphics.drawable.Drawable background) { setBackground(background); }
    public android.graphics.drawable.Drawable getBackground() { return backgroundDrawable; }
    public void setBackgroundResource(int resid) {
        String name = com.tungsten.fcl.RMap.drawableToName(resid);
        if (name != null) {
            if (!LayoutInflater.applyShapeDrawable(this, name)) {
                setBackgroundDrawableName(name);
            }
        }
        invalidate();
    }
    public void setBackgroundTintList(android.content.res.ColorStateList tint) {
        this.backgroundTintList = tint;
        if (tint != null) {
            int c = tint.getDefaultColor();
            this.backgroundColor = c;
            ensureGradientBackground().setColor(c);
        }
        invalidate();
    }
    public android.content.res.ColorStateList getBackgroundTintList() { return backgroundTintList; }
    public void setForeground(android.graphics.drawable.Drawable fg) { this.foregroundDrawable = fg; invalidate(); }
    public android.graphics.drawable.Drawable getForeground() { return foregroundDrawable; }

    public void setAlpha(float alpha) { this.alpha = alpha; invalidate(); }
    public float getAlpha() { return alpha; }
    public void setScaleX(float sx) { this.scaleX = sx; invalidate(); }
    public float getScaleX() { return scaleX; }
    public void setScaleY(float sy) { this.scaleY = sy; invalidate(); }
    public float getScaleY() { return scaleY; }
    public void setTranslationX(float tx) { this.translationX = tx; invalidate(); }
    public float getTranslationX() { return translationX; }
    public void setTranslationY(float ty) { this.translationY = ty; invalidate(); }
    public float getTranslationY() { return translationY; }
    public void setTranslationZ(float tz) { this.translationZ = tz; invalidate(); }
    public float getTranslationZ() { return translationZ; }
    public void setRotation(float r) { this.rotation = r; invalidate(); }
    public float getRotation() { return rotation; }
    public void setElevation(float e) { this.elevation = e; }
    public float getElevation() { return elevation; }
    public void setPivotX(float px) { this.pivotX = px; }
    public float getPivotX() { return pivotX; }
    public void setPivotY(float py) { this.pivotY = py; }
    public float getPivotY() { return pivotY; }
    public float getX() { return left + translationX; }
    public float getY() { return top + translationY; }
    public void setX(float x) { setTranslationX(x - left); }
    public void setY(float y) { setTranslationY(y - top); }

    public void setEnabled(boolean enabled) { this.enabled = enabled; invalidate(); }
    public boolean isEnabled() { return enabled; }
    public void setActivated(boolean activated) { this.activated = activated; invalidate(); }
    public boolean isActivated() { return activated; }
    public void setPressed(boolean pressed) { this.pressed = pressed; invalidate(); }
    public boolean isPressed() { return pressed; }
    public void setLongClickable(boolean lc) { this.longClickable = lc; }
    public boolean isLongClickable() { return longClickable || onLongClickListener != null; }
    public void setFocusable(boolean focusable) { this.mFocusable = focusable; }
    public void setFocusable(int focusable) { this.mFocusable = focusable != 0; }
    public void setFocusableInTouchMode(boolean focusableInTouchMode) { this.mFocusable = focusableInTouchMode; }
    public boolean isFocusable() { return mFocusable; }
    public int getFocusable() { return mFocusable ? FOCUSABLE : NOT_FOCUSABLE; }
    public boolean isFocused() { return focused; }
    public boolean hasFocus() { return focused; }
    public boolean requestFocus() { this.focused = true; if (onFocusChangeListener != null) onFocusChangeListener.onFocusChange(this, true); return true; }
    public void clearFocus() { this.focused = false; if (onFocusChangeListener != null) onFocusChangeListener.onFocusChange(this, false); }

    public void setOnLongClickListener(OnLongClickListener l) { this.onLongClickListener = l; if (l != null) this.longClickable = true; }
    public void setOnTouchListener(OnTouchListener l) { this.onTouchListener = l; }
    public void setOnFocusChangeListener(OnFocusChangeListener l) { this.onFocusChangeListener = l; }
    public void setOnKeyListener(OnKeyListener l) { this.onKeyListener = l; }
    public void setOnGenericMotionListener(OnGenericMotionListener l) { this.onGenericMotionListener = l; }
    public void addOnLayoutChangeListener(OnLayoutChangeListener l) {}
    public void removeOnLayoutChangeListener(OnLayoutChangeListener l) {}
    public void addOnAttachStateChangeListener(OnAttachStateChangeListener l) {}
    public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l) {}
    public void setOnApplyWindowInsetsListener(OnApplyWindowInsetsListener l) {}
    public void setOnScrollChangeListener(OnScrollChangeListener l) {}

    public boolean performClick() {
        if (onClickListener != null) { onClickListener.onClick(this); return true; }
        return false;
    }
    public boolean callOnClick() { return performClick(); }
    public boolean performLongClick() {
        if (onLongClickListener != null) return onLongClickListener.onLongClick(this);
        return false;
    }
    public boolean dispatchKeyEvent(KeyEvent event) { return false; }
    public boolean dispatchGenericMotionEvent(MotionEvent event) { return false; }
    public boolean onGenericMotionEvent(MotionEvent event) { return false; }
    public boolean onKeyDown(int keyCode, KeyEvent event) { return false; }
    public boolean onKeyUp(int keyCode, KeyEvent event) { return false; }
    public boolean onKeyPreIme(int keyCode, KeyEvent event) { return false; }
    public void onWindowFocusChanged(boolean hasWindowFocus) {}
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {}
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {}
    protected void onAttachedToWindow() {}
    protected void onDetachedFromWindow() {}
    protected android.os.Parcelable onSaveInstanceState() { return null; }
    protected void onRestoreInstanceState(android.os.Parcelable state) {}

    public void setPaddingRelative(int start, int top, int end, int bottom) { setPadding(start, top, end, bottom); }
    public int getPaddingStart() { return paddingLeft; }
    public int getPaddingEnd() { return paddingRight; }
    public void setMinimumWidth(int minWidth) { this.minWidth = minWidth; }
    public void setMinimumHeight(int minHeight) { this.minHeight = minHeight; }
    public int getMinimumWidth() { return minWidth; }
    public int getMinimumHeight() { return minHeight; }
    public int getScrollX() { return scrollX; }
    public int getScrollY() { return scrollY; }
    public void setScrollX(int x) { this.scrollX = x; }
    public void setScrollY(int y) { this.scrollY = y; }
    public void scrollTo(int x, int y) { this.scrollX = x; this.scrollY = y; invalidate(); }
    public void scrollBy(int x, int y) { scrollTo(scrollX + x, scrollY + y); }
    public boolean canScrollHorizontally(int direction) { return false; }
    public boolean canScrollVertically(int direction) { return false; }

    public void getLocationOnScreen(int[] outLocation) { if (outLocation != null && outLocation.length >= 2) { outLocation[0] = left; outLocation[1] = top; } }
    public void getLocationInWindow(int[] outLocation) { getLocationOnScreen(outLocation); }
    public boolean getGlobalVisibleRect(android.graphics.Rect r) { if (r != null) r.set(left, top, right, bottom); return true; }
    public void getHitRect(android.graphics.Rect outRect) { if (outRect != null) outRect.set(left, top, right, bottom); }
    public void getDrawingRect(android.graphics.Rect outRect) { if (outRect != null) outRect.set(0, 0, getWidth(), getHeight()); }
    public void setSystemUiVisibility(int visibility) { this.systemUiVisibility = visibility; }
    public int getSystemUiVisibility() { return systemUiVisibility; }
    public void setKeepScreenOn(boolean keepScreenOn) {}
    public void setContentDescription(CharSequence contentDescription) { this.contentDescription = contentDescription; }
    public CharSequence getContentDescription() { return contentDescription; }
    public void setTooltipText(CharSequence tooltipText) {}
    public void setOutlineProvider(ViewOutlineProvider provider) {}
    public void setClipToOutline(boolean clipToOutline) { this.clipToOutline = clipToOutline; }
    public boolean getClipToOutline() { return clipToOutline; }
    public void setStateListAnimator(android.animation.StateListAnimator stateListAnimator) {}
    public void setLayerType(int layerType, android.graphics.Paint paint) {}
    public void setOverScrollMode(int overScrollMode) {}
    public void setImportantForAccessibility(int mode) {}
    public void setLayoutDirection(int layoutDirection) {}
    public int getLayoutDirection() { return LAYOUT_DIRECTION_LTR; }
    public void setTextAlignment(int textAlignment) {}
    public boolean isAttachedToWindow() { return true; }
    public boolean isShown() { return visibility == VISIBLE; }
    public boolean isInEditMode() { return false; }
    public boolean isLaidOut() { return right > left || bottom > top; }
    public boolean isHardwareAccelerated() { return true; }
    public void startAnimation(android.view.animation.Animation animation) {}
    public void clearAnimation() {}
    public void setAnimation(android.view.animation.Animation animation) {}
    public void requestPointerCapture() {}
    public void releasePointerCapture() {}
    public boolean hasPointerCapture() { return false; }
    public interface OnCapturedPointerListener { boolean onCapturedPointer(View view, MotionEvent event); }
    public void setOnCapturedPointerListener(OnCapturedPointerListener listener) {}
    public void setPointerIcon(Object pointerIcon) {}
    public void setDefaultFocusHighlightEnabled(boolean enabled) {}
    public void setNestedScrollingEnabled(boolean enabled) {}
    public boolean isNestedScrollingEnabled() { return false; }
    public void setTouchDelegate(Object delegate) {}
    public void setHapticFeedbackEnabled(boolean enabled) {}
    public boolean performHapticFeedback(int feedbackConstant) { return false; }
    public boolean isHovered() { return false; }
    public void setHovered(boolean hovered) {}
    public boolean isInTouchMode() { return true; }
    public void setSaveEnabled(boolean enabled) {}
    public void setWillNotDraw(boolean willNotDraw) {}
    public boolean willNotDraw() { return false; }
    public void measure(int w, int h, boolean dummy) { measure(w, h); }
    protected int getSuggestedMinimumWidth() { return minWidth; }
    protected int getSuggestedMinimumHeight() { return minHeight; }
    public static int resolveSizeAndState(int size, int measureSpec, int childMeasuredState) { return resolveSize(size, measureSpec); }
    public static int combineMeasuredStates(int curState, int newState) { return curState | newState; }


    public static final int NOT_FOCUSABLE = 0;
    public static final int FOCUSABLE = 1;
    public static final int FOCUSABLE_AUTO = 16;

    public int getWindowVisibility() { return visibility; }
    protected void onWindowVisibilityChanged(int visibility) {}
    public boolean isFocusableInTouchMode() { return mFocusable; }
    public boolean onCheckIsTextEditor() { return false; }
    public android.view.inputmethod.InputConnection onCreateInputConnection(android.view.inputmethod.EditorInfo outAttrs) { return null; }
    public android.graphics.Matrix getMatrix() { return new android.graphics.Matrix(); }
    public void invalidate(int l, int t, int r, int b) { invalidate(); }
    public void invalidate(android.graphics.Rect dirty) { invalidate(); }
    public android.animation.StateListAnimator getStateListAnimator() { return null; }
    protected void onFinishInflate() {}
    public void getWindowVisibleDisplayFrame(android.graphics.Rect outRect) { if (outRect != null) outRect.set(0, 0, 1194, 834); }
    protected void onVisibilityChanged(View changedView, int visibility) {}
    public boolean isSaveEnabled() { return true; }
    protected void onFocusChanged(boolean gainFocus, int direction, android.graphics.Rect previouslyFocusedRect) {}
    public boolean hasWindowFocus() { return true; }
    public View findFocus() { return focused ? this : null; }
    public void setVerticalScrollBarEnabled(boolean b) {}
    public void setHorizontalScrollBarEnabled(boolean b) {}
    public void setFitsSystemWindows(boolean b) {}
    public void requestApplyInsets() {}
    public void computeScroll() {}

}
