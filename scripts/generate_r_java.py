#!/usr/bin/env python3
"""
Generates com.tungsten.fcl.R, com.tungsten.fcllibrary.R, and com.tungsten.fcl.RMap
directly from upstream FCL Android resources (build/fcl-res/) for zero-DEX JVM compilation.
"""
import os
import re
import sys
import xml.etree.ElementTree as ET

NS_ANDROID = "{http://schemas.android.com/apk/res/android}"
IDENT_RE = re.compile(r"[^A-Za-z0-9_]")


def sanitize(name: str) -> str:
    s = IDENT_RE.sub("_", name.strip())
    if not s or s[0].isdigit():
        s = "_" + s
    return s


def collect_resources(res_dir: str):
    layouts = set()
    drawables = set()
    ids = set()
    strings = {"app_version", "curse_api_key"}
    colors = set()
    attrs = set()
    styles = set()
    styleables = {}

    layout_dir = os.path.join(res_dir, "layout")
    if os.path.isdir(layout_dir):
        for fn in sorted(os.listdir(layout_dir)):
            if not fn.endswith(".xml"):
                continue
            layouts.add(sanitize(fn[:-4]))
            try:
                tree = ET.parse(os.path.join(layout_dir, fn))
                for el in tree.getroot().iter():
                    raw_id = el.attrib.get(NS_ANDROID + "id", "")
                    if raw_id.startswith("@+id/"):
                        ids.add(sanitize(raw_id[5:]))
                    elif raw_id.startswith("@id/"):
                        ids.add(sanitize(raw_id[4:]))
            except Exception:
                pass

    drawable_dir = os.path.join(res_dir, "drawable")
    if os.path.isdir(drawable_dir):
        for fn in sorted(os.listdir(drawable_dir)):
            stem, _ = os.path.splitext(fn)
            if stem:
                drawables.add(sanitize(stem))

    for val_sub in ("values", "values-zh", "values-zh-rCN"):
        vdir = os.path.join(res_dir, val_sub)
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

    return (
        sorted(layouts),
        sorted(drawables),
        sorted(ids),
        sorted(strings),
        sorted(colors),
        sorted(attrs),
        sorted(styles),
        styleables,
    )


def assign_ids(items, base):
    return [(name, base + idx) for idx, name in enumerate(items)]


def write_r_class(out_path: str, pkg: str, layouts, drawables, ids, strings, colors, attrs, styles, styleables):
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    lines = [
        f"package {pkg};",
        "",
        "/** Auto-generated from upstream FCL resources for zero-DEX JVM execution. */",
        "public final class R {",
    ]

    def emit_group(cls_name, pairs):
        lines.append(f"    public static final class {cls_name} {{")
        for k, v in pairs:
            lines.append(f"        public static final int {k} = 0x{v:08x};")
        lines.append("    }")

    emit_group("layout", layouts)
    emit_group("drawable", drawables)
    emit_group("id", ids)
    emit_group("string", strings)
    emit_group("color", colors)
    emit_group("attr", attrs)
    emit_group("style", styles)

    attr_map = dict(attrs)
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


def write_rmap_class(out_path: str, layouts, drawables, ids, strings, colors):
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
        "",
        "    private static void initIds() {",
    ]
    for k, v in ids:
        lines.append(f'        ID_MAP.put(0x{v:08x}, "{k}");')
    lines.append("    }")
    lines.append("    private static void initLayouts() {")
    for k, v in layouts:
        lines.append(f'        LAYOUT_MAP.put(0x{v:08x}, "{k}");')
    lines.append("    }")
    lines.append("    private static void initStrings() {")
    for k, v in strings:
        lines.append(f'        STRING_MAP.put(0x{v:08x}, "{k}");')
    lines.append("    }")
    lines.append("    private static void initDrawables() {")
    for k, v in drawables:
        lines.append(f'        DRAWABLE_MAP.put(0x{v:08x}, "{k}");')
    lines.append("    }")
    lines.append("    private static void initColors() {")
    for k, v in colors:
        lines.append(f'        COLOR_MAP.put(0x{v:08x}, "{k}");')
    lines.append("    }")
    lines.extend([
        "    static {",
        "        initIds();",
        "        initLayouts();",
        "        initStrings();",
        "        initDrawables();",
        "        initColors();",
        "    }",
        "    public static String idToName(int id) { return ID_MAP.get(id); }",
        "    public static String layoutToName(int id) { return LAYOUT_MAP.get(id); }",
        "    public static String stringToName(int id) { return STRING_MAP.get(id); }",
        "    public static String drawableToName(int id) { return DRAWABLE_MAP.get(id); }",
        "    public static String colorToName(int id) { return COLOR_MAP.get(id); }",
        "}",
    ])
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <fcl-res-dir> <output-java-root>", file=sys.stderr)
        sys.exit(1)
    res_dir, out_root = sys.argv[1], sys.argv[2]
    layouts, drawables, ids, strings, colors, attrs, styles, styleables = collect_resources(res_dir)
    l_pairs = assign_ids(layouts, 0x7F010000)
    d_pairs = assign_ids(drawables, 0x7F020000)
    i_pairs = assign_ids(ids, 0x7F030000)
    s_pairs = assign_ids(strings, 0x7F040000)
    c_pairs = assign_ids(colors, 0x7F050000)
    a_pairs = assign_ids(attrs, 0x7F060000)
    st_pairs = assign_ids(styles, 0x7F070000)

    write_r_class(os.path.join(out_root, "com/tungsten/fcl/R.java"), "com.tungsten.fcl",
                  l_pairs, d_pairs, i_pairs, s_pairs, c_pairs, a_pairs, st_pairs, styleables)
    write_r_class(os.path.join(out_root, "com/tungsten/fcllibrary/R.java"), "com.tungsten.fcllibrary",
                  l_pairs, d_pairs, i_pairs, s_pairs, c_pairs, a_pairs, st_pairs, styleables)
    write_rmap_class(os.path.join(out_root, "com/tungsten/fcl/RMap.java"),
                     l_pairs, d_pairs, i_pairs, s_pairs, c_pairs)
    print(f"Generated R.java: {len(l_pairs)} layouts, {len(d_pairs)} drawables, {len(i_pairs)} ids, {len(s_pairs)} strings, {len(c_pairs)} colors, {len(a_pairs)} attrs")


if __name__ == "__main__":
    main()
