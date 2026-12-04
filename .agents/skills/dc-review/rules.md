# dc-review rules (generic Java / Kotlin)

The rule catalogue of the dc-review roles (`roles/architect.md`, `roles/reviewer.md`). Every finding cites one
rule id from this file **or** from a project rule file.

## Project rules override these
The cluster context lists `project_rules` found in the analysed repository: the team's `.dc-analysis/rules.md`
(highest priority), AGENTS.md / CLAUDE.md / QWEN.md / GEMINI.md, `.claude/shared/*.md`, `.cursor/rules/*`,
`.github/copilot-instructions.md`, module-level instruction files, reviewer memory, ... They describe how *this*
project is built and **win over this file whenever they disagree** - e.g. a project that wires all beans in XML overrides `SP-DI`; a project layering rule
(`L1`, `L3`, ...) replaces the generic `LAY-*` rule it covers. When you apply a project rule, cite **its** id (or
`<file>#<heading>` when it has none) and use **its** severity. Ignore project files that are not about the code
(merge-request / release workflows, tooling notes).

Recorded exceptions win over everything: `exceptions_files` - the team file `<repo>/.dc-analysis/exceptions.md`
(shared through the repository) and the user's personal `~/.dc-analysis/exceptions/<repo>.md` - and the project
reviewer memory listed in `project_rules`. Never raise what they accept.

## Grading

| Group | Rule ids | Severity |
|---|---|---|
| Correctness, security, concurrency, resources | `CR-BUG`, `CR-NULL`, `CR-CONC`, `CR-SEC`, `CR-RES`, `CR-DATA` | **CRITICAL** |
| Architecture / layering | `LAY-*` | **CRITICAL**, except `LAY-CONSISTENCY` = WARNING |
| Spring / enterprise | `SP-*` | **CRITICAL**, except `SP-DI` = WARNING |
| Error handling, performance, API contracts, tests | `CR-ERR`, `CR-PERF`, `CR-API`, `CR-TEST` | **WARNING** |
| SOLID and OO basics | `OO-*` | **WARNING** |
| Code quality, docs | `CR-QUALITY`, `CR-DOC` | **SUGGESTION** |
| Design patterns and refactorings | `PAT-*` | **SUGGESTION** |

A rule marked *question* below never becomes a finding on the agent's own judgement: the agent reports the place,
why it asks and 2-4 concrete options (the first one recommended). The skill asks the user every question, one at a
time; nobody picks an option on the user's behalf. **No false positives**: whenever you are not sure a problem is
real (intent unclear, behaviour depends on configuration you cannot see), make it a question instead.

What is reported: **every problem in the analysed code** - the cluster's own files (seeds) - and, for the
architect, problems in followed neighbour classes **only** where they shape the seeds' design (a seed depends on or
extends them). Unrelated debt in neighbours goes to `not_followed` / is left out. Every item needs `file:line`
evidence and (for findings) a concrete fix.

---

## Code review (`CR-*`) - reviewer agent

- **CR-BUG** - logic errors: wrong condition / operator, off-by-one, inverted check, wrong variable, unreachable or
  dead branch that should run, wrong equality (`==` on objects / strings in Java), integer overflow / division,
  wrong date / time-zone handling, mutation of a shared or input collection while iterating.
- **CR-NULL** - null safety: dereference of a value that can be null (nullable return, `Map.get`, optional
  relation, Kotlin `!!` / platform types from Java), `Optional.get()` without check, missing null handling on
  external input.
- **CR-CONC** - concurrency: shared mutable state without synchronisation, check-then-act races, non-thread-safe
  types shared (`SimpleDateFormat`, `HashMap` in a singleton), deadlock-prone lock order, blocking calls holding
  locks.
- **CR-SEC** - security: injection (SQL / JPQL / HQL built by string concatenation with input, LDAP, command, path
  traversal), XSS, XXE (XML parsers without disabled external entities), unsafe deserialization, hard-coded
  secrets, weak crypto / random for security purposes, sensitive data in logs or exceptions, missing authorization
  on an entry point where neighbours have it.
- **CR-RES** - resources: streams, connections, sessions, clients, executors not closed (no try-with-resources /
  `use {}`), unbounded caches / collections that grow with traffic.
- **CR-DATA** - data integrity: lost updates, partial writes without a transaction, wrong cascade / orphan removal,
  `equals` / `hashCode` broken for entities used in sets, inconsistent units or encodings.
- **CR-ERR** - error handling: swallowed exceptions, `catch (Exception)` that hides failures, `null` / magic values
  returned for errors without a contract, exceptions used for control flow, lost cause when rethrowing, missing
  validation of external input.
- **CR-PERF** - performance: N+1 queries, queries / remote calls inside loops, loading whole tables to filter in
  memory, unbounded loops / results without paging, repeated expensive work that could be computed once,
  inefficient data structures (`List.contains` in a hot loop), string concatenation in loops.
- **CR-API** - API contracts: public methods whose contract is unclear or inconsistent (nullable vs non-null,
  mutability of returned collections), exposed mutable internals, breaking `equals` / `hashCode` / `compareTo`
  consistency, misuse of `Optional` (fields, parameters).
- **CR-TEST** - tests: public behaviour of the analysed classes without unit tests, or tests that do not cover the
  important branches (look for `<Class>Test` / `<Class>Tests` / `<Class>Spec` and usages in `src/test`); tests that
  assert nothing. Report per class, once; respect the project's testing conventions.
- **CR-QUALITY** - code quality: methods / classes too long to follow, deep nesting, magic numbers / strings that
  deserve a constant, dead or commented-out code, misleading names, duplicated code (logic duplication that must
  change together is `OO-DRY`), inconsistent style with the rest of the module, unused imports / parameters.
- **CR-DOC** - missing or outdated documentation for non-obvious public APIs or complex logic; comments that
  contradict the code.

## Architecture / layering (`LAY-*`) - architect agent

First work out the project's layers from its packages, modules and naming (and the project rules). Typical layers:
entry points (controllers, REST resources, servlets, message listeners, scheduled jobs, CLI) -> application services
(transaction boundary) -> domain / business logic -> repositories / DAOs and integration clients -> model
(entities, DTOs, value objects). Configuration (Spring XML / `@Configuration`) wires them.

- **LAY-ENTRY** - entry points are thin adapters: they convert input / output and call services; no business
  logic, no direct repository / DAO access, no transaction juggling.
- **LAY-SERVICE** - the service layer is a transaction / orchestration boundary; business rules belong to the
  domain / business layer when the project has one. A service that does direct repository access where the project
  normally goes through a business layer -> *question*.
- **LAY-DIRECTION** - dependencies point inwards / downwards: lower layers never depend on higher ones (a DAO or
  entity using a service or web type, domain code importing web / UI / framework-specific types), API / common
  modules never depend on implementation modules, no module or package cycles. Check `pom.xml` / `build.gradle`
  dependencies and imports.
- **LAY-BOUNDARY** - service APIs that cross a module or process boundary take and return DTOs / value types, not
  persistence entities (lazy-loading and coupling to the schema). Conversion in mappers, not spread around.
- **LAY-EDGE** - external contracts stay at the edge: generated SOAP / OpenAPI / JAXB classes, external REST
  models, message payloads are used only in the client / adapter and its mapper and translated to the project's
  own model (anti-corruption layer). Leaking also means reshaping an internal API to mirror an external message
  (action switches, union of optional parameters, discriminator parameters).
- **LAY-TX** - transactions: on public methods of beans only, never relied on through self-invocation;
  read-only operations marked read-only where the project does so; remote calls (HTTP / SOAP / messaging) made
  while a DB transaction is open -> *question* (options: remote call outside the transaction, after-commit hook,
  outbox, accept); messages to external systems triggered by DB changes sent after commit.
- **LAY-CONCURRENCY** - ad-hoc threads / executors in services or domain code (`new Thread`, own
  `ExecutorService`, `CompletableFuture.runAsync` without an executor) -> *question* (options: managed executor bean,
  scheduler, message queue, accept); code on other threads relying on thread-bound context (security, transaction,
  request).
- **LAY-CONSISTENCY** (WARNING) - new or odd code does not follow the structure the module already uses
  (packages, naming suffixes, interface + implementation style, mapper / repository placement).

## Spring / enterprise (`SP-*`) - architect agent

- **SP-CYCLE** - circular bean dependencies (constructor or XML wiring, including through `@Lazy` workarounds).
- **SP-SCOPE** - prototype / request-scoped beans injected into singletons without a provider; singleton beans
  holding per-request mutable state.
- **SP-PROXY** - proxy-based behaviour (`@Transactional`, `@Cacheable`, `@Async`, `@Secured`, `@PreAuthorize`,
  `@Retryable`) where the proxy cannot apply: `private` / `protected` / `final` methods, final Kotlin classes /
  methods without the all-open plugin, self-invocation, objects created with `new`.
- **SP-TX-BOUNDARY** - a unit of work split across transactions where it must be atomic, or one transaction
  spanning work that must commit separately; lazy-loaded entities used outside their session; `REQUIRES_NEW`
  without a visible reason.
- **SP-LIFECYCLE** - work in constructors that needs other beans to be ready; resources (clients, pools, threads)
  opened without being closed on shutdown.
- **SP-TESTABILITY** - collaborators created inside a class (`new SomeService()`, static singletons, static access
  to beans / `ApplicationContext`) instead of being injected.
- **SP-DI** (WARNING) - dependency injection style: field injection in new code where the project uses constructor
  injection, a bean wired half by annotations and half by XML, component scanning that mixes with explicit wiring.
  The project's own DI convention decides what is right.

## SOLID and OO basics (`OO-*`, WARNING) - architect agent

- **OO-SRP** - a class or method with more than one reason to change; god classes; methods doing unrelated things.
- **OO-OCP** - adding a case requires editing a growing `if` / `switch` / `when` chain on a type code where the
  variation could be an implementation of an interface.
- **OO-LSP** - subtypes weakening their supertype's contract (`UnsupportedOperationException`, ignored parameters,
  callers needing `instanceof`).
- **OO-ISP** - fat interfaces whose clients use only a part; implementations forced to stub methods.
- **OO-DIP** - high-level code depending on concrete low-level classes where the project uses interfaces.
- **OO-COUPLING** - a class reaching into many unrelated classes, feature envy, shotgun surgery.
- **OO-COHESION** - fields / methods of a class that do not belong together.
- **OO-ENCAPSULATION** - exposed mutable internals, invariants checked by callers instead of the owner.
- **OO-DEMETER** - long navigation chains across domain objects.
- **OO-INHERITANCE** - inheritance for code reuse where composition fits; deep / fragile hierarchies; protected
  state shared down a hierarchy.
- **OO-DRY** - duplicated logic (not just similar-looking code) that must change together.
- **OO-ABSTRACTION** - leaky abstractions, mixed abstraction levels in one method, primitive obsession for concepts
  that already have a type.

## Design patterns and refactorings (`PAT-*`, SUGGESTION) - architect agent

Proactive suggestions are welcome when they fit the code's real variation points and the project's existing
patterns. Name the pattern, where it applies, what it replaces and the trade-off (rule id `PAT-<Pattern>`, e.g.
`PAT-Strategy`). Also report **over-engineering** (a pattern with one implementation and no foreseeable variation,
needless indirection) and **misuse** (`PAT-Misuse`).
- Creational: Factory Method, Abstract Factory, Builder, Singleton (only as a container bean).
- Structural: Adapter, Decorator, Facade, Proxy, Composite.
- Behavioural: Strategy, Template Method, Chain of Responsibility, Observer / domain events, Command, State,
  Specification, Visitor.
- Enterprise / domain: Repository, DTO + Mapper, Unit of Work, Gateway, Anti-corruption layer (a leak is
  `LAY-EDGE`), Value Object, Null Object, Outbox.
- Refactorings: Extract Class / Method, Move Method, Replace Conditional with Polymorphism, Introduce Parameter
  Object, Encapsulate Collection.
