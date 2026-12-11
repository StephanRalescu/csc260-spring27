#!/usr/bin/env python3
"""Measure each page's height in embed mode at Canvas's content width; write data/embed_heights.json.

    python3 tools/measure_embeds.py http://localhost:8765/ [width]

Canvas can't resize a cross-origin iframe, so the Canvas kit uses these heights for its snippets.
Run it after content changes, then rebuild. Needs Playwright with Chromium.
"""
import asyncio
import json
import os
import sys

from playwright.async_api import async_playwright

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = sys.argv[1].rstrip("/") + "/"
WIDTH = int(sys.argv[2]) if len(sys.argv) > 2 else 760


async def main():
    pages = []
    for root, _, files in os.walk(os.path.join(REPO, "_site")):
        if "index.html" in files:
            rel = os.path.relpath(root, os.path.join(REPO, "_site")).replace(os.sep, "/")
            pages.append("" if rel == "." else rel + "/")
    out = {}
    async with async_playwright() as p:
        b = await p.chromium.launch()
        ctx = await b.new_context(viewport={"width": WIDTH, "height": 100}, reduced_motion="reduce")
        pg = await ctx.new_page()
        for u in sorted(pages):
            await pg.goto(BASE + u + "?embed=1", wait_until="networkidle")
            out[u] = await pg.evaluate("document.documentElement.scrollHeight")
        await b.close()
    json.dump(out, open(os.path.join(REPO, "data", "embed_heights.json"), "w"), indent=1, sort_keys=True)
    print(json.dumps(out, indent=1, sort_keys=True))


asyncio.run(main())
