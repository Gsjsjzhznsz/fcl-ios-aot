package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import java.util.ArrayList;
import java.util.List;

/**
 * Native FCLTabLayout rendering upstream TabItem icons & labels with active indicator bar.
 * Wraps TabCells inside a horizontal LinearLayout child (getChildAt(0)) to match Material TabLayout's
 * SlidingTabIndicator ViewGroup structure expected by DownloadUI.onCreate().
 */
public class TabLayout extends LinearLayout {

    public interface OnTabSelectedListener {
        void onTabSelected(int position);
    }

    private final LinearLayout slidingTabStrip;
    private final List<TabCell> tabs = new ArrayList<>();
    private int selectedIndex = 0;
    private OnTabSelectedListener listener;

    public TabLayout(Context context) {
        this(context, null);
    }

    public TabLayout(Context context, android.util.AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TabLayout(Context context, android.util.AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(HORIZONTAL);
        setBackgroundColor(0xE8FFFFFF);
        setBackgroundCornerRadius(10f);
        setPadding(6, 4, 6, 4);
        this.slidingTabStrip = new LinearLayout(context);
        this.slidingTabStrip.setOrientation(HORIZONTAL);
        this.slidingTabStrip.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        super.addView(this.slidingTabStrip);
    }

    public void setOnTabSelectedListener(OnTabSelectedListener l) {
        this.listener = l;
    }

    public int getSelectedTabPosition() {
        return selectedIndex;
    }

    public int getTabCount() {
        return tabs.size();
    }

    public void addTab(String title, String iconDrawableName) {
        final int idx = tabs.size();
        TabCell cell = new TabCell(context, title, iconDrawableName);
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT);
        lp.weight = 1f;
        cell.setLayoutParams(lp);
        cell.setOnClickListener(v -> selectTab(idx, true));
        tabs.add(cell);
        slidingTabStrip.addView(cell);
        updateSelectionVisuals();
    }

    public void selectTab(int index, boolean notify) {
        if (index < 0 || index >= tabs.size()) return;
        selectedIndex = index;
        updateSelectionVisuals();
        if (notify && listener != null) {
            listener.onTabSelected(index);
        }
    }

    private void updateSelectionVisuals() {
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).setActive(i == selectedIndex);
        }
        invalidate();
    }

    private static final class TabCell extends View {
        private final String title;
        private final String iconName;
        private boolean active = false;

        TabCell(Context context, String title, String iconName) {
            super(context);
            this.title = title != null ? title : "";
            this.iconName = iconName;
            setClickable(true);
            setPadding(6, 8, 6, 10);
        }

        void setActive(boolean a) {
            this.active = a;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            float tw = Canvas.measureTextWidth(title, 12.5f, active);
            int iconW = (iconName != null && !iconName.isEmpty()) ? 20 : 0;
            int desiredW = (int) Math.ceil(tw) + iconW + paddingLeft + paddingRight + 8;
            int desiredH = 38;
            setMeasuredDimension(resolveSize(desiredW, widthMeasureSpec), resolveSize(desiredH, heightMeasureSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            boolean hasSolidBg = backgroundColor != 0 && ((backgroundColor >>> 24) & 0xFF) > 140;
            int color;
            if (active) {
                if (hasSolidBg) {
                    int r = (backgroundColor >> 16) & 0xFF;
                    int g = (backgroundColor >> 8) & 0xFF;
                    int b = backgroundColor & 0xFF;
                    double lum = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
                    color = lum < 0.62 ? 0xFFFFFFFF : 0xFF1F3B6D;
                } else {
                    color = 0xFF2B579A;
                    canvas.drawRoundRect(3, 2, w - 3, h - 4, 7f, 7f, 0x267797CF);
                }
            } else {
                color = 0xFF333333;
            }
            float textW = Canvas.measureTextWidth(title, 12.5f, active);
            boolean hasIcon = iconName != null && !iconName.isEmpty();
            float iconSize = hasIcon ? 16f : 0f;
            float gap = (hasIcon && !title.isEmpty()) ? 5f : 0f;
            float totalW = iconSize + gap + textW;
            float startX = Math.max(4f, (w - totalW) / 2f);

            if (hasIcon) {
                float iy = (h - 3f - iconSize) / 2f;
                canvas.drawDrawable(iconName, startX, iy, startX + iconSize, iy + iconSize, Canvas.SCALE_FIT_CENTER, color);
            }
            if (!title.isEmpty()) {
                float tx = startX + iconSize + gap;
                float ty = (h - 3f - 12.5f * 1.2f) / 2f;
                canvas.drawText(title, tx, ty, Math.max(10f, w - tx - 4f), 12.5f, color, active, Canvas.ALIGN_LEFT);
            }
            if (active) {
                canvas.drawRoundRect(w * 0.2f, h - 3.5f, w * 0.8f, h - 1f, 1.5f, 1.5f, 0xFF4E77C1);
            }
        }
    }
}
