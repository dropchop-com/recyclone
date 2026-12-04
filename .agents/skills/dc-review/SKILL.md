---
name: dc-review
description: Review existing Java or Kotlin code for correctness and architecture across a package, class, method flow, Maven or Gradle module, or repository. Use for a read-only review of the current code with project-specific rules, evidence-backed findings, and a Markdown report with Mermaid diagrams. Diff and pull request reviews are outside this workflow.
---

# dc-review

Review the code as it exists on disk. Keep source, Git state, and external services untouched. Use static inspection and write results to the collector's temporary work directory. Project rules override the bundled catalogue. Read accepted exceptions before reporting findings.

## Scope

Translate the request into collector arguments. Packages and source directories are the default. Use `--scope class` for class names or paths and add `--method` or `--use-case` when the user gives a flow. Use `--scope module` for build modules and `--scope repo` for a whole repository. Ask for the target if it is missing or ambiguous.

Run [scripts/collect_scope.py](scripts/collect_scope.py) with Python 3.8+ and Git. Resolve the script relative to this skill. For example:

```bash
python3 -I "/path/to/dc-review/scripts/collect_scope.py" --scope package --target com.acme.billing
```

Add `--repo` for an explicitly selected checkout, `--no-subpackages` for an exact package, or `--include-tests` to include tests as review targets. Classes can use repeated `--target` arguments. The defaults are 15 files per cluster, up to 6 clusters (`--max-agents`), and up to 40 related classes followed by the architecture pass (`--max-classes`).

Use the printed `Work dir` for subsequent steps. On exit 2, use the listed candidates to clarify the target or correct its name. If the requested method is missing, clarify the focus before reviewing the flow. Exit 3 means the scope has no eligible sources. On exit 4, report the size and ask the user to narrow the scope or raise the limits. For more than three clusters, confirm the scope unless the user already authorized that scale.

## Review and report

1. Read each `clusters/cluster-N.json` and apply the [architecture role](roles/architect.md) and [code review role](roles/reviewer.md) to that cluster. Both use the [rule catalogue](rules.md) and the project rules and exceptions listed in the context. Keep the two passes distinct. They may run independently when the user or applicable instructions authorize delegation. Otherwise perform both passes yourself.
2. Follow the actual data and call flow and verify every reported location. Treat missing runtime evidence or design decisions as open questions. Record one item per issue, assign severity from the applicable rule, and identify test gaps in terms of public behaviour.
3. Run [scripts/render.py](scripts/render.py) with Python `-I`, the absolute work directory, and `--check`. Fix invalid results using the source evidence, then rerun the check. Quote paths as shell arguments.
4. Run the renderer with `--questions` to list unresolved decisions. Ask one at a time when the answer is needed for the verdict. Record answers in `answers.json` with the item ID and `answer` text. Set `change` to true for a requested code change and false for an accepted decision. If the user defers a decision or asks for the report first, leave it open.
5. Run the renderer with the work directory alone. Link `report.md` and `findings.json`, summarize the verdict, and lead with the highest-severity findings and their file and line. Identify any missing review coverage. The files include the architecture diagrams, a call-sequence diagram when the flow supports one, and test coverage notes.

The collector continues to recognize existing `.dc-analysis/rules.md` and `.dc-analysis/exceptions.md` files in the repository and personal exceptions in `~/.dc-analysis/exceptions/`. Record a new exception only when the user explicitly asks to persist it and chooses team or personal scope. Keep the rule ID, location, accepted behaviour, and reason.
