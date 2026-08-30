package app.matdev.dojo_kotlin.kata_api.densho.data

import app.matdev.dojo_kotlin.kata_api.densho.domain.Pokemon

fun PokemonDto.toDomain(): Pokemon = Pokemon(
    id = id,
    name = name,
    order = order,
    imageUrl = sprites.frontDefault
)

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Traduce un PokemonDto (la forma de la respuesta de red) a un Pokemon (el
 * modelo de dominio que usa el resto de la app).
 *
 * ¿Por qué es necesario?
 *
 * Es el único lugar del código que conoce ambas formas a la vez: la de la red
 * y la del dominio. Concentrar la traducción acá evita que ese conocimiento
 * se disperse (por ejemplo, que la UI tenga que saber que el sprite frontal
 * vive en sprites.frontDefault).
 *
 * ¿Por qué depende de PokemonDto y de Pokemon?
 *
 * Son los dos extremos de la traducción. El mapper vive en la capa de datos
 * porque la capa de datos puede conocer al modelo de dominio, mientras que el
 * dominio nunca debe conocer al DTO: las dependencias apuntan de data hacia
 * domain, nunca al revés.
 *
 * ¿Por qué una función de extensión y no un método dentro de PokemonDto?
 *
 * PokemonDto solo debería describir el JSON, no conocer el modelo de dominio.
 * Una función de extensión agrega el comportamiento de mapeo desde afuera,
 * sin acoplar el DTO al dominio, y aun así se lee natural donde se usa:
 * dto.toDomain().
 */
