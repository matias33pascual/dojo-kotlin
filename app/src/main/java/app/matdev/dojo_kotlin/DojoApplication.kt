package app.matdev.dojo_kotlin

import android.app.Application
import app.matdev.dojo_kotlin.kata_api.densho.di.pokemonModule as kataApiDenshoModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DojoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DojoApplication)
            modules(kataApiDenshoModule)
        }
    }
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Define la clase Application de la app: el primer objeto propio que Android
 * crea al arrancar el proceso, antes que cualquier Activity. Su onCreate()
 * inicia Koin una sola vez y registra el módulo de Koin de cada kata, así el
 * grafo de dependencias está listo cuando la primera pantalla pide su
 * ViewModel.
 *
 * ¿Por qué es necesario?
 *
 * Koin solo puede resolver dependencias después de que corrió startKoin.
 * koinViewModel() busca el contenedor global de Koin; si nunca se inició, la
 * app falla en tiempo de ejecución con IllegalStateException
 * ("KoinApplication has not been started"). Android crea esta clase solo
 * porque AndroidManifest.xml la nombra en android:name=".DojoApplication";
 * sin ese atributo Android usa el Application por defecto y este onCreate()
 * nunca se ejecuta.
 *
 * ¿Por qué depende de pokemonModule?
 *
 * Es el módulo de Koin del densho de kata_api, que declara cómo se
 * construyen Retrofit, PokemonApiService, PokemonRepository y
 * PokemonViewModel. Este archivo solo sabe que el módulo existe, no conoce
 * las clases que contiene: el paquete di/ de cada kata es el que conoce sus
 * capas. startKoin y androidContext vienen de koin-android.
 *
 * ¿Por qué en Application.onCreate() y no en MainActivity?
 *
 * El Application vive lo mismo que el proceso; una Activity se destruye y se
 * vuelve a crear, por ejemplo al rotar la pantalla. startKoin inicia un
 * contenedor global (GlobalContext) y lanza
 * KoinApplicationAlreadyStartedException si se llama dos veces, así que
 * tiene que estar en código que corra exactamente una vez por proceso.
 *
 * ¿Por qué startKoin todavía no construye nada?
 *
 * modules(...) solo registra definiciones: las recetas para construir cada
 * tipo. Las instancias se crean de forma perezosa, la primera vez que
 * alguien las pide con get() o koinViewModel(). El arranque sigue siendo
 * barato sin importar cuántas katas estén registradas.
 *
 * ¿Por qué androidContext()?
 *
 * Registra el Context de la aplicación en el grafo, para que cualquier
 * definición pueda pedirlo con androidContext() (una base de datos Room,
 * SharedPreferences). Ningún módulo de kata lo usa todavía. Es el Context
 * del Application a propósito: un single que guardara el Context de una
 * Activity la retendría en memoria después de destruida.
 *
 * ¿Por qué un alias de import por módulo?
 *
 * El densho y la práctica declaran un módulo con el mismo nombre
 * (pokemonModule) en paquetes distintos. Importar cada uno con un alias
 * (kataApiDenshoModule, kataApiPracticeModule) permite registrarlos juntos
 * en modules(...) y deja claro a qué kata y a qué lado pertenece cada uno.
 * El módulo de la práctica se suma cuando la práctica llega al paso de DI
 * (ver KataApi.md). Si los dos módulos declaran el mismo tipo, como
 * Retrofit, Koin se queda con el último registrado; acá los dos son
 * equivalentes.
 */
