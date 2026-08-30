# Rule: Kata structure

Apply this rule whenever creating a new kata, adding files to an existing
kata, or reviewing a kata for consistency. `kata_api` is the reference
implementation of this rule.

## Folder layout

Every kata lives in its own package under `app/src/main/java/app/matdev/dojo_kotlin/`:

```
kata_<name>/
├── Kata<Name>.md        ← statement, see kata-statement.md
├── densho/              ← reference: complete, correct, with closing notes
│   ├── di/
│   ├── data/
│   ├── domain/
│   └── ui/
└── practice/            ← same packages and file names, written by the learner
```

- Package name: `kata_<name>` in snake_case (e.g. `kata_api`, `kata_room`).
- Statement file: `Kata<Name>.md` in PascalCase at the kata root (e.g. `KataApi.md`).
- Only create the layers the kata needs. A kata without networking may have no
  `data/`; a kata about the language itself may have a single package. Never
  invent a layer just to fill the template.
- Every kata that has constructor dependencies includes a `di/` package with
  its Koin module. Nothing in the kata builds its own dependencies.
- Do not create a `model/` package: every model belongs to a layer (DTOs to
  `data/`, domain models to `domain/`, UI state to `ui/`).

## Layers and what goes in each

| Layer     | Contents                                              | Example files                                         |
|-----------|-------------------------------------------------------|-------------------------------------------------------|
| `di/`     | Koin module that wires the other layers               | `FooModule` (declares `val fooModule`)                |
| `data/`   | API interfaces, DTOs, mappers, repositories           | `FooApiService`, `FooDto`, `FooMapper`, `FooRepository` |
| `domain/` | Immutable domain models (and use cases, if ever needed) | `Foo`                                                 |
| `ui/`     | UI state, ViewModels, composable screens              | `FooUiState`, `FooViewModel`, `FooScreen`             |

## Dependency direction

- `domain/` imports nothing from the project, nor Retrofit, Gson, Compose or
  Android. It is plain Kotlin.
- `data/` may import `domain/`. It never imports `ui/`.
- `ui/` imports `domain/`, and imports `data/` only to receive the repository
  (in the ViewModel's constructor). Screens never import DTOs, API services
  or mappers.
- `di/` is the only package allowed to import every layer: its job is to
  build them and connect them. No other layer imports `di/`.
- Mappers live in `data/` as extension functions (`FooDto.toDomain()`),
  because data knows domain and not the other way around.
- Repositories return domain types wrapped in Kotlin's `Result<T>`, never UI
  state. The ViewModel translates `Result` into `UiState` with
  `onSuccess`/`onFailure`.

## Naming

- One top-level concept per file, file named after it (`PokemonUiState.kt`
  holds `PokemonUiState`). Tightly coupled helpers may share the file (e.g.
  `SpritesDto` next to `PokemonDto`).
- Suffixes: `Dto`, `ApiService`, `Repository`, `Mapper` (file only; the
  function is `toDomain()`), `UiState`, `ViewModel`, `Screen`,
  `ScreenContent` (see screen-creation.md). Domain models have no suffix.
- Parameter names match across layers for the same concept (e.g. `nameOrId`
  in the API service, the repository and the ViewModel).
- User-facing strings in code are written in English.

## Shared pieces outside the kata

Two app-level files complete every kata. They belong to neither `densho/` nor
`practice/`, but they are learning material: their comments are written in
Spanish, and `DojoApplication.kt` and `MainActivity.kt` end with a closing
note in Spanish, like a densho file (see densho-notes.md):

- `DojoApplication.kt` — starts Koin once and registers each kata's densho
  module. A practice module is added with an import alias
  (`...practice.di.fooModule as kataFooPracticeModule`) when the practice
  reaches the DI step. Registered in `AndroidManifest.xml`
  (`android:name=".DojoApplication"`).
- `res/values/strings.xml` — every user-facing text, grouped per kata under a
  comment and prefixed `kata_<name>_` (e.g. `kata_api_search_button`). Densho
  and practice share the same resources.

## Code patterns the densho must follow

These are the baseline set by `kata_api`. New katas reuse them unless the
kata's topic is precisely the alternative. The densho must be complete in its
simplicity: a practice that anyone would add in a real app (DI, cancellation,
string resources) is part of the kata, not a "Más allá de la kata" note.

- Network calls are `suspend` functions; no callbacks or `Call<T>`.
- Repositories use `try/catch`, rethrow `CancellationException` before
  catching `Exception`, and never use `runCatching` around suspend calls.
- Input normalization (trim, case) happens in the repository.
- UI state is a `sealed interface` with `data object` for states without data
  and `data class` for states with data. `when` over it has no `else` branch.
- ViewModels expose `StateFlow<UiState>` from a private `MutableStateFlow`
  via `asStateFlow()`, and launch work in `viewModelScope`.
- Dependencies are received through the constructor and provided by Koin:
  `single` for Retrofit, API services and repositories, `viewModel` for
  ViewModels, with named arguments and `get()`
  (`single { FooRepository(fooApiService = get()) }`). ViewModels never import
  Retrofit or build their own repository.
- A user-triggered request keeps its `Job` and cancels the previous one before
  launching (`searchJob?.cancel(); searchJob = viewModelScope.launch { ... }`),
  so only the latest request can write the state. This relies on repositories
  rethrowing `CancellationException`.
- No user-facing text is hardcoded in Kotlin. Composables use
  `stringResource(R.string.kata_<name>_...)`, with format arguments when the
  text includes data. ViewModels never hold a `Context`: UI state carries
  `@StringRes` ids (`data class Error(@StringRes val messageRes: Int)`) and the
  screen resolves them. Data coming from the API (names, descriptions) is not
  a resource.
- Screens follow `.cursor/rules/screen-creation.md`.

## practice/

- Mirrors `densho/` exactly: same packages, same file names, same public
  names, so the learner can compare file by file.
- Never pre-filled with solutions. The assistant does not write practice code
  unless explicitly asked.
- In its finished state it imports nothing from `densho/`. Using a densho
  piece temporarily while progressing is allowed, but the statement must say
  it has to be replaced before the kata is done.
- Practice files carry no closing notes; notes live only in `densho/`.
- When a densho package or file is renamed or moved, move the matching
  practice file too (package declaration and imports only; never rewrite the
  learner's logic) and tell the user.
- When a densho API change breaks a practice file that temporarily leans on a
  densho piece, apply the smallest fix that makes it compile (e.g. the new
  constructor argument), leave the rest of the learner's code untouched, and
  tell the user exactly which lines changed.
