#!/usr/bin/env python3
"""Fetch favicons for each site and save as res/drawable/logo_<key>.png.

Tries Google's favicon service first, then the site's own /favicon.ico.
Logos that can't be fetched are simply skipped; the app falls back to a
letter in a colored box (see Sites.fallbackColor).
Run from the project root:  python3 fetch_logos.py
"""
import io
import os
import urllib.request

from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.path.join(ROOT, "res", "drawable")

# (logo key, domain for favicon lookup, direct favicon URL fallback)
LOGOS = [
    ("muse", "muse.ai", "https://muse.ai/favicon.ico"),
    ("tiktok", "tiktok.com", "https://www.tiktok.com/favicon.ico"),
    ("facebook", "facebook.com", "https://www.facebook.com/favicon.ico"),
    ("instagram", "instagram.com", "https://www.instagram.com/favicon.ico"),
    ("x", "x.com", "https://x.com/favicon.ico"),
    ("youtube", "youtube.com", "https://www.youtube.com/favicon.ico"),
    ("threads", "threads.net", "https://www.threads.net/favicon.ico"),
    ("dola", "dola.ai", "https://dola.ai/favicon.ico"),
    ("canva", "canva.com", "https://www.canva.com/favicon.ico"),
    ("linkedin", "linkedin.com", "https://www.linkedin.com/favicon.ico"),
    ("pinterest", "pinterest.com", "https://www.pinterest.com/favicon.ico"),
    ("reddit", "reddit.com", "https://www.reddit.com/favicon.ico"),
    ("telegram", "web.telegram.org", "https://web.telegram.org/favicon.ico"),
    ("whatsapp", "web.whatsapp.com", "https://web.whatsapp.com/favicon.ico"),
    ("discord", "discord.com", "https://discord.com/favicon.ico"),
    ("capcut", "capcut.com", "https://www.capcut.com/favicon.ico"),
    ("lynk", "lynk.id", "https://lynk.id/favicon.ico"),
    ("zoyalink", "zoyalink.com", "https://zoyalink.com/favicon.ico"),
]

HEADERS = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36"}


def fetch(url):
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=20) as r:
        return r.read()


def save_png(data, path):
    img = Image.open(io.BytesIO(data))
    if img.mode not in ("RGB", "RGBA"):
        img = img.convert("RGBA")
    # favicon service sometimes returns tiny images; upscale not needed,
    # but keep at least the original. Save as PNG.
    img.save(path, "PNG")
    return img.size


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    ok, failed = [], []
    for key, domain, direct in LOGOS:
        out = os.path.join(OUT_DIR, "logo_%s.png" % key)
        done = False
        for url in (
            "https://www.google.com/s2/favicons?domain=%s&sz=128" % domain,
            direct,
        ):
            try:
                data = fetch(url)
                if len(data) < 200:
                    continue
                size = save_png(data, out)
                print("OK  %-10s %-55s %s" % (key, url, size))
                done = True
                break
            except Exception as e:
                print("..  %-10s %-55s gagal: %s" % (key, url, e))
        if done:
            ok.append(key)
        else:
            failed.append(key)
    print("\nBerhasil: %d  Gagal (pakai fallback huruf): %s" % (len(ok), failed or "-"))


if __name__ == "__main__":
    main()
