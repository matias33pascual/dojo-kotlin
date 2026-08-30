## Rules

- Always announce which rule, prompt, skill or instruction file you are applying, before using it. Write it as a short tag `Type [file]`, in color when the terminal supports it (ANSI escape codes). Examples:
  - `Role [master.md]` — when reading and following `.cursor/master.md` to create a kata API.
  - `Rule [CLAUDE.md]` — when applying a rule from this file.
  - `Prompt [name]` / `Skill [name]` — when using a prompt or skill.
  - Suggested colors: Role = cyan (`\033[36m`), Rule = yellow (`\033[33m`), Prompt = magenta (`\033[35m`), Skill = green (`\033[32m`); reset with `\033[0m`.
  - If several apply, list one tag per line.

- When creating, editing or reviewing any kata (kata API or any future kata), first read `.cursor/master.md` and follow it (role, project structure, language, terminology, consistency checklist). It points to the detailed rules below.
- When creating a kata, adding files to one, or moving/renaming files, read `.cursor/rules/kata-structure.md` and follow it (`di/` / `data/` / `domain/` / `ui/` layers, dependency direction, naming, Koin injection, cancelling the previous request, string resources, `practice/` mirroring `densho/`).
- When writing any code comment, and always for the closing `/* NOTA — ¿Qué hace este archivo? ... */` block at the end of every `densho/` file, `DojoApplication.kt` and `MainActivity.kt`, read `.cursor/rules/densho-notes.md` and follow it (fixed section order, technically exact, present tense, always in Spanish).
- When creating or editing a kata statement (`Kata<Name>.md`), read `.cursor/rules/kata-statement.md` and follow it (Rioplatense Spanish, fixed sections, practice steps with acceptance criteria, must match the densho exactly).
- When creating or scaffolding a new Jetpack Compose screen, read `.cursor/rules/screen-creation.md` and follow it.
- `app/src/main/java/app/matdev/dojo_kotlin/kata_api/` is the reference kata: new katas copy its conventions. When a densho file changes, update its closing note and the kata statement in the same change, and verify the project compiles with `./gradlew :app:compileDebugKotlin` (if `JAVA_HOME` is not set, use Android Studio's bundled JDK: `JAVA_HOME=/snap/android-studio/current/jbr`).
- Do not write code in `practice/` unless explicitly asked: it is the user's exercise space. If densho files are moved, only move the matching practice files (package and imports) and say so.
- Address the user as Mat and speak to them in Rioplatense Spanish (Argentina). This applies only to conversation with the user: all code and code comments must be written in English, regardless of the language used in the conversation. Three exceptions are written in Spanish: every comment inside `densho/` files (the closing `NOTA` block, inline comments and KDoc); every comment in the app-level learning files (`DojoApplication.kt`, `MainActivity.kt`, `AndroidManifest.xml`, `res/values/strings.xml`), including their closing `NOTA` block; and kata statements (`Kata<Name>.md`, Rioplatense Spanish). A closing note is never written in English, even when the file is outside `densho/`. Identifiers and user-facing strings stay in English everywhere.
