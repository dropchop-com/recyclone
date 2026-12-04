#!/usr/bin/env python3
"""render.py - merge the dc-review role results and write the Markdown report (with Mermaid diagrams).

Usage (<python> -I render.py <work_dir> [option]):
  --check        validate results/arch-<n>.json and results/review-<n>.json for every cluster; print problems per
                 result file; exit 1 if any
  --questions    print the open questions as JSON (id, severity, rule, title, place, question, options), for the
                 skill to ask the user one at a time
  (none)         write report.md and findings.json into <work_dir> and print a terminal summary

Item ids: architect items D1..Dn, reviewer items F1..Fn - numbered by severity, then file and line, across all
clusters (stable between --questions and the report as long as the results do not change).

Agent result schemas: see ../roles/architect.md and ../roles/reviewer.md.

Optional skill files in <work_dir>:
  answers.json     {"D4": {"answer": "chosen option or free text", "change": true, "note": "optional"}}
                   change = the answer means a code change (counts like a finding of the item's severity)
  rejections.json  {"F2": {"reason": "...", "recorded_in": "where the decision was recorded, or 'not recorded'"}}
"""
import datetime
import json
import os
import re
import sys

sys.dont_write_bytecode = True
for _s in (sys.stdout, sys.stderr):
    try:
        _s.reconfigure(encoding="utf-8", errors="replace")
    except (AttributeError, ValueError):
        pass

SEVERITIES = ["CRITICAL", "WARNING", "SUGGESTION"]
SEV_RANK = {s: i for i, s in enumerate(SEVERITIES)}
SEV_ICON = {"CRITICAL": "🔴", "WARNING": "🟠", "SUGGESTION": "🔵"}
KINDS = ("finding", "question")
LAYERS = ["entry", "service", "business", "integration", "dao", "model", "api", "config", "client", "util", "other"]
LAYER_LABEL = {"entry": "Entry points", "service": "Services", "business": "Business / domain",
               "integration": "Integration", "dao": "Repositories / DAO", "model": "Entities / DTOs",
               "api": "API / interfaces", "config": "Configuration", "client": "Client / UI", "util": "Utilities",
               "other": "Other"}
EDGE_KINDS = ["calls", "injects", "implements", "extends", "wires", "creates", "remote", "event"]
AGENTS = {"arch": "architect", "review": "reviewer"}
PREFIX = {"arch": "D", "review": "F"}


# ------------------------------------------------------------------ io

def load_json(path, default=None):
    try:
        with open(path, encoding="utf-8") as fh:
            return json.load(fh)
    except FileNotFoundError:
        return default
    except (OSError, ValueError) as e:
        return {"__error__": str(e)}


def write(path, text):
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        fh.write(text)


# ------------------------------------------------------------------ validation

def check_result(kind, data, n, repo):
    probs = []
    if data is None:
        return ["missing result file"]
    if not isinstance(data, dict):
        return ["result must be a JSON object"]
    if "__error__" in data:
        return [f"invalid JSON: {data['__error__']}"]
    if data.get("cluster") != n:
        probs.append(f"'cluster' must be {n}")
    if not isinstance(data.get("summary"), str) or not data["summary"].strip():
        probs.append("'summary' missing")
    if not isinstance(data.get("findings"), list):
        probs.append("'findings' must be a list")
        return probs
    ids = set()
    if kind == "arch":
        cls = data.get("classes")
        if not isinstance(cls, list) or not cls:
            probs.append("'classes' must be a non-empty list")
            cls = []
        for i, c in enumerate(cls):
            if not isinstance(c, dict) or not c.get("id"):
                probs.append(f"classes[{i}]: 'id' missing")
                continue
            ids.add(c["id"])
            if c.get("layer") not in LAYERS:
                probs.append(f"classes[{i}] {c['id']}: layer must be one of {LAYERS}")
            if c.get("role") not in ("seed", "neighbour"):
                probs.append(f"classes[{i}] {c['id']}: role must be seed|neighbour")
        for i, e in enumerate(data.get("edges") or []):
            if e.get("from") not in ids or e.get("to") not in ids:
                probs.append(f"edges[{i}]: from/to must be class ids ({e.get('from')} -> {e.get('to')})")
            if e.get("kind") not in EDGE_KINDS:
                probs.append(f"edges[{i}]: kind must be one of {EDGE_KINDS}")
        for i, s in enumerate(data.get("sequence") or []):
            if not s.get("from") or not s.get("to") or not s.get("label"):
                probs.append(f"sequence[{i}]: from, to and label are required")
    else:
        for i, t in enumerate(data.get("tests") or []):
            if t.get("coverage") not in ("good", "partial", "none"):
                probs.append(f"tests[{i}]: coverage must be good|partial|none")
    for i, f in enumerate(data["findings"]):
        where = f"findings[{i}]"
        if f.get("kind") not in KINDS:
            probs.append(f"{where}: kind must be finding|question")
        if f.get("severity") not in SEVERITIES:
            probs.append(f"{where}: severity must be one of {SEVERITIES}")
        for k in ("rule", "file", "title", "issue", "why"):
            if not isinstance(f.get(k), str) or not f[k].strip():
                probs.append(f"{where}: '{k}' missing")
        if not isinstance(f.get("line"), int) or f["line"] < 1:
            probs.append(f"{where}: 'line' must be a positive integer")
        if isinstance(f.get("file"), str) and f["file"] and not os.path.exists(os.path.join(repo, f["file"])):
            probs.append(f"{where}: file '{f['file']}' does not exist under the repository root (use a repo-relative path)")
        if "|" in (f.get("title") or ""):
            probs.append(f"{where}: no '|' in title")
        if f.get("kind") == "finding" and not (f.get("fix") or "").strip():
            probs.append(f"{where}: a finding needs 'fix'")
        if f.get("kind") == "question":
            if not (f.get("question") or "").strip():
                probs.append(f"{where}: a question needs 'question'")
            opts = f.get("options")
            if not isinstance(opts, list) or not 2 <= len(opts) <= 4:
                probs.append(f"{where}: a question needs 2-4 'options'")
    return probs


# ------------------------------------------------------------------ merge

def load_all(work):
    scope = load_json(os.path.join(work, "scope.json"))
    if not scope:
        sys.exit(f"no scope.json in {work}")
    results, missing = {}, []
    for c in scope["clusters"]:
        n = c["cluster"]
        for kind in AGENTS:
            data = load_json(os.path.join(work, "results", f"{kind}-{n}.json"))
            if check_result(kind, data, n, scope["repo"]):
                missing.append(f"{kind}-{n}")
                continue
            results[(kind, n)] = data
    return scope, results, missing


def number(results):
    items = {"arch": [], "review": []}
    for (kind, n), data in results.items():
        for f in data.get("findings") or []:
            if f.get("severity") not in SEVERITIES or f.get("kind") not in KINDS:
                continue
            items[kind].append(dict(f, cluster=n, agent=AGENTS[kind]))
    out = []
    for kind, lst in items.items():
        lst.sort(key=lambda f: (SEV_RANK[f["severity"]], f.get("file") or "", f.get("line") or 0,
                                f.get("title") or ""))
        for i, f in enumerate(lst, 1):
            f["id"] = f"{PREFIX[kind]}{i}"
            out.append(f)
    return out


# ------------------------------------------------------------------ markdown helpers

def cell(s):
    return re.sub(r"\s+", " ", str(s or "")).replace("|", "\\|").strip()


def loc(f):
    return f"`{f.get('file')}:{f.get('line')}`"


def short_loc(f):
    return f"`{os.path.basename(f.get('file') or '')}:{f.get('line')}`"


def mm(s):
    """Text safe inside a quoted Mermaid label."""
    s = str(s or "")
    for a, b in ((";", "#59;"), ('"', "#quot;"), ("<", "#lt;"), (">", "#gt;"), ("|", "#124;")):
        s = s.replace(a, b)
    return re.sub(r"\s+", " ", s).strip()


def mm_seq(s):
    s = mm(s)
    return s if s else "…"


def block(text):
    return (text or "").strip()


# ------------------------------------------------------------------ diagrams

def dependency_diagram(data, flagged):
    classes = data.get("classes") or []
    if not classes:
        return ""
    node = {c["id"]: f"n{i}" for i, c in enumerate(classes)}
    lines = ["```mermaid", "flowchart LR"]
    by_layer = {}
    for c in classes:
        by_layer.setdefault(c.get("layer") if c.get("layer") in LAYERS else "other", []).append(c)
    for layer in LAYERS:
        if layer not in by_layer:
            continue
        lines.append(f'  subgraph L_{layer}["{mm(LAYER_LABEL[layer])}"]')
        for c in by_layer[layer]:
            lines.append(f'    {node[c["id"]]}["{mm(c["id"])}"]')
        lines.append("  end")
    edges = [e for e in (data.get("edges") or []) if e.get("from") in node and e.get("to") in node][:80]
    for e in edges:
        a, b, k = node[e["from"]], node[e["to"]], e.get("kind")
        label = mm(e.get("label") or k)
        if k in ("implements", "extends"):
            lines.append(f'  {a} -.->|"{label}"| {b}')
        elif k == "remote":
            lines.append(f'  {a} ==>|"{label}"| {b}')
        elif k == "event":
            lines.append(f'  {a} -.-o|"{label}"| {b}')
        else:
            lines.append(f'  {a} -->|"{label}"| {b}')
    lines.append("  classDef seed fill:#e8f0fe,stroke:#1a73e8,stroke-width:2px,color:#000")
    lines.append("  classDef neighbour fill:#f5f5f5,stroke:#9e9e9e,color:#000")
    lines.append("  classDef flagged stroke:#d93025,stroke-width:3px")
    seeds = [node[c["id"]] for c in classes if c.get("role") == "seed"]
    neigh = [node[c["id"]] for c in classes if c.get("role") != "seed"]
    if seeds:
        lines.append(f"  class {','.join(seeds)} seed")
    if neigh:
        lines.append(f"  class {','.join(neigh)} neighbour")
    fl = [node[c] for c in flagged if c in node]
    if fl:
        lines.append(f"  class {','.join(sorted(set(fl)))} flagged")
    lines.append("```")
    return "\n".join(lines)


def sequence_diagram(data):
    seq = data.get("sequence") or []
    if not seq:
        return ""
    names = []
    for s in seq:
        for k in ("from", "to"):
            if s.get(k) and s[k] not in names:
                names.append(s[k])
    alias = {n: f"P{i}" for i, n in enumerate(names)}
    lines = ["```mermaid", "sequenceDiagram"]
    for n in names:
        lines.append(f"  participant {alias[n]} as {mm_seq(n)}")
    for s in seq[:60]:
        if s.get("from") not in alias or s.get("to") not in alias:
            continue
        arrow = {"return": "-->>", "remote": "-)"}.get(s.get("kind"), "->>")
        lines.append(f"  {alias[s['from']]}{arrow}{alias[s['to']]}: {mm_seq(s.get('label'))}")
    lines.append("```")
    return "\n".join(lines)


def overview_diagram(scope):
    if len(scope["clusters"]) < 2:
        return ""
    lines = ["```mermaid", "flowchart LR"]
    for c in scope["clusters"]:
        pk = c["packages"]
        common = os.path.commonprefix([p + "." for p in pk]).rstrip(".") if pk else ""
        if "." in common and not all(p == common or p.startswith(common + ".") for p in pk):
            common = common.rsplit(".", 1)[0]
        label = f"Cluster {c['cluster']}<br/>{mm(common or '(default package)')}<br/>{c['files']} files"
        lines.append(f'  c{c["cluster"]}["{label}"]')
    for r in scope.get("cluster_refs") or []:
        lines.append(f'  c{r["from"]} <-->|"{r["count"]} refs"| c{r["to"]}')
    lines.append("```")
    return "\n".join(lines)


# ------------------------------------------------------------------ verdict

def verdict(items, answers, rejections):
    crit, open_q, other = 0, 0, 0
    for f in items:
        if f["id"] in rejections:
            continue
        if f["kind"] == "question":
            a = answers.get(f["id"])
            if not a:
                open_q += 1
            elif a.get("change"):
                if f["severity"] == "CRITICAL":
                    crit += 1
                else:
                    other += 1
            continue
        if f["severity"] == "CRITICAL":
            crit += 1
        else:
            other += 1
    if crit:
        return "CRITICAL ISSUES", f"{crit} critical item(s) to fix"
    if open_q:
        return "NEEDS DISCUSSION", f"{open_q} question(s) left open"
    if other:
        return "IMPROVEMENTS SUGGESTED", f"{other} warning / suggestion item(s)"
    return "HEALTHY", "nothing to report"


# ------------------------------------------------------------------ report

def item_md(f, answers, rejections):
    icon = SEV_ICON[f["severity"]]
    out = [f"#### {f['id']} {icon} {f['severity']} `{f['rule']}` - {f['title']}", "",
           f"{loc(f)} · cluster {f['cluster']} · {f['agent']}" +
           (f" · classes: {', '.join('`' + c + '`' for c in f.get('classes') or [])}" if f.get("classes") else ""),
           ""]
    if f["id"] in rejections:
        r = rejections[f["id"]]
        out += [f"> **Rejected:** {r.get('reason', '')} _(recorded in: {r.get('recorded_in', 'not recorded')})_", ""]
    out += ["**Issue**", "", block(f.get("issue")), "", "**Why it matters**", "", block(f.get("why")), ""]
    if f["kind"] == "question":
        out += ["**Question**", "", block(f.get("question")), ""]
        for o in f.get("options") or []:
            out.append(f"- {o}")
        out.append("")
        a = answers.get(f["id"])
        if a:
            out += [f"> **Answer:** {a.get('answer', '')}" + (f" - {a['note']}" if a.get("note") else "") +
                    (" _(means a code change)_" if a.get("change") else ""), ""]
        else:
            out += ["> **Answer:** _open_", ""]
        if f.get("fix"):
            out += ["**Recommended option in code**", "", block(f.get("fix")), ""]
    else:
        out += ["**Fix**", "", block(f.get("fix")), ""]
    return out


def render(work):
    scope, results, missing = load_all(work)
    items = number(results)
    answers = load_json(os.path.join(work, "answers.json"), {}) or {}
    rejections = load_json(os.path.join(work, "rejections.json"), {}) or {}
    v, why = verdict(items, answers, rejections)
    if missing and v != "CRITICAL ISSUES":
        v, why = "INCOMPLETE", "one or more review results are missing or invalid"
    live = [f for f in items if f["id"] not in rejections]

    md = [f"# Code analysis: {scope['scope']} `{scope['label']}`", "",
          f"- **Repository:** `{scope['repo']}`",
          f"- **Scope:** {scope['scope']} `{', '.join(scope['target']) or scope['label']}`" +
          (f", method `{scope['method']}`" if scope.get("method") else "") +
          (f", use case: {scope['use_case']}" if scope.get("use_case") else ""),
          f"- **Size:** {scope['files']} files, {scope['lines']} lines, {len(scope['modules'])} module(s), "
          f"{len(scope['clusters'])} cluster(s)",
          f"- **Generated:** {datetime.datetime.now().strftime('%Y-%m-%d %H:%M')}",
          f"- **Rules:** generic `{scope['rules']}`" +
          (", overridden by project rules: " + ", ".join(f"`{r['path']}`" for r in scope["project_rules"])
           if scope.get("project_rules") else ""), ""]
    md += [f"## Verdict: **{v}**", "", why + ".", ""]
    if missing:
        md += [f"> ⚠️ Missing or invalid agent results: {', '.join(missing)} - their part is not in this report.", ""]

    # counts
    md += ["| | 🔴 Critical | 🟠 Warning | 🔵 Suggestion | ❓ Questions | Rejected |", "|---|---|---|---|---|---|"]
    for kind, label in (("arch", "Architecture (D)"), ("review", "Code review (F)")):
        ks = [f for f in items if f["agent"] == AGENTS[kind]]
        row = [label]
        for s in SEVERITIES:
            row.append(str(sum(1 for f in ks if f["kind"] == "finding" and f["severity"] == s
                               and f["id"] not in rejections)))
        row.append(str(sum(1 for f in ks if f["kind"] == "question" and f["id"] not in rejections)))
        row.append(str(sum(1 for f in ks if f["id"] in rejections)))
        md.append("| " + " | ".join(row) + " |")
    md.append("")

    ov = overview_diagram(scope)
    if ov:
        md += ["## Clusters overview", "", ov, ""]

    if items:
        md += ["## All items", "", "| ID | Severity | Rule | Title | Place | State |", "|---|---|---|---|---|---|"]
        for f in sorted(items, key=lambda f: (SEV_RANK[f["severity"]], f["id"][0], int(f["id"][1:]))):
            state = "rejected" if f["id"] in rejections else (
                ("answered" if f["id"] in answers else "open question") if f["kind"] == "question" else "")
            md.append(f"| [{f['id']}](#{f['id'].lower()}) | {SEV_ICON[f['severity']]} {f['severity']} | "
                      f"`{cell(f['rule'])}` | {cell(f['title'])} | {short_loc(f)} | {state} |")
        md.append("")

    for kind, title in (("arch", "Architecture and design (D items)"), ("review", "Code review (F items)")):
        ks = [f for f in items if f["agent"] == AGENTS[kind]]
        md += [f"## {title}", ""]
        if not ks:
            md += ["_No items._", ""]
        for f in ks:
            md.append(f'<a id="{f["id"].lower()}"></a>')
            md.append("")
            md += item_md(f, answers, rejections)

    md += ["## Clusters", ""]
    for c in scope["clusters"]:
        n = c["cluster"]
        arch, rev = results.get(("arch", n)), results.get(("review", n))
        md += [f"### Cluster {n} - {c['files']} files, {c['lines']} lines", "",
               "Packages: " + ", ".join(f"`{p}`" for p in c["packages"]), ""]
        if arch:
            md += ["**Design:** " + block(arch.get("summary")), ""]
        if rev:
            md += ["**Code:** " + block(rev.get("summary")), ""]
        strengths = (arch or {}).get("strengths", []) + (rev or {}).get("strengths", [])
        if strengths:
            md += ["**Strengths**", ""] + [f"- {s}" for s in strengths] + [""]
        if arch:
            flagged = {cl for f in live if f["cluster"] == n for cl in (f.get("classes") or [])}
            d = dependency_diagram(arch, flagged)
            if d:
                md += ["**Dependencies** (blue = cluster classes, grey = followed neighbours, red border = has items; "
                       "dotted = implements / extends / event, thick = remote)", "", d, ""]
            s = sequence_diagram(arch)
            if s:
                md += ["**Call sequence**", "", s, ""]
        if rev and rev.get("tests"):
            md += ["**Tests**", "", "| Class | Test | Coverage | Note |", "|---|---|---|---|"]
            icon = {"good": "✅ good", "partial": "🟡 partial", "none": "❌ none"}
            for t in rev["tests"]:
                md.append(f"| `{cell(t.get('class'))}` | {('`' + cell(os.path.basename(t['test'])) + '`') if t.get('test') else '-'} | "
                          f"{icon.get(t.get('coverage'), cell(t.get('coverage')))} | {cell(t.get('note'))} |")
            md.append("")
        if arch and arch.get("classes"):
            md += ["<details><summary>Analysed classes</summary>", "", "| Class | Layer | Role | Path |",
                   "|---|---|---|---|"]
            for cl in sorted(arch["classes"], key=lambda x: (x.get("role") != "seed", LAYERS.index(x.get("layer"))
                                                              if x.get("layer") in LAYERS else 99, x["id"])):
                md.append(f"| `{cell(cl['id'])}` | {cell(cl.get('layer'))} | {cell(cl.get('role'))} | "
                          f"`{cell(cl.get('path'))}` |")
            md += ["", "</details>", ""]
        if arch and arch.get("not_followed"):
            md += ["<details><summary>Connections not followed</summary>", ""]
            md += [f"- `{x.get('class')}` - {x.get('reason', '')}" for x in arch["not_followed"]]
            md += ["", "</details>", ""]

    write(os.path.join(work, "report.md"), "\n".join(md).rstrip() + "\n")
    with open(os.path.join(work, "findings.json"), "w", encoding="utf-8") as fh:
        json.dump({"verdict": v, "items": items, "answers": answers, "rejections": rejections,
                   "missing": missing}, fh, indent=2, ensure_ascii=False)

    # terminal summary
    print(f"Verdict: {v} ({why})")
    for kind in ("arch", "review"):
        ks = [f for f in items if f["agent"] == AGENTS[kind]]
        print(f"{AGENTS[kind]}: " + ", ".join(
            f"{sum(1 for f in ks if f['kind'] == 'finding' and f['severity'] == s)} {s.lower()}" for s in SEVERITIES) +
            f", {sum(1 for f in ks if f['kind'] == 'question')} questions")
    for f in sorted(items, key=lambda f: (SEV_RANK[f["severity"]], f["id"][0], int(f["id"][1:]))):
        tag = " [rejected]" if f["id"] in rejections else (" [question]" if f["kind"] == "question" else "")
        print(f"{f['id']} {f['severity']} {f['rule']} - {f['title']} ({os.path.basename(f['file'])}:{f['line']}){tag}")
    if missing:
        print("MISSING: " + ", ".join(missing))
    print(f"Report: {os.path.join(work, 'report.md').replace(os.sep, '/')}")


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    work = os.path.abspath(sys.argv[1])
    opt = sys.argv[2] if len(sys.argv) > 2 else None
    if opt == "--check":
        scope = load_json(os.path.join(work, "scope.json"))
        if not scope:
            sys.exit(f"no scope.json in {work}")
        bad = False
        for c in scope["clusters"]:
            n = c["cluster"]
            for kind in AGENTS:
                probs = check_result(kind, load_json(os.path.join(work, "results", f"{kind}-{n}.json")), n,
                                     scope["repo"])
                if probs:
                    bad = True
                    print(f"{kind}-{n}:")
                    for p in probs:
                        print(f"  - {p}")
        print("FAIL" if bad else "OK")
        sys.exit(1 if bad else 0)
    if opt == "--questions":
        scope, results, _ = load_all(work)
        answers = load_json(os.path.join(work, "answers.json"), {}) or {}
        qs = [{"id": f["id"], "severity": f["severity"], "rule": f["rule"], "title": f["title"],
               "place": f"{f['file']}:{f['line']}", "issue": f.get("issue"), "question": f.get("question"),
               "options": f.get("options")} for f in number(results)
              if f["kind"] == "question" and f["id"] not in answers]
        print(json.dumps(qs, indent=2, ensure_ascii=False))
        return
    render(work)


if __name__ == "__main__":
    main()
