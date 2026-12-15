# Recyclone repository guidelines

## Maven reactor

- Recyclone is a Java 21 Maven reactor under `com.dropchop.recyclone`. The root aggregates `common` and `server`. Both have `base`, `events`, and `schedule` branches, and `server` also contains the Quarkus extension. Intermediate POMs group modules and share configuration. Java sources belong in the leaf JAR modules.
- Follow the neighboring POMs when adding a module. Register it with its immediate parent, and use the root `dependencyManagement` for shared dependency versions. The common and server aggregators use artifact IDs such as `recyclone-common-base-api` and `recyclone-server-base-api`. Leaf libraries use IDs such as `recyclone-base-api-model`, `recyclone-base-jpa-repo`, and `recyclone-events-es-service`. Use a readable `<name>` in the existing form, such as `Recyclone - Common - Base - API - Model`.
- The public JAX-RS leaves use `recyclone-base-api-jaxrs` for contracts and `recyclone-base-jaxrs` for implementations. Their internal counterparts end in `-internal`. The Quarkus leaves use `recyclone-quarkus-extension`, `recyclone-quarkus-extension-deployment`, and `recyclone-quarkus-extension-integration-test` for runtime, deployment, and integration tests respectively.
- Keep shared dependencies directed from JAX-RS contracts to DTOs to model interfaces. Put backend adapters in server modules. The existing repo API depends on the Elasticsearch model, and the service API houses `ElasticCrudServiceImpl` and depends on the Elasticsearch repository. Keep new Elasticsearch-specific dependencies with the existing backend-specific code.
- For artifacts contributing CDI beans, models, or resource contracts, check how the consuming Quarkus application indexes them. See `RecycloneProcessor` for extension-provided indexing and the integration application's `quarkus.index-dependency` configuration for application-level indexing. When moving a type or changing an artifact ID, also check string-based class references, index declarations, extension metadata, and downstream imports and coordinates.
- For a feature with its own modules, follow `events` and `schedule`. Keep shared model interfaces and DTOs in `common/base/{api,dto}/model`. Place feature REST contracts under `common/<feature>/api/jaxrs` and backend implementations under `server/<feature>`. Reuse the base mapper and repository APIs before adding a feature API module for either layer.

## Java package naming

Use the owning module's established package root and put the feature after the layer, as in `base.api.model.localization` or `base.jpa.repo.localization`. The table shows package names relative to `com.dropchop.recyclone`.

| Maven module | Package |
| --- | --- |
| `common/base/api/model` | `base.api.model.<feature>` |
| `common/base/dto/model` | `base.dto.model.<feature>` |
| `common/base/jackson` | `base.jackson` |
| `common/base/api/jaxrs/public` | `base.api.jaxrs.<feature>` |
| `common/base/api/jaxrs/internal` | `base.api.jaxrs.internal.<feature>` |
| `server/base/api/{mapper,repo,rest,service}` | `base.api.{mapper,repo,rest,service}`, with feature subpackages where needed |
| `server/base/api/common` | `base.api.common` for the CDI qualifier and `base.api.config` for shared auth configuration |
| `server/base/jaxrs/public` | `base.jaxrs.<feature>` |
| `server/base/jaxrs/internal` | `base.jaxrs.<feature>.internal` |
| `server/base/jpa/{model,mapper,repo,service}` | `base.jpa.<layer>.<feature>` |
| `server/base/es/{model,mapper,repo}` | `base.es.<layer>.<feature>` |
| `common/events/api/jaxrs/internal`, `server/events/jaxrs/internal` | `events.api.jaxrs.internal`, `events.jaxrs.internal` respectively |
| `server/events/api/service`, `server/events/es/service` | `events.api.service`, `events.es.service` respectively |
| `server/events/es/{model,mapper,repo}` | `base.es.<layer>.events` |
| `common/schedule/api/jaxrs/internal`, `server/schedule/jaxrs/internal` | `schedule.api.jaxrs.internal`, `schedule.jaxrs.internal` respectively |
| `server/schedule/{api,jpa,es}/service` | `schedule.{api,jpa,es}.service` |
| `server/schedule/{jpa,es}/{model,mapper,repo}` | `base.{jpa,es}.<layer>.schedule` |
| `server/quarkus/{runtime,deployment,integration-tests}` | `quarkus.runtime`, `quarkus.deployment`, `quarkus.it` respectively |

- Keep each exact Java package in one JAR and match its directory under `src/main/java` or `src/test/java`. Package roots can have subpackages owned by another artifact, as with `base.es.repo.events`. Shared event DTOs live in `base.dto.model.event`. Shiro integration in the Quarkus runtime owns `com.dropchop.shiro`.
- Keep feature names consistent across corresponding layers. Use the existing `invoke` packages for shared parameters and execution context types, and the owning feature package for feature-specific models. Use the same simple class name where an API model and DTO represent the same concept. Qualify one name when both appear in a source file. Follow storage model names such as `JpaLanguage` and `EsEvent` for persistence entities.

## Verification

- Run `mvn -pl <module> -am test` for focused checks. For REST or extension changes, run `mvn -pl server/quarkus/integration-tests -am verify`. Use `mvn clean install` from the root to build, test, and install the full reactor. Have Docker available for tests that use containers.
- Keep tests with the module they cover under `src/test`. Use `mvn compile quarkus:dev` from `server/quarkus/integration-tests` after installing the reactor to exercise the example app locally.
- For features with both JPA and Elasticsearch implementations, run the same REST assertions against each backend. See `ScheduleResourceTest` and `ElasticScheduleResourceTest`. Cover generated and preserved child IDs, timestamp changes, omitted versus empty collections, and partial updates that conflict with stored values. Read back the entity after a rejected write to verify that storage is unchanged.
- Use `git mv` when relocating tracked files. Keep unrelated code and formatting outside the change.

## Java style

- Use two-space indentation and one blank line between methods. Put opening braces on the declaration or control statement line. Use braces for all control bodies and write `} else {`, `} catch (...) {`, and `} finally {` on one line.
- Use explicit types for local variables, enhanced `for` loops, and try-with-resources variables. Use collection interfaces such as `List`, `Map`, and `Set` where sufficient, and use the diamond operator on generic constructors.
- Use explicit imports. Group dependency imports first, Java and Javax imports second, and static imports last. Separate groups with a blank line.
- Put each declaration annotation on its own line. Keep concise signatures on one line and align short continuations under the first parameter. For longer signatures, end the declaration line with `(`, indent each parameter four spaces past the declaration, and align the closing parenthesis with the declaration. Keep a single parameter annotation beside its parameter when it fits and stack multiple annotations on separate lines. For long calls, align the closing parenthesis with the start of the call.
- Keep constructors near the fields and private helpers before public methods. Within each group, define methods before their first use where practical. Put the primary operation before its convenience overloads and entry points such as `main` after their helpers.
- Use focused interfaces for caller-facing contracts and keep implementation details private. Reuse existing types and helpers where they fit. Use UpperCamelCase for types, lowerCamelCase for members, and `*Resource` for REST entry points. Prefer package-private CDI field injection where the class uses field injection.
- Use Lombok `@Slf4j` in modules that already use Lombok and SLF4J. Preserve log levels, use `{}` placeholders with argument values, and keep credentials and sensitive request data out of logs. Keep short log calls on one line and format long ones vertically.
- When adding Nikola's author tag, place the class Javadoc above its annotations and use the file's original Git author date in `DD. MM. YYYY` format. Example `@author Nikola Ivačič <nikola.ivacic@dropchop.com> on 11. 08. 2025`.

## Model and DTOs

- Define shared model interfaces in the feature's API-model package. Compose existing `Model` and capability interfaces for identity, title, translations, and state. Put concrete DTO properties and JSON annotations in the DTO module. Keep backend-specific entity annotations and runtime records in backend modules.
- Use DTOs implementing shared API-model interfaces for resource payloads, including nested payloads. Name concrete DTOs without a `Dto` suffix. Extend `DtoId` for UUID identity and `DtoCode` for code-based identity, with corresponding `id` and `code` properties. Name references according to the identity they carry, such as `providerCode`.
- Use Recyclone `Params` derivatives for operations. Reuse `IdentifierParams` or `CodeParams` for identity criteria, `QueryParams` for structured conditions and aggregations, and `WriteParams` for conditional writes. Keep the fields advertised by `getAvailableFields()` in OpenAPI aligned with the backend field mapping. Enforce any required field restrictions in the query path. `DummyQueryParams` in the Quarkus integration application is a feature-specific example.

## Recyclone REST

### Routing, authentication, and CRUD

- Declare routes, HTTP verbs, bindings, media types, and authorization on JAX-RS resource interfaces. Put the fixed type-level resource prefix in the feature API-model's `Constants.Paths`. Keep resource-specific path templates such as `/{code}` on the method and bind variables with `@PathParam`. Update callers, authorization rules, and HTTP tests together when a route changes.
- Use the application's configured Shiro authentication filters and realms. Declare `@RequiresAuthentication` when a route requires a signed-in subject and `@RequiresPermissions` with the feature's domain and action constants for operation-level permissions. Give both media variants the same access requirements. Use the existing public and internal route conventions and mark internal execution contexts with `internal = true` where applicable. Access checks still come from the authorization declarations and services.
- Match existing `ClassicModifyResource` signatures when implementing collection CRUD. Those operations accept `List<T>`, including for update and delete. For a dedicated item route, use the path when it identifies the target. For a collection write with an identifying payload, avoid duplicating identity in the path. Return the affected DTOs when the operation has a response body. Expose aggregate configuration through its read endpoint.

### Execution context, implicit parameters, and DTO filtering

- Let the Quarkus extension initialize the request through `@DynamicExecContext`. Select the `Params` type and, where needed, the DTO `dataClass` on the resource interface. Use method-level configuration for operations with a different context, such as a structured query or conditional write. `ExecContextInitializer` resolves method, resource, and application defaults and `ExecContextBinder` binds the CDI-selected context and parameters for the request.
- Let `ParamsDecoratorFilter` handle standard implicit parameters for concrete `CommonParams` types. These include `from`, `size`, `sort`, `state`, `lang`, `c_level`, `c_fields`, `modify_policy`, and their supported headers in the REST constants. Keep feature-specific query beans with the REST contracts. Bind them with `@BeanParam` and let their `params()` methods build the corresponding DTO. If a service consumes implicit parameters, apply the feature-specific criteria to the request-bound instance before calling it.
- Keep the REST body type and the selected Params type aligned when the body supplies service criteria. `ParamsFactoryDeserializerModifier` populates registered Params types using their CDI instances. For collection writes, `DtoDataInterceptor` can also expose DTO lists through `DataExecContext`. Keep the request-scoped context and its Params within the request lifecycle.
- Use `ResultFilter` and `ResultFilterDefaults` for projection, localization, and paging defaults. `c_fields` supports includes and excludes with `+` and `-`, and `c_level` selects content depth and detail. Reuse the filtering mapper context and the response `FilteringObjectMapper`. Treat requested fields as projection preferences and enforce access through authorization. Check nested DTOs in `FilteringDtoContextTest` when changing field selection.
- For revision-guarded writes, use `WriteParams` or another parameter DTO implementing `HasOptimisticConcurrency`. Let `ParamsDecoratorFilter` bind `If-Match` and check the expected revision as part of the backend write. Use the shared ETag response filter and supply `ResponseEntityTag` when the revision belongs to an aggregate.

### Response types and errors

- Return `Result<T>` for Dropchop JSON and `List<T>` for plain `application/json`, including single-item lookups. Declare `MediaType.APPLICATION_JSON_DROPCHOP_RESULT` for the wrapped variant. The Quarkus extension supplies the lower server-side quality weight so plain JSON wins when both variants are equally acceptable.
- Implement the operation once in the backend. Have the plain variant delegate to the wrapped variant and use the shared `unwrap()` to extract data. Use the wrapped variant when clients need status, statistics, or aggregations. Reuse `ClassicReadResource`, `ClassicReadByIdResource`, `ClassicReadByCodeResource`, or the corresponding `ClassicRest` base where the contract fits. Keep unwrapping out of interface default methods. Reserve JAX-RS `Response` for endpoints that need direct HTTP response control, such as media streaming.
- Throw `ServiceException` with the applicable `ErrorCode` and let `ServiceErrorExceptionMapper` render the error and set the HTTP status. Use `insufficient_permissions_error` for 403 and `precondition_required_error`, `precondition_validation_error`, and `precondition_failed_error` for missing, malformed, and stale preconditions respectively. Set `retryAfter` in seconds when a failure provides a retry delay.
- Keep response filters and mappers in backend modules. Reuse the extension's error and content negotiation handling. Preserve HTTP status and applicable headers when mapping framework exceptions to Recyclone JSON. Keep endpoint-specific headers on the endpoint where possible.
- Put the application's `@RecycloneType(RECYCLONE_DEFAULT)` internal mapper producer in `ApplicationConfiguration`. Configure application subtype mappings there before calling `ObjectMapperFactory.createNonFilteringObjectMapper()`. The integration-test application's `ApplicationConfiguration` shows the wiring.

## Service layer

- Define shared service contracts in `server/base/api/service` and feature-specific contracts in the owning feature’s `server/<feature>/api/service` module when present. Use `ReadService` or `CrudService` when the contract fits. Keep HTTP parsing and representation choices in REST. Return DTO results from the service and keep entities and query implementation details behind its boundary.
- Inject the request's typed Params where an entry point sets criteria, and inject `CommonExecContext<YourDto, ?>` in request-scoped CRUD services. `getExecutionContext().getParams()` gives the service the decorated parameters, including registered body fields. This is how a resource can set the code for `getByCode` and then call `search()` without passing the same Params again. Use the context container when the caller needs to resolve the current context dynamically.
- Reuse `CrudServiceImpl` for transactional CRUD or `ElasticCrudServiceImpl` where Elasticsearch search and aggregations are needed. Wire the repository, `FilteringMapperProvider`, and execution context through CDI. Use `@RecycloneType` when multiple implementations of a service are available.
- Use `FilteringMapperProvider` to create the read or modify `MappingContext` from the execution context. For reads, build the repository context, find entities, and map to a DTO `Result`. For writes, enforce permissions and business rules, map DTOs to entities, persist through the repository, and map the affected entities back to DTOs. Preserve instance-level permission checks when overriding CRUD behavior. Review access separately for ID-based and query-based bulk operations.
- Validate rules that depend on the resulting entity after mapping and before the first write. A partial update may supply only one side of an interval. Check it against the retained value, validate owned children recursively, and validate the full batch before saving. See `ScheduleValidation.validateIntervals` and the JPA and Elasticsearch schedule services. Check custom create paths as well as the default `save` path.

## Entity mapping and listeners

- Extend `ToEntityMapper` for DTO-to-entity mapping. Register reusable write behavior through `FilteringMapperProvider.getMappingContextForModify` and `AfterToEntityListener`. Build on the superclass context to preserve entity loading for updates and deletes. Keep feature business rules in services and storage-specific mapping in backend mappers.
- `SetEntityModification` fills missing modification timestamps on create and refreshes them on update. It defaults to the repository root type. Pass a shared model interface to the provider’s two-argument overload when owned children also need timestamps. Deactivation remains scoped to the root type.
- Register `SetEntityUuid` explicitly for types that own their identity. On create and update it fills missing IDs with time-based UUIDs for `HasUuidV1` and random UUIDs for other `HasUuid` types. Exclude references that must supply an existing ID. `TimebasedUuidWeaver` can derive an ID from a creation timestamp, but a nested payload may omit both values.
- Pass `@Context MappingContext` through nested MapStruct methods. Inspect generated implementations under `target/generated-sources/annotations` when changing callbacks. Check both new entities and `@MappingTarget` updates. Multiple mappers can invoke the same listener, so keep callbacks safe to repeat.
- For owned JPA collections, preserve the managed collection and reconcile incoming children against IDs already owned by the parent. Respect the operation’s semantics for omitted and empty collections. See `ScheduleItemToJpaMapper` for an example that supports partial updates and orphan removal.

## Repository layer

- Use `ReadRepository<E, ID>` for entity lookup and query operations and `CrudRepository<E, ID>` for save, refresh, and delete. Keep `E` and `ID` aligned with the persisted entity and its identity. Place storage-specific entities, query translation, indexing, and persistence calls under the JPA or Elasticsearch backend.
- Build a fresh `RepositoryExecContext` from the service's `MappingContext` for each contextual query. Use `CriteriaDecorator` for composable criteria and repository listeners for metadata such as total counts and aggregations. Keep feature-level restrictions and default paging or sorting in the query path used by the operation. Exercise direct `findById` paths separately from contextual `find` paths because they use different query construction.
- For JPA, extend `BlazeRepository` and provide the entity root class. Use `BlazeExecContext` and `BlazeCriteriaDecorator` with the existing decorators for identifiers, state, tags, sorting, and paging where they fit. Keep feature-specific joins and predicates near the repository. Review loading behavior together with the read mapper when changing projections or nested DTOs.
- For Elasticsearch, extend `ElasticRepository` with the entity root class, an `ElasticIndexConfig`, the shared internal `ObjectMapper`, and query builder and client wiring. Use `ElasticExecContext` and `ElasticCriteriaDecorator` to translate `QueryParams` into the backend query. Preserve read and write index routing, field mappings, sorting, total-hit handling, and aggregation listeners when modifying search. Keep bulk operations on the shared request builder and response parser.
- Review Elasticsearch `deleteById`, entity deletion, and `deleteByQuery` independently. Preserve each operation's scope and existing delete safeguards. `ElasticRepository` checks `BlockAllDelete`, and its shared query builder can check `AlwaysPresentSearchFields`. If an operation depends on required delete fields, verify that its execution path enforces them. The current base repository has no check for `AlwaysPresentDeleteFields`. Check the affected IDs or query scope, selected indices, and reported results in backend tests. For writes to both JPA and Elasticsearch, account for partial failure and retries at the service boundary, since a JPA transaction cannot roll back an Elasticsearch write.
- Trace a complete flow through the integration application's `Dummy` API model and DTO, public and internal `DummyResource`, `ElasticDummyService`, `ElasticDummyRepository`, and `DummyResourceTest`. For the relational path, follow `LanguageResource`, `LanguageService`, `LanguageRepository`, its mapper provider, and `LanguageRepositoryTest`. Use `DefaultElasticQueryBuilderTest` for query translation and the integration tests for behavior that depends on a running backend.
