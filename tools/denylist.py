"""What may never be published, and the check that enforces it.

sync.py uses this before it copies anything into content/, and build.py runs it again over the
finished site, so a forbidden file can't reach GitHub Pages by either route.

Patterns are regular expressions matched (case-insensitive) against paths relative to the course
folder, using forward slashes.
"""
import re

DENY = [
    (r"(^|/)_superseded(/|$)", "superseded files"),
    (r"(^|/)_canvas_upload(/|$)", "Canvas upload copies"),
    (r"(^|/)CSC299(/|$)", "CSC 299 independent study"),
    (r"(^|/)_to_delete(/|$)", "scratch files to delete"),
    (r"(^|/)grading(/|$)", "grader and hidden-run inputs"),
    (r"(^|/)instructor[^/]*(/|$)", "instructor folders"),
    (r"(^|/)key[^/]*(/|$)", "answer keys and checkpoints"),
    (r"answer[ _-]?key", "answer keys outside key folders"),
    (r"(^|/)Final Exam(/|$)", "final exam"),
    (r"(^|/)Summative[^/]*(/|$)", "summative exams"),
    (r"Oral_Review_Instructor_Guide", "oral-review instructor guide"),
    (r"Oral_Review_Scores", "oral-review score sheet"),
    (r"SLO_?Instrument|Goal1_SLO1", "SLO instrument"),
    (r"\.qti|text2qti", "exam question banks"),
    (r"(^|/)\.[^/]", "hidden files"),
    (r"__pycache__|\.pyc$", "Python caches"),
    (r"\.(csv|xlsx)$", "spreadsheets (may hold student data)"),
]

# Text that must never appear inside a published file. These are markers that only instructor
# material carries; a hit means something private was pasted into a public page.
DENY_TEXT = [
    (r"Hidden run \d+\s*[\"']?\s*,\s*\[", "hidden-run inputs"),
    (r"INSTRUCTOR ONLY", "instructor-only marker"),
    (r"Answer key: click to expand", "embedded answer key"),
]

_compiled = [(re.compile(p, re.I), why) for p, why in DENY]
_compiled_text = [(re.compile(p, re.I), why) for p, why in DENY_TEXT]


def denied(path):
    """Return the reason a path is denied, or None if it may be published."""
    p = path.replace("\\", "/")
    for rx, why in _compiled:
        if rx.search(p):
            return why
    return None


def denied_text(text):
    for rx, why in _compiled_text:
        if rx.search(text):
            return why
    return None
