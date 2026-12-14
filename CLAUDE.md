# CSC 260 course site: standing rules for Claude Code

This repo is the **public** website for CSC 260 (Spring 2027, NKU), served by GitHub Pages at
https://stephanralescu.github.io/csc260-spring27/. Anyone can read everything in it.

The course files live in `~/Liminal/Teaching/Courses/CSC260/Spring27/`. That folder is the
master copy. This repo holds only public copies of some of those files, made by `tools/sync.py`.

Claude Code makes Stephan's changes to the course files. Do that work from the parent folder
`~/Liminal/Teaching/Courses/CSC260/`, whose `CLAUDE.md` has the rules for editing course files.
That file's master copy is `tools/claude/CSC260_CLAUDE.md` in this repo. This file covers only
the site.

## Hard rules

- **From inside this repo, never edit, move or delete anything in `Spring27/`.** Course-file changes
  follow the parent folder's `CLAUDE.md`. The site reads `Spring27/` only through `tools/sync.py`.
- **Never copy course files into this repo by hand.** Only `tools/sync.py` puts files in `content/`,
  because it applies the deny-list in `tools/denylist.py`.
- **Never weaken the deny-list to make something publish.** Never commit any of the following:
  - anything from `grading/`, `key*` folders, `instructor/`, `Summative*`, `Final Exam/`, `_superseded/`, `CSC299/`;
  - an answer key;
  - the oral-review guide or score sheet;
  - `reports/`.

  If a file you expected is missing, tell Stephan why it was excluded. Don't work around it.
- **Never hand-type a date, deadline or weight into a page.** They come from
  `data/course.yml`, which `sync.py` writes from the syllabus `.docx`. To change a date, Stephan
  changes the syllabus.
- `CSC260_Spring27_Syllabus_Ralescu.docx` in `content/` is public on purpose (the syllabus is
  student-facing). The planning docs (`00_…Course_Plan.md`, `01_…Game_Design.md`) are not.

## Syncing and publishing ("sync the site", or /sync-site)

1. `git pull --ff-only`. Another Claude session also pushes here. If the pull can't fast-forward,
   stop and tell Stephan.
2. `python3 tools/sync.py`. Read its summary: files copied, excluded by reason, events found.
   - If it stops with a date error, report the error word for word. It means the syllabus has a
     wrong weekday or a misplaced event, and the fix belongs in the syllabus, not here.
   - The kit files in `data/holdback.yml` go to the private repo's clone,
     `../csc260-spring27-holdback`, not to `content/`. If sync says that clone has changes, list
     them for Stephan. After his OK, commit and push it along with this repo. The hourly
     `release.yml` workflow publishes each held file on its release date; never put one in
     `content/` or anywhere else in this repo.
3. Review the changes with `git status` and `git diff --stat`. Then show Stephan a short summary:
   - files added, changed and removed under `content/`, by week;
   - every change in `data/course.yml`, shown as old value → new value;
   - anything unexpected: a file he didn't mention changing, a large deletion, or a new excluded
     reason in the sync summary.
4. **Wait for Stephan's OK before pushing.** The push publishes to a public site.
5. Commit with a message that says what changed (for example, "PA3: fix sample run 2"), then
   `git push`.
6. Watch the build: `gh run watch --exit-status` on the run the push started. It takes about
   6 minutes.
   - If it passes, say so and give the live URL of the page that changed.
   - If it fails, open the failing step's log (`gh run view --log-failed`) and explain what
     failed. The last good version of the site stays up.

## Previewing before a push (optional)

The build needs pandoc and the Python packages in `requirements.txt`:

```
brew install pandoc
python3 -m pip install -r requirements.txt
python3 tools/build.py --serve
```

Then open http://localhost:8000. Add `?today=2027-02-02` to see the home page as it looks on that
day, or `?embed=1` to see a page as Canvas shows it.

## Where things are

- `data/site.yml`: booking link, site address, the three depths on the home page (no dates)
- `data/holdback.yml`: the kit files held off the site and their release dates. Dry run:
  `SITE_NOW=2027-02-18T00:01 python3 tools/holdback.py`
- `data/replays.yml`: prompt patterns used to highlight typed input in PA7 and the Battle Log
  Analyzer runs
- `data/walkthroughs.yml`: the Week 4 step-through. It points at notebook cells, and the build
  fails if those cells change shape.
- `data/embed_heights.json`: iframe heights for the Canvas kit. CI re-measures them on every push.
- `tools/check_links.py`, `tools/check_a11y.py`: the link and axe checks that CI runs
