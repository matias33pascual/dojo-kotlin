package app.matdev.dojo_kotlin.kata_api.densho.domain

data class Pokemon(
    val id: Int,
    val name: String,
    val order: Int,
    val imageUrl: String?
)

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Es el modelo de dominio de la kata: la representación de un Pokémon con la
 * que trabaja la app, independiente de cómo PokeAPI estructura su JSON.
 *
 * ¿Por qué es necesario?
 *
 * PokemonDto refleja la respuesta de red (SpritesDto anidado, la
 * organización de campos propia del JSON). La UI no debería depender de esos
 * detalles: si cambia el formato del JSON, o se reemplaza Retrofit por otra
 * librería, la UI no debería enterarse. Pokemon es ese punto de desacople:
 * solo tiene lo que la pantalla necesita mostrar.
 *
 * ¿Por qué no depende de nada?
 *
 * El dominio es el centro de la arquitectura: la capa de datos y la de UI
 * dependen de él, y él no depende de ninguna. No importa nada de Retrofit,
 * Gson, Compose ni Android, lo que además lo hace trivial de usar en tests
 * unitarios comunes.
 *
 * ¿Por qué imageUrl como un único String nullable y no un objeto de sprites?
 *
 * La UI solo dibuja un sprite (el frontal). El dominio no debería cargar con
 * toda la estructura de SpritesDto si no se usa nada más; aplanar el dato
 * durante el mapeo es trabajo de la capa de datos. Sigue siendo nullable
 * porque el sprite puede faltar.
 *
 * ¿Por qué una data class con propiedades val?
 *
 * El modelo es inmutable: un Pokemon no cambia después de creado, así que se
 * puede compartir sin riesgo entre corrutinas y comparar por valor (equals
 * se genera solo), algo que Compose aprovecha para evitar recomposiciones
 * innecesarias.
 */
