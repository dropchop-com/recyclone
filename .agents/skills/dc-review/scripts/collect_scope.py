#!/usr/bin/env python3
"""collect_scope.py - resolve what dc-review analyses and split it into clusters (one pair of agents each).

Usage (run from the repository, or pass --repo; `<python> -I collect_scope.py ...`):
  collect_scope.py --target T [--scope package|class|module|repo] [--work W] [options]

  --scope package (default)  T = package name (`com.x.y`), a package suffix (`x.y`) or a source directory.
                             Subpackages are included unless --no-subpackages.
  --scope class              T = simple class name, FQN or file path; repeat --target for several start classes.
                             --method / --use-case focus the analysis.
  --scope module             T = build module directory (path or directory name) containing pom.xml /
                             build.gradle(.kts); its nested modules are included.
  --scope repo               T is ignored (may be omitted): every production source of the repository.

Options:
  --work DIR            work directory (default: <system temp>/dc-review/<scope>-<label>-<timestamp>; printed)
  --repo DIR            repository root (default: git top level of the current directory)
  --method NAME         method of the start class (class scope)
  --use-case TEXT       use case / question to focus on (passed to every agent)
  --max-classes N       cap on connected classes an architect agent adds per cluster (default 40)
  --cluster-size N      target number of source files per cluster (default 15)
  --max-agents N        maximum number of clusters (default 6); more files than fit -> exit 4 (TOO_BIG)
  --include-tests       also analyse test sources (default: production code only)

Exit codes: 0 ok; 2 NOT_FOUND / AMBIGUOUS (candidates in W/candidates.json); 3 NOTHING_TO_ANALYSE;
4 TOO_BIG (summary printed; narrow the target or raise --max-agents / --cluster-size).

Writes W/scope.json and W/clusters/cluster-<n>.json. Agents write W/results/arch-<n>.json and
W/results/review-<n>.json. Read-only on the repository.
"""
import argparse
import datetime
import json
import os
import re
import subprocess
import sys

sys.dont_write_bytecode = True
for _s in (sys.stdout, sys.stderr):
    try:
        _s.reconfigure(encoding="utf-8", errors="replace")
    except (AttributeError, ValueError):
        pass

DC_HOME = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # the installed core directory
TOOL_DIRS = (".agents/", ".claude/", ".qwen/", ".gemini/", ".codex/", ".cursor/", ".dc-analysis/", ".github/")
SRC_EXT = (".java", ".kt")
SKIP_PARTS = ("/target/", "/build/", "/out/", "/node_modules/", "/.gradle/", "/.idea/", "/generated/",
              "/generated-sources/")
BUILD_FILES = ("pom.xml", "build.gradle", "build.gradle.kts")
PACKAGE_RE = re.compile(r"^\s*package\s+([\w.`]+)", re.M)
TYPE_RE = re.compile(r"^\s*(?:@\w+(?:\([^)]*\))?\s+)*(?:(?:public|private|protected|internal|abstract|final|open|"
                     r"sealed|data|enum|inner|static|annotation|value|fun)\s+)*"
                     r"(?:class|interface|enum|object|record|@interface)\s+([A-Z]\w*)", re.M)
IDENT_RE = re.compile(r"\b[A-Z][A-Za-z0-9_]*\b")
METHOD_RE_T = r"(?:\bfun\s+(?:<[^>]*>\s*)?(?:[\w.]+\.)?{m}\s*\(|[\w<>\[\],.? ]+\s+{m}\s*\()"


# ------------------------------------------------------------------ helpers

def rel(p):
    return p.replace(os.sep, "/")


def git(root, *args, check=True):
    r = subprocess.run(["git", "-C", root, *args], capture_output=True, text=True, encoding="utf-8",
                       errors="replace")
    if check and r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)}: {r.stderr.strip()}")
    return r.stdout if r.returncode == 0 else ""


def repo_root(arg):
    if arg:
        return os.path.abspath(arg)
    out = git(os.getcwd(), "rev-parse", "--show-toplevel", check=False).strip()
    return os.path.abspath(out) if out else os.getcwd()


def read(root, path, limit=None):
    try:
        with open(os.path.join(root, path), encoding="utf-8", errors="replace") as fh:
            return fh.read(limit) if limit else fh.read()
    except OSError:
        return ""


def is_test(path):
    p = "/" + path
    return "/src/test/" in p or "/src/it/" in p or "/src/integrationTest/" in p or "/test/" in p.split("/src/")[0]


def all_sources(root, include_tests):
    out = git(root, "ls-files", "--cached", "--others", "--exclude-standard", "--", "*.java", "*.kt", check=False)
    if out:
        paths = [p for p in out.split("\n") if p]
    else:  # not a git repository
        paths = []
        for d, dirs, files in os.walk(root):
            dirs[:] = [x for x in dirs if not x.startswith(".") and x not in ("target", "build", "out", "node_modules")]
            paths += [rel(os.path.relpath(os.path.join(d, f), root)) for f in files if f.endswith(SRC_EXT)]
    res = []
    for p in paths:
        pp = "/" + p
        if p.startswith(TOOL_DIRS) or any(s in pp for s in SKIP_PARTS):
            continue
        if is_test(p) and not include_tests:
            continue
        res.append(p)
    return sorted(res)


def module_of(root, path, cache={}):
    d = os.path.dirname(path)
    start = d
    while True:
        if d in cache:
            res = cache[d]
            break
        if any(os.path.exists(os.path.join(root, d, b)) for b in BUILD_FILES):
            res = d or "."
            break
        if not d:
            res = "."
            break
        d = os.path.dirname(d)
    cache[start] = res
    return res


def source_info(root, path):
    text = read(root, path)
    m = PACKAGE_RE.search(text)
    pkg = m.group(1).replace("`", "") if m else ""
    classes = []
    for c in TYPE_RE.findall(text):
        if c not in classes:
            classes.append(c)
    if not classes:
        classes = [os.path.splitext(os.path.basename(path))[0]]
    return text, pkg, classes


def package_from_path(path):
    """Best-effort package of a source file from its directory (src/main/java/a/b/C.java -> a.b)."""
    d = os.path.dirname("/" + path)
    for marker in ("/java/", "/kotlin/"):
        if marker in d + "/":
            return (d + "/").split(marker, 1)[1].strip("/").replace("/", ".")
    return ""


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, indent=2, ensure_ascii=False)


def fail(work, code, label, message, candidates=None):
    if candidates is not None:
        write_json(os.path.join(work, "candidates.json"), {"status": label, "message": message,
                                                           "candidates": candidates})
    print(f"{label}: {message}")
    if candidates:
        for c in candidates[:15]:
            print(f"  - {c}")
    sys.exit(code)


# ------------------------------------------------------------------ target resolution

def resolve_package(root, sources, target, subpackages):
    t = target.strip().strip("/").replace("\\", "/")
    if os.path.isdir(os.path.join(root, t)):  # a directory
        prefix = t + "/"
        files = [p for p in sources if p.startswith(prefix) and (subpackages or "/" not in p[len(prefix):])]
        return files, None
    t = t.replace("/", ".")
    by_pkg = {}
    # fast path: directory layout matches the package
    seg = "/" + t.replace(".", "/") + "/"
    for p in sources:
        if seg in "/" + os.path.dirname(p) + "/":
            by_pkg.setdefault(package_from_path(p), []).append(p)
    if not by_pkg:  # Kotlin files whose directories do not follow the package: read the package declarations
        for p in sources:
            m = PACKAGE_RE.search(read(root, p, 4000))
            pkg = m.group(1).replace("`", "") if m else ""
            if pkg and (pkg == t or pkg.endswith("." + t) or (subpackages and ("." + t + ".") in ("." + pkg + "."))):
                by_pkg.setdefault(pkg, []).append(p)
    roots = sorted({k for k in by_pkg if k == t or k.endswith("." + t)})
    if not roots:  # target is a middle segment only
        roots = sorted({k.split("." + t + ".")[0] + "." + t if ("." + t + ".") in ("." + k + ".") else k
                        for k in by_pkg if ("." + t + ".") in ("." + k + ".")})
        roots = [r.lstrip(".") for r in roots]
    if len(roots) > 1:
        return None, roots
    if not roots:
        return [], None
    r = roots[0]
    files = []
    for k, ps in by_pkg.items():
        if k == r or (subpackages and k.startswith(r + ".")):
            files += ps
    return sorted(set(files)), None


def resolve_class(root, sources, name):
    name = name.strip().replace("\\", "/")
    if os.path.isfile(os.path.join(root, name)):
        return [rel(name)]
    if "/" in name:
        return [p for p in sources if p.endswith(name)]
    if "." in name and not name.endswith(SRC_EXT):
        parts = name.split(".")
        for k in range(len(parts), 0, -1):  # a.b.Outer.Inner -> a/b/Outer/Inner, a/b/Outer, ...
            head = parts[:k]
            if len(head) == 1:
                hits = [p for p in sources if os.path.splitext(os.path.basename(p))[0] == head[0]]
            else:
                hits = [p for p in sources if os.path.splitext(p)[0].endswith("/" + "/".join(head))]
            if hits and head[-1][:1].isupper():
                return hits
        name = parts[-1]
    base = os.path.splitext(name)[0]
    hits = [p for p in sources if os.path.splitext(os.path.basename(p))[0] == base]
    if not hits:  # declared in a file with another name (Kotlin, inner classes)
        out = git(root, "grep", "--untracked", "-l", "-E",
                  rf"(^|[^A-Za-z0-9_])(class|interface|enum|object|record)[[:space:]]+{re.escape(base)}"
                  rf"([^A-Za-z0-9_]|$)", "--", "*.java", "*.kt", check=False)
        found = set(p for p in out.split("\n") if p)
        hits = [p for p in sources if p in found]
    return hits


def resolve_module(root, sources, target):
    t = target.strip().strip("/").replace("\\", "/")
    if os.path.isdir(os.path.join(root, t)) and any(os.path.exists(os.path.join(root, t, b)) for b in BUILD_FILES):
        mods = [t]
    else:
        mods = sorted({module_of(root, p) for p in sources})
        cand = set()
        for m in mods:
            d = m
            while d and d != ".":  # parents of modules too (aggregators)
                if os.path.basename(d) == t or d.endswith("/" + t):
                    cand.add(d)
                d = os.path.dirname(d)
        mods = sorted(cand)
    if len(mods) > 1:
        return None, mods
    if not mods:
        return [], None
    prefix = mods[0] + "/"
    return [p for p in sources if p.startswith(prefix)], None


def method_spans(text, method):
    """Line numbers where `method` is declared (rough; good enough to point the agent)."""
    if not method:
        return []
    rx = re.compile(METHOD_RE_T.format(m=re.escape(method)))
    return [
        i + 1
        for i, line in enumerate(text.splitlines())
        if not line.lstrip().startswith(("//", "*"))
        and any(not re.search(r"\breturn\s+", match.group()) for match in rx.finditer(line))
    ]


# ------------------------------------------------------------------ clustering

class DSU:
    def __init__(self, n):
        self.p = list(range(n))

    def find(self, x):
        while self.p[x] != x:
            self.p[x] = self.p[self.p[x]]
            x = self.p[x]
        return x

    def union(self, a, b):
        a, b = self.find(a), self.find(b)
        if a != b:
            self.p[b] = a


def references(texts, files):
    """Pairs (i, j): file i mentions a class declared in file j."""
    owner = {}
    for j, f in enumerate(files):
        for c in f["classes"]:
            owner.setdefault(c, set()).add(j)
    # names declared in several files (e.g. Kotlin inner `Default`, `Companion`) say nothing about references
    owner = {c: js for c, js in owner.items() if len(js) == 1}
    pairs = set()
    for i, text in enumerate(texts):
        for ident in set(IDENT_RE.findall(text)):
            for j in owner.get(ident, ()):
                if j != i:
                    pairs.add((i, j))
    return pairs


def group_key(f):
    return (f["module"], f["package"])


def cluster(files, pairs, size):
    """Group by (module, package), keep referencing groups together, pack to ~size files per cluster."""
    n = len(files)
    if n <= size:
        return [list(range(n))] if n else []
    groups = {}
    for i, f in enumerate(files):
        groups.setdefault(group_key(f), []).append(i)
    keys = sorted(groups)
    kidx = {k: g for g, k in enumerate(keys)}
    # how strongly groups reference each other
    weight = {}
    for i, j in pairs:
        a, b = kidx[group_key(files[i])], kidx[group_key(files[j])]
        if a != b:
            key = (min(a, b), max(a, b))
            weight[key] = weight.get(key, 0) + 1
    chunks = []
    for k in keys:  # split oversized groups
        items = groups[k]
        while len(items) > size:
            chunks.append(items[:size])
            items = items[size:]
        if items:
            chunks.append(items)
    # greedy merge: strongest-linked pairs first, then neighbours in package order, while they fit
    def gid(chunk):
        return kidx[group_key(files[chunk[0]])]
    merged = [list(c) for c in chunks]
    changed = True
    while changed:
        changed = False
        best = None
        for a in range(len(merged)):
            for b in range(a + 1, len(merged)):
                if len(merged[a]) + len(merged[b]) > size:
                    continue
                ga, gb = gid(merged[a]), gid(merged[b])
                w = weight.get((min(ga, gb), max(ga, gb)), 0)
                if w and (best is None or w > best[0]):
                    best = (w, a, b)
        if best:
            _, a, b = best
            merged[a] += merged[b]
            del merged[b]
            changed = True
    merged.sort(key=lambda c: files[c[0]]["path"])
    packed = []
    for c in merged:
        if packed and len(packed[-1]) + len(c) <= size:
            packed[-1] += c
        else:
            packed.append(list(c))
    return [sorted(c, key=lambda i: files[i]["path"]) for c in packed]


# ------------------------------------------------------------------ project rules discovery

def project_rules(root, modules):
    """Project files whose rules override the generic ones (only those that exist)."""
    found = []
    seen = set()

    def add(p, why):
        path = os.path.realpath(os.path.join(root, p))
        if os.path.commonpath((root, path)) == root and path not in seen and os.path.isfile(path):
            found.append({"path": rel(os.path.relpath(path, root)), "why": why})
            seen.add(path)

    def add_dir(d, why, exts=(".md", ".mdc")):
        full = os.path.join(root, d)
        if os.path.isdir(full):
            for f in sorted(os.listdir(full)):
                if f.endswith(exts):
                    add(f"{d}/{f}", why)

    add(".dc-analysis/rules.md", "team rules for dc-analysis (highest priority)")
    for name in (".agents/AGENTS.md", "AGENTS.md", "CLAUDE.md", ".claude/CLAUDE.md", "QWEN.md", "GEMINI.md",
                 ".github/copilot-instructions.md", "CONVENTIONS.md", "CONTRIBUTING.md", "ARCHITECTURE.md",
                 "docs/ARCHITECTURE.md", "docs/architecture.md"):
        add(name, "project instructions / conventions")
    for d in (".claude/shared", ".claude/rules", ".cursor/rules", ".github/instructions"):
        add_dir(d, "project rules")
    for tool in (".agents", ".claude", ".qwen", ".codex", ".gemini"):
        for sk in ("navigating", "coding", "testing"):
            add(f"{tool}/skills/{sk}/SKILL.md", f"project skill: {sk}")
    mem = os.path.join(root, ".claude", "agent-memory")
    if os.path.isdir(mem):
        for a in sorted(os.listdir(mem)):
            add(f".claude/agent-memory/{a}/MEMORY.md", "recorded reviewer exceptions / project facts (index)")
    for m in sorted(modules):  # module-level instructions, up the tree
        d = m
        while d and d != ".":
            for name in (".agents/AGENTS.md", "AGENTS.md", "CLAUDE.md", "QWEN.md", "GEMINI.md"):
                add(f"{d}/{name}", "module instructions")
            d = os.path.dirname(d)
    return found


def repo_name(root):
    url = git(root, "remote", "get-url", "origin", check=False).strip()
    name = re.sub(r"\.git$", "", url.rstrip("/").split("/")[-1].split(":")[-1]) if url else os.path.basename(root)
    return re.sub(r"[^\w.-]", "_", name) or "repo"


def exceptions_files(root):
    """Accepted exceptions: the team file in the repository first, then the user's personal file."""
    team = os.path.join(root, ".dc-analysis", "exceptions.md")
    personal = os.path.join(os.path.expanduser("~"), ".dc-analysis", "exceptions", f"{repo_name(root)}.md")  # ~/.dc-analysis/exceptions by default
    return [{"kind": "team", "path": rel(team), "exists": os.path.isfile(team)},
            {"kind": "personal", "path": rel(personal), "exists": os.path.isfile(personal)}]


# ------------------------------------------------------------------ main

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--work")
    ap.add_argument("--scope", choices=["package", "class", "module", "repo"], default="package")
    ap.add_argument("--target", action="append", default=[])
    ap.add_argument("--repo")
    ap.add_argument("--method")
    ap.add_argument("--use-case")
    ap.add_argument("--max-classes", type=int, default=40)
    ap.add_argument("--cluster-size", type=int, default=15)
    ap.add_argument("--max-agents", type=int, default=6)
    ap.add_argument("--no-subpackages", action="store_true")
    ap.add_argument("--include-tests", action="store_true")
    a = ap.parse_args()

    root = os.path.realpath(repo_root(a.repo))
    if a.work:
        work = os.path.abspath(a.work)
    else:
        import tempfile
        lbl = (a.target[-1] if a.target and a.scope != "repo" else os.path.basename(root)).rstrip("/\\")
        lbl = re.sub(r"[^\w.-]+", "_", lbl.split("/")[-1].split("\\")[-1])[-60:] or "target"
        work = tempfile.mkdtemp(prefix=f"dc-review-{a.scope}-{lbl}-")
    os.makedirs(work, exist_ok=True)
    sources = all_sources(root, a.include_tests)

    if a.scope != "repo" and not a.target:
        fail(work, 2, "NOT_FOUND", f"--target is required for --scope {a.scope}", [])

    seeds = []
    if a.scope == "package":
        files, amb = resolve_package(root, sources, a.target[0], not a.no_subpackages)
        if amb:
            fail(work, 2, "AMBIGUOUS", f"package '{a.target[0]}' matches several packages", amb)
        seeds = files
    elif a.scope == "class":
        for t in a.target:
            hits = resolve_class(root, sources, t)
            if not hits:
                fail(work, 2, "NOT_FOUND", f"class '{t}' not found", [])
            if len(hits) > 1:
                fail(work, 2, "AMBIGUOUS", f"class '{t}' matches several files",
                     [f"{module_of(root, h)} - {h}" for h in hits])
            seeds += [h for h in hits if h not in seeds]
    elif a.scope == "module":
        files, amb = resolve_module(root, sources, a.target[0])
        if amb:
            fail(work, 2, "AMBIGUOUS", f"module '{a.target[0]}' matches several modules", amb)
        seeds = files
    else:
        seeds = list(sources)

    if not seeds:
        if a.scope == "class":
            fail(work, 2, "NOT_FOUND", "nothing resolved", [])
        print(f"NOTHING_TO_ANALYSE: no {'test or ' if a.include_tests else ''}production Java/Kotlin sources "
              f"found for {a.scope} '{', '.join(a.target) or root}'")
        sys.exit(3 if a.scope == "repo" or a.target else 2)

    size = max(1, a.cluster_size)
    needed = -(-len(seeds) // size)
    if a.scope != "class" and needed > a.max_agents:  # cheap check before reading thousands of files
        pk, mods = {}, set()
        for p in seeds:
            k = package_from_path(p) or os.path.dirname(p)
            pk[k] = pk.get(k, 0) + 1
            mods.add(module_of(root, p))
        print(f"TOO_BIG: {len(seeds)} files in {len(mods)} module(s) need at least {needed} clusters of ~{size} "
              f"files; the cap is {a.max_agents} clusters ({2 * a.max_agents} review passes).")
        print("Largest packages:")
        for k, v in sorted(pk.items(), key=lambda kv: -kv[1])[:10]:
            print(f"  {v:5d}  {k}")
        write_json(os.path.join(work, "too_big.json"), {"files": len(seeds), "clusters_needed": needed,
                                                        "packages": pk, "modules": sorted(mods)})
        sys.exit(4)

    files, texts = [], []
    for p in seeds:
        text, pkg, classes = source_info(root, p)
        f = {"path": p, "kind": "kotlin" if p.endswith(".kt") else "java", "module": module_of(root, p),
             "package": pkg or package_from_path(p), "classes": classes,
             "lines": text.count("\n") + 1, "test": is_test(p)}
        if a.scope == "class" and a.method:
            f["method_lines"] = method_spans(text, a.method)
        files.append(f)
        texts.append(text)

    warnings = []
    if a.scope == "class" and a.method and not any(f.get("method_lines") for f in files):
        names = sorted({m for t in texts for m in re.findall(r"(?:\bfun\s+|\s)(\w+)\s*\(", t)
                        if m[:1].islower() and m not in ("if", "for", "while", "switch", "catch", "return")})
        import difflib
        close = difflib.get_close_matches(a.method, names, n=6, cutoff=0.5)
        warnings.append(f"WARNING: no method named '{a.method}' in the start class(es); closest: {', '.join(close)}")

    if a.scope == "class":
        groups = [list(range(len(files)))]
        pairs = set()
    else:
        pairs = references(texts, files)
        groups = cluster(files, pairs, size)

    modules = sorted({f["module"] for f in files})
    total_lines = sum(f["lines"] for f in files)
    if len(groups) > a.max_agents:
        print(f"TOO_BIG: {len(files)} files ({total_lines} lines) in {len(modules)} module(s) need {len(groups)} "
              f"clusters of ~{size} files; the cap is {a.max_agents} clusters ({2 * a.max_agents} review passes).")
        pk = {}
        for f in files:
            pk[f["package"]] = pk.get(f["package"], 0) + 1
        print("Largest packages:")
        for k, v in sorted(pk.items(), key=lambda kv: -kv[1])[:10]:
            print(f"  {v:5d}  {k}")
        write_json(os.path.join(work, "too_big.json"), {"files": len(files), "clusters_needed": len(groups),
                                                        "packages": pk, "modules": modules})
        sys.exit(4)

    rules = project_rules(root, modules)
    exc = exceptions_files(root)
    py = rel(sys.executable or "python3")
    cluster_of = {}
    for n, g in enumerate(groups, 1):
        for i in g:
            cluster_of[i] = n
    rel_refs = {}
    for i, j in pairs:
        ci, cj = cluster_of[i], cluster_of[j]
        if ci != cj:
            rel_refs.setdefault(ci, {}).setdefault(cj, set()).add((files[i]["path"], files[j]["path"]))

    label = (a.target[0] if a.target else os.path.basename(root)) if a.scope != "repo" else os.path.basename(root)
    scope = {"scope": a.scope, "target": a.target, "label": label, "repo": rel(root), "method": a.method,
             "use_case": a.use_case, "max_classes": a.max_classes, "generated": datetime.datetime.now().isoformat(
                 timespec="seconds"), "dc_home": rel(DC_HOME), "python": py, "work_dir": rel(work),
             "rules": rel(os.path.join(DC_HOME, "rules.md")), "project_rules": rules, "exceptions_files": exc,
             "include_tests": a.include_tests, "files": len(files), "lines": total_lines, "modules": modules,
             "clusters": [], "cluster_refs": []}
    for n, g in enumerate(groups, 1):
        cfiles = [files[i] for i in g]
        ctx = {"cluster": n, "clusters_total": len(groups), "scope": a.scope, "target": a.target, "repo": rel(root),
               "method": a.method, "use_case": a.use_case, "max_classes": a.max_classes, "files": cfiles,
               "related_clusters": [{"cluster": m, "refs": sorted([list(x) for x in v])[:30]}
                                    for m, v in sorted(rel_refs.get(n, {}).items())],
               "rules": scope["rules"], "project_rules": rules, "exceptions_files": exc,
               "role_instructions": {"architect": rel(os.path.join(DC_HOME, "roles", "architect.md")),
                                     "reviewer": rel(os.path.join(DC_HOME, "roles", "reviewer.md"))},
               "result_files": {"architect": rel(os.path.join(work, "results", f"arch-{n}.json")),
                                "reviewer": rel(os.path.join(work, "results", f"review-{n}.json"))},
               "work_dir": rel(work)}
        write_json(os.path.join(work, "clusters", f"cluster-{n}.json"), ctx)
        mods = sorted({f["module"] for f in cfiles})
        pkgs = sorted({f["package"] for f in cfiles})
        scope["clusters"].append({"cluster": n, "files": len(cfiles), "lines": sum(f["lines"] for f in cfiles),
                                  "modules": mods, "packages": pkgs})
    undirected = {}
    for ci, d in rel_refs.items():
        for cj, v in d.items():
            key = (min(ci, cj), max(ci, cj))
            undirected[key] = undirected.get(key, 0) + len(v)
    scope["cluster_refs"] = [{"from": a_, "to": b_, "count": c_} for (a_, b_), c_ in sorted(undirected.items())]
    os.makedirs(os.path.join(work, "results"), exist_ok=True)
    write_json(os.path.join(work, "scope.json"), scope)

    for w in warnings:
        print(w)
    print(f"Scope: {a.scope} '{label}' - {len(files)} files, {total_lines} lines, {len(modules)} module(s), "
          f"{len(groups)} cluster(s) -> {2 * len(groups)} review passes")
    for c in scope["clusters"]:
        pk = c["packages"]
        print(f"  cluster {c['cluster']}: {c['files']} files, {c['lines']} lines - "
              f"{pk[0] if len(pk) == 1 else f'{len(pk)} packages ({pk[0]} ...)'}")
    print(f"Project rules found: {len(rules)}" + (" - " + ", ".join(r['path'] for r in rules[:8]) if rules else ""))
    print(f"Work dir: {rel(work)}")


if __name__ == "__main__":
    main()
