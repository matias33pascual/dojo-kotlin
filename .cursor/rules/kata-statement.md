# Rule: Kata statement (`Kata<Name>.md`)

Apply this rule whenever creating or editing the statement of a kata.
`kata_api/KataApi.md` is the reference implementation.

## Language and tone

- Written in **Rioplatense Spanish** (it is documentation for the learner, not
  code). Code identifiers, file names and library names stay as they are in
  the code (English).
- Sober and direct, as defined in `.cursor/master.md`. At most one opening
  nod to the warrior's path, in the introduction.

## Sections, in this order

1. **`# Kata <Name>`** + a two or three line introduction: what the kata
   trains.
2. **`## Objetivo`** — the concrete task in one paragraph, followed by
   "Al terminar la kata tenés que poder explicar:" and a bullet list of the
   concepts the learner must be able to explain.
3. **Domain sections** — as many as the topic needs (e.g. for kata_api:
   "Los cuatro estados", "La fuente de datos", "El modelo"). External
   constraints (API quirks, edge cases) are stated here.
4. **`## Las herramientas`** — each library and what it is used for, one
   line each. Include Koin and string resources when the kata uses them.
5. **`## Arquitectura`** — dependency direction in one paragraph (including
   why `di/` may know every layer), the shared pieces outside the kata
   (`DojoApplication.kt`, `strings.xml`), and the file tree of the kata
   (`densho/` fully expanded, `practice/` collapsed).
6. **`## Cómo encajan las piezas`** — an ASCII flow diagram and a table with
   columns `Capa | Archivo | Responsabilidad`, one row per densho file.
7. **Layer-specific sections** when a layer deserves more detail (e.g.
   "La capa de UI: Jetpack Compose").
8. **`## La práctica`**, with four subsections:
   - **`### Reglas`** — from scratch; same packages and file names as densho;
     `practice/` does not import `densho/` when finished; no closing notes;
     shared pieces (`strings.xml`, `DojoApplication`) are reused, not copied.
   - **`### Pasos`** — numbered, bottom-up (what depends on nothing first).
     Each step names the file in bold, says what it contains, and ends with
     *Listo cuando:* and verifiable acceptance criteria. The `di/` module is
     the step right before the screen. The last step is wiring: registering
     the practice module in `DojoApplication` (with an import alias), pointing
     `MainActivity` to the practice screen, and a list of manual checks
     (happy path, input normalization, error, offline, rotation, overlapping
     requests — as applicable).
   - **`### Autoevaluación`** — questions to answer from memory before
     reading the densho notes. They should map to the `¿Por qué ...?`
     sections of the notes.
   - **`### Respuestas`** — right below the self-assessment, one numbered
     answer per question, in the same order. Each answer repeats the
     question in bold, names the densho file whose note covers it in
     parentheses, and summarizes that note section in a short paragraph. It
     must never contradict the note: when a note changes, update its answer
     in the same change. Open the section with a line asking the learner to
     read it only after answering.

## Consistency with the code

- Every file, function signature and parameter name mentioned in the
  statement must match the densho exactly (e.g. `search(nameOrId)`, not
  `search(name)`).
- Fields listed in the model section are exactly the fields declared in the
  DTO.
- When the densho changes, update the statement in the same change.
