package app.matdev.dojo_kotlin.kata_api.densho.data

import retrofit2.http.GET
import retrofit2.http.Path

interface PokemonApiService {
    @GET("pokemon/{nameOrId}")
    suspend fun getPokemon(
        @Path("nameOrId") nameOrId: String
    ): PokemonDto
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Declara el contrato de red de la kata: qué endpoint se llama y qué
 * devuelve. Es solo una interfaz, sin implementación: Retrofit genera la
 * implementación real en tiempo de ejecución a partir de estas anotaciones.
 *
 * ¿Por qué es necesario?
 *
 * Retrofit necesita un único lugar, tipado, donde estén declaradas todas las
 * llamadas HTTP. Al ser una interfaz, el repositorio depende de una
 * abstracción y no de detalles de red: en un test se le puede pasar una
 * implementación falsa sin tocar Retrofit.
 *
 * ¿Por qué depende de PokemonDto?
 *
 * El tipo de retorno le dice a Retrofit en qué clase convertir el JSON de la
 * respuesta (usando el converter de Gson configurado al construir Retrofit).
 * Sin ese tipo, la respuesta sería texto sin estructura.
 *
 * ¿Por qué @GET?
 *
 * Consultar un Pokémon no modifica nada en el servidor; solo se leen datos.
 * Ese es exactamente el caso de uso del verbo GET. Para crear o modificar un
 * recurso se usaría @POST, @PUT o @PATCH.
 *
 * ¿Por qué el path "pokemon/{nameOrId}" y @Path?
 *
 * Es una ruta relativa que se concatena a la baseUrl de Retrofit
 * ("https://pokeapi.co/api/v2/") y forma
 * "https://pokeapi.co/api/v2/pokemon/{nameOrId}". PokeAPI identifica cada
 * recurso por su posición en la ruta, no por parámetros de búsqueda. Por eso
 * se usa @Path (reemplaza el marcador en la ruta) y no @Query (que agregaría
 * "?nameOrId=...", un formato que este endpoint ignora).
 *
 * ¿Por qué suspend?
 *
 * La llamada corre dentro de una corrutina y se suspende mientras el dato
 * viaja por la red, así el hilo principal nunca se bloquea. Retrofit soporta
 * funciones suspend de forma nativa: no hacen falta callbacks ni Call<T>.
 */
