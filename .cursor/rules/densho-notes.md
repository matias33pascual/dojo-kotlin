# Rule: Comments and densho closing notes

Apply this rule whenever writing or editing any comment in a kata or in the
app-level files that complete the katas, and always for the closing note at
the end of every `densho/` file, `DojoApplication.kt` and `MainActivity.kt`.

## Language

- **Every closing note is written in Spanish (castellano), without
  exception**, wherever the file lives. Being outside `densho/` is never a
  reason to write a note in English. The headings are always the Spanish
  ones below (`NOTA — ¿Qué hace este archivo?`, `¿Por qué es necesario?`, ...),
  never a translation.
- **`densho/` files:** every comment is written in **Spanish (castellano)**:
  the closing note, inline comments (`//`) and KDoc. The notes are the
  learning material the user reads after the practice, so they are in the
  user's language. Keep a neutral, technical register (impersonal
  constructions; if addressing the reader, use Rioplatense voseo).
- **App-level learning files** (`DojoApplication.kt`, `MainActivity.kt`,
  `AndroidManifest.xml`, `res/values/strings.xml`): every comment is written
  in **Spanish**, for the same reason: they are part of what the learner
  reads to understand how a kata is wired.
- **Code stays in English** everywhere: identifiers, file names and
  user-facing strings. Inside a Spanish note, code names are written exactly
  as in the code (`PokemonRepository`, `nameOrId`, `@Path`), and established
  technical terms may stay in English when that is how they are used (DTO,
  smart cast, backing property, UDF, stateful/stateless).
- **Everywhere else** (`practice/`, `ui/theme/`, build files), comments are
  written in English, as required by `CLAUDE.md`.

## Comments in code

1. **Clean code first.** Clear names and readable structure are worth more
   than a comment. Don't comment what the code already says.
2. **KDoc (`/** ... */`)** only when it adds value: what a type or function
   does and why it exists, not a paraphrase of the signature. No decorative
   headings or emojis. In `densho/`, the closing note usually makes KDoc
   unnecessary.
3. **Inline comments (`//`)** only for what isn't obvious: a design decision,
   an external API constraint, an edge case. One short line, placed right
   above the line it explains (e.g. why a `CancellationException` is
   rethrown, why input is lowercased).

## Closing note (densho and app-level files)

Every `.kt` file in `densho/` ends with one `/* ... */` block after all the
code (after the `// endregion` of previews, if any). The note is the
reference explanation of the file; the learner reads it after writing their
own version in `practice/`.

`DojoApplication.kt` and `MainActivity.kt` also end with a closing note, with
the same structure, content rules and language (Spanish) as a densho note.
Practice files never carry one.

### Structure

Sections appear in this order. Each section heading is a question on its own
line; the answer follows as prose after a blank ` *` line.

1. `NOTA — ¿Qué hace este archivo?` — always. The first line of the block.
2. `¿Por qué es necesario?` — always. What would go wrong, or be mixed up,
   without it.
3. `¿Por qué depende de <X> y <Y>?` — always. Name each project type it
   imports and why. If it imports nothing from the project, write
   `¿Por qué no depende de nada?` and explain why that matters (e.g. the
   domain model). Library imports are only worth mentioning when they are a
   decision (Gson annotations, Coil, Retrofit).
4. `¿Por qué <decisión de diseño>?` — one section per relevant decision: HTTP verb,
   path shape, `sealed interface`, nullability, `data object`, extension vs
   method, `StateFlow` vs `LiveData`, exception handling, etc. Phrase it as a
   question about the choice, ideally naming the rejected alternative
   (`¿Por qué Result<Pokemon> y no PokemonUiState?`).
5. `Más allá de la kata` — optional, last. A short bullet list of what a
   production app would do differently and was left out on purpose because it
   is outside the kata's topic (e.g. distinguishing error types). It is not a
   place for basic good practices: if a recommendation is needed to
   understand what each file is for (DI, cancelling overlapping requests,
   string resources), implement it in the densho and explain it in a
   `¿Por qué ...?` section instead. Only real limitations of the current
   code.

### Template

```kotlin
/*
 * NOTA — ¿Qué hace este archivo?
 *
 * <Un párrafo: la responsabilidad del archivo.>
 *
 * ¿Por qué es necesario?
 *
 * <Qué problema resuelve, qué quedaría acoplado o se perdería sin él.>
 *
 * ¿Por qué depende de <TipoA> y <TipoB>?
 *
 * <Por qué hace falta cada import y por qué la dependencia apunta así.>
 *
 * ¿Por qué <decisión> y no <alternativa>?
 *
 * <Razonamiento.>
 *
 * Más allá de la kata
 *
 * - <Simplificación deliberada y qué haría el código de producción.>
 */
```

### Content rules

- **Technically exact.** Every claim must be true for the code as written.
  Re-read the note whenever the code changes; a stale note is worse than none
  (e.g. a note saying "lo produce el repositorio" about the UI state after
  the repository was changed to return `Result`).
- **Present tense, no history.** Describe the design as it is, not how it
  was refactored ("ya no devuelve...", "se cambió a..." are not allowed).
- **Explain the why, not the what.** Don't restate code line by line.
- **Real terminology.** DTO, repository, HTTP verb, converter, coroutine,
  smart cast, backing property, UDF. A metaphor may appear once, then use the
  technical term.
- **Cross-references by name.** Refer to other files by their type name
  (`ver PokemonRepository`), and to rules by path
  (`ver .cursor/rules/screen-creation.md`).
- **Code in notes** uses backticks only for short expressions
  (`` `when (val state = uiState)` ``); plain type names go without them.
- Keep lines at or under 80 columns, prefixed with ` * `.
