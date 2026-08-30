package app.matdev.dojo_kotlin.kata_api.densho.ui

import androidx.annotation.StringRes
import app.matdev.dojo_kotlin.kata_api.densho.domain.Pokemon

sealed interface PokemonUiState {
    data object Initial : PokemonUiState
    data object Loading : PokemonUiState
    data class Error(@StringRes val messageRes: Int) : PokemonUiState
    data class Success(val pokemon: Pokemon) : PokemonUiState
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Enumera todos los estados posibles de la pantalla al pedir un Pokémon:
 * - Initial: todavía no se pidió nada.
 * - Loading: la petición está en curso.
 * - Error: la petición falló; lleva el id del texto que se muestra.
 * - Success: la petición terminó bien; lleva el Pokemon de dominio.
 *
 * ¿Por qué es necesario?
 *
 * La UI necesita una única fuente de verdad sobre qué mostrar en cada
 * momento. En vez de variables sueltas (un Boolean isLoading, un String?
 * error, un Pokemon? data) que pueden quedar en combinaciones contradictorias
 * (cargando y con error a la vez), toda la información vive en un solo valor.
 *
 * ¿Por qué depende de Pokemon (dominio) y no de PokemonDto?
 *
 * Success lleva lo que la pantalla dibuja, y la pantalla trabaja con el
 * modelo de dominio. Referenciar el DTO acá filtraría la forma del JSON hacia
 * la capa de UI, que es justamente lo que el modelo de dominio viene a
 * evitar.
 *
 * ¿Por qué Error lleva un @StringRes Int y no un String?
 *
 * El texto del error vive en res/values/strings.xml, y resolverlo requiere
 * un Context que el ViewModel no debe tener. El estado lleva entonces solo
 * el id del recurso y la pantalla lo resuelve con stringResource(). La
 * anotación @StringRes documenta que ese Int no es un número cualquiera sino
 * un R.string, y permite que el lint marque si se le pasa otra cosa (por
 * ejemplo un R.drawable).
 *
 * ¿Por qué vive en ui/?
 *
 * Es un concepto de presentación: lo produce el ViewModel (traduciendo el
 * Result del repositorio) y lo consume la pantalla. La capa de datos nunca lo
 * ve.
 *
 * ¿Por qué una sealed interface y no un enum o clases comunes?
 *
 * - Frente a un enum: cada estado lleva datos distintos (Error lleva un
 *   id de texto, Success lleva un Pokemon). Las entradas de un enum no pueden
 *   tener datos propios de tipos distintos; una jerarquía sellada sí.
 * - Frente a clases abiertas: "sealed" significa que el compilador conoce
 *   todas las implementaciones, porque tienen que declararse en el mismo
 *   paquete y módulo (acá, en este mismo archivo). Eso permite un
 *   `when (state)` sin rama `else`: si se agrega un quinto estado, el
 *   compilador marca todos los `when` que no lo contemplan. El conjunto de
 *   estados queda cerrado y verificado.
 * - `data object` para Initial y Loading porque no llevan datos: alcanza una
 *   única instancia compartida, y `data` le da un toString() legible para
 *   logs y depuración.
 */
