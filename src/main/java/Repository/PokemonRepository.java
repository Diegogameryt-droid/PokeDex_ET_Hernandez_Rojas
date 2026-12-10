package Repository;

import Dao.PokemonDao;
import Modelo.Entrenador;
import Modelo.Pokemon;
import com.pokedex.pokedex_et.excepciones.LimiteEquipoEntrenadorException;
import com.pokedex.pokedex_et.excepciones.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Objects;

// Repositorio de Pokémon: primero persiste en BD vía DAO y luego actualiza la ObservableList de JavaFX
public class PokemonRepository {

    public static final int MAX_POKEMON_POR_ENTRENADOR = 6;

    private final PokemonDao pokemonDao;
    private final ObservableList<Pokemon> pokemons;
    private final ObservableList<Pokemon> pokemonsSoloLectura;

    public PokemonRepository(PokemonDao pokemonDao) {
        if (pokemonDao == null) {
            throw new IllegalArgumentException("El PokemonDao no puede ser nulo.");
        }
        this.pokemonDao = pokemonDao;
        this.pokemons = FXCollections.observableArrayList();
        this.pokemonsSoloLectura = FXCollections.unmodifiableObservableList(this.pokemons);
    }

    // Lista observable para enlazar a controles JavaFX (TableView, ListView, etc.)
    public ObservableList<Pokemon> getPokemons() {
        return pokemonsSoloLectura;
    }

    // Carga o refresca la ObservableList leyendo primero desde la base de datos
    public void cargarDesdeBD() {
        List<Pokemon> desdeBd = pokemonDao.listar();
        pokemons.setAll(desdeBd);
    }

    // 1. Valida R2 y guarda en BD; 2. Actualiza la ObservableList
    public void guardar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede guardar un Pokémon nulo.");
        }
        validarLimiteEquipoAlAgregar(pokemon);
        pokemonDao.guardar(pokemon);
        if (!pokemons.contains(pokemon)) {
            pokemons.add(pokemon);
        }
    }

    // 1. Valida R2 y actualiza en BD; 2. Refleja el cambio en la ObservableList
    public void actualizar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede actualizar un Pokémon nulo.");
        }
        validarLimiteEquipoAlEditar(pokemon);
        pokemonDao.actualizar(pokemon);
        int index = buscarIndiceEnLista(pokemon);
        if (index >= 0) {
            pokemons.set(index, pokemon);
        } else {
            cargarDesdeBD();
        }
    }

    // 1. Elimina en BD; 2. Quita de la ObservableList
    public void eliminar(Integer id) {
        if (id == null) {
            return;
        }
        pokemonDao.eliminar(id);
        pokemons.removeIf(p -> Objects.equals(p.getId(), id));
    }

    public Pokemon buscar(int id) {
        return pokemonDao.buscar(id);
    }

    // Indicador I4: cantidad total de Pokémon registrados
    public int obtenerCantidadTotal() {
        return pokemons.size();
    }

    // Indicador I4: suma total del IIP de todos los Pokémon registrados
    public double calcularSumaTotalIIP() {
        double suma = 0.0;
        for (Pokemon pokemon : pokemons) {
            suma += pokemon.calcularIIP();
        }
        return suma;
    }

    private void validarLimiteEquipoAlAgregar(Pokemon pokemon) {
        Entrenador entrenador = pokemon.getEntrenador();
        if (entrenador == null) {
            return;
        }
        Integer idEntrenador = pokemonDao.obtenerIdEntrenadorPorLicencia(entrenador.getCodigoLicencia());
        if (idEntrenador == null) {
            throw new PersistenciaException(
                    "No se encontró el entrenador con licencia " + entrenador.getCodigoLicencia() + " en la BD.");
        }
        int cantidadActual = pokemonDao.contarPorEntrenador(idEntrenador);
        if (cantidadActual >= MAX_POKEMON_POR_ENTRENADOR) {
            throw new LimiteEquipoEntrenadorException(
                    "El entrenador " + entrenador.getNombreCompleto()
                            + " ya tiene el máximo permitido de " + MAX_POKEMON_POR_ENTRENADOR + " Pokémon.");
        }
    }

    private void validarLimiteEquipoAlEditar(Pokemon pokemon) {
        Entrenador nuevoEntrenador = pokemon.getEntrenador();
        if (pokemon.getId() == null || nuevoEntrenador == null) {
            return;
        }
        Integer idNuevoEntrenador = pokemonDao.obtenerIdEntrenadorPorLicencia(nuevoEntrenador.getCodigoLicencia());
        if (idNuevoEntrenador == null) {
            throw new PersistenciaException(
                    "No se encontró el entrenador con licencia " + nuevoEntrenador.getCodigoLicencia() + " en la BD.");
        }

        Pokemon anterior = pokemonDao.buscar(pokemon.getId());
        Integer idEntrenadorAnterior = (anterior != null && anterior.getEntrenador() != null)
                ? pokemonDao.obtenerIdEntrenadorPorLicencia(anterior.getEntrenador().getCodigoLicencia())
                : null;

        if (!Objects.equals(idEntrenadorAnterior, idNuevoEntrenador)) {
            int cantidadNuevo = pokemonDao.contarPorEntrenador(idNuevoEntrenador);
            if (cantidadNuevo >= MAX_POKEMON_POR_ENTRENADOR) {
                throw new LimiteEquipoEntrenadorException(
                        "El entrenador " + nuevoEntrenador.getNombreCompleto()
                                + " ya tiene el máximo permitido de " + MAX_POKEMON_POR_ENTRENADOR + " Pokémon.");
            }
        }
    }

    private int buscarIndiceEnLista(Pokemon objetivo) {
        for (int i = 0; i < pokemons.size(); i++) {
            Pokemon actual = pokemons.get(i);
            if (objetivo.getId() != null && objetivo.getId().equals(actual.getId())) {
                return i;
            }
            if (Objects.equals(actual, objetivo)) {
                return i;
            }
        }
        return -1;
    }
}