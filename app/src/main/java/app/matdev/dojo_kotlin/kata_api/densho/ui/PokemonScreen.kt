package app.matdev.dojo_kotlin.kata_api.densho.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.matdev.dojo_kotlin.R
import app.matdev.dojo_kotlin.kata_api.densho.domain.Pokemon
import app.matdev.dojo_kotlin.ui.theme.DojoKotlinTheme
import coil3.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@Composable
fun PokemonScreen(
    modifier: Modifier = Modifier,
    viewModel: PokemonViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    PokemonScreenContent(
        modifier = modifier,
        uiState = uiState,
        query = query,
        onQueryChange = { query = it },
        onSearch = { viewModel.search(query) }
    )
}

@Composable
private fun PokemonScreenContent(
    uiState: PokemonUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.kata_api_search_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.kata_api_search_button))
        }
        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            PokemonUiState.Initial -> Unit
            PokemonUiState.Loading -> CircularProgressIndicator()
            is PokemonUiState.Error -> Text(
                text = stringResource(uiState.messageRes),
                color = MaterialTheme.colorScheme.error
            )
            is PokemonUiState.Success -> PokemonCard(pokemon = uiState.pokemon)
        }
    }
}

@Composable
private fun PokemonCard(pokemon: Pokemon, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            pokemon.imageUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(96.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.kata_api_pokemon_title,
                    pokemon.id,
                    pokemon.name.replaceFirstChar { it.uppercase() }
                ),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = stringResource(R.string.kata_api_pokemon_order, pokemon.order),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// region Previews

private val previewPokemon = Pokemon(
    id = 25,
    name = "pikachu",
    order = 35,
    imageUrl = null
)

@Preview(showBackground = true, name = "Initial")
@Composable
private fun PreviewInitial() {
    DojoKotlinTheme {
        PokemonScreenContent(
            uiState = PokemonUiState.Initial,
            query = "",
            onQueryChange = {},
            onSearch = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun PreviewLoading() {
    DojoKotlinTheme {
        PokemonScreenContent(
            uiState = PokemonUiState.Loading,
            query = "pikachu",
            onQueryChange = {},
            onSearch = {}
        )
    }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun PreviewError() {
    DojoKotlinTheme {
        PokemonScreenContent(
            uiState = PokemonUiState.Error(R.string.kata_api_error_fetch),
            query = "missingno",
            onQueryChange = {},
            onSearch = {}
        )
    }
}

@Preview(showBackground = true, name = "Success")
@Composable
private fun PreviewSuccess() {
    DojoKotlinTheme {
        PokemonScreenContent(
            uiState = PokemonUiState.Success(previewPokemon),
            query = "pikachu",
            onQueryChange = {},
            onSearch = {}
        )
    }
}

// endregion


/*
 * NOTA — ¿Qué hace este archivo?
 *
 * Es la capa de UI de la kata. Muestra un campo de texto y un botón para
 * buscar un Pokémon, y dibuja el resultado según el estado que emite el
 * ViewModel.
 *
 * ¿Por qué es necesario?
 *
 * La pantalla es el único lugar donde el usuario interactúa con la app.
 * Reenvía los eventos del usuario (escribir un nombre, tocar el botón) al
 * ViewModel y, a cambio, observa el StateFlow del ViewModel y se redibuja
 * cada vez que cambia el estado. La pantalla no tiene lógica de red ni de
 * negocio: esa separación es el patrón MVVM (Model–View–ViewModel).
 *
 * ¿Por qué depende de PokemonViewModel, PokemonUiState, Pokemon y R?
 *
 * PokemonViewModel es de donde viene el estado y adonde van los eventos.
 * PokemonUiState es el conjunto cerrado de cosas que la pantalla puede tener
 * que dibujar, y Pokemon es lo que dibuja PokemonCard. R da acceso a los
 * textos de strings.xml. Nunca importa nada de la capa de datos (DTO,
 * servicio, repositorio): la pantalla no sabe que la red existe.
 * DojoKotlinTheme lo usan solo los previews, AsyncImage viene de Coil y
 * koinViewModel() de Koin.
 *
 * ¿Por qué koinViewModel() y no viewModel()?
 *
 * PokemonViewModel recibe el repositorio por constructor, y la factory por
 * defecto que usa viewModel() solo sabe crear ViewModels sin parámetros:
 * fallaría en tiempo de ejecución. koinViewModel() busca la definición
 * viewModel { ... } de PokemonModule, construye el ViewModel con sus
 * dependencias y lo guarda en el mismo ViewModelStore que usaría
 * viewModel(), así que sigue sobreviviendo a las rotaciones. Al ser el valor
 * por defecto de un parámetro, un test o una pantalla padre todavía pueden
 * pasar su propio ViewModel.
 *
 * ¿Por qué PokemonScreenContent está separado de PokemonScreen?
 *
 * PokemonScreen es stateful: conoce al ViewModel y al ciclo de vida, así que
 * no se puede dibujar en el editor sin un ViewModel real.
 * PokemonScreenContent es stateless: recibe el estado y los callbacks por
 * parámetro y no depende de nada del entorno de ejecución. Eso es lo que
 * permite un @Preview por cada estado de la UI, alimentado con datos falsos,
 * sin red, sin ViewModel y sin Koin (ver .cursor/rules/screen-creation.md).
 *
 * ¿Por qué el texto de búsqueda se guarda en el composable y no en el
 * ViewModel?
 *
 * El texto que se está escribiendo es estado local de UI: solo le importa a
 * esta pantalla y no tiene significado de negocio hasta que el usuario toca
 * el botón. Guardarlo con remember { mutableStateOf("") } mantiene al
 * ViewModel enfocado en lo que realmente importa: el resultado de una
 * búsqueda.
 *
 * ¿Por qué collectAsStateWithLifecycle() y no collectAsState()?
 *
 * collectAsStateWithLifecycle() respeta el ciclo de vida de Android: deja de
 * recolectar cuando la pantalla pasa a segundo plano (por debajo de STARTED)
 * y retoma cuando vuelve. Eso ahorra recursos y es la forma que recomienda
 * Google para apps Android.
 *
 * ¿Por qué `when (uiState)` funciona sin cast explícito?
 *
 * En PokemonScreenContent, uiState es un parámetro de la función, y los
 * parámetros son estables: no pueden cambiar de valor entre una lectura y
 * otra. Por eso el compilador hace smart cast: en la rama
 * `is PokemonUiState.Success`, uiState ya tiene el tipo concreto Success y
 * `uiState.pokemon` se lee directo. Si el sujeto no fuera estable (una
 * propiedad delegada como `val uiState by ...collectAsStateWithLifecycle()`
 * o una propiedad con getter propio), el smart cast no sería posible, porque
 * cada lectura podría devolver un valor distinto; en ese caso se liga el
 * sujeto a un val local: `when (val state = uiState)`.
 *
 * ¿Por qué el `when` no tiene rama else?
 *
 * PokemonUiState es sealed, así que el compilador verifica que estén
 * contemplados los cuatro estados. Agregar un else silenciaría ese chequeo y
 * dejaría pasar un estado nuevo sin manejar, sin ningún aviso.
 *
 * ¿Por qué stringResource() y no textos escritos en el código?
 *
 * Todos los textos visibles viven en res/values/strings.xml, con el prefijo
 * kata_api_ para no chocar con los de otras katas. Así se pueden traducir
 * (agregando values-es/strings.xml) y corregir sin tocar el código.
 * stringResource() resuelve el id con el Context de la composición, y acepta
 * argumentos de formato: el título usa "#%1$d %2$s" para que el orden y la
 * forma del texto también se definan en el recurso. El nombre del Pokémon y
 * su contentDescription quedan como dato, porque vienen de la API y no son
 * texto de la app.
 *
 * ¿Por qué PokemonCard es una función privada aparte que recibe un Pokemon?
 *
 * Mantiene PokemonScreenContent corto y enfocado en elegir qué dibujar.
 * PokemonCard solo sabe dibujar un Pokemon, no de dónde vino, así que no
 * depende de PokemonUiState y se podría reutilizar en cualquier lugar donde
 * se muestre un Pokemon.
 *
 * ¿Por qué AsyncImage (Coil)?
 *
 * Los sprites de PokeAPI son URLs HTTP. Coil descarga la imagen fuera del
 * hilo principal, la cachea, y la integra en Compose de forma declarativa con
 * AsyncImage, sin callbacks ni manejo manual de hilos. Coil 3 necesita un
 * módulo de red para cargar URLs; por eso está la dependencia
 * coil-network-okhttp junto a coil-compose.
 */
