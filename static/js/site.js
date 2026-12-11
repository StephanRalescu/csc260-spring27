/* CSC 260 site script. No dependencies, no trackers. Everything here is an enhancement:
   every page is readable with JavaScript off. */
(function () {
  "use strict";
  var root = document.documentElement;
  var ROOT = root.getAttribute("data-root") || "./";
  var reduce = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (!reduce) root.classList.add("motion");
  var embed = root.classList.contains("embed");

  // ---------------------------------------------------------------- today (?today=YYYY-MM-DD for previews)
  function today() {
    var m = /[?&]today=(\d{4}-\d{2}-\d{2})/.exec(location.search);
    var d = m ? new Date(m[1] + "T12:00:00") : new Date();
    return new Date(d.getFullYear(), d.getMonth(), d.getDate());
  }
  function parseDay(s) { var p = s.split("-"); return new Date(+p[0], +p[1] - 1, +p[2]); }
  var DAYS = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
  var MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
  function fmt(d) { return DAYS[d.getDay()] + " " + MONTHS[d.getMonth()] + " " + d.getDate(); }
  function daysBetween(a, b) { return Math.round((b - a) / 86400000); }

  // ---------------------------------------------------------------- embed mode: links leave the frame
  if (embed) {
    document.querySelectorAll("a[href]").forEach(function (a) {
      var href = a.getAttribute("href");
      if (href.charAt(0) === "#" || href.indexOf("mailto:") === 0) return;
      a.setAttribute("target", "_blank");
      a.setAttribute("rel", "noopener");
      if (!a.querySelector(".nt")) {
        var s = document.createElement("span"); s.className = "sr-only nt"; s.textContent = " (opens in a new tab)";
        a.appendChild(s);
      }
    });
  }

  // ---------------------------------------------------------------- course data (home and week pages)
  var dataEl = document.getElementById("course-data");
  var course = dataEl ? JSON.parse(dataEl.textContent) : null;

  function currentWeek(t) {
    if (!course) return null;
    var w = null;
    course.weeks.forEach(function (wk) {
      if (parseDay(wk.start) <= t && t <= parseDay(wk.end)) w = wk;
    });
    return w;
  }

  if (course) {
    var t = today();
    var now = currentWeek(t);
    var first = parseDay(course.weeks[0].start);
    var lastWeek = course.weeks.filter(function (w) { return w.n; }).slice(-1)[0];
    var nowN = now && now.n ? now.n : (t < first ? 0 : (t > parseDay(lastWeek.end) ? 16 : null));
    // weeks before spring break count as past during the break
    if (now && !now.n && now.kind === "break") nowN = 8.5;

    document.querySelectorAll("[data-week]").forEach(function (el) {
      var n = +el.getAttribute("data-week");
      el.classList.toggle("is-past", nowN !== null && n < nowN);
      el.classList.toggle("is-now", n === nowN);
      var note = el.querySelector(".now-note");
      if (note && n === nowN && note.textContent.indexOf("This week") < 0) note.textContent = "This week" + (note.textContent ? " · " + note.textContent : "");
    });

    var kicker = document.getElementById("today-line");
    if (kicker) {
      if (nowN === 0) kicker.textContent = "Spring 2027 · Classes begin " + fmt(first) + " · " + daysBetween(t, first) + " days to go";
      else if (nowN === 16) kicker.textContent = "Spring 2027 · The semester is over";
      else if (now && now.kind === "break") kicker.textContent = "Spring 2027 · Spring break";
      else if (now) kicker.textContent = "Spring 2027 · Week " + now.n + " of 15 · " + now.depth_name;
    }
    var fill = document.getElementById("progress-fill");
    if (fill) {
      var total = daysBetween(first, parseDay(lastWeek.end)) + 1;
      var done = Math.max(0, Math.min(total, daysBetween(first, t) + 1));
      var pct = Math.round(100 * done / total);
      var bar = fill.parentNode;
      bar.setAttribute("aria-valuenow", String(pct));
      bar.setAttribute("aria-valuetext", pct + "% of the semester");
      document.getElementById("progress-label").textContent = pct + "% of the semester";
      requestAnimationFrame(function () { fill.style.width = pct + "%"; });
    }

    // due-next cards: the next three dated items on or after today
    var due = document.getElementById("due-next");
    if (due) {
      var items = course.events.filter(function (e) {
        var start = parseDay(e.date), end = e.until ? parseDay(e.until) : start;
        return end >= t;
      }).sort(function (a, b) { return a.date < b.date ? -1 : 1; }).slice(0, 3);
      if (items.length) {
        due.innerHTML = "";
        items.forEach(function (e) {
          var d = parseDay(e.date), n = daysBetween(t, d);
          var when = e.until && n <= 0 ? "Book now" : fmt(d) + (n === 0 ? " · today" : n === 1 ? " · tomorrow" : n > 1 && n < 8 ? " · in " + n + " days" : "");
          var art = document.createElement("article");
          art.className = "card";
          art.innerHTML = '<p><span class="pill ' + (e.kind === "exam" || e.kind === "final" ? "gold" : e.kind === "oral" ? "black" : "") + '"></span></p><h3></h3><p class="d"></p><a class="go"></a>';
          art.querySelector(".pill").textContent = when;
          art.querySelector("h3").textContent = e.title;
          art.querySelector(".d").textContent = e.detail;
          var a = art.querySelector("a.go");
          a.textContent = e.link_text; a.href = (/^https?:/.test(e.href) ? "" : ROOT) + e.href;
          if (/^https?:/.test(e.href)) { a.target = "_blank"; a.rel = "noopener"; a.insertAdjacentHTML("beforeend", '<span class="sr-only"> (opens in a new tab)</span>'); }
          due.appendChild(art);
        });
      }
    }
  }

  // ---------------------------------------------------------------- reveal on scroll
  if (!reduce && "IntersectionObserver" in window) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (en) { if (en.isIntersecting) { en.target.classList.add("is-visible"); io.unobserve(en.target); } });
    }, { rootMargin: "0px 0px -40px 0px" });
    document.querySelectorAll(".reveal-up").forEach(function (el) { io.observe(el); });
  } else {
    document.querySelectorAll(".reveal-up").forEach(function (el) { el.classList.add("is-visible"); });
  }

  // ---------------------------------------------------------------- terminal replays
  document.querySelectorAll("pre[data-replay]").forEach(function (pre) {
    var data = JSON.parse(document.getElementById(pre.getAttribute("data-replay")).textContent);
    var full = data.segs.map(function (s) { return s[0]; }).join("");
    var total = full.length;
    var box = document.createElement("div");
    box.className = "replay";
    box.innerHTML = '<div class="replay-bar"><span class="title"></span>' +
      '<button type="button" class="play"></button><button type="button" class="skipend">Skip to end</button>' +
      '<button type="button" class="restart">Restart</button><button type="button" class="copy">Copy text</button>' +
      '<span class="sr-only status" role="status"></span></div>';
    box.querySelector(".title").textContent = data.label;
    pre.parentNode.insertBefore(box, pre);
    // the page's own <pre> becomes the screen: one element, readable, focusable and scrollable
    box.appendChild(pre);
    pre.classList.add("screen");
    var screen = pre, playBtn = box.querySelector(".play"), status = box.querySelector(".status");
    var hasInput = data.segs.some(function (s) { return s[1]; });
    if (hasInput) {
      var note = document.createElement("p"); note.className = "replay-note";
      note.textContent = "Typed input is shown in bold, underlined gold.";
      box.parentNode.insertBefore(note, box.nextSibling);
    }
    var pos = 0, timer = null;
    function draw() {
      screen.textContent = "";
      var left = pos;
      for (var i = 0; i < data.segs.length && left > 0; i++) {
        var seg = data.segs[i], part = seg[0].slice(0, left);
        left -= seg[0].length;
        if (seg[1]) { var sp = document.createElement("span"); sp.className = "typed"; sp.textContent = part; screen.appendChild(sp); }
        else screen.appendChild(document.createTextNode(part));
      }
      if (pos < total) { var c = document.createElement("span"); c.className = "cursor"; c.setAttribute("aria-hidden", "true"); c.textContent = " "; screen.appendChild(c); }
      screen.setAttribute("aria-busy", timer ? "true" : "false");
      playBtn.textContent = timer ? "Pause" : (pos >= total ? "Replay" : (pos ? "Resume" : "Play"));
    }
    function inInput(p) {
      var used = 0;
      for (var i = 0; i < data.segs.length; i++) { used += data.segs[i][0].length; if (p < used) return data.segs[i][1]; }
      return 0;
    }
    function tick() {
      if (pos >= total) { stop(); status.textContent = "Replay finished."; return; }
      pos = Math.min(total, pos + (inInput(pos) ? 1 : 7));
      draw();
    }
    function play() { if (pos >= total) pos = 0; if (!timer) timer = setInterval(tick, inInput(pos) ? 70 : 28); draw(); }
    function stop() { clearInterval(timer); timer = null; draw(); }
    playBtn.addEventListener("click", function () { timer ? stop() : play(); });
    box.querySelector(".skipend").addEventListener("click", function () { stop(); pos = total; draw(); status.textContent = "Showing the whole run."; });
    box.querySelector(".restart").addEventListener("click", function () { stop(); pos = 0; play(); });
    box.querySelector(".copy").addEventListener("click", function (ev) {
      var b = ev.currentTarget;
      function done() { b.textContent = "Copied"; status.textContent = "Run text copied."; setTimeout(function () { b.textContent = "Copy text"; }, 2000); }
      if (navigator.clipboard) navigator.clipboard.writeText(full).then(done, function () { status.textContent = "Copy failed: select the text instead."; });
    });
    window.addEventListener("beforeprint", function () { stop(); pos = total; draw(); });
    if (reduce) { pos = total; draw(); }
    else {
      draw();
      if ("IntersectionObserver" in window) {
        var seen = new IntersectionObserver(function (en) {
          if (en[0].isIntersecting) { seen.disconnect(); play(); }
        }, { threshold: 0.4 });
        seen.observe(box);
      } else { pos = total; draw(); }
    }
  });

  // ---------------------------------------------------------------- copy buttons on notebook code
  document.querySelectorAll(".nb-code").forEach(function (cell) {
    var b = document.createElement("button");
    b.type = "button"; b.className = "copy-code"; b.textContent = "Copy";
    b.setAttribute("aria-label", "Copy this code cell");
    b.addEventListener("click", function () {
      var code = cell.querySelector("code").textContent;
      if (navigator.clipboard) navigator.clipboard.writeText(code).then(function () { b.textContent = "Copied"; setTimeout(function () { b.textContent = "Copy"; }, 1500); });
    });
    cell.appendChild(b);
  });

  // ---------------------------------------------------------------- walkthrough stepper
  document.querySelectorAll(".walk").forEach(function (w) {
    var steps = JSON.parse(w.querySelector("script[type='application/json']").textContent);
    var lines = w.querySelectorAll("pre span"), note = w.querySelector(".note"), label = w.querySelector(".step-label");
    var i = 0;
    function show() {
      lines.forEach(function (l, k) { l.classList.toggle("on", k === steps[i].line); });
      note.textContent = steps[i].note;
      label.textContent = "Step " + (i + 1) + " of " + steps.length;
    }
    w.querySelector(".next").addEventListener("click", function () { if (i < steps.length - 1) { i++; show(); } });
    w.querySelector(".back").addEventListener("click", function () { if (i > 0) { i--; show(); } });
    show();
  });

  // ---------------------------------------------------------------- command palette (Ctrl/Cmd-K, or /)
  var dlg = document.getElementById("palette");
  if (dlg && dlg.showModal) {
    var input = dlg.querySelector("input"), list = dlg.querySelector("ul"), index = null, sel = 0, results = [];
    function load(cb) {
      if (index) return cb();
      fetch(ROOT + "search.json").then(function (r) { return r.json(); }).then(function (j) { index = j; cb(); });
    }
    function score(item, q) {
      var hay = (item.t + " " + item.s + " " + (item.k || "")).toLowerCase();
      var words = q.toLowerCase().split(/\s+/).filter(Boolean), s = 0;
      for (var i = 0; i < words.length; i++) {
        var p = hay.indexOf(words[i]);
        if (p < 0) return -1;
        s += (item.t.toLowerCase().indexOf(words[i]) >= 0 ? 10 : 1) - p / 1000;
      }
      return s;
    }
    function render() {
      var q = input.value.trim();
      results = q ? index.map(function (it) { return [score(it, q), it]; }).filter(function (x) { return x[0] >= 0; })
        .sort(function (a, b) { return b[0] - a[0]; }).slice(0, 12).map(function (x) { return x[1]; })
        : index.filter(function (it) { return it.top; });
      sel = 0; list.innerHTML = "";
      results.forEach(function (it, k) {
        var li = document.createElement("li");
        li.id = "pal-" + k; li.setAttribute("role", "option");
        li.innerHTML = '<span class="t"></span><span class="s"></span>';
        li.querySelector(".t").textContent = it.t; li.querySelector(".s").textContent = it.s;
        li.addEventListener("click", function () { go(it); });
        list.appendChild(li);
      });
      mark();
      dlg.querySelector(".count").textContent = results.length + (results.length === 1 ? " result" : " results");
    }
    function mark() {
      Array.prototype.forEach.call(list.children, function (li, k) { li.setAttribute("aria-selected", k === sel ? "true" : "false"); });
      if (results.length) { input.setAttribute("aria-activedescendant", "pal-" + sel); list.children[sel].scrollIntoView({ block: "nearest" }); }
      else input.removeAttribute("aria-activedescendant");
    }
    function go(it) {
      var url = ROOT + it.u + (embed ? (it.u.indexOf("?") < 0 ? "?embed=1" : "&embed=1") : "");
      if (embed) window.open(url, "_blank", "noopener"); else location.href = url;
    }
    function open() { load(function () { input.value = ""; render(); dlg.showModal(); input.focus(); }); }
    document.querySelectorAll("[data-open-palette]").forEach(function (b) { b.addEventListener("click", open); });
    document.addEventListener("keydown", function (e) {
      var k = (e.key || "").toLowerCase();
      if ((e.ctrlKey || e.metaKey) && k === "k") { e.preventDefault(); dlg.open ? dlg.close() : open(); }
      else if (k === "/" && !dlg.open && !/input|textarea|select/i.test((document.activeElement || {}).tagName)) { e.preventDefault(); open(); }
    });
    input.addEventListener("input", render);
    input.addEventListener("keydown", function (e) {
      if (e.key === "ArrowDown") { e.preventDefault(); if (sel < results.length - 1) { sel++; mark(); } }
      else if (e.key === "ArrowUp") { e.preventDefault(); if (sel > 0) { sel--; mark(); } }
      else if (e.key === "Enter") { e.preventDefault(); if (results[sel]) go(results[sel]); }
    });
    dlg.addEventListener("click", function (e) { if (e.target === dlg) dlg.close(); });
  }

  // ---------------------------------------------------------------- canvas kit: copy snippet
  document.querySelectorAll("[data-copy-target]").forEach(function (b) {
    b.addEventListener("click", function () {
      var ta = document.getElementById(b.getAttribute("data-copy-target"));
      var st = b.parentNode.querySelector("[role=status]");
      navigator.clipboard.writeText(ta.value).then(function () { b.textContent = "Copied"; if (st) st.textContent = "Snippet copied."; setTimeout(function () { b.textContent = "Copy"; }, 1500); });
    });
  });
})();
