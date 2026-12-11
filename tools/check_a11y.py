#!/usr/bin/env python3
"""Run axe-core (WCAG 2.0/2.1 A and AA rules) on every page of _site/, standalone and in embed mode.

    python3 tools/check_a11y.py http://localhost:8765/ path/to/axe.min.js [report.md]

Needs Playwright with Chromium. Exits 1 if any violation is found.
"""
import asyncio
import collections
import os
import sys

from playwright.async_api import async_playwright

BASE, AXE = sys.argv[1].rstrip("/") + "/", sys.argv[2]
REPORT = sys.argv[3] if len(sys.argv) > 3 else None
SITE = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "_site")
TAGS = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"]


def pages():
    for root, _, files in os.walk(SITE):
        for f in files:
            if f == "index.html":
                rel = os.path.relpath(root, SITE).replace(os.sep, "/")
                yield "" if rel == "." else rel + "/"


async def main():
    axe_src = open(AXE, encoding="utf-8").read()
    found = collections.defaultdict(list)
    checked = 0
    async with async_playwright() as p:
        b = await p.chromium.launch()
        for motion in ("reduce", "no-preference"):
            ctx = await b.new_context(reduced_motion=motion, viewport={"width": 1280, "height": 900})
            pg = await ctx.new_page()
            for url in sorted(pages()):
                for q in ("", "?embed=1") if motion == "reduce" else ("",):
                    await pg.goto(BASE + url + q, wait_until="networkidle")
                    await pg.evaluate("() => document.querySelectorAll('.reveal-up').forEach(e => e.classList.add('is-visible'))")
                    await pg.wait_for_timeout(150)
                    await pg.add_script_tag(content=axe_src)
                    res = await pg.evaluate("(tags) => axe.run(document, {runOnly: {type: 'tag', values: tags}})", TAGS)
                    checked += 1
                    for v in res["violations"]:
                        for n in v["nodes"]:
                            found[(v["id"], v["impact"], v["help"])].append(f"{url}{q} [{motion}] {n['target']}")
            await ctx.close()
        await b.close()
    lines = [f"# Accessibility check (axe-core, tags {', '.join(TAGS)})", "",
             f"Pages checked: {checked} (every page standalone and with ?embed=1, plus every page again with motion on).", ""]
    if not found:
        lines.append("No violations.")
    for (rule, impact, help_), where in sorted(found.items()):
        lines.append(f"- **{rule}** ({impact}): {help_}: {len(where)} node(s)")
        lines += [f"  - {w}" for w in where[:8]]
    text = "\n".join(lines) + "\n"
    print(text)
    if REPORT:
        open(REPORT, "w").write(text)
    sys.exit(1 if found else 0)


asyncio.run(main())
