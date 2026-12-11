"""Turn course files into page fragments: notebooks, handout pages, and terminal replays."""
import base64
import html
import json
import re

from bs4 import BeautifulSoup
from markdown_it import MarkdownIt
from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import JavaLexer, PythonLexer, TextLexer

MD = MarkdownIt("commonmark", {"html": False, "linkify": False, "typographer": False}).enable(["table", "strikethrough"])
FMT = HtmlFormatter(nowrap=True)
LEXERS = {"java": JavaLexer(), "python": PythonLexer(), "": TextLexer()}


def code_block(src, lang="java", label=None):
    lexer = LEXERS.get(lang, TextLexer())
    body = highlight(src, lexer, FMT).rstrip("\n")
    aria = f' role="region" aria-label="{html.escape(label)}"' if label else ""
    return (f'<div class="code" data-lang="{lang or "text"}"><pre tabindex="0"{aria}>'
            f'<code class="hl">{body}</code></pre></div>')


def _fence_renderer(self, tokens, idx, options, env):
    tok = tokens[idx]
    lang = (tok.info or "").strip().split(" ")[0].lower()
    return code_block(tok.content.rstrip("\n"), lang, f"{lang.capitalize() or 'Text'} code") + "\n"


MD.add_render_rule("fence", _fence_renderer)
MD.add_render_rule("code_block", _fence_renderer)

DETAILS_OPEN = re.compile(r"^\s*<details>\s*$", re.M)
DETAILS_CLOSE = re.compile(r"^\s*</details>\s*$", re.M)
SUMMARY = re.compile(r"^\s*<summary>(.*?)</summary>\s*$", re.M)


def markdown(src):
    """Markdown with raw HTML off (so List<String> stays text); <details>/<summary> are allowed."""
    summaries = []

    def keep_summary(m):
        summaries.append(re.sub(r"</?b>", "", m.group(1)).strip())
        return f"\n\nXXSUMMARY{len(summaries) - 1}XX\n\n"

    src = SUMMARY.sub(keep_summary, src)
    src = DETAILS_OPEN.sub("\n\nXXDETAILSOPENXX\n\n", src)
    src = DETAILS_CLOSE.sub("\n\nXXDETAILSCLOSEXX\n\n", src)
    out = MD.render(src)
    out = out.replace("<p>XXDETAILSOPENXX</p>", '<details class="reveal">')
    out = out.replace("<p>XXDETAILSCLOSEXX</p>", "</details>")
    out = re.sub(r"<p>XXSUMMARY(\d+)XX</p>",
                 lambda m: f"<summary>{html.escape(summaries[int(m.group(1))])}</summary>", out)
    return out


def render_notebook(nb, asset_writer, alt_text):
    """Return (title, html, headings). asset_writer(name, bytes) -> url. alt_text: {attachment: alt}."""
    lang = nb.get("metadata", {}).get("kernelspec", {}).get("language", "java")
    parts, title, headings = [], None, []
    for i, cell in enumerate(nb.get("cells", [])):
        src = "".join(cell.get("source", []))
        if cell["cell_type"] == "markdown":
            for name, data in (cell.get("attachments") or {}).items():
                mime, b64 = next(iter(data.items()))
                url = asset_writer(name, base64.b64decode(b64))
                alt = alt_text.get(name)
                if not alt:
                    raise SystemExit(f"Notebook image {name} has no alt text in data/alt_text.yml")
                src = re.sub(r"!\[[^\]]*\]\(attachment:" + re.escape(name) + r"\)",
                             f"![{alt}]({url})", src)
            if title is None:
                m = re.match(r"\s*#\s+(.+)", src)
                if m:
                    title = m.group(1).strip()
                    src = src[m.end():]
                    sub = re.match(r"\s*##\s+(.+)", src)
                    if title.startswith("CSC 260 ·") and sub:  # a generic course line; the real title follows
                        title = sub.group(1).strip()
                        src = src[sub.end():]
            rendered = markdown(src)
            for lvl, txt in re.findall(r"<h([1-3])>(.*?)</h\1>", rendered):
                headings.append(re.sub(r"<[^>]+>", "", txt))
            # the page has the only h1; push notebook headings down one level
            rendered = re.sub(r"<(/?)h([1-5])>", lambda m: f"<{m.group(1)}h{int(m.group(2)) + 1}>", rendered)
            parts.append(f'<div class="nb-md">{rendered}</div>')
        elif cell["cell_type"] == "code":
            if src.strip():
                parts.append(f'<div class="nb-code"><span class="nb-tag">In [ ]</span>'
                             f'{code_block(src, lang, "Code cell")}</div>')
    return title or "Notebook", "\n".join(parts), headings


# ---------------------------------------------------------------- handout pages (PA and activity HTML)

def convert_handout(raw, link_map):
    """Take a PA/activity HTML page and return its title, eyebrow and body for the site template.

    The page's own text is kept as it is. Only its stand-alone page chrome (header, name/section lines,
    styles) is removed, and links are pointed at the site's copies.
    """
    soup = BeautifulSoup(raw, "html.parser")
    body = soup.body or soup
    eyebrow = ""
    hdr = body.find(class_="course-header")
    if hdr:
        eyebrow = " · ".join(s.get_text(" ", strip=True) for s in hdr.find_all(["strong", "span"]))
        hdr.decompose()
    info = body.find(class_="student-info")
    if info:
        info["class"] = info.get("class", []) + ["print-only"]
    for s in body.find_all(["style", "script", "link"]):
        s.decompose()
    h1 = body.find("h1")
    title = h1.get_text(" ", strip=True) if h1 else ""
    if h1:
        h1.decompose()
    for pre in body.find_all("pre"):
        if pre.get("aria-label"):
            pre["role"] = "region"  # a labelled, focusable scroll box
    for a in body.find_all("a", href=True):
        href = a["href"]
        if href in link_map:
            a["href"] = link_map[href]
    main = body.find("main")
    inner = main.decode_contents() if main else body.decode_contents()
    return title, eyebrow, inner.strip()


REPLAY_LABEL = re.compile(r"^(sample|expected|complete expected|example output)", re.I)


def segment(text, inputs=None, prompts=None):
    """Split program output into [text, is_input] pieces. The pieces always join back to `text`.

    inputs: the run's typed lines, in order (exact, from the grader's sample runs).
    prompts: regexes for prompts, used when no inputs are known; the rest of a line after the last
             prompt is taken as typed input.
    Returns (segments, ok); ok is False when the inputs could not all be placed.
    """
    lines = text.split("\n")
    segs, buf = [], ""
    pending = list(inputs) if inputs is not None else None
    prompt_rx = re.compile(r"^(.*(?:" + "|".join(prompts) + r"))(.*)$") if prompts else None
    for i, line in enumerate(lines):
        nl = "\n" if i < len(lines) - 1 else ""
        cut = None
        if pending:
            want = pending[0]
            if line.endswith(want):
                before = line[: len(line) - len(want)]
                if before.endswith((": ", "> ", "? ", ") ")) or (want and before == ""):
                    cut = len(before)
                    pending.pop(0)
        elif prompt_rx is not None and pending is None:
            m = prompt_rx.match(line)
            if m and m.group(2):
                cut = len(m.group(1))
        if cut is not None:
            buf += line[:cut]
            segs.append([buf, 0])
            buf = ""
            if line[cut:]:
                segs.append([line[cut:], 1])
            buf = nl
        else:
            buf += line + nl
    if buf:
        segs.append([buf, 0])
    segs = [s for s in segs if s[0]]
    assert "".join(s[0] for s in segs) == text, "replay text drifted from the page"
    placed = len(inputs) - len(pending) if inputs is not None else 0
    # Inputs a program never read (it ended first) are not echoed, so trailing ones may stay unplaced.
    ok = inputs is None or placed > 0 or not inputs
    return segs, ok if inputs is None else (ok, placed, len(inputs))


def add_replays(body_html, inputs_by_label, prompts):
    """Mark each sample-run <pre> for the replay player and attach its segments as JSON.

    The <pre> itself is left in place, unchanged, as the readable fallback.
    Returns (html, report) where report lists each replay and how its input was found.
    """
    soup = BeautifulSoup(body_html, "html.parser")
    report = []
    for n, pre in enumerate(soup.find_all("pre")):
        label = pre.get("aria-label", "")
        if not REPLAY_LABEL.match(label):
            continue
        text = pre.get_text()
        key = re.match(r"(Sample(?: run)? \d+)", label)
        inputs = None
        if key:
            k = key.group(1)
            inputs = inputs_by_label.get(k) or inputs_by_label.get(k.replace("Sample ", "Sample run "))
        if inputs is not None:
            segs, (ok, placed, total) = segment(text, inputs=inputs)
            if not ok:
                segs, how = [[text, 0]], "INPUTS NOT PLACED: shown without highlighting"
            elif placed == total:
                how = f"exact: all {total} grader sample inputs placed"
            else:
                how = f"exact: {placed} of {total} grader sample inputs placed (the program ended before reading the rest)"
        elif prompts:
            segs, ok = segment(text, prompts=prompts)
            how = "from prompt patterns in data/replays.yml" if any(s[1] for s in segs) else "output only"
        else:
            segs, how = [[text, 0]], "output only"
        rid = f"replay-{n}"
        pre["data-replay"] = rid
        script = soup.new_tag("script", type="application/json", id=rid)
        script.string = json.dumps({"label": label, "segs": segs}, ensure_ascii=False).replace("</", "<\\/")
        pre.insert_after(script)
        report.append((label, how, sum(1 for s in segs if s[1])))
    return str(soup), report
