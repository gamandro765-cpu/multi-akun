#!/usr/bin/env python3
"""Generate 50 per-slot WebView activities + final AndroidManifest.xml.

Each slot runs in its own process (:acct01..:acct50) so every account gets
its own WebView data directory (separate cookies/logins).
Run from the project root:  python3 gen_slots.py
"""
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_DIR = os.path.join(ROOT, "src", "com", "rf7", "simplemulti")
SLOTS = 50

ACTIVITY_TMPL = """        <activity
            android:name=".Slot{nn}Activity"
            android:exported="false"
            android:process=":acct{nn}"
            android:configChanges="orientation|screenSize|keyboardHidden" />
"""

JAVA_TMPL = """package com.rf7.simplemulti;

/** Slot akun ke-{n} (proses :acct{nn}, cookie WebView terpisah). */
public class Slot{nn}Activity extends AccountActivity {{
    @Override
    protected int slotIndex() {{
        return {idx};
    }}
}}
"""


def main():
    os.makedirs(SRC_DIR, exist_ok=True)
    activities = []
    for i in range(SLOTS):
        nn = "%02d" % (i + 1)
        activities.append(ACTIVITY_TMPL.format(nn=nn))
        with open(os.path.join(SRC_DIR, "Slot%sActivity.java" % nn), "w") as f:
            f.write(JAVA_TMPL.format(n=i + 1, nn=nn, idx=i))

    with open(os.path.join(ROOT, "AndroidManifest.template.xml")) as f:
        template = f.read()
    manifest = template.replace("        <!-- SLOT_ACTIVITIES -->",
                                 "".join(activities).rstrip("\n"))
    with open(os.path.join(ROOT, "AndroidManifest.xml"), "w") as f:
        f.write(manifest)
    print("Generated %d slot activities + AndroidManifest.xml" % SLOTS)


if __name__ == "__main__":
    main()
