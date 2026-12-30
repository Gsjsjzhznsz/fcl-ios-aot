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

    private static View buildElement(Context context, Element el) {
        String tag = el.getTagName();
        String shortTag = tag.contains(".") ? tag.substring(tag.lastIndexOf('.') + 1) : tag;
        View view;

        switch (shortTag) {
            case "CoordinatorLayout":
                view = new CoordinatorLayout(context);
                break;
            case "ConstraintLayout":
            case "FCLConstraintLayout":
            case "FCLUILayout":
            case "ViewPager2":
            case "FrameLayout":
            case "RelativeLayout":
            case "SkinViewer":
                view = new ConstraintLayout(context);
                break;
            case "ScrollView":
            case "NestedScrollView":
                view = new ScrollView(context, false);
                break;
            case "RecyclerView":
                view = new androidx.recyclerview.widget.RecyclerView(context);
                break;
            case "ListView":
                view = new ScrollView(context, true);
                break;
            case "FCLTabLayout":
            case "TabLayout":
                view = new TabLayout(context);
                break;
            case "LinearLayout":
            case "LinearLayoutCompat":
            case "FCLLinearLayout":
            case "FCLAppBarLayout": {
                LinearLayout ll = new LinearLayout(context);
                String orient = el.getAttribute("android:orientation");
                ll.setOrientation("horizontal".equals(orient) ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
                view = ll;
                break;
            }
            case "FCLSwitch":
            case "SwitchCompat":
            case "Switch": {
                SwitchView sw = new SwitchView(context, SwitchView.MODE_SWITCH);
                sw.setText(resolveString(el.getAttribute("android:text")));
                view = sw;
                break;
            }
            case "FCLCheckBox":
            case "CheckBox": {
                SwitchView cb = new SwitchView(context, SwitchView.MODE_CHECKBOX);
                cb.setText(resolveString(el.getAttribute("android:text")));
                cb.setChecked("true".equals(el.getAttribute("android:checked")));
                view = cb;
                break;
            }
            case "FCLRadioButton":
            case "RadioButton": {
                SwitchView rb = new SwitchView(context, SwitchView.MODE_RADIO);
                rb.setText(resolveString(el.getAttribute("android:text")));
                rb.setChecked("true".equals(el.getAttribute("android:checked")));
                view = rb;
                break;
            }
            case "FCLEditText":
            case "EditText": {
                TextView et = new TextView(context);
                String txt = resolveString(el.getAttribute("android:text"));
                String hint = resolveString(el.getAttribute("android:hint"));
                if (!txt.isEmpty()) {
                    et.setText(txt);
                    et.setTextColor(0xFF1A1A1A);
                } else {
                    et.setText(hint.isEmpty() ? "搜索..." : hint);
                    et.setTextColor(0xFF7A8599);
                }
                et.setTextSize(13f);
                et.setSingleLine(true);
                et.setBackgroundColor(0xF2FFFFFF);
                et.setBackgroundCornerRadius(7f);
                et.setBorder(0x38000000, 1f);
                et.setPadding(10, 7, 10, 7);
                view = et;
                break;
            }
            case "FCLSpinner":
            case "AppCompatSpinner":
            case "Spinner": {
                TextView sp = new TextView(context);
                sp.setText("▾");
                sp.setTextSize(13f);
                sp.setTextColor(0xFF222222);
                sp.setBackgroundColor(0xF2FFFFFF);
                sp.setBackgroundCornerRadius(6f);
                sp.setBorder(0x33000000, 1f);
                sp.setPadding(10, 6, 10, 6);
                sp.setClickable(true);
                view = sp;
                break;
            }
            case "FCLProgressBar":
            case "ProgressBar":
            case "WaveProgressView":
            case "VideoView": {
                View pb = new View(context);
                pb.setVisibility(View.GONE);
                view = pb;
                break;
            }
            case "View":
            case "FCLView":
            case "Space": {
                view = new View(context);
                break;
            }
            case "FCLTextView":
            case "TextView":
            case "FCLDynamicIsland":
            case "FCLButton":
            case "Button": {
                TextView tv = new TextView(context);
                tv.setText(resolveString(el.getAttribute("android:text")));
                float ts = parseDimen(el.getAttribute("android:textSize"), 14f);
                tv.setTextSize(ts);
                tv.setBold(el.getAttribute("android:textStyle").contains("bold"));
                tv.setSingleLine("true".equals(el.getAttribute("android:singleLine")));
                String grav = el.getAttribute("android:gravity");
                if (grav.contains("end") || grav.contains("right")) {
                    tv.setTextAlign(Canvas.ALIGN_RIGHT);
                } else if (grav.contains("center")) {
                    tv.setTextAlign(Canvas.ALIGN_CENTER);
                }
                String tc = el.getAttribute("android:textColor");
                if (tc != null && !tc.isEmpty() && !tc.startsWith("?")) {
                    tv.setTextColor(resolveColor(tc, 0xFF1A1A1A));
                }
                if ("FCLDynamicIsland".equals(shortTag)) {
                    tv.setBackgroundColor(0xEB7797CF);
                    tv.setBackgroundCornerRadius(14f);
                    tv.setTextColor(0xFFFFFFFF);
                    tv.setPadding(16, 6, 16, 6);
                    tv.setText("Fold Craft Launcher");
                } else if ("FCLButton".equals(shortTag) || "Button".equals(shortTag)) {
                    tv.setBackgroundColor(0xEB7797CF);
                    tv.setBackgroundCornerRadius(8f);
                    tv.setTextColor(0xFFFFFFFF);
                    tv.setTextAlign(Canvas.ALIGN_CENTER);
                    tv.setPadding(14, 7, 14, 7);
                    tv.setClickable(true);
                }
                view = tv;
                break;
            }
            case "FCLMenuView":
            case "FCLImageView":
            case "AppCompatImageView":
            case "ImageView":
            case "FCLImageButton":
            case "ImageButton": {
                ImageView iv = new ImageView(context);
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
                    iv.setImageTintColor(0xFF1A1A1A);
                    iv.setBackgroundCornerRadius(8f);
                    iv.setClickable(true);
                } else if ("FCLImageButton".equals(shortTag) || "ImageButton".equals(shortTag)) {
                    iv.setImageTintColor(0xFF2B2B2B);
                    iv.setClickable(true);
                }
                view = iv;
                break;
            }
            default:
                view = new ConstraintLayout(context);
                break;
        }

        // ID
        String rawId = el.getAttribute("android:id");
        if (rawId != null && !rawId.isEmpty()) {
            view.setStringId(stripId(rawId));
        }

        // Visibility (keep progress bars hidden unless explicitly visible in code)
        String vis = el.getAttribute("android:visibility");
        if ("gone".equals(vis)) view.setVisibility(View.GONE);
        else if ("invisible".equals(vis)) view.setVisibility(View.INVISIBLE);

        // Padding
        int pad = (int) parseDimen(el.getAttribute("android:padding"), -1);
        int padH = (int) parseDimen(el.getAttribute("android:paddingHorizontal"), pad);
        int padV = (int) parseDimen(el.getAttribute("android:paddingVertical"), pad);
        int pl = (int) parseDimen(el.getAttribute("android:paddingStart"), padH >= 0 ? padH : view.getPaddingLeft());
        int pr = (int) parseDimen(el.getAttribute("android:paddingEnd"), padH >= 0 ? padH : view.getPaddingRight());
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

    private static void applyShapeDrawable(View view, String name) {
        // Crisp light-theme surface styles matching real Android FCL drawables
        if ("bg_container_white".equals(name)) {
            view.setBackgroundColor(0xE8F6F7FA);
            view.setBackgroundCornerRadius(10f);
            view.setBorder(0x18000000, 0.8f);
            return;
        }
        if ("bg_item_rounded".equals(name)) {
            view.setBackgroundColor(0xF5FFFFFF);
            view.setBackgroundCornerRadius(8f);
            view.setBorder(0x1F000000, 0.8f);
            return;
        }
        if ("bg_tab_top_rounded".equals(name)) {
            view.setBackgroundColor(0xEEFFFFFF);
            view.setBackgroundCornerRadius(10f);
            view.setBorder(0x18000000, 0.8f);
            return;
        }
        if ("bg_container_transparent_clickable".equals(name)) {
            view.setBackgroundColor(0xD8FFFFFF);
            view.setBackgroundCornerRadius(8f);
            view.setBorder(0x1C000000, 0.8f);
            view.setClickable(true);
            return;
        }

        if (resRoot == null) return;
        try {
            Document doc;
            synchronized (SHAPE_CACHE) {
                doc = SHAPE_CACHE.get(name);
                if (doc == null) {
                    File f = new File(resRoot, "drawable/" + name + ".xml");
                    if (!f.exists()) return;
                    doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
                    SHAPE_CACHE.put(name, doc);
                }
            }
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
        } catch (Exception ignored) {}
    }

    private static ViewGroup.LayoutParams parseLayoutParams(Element el, String shortTag) {
        int w = parseLayoutDimen(el.getAttribute("android:layout_width"));
        int h = parseLayoutDimen(el.getAttribute("android:layout_height"));
        if ("FCLMenuView".equals(shortTag)) {
            w = 42;
            h = 42;
        }
        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(w, h);

        int m = (int) parseDimen(el.getAttribute("android:layout_margin"), 0);
        int mh = (int) parseDimen(el.getAttribute("android:layout_marginHorizontal"), m);
        int mv = (int) parseDimen(el.getAttribute("android:layout_marginVertical"), m);
        lp.marginLeft = (int) parseDimen(el.getAttribute("android:layout_marginStart"), mh);
        lp.marginRight = (int) parseDimen(el.getAttribute("android:layout_marginEnd"), mh);
        lp.marginTop = (int) parseDimen(el.getAttribute("android:layout_marginTop"), mv);
        lp.marginBottom = (int) parseDimen(el.getAttribute("android:layout_marginBottom"), mv);

        String wPct = el.getAttribute("app:layout_constraintWidth_percent");
        if (!wPct.isEmpty()) { try { lp.widthPercent = Float.parseFloat(wPct); } catch (Exception ignored) {} }
        String hPct = el.getAttribute("app:layout_constraintHeight_percent");
        if (!hPct.isEmpty()) { try { lp.heightPercent = Float.parseFloat(hPct); } catch (Exception ignored) {} }
        String hBias = el.getAttribute("app:layout_constraintHorizontal_bias");
        if (!hBias.isEmpty()) { try { lp.horizontalBias = Float.parseFloat(hBias); } catch (Exception ignored) {} }
        String weight = el.getAttribute("android:layout_weight");
        if (!weight.isEmpty()) { try { lp.weight = Float.parseFloat(weight); } catch (Exception ignored) {} }

        lp.startToStartOf = stripNullable(el.getAttribute("app:layout_constraintStart_toStartOf"));
        lp.startToEndOf = stripNullable(el.getAttribute("app:layout_constraintStart_toEndOf"));
        lp.endToEndOf = stripNullable(el.getAttribute("app:layout_constraintEnd_toEndOf"));
        lp.endToStartOf = stripNullable(el.getAttribute("app:layout_constraintEnd_toStartOf"));
        lp.topToTopOf = stripNullable(el.getAttribute("app:layout_constraintTop_toTopOf"));
        lp.topToBottomOf = stripNullable(el.getAttribute("app:layout_constraintTop_toBottomOf"));
        lp.bottomToBottomOf = stripNullable(el.getAttribute("app:layout_constraintBottom_toBottomOf"));
        lp.bottomToTopOf = stripNullable(el.getAttribute("app:layout_constraintBottom_toTopOf"));
        return lp;
    }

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
