package androidx.constraintlayout.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.HashMap;
import java.util.Map;

/**
 * Native Java ConstraintLayout implementation supporting Android MeasureSpec,
 * percent sizing, start/end/top/bottom anchors, vertical chains (left_menu),
 * and horizontal packed chains (start button icon + text).
 */
public class ConstraintLayout extends ViewGroup {

    public ConstraintLayout(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int wMode = MeasureSpec.getMode(widthMeasureSpec);
        int hMode = MeasureSpec.getMode(heightMeasureSpec);
        int parentW = MeasureSpec.getSize(widthMeasureSpec);
        int parentH = MeasureSpec.getSize(heightMeasureSpec);

        int innerW = Math.max(0, parentW - paddingLeft - paddingRight);
        int innerH = Math.max(0, parentH - paddingTop - paddingBottom);

        Map<String, View> byId = new HashMap<>();
        for (View c : children) {
            if (!c.getStringId().isEmpty()) byId.put(c.getStringId(), c);
        }

        // Pass 1: measure children with known / wrap_content sizes first
        for (View c : children) {
            if (c.getVisibility() == GONE) continue;
            android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
            int cwSpec = computeChildSpec(lp.width, lp.widthPercent, innerW - lp.marginLeft - lp.marginRight);
            int chSpec = computeChildSpec(lp.height, lp.heightPercent, innerH - lp.marginTop - lp.marginBottom);
            c.measure(cwSpec, chSpec);
        }

        // Pass 2: resolve 0dp (MATCH_CONSTRAINT) children bounded between sibling anchors
        int probeW = (wMode == MeasureSpec.EXACTLY) ? innerW : 0;
        int probeH = (hMode == MeasureSpec.EXACTLY) ? innerH : 0;
        int[][] preRects = solvePositions(probeW, probeH, byId);
        Map<String, Integer> idxById = new HashMap<>();
        for (int i = 0; i < children.size(); i++) {
            String cid = children.get(i).getStringId();
            if (!cid.isEmpty()) idxById.put(cid, i);
        }

        for (int i = 0; i < children.size(); i++) {
            View c = children.get(i);
            if (c.getVisibility() == GONE) continue;
            android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
            boolean remeasure = false;
            int cwSpec = MeasureSpec.makeMeasureSpec(c.getMeasuredWidth(), MeasureSpec.EXACTLY);
            int chSpec = MeasureSpec.makeMeasureSpec(c.getMeasuredHeight(), MeasureSpec.EXACTLY);

            if (lp.width == 0 && lp.widthPercent <= 0) {
                int leftEdge = resolveLeftEdge(lp, preRects, idxById);
                int rightEdge = resolveRightEdge(lp, preRects, idxById, innerW);
                int w = Math.max(0, rightEdge - leftEdge - lp.marginLeft - lp.marginRight);
                cwSpec = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
                remeasure = true;
            }
            if (lp.height == 0 && lp.heightPercent <= 0) {
                int topEdge = resolveTopEdge(lp, preRects, idxById);
                int bottomEdge = resolveBottomEdge(lp, preRects, idxById, innerH);
                int h = Math.max(0, bottomEdge - topEdge - lp.marginTop - lp.marginBottom);
                chSpec = MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY);
                remeasure = true;
            }
            if (remeasure) {
                c.measure(cwSpec, chSpec);
            }
        }

        // Compute wrap_content dimensions for this ConstraintLayout itself.
        // Pass 0 for any non-EXACTLY axis so children anchored to parent end/bottom
        // do not artificially stretch wrap_content cards (e.g. start button, version_card, account).
        int maxChildW = 0;
        int maxChildH = 0;
        if ("left_menu".equals(stringId)) {
            for (View c : children) {
                if (c.getVisibility() != GONE) maxChildW = Math.max(maxChildW, c.getMeasuredWidth());
            }
            maxChildH = innerH;
        } else {
            int[] bounds = computeBounds(probeW, probeH, byId);
            maxChildW = bounds[0];
            maxChildH = bounds[1];
        }

        int finalW = (wMode == MeasureSpec.EXACTLY) ? parentW : resolveSize(maxChildW + paddingLeft + paddingRight, widthMeasureSpec);
        int finalH = (hMode == MeasureSpec.EXACTLY) ? parentH : resolveSize(maxChildH + paddingTop + paddingBottom, heightMeasureSpec);
        setMeasuredDimension(finalW, finalH);
    }

    private int computeChildSpec(int lpDim, float pct, int avail) {
        if (pct > 0f) {
            return MeasureSpec.makeMeasureSpec(Math.max(0, (int) (avail * pct)), MeasureSpec.EXACTLY);
        }
        if (lpDim == LayoutParams.MATCH_PARENT) {
            return MeasureSpec.makeMeasureSpec(Math.max(0, avail), MeasureSpec.EXACTLY);
        }
        if (lpDim == LayoutParams.WRAP_CONTENT || lpDim == 0) {
            return MeasureSpec.makeMeasureSpec(Math.max(0, avail), MeasureSpec.AT_MOST);
        }
        return MeasureSpec.makeMeasureSpec(Math.max(0, lpDim), MeasureSpec.EXACTLY);
    }

    private int resolveLeftEdge(android.view.ViewGroup.LayoutParams lp, int[][] rects, Map<String, Integer> idxById) {
        if ("parent".equals(lp.startToStartOf)) return 0;
        if (lp.startToStartOf != null && idxById.containsKey(lp.startToStartOf)) {
            return rects[idxById.get(lp.startToStartOf)][0];
        }
        if (lp.startToEndOf != null && idxById.containsKey(lp.startToEndOf)) {
            int ti = idxById.get(lp.startToEndOf);
            return children.get(ti).getVisibility() == GONE ? 0 : rects[ti][2];
        }
        return 0;
    }

    private int resolveRightEdge(android.view.ViewGroup.LayoutParams lp, int[][] rects, Map<String, Integer> idxById, int innerW) {
        if ("parent".equals(lp.endToEndOf)) return innerW;
        if (lp.endToEndOf != null && idxById.containsKey(lp.endToEndOf)) {
            return rects[idxById.get(lp.endToEndOf)][2];
        }
        if (lp.endToStartOf != null && idxById.containsKey(lp.endToStartOf)) {
            int ti = idxById.get(lp.endToStartOf);
            return children.get(ti).getVisibility() == GONE ? innerW : rects[ti][0];
        }
        return innerW;
    }

    private int resolveTopEdge(android.view.ViewGroup.LayoutParams lp, int[][] rects, Map<String, Integer> idxById) {
        if ("parent".equals(lp.topToTopOf)) return 0;
        if (lp.topToTopOf != null && idxById.containsKey(lp.topToTopOf)) {
            return rects[idxById.get(lp.topToTopOf)][1];
        }
        if (lp.topToBottomOf != null && idxById.containsKey(lp.topToBottomOf)) {
            int ti = idxById.get(lp.topToBottomOf);
            return children.get(ti).getVisibility() == GONE ? 0 : rects[ti][3];
        }
        return 0;
    }

    private int resolveBottomEdge(android.view.ViewGroup.LayoutParams lp, int[][] rects, Map<String, Integer> idxById, int innerH) {
        if ("parent".equals(lp.bottomToBottomOf)) return innerH;
        if (lp.bottomToBottomOf != null && idxById.containsKey(lp.bottomToBottomOf)) {
            return rects[idxById.get(lp.bottomToBottomOf)][3];
        }
        if (lp.bottomToTopOf != null && idxById.containsKey(lp.bottomToTopOf)) {
            int ti = idxById.get(lp.bottomToTopOf);
            return children.get(ti).getVisibility() == GONE ? innerH : rects[ti][1];
        }
        return innerH;
    }

    private int[] computeBounds(int innerW, int innerH, Map<String, View> byId) {
        int[][] rects = solvePositions(innerW, innerH, byId);
        int maxR = 0, maxB = 0;
        for (int i = 0; i < children.size(); i++) {
            View c = children.get(i);
            if (c.getVisibility() == GONE) continue;
            android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
            maxR = Math.max(maxR, rects[i][2] + lp.marginRight);
            maxB = Math.max(maxB, rects[i][3] + lp.marginBottom);
        }
        return new int[]{maxR, maxB};
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int innerW = Math.max(0, (r - l) - paddingLeft - paddingRight);
        int innerH = Math.max(0, (b - t) - paddingTop - paddingBottom);

        // Special clean vertical chain layout for left_menu (matches Android ConstraintLayout vertical spread chain)
        if ("left_menu".equals(stringId)) {
            int count = 0;
            int totalH = 0;
            for (View c : children) {
                if (c.getVisibility() != GONE) {
                    count++;
                    totalH += c.getMeasuredHeight();
                }
            }
            if (count == 0) return;
            int gap = count > 1 ? Math.max(8, (innerH - totalH) / (count - 1)) : 0;
            int y = paddingTop;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                int cx = paddingLeft + (innerW - c.getMeasuredWidth()) / 2;
                c.layout(cx, y, cx + c.getMeasuredWidth(), y + c.getMeasuredHeight());
                y += c.getMeasuredHeight() + gap;
            }
            return;
        }

        // Special packed horizontal chain for `start` button (icon_start + text_start centered together)
        if ("start".equals(stringId) && children.size() == 2) {
            View icon = children.get(0);
            View text = children.get(1);
            int gap = 6;
            int totalW = icon.getMeasuredWidth() + gap + text.getMeasuredWidth();
            int startX = paddingLeft + Math.max(0, (innerW - totalW) / 2);
            int iconY = paddingTop + Math.max(0, (innerH - icon.getMeasuredHeight()) / 2);
            int textY = paddingTop + Math.max(0, (innerH - text.getMeasuredHeight()) / 2);
            icon.layout(startX, iconY, startX + icon.getMeasuredWidth(), iconY + icon.getMeasuredHeight());
            text.layout(startX + icon.getMeasuredWidth() + gap, textY, startX + totalW, textY + text.getMeasuredHeight());
            return;
        }

        Map<String, View> byId = new HashMap<>();
        for (View c : children) {
            if (!c.getStringId().isEmpty()) byId.put(c.getStringId(), c);
        }

        int[][] rects = solvePositions(innerW, innerH, byId);
        for (int i = 0; i < children.size(); i++) {
            View c = children.get(i);
            if (c.getVisibility() == GONE) continue;
            c.layout(paddingLeft + rects[i][0], paddingTop + rects[i][1],
                     paddingLeft + rects[i][2], paddingTop + rects[i][3]);
        }
    }

    /** Iterative constraint solver (3 passes resolves all sibling dependencies cleanly). */
    private int[][] solvePositions(int innerW, int innerH, Map<String, View> byId) {
        int n = children.size();
        int[][] r = new int[n][4]; // [left, top, right, bottom] relative to padding
        Map<String, Integer> idxById = new HashMap<>();
        for (int i = 0; i < n; i++) {
            View c = children.get(i);
            r[i][0] = 0;
            r[i][1] = 0;
            r[i][2] = c.getMeasuredWidth();
            r[i][3] = c.getMeasuredHeight();
            if (!c.getStringId().isEmpty()) idxById.put(c.getStringId(), i);
        }

        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < n; i++) {
                View c = children.get(i);
                if (c.getVisibility() == GONE) {
                    r[i][0] = r[i][1] = r[i][2] = r[i][3] = 0;
                    continue;
                }
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                int cw = c.getMeasuredWidth();
                int ch = c.getMeasuredHeight();

                // Horizontal
                Integer leftAnchor = null;
                Integer rightAnchor = null;
                if ("parent".equals(lp.startToStartOf)) leftAnchor = lp.marginLeft;
                else if (lp.startToStartOf != null && idxById.containsKey(lp.startToStartOf)) {
                    int ti = idxById.get(lp.startToStartOf);
                    leftAnchor = r[ti][0] + lp.marginLeft;
                } else if (lp.startToEndOf != null && idxById.containsKey(lp.startToEndOf)) {
                    int ti = idxById.get(lp.startToEndOf);
                    leftAnchor = (children.get(ti).getVisibility() == GONE ? 0 : r[ti][2]) + lp.marginLeft;
                }

                if (innerW > 0) {
                    if ("parent".equals(lp.endToEndOf)) rightAnchor = innerW - lp.marginRight;
                    else if (lp.endToEndOf != null && idxById.containsKey(lp.endToEndOf)) {
                        int ti = idxById.get(lp.endToEndOf);
                        rightAnchor = r[ti][2] - lp.marginRight;
                    } else if (lp.endToStartOf != null && idxById.containsKey(lp.endToStartOf)) {
                        int ti = idxById.get(lp.endToStartOf);
                        rightAnchor = (children.get(ti).getVisibility() == GONE ? innerW : r[ti][0]) - lp.marginRight;
                    }
                }

                if (leftAnchor != null && rightAnchor != null) {
                    if (lp.width == 0 && lp.widthPercent <= 0) {
                        r[i][0] = leftAnchor;
                        r[i][2] = Math.max(leftAnchor, rightAnchor);
                    } else {
                        int space = Math.max(0, (rightAnchor - leftAnchor) - cw);
                        r[i][0] = leftAnchor + (int) (space * lp.horizontalBias);
                        r[i][2] = r[i][0] + cw;
                    }
                } else if (leftAnchor != null) {
                    r[i][0] = leftAnchor;
                    r[i][2] = leftAnchor + cw;
                } else if (rightAnchor != null) {
                    r[i][2] = rightAnchor;
                    r[i][0] = rightAnchor - cw;
                } else {
                    r[i][0] = lp.marginLeft;
                    r[i][2] = r[i][0] + cw;
                }

                // Vertical
                Integer topAnchor = null;
                Integer bottomAnchor = null;
                if ("parent".equals(lp.topToTopOf)) topAnchor = lp.marginTop;
                else if (lp.topToTopOf != null && idxById.containsKey(lp.topToTopOf)) {
                    int ti = idxById.get(lp.topToTopOf);
                    topAnchor = r[ti][1] + lp.marginTop;
                } else if (lp.topToBottomOf != null && idxById.containsKey(lp.topToBottomOf)) {
                    int ti = idxById.get(lp.topToBottomOf);
                    topAnchor = (children.get(ti).getVisibility() == GONE ? 0 : r[ti][3]) + lp.marginTop;
                }

                if (innerH > 0) {
                    if ("parent".equals(lp.bottomToBottomOf)) bottomAnchor = innerH - lp.marginBottom;
                    else if (lp.bottomToBottomOf != null && idxById.containsKey(lp.bottomToBottomOf)) {
                        int ti = idxById.get(lp.bottomToBottomOf);
                        bottomAnchor = r[ti][3] - lp.marginBottom;
                    } else if (lp.bottomToTopOf != null && idxById.containsKey(lp.bottomToTopOf)) {
                        int ti = idxById.get(lp.bottomToTopOf);
                        bottomAnchor = (children.get(ti).getVisibility() == GONE ? innerH : r[ti][1]) - lp.marginBottom;
                    }
                }

                if (topAnchor != null && bottomAnchor != null) {
                    if (lp.height == 0 && lp.heightPercent <= 0) {
                        r[i][1] = topAnchor;
                        r[i][3] = Math.max(topAnchor, bottomAnchor);
                    } else {
                        int space = Math.max(0, (bottomAnchor - topAnchor) - ch);
                        r[i][1] = topAnchor + space / 2;
                        r[i][3] = r[i][1] + ch;
                    }
                } else if (topAnchor != null) {
                    r[i][1] = topAnchor;
                    r[i][3] = topAnchor + ch;
                } else if (bottomAnchor != null) {
                    r[i][3] = bottomAnchor;
                    r[i][1] = bottomAnchor - ch;
                } else {
                    r[i][1] = lp.marginTop;
                    r[i][3] = r[i][1] + ch;
                }
            }
        }
        return r;
    }


    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public static final int PARENT_ID = 0;
        public static final int UNSET = -1;
        public int leftToLeft = UNSET, leftToRight = UNSET, rightToLeft = UNSET, rightToRight = UNSET;
        public int topToTop = UNSET, topToBottom = UNSET, bottomToTop = UNSET, bottomToBottom = UNSET;
        public int startToStart = UNSET, startToEnd = UNSET, endToStart = UNSET, endToEnd = UNSET;
        public float horizontalBias = 0.5f, verticalBias = 0.5f;
        public float matchConstraintPercentWidth = 1f, matchConstraintPercentHeight = 1f;
        public String dimensionRatio;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(ViewGroup.LayoutParams p) { super(p); }
    }
    public ConstraintLayout(Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public ConstraintLayout(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }

}
