#!/usr/bin/env python3
"""Check every link and image in _site/: internal targets must exist, #anchors must exist on their page.
External links are listed, not fetched (run with --external to fetch them too).
"""
import os
import sys
import urllib.parse
import urllib.request

from bs4 import BeautifulSoup

SITE = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "_site")
ids_cache = {}


def ids(path):
    if path not in ids_cache:
        soup = BeautifulSoup(open(path, encoding="utf-8").read(), "html.parser")
        ids_cache[path] = {t["id"] for t in soup.find_all(id=True)}
    return ids_cache[path]


def main():
    broken, external, n = [], set(), 0
    for root, _, files in os.walk(SITE):
        for f in files:
            if not f.endswith(".html"):
                continue
            page = os.path.join(root, f)
            soup = BeautifulSoup(open(page, encoding="utf-8").read(), "html.parser")
            for tag, attr in (("a", "href"), ("img", "src"), ("link", "href"), ("script", "src")):
                for el in soup.find_all(tag):
                    url = el.get(attr)
                    if not url or url.startswith(("mailto:", "javascript:")):
                        continue
                    n += 1
                    if url.startswith(("http://", "https://")):
                        external.add(url)
                        continue
                    if f == "404.html":
                        continue  # uses absolute site paths on purpose
                    path, _, frag = url.partition("#")
                    path = path.split("?")[0]
                    target = os.path.normpath(os.path.join(root, urllib.parse.unquote(path))) if path else page
                    if os.path.isdir(target):
                        target = os.path.join(target, "index.html")
                    rel = os.path.relpath(page, SITE)
                    if not os.path.exists(target):
                        broken.append(f"{rel}: {url} (missing)")
                    elif frag and target.endswith(".html") and frag not in ids(target):
                        broken.append(f"{rel}: {url} (no #{frag})")
    print(f"Checked {n} links and images in _site/: {len(broken)} broken.")
    for b in broken:
        print("  BROKEN", b)
    print(f"External links ({len(external)}):")
    for u in sorted(external):
        status = ""
        if "--external" in sys.argv:
            try:
                req = urllib.request.Request(u, method="GET", headers={"User-Agent": "csc260-link-check"})
                status = str(urllib.request.urlopen(req, timeout=20).status)
            except Exception as e:  # noqa: BLE001
                status = f"FAILED: {e}"
        print(f"  {u} {status}")
    sys.exit(1 if broken else 0)


if __name__ == "__main__":
    main()
