# Kata API

Un guerrero no depende solo de su propia fuerza: también sabe pedir
conocimiento a otros. Esta kata entrena eso: consumir una API remota y llevar
sus datos hasta la pantalla sin bloquear la aplicación.

## Objetivo

Dado un nombre o un ID, pedir un Pokémon a una API pública y mostrar su
información, contemplando que la llamada puede tardar o fallar.

Al terminar la kata tenés que poder explicar:

- Cómo se declara una llamada HTTP con Retrofit y cómo el JSON se convierte en
  objetos de Kotlin.
- Por qué el DTO de red y el modelo de dominio son clases distintas.
- Por qué el repositorio devuelve `Result` y no un estado de UI.
- Cómo el ViewModel modela la pantalla con una `sealed interface` expuesta en
  un `StateFlow`.
- Cómo una pantalla Compose se divide en *stateful* y *stateless* para poder
  previsualizar cada estado.
- Cómo Koin construye y entrega las dependencias de cada capa, y por qué
  ninguna clase fabrica las suyas.
- Por qué el ViewModel cancela la búsqueda anterior antes de lanzar una nueva.
- Por qué los textos visibles viven en `strings.xml` y cómo llegan a la
  pantalla sin que el ViewModel tenga un `Context`.

## Los cuatro estados

La pantalla siempre está en uno de estos estados, y en uno solo:

1. **Initial** — todavía no se pidió nada.
2. **Loading** — la petición está en curso.
3. **Error** — la petición falló; hay un mensaje que mostrar (como id de
   recurso de texto).
4. **Success** — llegaron los datos.

Modelar esto como un único valor (y no como flags sueltos) evita estados
contradictorios, como "cargando" y "error" a la vez.

## La fuente de datos: PokeAPI

- **Endpoint:** `GET https://pokeapi.co/api/v2/pokemon/{id o nombre}/`
- **Ejemplo:** `https://pokeapi.co/api/v2/pokemon/ditto`
- **Documentación:** https://pokeapi.co/docs/v2

Se usa `GET` porque solo se leen datos, sin modificar nada en el servidor. El
identificador va como segmento de la ruta (`.../pokemon/ditto`), no como
parámetro de búsqueda (`...?name=ditto`), porque así lo define la API.

PokeAPI solo reconoce nombres en minúscula y sin espacios alrededor:
`"Pikachu "` devuelve 404. Normalizar la entrada es responsabilidad del
repositorio.

## El modelo

Del JSON de respuesta la kata usa solo estos campos:

- **id**: 1
- **name**: "bulbasaur"
- **order**: 1
- **sprites**:
    - **front_default**: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png"

`sprites` es un objeto anidado, así que se modela como una clase aparte. Los
nombres en `snake_case` del JSON se mapean a `camelCase` con `@SerializedName`.
`front_default` puede venir en `null`, así que es nullable.

Ese DTO es solo la forma del JSON. La app, en cambio, trabaja con un modelo de
dominio propio, `Pokemon` (`id`, `name`, `order`, `imageUrl`), que no conoce
nada de sprites anidados ni de PokeAPI: es lo único que le importa a la UI.
`PokemonDto.toDomain()` traduce uno al otro.

## Las herramientas

- **Retrofit** — cliente HTTP: convierte la interfaz declarada en llamadas reales.
- **Gson** — convierte el JSON de la respuesta en objetos de Kotlin.
- **converter-gson** — conecta Retrofit con Gson.
- **Coroutines** — permiten que la llamada de red (`suspend fun`) y su espera
  (`viewModelScope.launch`) no bloqueen el hilo principal.
- **Coil** (`coil-compose` + `coil-network-okhttp`) — descarga y cachea el
  sprite del Pokémon, integrándolo en Compose de forma declarativa con
  `AsyncImage`.
- **Koin** (`koin-android` + `koin-androidx-compose`) — inyección de
  dependencias: construye Retrofit, el servicio, el repositorio y el ViewModel
  a partir de un módulo, y se lo entrega a quien lo pide. La pantalla obtiene
  el ViewModel con `koinViewModel()`.
- **String resources** (`res/values/strings.xml`) — todos los textos visibles
  de la kata, con el prefijo `kata_api_`. La pantalla los lee con
  `stringResource()`.

## Arquitectura

La kata se organiza en tres capas más un módulo de inyección de dependencias.
Las dependencias apuntan siempre hacia el dominio: `data` y `ui` conocen a
`domain`, pero `domain` no conoce a nadie, y `ui` nunca importa nada de `data`
salvo el repositorio que recibe el ViewModel. `di` es el único paquete que
puede importar de todas las capas, porque su trabajo es conectarlas.

Fuera de la kata hay dos piezas compartidas que la completan:
`DojoApplication.kt` (arranca Koin y registra el módulo) y
`res/values/strings.xml` (los textos `kata_api_*`).

```
kata_api/
├── KataApi.md                 ← este enunciado
├── densho/                    ← referencia completa y comentada
│   ├── di/                    ← módulo de Koin: cómo se construye cada pieza
│   │   └── PokemonModule.kt
│   ├── data/                  ← red y traducción a dominio
│   │   ├── PokemonApiService.kt
│   │   ├── PokemonDto.kt
│   │   ├── PokemonMapper.kt
│   │   └── PokemonRepository.kt
│   ├── domain/                ← modelo propio de la app, sin dependencias
│   │   └── Pokemon.kt
│   └── ui/                    ← estado de pantalla, ViewModel y Compose
│       ├── PokemonUiState.kt
│       ├── PokemonViewModel.kt
│       └── PokemonScreen.kt
└── practice/                  ← misma estructura, escrita por vos desde cero
```

## Cómo encajan las piezas

```
PokemonScreen  ──►  PokemonViewModel  ──►  PokemonRepository  ──►  PokemonApiService  ──►  PokeAPI
      │                    │                       │                        │
      │                    │                       └─ Result<Pokemon>       └─ PokemonDto  (forma del JSON)
      │                    │                          (mapea PokemonDto.toDomain() antes de devolver)
      │                    └─ StateFlow<PokemonUiState>
      └─ observa el StateFlow y dibuja según el estado

PokemonModule (Koin)  ──►  construye Retrofit, PokemonApiService, PokemonRepository y PokemonViewModel
                           y los entrega por constructor; la pantalla pide el ViewModel con koinViewModel()
```

| Capa     | Archivo                | Responsabilidad                                                                                   |
|----------|------------------------|---------------------------------------------------------------------------------------------------|
| `di`     | `PokemonModule.kt`     | Módulo de Koin: declara cómo se construye cada pieza y de qué depende (`single`, `viewModel`).    |
| `data`   | `PokemonApiService.kt` | Declara *qué* se le pide al servidor. Solo interfaz; Retrofit genera la implementación.            |
| `data`   | `PokemonDto.kt`        | La forma exacta del JSON como clases de Kotlin.                                                   |
| `data`   | `PokemonMapper.kt`     | `PokemonDto.toDomain()`: traduce el DTO de red al modelo de dominio.                              |
| `data`   | `PokemonRepository.kt` | Normaliza la entrada, llama al servicio, mapea a `Pokemon` y devuelve `Result<Pokemon>`.          |
| `domain` | `Pokemon.kt`           | El modelo de dominio inmutable; lo único que usa el resto de la app.                              |
| `ui`     | `PokemonUiState.kt`    | Los cuatro estados de la pantalla, como `sealed interface`; `Error` lleva un `@StringRes`.        |
| `ui`     | `PokemonViewModel.kt`  | Recibe el repositorio, traduce el `Result` a `PokemonUiState` y cancela la búsqueda anterior.     |
| `ui`     | `PokemonScreen.kt`     | Pantalla Compose: textos de `strings.xml`, render del estado y un `@Preview` por estado.          |

## La capa de UI: Jetpack Compose

La pantalla sigue el patrón MVVM (Model–View–ViewModel): la UI delega los
eventos del usuario al ViewModel y se redibuja cuando cambia el estado que
observa, sin manejar ella misma la lógica de red.

- **`PokemonScreen`** es *stateful*: obtiene el `PokemonViewModel` con
  `koinViewModel()` (el ViewModel tiene parámetros en el constructor, así que
  la factory por defecto de `viewModel()` no sabría crearlo), colecciona su
  `StateFlow` con `collectAsStateWithLifecycle()` (deja de recolectar cuando
  la pantalla pasa a segundo plano) y guarda el texto de búsqueda con
  `remember { mutableStateOf(...) }`.
- **`PokemonScreenContent`** es *stateless*: recibe el estado y los callbacks
  como parámetros, sin depender del ViewModel ni del ciclo de vida. Esta
  separación es lo que permite tener un `@Preview` por cada uno de los cuatro
  estados (Initial, Loading, Error, Success) sin red, sin ViewModel y sin Koin.
- El `when (uiState)` sobre el `PokemonUiState` decide qué dibujar (como
  `uiState` es un parámetro, el compilador hace smart cast en cada rama):
  nada en Initial, un `CircularProgressIndicator` en Loading, el mensaje de
  error en Error, y una `PokemonCard` con el `Pokemon` en Success. No lleva
  rama `else`: al ser `sealed`, el compilador verifica que estén los cuatro.
- Todos los textos salen de `strings.xml` con `stringResource()`, incluido
  el mensaje de error, que el ViewModel emite como
  `R.string.kata_api_error_fetch`.
- **Coil** (`AsyncImage`) carga el sprite del Pokémon desde su URL.

## La práctica

En `densho/` están los archivos de referencia: completos, y con una nota al
final de cada uno que explica qué hace, por qué existe, por qué depende de lo
que importa y el porqué de cada decisión de diseño. En `practice/` se rehace
lo mismo desde cero.

### Reglas

1. **Desde cero.** No copies ni tengas el densho abierto mientras escribís.
   Consultalo al terminar cada paso, para comparar.
2. **Misma estructura.** Usá los mismos paquetes (`di/`, `data/`, `domain/`,
   `ui/`) y los mismos nombres de archivo que el densho, así la comparación es
   archivo por archivo.
3. **`practice/` no importa de `densho/`.** Si mientras avanzás usás una pieza
   del densho como muleta (por ejemplo, su repositorio), reemplazala por la
   tuya antes de dar la kata por terminada.
4. **Sin notas de cierre.** Las notas viven solo en el densho. En la práctica,
   comentá solo lo que te sirva a vos, en inglés.
5. **Piezas compartidas.** `strings.xml` y `DojoApplication` no son del densho
   ni de la práctica: reutilizá los textos `kata_api_*` que ya existen y
   registrá tu módulo de Koin en `DojoApplication` cuando llegues a ese paso.

### Pasos

Se construye de abajo hacia arriba: primero lo que no depende de nada, al
final lo que depende de todo. Cada paso tiene su criterio de "listo".

1. **`data/PokemonDto.kt`** — `PokemonDto` y `SpritesDto`.
   *Listo cuando:* refleja la forma del JSON, mapea `front_default` con
   `@SerializedName` y el sprite es nullable.
2. **`data/PokemonApiService.kt`** — la interfaz de Retrofit.
   *Listo cuando:* tiene un `@GET` con `@Path`, es `suspend` y devuelve
   `PokemonDto`.
3. **`domain/Pokemon.kt`** — el modelo de dominio.
   *Listo cuando:* es una `data class` con propiedades `val` y no importa nada
   de Retrofit, Gson, Compose ni Android.
4. **`data/PokemonMapper.kt`** — la función de extensión `PokemonDto.toDomain()`.
   *Listo cuando:* aplana `sprites.frontDefault` en `imageUrl`.
5. **`data/PokemonRepository.kt`** — `suspend fun getPokemon(nameOrId: String): Result<Pokemon>`.
   *Listo cuando:* recibe el servicio por constructor, normaliza la entrada
   (`trim()` + `lowercase()`), mapea con `toDomain()`, devuelve
   `Result.success`/`Result.failure` y relanza `CancellationException`.
6. **`ui/PokemonUiState.kt`** — la `sealed interface` con los cuatro estados.
   *Listo cuando:* `Initial` y `Loading` son `data object`, `Error` lleva un
   `@StringRes val messageRes: Int` y `Success` lleva un `Pokemon` (no el DTO).
7. **`ui/PokemonViewModel.kt`** — el ViewModel.
   *Listo cuando:* recibe `PokemonRepository` por constructor (sin importar
   Retrofit), expone un `StateFlow<PokemonUiState>` de solo lectura (backing
   property privada), `search(nameOrId)` ignora entradas vacías, cancela el
   `Job` de la búsqueda anterior antes de lanzar la nueva, emite `Loading`
   antes de llamar al repositorio, usa `onSuccess`/`onFailure` dentro de
   `viewModelScope.launch` y en el error emite `R.string.kata_api_error_fetch`.
8. **`di/PokemonModule.kt`** — el módulo de Koin.
   *Listo cuando:* declara con `single` Retrofit, el `PokemonApiService` y el
   `PokemonRepository`, y con `viewModel` el `PokemonViewModel`, pasando cada
   dependencia con `get()`.
9. **`ui/PokemonScreen.kt`** — la pantalla, siguiendo
   `.cursor/rules/screen-creation.md`.
   *Listo cuando:* hay un `PokemonScreen` *stateful* que obtiene el ViewModel
   con `koinViewModel()` y un `PokemonScreenContent` *stateless*, el `when` no
   tiene `else`, todos los textos salen de `stringResource()` y hay un
   `@Preview` por cada estado.
10. **Conectar y probar.**
    - En `DojoApplication`, importá tu módulo con un alias
      (`import ...kata_api.practice.di.pokemonModule as kataApiPracticeModule`)
      y sumalo a `modules(...)`, al lado del módulo del densho.
    - En `MainActivity`, cambiá el import de `densho.ui.PokemonScreen` por
      `practice.ui.PokemonScreen`.

    Verificá:
    - `ditto` y `25` muestran el Pokémon.
    - `  Pikachu ` (mayúsculas y espacios) también funciona.
    - `missingno` muestra el error.
    - En modo avión se muestra el error y la app no se cierra.
    - Al rotar la pantalla el resultado se mantiene.
    - Buscar `ditto` y enseguida `pikachu` termina mostrando a pikachu, nunca
      a ditto.

### Autoevaluación

Antes de leer las notas del densho, respondé de memoria:

- ¿Por qué `@Path` y no `@Query`?
- ¿Qué pasa si PokeAPI manda `null` en un campo declarado no nullable?
- ¿Por qué el mapper es una función de extensión y vive en `data/`?
- ¿Por qué el repositorio devuelve `Result` y no `PokemonUiState`?
- ¿Por qué hay que relanzar `CancellationException`?
- ¿Por qué `PokemonUiState.Error` lleva un id de recurso y no un `String`?
- ¿Por qué `MutableStateFlow` privado y `StateFlow` público?
- ¿Por qué se guarda el `Job` y se cancela la búsqueda anterior?
- ¿Por qué el ViewModel recibe el repositorio por constructor y quién lo construye?
- ¿Por qué el `when` sobre el estado no lleva `else`?
- ¿Qué permite la separación entre `PokemonScreen` y `PokemonScreenContent`?

### Respuestas

Leelas recién después de haber respondido. Cada respuesta resume una sección
de la nota del archivo indicado; ahí está la explicación completa.

1. **¿Por qué `@Path` y no `@Query`?** (`PokemonApiService`)
   PokeAPI identifica cada recurso por su posición en la ruta
   (`.../pokemon/ditto`), no por parámetros de búsqueda. `@Path` reemplaza el
   marcador `{nameOrId}` dentro de la ruta; `@Query` agregaría
   `?nameOrId=ditto` al final, un formato que este endpoint ignora.

2. **¿Qué pasa si PokeAPI manda `null` en un campo declarado no nullable?**
   (`PokemonDto`)
   Gson crea los objetos por reflexión y no respeta la nulabilidad de Kotlin:
   guarda `null` igual, sin error al parsear. El crash
   (`NullPointerException`) aparece más tarde, donde se usa el valor, lejos
   del origen del problema. Por eso hay que declarar nullable (`String?`) todo
   campo que la API pueda mandar vacío, como `front_default`.

3. **¿Por qué el mapper es una función de extensión y vive en `data/`?**
   (`PokemonMapper`)
   Extensión: el DTO solo describe el JSON y no debe conocer al modelo de
   dominio; la extensión agrega el mapeo desde afuera sin acoplarlos, y se lee
   natural (`dto.toDomain()`). En `data/`: las dependencias apuntan de `data`
   hacia `domain`. La capa de datos puede conocer al dominio, pero el dominio
   nunca conoce al DTO, así que la traducción tiene que vivir del lado de
   `data`.

4. **¿Por qué el repositorio devuelve `Result` y no `PokemonUiState`?**
   (`PokemonRepository`)
   `PokemonUiState` es un concepto de presentación: incluye `Loading`, que no
   significa nada para un repositorio. Devolverlo acoplaría la capa de datos a
   una pantalla concreta y no se podría reutilizar desde otra. `Result` es de
   la librería estándar y expresa solo "éxito o fallo"; el ViewModel es quien
   lo traduce al estado de la UI con `onSuccess`/`onFailure`.

5. **¿Por qué hay que relanzar `CancellationException`?**
   (`PokemonRepository`)
   Las corrutinas se detienen de forma cooperativa lanzando
   `CancellationException`. La petición se cancela cuando el ViewModel se
   destruye y cuando llega una búsqueda nueva antes de que termine la
   anterior. Atrapar esa excepción con `catch (e: Exception)` la convertiría
   en un `Result.failure`: la búsqueda vieja pisaría el estado con un error
   falso y seguiría ejecutando código que debía detenerse. Por eso se relanza
   antes del catch genérico, y por eso no se usa `runCatching`, que también
   se la tragaría.

6. **¿Por qué `PokemonUiState.Error` lleva un id de recurso y no un
   `String`?** (`PokemonUiState`, `PokemonViewModel`)
   Los textos visibles viven en `strings.xml`, donde se traducen y corrigen
   sin tocar código. Resolver un recurso requiere un `Context`, y el
   ViewModel no debe guardar uno: sobrevive a la Activity y la retendría en
   memoria. Por eso emite solo el id (`R.string.kata_api_error_fetch`) y la
   pantalla lo resuelve con `stringResource()`. `@StringRes` documenta que
   ese `Int` es un `R.string` y deja que el lint marque si se pasa otra cosa.

7. **¿Por qué `MutableStateFlow` privado y `StateFlow` público?**
   (`PokemonViewModel`)
   Por el flujo unidireccional de datos (UDF): el estado baja del ViewModel a
   la UI y los eventos suben de la UI al ViewModel (`search()`). Si la UI
   pudiera escribir el estado, cualquiera podría cambiar la pantalla sin pasar
   por la lógica del ViewModel. La backing property `_uiState` es privada
   (solo el ViewModel escribe) y `asStateFlow()` expone una vista de solo
   lectura.

8. **¿Por qué se guarda el `Job` y se cancela la búsqueda anterior?**
   (`PokemonViewModel`)
   Sin cancelar, dos búsquedas seguidas corren en paralelo y gana la que
   termina última, no la más nueva: buscar `ditto` y enseguida `pikachu`
   podría terminar mostrando a ditto. `launch` devuelve un `Job`; cancelar el
   anterior garantiza que solo la última búsqueda escribe el estado. Funciona
   junto con el repositorio: como relanza la `CancellationException`, la
   búsqueda cancelada no llega a `onFailure` y no pisa el estado con un error.

9. **¿Por qué el ViewModel recibe el repositorio por constructor y quién lo
   construye?** (`PokemonModule`, `PokemonViewModel`, `PokemonScreen`)
   Por inyección de dependencias: cada clase declara qué necesita y no sabe
   cómo se fabrica, así se puede reemplazar (un repositorio falso en un test)
   sin tocarla. Lo construye Koin según `PokemonModule`, que vive en `di/`
   porque es el único archivo que conoce a la vez `data` y `ui`. Retrofit, el
   servicio y el repositorio son `single` (una instancia para toda la app);
   el ViewModel se declara con `viewModel`, porque su vida la maneja Android.
   La pantalla lo pide con `koinViewModel()`: la factory por defecto de
   `viewModel()` solo sabe crear ViewModels sin parámetros.

10. **¿Por qué el `when` sobre el estado no lleva `else`?**
    (`PokemonScreen`, `PokemonUiState`)
    Porque `PokemonUiState` es `sealed`: el compilador conoce todos sus
    subtipos y verifica que el `when` contemple los cuatro. Si mañana se agrega
    un quinto estado, el compilador marca cada `when` que no lo maneja. Un
    `else` silenciaría ese chequeo y el estado nuevo pasaría sin aviso.

11. **¿Qué permite la separación entre `PokemonScreen` y
    `PokemonScreenContent`?** (`PokemonScreen`)
    `PokemonScreen` es *stateful*: obtiene el ViewModel y colecciona su
    `StateFlow`, así que no se puede dibujar sin un ViewModel real.
    `PokemonScreenContent` es *stateless*: recibe el estado y los callbacks por
    parámetro y no depende del ViewModel ni del ciclo de vida. Eso permite un
    `@Preview` por cada estado, alimentado con datos falsos, sin red y sin
    ViewModel.
