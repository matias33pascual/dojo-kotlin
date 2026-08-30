package app.matdev.dojo_kotlin.kata_api.densho.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.matdev.dojo_kotlin.R
import app.matdev.dojo_kotlin.kata_api.densho.data.PokemonRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PokemonUiState>(PokemonUiState.Initial)
    val uiState: StateFlow<PokemonUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun search(nameOrId: String) {
        if (nameOrId.isBlank()) return
        // Solo importa la última búsqueda: la anterior se cancela antes de lanzar la nueva.
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = PokemonUiState.Loading
            repository.getPokemon(nameOrId)
                .onSuccess { pokemon -> _uiState.value = PokemonUiState.Success(pokemon) }
                .onFailure { _uiState.value = PokemonUiState.Error(R.string.kata_api_error_fetch) }
        }
    }
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Es la capa de presentación de la kata. Está entre el repositorio y la
 * pantalla: guarda el estado actual de la pantalla en un StateFlow, expone
 * search() para que la UI dispare búsquedas, y sobrevive a los cambios de
 * configuración (como la rotación) porque extiende ViewModel.
 *
 * ¿Por qué es necesario?
 *
 * Sin ViewModel, el composable llamaría al repositorio directamente. Eso
 * mezcla lógica de negocio con lógica de UI y pierde el estado al rotar (la
 * Activity se destruye y se recrea; el ViewModel no). Separarlos también
 * facilita los tests: el ViewModel se puede probar sin ningún composable.
 *
 * ¿Por qué depende de PokemonRepository, PokemonUiState y R?
 *
 * El repositorio es su única fuente de datos; el ViewModel nunca habla con
 * la red directamente. PokemonUiState, que vive en el mismo paquete, es el
 * vocabulario con el que le habla a la pantalla. R solo aporta el id del
 * texto de error (ver "¿Por qué el error lleva un id de recurso...?" abajo).
 * No importa Retrofit, Gson ni PokemonApiService: no sabe cómo se construye
 * el repositorio.
 *
 * ¿Por qué el repositorio llega por el constructor?
 *
 * Es inyección de dependencias: el ViewModel declara qué necesita y Koin se
 * lo entrega, según lo definido en PokemonModule. Así el ViewModel no conoce
 * la baseUrl ni el converter, no crea su propia instancia de Retrofit, y en
 * un test se le puede pasar un repositorio que devuelva un Result fijo, sin
 * red. La pantalla lo obtiene con koinViewModel() en lugar de viewModel(),
 * porque la factory por defecto de Android solo sabe crear ViewModels sin
 * parámetros.
 *
 * ¿Por qué StateFlow y no LiveData?
 *
 * StateFlow es la opción idiomática de Kotlin puro. Funciona fuera de
 * Android (tests unitarios comunes), se integra naturalmente con corrutinas,
 * y Compose lo soporta de primera mano con collectAsStateWithLifecycle().
 * Siempre tiene un valor actual, así la pantalla tiene algo para dibujar
 * desde el primer frame.
 *
 * ¿Por qué MutableStateFlow privado y StateFlow público (asStateFlow)?
 *
 * Esto es UDF (Unidirectional Data Flow): el estado viaja en un solo
 * sentido, del ViewModel a la UI, y los eventos viajan en el sentido
 * contrario, de la UI al ViewModel (llamando a search()). Si la UI pudiera
 * escribir el estado directamente, el flujo dejaría de ser unidireccional:
 * cualquiera podría cambiar la pantalla sin pasar por la lógica del
 * ViewModel, y el estado se volvería difícil de rastrear. La backing
 * property mutable (_uiState) es privada, así solo el ViewModel cambia el
 * estado, y asStateFlow() expone una vista de solo lectura que la UI puede
 * observar pero no mutar.
 *
 * ¿Por qué se guarda el Job y se cancela la búsqueda anterior?
 *
 * launch devuelve un Job que representa a la corrutina en curso. Si el
 * usuario busca "ditto" y enseguida "pikachu", sin cancelar habría dos
 * peticiones en paralelo y ganaría la que termine última, no la más nueva:
 * la pantalla podría terminar mostrando a ditto. Cancelar el Job anterior
 * garantiza que solo la última búsqueda puede escribir el estado. Esto
 * funciona junto con PokemonRepository: al cancelarse, el repositorio relanza
 * la CancellationException en lugar de devolver Result.failure, así que la
 * búsqueda cancelada no llega a onFailure y no pisa el estado con un error
 * falso.
 *
 * ¿Por qué se emite Loading antes de llamar al repositorio?
 *
 * La llamada al repositorio se suspende mientras la petición está en curso.
 * Sin emitir Loading primero, la pantalla quedaría congelada en el estado
 * anterior hasta que llegue la respuesta. Loading permite mostrar un
 * indicador de progreso.
 *
 * ¿Por qué onSuccess/onFailure sobre el Result del repositorio?
 *
 * El ViewModel es quien traduce el resultado de la capa de datos al
 * vocabulario de la UI. onSuccess y onFailure ejecutan su lambda solo si el
 * Result es, respectivamente, éxito o fallo; encadenarlas evita un if/else o
 * un try/catch adicional y deja explícito que ambos casos están cubiertos.
 *
 * ¿Por qué el error lleva un id de recurso y no un String?
 *
 * Los textos visibles viven en res/values/strings.xml, donde se pueden
 * traducir y revisar sin tocar código. Para resolver un recurso hace falta un
 * Context, y un ViewModel no debe guardar uno: sobrevive a la Activity y la
 * retendría en memoria. Por eso el ViewModel emite solo el id
 * (R.string.kata_api_error_fetch) y la pantalla lo resuelve con
 * stringResource(), que sí tiene acceso al Context y además se actualiza si
 * cambia el idioma del dispositivo.
 *
 * ¿Por qué viewModelScope?
 *
 * Es un scope de corrutinas atado a la vida del ViewModel: cuando el
 * ViewModel se destruye, se cancelan todas las corrutinas lanzadas en él, así
 * ninguna petición sigue corriendo (ni escribe estado) para una pantalla que
 * ya no existe.
 */
