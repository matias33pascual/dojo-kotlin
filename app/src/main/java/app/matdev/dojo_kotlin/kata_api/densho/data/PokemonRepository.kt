package app.matdev.dojo_kotlin.kata_api.densho.data

import app.matdev.dojo_kotlin.kata_api.densho.domain.Pokemon
import kotlin.coroutines.cancellation.CancellationException

class PokemonRepository(private val pokemonApiService: PokemonApiService) {
    suspend fun getPokemon(nameOrId: String): Result<Pokemon> {
        return try {
            // PokeAPI solo reconoce nombres en minúscula y sin espacios alrededor.
            val dto = pokemonApiService.getPokemon(nameOrId.trim().lowercase())
            Result.success(dto.toDomain())
        } catch (e: CancellationException) {
            // La cancelación no es un fallo: se relanza para que la corrutina se detenga.
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Es el límite entre la red y el resto de la app. Recibe un pedido ("dame
 * este Pokémon"), normaliza la entrada, llama al servicio de red, mapea el
 * DTO al modelo de dominio y envuelve el resultado en un Result: éxito con el
 * Pokemon, o fallo con la excepción.
 *
 * ¿Por qué es necesario?
 *
 * Separa responsabilidades. PokemonApiService solo sabe hablar HTTP; el
 * repositorio es el único lugar que decide qué hacer cuando falla la red,
 * normaliza la entrada y traduce los datos de red a datos de dominio. El
 * resto del código nunca maneja excepciones sueltas ni ve la forma del JSON.
 *
 * ¿Por qué depende de PokemonApiService, Pokemon y toDomain()?
 *
 * PokemonApiService es su fuente de datos. Se recibe por el constructor
 * (inyección de dependencias): el repositorio no construye su propia
 * instancia de Retrofit, se la da hecha Koin (ver PokemonModule), así un
 * test le puede pasar un servicio falso. Pokemon es lo que devuelve, y
 * toDomain() (PokemonMapper) es cómo pasa de uno a otro.
 *
 * ¿Por qué Result<Pokemon> y no PokemonUiState?
 *
 * PokemonUiState pertenece a la capa de presentación (incluye Loading, que no
 * significa nada para un repositorio: solo el ViewModel sabe cuándo mostrar
 * un indicador de carga). Si el repositorio devolviera PokemonUiState, la
 * capa de datos quedaría acoplada a la UI y no se podría reutilizar desde
 * otra pantalla. Result es un tipo de la librería estándar de Kotlin que
 * expresa "éxito o fallo" sin saber nada de pantallas: el vocabulario
 * correcto para el límite entre datos y presentación. El ViewModel traduce
 * ese Result al PokemonUiState que entiende la UI.
 *
 * ¿Por qué se relanza CancellationException?
 *
 * Las corrutinas se detienen de forma cooperativa lanzando
 * CancellationException. La petición se cancela en dos casos: cuando el
 * ViewModel se destruye (viewModelScope cancela sus corrutinas) y cuando el
 * usuario lanza una búsqueda nueva antes de que termine la anterior
 * (PokemonViewModel cancela el Job previo). Atrapar esa excepción como un
 * fallo más convertiría la cancelación en un Result.failure: la búsqueda
 * vieja pisaría el estado con un error falso y seguiría ejecutando código
 * que debería haberse detenido. Por el mismo motivo se usa
 * try/catch y no runCatching, que también se tragaría la cancelación.
 *
 * ¿Por qué se captura Exception genérica?
 *
 * Para el alcance de la kata alcanza con "funcionó / no funcionó".
 *
 * Más allá de la kata
 *
 * - Distinguir tipos de error (sin conexión, 404, timeout) y mapear cada uno
 *   a un mensaje distinto.
 */
