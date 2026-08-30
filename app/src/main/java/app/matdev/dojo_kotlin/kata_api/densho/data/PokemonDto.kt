package app.matdev.dojo_kotlin.kata_api.densho.data

import com.google.gson.annotations.SerializedName

data class PokemonDto(
    val id: Int,
    val name: String,
    val order: Int,
    val sprites: SpritesDto,
)

data class SpritesDto(
    @SerializedName("front_default") val frontDefault: String?,
)

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Describe la forma de la respuesta JSON de PokeAPI como clases de Kotlin
 * (DTO: Data Transfer Object). Cada propiedad se corresponde con un campo del
 * JSON.
 *
 * ¿Por qué es necesario?
 *
 * El converter de Gson necesita una clase destino para transformar el texto
 * JSON en objetos tipados. Con el DTO, el código lee dto.name o
 * dto.sprites.frontDefault con autocompletado y chequeo del compilador, en
 * lugar de buscar claves en un mapa por su nombre en texto.
 *
 * El DTO solo declara los campos que la app usa; PokeAPI devuelve muchos más
 * y Gson simplemente los ignora.
 *
 * ¿Por qué depende solo de Gson?
 *
 * El DTO pertenece a la capa de datos y no sabe nada del modelo de dominio ni
 * de la UI. Lo único que necesita es @SerializedName, para describir cómo se
 * mapea el JSON sobre él. Traducirlo al modelo de dominio es trabajo de
 * PokemonMapper, no del DTO.
 *
 * ¿Por qué una clase aparte para SpritesDto?
 *
 * En el JSON, "sprites" es un objeto anidado, no un valor plano. La
 * estructura de las clases refleja la del JSON, así que un objeto dentro de
 * otro se modela como una clase referenciada por otra.
 *
 * ¿Por qué @SerializedName?
 *
 * El JSON usa snake_case ("front_default") y Kotlin usa camelCase
 * ("frontDefault"). @SerializedName le dice a Gson qué clave del JSON
 * alimenta cada propiedad. Cuando los nombres ya coinciden (id, name, order)
 * la anotación no hace falta.
 *
 * ¿Por qué frontDefault es nullable (String?)?
 *
 * Algunos Pokémon no tienen sprite; en ese caso PokeAPI manda null.
 * Declararlo nullable obliga a todo el que lo use a contemplar ese caso.
 *
 * Advertencia: Gson crea los objetos por reflexión y no respeta la
 * nulabilidad de Kotlin. Si faltara en el JSON un campo no nullable como
 * name, Gson igual guardaría null y el crash aparecería más tarde, donde se
 * use el valor. Declarar bien la nulabilidad es una promesa sobre la API que
 * el compilador no puede verificar acá.
 */
