package app.matdev.dojo_kotlin.kata_api.densho.di

import app.matdev.dojo_kotlin.kata_api.densho.data.PokemonApiService
import app.matdev.dojo_kotlin.kata_api.densho.data.PokemonRepository
import app.matdev.dojo_kotlin.kata_api.densho.ui.PokemonViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val pokemonModule = module {
    single {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single { get<Retrofit>().create(PokemonApiService::class.java) }
    single { PokemonRepository(pokemonApiService = get()) }
    viewModel { PokemonViewModel(repository = get()) }
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Declara, con Koin, cómo se construye cada pieza de la kata y de qué
 * depende: Retrofit, el PokemonApiService que Retrofit genera, el
 * PokemonRepository que usa ese servicio y el PokemonViewModel que usa ese
 * repositorio. Es el único lugar donde se escriben constructores de las
 * capas; el resto del código solo declara lo que necesita recibir.
 *
 * ¿Por qué es necesario?
 *
 * Sin un módulo de inyección de dependencias, alguien tiene que construir el
 * grafo a mano, y el candidato natural es el ViewModel: terminaría importando
 * Retrofit y Gson, conociendo la baseUrl y creando una instancia nueva de
 * Retrofit por cada ViewModel. Con el módulo, cada clase recibe sus
 * dependencias por constructor y no sabe cómo se fabrican, lo que permite
 * reemplazarlas (por ejemplo, un repositorio falso en un test) sin tocar la
 * clase.
 *
 * ¿Por qué depende de PokemonApiService, PokemonRepository y
 * PokemonViewModel?
 *
 * Son las tres piezas de la kata que alguien tiene que construir: el
 * servicio sale de Retrofit, el repositorio necesita al servicio y el
 * ViewModel necesita al repositorio. El módulo es el único archivo que
 * conoce a la vez la capa de datos y la de UI, y por eso vive en su propio
 * paquete di/ y no dentro de data/ ni de ui/: si viviera en una capa, esa
 * capa pasaría a depender de la otra.
 * Pokemon, PokemonDto y PokemonUiState no aparecen porque son datos que se
 * crean en tiempo de ejecución, no servicios que se inyectan.
 *
 * ¿Por qué single para Retrofit, el servicio y el repositorio?
 *
 * single crea una única instancia la primera vez que se pide y la reutiliza
 * durante toda la vida de la app. Construir Retrofit es caro (arma el
 * cliente HTTP y el converter) y ninguna de estas tres piezas guarda estado
 * propio de una pantalla, así que compartirlas es seguro y eficiente.
 *
 * ¿Por qué viewModel y no single para PokemonViewModel?
 *
 * Un ViewModel no puede ser un singleton: su vida la maneja Android, que lo
 * crea para una pantalla, lo conserva durante las rotaciones y lo destruye
 * cuando la pantalla se cierra (cancelando su viewModelScope). La
 * declaración viewModel le entrega a Koin la construcción, pero deja que el
 * ViewModelStore de Android decida cuándo crear uno nuevo y cuándo
 * reutilizar el existente. Desde la pantalla se obtiene con koinViewModel().
 *
 * ¿Por qué get() y los parámetros con nombre?
 *
 * get() le pide a Koin la instancia del tipo que espera ese parámetro: el
 * compilador infiere el tipo por el lugar donde se usa. En
 * get<Retrofit>().create(...) el resultado se usa directamente como receptor
 * de create(), así que no hay de dónde deducirlo y hay que escribirlo
 * explícito. Nombrar los parámetros
 * (pokemonApiService = get()) hace visible en el módulo qué dependencia va a
 * cada lugar, que es justamente lo que este archivo documenta.
 *
 * ¿Por qué Koin?
 *
 * Es un framework de inyección de dependencias en Kotlin puro, sin
 * generación de código ni anotaciones: el grafo se lee como código común.
 * Para una kata eso lo hace más fácil de seguir que Hilt, que resuelve lo
 * mismo con anotaciones y procesamiento en tiempo de compilación. El módulo
 * se registra una sola vez al iniciar la app, en DojoApplication.
 *
 * La contracara de no generar código es que el grafo se valida en tiempo de
 * ejecución: si el módulo no está registrado en DojoApplication, o falta la
 * definición de alguna dependencia, el proyecto compila igual y la app falla
 * al pedir esa pieza con NoDefinitionFoundException.
 */
