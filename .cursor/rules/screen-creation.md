# Rule: Compose screen creation

Apply this rule whenever creating or scaffolding a new Jetpack Compose screen.

## Stateful / stateless split

Every screen is composed of two functions:

1. **Public stateful composable** — the entry point (e.g. `PokemonScreen`).
   - Receives the ViewModel as a parameter whose default is `koinViewModel()`
     (ViewModels have constructor dependencies, so the default `viewModel()`
     factory cannot build them).
   - Collects the `StateFlow` with `collectAsStateWithLifecycle()`.
   - Holds local UI state (e.g. text field value) with `remember { mutableStateOf(...) }`.
   - Delegates all layout and rendering to the content composable.
   - Contains no layout code itself.

2. **Private stateless composable** — named `*Content` (e.g. `PokemonScreenContent`).
   - Receives `uiState`, query strings, and event callbacks as plain parameters.
   - Contains all layout, `when (uiState)` branching, and child composables. `uiState` is a parameter, so it is stable and smart casts work in each branch; bind `when (val state = ...)` only when the subject is not stable (a delegated property or a custom getter).
   - The `when` over the sealed UI state has no `else` branch, so the compiler flags any unhandled state.
   - Has zero dependency on `ViewModel`, `StateFlow`, Koin, or any lifecycle type.
   - Every visible text comes from `stringResource(R.string.kata_<name>_...)`; UI state carries `@StringRes` ids, never hardcoded strings.
   - This is the composable that previews call.

3. **Private child composables** — one per non-trivial piece of a state (e.g. `PokemonCard`).
   - Receive domain models (`pokemon: Pokemon`), not `UiState` subclasses, plus an optional `modifier`.
   - Screens never import DTOs, API services or repositories.

## Previews

- Add one `@Preview` per UI state (one per branch of the `sealed interface`).
- Each preview calls `*Content` directly with hardcoded data — no ViewModel, no network.
- Wrap every preview in the app theme (e.g. `DojoKotlinTheme { ... }`).
- Set `showBackground = true` and a descriptive `name` matching the state (e.g. `name = "Success"`).
- Group all previews in a `// region Previews … // endregion` block at the bottom of the file, above the closing `/* NOTA */` block (see `densho-notes.md`).

## Preview data

- Fake domain models and fake states used by previews are declared as `private val` properties immediately above the preview functions, inside the same file.
- Keep them minimal: only the fields the UI renders need real values; leave the rest as empty strings or `null`.
- States that carry a text id use the real resource (`FooUiState.Error(R.string.kata_foo_error_fetch)`): `stringResource()` works in previews.

## Example structure

```kotlin
// Stateful — connects ViewModel, delegates to Content
@Composable
fun FooScreen(modifier: Modifier = Modifier, viewModel: FooViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    FooScreenContent(modifier, uiState, query, { query = it }, { viewModel.search(query) })
}

// Stateless — all layout lives here
@Composable
private fun FooScreenContent(
    uiState: FooUiState,
    ...,
    modifier: Modifier = Modifier,
) { ... }

// region Previews

private val previewFoo = Foo(id = 1, name = "example", ...)

@Preview(showBackground = true, name = "Initial")
@Composable
private fun PreviewInitial() {
    AppTheme { FooScreenContent(uiState = FooUiState.Initial, ...) }
}

// … one preview per state …

// endregion
```
