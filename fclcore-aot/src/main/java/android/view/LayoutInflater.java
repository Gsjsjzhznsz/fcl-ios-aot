package android.view;

import android.content.Context;
import android.graphics.Canvas;
import android.widget.CoordinatorLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SwitchView;
import android.widget.TabLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Pure-Java Android LayoutInflater & Resource Loader (Zero DEX, Zero NSXMLParser).
 * Parses upstream fcl-res/layout/*.xml, values/strings.xml, values-zh/strings.xml,
 * values/colors.xml, and drawable/*.xml shapes directly into Android View trees.
 */
public final class LayoutInflater {
    private final Context boundContext;

    private LayoutInflater(Context context) {
        this.boundContext = context;
    }

    public static LayoutInflater from(Context context) {
        return new LayoutInflater(context);
    }

    public View inflate(int layoutResId, ViewGroup root) {
        return inflate(layoutResId, root, root != null);
    }

    public View inflate(int layoutResId, ViewGroup root, boolean attachToRoot) {
        String name = com.tungsten.fcl.RMap.layoutToName(layoutResId);
        View v = (name != null) ? inflate(boundContext, name) : new ConstraintLayout(boundContext);
        if (root != null && attachToRoot) {
            root.addView(v);
        }
        return v;
    }

    private static final Map<String, String> STRINGS = new HashMap<>();
    private static final Map<String, Integer> COLORS = new HashMap<>();
    private static final Map<String, Document> LAYOUT_CACHE = new HashMap<>();
    private static final Map<String, Document> SHAPE_CACHE = new HashMap<>();
    private static String resRoot = null;
    private static boolean resourcesLoaded = false;

    public static synchronized void ensureResourcesLoaded() {
        if (resourcesLoaded) return;
        resourcesLoaded = true;
        try {
            resRoot = ViewRootImpl.nGetResourceRootPath();
        } catch (UnsatisfiedLinkError ignored) {
            resRoot = "";
        }
        if (resRoot == null || resRoot.isEmpty()) return;
        loadValuesXml(new File(resRoot, "values/strings.xml"), true);
        loadValuesXml(new File(resRoot, "values-zh/strings.xml"), true);
        loadValuesXml(new File(resRoot, "values/colors.xml"), false);
    }

    private static void loadValuesXml(File file, boolean isString) {
        if (!file.exists()) return;
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            NodeList list = doc.getElementsByTagName(isString ? "string" : "color");
            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);
                String name = el.getAttribute("name");
                String val = el.getTextContent();
                if (name == null || val == null) continue;
                val = val.trim().replace("\\n", "\n").replace("\\'", "'");
                if (isString) {
                    STRINGS.put(name, val);
                } else {
                    Integer c = parseHexColor(val);
                    if (c != null) COLORS.put(name, c);
                }
            }
        } catch (Exception ignored) {}
    }

    public static String resolveString(String raw) {
        ensureResourcesLoaded();
        if (raw == null) return "";
        if (raw.startsWith("@string/")) {
            String key = raw.substring("@string/".length());
            return STRINGS.getOrDefault(key, key);
        }
        return raw;
    }

    public static int resolveColor(String raw, int fallback) {
        ensureResourcesLoaded();
        if (raw == null || raw.isEmpty()) return fallback;
        if (raw.startsWith("#")) {
            Integer c = parseHexColor(raw);
            return c != null ? c : fallback;
        }
        if (raw.startsWith("@color/")) {
            return COLORS.getOrDefault(raw.substring("@color/".length()), fallback);
        }
        if ("@android:color/white".equals(raw)) return 0xFFFFFFFF;
        if ("@android:color/black".equals(raw)) return 0xFF000000;
        if ("@android:color/transparent".equals(raw)) return 0x00000000;
        if ("@android:color/darker_gray".equals(raw)) return 0xFFAAAAAA;
        return fallback;
    }

    private static Integer parseHexColor(String hex) {
        try {
            String s = hex.startsWith("#") ? hex.substring(1) : hex;
            long v = Long.parseLong(s, 16);
            if (s.length() == 6) return (int) (0xFF000000L | v);
            if (s.length() == 8) return (int) v;
        } catch (Exception ignored) {}
        return null;
    }

    public static View inflate(Context context, String layoutName) {
        ensureResourcesLoaded();
        if (resRoot == null || resRoot.isEmpty()) return new ConstraintLayout(context);
        String fname = layoutName.endsWith(".xml") ? layoutName : (layoutName + ".xml");
        try {
            Document doc;
            synchronized (LAYOUT_CACHE) {
                doc = LAYOUT_CACHE.get(fname);
                if (doc == null) {
                    File file = new File(resRoot, "layout/" + fname);
                    if (!file.exists()) return new ConstraintLayout(context);
                    doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
                    LAYOUT_CACHE.put(fname, doc);
                }
            }
            return buildElement(context, doc.getDocumentElement());
        } catch (Exception e) {
            return new ConstraintLayout(context);
        }
    }

    private static View instantiateByTag(Context context, String tag, Element el) {
        String className = tag;
        if (!tag.contains(".")) {
            if ("View".equals(tag) || "SurfaceView".equals(tag) || "TextureView".equals(tag) || "ViewStub".equals(tag)) {
                className = "android.view." + tag;
            } else if ("WebView".equals(tag)) {
                className = "android.webkit.WebView";
            } else {
                className = "android.widget." + tag;
            }
        }
        try {
            Class<?> cls = Class.forName(className);
            if (View.class.isAssignableFrom(cls)) {
                try {
                    return (View) cls.getConstructor(Context.class, android.util.AttributeSet.class).newInstance(context, null);
                } catch (NoSuchMethodException ignored) {
                    return (View) cls.getConstructor(Context.class).newInstance(context);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static View buildElement(Context context, Element el) {
        String tag = el.getTagName();
        if ("include".equals(tag)) {
            String layoutAttr = el.getAttribute("layout");
            View included = null;
            if (layoutAttr != null && layoutAttr.startsWith("@layout/")) {
                included = inflate(context, layoutAttr.substring("@layout/".length()));
            }
            if (included == null) included = new ConstraintLayout(context);
            String incId = el.getAttribute("android:id");
            if (incId != null && !incId.isEmpty()) included.setStringId(stripId(incId));
            return included;
        }
        if ("merge".equals(tag)) {
            ConstraintLayout cl = new ConstraintLayout(context);
            NodeList children = el.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                Node n = children.item(i);
                if (n instanceof Element) {
                    View child = buildElement(context, (Element) n);
                    cl.addView(child);
                }
            }
            return cl;
        }

        String shortTag = tag.contains(".") ? tag.substring(tag.lastIndexOf('.') + 1) : tag;
        View view = instantiateByTag(context, tag, el);
        if (view == null) {
            if ("ScrollView".equals(shortTag) || "NestedScrollView".equals(shortTag)) {
                view = new ScrollView(context, false);
            } else if ("LinearLayout".equals(shortTag) || "LinearLayoutCompat".equals(shortTag)) {
                view = new LinearLayout(context);
            } else if ("View".equals(shortTag) || "Space".equals(shortTag)) {
                view = new View(context);
            } else {
                view = new ConstraintLayout(context);
            }
        }

        // LinearLayout orientation (Android default is HORIZONTAL when omitted!) & gravity
        if (view instanceof LinearLayout) {
            LinearLayout ll = (LinearLayout) view;
            String orient = el.getAttribute("android:orientation");
            ll.setOrientation("vertical".equals(orient) ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            int g = parseGravity(el.getAttribute("android:gravity"));
            if (g != -1) ll.setGravity(g);
        }

        if (view instanceof android.widget.CompoundButton) {
            android.widget.CompoundButton cb = (android.widget.CompoundButton) view;
            String txt = resolveString(el.getAttribute("android:text"));
            if (!txt.isEmpty()) cb.setText(txt);
            if ("true".equals(el.getAttribute("android:checked"))) cb.setChecked(true);
        } else if (view instanceof TextView) {
            TextView tv = (TextView) view;
            String txt = resolveString(el.getAttribute("android:text"));
            if (!txt.isEmpty()) tv.setText(txt);
            String hint = resolveString(el.getAttribute("android:hint"));
            if (!hint.isEmpty()) tv.setHint(hint);
            float ts = parseDimen(el.getAttribute("android:textSize"), 14f);
            if (!el.getAttribute("android:textSize").isEmpty()) tv.setTextSize(ts);
            if (el.getAttribute("android:textStyle").contains("bold")) tv.setBold(true);
            if ("true".equals(el.getAttribute("android:singleLine"))) tv.setSingleLine(true);
            int g = parseGravity(el.getAttribute("android:gravity"));
            if (g != -1) tv.setGravity(g);
            String tc = el.getAttribute("android:textColor");
            if (tc != null && !tc.isEmpty() && !tc.startsWith("?")) {
                tv.setTextColor(resolveColor(tc, 0xFF16181D));
            }
            if ("FCLButton".equals(shortTag) || "Button".equals(shortTag) || "MaterialButton".equals(shortTag)) {
                boolean isRipple = "true".equals(el.getAttribute("app:ripple"));
                tv.setBackgroundColor(isRipple ? 0xE87797CF : 0xF0FFFFFF);
                tv.setBackgroundCornerRadius(8f);
                if (!isRipple) tv.setBorder(0x28000000, 0.8f);
                tv.setTextColor(isRipple ? 0xFFFFFFFF : 0xFF16181D);
                tv.setGravity(Gravity.CENTER);
                tv.setPadding(14, 8, 14, 8);
                tv.setClickable(true);
            }
        }
        if (view instanceof ImageView) {
            ImageView iv = (ImageView) view;
            String src = el.getAttribute("android:src");
            String appSrc = el.getAttribute("app:srcCompat");
            String bg = el.getAttribute("android:background");
            if (src != null && src.startsWith("@drawable/")) {
                iv.setImageDrawableName(src.substring("@drawable/".length()));
            } else if (appSrc != null && appSrc.startsWith("@drawable/")) {
                iv.setImageDrawableName(appSrc.substring("@drawable/".length()));
            } else if (bg != null && bg.startsWith("@drawable/ic_")) {
                iv.setImageDrawableName(bg.substring("@drawable/".length()));
            }
            if ("FCLMenuView".equals(shortTag)) {
                iv.setPadding(9, 9, 9, 9);
                iv.setBackgroundCornerRadius(8f);
                iv.setClickable(true);
            } else if ("FCLImageButton".equals(shortTag) || "ImageButton".equals(shortTag)) {
                iv.setClickable(true);
            }
        }

        // ID
        String rawId = el.getAttribute("android:id");
        if (rawId != null && !rawId.isEmpty()) {
            view.setStringId(stripId(rawId));
        }

        // Visibility
        String vis = el.getAttribute("android:visibility");
        if ("gone".equals(vis)) view.setVisibility(View.GONE);
        else if ("invisible".equals(vis)) view.setVisibility(View.INVISIBLE);

        // Padding (supports both Start/End and Left/Right)
        int pad = (int) parseDimen(el.getAttribute("android:padding"), -1);
        int padH = (int) parseDimen(el.getAttribute("android:paddingHorizontal"), pad);
        int padV = (int) parseDimen(el.getAttribute("android:paddingVertical"), pad);
        String pStartAttr = !el.getAttribute("android:paddingStart").isEmpty()
                ? el.getAttribute("android:paddingStart") : el.getAttribute("android:paddingLeft");
        String pEndAttr = !el.getAttribute("android:paddingEnd").isEmpty()
                ? el.getAttribute("android:paddingEnd") : el.getAttribute("android:paddingRight");
        int pl = (int) parseDimen(pStartAttr, padH >= 0 ? padH : view.getPaddingLeft());
        int pr = (int) parseDimen(pEndAttr, padH >= 0 ? padH : view.getPaddingRight());
        int pt = (int) parseDimen(el.getAttribute("android:paddingTop"), padV >= 0 ? padV : view.getPaddingTop());
        int pb = (int) parseDimen(el.getAttribute("android:paddingBottom"), padV >= 0 ? padV : view.getPaddingBottom());
        view.setPadding(Math.max(0, pl), Math.max(0, pt), Math.max(0, pr), Math.max(0, pb));

        // Background shape/color
        String bg = el.getAttribute("android:background");
        if (bg != null && !bg.isEmpty() && !bg.startsWith("?") && !bg.startsWith("@drawable/ic_")) {
            if (bg.startsWith("@drawable/")) {
                applyShapeDrawable(view, bg.substring("@drawable/".length()));
            } else {
                int c = resolveColor(bg, 0);
                if (c != 0) view.setBackgroundColor(c);
            }
        }

        // Clickable
        if ("true".equals(el.getAttribute("android:clickable"))) {
            view.setClickable(true);
        }

        // LayoutParams
        ViewGroup.LayoutParams lp = parseLayoutParams(el, shortTag);
        view.setLayoutParams(lp);

        // Recurse children (handle TabItem directly inside TabLayout)
        if (view instanceof TabLayout) {
            TabLayout tl = (TabLayout) view;
            NodeList nl = el.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    Element childEl = (Element) n;
                    String cTag = childEl.getTagName();
                    if (cTag.endsWith("TabItem")) {
                        String tText = resolveString(childEl.getAttribute("android:text"));
                        String tIcon = childEl.getAttribute("android:icon");
                        String iconName = (tIcon != null && tIcon.startsWith("@drawable/"))
                                ? tIcon.substring("@drawable/".length()) : null;
                        tl.addTab(tText, iconName);
                    }
                }
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            NodeList nl = el.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    View child = buildElement(context, (Element) n);
                    vg.addView(child);
                }
            }
        }
        return view;
    }

    public static boolean applyShapeDrawable(View view, String name) {
        if ("bg_right_menu".equals(name)) {
            view.setBackgroundColor(0xD6F6F8FC);
            view.setBackgroundCornerRadius(0f);
            view.setBorder(0x18000000, 0.8f);
            return true;
        }
        if ("bg_container_white".equals(name)) {
            view.setBackgroundColor(0xEBF6F7FA);
            view.setBackgroundCornerRadius(10f);
            view.setBorder(0x1A000000, 0.8f);
            return true;
        }
        if (name != null && name.startsWith("bg_item_rounded")) {
            view.setBackgroundColor(0xF5FFFFFF);
            view.setBackgroundCornerRadius(8f);
            view.setBorder(0x1F000000, 0.8f);
            return true;
        }
        if ("bg_tab_top_rounded".equals(name)) {
            view.setBackgroundColor(0xF2FFFFFF);
            view.setBackgroundCornerRadius(10f);
            view.setBorder(0x1A000000, 0.8f);
            return true;
        }
        if ("bg_container_transparent_clickable".equals(name)) {
            view.setBackgroundColor(0xE0FFFFFF);
            view.setBackgroundCornerRadius(8f);
            view.setBorder(0x1C000000, 0.8f);
            view.setClickable(true);
            return true;
        }
        if ("fcl_button".equals(name)) {
            view.setBackgroundColor(0xE87797CF);
            view.setBackgroundCornerRadius(8f);
            return true;
        }

        if (resRoot == null) return false;
        try {
            Document doc;
            synchronized (SHAPE_CACHE) {
                doc = SHAPE_CACHE.get(name);
                if (doc == null) {
                    File f = new File(resRoot, "drawable/" + name + ".xml");
                    if (!f.exists()) return false;
                    doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
                    SHAPE_CACHE.put(name, doc);
                }
            }
            String rootTag = doc.getDocumentElement() != null ? doc.getDocumentElement().getTagName() : "";
            if ("vector".equals(rootTag)) return false;
            NodeList solids = doc.getElementsByTagName("solid");
            if (solids.getLength() > 0) {
                String col = ((Element) solids.item(0)).getAttribute("android:color");
                view.setBackgroundColor(resolveColor(col, 0xE6FFFFFF));
            }
            NodeList corners = doc.getElementsByTagName("corners");
            if (corners.getLength() > 0) {
                Element c = (Element) corners.item(0);
                float r = parseDimen(c.getAttribute("android:radius"), 0f);
                if (r <= 0) r = parseDimen(c.getAttribute("android:topLeftRadius"), 0f);
                if (r > 0) view.setBackgroundCornerRadius(r);
            }
            NodeList strokes = doc.getElementsByTagName("stroke");
            if (strokes.getLength() > 0) {
                Element s = (Element) strokes.item(0);
                int sc = resolveColor(s.getAttribute("android:color"), 0x22000000);
                float sw = parseDimen(s.getAttribute("android:width"), 1f);
                view.setBorder(sc, sw);
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static int parseGravity(String grav) {
        if (grav == null || grav.isEmpty()) return -1;
        int g = 0;
        String[] parts = grav.split("\\|");
        for (String raw : parts) {
            String p = raw.trim();
            if ("center".equals(p)) g |= Gravity.CENTER;
            else if ("center_horizontal".equals(p)) g |= Gravity.CENTER_HORIZONTAL;
            else if ("center_vertical".equals(p)) g |= Gravity.CENTER_VERTICAL;
            else if ("start".equals(p) || "left".equals(p)) g |= Gravity.START;
            else if ("end".equals(p) || "right".equals(p)) g |= Gravity.END;
            else if ("top".equals(p)) g |= Gravity.TOP;
            else if ("bottom".equals(p)) g |= Gravity.BOTTOM;
        }
        return g == 0 ? -1 : g;
    }

    private static ViewGroup.LayoutParams parseLayoutParams(Element el, String shortTag) {
        int w = parseLayoutDimen(el.getAttribute("android:layout_width"));
        int h = parseLayoutDimen(el.getAttribute("android:layout_height"));
        if ("FCLMenuView".equals(shortTag)) {
            w = 42;
            h = 42;
        }
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(w, h);

        int m = (int) parseDimen(el.getAttribute("android:layout_margin"), 0);
        int mh = (int) parseDimen(el.getAttribute("android:layout_marginHorizontal"), m);
        int mv = (int) parseDimen(el.getAttribute("android:layout_marginVertical"), m);
        String mStartAttr = !el.getAttribute("android:layout_marginStart").isEmpty()
                ? el.getAttribute("android:layout_marginStart") : el.getAttribute("android:layout_marginLeft");
        String mEndAttr = !el.getAttribute("android:layout_marginEnd").isEmpty()
                ? el.getAttribute("android:layout_marginEnd") : el.getAttribute("android:layout_marginRight");
        lp.setMargins(
            (int) parseDimen(mStartAttr, mh),
            (int) parseDimen(el.getAttribute("android:layout_marginTop"), mv),
            (int) parseDimen(mEndAttr, mh),
            (int) parseDimen(el.getAttribute("android:layout_marginBottom"), mv)
        );

        int lg = parseGravity(el.getAttribute("android:layout_gravity"));
        if (lg != -1) lp.gravity = lg;

        String wPct = el.getAttribute("app:layout_constraintWidth_percent");
        if (!wPct.isEmpty()) { try { lp.widthPercent = Float.parseFloat(wPct); } catch (Exception ignored) {} }
        String hPct = el.getAttribute("app:layout_constraintHeight_percent");
        if (!hPct.isEmpty()) { try { lp.heightPercent = Float.parseFloat(hPct); } catch (Exception ignored) {} }
        String hBias = el.getAttribute("app:layout_constraintHorizontal_bias");
        if (!hBias.isEmpty()) { try { lp.horizontalBias = Float.parseFloat(hBias); } catch (Exception ignored) {} }
        String vBias = el.getAttribute("app:layout_constraintVertical_bias");
        if (!vBias.isEmpty()) { try { lp.verticalBias = Float.parseFloat(vBias); } catch (Exception ignored) {} }
        String weight = el.getAttribute("android:layout_weight");
        if (!weight.isEmpty()) { try { lp.weight = Float.parseFloat(weight); } catch (Exception ignored) {} }

        lp.startToStartOf = firstNonNull(
                stripNullable(el.getAttribute("app:layout_constraintStart_toStartOf")),
                stripNullable(el.getAttribute("app:layout_constraintLeft_toLeftOf")));
        lp.startToEndOf = firstNonNull(
                stripNullable(el.getAttribute("app:layout_constraintStart_toEndOf")),
                stripNullable(el.getAttribute("app:layout_constraintLeft_toRightOf")));
        lp.endToEndOf = firstNonNull(
                stripNullable(el.getAttribute("app:layout_constraintEnd_toEndOf")),
                stripNullable(el.getAttribute("app:layout_constraintRight_toRightOf")));
        lp.endToStartOf = firstNonNull(
                stripNullable(el.getAttribute("app:layout_constraintEnd_toStartOf")),
                stripNullable(el.getAttribute("app:layout_constraintRight_toLeftOf")));
        lp.topToTopOf = stripNullable(el.getAttribute("app:layout_constraintTop_toTopOf"));
        lp.topToBottomOf = stripNullable(el.getAttribute("app:layout_constraintTop_toBottomOf"));
        lp.bottomToBottomOf = stripNullable(el.getAttribute("app:layout_constraintBottom_toBottomOf"));
        lp.bottomToTopOf = stripNullable(el.getAttribute("app:layout_constraintBottom_toTopOf"));
        return lp;
    }

    private static String firstNonNull(String a, String b) { return a != null ? a : b; }

    private static int parseLayoutDimen(String raw) {
        if ("match_parent".equals(raw) || "fill_parent".equals(raw)) return ViewGroup.LayoutParams.MATCH_PARENT;
        if ("wrap_content".equals(raw) || raw == null || raw.isEmpty()) return ViewGroup.LayoutParams.WRAP_CONTENT;
        return (int) parseDimen(raw, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static float parseDimen(String raw, float fallback) {
        if (raw == null || raw.isEmpty()) return fallback;
        String s = raw.replace("dp", "").replace("dip", "").replace("sp", "").replace("px", "").trim();
        try { return Float.parseFloat(s); } catch (Exception e) { return fallback; }
    }

    private static String stripNullable(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        if ("parent".equals(raw)) return "parent";
        return stripId(raw);
    }

    private static String stripId(String raw) {
        if (raw.startsWith("@+id/")) return raw.substring("@+id/".length());
        if (raw.startsWith("@id/")) return raw.substring("@id/".length());
        return raw;
    }
}
