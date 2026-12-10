#!/usr/bin/env python3
"""Dump frames of inPel-Hub-conta.figcraft as text specs, interaction lines and vector icons.

usage: figdump.py <document.json> <outdir> [frame-name-prefix ...]
Writes <outdir>/screens/<slug>.txt, <outdir>/interactions-new.txt and <outdir>/icons/ic_*.xml.
Icons identical to an existing design/icons file reuse its name.
"""
import json, re, sys, os, glob, unicodedata

doc = json.load(open(sys.argv[1]))
out = sys.argv[2]
prefixes = sys.argv[3:]
N = doc["nodes"]
VARS = {v["id"]: v["name"] for v in doc["variables"]["variables"]}
icon_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "icons")
os.makedirs(out + "/screens", exist_ok=True)
os.makedirs(out + "/icons", exist_ok=True)


IMAGES = {
    "39c030d4367cb9cba259c41d20a681d1b9ce0f0905fdc84171835125c09ffdc5": "image:R.drawable.org_logo",
    "b1d52f4dce63807972787c65a56fbb47edd5d9ec7e6321e765ce78e732fe82cb": "image:R.drawable.org_foto_1",
    "99050182501f5728b67363fab70f40868f91d8e3a10400371bfbf28841db002e": "image:R.drawable.org_foto_2",
    "d30fccefe177305fb151fd1208cc2fd9487d2252b5078f8bc783df0a523c214b": "image:R.drawable.org_foto_3",
    "3af2bad07a7e091cc941b01347d158bea779547ab74fe73c3bdff3d965c14024": "image:R.drawable.org_foto_4",
    "f5476936052b35268e149c51daa0fd3c208d7433140189749023ce9fd3963cfc": "image:R.drawable.logo_completo",
    "fa2035b482163459e3eb22daa3a6ebfa0cfc48f7af0965ddea57325b5103280e": "image:R.drawable.logo_marca",
}


def hexc(c):
    return "#%02X%02X%02X" % tuple(round(c[k] * 255) for k in "rgb")


def slug(s):
    s = unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode()
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def f(x):
    return ("%.3f" % x).rstrip("0").rstrip(".")


def node(i):
    return N[str(i)]


def vector_path(v):
    net = v["network"]
    V, S = net["vertices"], net["segments"]
    segs = {}
    d = []
    for region in net["regions"]:
        for loop in region["loops"]:
            pts = []
            for k, si in enumerate(loop):
                pass
            # loops list segment indexes in order
            first = True
            for si in loop:
                s = S[si]
                a, b = V[s["a"]], V[s["b"]]
                # orient: segment may be traversed reversed; detect via continuity
                pts.append((s, a, b))
            cur = None
            for idx, (s, a, b) in enumerate(pts):
                nxt = pts[(idx + 1) % len(pts)]
                shared = {s["a"], s["b"]} & {nxt[0]["a"], nxt[0]["b"]}
                if idx == 0:
                    # start at the endpoint not shared with the next segment
                    start_is_a = s["b"] in shared
                else:
                    start_is_a = s["a"] == cur
                if start_is_a:
                    p0, p1, c0, c1, end = a, b, s["ta"], s["tb"], s["b"]
                else:
                    p0, p1, c0, c1, end = b, a, s["tb"], s["ta"], s["a"]
                if idx == 0:
                    d.append("M%s,%s" % (f(p0["x"]), f(p0["y"])))
                if c0 == [0.0, 0.0] and c1 == [0.0, 0.0]:
                    d.append("L%s,%s" % (f(p1["x"]), f(p1["y"])))
                else:
                    d.append("C%s,%s %s,%s %s,%s" % (
                        f(p0["x"] + c0[0]), f(p0["y"] + c0[1]),
                        f(p1["x"] + c1[0]), f(p1["y"] + c1[1]),
                        f(p1["x"]), f(p1["y"])))
                cur = end
            d.append("Z")
    t = v.get("transform", [1, 0, 0, 1, 0, 0])
    # apply translation only (icons are untransformed apart from offset)
    return " ".join(d), t[4], t[5]


def shift(path, dx, dy):
    def rep(m):
        return "%s,%s" % (f(float(m.group(1)) + dx), f(float(m.group(2)) + dy))
    return re.sub(r"(-?[\d.]+),(-?[\d.]+)", rep, path)


def icon_xml(frame):
    w, h = frame["width"], frame["height"]
    paths = []
    for c in frame.get("children", []):
        v = node(c)
        if v["type"] != "vector":
            continue
        p, dx, dy = vector_path(v)
        col = hexc(v["fills"][0]["color"]) if v.get("fills") else "#000000"
        paths.append((shift(p, dx, dy), col))
    body = "".join(
        '    <path\n        android:pathData="%s"\n        android:fillColor="%s" />\n' % (p, c)
        for p, c in paths)
    xml = (
        '<?xml version="1.0" encoding="utf-8"?>\n<vector\n'
        '    xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="%sdp"\n    android:height="%sdp"\n'
        '    android:viewportWidth="%s"\n    android:viewportHeight="%s">\n  <group>\n'
        '    <clip-path android:pathData="M0,0 L%s,0 L%s,%s L0,%s Z" />\n%s  </group>\n</vector>\n'
    ) % (f(w), f(h), f(w), f(h), f(w), f(w), f(h), f(h), body)
    return xml, paths


def norm(p):
    return [round(float(x), 1) for x in re.findall(r"-?\d+\.?\d*", p)]


existing = {}
for fn in glob.glob(icon_dir + "/ic_*.xml"):
    paths = re.findall(r'<path\s+android:pathData="([^"]+)"', open(fn).read())
    existing[tuple(tuple(norm(p)) for p in paths)] = os.path.basename(fn)

icon_names = {}
counter = [0]


def icon_name(frame):
    xml, paths = icon_xml(frame)
    key = tuple(tuple(norm(p)) for p, _ in paths)
    if key in existing:
        return existing[key], None
    if key in icon_names:
        return icon_names[key], None
    base = re.sub(r"[^a-z0-9]+", "_", (frame["name"].split("/", 1) + ["icon"])[1].lower()).strip("_") or "icon"
    name, k = "ic_%s.xml" % base, 1
    taken = set(existing.values()) | set(icon_names.values())
    while name in taken:
        k += 1
        name = "ic_%s_%d.xml" % (base, k)
    icon_names[key] = name
    return name, xml


def describe(i, depth, lines, icons):
    n = node(i)
    pad = "  " * depth
    t = n["type"]
    if t == "frame" and (n.get("name") == "icon" or n.get("name", "").startswith("icon/")) and any(node(c)["type"] == "vector" for c in n.get("children", [])):
        name, xml = icon_name(n)
        if xml:
            icons[name] = xml
        tint = ""
        v = next(node(c) for c in n["children"] if node(c)["type"] == "vector")
        if v.get("fills"):
            tint = "  tint=" + hexc(v["fills"][0]["color"])
        lines.append("%s#%s ICON %s  %sx%s%s" % (pad, n["id"], name, f(n["width"]), f(n["height"]), tint))
        return
    head = "%s#%s %s %r  %sx%s" % (pad, n["id"], t.upper(), n.get("name"), f(n.get("width", 0)), f(n.get("height", 0)))
    tr = n.get("transform")
    if tr and n.get("parent") == 1 or (tr and depth == 0):
        head += "  at(%s,%s)" % (f(tr[4]), f(tr[5]))
    cl = n.get("child_layout")
    if cl:
        head += "  size[%s/%s]" % (cl["sizing_h"], cl["sizing_v"])
        if cl.get("absolute"):
            head += " ABS at(%s,%s)" % (f(tr[4]), f(tr[5]))
    L = n.get("layout")
    if L and L["mode"] != "none":
        p = L["padding"]
        head += "  layout=%s gap=%s pad[t%s r%s b%s l%s] main=%s cross=%s" % (
            L["mode"], f(L["gap"]), f(p[0]), f(p[1]), f(p[2]), f(p[3]), L["main_align"], L["cross_align"])
        if L.get("wrap"):
            head += " wrap"
    if t == "text":
        s = n["style"]
        head += "  font=%s %s %s/%s" % (s["font_family"], s["font_style"], f(s["font_size"]), f(s["line_height"]["value"]))
        if s["letter_spacing"]["value"]:
            head += " ls=%s%s" % (f(s["letter_spacing"]["value"]), s["letter_spacing"]["unit"])
    fl = n.get("fills")
    if fl and fl[0].get("visible", True):
        c = fl[0]["color"] if fl[0]["type"] == "solid" else None
        key = "color" if t == "text" else "fill"
        if c:
            head += "  %s=%s" % (key, hexc(c))
            if fl[0].get("opacity", 1) != 1:
                head += "@%s" % f(fl[0]["opacity"])
        else:
            head += "  %s=%s" % (key, IMAGES.get(fl[0].get("image"), fl[0]["type"]) if fl[0]["type"] == "image" else fl[0]["type"])
    b = n.get("bound", {})
    if b:
        head += " {" + ",".join(VARS.get(x, x) for x in b.values() if isinstance(x, str)) + "}"
    for extra in (fl or [])[1:]:
        if extra["type"] == "image":
            head += "  fill-over=" + IMAGES.get(extra.get("image"), "image")
    sk = n.get("strokes")
    if sk:
        s0 = sk[0]
        head += "  stroke=%s w%s" % (hexc(s0["color"]), f(n.get("stroke", {}).get("weight", 1)))
    cr = n.get("corners")
    if cr:
        head += "  radius=%s" % (cr if not isinstance(cr, (dict, list)) else json.dumps(cr))
    if n.get("effects"):
        head += "  effects=" + json.dumps(n["effects"])[:200]
    if n.get("opacity", 1) != 1:
        head += "  opacity=%s" % f(n["opacity"])
    if n.get("clip"):
        head += "  clip"
    if n.get("visible") is False:
        head += "  HIDDEN"
    if t == "text":
        s = n["style"]
        head += "  align=%s" % n.get("align_h", "left") if n.get("align_h") not in (None, "left") else ""
        head += "  text=%s" % json.dumps(n["characters"], ensure_ascii=False)
    for it in n.get("interactions", []) or []:
        for a in it["actions"]:
            dest = ""
            if "dest" in a:
                dest = ' %s "%s"' % (a["dest"], node(a["dest"])["name"])
            head += "  ON %s -> %s%s [%s]" % (it["trigger"]["type"], a["type"], dest, it["transition"]["type"])
    lines.append(head)
    for c in n.get("children", []) or []:
        describe(c, depth + 1, lines, icons)


inter = []


def collect(i, frame, acc):
    n = node(i)
    for it in n.get("interactions", []) or []:
        for a in it["actions"]:
            dest = ("navigate %s" % node(a["dest"])["name"]) if "dest" in a else a["type"]
            acc.append("%s | %s -> %s [%s]" % (frame, n["name"], dest, it["transition"]["type"]))
    for c in n.get("children", []) or []:
        collect(c, frame, acc)


icons = {}
for c in doc["nodes"]["1"]["children"]:
    n = node(c)
    if n["type"] != "frame":
        continue
    if prefixes and not any(n["name"].startswith(p) for p in prefixes):
        continue
    lines = []
    describe(c, 0, lines, icons)
    open("%s/screens/%s.txt" % (out, slug(n["name"])), "w").write("\n".join(lines) + "\n")
    collect(c, n["name"], inter)
open(out + "/interactions-new.txt", "w").write("\n".join(inter) + "\n")
for name, xml in icons.items():
    open(out + "/icons/" + name, "w").write(xml)
print("frames:", len(glob.glob(out + "/screens/*.txt")), "new icons:", len(icons), "interactions:", len(inter))
