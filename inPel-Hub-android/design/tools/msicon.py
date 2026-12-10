#!/usr/bin/env python3
"""Fetch Material Symbols Rounded icons as Android vector drawables.

usage: msicon.py <symbol>[:<file-name>] ...   e.g. msicon.py share flag:ic_report logout
Writes app/src/main/res/drawable/ic_<symbol>.xml (or the given file name), 24dp, fill #111111.
Tint them at the call site with InpelIcon(..., tint = ...), like every other icon.
"""
import os
import re
import sys
import urllib.request

URL = "https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsrounded/{}/default/24px.svg"
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "app", "src", "main", "res", "drawable")

TEMPLATE = """<?xml version="1.0" encoding="utf-8"?>
<vector
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
  <group android:translateY="960">
{paths}
  </group>
</vector>
"""

for arg in sys.argv[1:]:
    symbol, _, name = arg.partition(":")
    name = name or "ic_" + symbol
    svg = urllib.request.urlopen(URL.format(symbol)).read().decode()
    paths = re.findall(r'<path[^>]* d="([^"]+)"', svg)
    if not paths:
        sys.exit(f"{symbol}: no path in {URL.format(symbol)}")
    body = "\n".join(
        f'    <path\n        android:pathData="{d}"\n        android:fillColor="#111111" />' for d in paths
    )
    with open(os.path.join(OUT, name + ".xml"), "w") as f:
        f.write(TEMPLATE.format(paths=body))
    print(name)
