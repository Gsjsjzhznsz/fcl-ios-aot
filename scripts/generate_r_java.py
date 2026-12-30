#!/usr/bin/env python3
"""
Generates com.tungsten.fcl.R, com.tungsten.fcllibrary.R, com.tungsten.fcl.RMap,
com.tungsten.fcl.BuildConfig, and all com.tungsten.fcl.databinding.*Binding classes
directly from upstream FCL Android resources (build/fcl-res/) for zero-DEX JVM compilation.
"""
import os
import re
import sys
import xml.etree.ElementTree as ET

NS_ANDROID = "{http://schemas.android.com/apk/res/android}"
IDENT_RE = re.compile(r"[^A-Za-z0-9_]")

SHORT_VIEW_MAP = {
    "View": "android.view.View",
    "ViewStub": "android.view.View",
    "SurfaceView": "android.view.SurfaceView",
    "TextureView": "android.view.TextureView",
    "WebView": "android.webkit.WebView",
    "merge": "android.view.View",
    "include": "android.view.View",
    "fragment": "android.view.View",
}

JAVA_KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
    "class", "const", "continue", "default", "do", "double", "else", "enum",
    "extends", "final", "finally", "float", "for", "goto", "if", "implements",
    "import", "instanceof", "int", "interface", "long", "native", "new",
    "package", "private", "protected", "public", "return", "short", "static",
    "strictfp", "super", "switch", "synchronized", "this", "throw", "throws",
    "transient", "try", "void", "volatile", "while",
}


def sanitize(name: str) -> str:
    s = IDENT_RE.sub("_", name.strip())
    if not s or s[0].isdigit():
        s = "_" + s
    return s


def to_pascal_case(name: str) -> str:
    parts = [p for p in re.split(r"[^A-Za-z0-9]+", name) if p]
    return "".join(p[0].upper() + p[1:] for p in parts)


def to_camel_case(name: str) -> str:
    parts = [p for p in name.split("_") if p]
    if not parts:
        return "view"
    res = parts[0] + "".join(p[0].upper() + p[1:] for p in parts[1:])
    if res in JAVA_KEYWORDS:
        res = res + "_"
    return res


def resolve_view_type(tag: str) -> str:
    if "." in tag:
        return tag
    if tag in SHORT_VIEW_MAP:
        return SHORT_VIEW_MAP[tag]
    return "android.widget." + tag


def collect_resources(res_dir: str):
    layouts = set()
    drawables = set()
    ids = set()
    strings = {"app_version", "curse_api_key", "oauth_api_key", "file_browser_provider"}
    colors = set()
    attrs = set()
    styles = set()
    dimens = set()
    arrays = set()
    anims = set()
    mipmaps = set()
    raws = set()
    xmls = set()
    bools = set()
    integers = set()
    styleables = {}
    layout_specs = {}  # layout_name -> (root_type, [(field_name, id_name, view_type), ...])

    layout_dir = os.path.join(res_dir, "layout")
    if os.path.isdir(layout_dir):
        for fn in sorted(os.listdir(layout_dir)):
            if not fn.endswith(".xml"):
                continue
            lname = sanitize(fn[:-4])
            layouts.add(lname)
            try:
                tree = ET.parse(os.path.join(layout_dir, fn))
                root = tree.getroot()
                root_type = resolve_view_type(root.tag)
                seen_fields = {}
                fields = []
                for el in root.iter():
                    raw_id = el.attrib.get(NS_ANDROID + "id", "")
                    id_name = None
                    if raw_id.startswith("@+id/"):
                        id_name = sanitize(raw_id[5:])
                    elif raw_id.startswith("@id/"):
                        id_name = sanitize(raw_id[4:])
                    if id_name:
                        ids.add(id_name)
                        fname = to_camel_case(id_name)
                        inc_layout = el.attrib.get("layout", "")
                        if el.tag == "include" and inc_layout.startswith("@layout/"):
                            vtype = "com.tungsten.fcl.databinding." + to_pascal_case(sanitize(inc_layout[8:])) + "Binding"
                        else:
                            vtype = resolve_view_type(el.tag)
                        if fname not in seen_fields:
                            seen_fields[fname] = True
                            fields.append((fname, id_name, vtype))
                layout_specs[lname] = (root_type, fields)
            except Exception as e:
                print(f"WARN: failed parsing layout {fn}: {e}", file=sys.stderr)

    def scan_dir(sub, target_set):
        d = os.path.join(res_dir, sub)
        if os.path.isdir(d):
            for fn in sorted(os.listdir(d)):
                stem, _ = os.path.splitext(fn)
                if stem:
                    target_set.add(sanitize(stem))

    scan_dir("drawable", drawables)
    scan_dir("anim", anims)
    scan_dir("raw", raws)
    scan_dir("xml", xmls)
    scan_dir("xml-v33", xmls)
    for msub in ("mipmap", "mipmap-anydpi-v26", "mipmap-hdpi", "mipmap-mdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"):
        scan_dir(msub, mipmaps)

    for entry in sorted(os.listdir(res_dir)):
        if not entry.startswith("values"):
            continue
        vdir = os.path.join(res_dir, entry)
        if not os.path.isdir(vdir):
            continue
        for fn in sorted(os.listdir(vdir)):
            if not fn.endswith(".xml"):
                continue
            try:
                tree = ET.parse(os.path.join(vdir, fn))
                for el in tree.getroot():
                    tag = el.tag
                    name = el.attrib.get("name", "")
                    if not name:
                        continue
                    sname = sanitize(name)
                    if tag == "string":
                        strings.add(sname)
                    elif tag == "color":
                        colors.add(sname)
                    elif tag == "style":
                        styles.add(sname)
                    elif tag == "dimen":
                        dimens.add(sname)
                    elif tag in ("string-array", "integer-array", "array"):
                        arrays.add(sname)
                    elif tag == "bool":
                        bools.add(sname)
                    elif tag == "integer":
                        integers.add(sname)
                    elif tag == "attr":
                        attrs.add(sname)
                    elif tag == "item" and el.attrib.get("type") == "id":
                        ids.add(sname)
                    elif tag == "declare-styleable":
                        children = []
                        for child in el:
                            cname = child.attrib.get("name", "")
                            if cname:
                                sc = sanitize(cname)
                                attrs.add(sc)
                                children.append(sc)
                        styleables[sname] = children
            except Exception:
                pass

    return {
        "layout": sorted(layouts),
        "drawable": sorted(drawables),
        "id": sorted(ids),
        "string": sorted(strings),
        "color": sorted(colors),
        "attr": sorted(attrs),
        "style": sorted(styles),
        "dimen": sorted(dimens),
        "array": sorted(arrays),
        "anim": sorted(anims),
        "mipmap": sorted(mipmaps),
        "raw": sorted(raws),
        "xml": sorted(xmls),
        "bool": sorted(bools),
        "integer": sorted(integers),
        "styleables": styleables,
        "layout_specs": layout_specs,
    }


def assign_ids(items, base):
    return [(name, base + idx) for idx, name in enumerate(items)]


def write_r_class(out_path: str, pkg: str, groups, styleables):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    lines = [
        f"package {pkg};",
        "",
        "/** Auto-generated from upstream FCL resources for zero-DEX JVM execution. */",
        "public final class R {",
    ]
    for cls_name, pairs in groups.items():
        lines.append(f"    public static final class {cls_name} {{")
        for k, v in pairs:
            lines.append(f"        public static final int {k} = 0x{v:08x};")
        lines.append("    }")

    attr_map = dict(groups["attr"])
    lines.append("    public static final class styleable {")
    for sname in sorted(styleables.keys()):
        children = styleables[sname]
        vals = ", ".join(f"0x{attr_map.get(c, 0):08x}" for c in children)
        lines.append(f"        public static final int[] {sname} = new int[]{{{vals}}};")
        for idx, c in enumerate(children):
            lines.append(f"        public static final int {sname}_{c} = {idx};")
    lines.append("    }")
    lines.append("}")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def write_rmap_class(out_path: str, groups):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    lines = [
        "package com.tungsten.fcl;",
        "",
        "import java.util.HashMap;",
        "import java.util.Map;",
        "",
        "/** Reverse lookup table for upstream Android R.* integer IDs. */",
        "public final class RMap {",
        "    private static final Map<Integer, String> ID_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> LAYOUT_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> STRING_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> DRAWABLE_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> COLOR_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> ARRAY_MAP = new HashMap<>();",
        "    private static final Map<Integer, String> RAW_MAP = new HashMap<>();",
        "",
    ]

    def emit_init(fn_name, map_name, pairs):
        lines.append(f"    private static void {fn_name}() {{")
        for k, v in pairs:
            lines.append(f'        {map_name}.put(0x{v:08x}, "{k}");')
        lines.append("    }")

    emit_init("initIds", "ID_MAP", groups["id"])
    emit_init("initLayouts", "LAYOUT_MAP", groups["layout"])
    emit_init("initStrings", "STRING_MAP", groups["string"])
    emit_init("initDrawables", "DRAWABLE_MAP", groups["drawable"])
    emit_init("initColors", "COLOR_MAP", groups["color"])
    emit_init("initArrays", "ARRAY_MAP", groups["array"])
    emit_init("initRaws", "RAW_MAP", groups["raw"])

    lines.extend([
        "    static {",
        "        initIds();",
        "        initLayouts();",
        "        initStrings();",
        "        initDrawables();",
        "        initColors();",
        "        initArrays();",
        "        initRaws();",
        "    }",
        "    public static String idToName(int id) { return ID_MAP.get(id); }",
        "    public static String layoutToName(int id) { return LAYOUT_MAP.get(id); }",
        "    public static String stringToName(int id) { return STRING_MAP.get(id); }",
        "    public static String drawableToName(int id) { return DRAWABLE_MAP.get(id); }",
        "    public static String colorToName(int id) { return COLOR_MAP.get(id); }",
        "    public static String arrayToName(int id) { return ARRAY_MAP.get(id); }",
        "    public static String rawToName(int id) { return RAW_MAP.get(id); }",
        "}",
    ])
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def write_build_config(out_path: str):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    content = """package com.tungsten.fcl;

public final class BuildConfig {
    public static final boolean DEBUG = false;
    public static final String APPLICATION_ID = "com.tungsten.fcl";
    public static final String BUILD_TYPE = "release";
    public static final int VERSION_CODE = 1355;
    public static final String VERSION_NAME = "1.3.5.5";
}
"""
    with open(out_path, "w", encoding="utf-8") as f:
        f.write(content)


def write_view_bindings(out_root: str, layout_specs: dict):
    db_dir = os.path.join(out_root, "com/tungsten/fcl/databinding")
    os.makedirs(db_dir, exist_ok=True)
    count = 0
    for lname, (root_type, fields) in sorted(layout_specs.items()):
        cls_name = to_pascal_case(lname) + "Binding"
        lines = [
            "package com.tungsten.fcl.databinding;",
            "",
            "import android.view.LayoutInflater;",
            "import android.view.View;",
            "import android.view.ViewGroup;",
            "import androidx.annotation.NonNull;",
            "import androidx.annotation.Nullable;",
            "import androidx.viewbinding.ViewBinding;",
            "import com.tungsten.fcl.R;",
            "",
            f"public final class {cls_name} implements ViewBinding {{",
            "    @NonNull",
            f"    private final {root_type} rootView;",
        ]
        for fname, _, vtype in fields:
            lines.append("    @NonNull")
            lines.append(f"    public final {vtype} {fname};")
        lines.append("")
        # Constructor
        ctor_params = [f"@NonNull {root_type} rootView"] + [f"@NonNull {vtype} {fname}" for fname, _, vtype in fields]
        lines.append(f"    private {cls_name}(" + ", ".join(ctor_params) + ") {")
        lines.append("        this.rootView = rootView;")
        for fname, _, _ in fields:
            lines.append(f"        this.{fname} = {fname};")
        lines.append("    }")
        lines.extend([
            "",
            "    @Override",
            "    @NonNull",
            f"    public {root_type} getRoot() {{",
            "        return rootView;",
            "    }",
            "",
            "    @NonNull",
            f"    public static {cls_name} inflate(@NonNull LayoutInflater inflater) {{",
            "        return inflate(inflater, null, false);",
            "    }",
            "",
            "    @NonNull",
            f"    public static {cls_name} inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, boolean attachToParent) {{",
            f"        View root = inflater.inflate(R.layout.{lname}, parent, false);",
            "        if (attachToParent && parent != null) {",
            "            parent.addView(root);",
            "        }",
            "        return bind(root);",
            "    }",
            "",
            "    @SuppressWarnings(\"unchecked\")",
            "    @NonNull",
            f"    public static {cls_name} bind(@NonNull View rootView) {{",
        ])
        for fname, id_name, vtype in fields:
            lines.append(f"        View _raw_{fname} = rootView.findViewById(R.id.{id_name});")
            if vtype.startswith("com.tungsten.fcl.databinding."):
                lines.append(f"        {vtype} {fname} = (_raw_{fname} != null) ? {vtype}.bind(_raw_{fname}) : null;")
            else:
                lines.append(f"        {vtype} {fname} = (_raw_{fname} instanceof {vtype}) ? ({vtype}) _raw_{fname} : null;")
        args = [f"({root_type}) rootView"] + [fname for fname, _, _ in fields]
        lines.append(f"        return new {cls_name}(" + ", ".join(args) + ");")
        lines.append("    }")
        lines.append("}")
        with open(os.path.join(db_dir, cls_name + ".java"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
        count += 1
    return count


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <fcl-res-dir> <output-java-root>", file=sys.stderr)
        sys.exit(1)
    res_dir, out_root = sys.argv[1], sys.argv[2]
    data = collect_resources(res_dir)
    group_order = [
        ("layout", 0x7F010000),
        ("drawable", 0x7F020000),
        ("id", 0x7F030000),
        ("string", 0x7F040000),
        ("color", 0x7F050000),
        ("attr", 0x7F060000),
        ("style", 0x7F070000),
        ("dimen", 0x7F080000),
        ("array", 0x7F090000),
        ("anim", 0x7F0A0000),
        ("mipmap", 0x7F0B0000),
        ("raw", 0x7F0C0000),
        ("xml", 0x7F0D0000),
        ("bool", 0x7F0E0000),
        ("integer", 0x7F0F0000),
    ]
    groups = {name: assign_ids(data[name], base) for name, base in group_order}
    write_r_class(os.path.join(out_root, "com/tungsten/fcl/R.java"), "com.tungsten.fcl", groups, data["styleables"])
    write_r_class(os.path.join(out_root, "com/tungsten/fcllibrary/R.java"), "com.tungsten.fcllibrary", groups, data["styleables"])
    write_rmap_class(os.path.join(out_root, "com/tungsten/fcl/RMap.java"), groups)
    write_build_config(os.path.join(out_root, "com/tungsten/fcl/BuildConfig.java"))
    vb_count = write_view_bindings(out_root, data["layout_specs"])
    print(f"Generated R.java + BuildConfig + {vb_count} ViewBinding classes "
          f"({len(groups['layout'])} layouts, {len(groups['drawable'])} drawables, "
          f"{len(groups['id'])} ids, {len(groups['string'])} strings)")


if __name__ == "__main__":
    main()
