# CSC 260 Object-Oriented Programming I, Spring 2027 — course site

The student-facing website for CSC 260 at Northern Kentucky University, built from the course folder
`~/Liminal/Teaching/Courses/CSC260/Spring27/` and published with GitHub Pages at
<https://stephanralescu.github.io/csc260-spring27/>.

**This repository is public.** Everything in it can be read by anyone. Answer keys, checkpoint
solutions, exams, the grader and its hidden runs, instructor guides and CSC 299 never come here:
`tools/sync.py` refuses them, and `tools/build.py` checks the finished site again.

## How it fits together

```
Spring27/ (your Mac, read only)
   │  python3 tools/sync.py          ← deny-list + allow-list, no edits to the course folder
   ▼
content/            public copies of the files the site uses
data/course.yml     every date, deadline and weight, read from the syllabus .docx
data/sample_inputs.json   the typed input of each PA's sample runs (never the hidden runs)
   │  git push  →  GitHub Actions (.github/workflows/pages.yml)
   ▼
_site/              built pages → link check → axe accessibility check → GitHub Pages
```

Other settings, typed by hand and not dates: `data/site.yml` (booking link, the three depths),
`data/replays.yml` (prompt patterns for sample runs that the grader doesn't list: PA7 and the Battle
Log Analyzer), `data/alt_text.yml` (alt text for the one notebook image), `data/walkthroughs.yml`
(the Week 4 step-through, which points at notebook cells rather than copying them).

## After you change a course file

1. In Terminal, in this folder:

   ```
   python3 tools/sync.py
   ```

   It uses only the Mac's own Python. It prints how many files it copied and how many it left out,
   by reason. The full list of excluded files is in `reports/excluded.txt`, which is never
   committed (file names alone can give away exam content).

2. Look at what changed before you publish: `git status` and `git diff data/course.yml`, or the
   Changes tab in GitHub Desktop. If a date moved, it moved in the syllabus.

3. Commit and push (GitHub Desktop: Commit, then Push origin). GitHub Actions rebuilds and deploys
   the site in about three minutes. If a check fails, the old site stays up; the run's page on
   GitHub (Actions tab) says which check failed, and its `reports` artifact has the details.

`sync.py` stops with a message if the syllabus has a date whose weekday is wrong, or an event that
falls outside its week's row. `build.py` stops if any page names a weekday that doesn't match its
2027 date.

### To preview on your Mac first (optional)

```
brew install pandoc
python3 -m pip install -r requirements.txt
python3 tools/build.py --serve      # then open http://localhost:8000
```

Add `?today=2027-02-02` to any address to see the home page as it will look on that day.

## Adding pages to Canvas

Open <https://stephanralescu.github.io/csc260-spring27/canvas-kit/> (it isn't linked from the
site's menus). For every page it gives the address, a ready-to-paste `<iframe>` snippet with a
copy button, and whether to embed it or link it. The same table is at `canvas-kit/pages.csv`.

- **Embed** (home, week pages, activities, assignments list, oral reviews): in a Canvas Page, open
  the HTML editor (`</>`), paste the snippet. The address ends in `?embed=1`, which hides the site's
  own header and footer; links inside open in a new tab. Each snippet's height was measured at
  Canvas's content width (760 px) so the page doesn't scroll inside its frame.
- **Link** (PA pages, notebooks, syllabus, grading): add a module item of type **External URL**
  and tick **Load in a new tab**. These pages are 6,000–14,000 px tall at Canvas width, too tall for
  a fixed frame.

Canvas can't resize a frame from another site to fit its content. If a page grows after a content
change, its frame gets a scrollbar until you paste the new snippet from the kit (CI re-measures on
every push).

The kit page also lists suggested module items, week by week.

## Checks

| Check | Where | Command |
|---|---|---|
| Deny-list on copy | `tools/sync.py` | runs every sync |
| Deny-list and denied text on output | `tools/build.py` | runs every build |
| Weekday audit of every date in every page | `tools/build.py` | runs every build |
| Sample-run replays match their page byte for byte | `tools/render.py` | runs every build |
| Links and anchors | `tools/check_links.py` | CI, or by hand |
| axe-core, WCAG 2.0/2.1 A and AA, every page standalone and embedded | `tools/check_a11y.py` | CI |

Automated checks find only part of the accessibility problems. Keyboard, zoom and screen-reader
passes are manual; NKU's accessibility office can review a sample.

## Design

- NKU brand, from <https://www.nku.edu/marcomm/creative-services/brand/>: gold PMS 123 `#FFC72C`,
  black, white; Avenir for body text and Avenir Next Condensed for headlines, with Arial as the
  stated fallback. The fonts aren't hosted (they're licensed), so Macs show Avenir and other systems
  Arial. Gold is never text on white (1.6:1); black on gold and gold on black are 13.5:1.
- The NKU logo is the file from the syllabus, unchanged, on white only.
- No trackers, no analytics, no third-party scripts or fonts. Everything works with JavaScript off;
  motion respects `prefers-reduced-motion`.
