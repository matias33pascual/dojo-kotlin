package app.matdev.dojo_kotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import app.matdev.dojo_kotlin.kata_api.densho.ui.PokemonScreen
import app.matdev.dojo_kotlin.ui.theme.DojoKotlinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DojoKotlinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PokemonScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Define la única Activity de la app, el punto de entrada del launcher
 * declarado en AndroidManifest.xml (intent filter MAIN/LAUNCHER). Activa el
 * dibujo edge-to-edge y le entrega la ventana a Compose con setContent:
 * DojoKotlinTheme, un Scaffold y la pantalla de la kata en curso.
 *
 * ¿Por qué es necesario?
 *
 * Android muestra UI a través de Activities; un composable no se puede
 * lanzar por sí solo. Este archivo es el puente entre el framework de
 * Android y el árbol de Compose, y el único lugar que decide qué pantalla de
 * kata muestra la app.
 *
 * ¿Por qué depende de PokemonScreen y DojoKotlinTheme?
 *
 * PokemonScreen es el punto de entrada de kata_api: el composable stateful
 * que obtiene su ViewModel con koinViewModel(). MainActivity no sabe nada
 * del ViewModel, del repositorio ni de Koin; solo ubica la pantalla. Para
 * correr la práctica en lugar del densho, el import cambia de
 * densho.ui.PokemonScreen a practice.ui.PokemonScreen (ver KataApi.md).
 * DojoKotlinTheme aplica los colores y la tipografía Material 3 de ui/theme
 * a todo lo que queda debajo.
 *
 * ¿Por qué MainActivity no inicia Koin?
 *
 * Cuando corre onCreate(), DojoApplication ya inició Koin, así que la
 * pantalla puede pedir su ViewModel directamente. onCreate() se vuelve a
 * ejecutar cada vez que la Activity se recrea (al rotar, por ejemplo), y un
 * segundo startKoin fallaría con KoinApplicationAlreadyStartedException.
 *
 * ¿Por qué se le pasa innerPadding a la pantalla?
 *
 * enableEdgeToEdge() deja que la app dibuje detrás de la barra de estado y
 * de la barra de navegación. Scaffold mide esas barras y las informa como
 * innerPadding; aplicarlo con el modifier de la pantalla evita que el
 * contenido quede dibujado debajo de ellas.
 */
