#!/usr/bin/env python3
"""Build the CSC 260 site from content/ and data/ into _site/.

    python3 tools/build.py            # writes _site/
    python3 tools/build.py --serve    # then serves it on http://localhost:8000

Every date, deadline and weight comes from data/course.yml (written by tools/sync.py from the
syllabus). The build refuses to finish if a denied file or denied text reaches _site/.
"""
import datetime as dt
import hashlib
import html
import io
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile

import yaml
from bs4 import BeautifulSoup
from jinja2 import Environment, FileSystemLoader, select_autoescape

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
sys.path.insert(0, HERE)
import holdback  # noqa: E402
from denylist import denied, denied_text  # noqa: E402
from render import add_replays, code_block, convert_handout, render_notebook  # noqa: E402

CONTENT = os.path.join(REPO, "content")
OUT = os.path.join(REPO, "_site")
DATA = os.path.join(REPO, "data")

site = yaml.safe_load(open(os.path.join(DATA, "site.yml")))
course = yaml.safe_load(open(os.path.join(DATA, "course.yml")))
sample_inputs = json.load(open(os.path.join(DATA, "sample_inputs.json")))
alt_text = yaml.safe_load(open(os.path.join(DATA, "alt_text.yml"))) or {}
replay_prompts = yaml.safe_load(open(os.path.join(DATA, "replays.yml"))) or {}
walkthroughs = yaml.safe_load(open(os.path.join(DATA, "walkthroughs.yml"))) or {}

# Notebooks that sync.py published without their answer-key cells (it lists them in data/stripped.txt).
_sp = os.path.join(REPO, "data", "stripped.txt")
STRIPPED = set(open(_sp).read().split("\n")) - {""} if os.path.exists(_sp) else set()

# Kit files held off the site until their release date (data/holdback.yml; see tools/holdback.py).
# RELEASED ones are read from the private holdback repo; PENDING ones are left out and listed as
# "Available <date>".
NOW = holdback.now()
RELEASED, PENDING = holdback.split(holdback.load(), NOW)
HOLD_DIR = holdback.directory()
if RELEASED:
    if not HOLD_DIR:
        raise SystemExit(f"{len(RELEASED)} held files are released as of {NOW:%Y-%m-%d %H:%M %Z}, but the holdback "
                         "repo isn't here. Set HOLDBACK_DIR or clone it beside this repo.")
    _missing = [p for p in RELEASED if not os.path.isfile(os.path.join(HOLD_DIR, p))]
    if _missing:
        raise SystemExit("Released files missing from the holdback repo:\n  " + "\n  ".join(_missing))


def source(rel):
    """Where a content path's bytes come from: content/, or the holdback repo once released."""
    if rel in PENDING:
        raise SystemExit(f"Refusing to publish {rel}: held until {PENDING[rel]}")
    return os.path.join(HOLD_DIR, rel) if rel in RELEASED else os.path.join(CONTENT, rel)

NAV = [("Schedule", "schedule/", "schedule"), ("Assignments", "assignments/", "assignments"),
       ("Syllabus", "syllabus/", "syllabus"), ("Grading", "grading/", "grading"),
       ("Oral reviews", "oral-reviews/", "oral")]
DAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
DAYS_LONG = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]
MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]
MONTHS_LONG = ["January", "February", "March", "April", "May", "June", "July", "August", "September",
               "October", "November", "December"]


def D(s):
    return s if isinstance(s, dt.date) else dt.date.fromisoformat(str(s))


def fmt(s):
    d = D(s)
    return f"{DAYS[d.weekday()]} {MONTHS[d.month - 1]} {d.day}"


def fmt_long(s):
    d = D(s)
    return f"{DAYS_LONG[d.weekday()]}, {MONTHS_LONG[d.month - 1]} {d.day}"


def fmt_range(a, b):
    a, b = D(a), D(b)
    return f"{MONTHS[a.month - 1]} {a.day}–{b.day}" if a.month == b.month else \
        f"{MONTHS[a.month - 1]} {a.day}–{MONTHS[b.month - 1]} {b.day}"


def fmt_range_long(a, b):
    a, b = D(a), D(b)
    return f"{fmt(a)} – {fmt(b)}"


def when(e):
    """A release date as the syllabus gives it: a day when it names one, else its week."""
    return fmt(e["date"]) if e.get("exact", True) else f"Week {e['week']}"


def wrap_tables(page):
    """Every table sits in a keyboard-focusable box that scrolls sideways on narrow screens."""
    soup = BeautifulSoup(page, "html.parser")
    for i, t in enumerate(soup.find_all("table")):
        p = t.parent
        if p is not None and "table-wrap" in (p.get("class") or []):
            box = p
        else:
            box = soup.new_tag("div", attrs={"class": "table-wrap"})
            t.wrap(box)
        cap = t.find("caption")
        head = t.find("th")
        name = (cap or head).get_text(" ", strip=True) if (cap or head) else "Table"
        box["role"] = "region"
        box["tabindex"] = "0"
        box["aria-label"] = f"Table: {name[:60]}"
    return str(soup)


def slugify(s):
    s = s.lower().replace("ö", "o").replace("'", "")
    return re.sub(r"[^a-z0-9]+", "-", s).strip("-")


def size_label(n):
    return f"{n} bytes" if n < 1024 else (f"{round(n / 1024)} KB" if n < 1024 * 1024 else f"{n / 1048576:.1f} MB")


def jdump(obj):
    return json.dumps(obj, ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/")


# ---------------------------------------------------------------- output helpers

written = []


def out_path(rel):
    p = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def write(rel, data):
    mode = "wb" if isinstance(data, bytes) else "w"
    with open(out_path(rel), mode, **({} if mode == "wb" else {"encoding": "utf-8"})) as fh:
        fh.write(data)
    written.append(rel)


def publish_file(src_rel, dest_dir):
    """Copy a content file into _site/files/<dest_dir>/ and describe the download."""
    why = denied(src_rel)
    if why:
        raise SystemExit(f"Refusing to publish {src_rel}: {why}")
    src = source(src_rel)
    name = os.path.basename(src_rel)
    rel = f"files/{dest_dir}/{name}"
    data = open(src, "rb").read()
    write(rel, data)
    return dict(url=url_quote(rel), name=name, size=size_label(len(data)))


def publish_zip(members, dest_dir, zip_name, folder):
    """members: [(content_rel, path_in_zip)]."""
    buf = io.BytesIO()
    seen = set()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as z:
        for src_rel, arc in sorted(members, key=lambda m: m[1]):
            if denied(src_rel):
                raise SystemExit(f"Refusing to zip {src_rel}")
            if arc in seen:
                raise SystemExit(f"Two files named {arc} in {zip_name}")
            seen.add(arc)
            info = zipfile.ZipInfo(f"{folder}/{arc}", date_time=(2027, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(info, open(source(src_rel), "rb").read())
    rel = f"files/{dest_dir}/{zip_name}"
    write(rel, buf.getvalue())
    return dict(url=url_quote(rel), name=zip_name, size=size_label(len(buf.getvalue())))


def url_quote(rel):
    from urllib.parse import quote
    return quote(rel)


# ---------------------------------------------------------------- scan the course content

def scan():
    weeks = {n: dict(lectures=[], activities=[], pas=[], extra=[]) for n in range(1, 16)}
    for top in sorted(os.listdir(CONTENT)):
        m = re.match(r"W(\d\d) ", top)
        if not m:
            continue
        n = int(m.group(1))
        wdir = os.path.join(CONTENT, top)
        for name in sorted(os.listdir(wdir)):
            rel = f"{top}/{name}"
            full = os.path.join(wdir, name)
            if name.endswith(".ipynb"):
                kind = "activity" if re.search(r"In-Class|\bLab\b", name) else "lecture"
                (weeks[n]["activities" if kind == "activity" else "lectures"]).append(dict(type="notebook", rel=rel))
            elif os.path.isdir(full) and re.match(r"PA\d", name):
                weeks[n]["pas"].append(dict(type="pa", rel=rel, code=name[:3]))
            elif os.path.isdir(full):
                weeks[n]["activities"].append(dict(type="folder", rel=rel))
            elif name.endswith(".html"):
                weeks[n]["extra"].append(dict(type="page", rel=rel))
    return weeks


def folder_files(rel, sub):
    base = os.path.join(CONTENT, rel, sub)
    out = []
    if os.path.isdir(base):
        for root, _, files in os.walk(base):
            for f in sorted(files):
                full = os.path.join(root, f)
                out.append(os.path.relpath(full, CONTENT).replace(os.sep, "/"))
    prefix = f"{rel}/{sub}/" if sub else f"{rel}/"
    out += [p for p in RELEASED if p.startswith(prefix)]
    return sorted(out)


# ---------------------------------------------------------------- build

def main():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    os.makedirs(OUT)
    version = hashlib.sha1(open(os.path.join(REPO, "static/css/site.css"), "rb").read()
                           + open(os.path.join(REPO, "static/js/site.js"), "rb").read()).hexdigest()[:8]

    env = Environment(loader=FileSystemLoader(os.path.join(REPO, "templates")),
                      autoescape=select_autoescape(["html", "j2"]), trim_blocks=True, lstrip_blocks=True)
    env.globals.update(site=site, course=course, nav=NAV, fmt=fmt, fmt_long=fmt_long, fmt_range=fmt_range,
                       fmt_range_long=fmt_range_long, version=version)

    def render(tpl, rel, **ctx):
        depth = rel.count("/")
        ctx.setdefault("root", "../" * depth)
        html_out = env.get_template(tpl).render(**ctx)
        write(rel, wrap_tables(html_out))

    # static assets
    for name in ("site.css", "site.js"):
        sub = "css" if name.endswith("css") else "js"
        write(f"assets/{name}", open(os.path.join(REPO, "static", sub, name), "rb").read())
    write("assets/nku-logo.jpg", open(os.path.join(REPO, "static/img/nku-logo.jpg"), "rb").read())
    write("assets/favicon.svg", open(os.path.join(REPO, "static/img/favicon.svg"), "rb").read())
    write(".nojekyll", "")

    # ------------------------------------------------ weeks, depths
    weeks = [w for w in course["weeks"] if w["kind"] == "week"]
    by_n = {w["n"]: w for w in weeks}
    depth_of = {}
    for d in site["depths"]:
        for n in range(d["weeks"][0], d["weeks"][1] + 1):
            depth_of[n] = d["name"]
    for w in weeks:
        w["depth_name"] = depth_of[w["n"]]

    events = course["events"]
    pa_due = {e["what"]: e for e in events if e["kind"] == "due"}
    pa_rel = {e["what"]: e for e in events if e["kind"] == "release"}

    found = scan()
    search = []
    canvas_pages = []
    replay_report = []

    def add_page(title, url, kind, embed_hint, week=None):
        canvas_pages.append(dict(title=title, url=url, kind=kind, embed=embed_hint, week=week))

    # ------------------------------------------------ notebooks
    notebooks = {}  # rel -> info

    def build_notebook(rel, n, kind):
        nb = json.load(open(os.path.join(CONTENT, rel), encoding="utf-8"))
        slug = f"w{n:02d}-" + slugify(re.sub(r"^W\d\d\s+", "", os.path.splitext(os.path.basename(rel))[0]))

        def asset_writer(name, data):
            try:
                from PIL import Image
                im = Image.open(io.BytesIO(data))
                im.thumbnail((800, 800))
                b = io.BytesIO()
                im.save(b, "PNG", optimize=True)
                data = b.getvalue()
            except ImportError:
                pass
            r = f"notebooks/{slug}/{name}"
            write(r, data)
            return name

        title, body, heads = render_notebook(nb, asset_writer, alt_text)
        f = publish_file(rel, "notebooks")
        url = f"notebooks/{slug}/"
        info = dict(title=title, url=url, file=f, slug=slug, heads=heads, kind=kind)
        stripped = rel in STRIPPED
        render("notebook.html.j2", url + "index.html", title=title, body=body, week=by_n[n], kind=kind, file=f,
               stripped=stripped,
               section="schedule", description=f"Week {n} {kind.lower()}: {title}")
        search.append(dict(t=title, s=f"Week {n} · {kind}", u=url, k=" ".join(heads)))
        add_page(title, url, kind, "link", n)
        notebooks[rel] = info
        return info

    # ------------------------------------------------ handouts (PA and activity pages)
    link_map = {u: site["booking_url"] for u in site["booking_short_links"]}

    def build_handout(page_rel, url, eyebrow, prompts=None, inputs=None, due=None, downloads=None, back=None,
                      section="assignments", kind="Activity", week=None):
        raw = open(os.path.join(CONTENT, page_rel), encoding="utf-8").read()
        title, _eb, body = convert_handout(raw, link_map)
        body, rep = add_replays(body, inputs or {}, prompts)
        for label, how, n_typed in rep:
            replay_report.append((title, label, how, n_typed))
        soup = BeautifulSoup(body, "html.parser")
        chips = []
        for h2 in soup.find_all("h2"):
            hid = h2.get("id") or slugify(h2.get_text())
            h2["id"] = hid
            text = re.sub(r"\s+", " ", h2.get_text(" ", strip=True))
            tag = h2.find(class_="concept-tag")
            if tag:
                text = text.replace(tag.get_text(" ", strip=True), "").strip(" —-")
            chips.append(dict(id=hid, text=text))
        # keep the h2 list short: the main sections only
        if len(chips) > 9:
            chips = [c for c in chips if not re.match(r"Part \d", c["text"])] or chips[:9]
        render("handout.html.j2", url + "index.html", title=title, eyebrow=eyebrow, body=str(soup), chips=chips,
               due=due, downloads=downloads or [], back=back, section=section,
               description=f"{eyebrow}: {title}")
        heads = [c["text"] for c in chips]
        search.append(dict(t=title, s=eyebrow, u=url, k=" ".join(heads)))
        return title

    pas, activities_all, milestone = [], [], None

    for n in range(1, 16):
        fw = found[n]
        w = by_n[n]
        w["lectures"] = [build_notebook(x["rel"], n, "Lecture") for x in fw["lectures"]]
        w["acts"] = []
        for a in fw["activities"]:
            if a["type"] == "notebook":
                info = build_notebook(a["rel"], n, "In-class activity")
                w["acts"].append(dict(title=info["title"].replace("In-Class Activity: ", ""),
                                            kind="Notebook activity" + (" · team" if "Team" in info["title"] else ""),
                                            url=info["url"], file=info["file"]))
                activities_all.append(dict(title=info["title"], url=info["url"], week=n))
                continue
            folder = a["rel"]
            pages = [f for f in os.listdir(os.path.join(CONTENT, folder)) if f.endswith(".html")]
            page = f"{folder}/{pages[0]}"
            base = os.path.basename(folder)
            aslug = slugify(re.sub(r"\((in class|team)\)", "", base))
            url = f"activities/{aslug}/"
            members = [(r, r.split("/", 3)[-1].split("/", 1)[-1]) for r in folder_files(folder, "starter")]
            members += [(r, r.split("/given/", 1)[-1]) for r in folder_files(folder, "given")]
            downloads = []
            zip_info = None
            if members:
                zip_info = publish_zip(members, aslug, f"{aslug}-starter.zip", aslug)
                downloads.append(dict(url=zip_info["url"], name=zip_info["name"],
                                      label=f"Starter files (zip, {zip_info['size']})"))
                for src_rel, arc in members:
                    f = publish_file(src_rel, f"{aslug}/{os.path.dirname(arc)}".rstrip("/"))
                    downloads.append(dict(url=f["url"], name=f["name"], label=f"{arc} ({f['size']})"))
            # extra files that sit beside the page (playtest kit, report template)
            for r in sorted(folder_files(folder, "playtest kit")):
                pass
            extra = [r for r in folder_files(folder, "") if not r.endswith(".html")
                     and "/starter/" not in r and "/given/" not in r]
            if extra:
                kit = [(r, r.split(base + "/", 1)[1]) for r in extra]
                zi = publish_zip(kit, aslug, f"{aslug}-kit.zip", aslug)
                downloads.insert(0, dict(url=zi["url"], name=zi["name"], label=f"Playtest kit (zip, {zi['size']})"))
                zip_info = zip_info or zi
                for src_rel, arc in kit:
                    f = publish_file(src_rel, f"{aslug}/{os.path.dirname(arc)}".rstrip("/"))
                    downloads.append(dict(url=f["url"], name=f["name"], label=f"{arc} ({f['size']})"))
            team = "(team)" in base
            title = build_handout(page, url, f"Week {n} · In-class activity" + (" · team" if team else ""),
                                  prompts=replay_prompts.get(os.path.basename(page)), downloads=downloads,
                                  back=dict(url=f"weeks/{n:02d}/", text=f"Week {n}: {w['topic']}"),
                                  section="schedule")
            w["acts"].append(dict(title=title, kind="Activity page" + (" · team" if team else ""), url=url,
                                        zip=zip_info))
            activities_all.append(dict(title=title, url=url, week=n))
            add_page(title, url, "Activity", "embed", n)

        w["pas"] = []
        for p in fw["pas"]:
            code = p["code"]
            folder = p["rel"]
            page = next(f for f in os.listdir(os.path.join(CONTENT, folder)) if f.endswith(".html"))
            url = f"assignments/{code.lower()}/"
            members = [(r, r.split("/starter/", 1)[1]) for r in folder_files(folder, "starter")]
            waiting = [r for r in PENDING if r.startswith(f"{folder}/given/")]
            members += [(r, r.split("/given/", 1)[1]) for r in sorted(folder_files(folder, "given") + waiting)]
            pslug = code.lower()
            zi = publish_zip([m for m in members if m[0] not in PENDING], pslug, f"{code}-files.zip",
                             f"{code}-{slugify(os.path.basename(folder)[4:])}")
            later = f"; {len(waiting)} given file{'s' if len(waiting) > 1 else ''} not available yet" if waiting else ""
            downloads = [dict(url=zi["url"], name=zi["name"], label=f"All {code} files (zip, {zi['size']}{later})")]
            for src_rel, arc in members:
                where = "starter" if "/starter/" in src_rel else "given"
                if src_rel in PENDING:
                    downloads.append(dict(url=None, name=os.path.basename(arc),
                                          label=f"Given: {arc}. Available {fmt_long(PENDING[src_rel])}"))
                    continue
                f = publish_file(src_rel, f"{pslug}/{where}/{os.path.dirname(arc)}".rstrip("/"))
                downloads.append(dict(url=f["url"], name=f["name"],
                                      label=f"{'Starter' if where == 'starter' else 'Given'}: {arc} ({f['size']})"))
            due = pa_due.get(code)
            due_ctx = dict(date=due["date"], time=due["time"], no_late=due.get("no_late")) if due else None
            num = int(code[2])
            title = build_handout(f"{folder}/{page}", url, f"Programming assignment {num} of 7 · released "
                                  f"{when(pa_rel[code])}", prompts=replay_prompts.get(page),
                                  inputs=sample_inputs.get(code, {}), due=due_ctx, downloads=downloads,
                                  back=dict(url="assignments/", text="All assignments"), kind="PA")
            info = dict(code=code, title=title, url=url, zip=zi, due=due["date"], released=when(pa_rel[code]),
                        week=n, no_late=due.get("no_late"))
            pas.append(info)
            w["pas"].append(info)
            add_page(title, url, "PA", "link", n)

        for x in fw["extra"]:
            name = os.path.basename(x["rel"])
            if "Milestone" in name:
                ev = next(e for e in events if e["kind"] == "milestone")
                url = "assignments/milestone/"
                title = build_handout(x["rel"], url, f"Week {n} · Active Learning milestone",
                                      due=dict(date=ev["date"], time=ev["time"]),
                                      back=dict(url="assignments/", text="All assignments"))
                milestone = dict(title=title, url=url, due=ev["date"], week=n)
                w["acts"].append(dict(title=title, kind="Milestone", url=url))
                add_page(title, url, "Milestone", "embed", n)
            elif "What_to_Expect" in name:
                found[n]["oral_page"] = x["rel"]

        # walkthrough
        if n in walkthroughs:
            wt = walkthroughs[n]
            nb = json.load(open(os.path.join(CONTENT, wt["notebook"]), encoding="utf-8"))
            lines = []
            for i, ci in enumerate(wt["cells"]):
                if i:
                    lines.append("")
                lines += "".join(nb["cells"][ci]["source"]).split("\n")
            for s in wt["steps"]:
                if not lines[s["line"]].strip().startswith(s["expect"].strip()):
                    raise SystemExit(f"Walkthrough week {n}: line {s['line']} is now {lines[s['line']]!r}")
            info = notebooks[wt["notebook"]]
            w["walkthrough"] = dict(title=wt["title"], intro=wt["intro"], lines=lines, steps=wt["steps"],
                                    steps_json=jdump([dict(line=s["line"], note=s["note"]) for s in wt["steps"]]),
                                    source_url=info["url"], source_title=info["title"])

    # week events and badges
    def event_view(e):
        kinds = dict(release="Released", due="Due", exam="Exam", final="Final exam", milestone="Due", slo="In class")
        href = None
        title = e["what"]
        if e["what"].startswith("PA"):
            p = next(p for p in pas if p["code"] == e["what"])
            href, title = p["url"], f"{p['code']} {p['title'].split('—')[-1].split(':')[-1].strip()}"
        elif e["kind"] == "milestone" and milestone:
            href, title = milestone["url"], milestone["title"]
        elif e["kind"] in ("exam", "final"):
            href = "grading/#exams"
        return dict(e, tile_kind=kinds[e["kind"]], title=title, href=href)

    for w in weeks:
        evs = [e for e in events if e["week"] == w["n"]]
        w["events"] = [event_view(e) for e in evs]
        badge = [e["what"] + (" due" if e["kind"] == "due" else " released" if e["kind"] == "release" else "")
                 for e in evs if e["kind"] in ("due", "exam", "final", "release")]
        w["badge"] = " · ".join(badge[:2])
        w["other"] = "; ".join(x for x in w["due_text"].split("; ")
                               if not any(e["text"] == x for e in evs)) if w.get("due_text") else ""
        w["prev"] = by_n.get(w["n"] - 1)
        w["next"] = by_n.get(w["n"] + 1)
    # breaks: PA4 is due during spring break
    for row in course["weeks"]:
        if row["kind"] == "break":
            for e in events:
                if e.get("week") is None and row["start"] <= e["date"] <= row["end"]:
                    pass

    # ------------------------------------------------ home-page events (for the due-next cards)
    home_events = []
    for e in sorted(events, key=lambda e: e["date"]):
        v = event_view(e)
        if e["kind"] == "release":
            continue
        if e["kind"] == "due":
            p = next(p for p in pas if p["code"] == e["what"])
            home_events.append(dict(date=e["date"], kind="due", title=v["title"],
                                    detail=f"Due {e['time']}. Submit on Canvas." + (" Not accepted late." if e.get("no_late") else ""),
                                    href=p["url"], link_text=f"Open {p['code']}"))
            start = D(e["date"]) + dt.timedelta(days=1)
            home_events.append(dict(date=start.isoformat(), until=(D(e["date"]) + dt.timedelta(days=site["oral_review_card_days"])).isoformat(),
                                    kind="oral", title=f"{p['code']} oral review",
                                    detail="Five minutes, shortly after the due date. Booking it is your job.",
                                    href=site["booking_url"], link_text="Book a time"))
        elif e["kind"] in ("exam", "final"):
            detail = "Multiple choice in class, then a take-home program due 11:59 p.m. the same day."
            home_events.append(dict(date=e["date"], kind=e["kind"], title=e["what"] if e["kind"] == "exam" else "Final exam",
                                    detail=detail, href="grading/#exams", link_text="How exams work"))
        elif e["kind"] == "milestone":
            home_events.append(dict(date=e["date"], kind="due", title=v["title"], detail=f"Due {e['time']}.",
                                    href=v["href"], link_text="Open the milestone"))
    for u in course["university_dates"]:
        if u["label"].startswith("Classes begin"):
            home_events.append(dict(date=u["date"], kind="start", title="Classes begin",
                                    detail=f"First class: {course['meta']['meetings']}", href="weeks/01/",
                                    link_text="Week 1"))
        if u["label"].lower().startswith("spring break"):
            home_events.append(dict(date=u["date"], until=u.get("end"), kind="break", title="Spring break",
                                    detail="No classes.", href="schedule/", link_text="Schedule"))
    home_events.sort(key=lambda e: e["date"])

    course_json = jdump(dict(
        weeks=[dict(n=w["n"], start=w["start"], end=w["end"], kind=w["kind"], depth_name=depth_of.get(w["n"], ""))
               for w in course["weeks"]],
        events=home_events))

    # ------------------------------------------------ home
    depths = []
    for d in site["depths"]:
        items = [by_n[n] for n in range(d["weeks"][0], d["weeks"][1] + 1)]
        camp = None
        brk = next((r for r in course["weeks"] if r["kind"] == "break"), None)
        if brk and items[0]["start"] < brk["start"] < items[-1]["start"]:
            due_in_break = [e for e in events if brk["start"] <= e["date"] <= brk["end"] and e["kind"] == "due"]
            camp = (f"Spring break, {fmt_range(brk['start'], brk['end'])}: no classes."
                    + "".join(f" {e['what']} is due {fmt(e['date'])}." for e in due_in_break))
        depths.append(dict(d, wk=items, camp=camp))
    final = next(e for e in events if e["kind"] == "final")
    render("home.html.j2", "index.html", title=site["short"], section="home", depths=depths,
           first_events=home_events[:3], course_json=course_json,
           final_line=f"Final exam, {fmt_long(final['date'])}: multiple choice in class, take-home program due 11:59 p.m.")
    add_page("Home", "", "Home", "embed")

    # ------------------------------------------------ week pages
    for w in weeks:
        render("week.html.j2", f"weeks/{w['n']:02d}/index.html", title=f"Week {w['n']}: {w['topic']}", w=w,
               section="schedule", course_json=course_json)
        search.append(dict(t=f"Week {w['n']}: {w['topic']}", s=fmt_range_long(w["start"], w["end"]),
                           u=f"weeks/{w['n']:02d}/", k=w["zybook"] + " " + " ".join(a["title"] for a in w["acts"]), top=w["n"] <= 3))
        add_page(f"Week {w['n']}: {w['topic']}", f"weeks/{w['n']:02d}/", "Week", "embed", w["n"])

    # ------------------------------------------------ schedule
    rows = []
    for r in course["weeks"]:
        if r["kind"] == "week":
            rows.append(f'<tr><th scope="row"><a href="../weeks/{r["n"]:02d}/">Week {r["n"]}</a></th>'
                        f'<td>{fmt_range(r["start"], r["end"])}</td><td>{html.escape(r["topic"])}</td>'
                        f'<td>{html.escape(r["zybook"])}</td><td>{html.escape("; ".join(r["activities"]))}</td>'
                        f'<td>{html.escape(r["due_text"])}</td></tr>')
        else:
            rows.append(f'<tr><th scope="row">{"Break" if r["kind"] == "break" else "Finals"}</th>'
                        f'<td>{fmt_range(r["start"], r["end"])}</td><td>{html.escape(r["topic"])}</td><td></td><td></td>'
                        f'<td>{html.escape(r["due_text"])}</td></tr>')
    uni = "".join(f'<tr><td>{fmt(u["date"])}{"–" + fmt(u["end"]) if u.get("end") else ""}</td>'
                  f'<td>{html.escape(u["label"])}</td></tr>' for u in course["university_dates"])
    body = (f'<section class="section" aria-labelledby="wk-h"><h2 id="wk-h">Week by week</h2><div class="table-wrap"><table>'
            f'<caption class="sr-only">Weekly schedule</caption><thead><tr><th scope="col">Week</th><th scope="col">Dates</th>'
            f'<th scope="col">Topic</th><th scope="col">zyBook</th><th scope="col">In-class activity</th>'
            f'<th scope="col">Due and exams</th></tr></thead><tbody>{"".join(rows)}</tbody></table></div></section>'
            f'<section class="section" aria-labelledby="uni-h"><h2 id="uni-h">University dates</h2><div class="table-wrap"><table>'
            f'<thead><tr><th scope="col">Date</th><th scope="col">University date</th></tr></thead><tbody>{uni}</tbody></table></div>'
            f'<p class="eyebrow">From the syllabus, which takes them from the NKU Registrar\'s Spring 2027 calendar. '
            f'PAs are due Sundays at 11:59 p.m. ET unless another day is shown. This schedule may change; Canvas is the authoritative source for deadlines.</p></section>')
    render("page.html.j2", "schedule/index.html", title="Schedule", eyebrow=site["term"],
           lede=f"{course['meta']['meetings']}", body=body, section="schedule")
    search.append(dict(t="Schedule", s="Every week and date", u="schedule/", top=True))
    add_page("Schedule", "schedule/", "Schedule", "link")

    # ------------------------------------------------ assignments index
    cards = []
    for p in pas:
        cards.append(f'<article class="card reveal-up"><p><span class="pill{" gold" if p["no_late"] else ""}">Due {fmt(p["due"])}</span></p>'
                     f'<h3><a href="{p["code"].lower()}/">{html.escape(p["title"])}</a></h3>'
                     f'<p>Week {p["week"]} · released {p["released"]}{" · not accepted late" if p["no_late"] else ""}</p>'
                     f'<a class="go" href="../{p["zip"]["url"]}" download="{p["zip"]["name"]}">{p["code"]} files (zip, {p["zip"]["size"]})</a></article>')
    if milestone:
        cards.append(f'<article class="card reveal-up"><p><span class="pill">Due {fmt(milestone["due"])}</span></p>'
                     f'<h3><a href="milestone/">{html.escape(milestone["title"])}</a></h3><p>Week {milestone["week"]} · Active Learning</p></article>')
    acts = "".join(f'<li><a href="../{a["url"]}">{html.escape(a["title"])}</a> <span class="eyebrow">Week {a["week"]}</span></li>'
                   for a in activities_all)
    body = (f'<section class="section" aria-labelledby="pa-h"><h2 id="pa-h">Programming assignments</h2>'
            f'<p>Each PA builds the next piece of your Niflheim game and ends with a 5-minute oral review that you book. '
            f'<a href="../oral-reviews/">How oral reviews work</a>.</p><div class="cards">{"".join(cards)}</div></section>'
            f'<section class="section" aria-labelledby="ac-h"><h2 id="ac-h">In-class activities</h2><ul>{acts}</ul></section>')
    render("page.html.j2", "assignments/index.html", title="Assignments", eyebrow=site["term"],
           lede="PA1–PA7, the design milestone and every in-class activity.", body=body, section="assignments")
    search.append(dict(t="Assignments", s="PA1–PA7 and activities", u="assignments/", top=True))
    add_page("Assignments", "assignments/", "Index", "embed")

    # ------------------------------------------------ syllabus (from the .docx, via pandoc)
    docx = os.path.join(CONTENT, "CSC260_Spring27_Syllabus_Ralescu.docx")
    syl = subprocess.run(["pandoc", "-f", "docx", "-t", "html", docx], capture_output=True, text=True, check=True).stdout
    for short in site["booking_short_links"]:
        syl = syl.replace(short, site["booking_url"])
    ssoup = BeautifulSoup(syl, "html.parser")
    for tag in ssoup.find_all(["h1", "h2", "h3", "h4"]):
        tag.name = {"h1": "h2", "h2": "h3", "h3": "h4", "h4": "h5"}[tag.name]
        for s in tag.find_all("strong"):
            s.unwrap()
    for t in ssoup.find_all("table"):
        wrap = ssoup.new_tag("div", attrs={"class": "table-wrap"})
        t.wrap(wrap)
        for th in t.find_all("th"):
            th["scope"] = "col"
            for s in th.find_all("strong"):
                s.unwrap()
    first = ssoup.find(["p", "h2"])  # the course title: a paragraph, or a heading since Dec 11
    if first and "Object-Oriented Programming I" in first.get_text():
        first.decompose()  # the page title says it
    pdf = publish_file("CSC260_Spring27_Syllabus_Ralescu.pdf", "syllabus")
    sections = {}
    for h in ssoup.find_all(["h2", "h3"]):
        sections[h.get("id")] = h
    body = (f'<p class="btns no-print"><a class="btn primary" href="../{pdf["url"]}" download="{pdf["name"]}">'
            f'Download the syllabus (PDF, {pdf["size"]})</a></p><article class="handout">{ssoup}</article>')
    render("page.html.j2", "syllabus/index.html", title="Syllabus", eyebrow=f"{course['meta']['section']} · {site['term']}",
           body=body, section="syllabus")
    search.append(dict(t="Syllabus", s="Policies, materials, grading, schedule", u="syllabus/", top=True,
                       k="late work AI policy attendance accommodations academic integrity prerequisites"))
    add_page("Syllabus", "syllabus/", "Syllabus", "link")

    # ------------------------------------------------ grading
    def section_html(sid):
        h = ssoup.find(id=sid)
        if not h:
            raise SystemExit(f"Syllabus section {sid} not found")
        parts = []
        for sib in h.next_siblings:
            if getattr(sib, "name", None) in ("h2",) or (getattr(sib, "name", None) == h.name):
                break
            parts.append(str(sib))
        return "".join(parts)

    wt_rows = "".join(f'<tr><td>{html.escape(k)}</td><td>{v}%</td></tr>' for k, v in course["weights"].items())
    scale_rows = "".join(f'<tr><td>{s["grade"]}</td><td>{s["low"]:.2f}–{s["high"]:.2f}</td></tr>' for s in course["scale"])
    rubric = []
    for p in pas:
        raw = open(os.path.join(CONTENT, next(x["rel"] for x in found[p["week"]]["pas"] if x["code"] == p["code"]),
                                next(f for f in os.listdir(os.path.join(CONTENT, next(x["rel"] for x in found[p["week"]]["pas"] if x["code"] == p["code"]))) if f.endswith(".html"))), encoding="utf-8").read()
        s = BeautifulSoup(raw, "html.parser")
        h = next((h for h in s.find_all("h2") if h.get_text().strip().startswith("Grading")), None)
        tbl = h.find_next("table") if h else None
        if tbl:
            for a in tbl.find_all("a", href=True):
                if a["href"] in link_map:
                    a["href"] = link_map[a["href"]]
            rubric.append(f'<h3 id="rubric-{p["code"].lower()}">{p["code"]}: {html.escape(h.get_text(" ", strip=True))}</h3><div class="table-wrap">{tbl}</div>')
    body = (f'<section class="section" aria-labelledby="w-h"><h2 id="w-h">How your grade is made</h2>'
            f'<div class="cards"><div class="table-wrap"><table><caption class="sr-only">Grade weights</caption><thead><tr><th scope="col">Category</th><th scope="col">Weight</th></tr></thead><tbody>{wt_rows}</tbody></table></div>'
            f'<div class="table-wrap"><table><caption class="sr-only">Grading scale</caption><thead><tr><th scope="col">Grade</th><th scope="col">Course average</th></tr></thead><tbody>{scale_rows}</tbody></table></div></div>'
            f'{section_html("course-assignments")}</section>'
            f'<section class="section" aria-labelledby="g-h"><h2 id="g-h">The autograder and feedback</h2>{section_html("grading-and-feedback")}</section>'
            f'<section class="section" aria-labelledby="l-h"><h2 id="l-h">Submissions and late work</h2>{section_html("submission-of-assignments")}</section>'
            f'<section class="section" aria-labelledby="exams"><h2 id="exams">Exams</h2>{section_html("exams")}{section_html("final-exam-information")}</section>'
            f'<section class="section" aria-labelledby="r-h"><h2 id="r-h">Each PA\'s rubric</h2>'
            f'<p>Taken from each PA page. The same rubric is attached to the assignment in Canvas.</p>{"".join(rubric)}</section>')
    render("page.html.j2", "grading/index.html", title="How grading works", eyebrow=site["term"], body=body,
           section="grading", narrow=True)
    search.append(dict(t="How grading works", s="Weights, scale, late work, exams, rubrics", u="grading/", top=True,
                       k="weights late penalty autograder rubric exams final summative"))
    add_page("How grading works", "grading/", "Grading", "link")

    # ------------------------------------------------ oral reviews
    oral_rel = next(found[n].get("oral_page") for n in range(1, 16) if found[n].get("oral_page"))
    raw = open(os.path.join(CONTENT, oral_rel), encoding="utf-8").read()
    otitle, _eb, obody = convert_handout(raw, link_map)
    review_rows = "".join(
        f'<tr><td><a href="../{p["url"]}">{p["code"]}</a></td><td>{fmt(p["due"])}</td>'
        f'<td>{fmt(D(p["due"]) + dt.timedelta(days=1))} – {fmt(D(p["due"]) + dt.timedelta(days=site["oral_review_card_days"]))}</td></tr>'
        for p in pas)
    body = (f'<div class="tile gold section"><h2>Book your review</h2><p class="big"><a href="{site["booking_url"]}">Book time with {course["meta"]["instructor"]}</a></p>'
            f'<p>Every PA has a 5-minute oral review shortly after its due date. Booking it is your job; book in advance and submit early if you can.</p></div>'
            f'<section class="section" aria-labelledby="when-h"><h2 id="when-h">When</h2><div class="table-wrap"><table>'
            f'<thead><tr><th scope="col">PA</th><th scope="col">Due</th><th scope="col">The home page reminds you to book</th></tr></thead><tbody>{review_rows}</tbody></table></div></section>'
            f'<section class="section" aria-labelledby="pa7-h"><h2 id="pa7-h">{html.escape(otitle)}</h2>{obody}</section>')
    render("page.html.j2", "oral-reviews/index.html", title="Oral reviews", eyebrow=site["term"],
           lede="Full credit for each PA requires a 5-minute conversation about your code.", body=body,
           section="oral", narrow=True)
    search.append(dict(t="Oral reviews", s="What to expect, booking", u="oral-reviews/", top=True, k="booking book demo"))
    add_page("Oral reviews", "oral-reviews/", "Oral reviews", "embed")

    # ------------------------------------------------ search index, Canvas kit, 404
    write("search.json", json.dumps(search, ensure_ascii=False))
    build_canvas_kit(render, canvas_pages, weeks, pas)
    render("page.html.j2", "404.html", title="Page not found", body='<p>That page isn\'t here. Try the <a href="/csc260-spring27/">home page</a> or press Ctrl K to search.</p>',
           section="", root="/csc260-spring27/")

    # ------------------------------------------------ final deny-list check over _site/
    problems = []
    for rel in written:
        if rel.startswith("files/"):
            if denied(rel.split("/", 2)[-1]):
                problems.append((rel, denied(rel)))
        p = os.path.join(OUT, rel)
        if rel.endswith((".html", ".json", ".java", ".txt", ".sav", ".ipynb")):
            hit = denied_text(open(p, encoding="utf-8", errors="replace").read())
            if hit:
                problems.append((rel, hit))
    problems += held_problems()
    # date audit: every "Weekday, Month D" written in a published page must name the right weekday in 2027
    date_rx = re.compile(r"\b(" + "|".join(DAYS_LONG) + r"),? (" + "|".join(MONTHS_LONG) + r") (\d{1,2})\b")
    known = {e["date"] for e in events} | {u["date"] for u in course["university_dates"]}
    audit = []
    for rel in written:
        if rel.endswith(".html"):
            txt = BeautifulSoup(open(os.path.join(OUT, rel), encoding="utf-8").read(), "html.parser").get_text(" ")
            for wd, mon, day in set(date_rx.findall(txt)):
                d = dt.date(2027, MONTHS_LONG.index(mon) + 1, int(day))
                if DAYS_LONG[d.weekday()] != wd:
                    problems.append((rel, f"says {wd}, {mon} {day}, but that is a {DAYS_LONG[d.weekday()]} in 2027"))
                elif d.isoformat() not in known:
                    audit.append(f"{rel}: {wd}, {mon} {day} (weekday correct; not a syllabus event date)")
    os.makedirs(os.path.join(REPO, "reports"), exist_ok=True)
    open(os.path.join(REPO, "reports", "dates.txt"), "w").write("\n".join(sorted(set(audit))) + "\n")
    if problems:
        for p in problems:
            print("DENIED:", *p)
        raise SystemExit("Build stopped: denied content reached _site/.")

    os.makedirs(os.path.join(REPO, "reports"), exist_ok=True)
    with open(os.path.join(REPO, "reports", "replays.txt"), "w") as fh:
        for t, label, how, n in replay_report:
            fh.write(f"{t} | {label} | {how} | {n} typed\n")
    print(f"Built {len(written)} files into _site/ ({len([w for w in written if w.endswith('.html')])} pages).")
    print(f"Replays: {len(replay_report)} (details in reports/replays.txt).")
    print("Deny-list check over _site/: passed.")
    print(f"Held files as of {NOW:%Y-%m-%d %H:%M %Z}: {len(RELEASED)} released, {len(PENDING)} still held; "
          f"none of the held ones is in _site/ or in the repo"
          + (" (checked by path and SHA-256)." if HOLD_DIR else " (checked by path only: no holdback repo)."))


def held_problems():
    """Held files that appear before their release time: in _site/ (as a file or inside a zip) or
    among this repo's tracked files. Matched by path, and by the SHA-256 of the holdback repo's copy,
    so a copy under another name is caught too."""
    problems = []
    tracked = [t for t in subprocess.run(["git", "-C", REPO, "ls-files", "-z"], capture_output=True, text=True,
                                         check=True).stdout.split("\0") if t]
    for rel, day in PENDING.items():
        if f"content/{rel}" in tracked or os.path.exists(os.path.join(CONTENT, rel)):
            problems.append((f"content/{rel}", f"held until {day}"))
        m = re.search(r"/(PA\d) [^/]+/given/(.+)$", rel)
        if m and os.path.exists(os.path.join(OUT, "files", m.group(1).lower(), "given", m.group(2))):
            problems.append((f"files/{m.group(1).lower()}/given/{m.group(2)}", f"held until {day}"))
    if not HOLD_DIR:
        print("WARNING: the holdback repo isn't here, so held files were checked by path only, not by content.")
        return problems
    hashes = {}
    for rel, day in PENDING.items():
        p = os.path.join(HOLD_DIR, rel)
        if not os.path.isfile(p):
            problems.append((rel, "missing from the holdback repo"))
            continue
        hashes[holdback.sha256(open(p, "rb").read())] = (rel, day)

    def look(where, data):
        hit = hashes.get(holdback.sha256(data))
        if hit:
            problems.append((where, f"is a copy of {hit[0]}, held until {hit[1]}"))

    for rel in sorted(set(written)):
        data = open(os.path.join(OUT, rel), "rb").read()
        look(f"_site/{rel}", data)
        if rel.endswith(".zip"):
            with zipfile.ZipFile(io.BytesIO(data)) as z:
                for name in z.namelist():
                    look(f"_site/{rel} > {name}", z.read(name))
    for t in tracked:
        p = os.path.join(REPO, t)
        if os.path.isfile(p):
            look(t, open(p, "rb").read())
    return problems


def build_canvas_kit(render, pages, weeks, pas):
    base = site["base_url"]
    heights = {}
    hp = os.path.join(DATA, "embed_heights.json")
    if os.path.exists(hp):
        heights = json.load(open(hp))
    rows, csv = [], ["title,type,url,embed_url,mode,height,iframe"]
    for i, p in enumerate(pages):
        url = base + p["url"]
        eurl = url + "?embed=1"
        h = heights.get(p["url"])
        mode = "embed" if p["embed"] == "embed" and (h is None or h <= 5000) else "link"
        height = (h + 40) if h else 1400
        snippet = (f'<iframe src="{eurl}" title="{html.escape(p["title"])}" width="100%" height="{height}" '
                   f'style="border:0" loading="lazy" allowfullscreen></iframe>')
        sid = f"snip-{i}"
        rows.append(f'<tr><td>{html.escape(p["title"])}<br><span class="eyebrow">{p["kind"]}{" · Week " + str(p["week"]) if p["week"] else ""}</span></td>'
                    f'<td><a href="{url}">{url}</a></td>'
                    f'<td>{"Embed in a Page" if mode == "embed" else "External URL item, open in a new tab"}{"" if not h else f" (page is {h} px tall at Canvas width)"}</td>'
                    f'<td><label class="sr-only" for="{sid}">iframe snippet for {html.escape(p["title"])}</label>'
                    f'<textarea class="snippet" id="{sid}" readonly>{html.escape(snippet)}</textarea>'
                    f'<button type="button" class="btn" data-copy-target="{sid}">Copy</button><span class="sr-only" role="status"></span></td></tr>')
        csv.append(",".join('"' + str(x).replace('"', '""') + '"' for x in
                            [p["title"], p["kind"], url, eurl, mode, height, snippet]))
    write("canvas-kit/pages.csv", "\n".join(csv) + "\n")
    mods = []
    for w in weeks:
        items = [f'<li>Page: "Week {w["n"]} overview" with the week page embedded (<code>weeks/{w["n"]:02d}/?embed=1</code>)</li>',
                 f'<li>zyBook: {html.escape(w["zybook"])} (external tool)</li>']
        items += [f'<li>External URL: {html.escape(nb["title"])} (<code>{nb["url"]}</code>), new tab</li>' for nb in w["lectures"]]
        items += [f'<li>Activity: {html.escape(a["title"])} (<code>{a["url"]}</code>)</li>' for a in w["acts"]]
        items += [f'<li>Assignment: {p["code"]}, with the PA page as External URL (<code>{p["url"]}</code>), due {fmt(p["due"])}</li>' for p in w["pas"]]
        items += [f'<li>Quiz + take-home assignment: {html.escape(e["what"])}, {fmt(e["date"])}</li>' for e in w["events"] if e["kind"] in ("exam", "final")]
        mods.append(f'<h3>Week {w["n"]}: {html.escape(w["topic"])}</h3><ul>{"".join(items)}</ul>')
    body = (f'<p>Canvas strips scripts from its pages, so every interactive part lives on this site and Canvas shows it in an '
            f'<code>&lt;iframe&gt;</code>. Each snippet uses only attributes on Canvas\'s HTML allowlist '
            f'(<code>src</code>, <code>title</code>, <code>width</code>, <code>height</code>, <code>style</code>, <code>loading</code>, <code>allowfullscreen</code>). '
            f'The <code>?embed=1</code> address hides this site\'s header and footer, and its links open in a new tab.</p>'
            f'<p>Canvas cannot resize a frame from another site to fit its page, so each snippet has a fixed height measured at Canvas\'s content width. '
            f'Long pages (PAs, notebooks, syllabus, grading) work better as External URL module items that open in a new tab.</p>'
            f'<p><a class="btn" href="pages.csv" download="pages.csv">Download this table (CSV)</a></p>'
            f'<div class="table-wrap"><table><thead><tr><th scope="col">Page</th><th scope="col">Address</th><th scope="col">How to add it</th><th scope="col">iframe snippet</th></tr></thead>'
            f'<tbody>{"".join(rows)}</tbody></table></div>'
            f'<h2>Suggested modules, week by week</h2>{"".join(mods)}')
    render("page.html.j2", "canvas-kit/index.html", title="Canvas kit", eyebrow="For the instructor", body=body,
           section="", noindex=True)


if __name__ == "__main__":
    main()
    if "--serve" in sys.argv:
        os.chdir(OUT)
        subprocess.run([sys.executable, "-m", "http.server", "8000"])
