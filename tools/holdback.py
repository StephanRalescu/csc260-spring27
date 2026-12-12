"""Kit files held off the public site until their release date (data/holdback.yml).

The held files live in the private repo StephanRalescu/csc260-spring27-holdback, at the same paths
they have under Spring27/. sync.py copies them there instead of into content/. build.py publishes a
file from 12:00 a.m. America/New_York on its release date, and fails if one appears in _site/ or in
this repo earlier.

Two environment variables:
    HOLDBACK_DIR   the holdback repo's folder (default: ../csc260-spring27-holdback beside this repo)
    SITE_NOW       pretend it is this New York time, e.g. 2027-02-17T23:59 (for dry runs)

Dry run: SITE_NOW=2027-02-18T00:01 python3 tools/holdback.py

Standard library only, so sync.py can use it with the Mac's own python3.
"""
import datetime as dt
import hashlib
import os
import re
from zoneinfo import ZoneInfo

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
DATA_FILE = os.path.join(REPO, "data", "holdback.yml")
TZ = ZoneInfo("America/New_York")


def load():
    """{path: release date} from data/holdback.yml. Stops on any line it doesn't understand."""
    items, path = {}, None
    for n, line in enumerate(open(DATA_FILE, encoding="utf-8"), 1):
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        m = re.fullmatch(r'- path: "([^"]+)"\s*', line)
        if m and path is None:
            path = m.group(1)
            continue
        m = re.fullmatch(r"  release: (\d{4}-\d\d-\d\d)\s*", line)
        if m and path is not None:
            if path in items:
                raise SystemExit(f"data/holdback.yml line {n}: {path} is listed twice")
            items[path] = dt.date.fromisoformat(m.group(1))
            path = None
            continue
        raise SystemExit(f"data/holdback.yml line {n} is not in the expected format: {line.rstrip()}")
    if path is not None:
        raise SystemExit(f"data/holdback.yml: {path} has no release line")
    return items


def release_time(day):
    return dt.datetime.combine(day, dt.time(0, 0), TZ)


def now():
    """The current time in New York, or SITE_NOW if set (read as New York time)."""
    s = os.environ.get("SITE_NOW")
    if not s:
        return dt.datetime.now(TZ)
    t = dt.datetime.fromisoformat(s)
    return t if t.tzinfo else t.replace(tzinfo=TZ)


def split(items, at):
    """(released, pending): two {path: date} dicts, as of the time `at`."""
    released = {p: d for p, d in items.items() if at >= release_time(d)}
    pending = {p: d for p, d in items.items() if p not in released}
    return released, pending


def directory():
    """The holdback repo's folder, or None if it isn't there."""
    d = os.environ.get("HOLDBACK_DIR") or os.path.join(os.path.dirname(REPO), "csc260-spring27-holdback")
    d = os.path.abspath(d)
    return d if os.path.isdir(d) else None


def sha256(data):
    return hashlib.sha256(data).hexdigest()


if __name__ == "__main__":
    # Dry run: which held files the build would publish now (or at SITE_NOW).
    at = now()
    released, _ = split(load(), at)
    print(f"As of {at:%a %Y-%m-%d %H:%M %Z}:")
    for path, day in sorted(load().items(), key=lambda x: (x[1], x[0])):
        state = "publish" if path in released else "held   "
        print(f"  {state}  {release_time(day):%a %Y-%m-%d %H:%M %Z}  {path}")
