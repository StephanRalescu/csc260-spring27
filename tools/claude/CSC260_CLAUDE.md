# CSC 260 course folder: rules for Claude Code

<!-- Installed at ~/Liminal/Teaching/Courses/CSC260/CLAUDE.md from the site repo
     (site/tools/claude/CSC260_CLAUDE.md). Edit it there and re-copy, so the two stay the same. -->

Stephan (the instructor) asks Claude Code to make every change to the CSC 260 Spring 2027 course
files. You edit the course files, test them, and then publish the public website from them.

## The folders

- `Spring27/`: the master course files. You edit them here, following the rules below. It holds:
  - the syllabus;
  - the plan `00_CSC260_Spring27_Course_Plan.md`;
  - the game design `01_Niflheim_Game_Design.md`;
  - the week folders `W01`–`W15`;
  - `grading/` (the PA grader);
  - the exams;
  - `_superseded/`.
- `site/`: the public website, a clone of `StephanRalescu/csc260-spring27`. Its own rules are in
  `site/CLAUDE.md`. You never copy course files into it by hand; `site/tools/sync.py` does that.
- Everything else here (`Archive-Content`, `Jupyter Lecture Material`, `Syllabi`, older folders) is
  Spring 2026 or older. Read it if it helps, but don't change it.

## Before you change anything

1. Read these files first:
   - `Spring27/01_Niflheim_Game_Design.md`: the game's rules, every week's lecture, activity and PA,
     and the history of changes;
   - `Spring27/00_CSC260_Spring27_Course_Plan.md`: the plan;
   - the syllabus `.docx`: the source of truth for dates, weights and policies.

   If what Stephan asks contradicts one of them, say so before you start.
2. For anything that touches several weeks, grading or a date, say in a few lines what you'll change
   and wait for his OK. Make small, local fixes (a typo, a sentence, one sample run) directly.
3. **Never delete course files.** Before you replace or rewrite a file, copy its current version to
   `Spring27/_superseded/<what changed, Mon DD>/`, keeping its path below `Spring27/`.

## The game's rules (from the design doc)

- **One set of numbers.** Stats, formulas and file formats come from the design doc only.
- **Seeded dice.** All randomness goes through `Dice`. Notebooks use seed 260.
- **A lecture never contains a PA's answer.** Lectures build the hero side, in-class work builds a
  neighbouring piece, and PAs build the next game piece. Check this before adding code to a lecture.
- **Checkpoints.** After each PA due date, the key folder named `key (checkpoint after …)` is posted
  on Canvas. PA7's key is instructor-only.

## Code and output

- **Run the code.** Every Java file and notebook code cell you write or change must compile and run
  with JDK 21.
- **Expected output is never typed by hand.** That covers sample runs, tester output and "expected
  output" blocks: capture it by running the key, and paste it into the page exactly. If you change a
  key, a starter or a given file, re-run every sample run and tester on that page and update the page.
- **Keep the grader in step.** Its config is `Spring27/grading/assignments.py`, which holds sample- and
  hidden-run inputs (instructor-only). Its expected outputs are in `grading/PA*/expected/`. After any
  change to a PA, regenerate what changed, then run:

  ```
  cd Spring27/grading && ./grade PAn --selftest
  ```

  The key must earn every auto-graded point.
- **Grading changes go in three places.** A rubric change goes in the PA page's Grading table,
  `grading/PAn/RUBRIC.md` and the Canvas rubric CSV, all three.

## Pages (PA and activity HTML)

- **Accessibility.** Pages must meet WCAG 2.1 AA:
  - headings in order;
  - tables with header cells;
  - every `<pre>` with `aria-label` and `tabindex="0"`;
  - link text that makes sense on its own.
- **Labels the website depends on.** Keep these, or the site loses features:
  - Sample runs are `<pre aria-label="Sample run N…">` or `"Sample N…"`. Tester output starts with
    `"Expected output…"`. The site turns these into terminal replays.
  - In a sample run, the player's input follows a prompt that ends in `": "`, `"> "` or `"? "` on
    the same line.
  - For PA1–PA6 the site marks the typed input using the sample-run inputs in `assignments.py`, so
    they must match the page's runs.
- **Booking link.** Use `http://bit.ly/3YwI1oD` as before. The site replaces it with the direct
  Bookings link.
- **Dates in pages.** Any date written as "Weekday, Month D" must have the right weekday for 2027:
  the site's build fails otherwise.

## Dates, weights and the syllabus

- **The syllabus decides.** To change a date or a weight, change the syllabus `.docx` first.
  - Keep its formatting.
  - Edit it with python-docx, so the tables and styles stay as they are.
  - Regenerate the PDF next to it, with `soffice --headless --convert-to pdf` if LibreOffice is
    installed. If it isn't, ask Stephan to export the PDF from Word.
- **Then update everything else that states the date:**
  - the course plan;
  - the design doc;
  - any PA or activity page;
  - the Canvas due date (tell Stephan; you can't change Canvas).
- **Check new dates against NKU's calendar.** Use the Registrar's Spring 2027 calendar
  (https://www.nku.edu/registrar/calendars/). Classes run Jan 11 – Apr 30, spring break is
  Mar 8–13, and finals are May 1–7.

## After a change

1. Add a short entry to `01_Niflheim_Game_Design.md`: a line in "Changes from the week table" or in
   the build-status table, saying what changed and how it was tested.
2. Tell Stephan that the Claude Project "Restructuring CSC260" has its own copy of the design doc
   (`claude/Niflheim_Game_Design.md`), which won't update by itself.
3. Publish: run `/sync-site`, or follow "Syncing and publishing" in `site/CLAUDE.md`. Sync, show
   Stephan the summary of changes, push after his OK, and watch the deploy.

Keys, `instructor/` folders, `grading/`, the exams and `_superseded/` never go public; the site's
deny-list keeps them out. Never rename or move a private file to a name or place the deny-list
would publish, such as a key file out of its `key` folder.

**Held kit files.** Some PA kit files in `given/` folders stay off the site until a release date.
`site/data/holdback.yml` lists each one with its date.
- Edit them in `Spring27/` like any other file. The next sync copies them to the private repo
  `csc260-spring27-holdback`, not to the site, and an hourly workflow publishes each one on its date.
- Never move, rename or copy one to another place in `Spring27/`: the sync would treat the new
  path as an ordinary file and publish it early.
- If a PA's due date moves, its checkpoint date moves too. Tell Stephan that `holdback.yml` needs
  the new release date. The date lives only there; don't write it anywhere else.

## Straight talk

Tell Stephan when something is a guess, when a change breaks one of the game's rules, or when a
test didn't run (for example, no JDK). Report only checks that actually ran.
