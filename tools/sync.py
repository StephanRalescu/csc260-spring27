#!/usr/bin/env python3
"""Copy the public part of the CSC 260 course folder into this repo.

Run it on the Mac after changing a course file:

    python3 tools/sync.py                      # reads ~/Liminal/Teaching/Courses/CSC260/Spring27
    python3 tools/sync.py /path/to/Spring27    # or another copy of the folder

It never writes to the course folder. It
  1. copies every file that the deny-list allows and the site uses into content/, except the
     files in data/holdback.yml, which go to the private holdback repo's clone instead,
  2. removes answer-key cells from notebooks (the W10 design notebook has four),
  3. writes data/course.yml (every date, deadline and weight) from the syllabus .docx,
  4. writes data/sample_inputs.json: the typed input of each PA's *sample* runs, read from
     grading/assignments.py. Hidden runs are never read into the repo.
  5. prints what it excluded and writes the same list to reports/excluded.txt, which git ignores
     (file names alone can give away exam content, so the list never goes public).

Standard library only, so it runs with the Mac's own python3.
"""
import ast
import datetime as dt
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
sys.path.insert(0, HERE)
import holdback  # noqa: E402
from denylist import denied, denied_text  # noqa: E402

DEFAULT_SRC = os.path.expanduser("~/Liminal/Teaching/Courses/CSC260/Spring27")
YEAR = 2027

# What the site uses. Anything else that passes the deny-list is still left out (and listed).
PUBLISH_EXT = {".ipynb", ".html", ".java", ".txt", ".sav", ".jpg", ".png", ".pdf", ".docx"}
SKIP_PUBLIC = [
    (r"^0\d_.*\.md$", "planning document (instructor)"),
    (r"^brand/", "brand source (the site keeps its own copy of the logo)"),
    (r"^W01 [^/]+/W01 (Setup|INF 120 Skills) Check\.ipynb$", "Week 1 checks (kept off the site)"),
]

W = "{http://schemas.openxmlformats.org/wordprocessingml/2006/main}"


# ---------------------------------------------------------------- copying

def strip_answer_cells(nb_text):
    """Remove markdown cells that hold a collapsible answer key."""
    nb = json.loads(nb_text)
    keep, removed = [], 0
    for c in nb.get("cells", []):
        src = "".join(c.get("source", []))
        if c.get("cell_type") == "markdown" and re.search(r"<summary>.*answer key", src, re.I | re.S):
            removed += 1
            continue
        if c.get("cell_type") == "code":
            c["outputs"] = []
            c["execution_count"] = None
        keep.append(c)
    nb["cells"] = keep
    return json.dumps(nb, ensure_ascii=False, indent=1) + "\n", removed


def copy_public(src, dst, held, hold_dir):
    """held: {path: release date}. Those files go to hold_dir (the private holdback repo), not dst."""
    published, excluded, notes = [], [], []
    if os.path.isdir(dst):
        shutil.rmtree(dst)
    for root, dirs, files in os.walk(src):
        dirs.sort()
        for f in sorted(files):
            full = os.path.join(root, f)
            rel = os.path.relpath(full, src).replace(os.sep, "/")
            why = denied(rel)
            if not why:
                for rx, reason in SKIP_PUBLIC:
                    if re.search(rx, rel):
                        why = reason
            if not why and os.path.splitext(f)[1].lower() not in PUBLISH_EXT:
                why = "not used by the site"
            if why:
                excluded.append((rel, why))
                continue
            if rel in held:
                out = os.path.join(hold_dir, rel)
                os.makedirs(os.path.dirname(out), exist_ok=True)
                shutil.copy2(full, out)
                excluded.append((rel, f"held until {held[rel].isoformat()}"))
                continue
            out = os.path.join(dst, rel)
            os.makedirs(os.path.dirname(out), exist_ok=True)
            if f.endswith(".ipynb"):
                text, removed = strip_answer_cells(open(full, encoding="utf-8").read())
                if removed:
                    notes.append(f"{rel}: removed {removed} answer-key cell(s)")
                open(out, "w", encoding="utf-8").write(text)
            else:
                shutil.copy2(full, out)
            if f.endswith((".html", ".ipynb", ".java", ".txt", ".sav")):
                hit = denied_text(open(out, encoding="utf-8", errors="replace").read())
                if hit:
                    os.remove(out)
                    excluded.append((rel, "contains " + hit))
                    continue
            published.append(rel)
    return published, excluded, notes


# ---------------------------------------------------------------- the syllabus

def docx_blocks(path):
    """Yield ('p', text) and ('table', [[cell text]]) in document order."""
    root = ET.fromstring(zipfile.ZipFile(path).read("word/document.xml"))
    body = root.find(W + "body")

    def text(el):
        return "".join(t.text or "" for t in el.iter(W + "t")).strip()

    for el in body:
        if el.tag == W + "p":
            yield "p", text(el)
        elif el.tag == W + "tbl":
            rows = []
            for tr in el.iter(W + "tr"):
                rows.append([text(tc) for tc in tr.findall(W + "tc")])
            yield "table", rows


MONTHS = {m: i for i, m in enumerate(
    ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"], 1)}
DAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]


def date_of(mon, day):
    return dt.date(YEAR, MONTHS[mon[:3]], int(day))


def week_range(cell):
    """'Jan. 11-17' or 'Mar. 29-Apr. 4' -> (start, end)."""
    m = re.match(r"(\w+)\.? (\d+)-(?:(\w+)\.? )?(\d+)", cell)
    a = date_of(m.group(1), m.group(2))
    b = date_of(m.group(3) or m.group(1), m.group(4))
    return a, b


EVENT_RX = [
    # (regex, kind) — each match yields one dated event; the weekday in the text is checked.
    (r"(PA\d)(?: [A-Z][\w' ]+?)? released(?: (\w{3})\. (\w+)\. (\d+))?", "release"),
    (r"(PA\d) due (\w{3})\. (\w+)\. (\d+)", "due"),
    (r"(Summative \d)(?: \(midterm\))? (\w{3})\. (\w+)\. (\d+)", "exam"),
    (r"(Final exam) (\w{3})\. (\w+)\. (\d+)", "final"),
    (r"(CRC and UML milestone) due (\w{3})\. (\w+)\. (\d+)", "milestone"),
    (r"(Program SLO assessment) (\w{3})\. (\w+)\. (\d+)", "slo"),
]


def parse_events(text, week):
    events = []
    for part in [p.strip() for p in text.split(";") if p.strip()]:
        for rx, kind in EVENT_RX:
            m = re.search(rx, part)
            if not m:
                continue
            g = m.groups()
            if kind == "release":
                if g[1]:
                    d = date_of(g[2], g[3])
                    check_weekday(g[1], d, part)
                    exact = True
                else:
                    d = week["start"]  # no day given: sorted by the week's Monday, shown as "Week N"
                    exact = False
                events.append(dict(kind=kind, what=g[0], date=d.isoformat(), week=week["n"], text=part,
                                   exact=exact))
            else:
                d = date_of(g[2], g[3])
                check_weekday(g[1], d, part)
                ev = dict(kind=kind, what=g[0], date=d.isoformat(), week=week["n"], text=part)
                if kind == "due" or kind == "milestone":
                    ev["time"] = "11:59 p.m. ET" if kind == "due" else "before class"
                if kind in ("exam", "final"):
                    ev["time"] = "in class; take-home part due 11:59 p.m."
                if "no late" in part:
                    ev["no_late"] = True
                events.append(ev)
            break
    return events


def check_weekday(word, d, context):
    if DAYS[d.weekday()] != word[:3]:
        raise SystemExit(f"Date error in the syllabus: '{context}' says {word}, but {d} is a {DAYS[d.weekday()]}.")


def parse_syllabus(path):
    blocks = list(docx_blocks(path))
    paras = [t for k, t in blocks if k == "p"]
    tables = [t for k, t in blocks if k == "table"]

    def field(label):
        for p in paras:
            if p.startswith(label + ":"):
                return p.split(":", 1)[1].strip()
        return None

    weights = {}
    for p in paras:
        m = re.match(r"(.+?):.*- (\d+)%$", p)
        if m:
            weights[m.group(1).strip()] = int(m.group(2))
    scale = []
    for p in paras:
        m = re.match(r"([A-DF][+-]?): (\d+\.\d+)-(\d+\.\d+)$", p)
        if m:
            scale.append(dict(grade=m.group(1), low=float(m.group(2)), high=float(m.group(3))))

    uni = []
    for row in tables[0][1:]:
        m = re.match(r"(?:(\w{3})\., )?(\w+)\.? (\d+)(?:-(\d+))?", row[0])
        start = date_of(m.group(2), m.group(3))
        if m.group(1):
            check_weekday(m.group(1), start, row[0])
        item = dict(date=start.isoformat(), label=row[1])
        if m.group(4):
            item["end"] = date_of(m.group(2), m.group(4)).isoformat()
        uni.append(item)

    weeks, events, n_prev = [], [], 0
    for row in tables[1][1:]:
        wk, dates, topic, zy, act, due = (row + [""] * 6)[:6]
        a, b = week_range(dates)
        kind = "week" if wk.isdigit() else ("break" if "break" in topic.lower() else "finals")
        if kind != "finals" and a.weekday() != 0:
            raise SystemExit(f"Week starting {a} is not a Monday.")
        week = dict(n=int(wk) if wk.isdigit() else None, kind=kind, start=a, end=b, topic=topic,
                    zybook=zy, activities=[x.strip() for x in act.split(";") if x.strip()], due_text=due)
        if kind == "week":
            if week["n"] != n_prev + 1:
                raise SystemExit(f"Weeks out of order at week {wk}.")
            n_prev = week["n"]
        evs = parse_events(due, week) if due else []
        for e in evs:
            d = dt.date.fromisoformat(e["date"])
            if not (a <= d <= b):
                raise SystemExit(f"'{e['text']}' ({d}) falls outside its row's dates {dates}.")
        events += evs
        week["start"], week["end"] = a.isoformat(), b.isoformat()
        weeks.append(week)

    meta = dict(
        title="CSC 260: Object-Oriented Programming I",
        section=field("Course Number and Section"),
        semester=field("Semester and Year"),
        instructor=(field("Instructor") or "").split(",")[0],
        unit=(field("Instructor") or "").split(",", 1)[-1].strip(),
        office=field("Office Address"),
        email=field("NKU Email"),
        meetings=field("Class Meetings"),
        office_hours=field("Office hours"),
        classes_begin=uni[0]["date"],
    )
    return dict(meta=meta, weights=weights, scale=scale, university_dates=uni, weeks=weeks, events=events)


# ---------------------------------------------------------------- sample-run inputs

class _Eval(ast.NodeVisitor):
    """Evaluate the small list expressions used in assignments.py (lists, strings, +, *, .split())."""

    def __init__(self, names):
        self.names = names

    def ev(self, n):
        if isinstance(n, ast.Constant):
            return n.value
        if isinstance(n, ast.List):
            return [self.ev(e) for e in n.elts]
        if isinstance(n, ast.Tuple):
            return tuple(self.ev(e) for e in n.elts)
        if isinstance(n, ast.Dict):
            return {self.ev(k): self.ev(v) for k, v in zip(n.keys, n.values)}
        if isinstance(n, ast.BinOp) and isinstance(n.op, (ast.Add, ast.Mult)):
            a, b = self.ev(n.left), self.ev(n.right)
            return a + b if isinstance(n.op, ast.Add) else a * b
        if isinstance(n, ast.Call) and isinstance(n.func, ast.Attribute) and n.func.attr == "split" and not n.args:
            return self.ev(n.func.value).split()
        if isinstance(n, ast.Name) and n.id in self.names:
            return self.names[n.id]
        raise ValueError("unsupported expression in assignments.py: " + ast.dump(n)[:80])


def sample_inputs(assignments_py):
    """{PA: {'Sample run 1': [inputs]}} for sample runs only."""
    tree = ast.parse(open(assignments_py, encoding="utf-8").read())
    names, out = {}, {}
    for node in tree.body:
        if isinstance(node, ast.Assign) and len(node.targets) == 1:
            t = node.targets[0]
            if isinstance(t, ast.Name):
                try:
                    names[t.id] = _Eval(names).ev(node.value)
                except ValueError:
                    pass
            elif isinstance(t, ast.Subscript) and isinstance(node.value, ast.Call):
                key = t.slice.value if isinstance(t.slice, ast.Constant) else None
                for kw in node.value.keywords:
                    if kw.arg == "runs" and key:
                        runs = {}
                        for el in kw.value.elts if isinstance(kw.value, ast.List) else []:
                            label = el.elts[0].value
                            if not label.lower().startswith("sample"):
                                continue  # hidden runs are never read
                            runs[label] = _Eval(names).ev(el.elts[1])
                        out[key] = runs
    return out


# ---------------------------------------------------------------- yaml writer (no PyYAML on the Mac)

def to_yaml(obj, indent=0):
    pad = "  " * indent
    if isinstance(obj, dict):
        lines = []
        for k, v in obj.items():
            if isinstance(v, (dict, list)) and v:
                lines.append(f"{pad}{k}:")
                lines.append(to_yaml(v, indent + 1))
            else:
                lines.append(f"{pad}{k}: {scalar(v)}")
        return "\n".join(lines)
    if isinstance(obj, list):
        lines = []
        for v in obj:
            if isinstance(v, dict) and v:
                body = to_yaml(v, indent + 1).lstrip()
                lines.append(f"{pad}- {body}")
            else:
                lines.append(f"{pad}- {scalar(v)}")
        return "\n".join(lines)
    return pad + scalar(obj)


def scalar(v):
    if v is None:
        return "null"
    if isinstance(v, bool):
        return "true" if v else "false"
    if isinstance(v, (int, float)):
        return str(v)
    if isinstance(v, (list, dict)):
        return "[]" if isinstance(v, list) else "{}"
    return json.dumps(str(v), ensure_ascii=False)


# ---------------------------------------------------------------- main

def main():
    src = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else DEFAULT_SRC)
    if not os.path.isfile(os.path.join(src, "CSC260_Spring27_Syllabus_Ralescu.docx")):
        raise SystemExit(f"Not the course folder: {src}")
    content = os.path.join(REPO, "content")
    held = holdback.load()
    hold_dir = holdback.directory()
    if not hold_dir:
        raise SystemExit("The holdback repo isn't cloned. Run, beside this repo:\n"
                         "  git clone https://github.com/StephanRalescu/csc260-spring27-holdback.git")
    missing = [p for p in held if not os.path.isfile(os.path.join(src, p))]
    if missing:
        raise SystemExit("data/holdback.yml lists files that aren't in the course folder:\n  " + "\n  ".join(missing))
    published, excluded, notes = copy_public(src, content, held, hold_dir)

    course = parse_syllabus(os.path.join(src, "CSC260_Spring27_Syllabus_Ralescu.docx"))
    os.makedirs(os.path.join(REPO, "data"), exist_ok=True)
    header = ("# Generated by tools/sync.py from CSC260_Spring27_Syllabus_Ralescu.docx.\n"
              "# Do not edit: change the syllabus and run sync again. Site settings that are not in the\n"
              "# syllabus (the booking link) are in data/site.yml.\n")
    open(os.path.join(REPO, "data", "course.yml"), "w", encoding="utf-8").write(header + to_yaml(course) + "\n")

    open(os.path.join(REPO, "data", "stripped.txt"), "w", encoding="utf-8").write(
        "".join(n.split(": removed")[0] + "\n" for n in notes))

    inputs = sample_inputs(os.path.join(src, "grading", "assignments.py"))
    open(os.path.join(REPO, "data", "sample_inputs.json"), "w", encoding="utf-8").write(
        json.dumps(inputs, indent=1, ensure_ascii=False) + "\n")

    os.makedirs(os.path.join(REPO, "reports"), exist_ok=True)
    with open(os.path.join(REPO, "reports", "excluded.txt"), "w", encoding="utf-8") as fh:
        for rel, why in excluded:
            fh.write(f"{why}\t{rel}\n")

    by_reason = {}
    for rel, why in excluded:
        by_reason[why] = by_reason.get(why, 0) + 1
    print(f"Copied {len(published)} files into content/.")
    for n in notes:
        print("  " + n)
    print(f"Excluded {len(excluded) - len(held)} files (full list in reports/excluded.txt, not committed):")
    for why, n in sorted(by_reason.items(), key=lambda x: -x[1]):
        if not why.startswith("held until"):
            print(f"  {n:4d}  {why}")
    print(f"Held {len(held)} files until their release date (copied to {hold_dir}, not content/):")
    for rel, why in excluded:
        if why.startswith("held until"):
            print(f"  {why}  {rel}")
    changed = subprocess.run(["git", "-C", hold_dir, "status", "--porcelain"], capture_output=True, text=True).stdout
    if changed.strip():
        print("  The holdback repo has changes. Commit and push it before the site's next build:")
        print(f"    git -C {hold_dir!r} add -A && git -C {hold_dir!r} commit -m 'Sync held files' && git -C {hold_dir!r} push")
    print(f"Wrote data/course.yml: {len([w for w in course['weeks'] if w['kind'] == 'week'])} weeks, "
          f"{len(course['events'])} dated events, weights {course['weights']}.")
    print(f"Wrote data/sample_inputs.json: sample runs for {', '.join(sorted(inputs))} (hidden runs not read).")


if __name__ == "__main__":
    main()
