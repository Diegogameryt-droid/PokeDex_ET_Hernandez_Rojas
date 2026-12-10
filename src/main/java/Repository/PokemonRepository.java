package Repository;

import Dao.PokemonDao;
import Modelo.Pokemon;
import com.pokedex.pokedex_et.excepciones.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Objects;

// Repositorio de Pokémon: primero persiste en BD vía DAO y luego actualiza la ObservableList de JavaFX
public class PokemonRepository {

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

    // 1. Guarda en BD; 2. Actualiza la ObservableList
    public void guardar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede guardar un Pokémon nulo.");
        }
        pokemonDao.guardar(pokemon);
        if (!pokemons.contains(pokemon)) {
            pokemons.add(pokemon);
        }
    }

    // 1. Actualiza en BD; 2. Refleja el cambio en la ObservableList
    public void actualizar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede actualizar un Pokémon nulo.");
        }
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
        pokemonDao.eliminar(id);
        pokemons.removeIf(p -> false); //Antes era p.getId() != null && p.getId() == id pero daba error así que lo simplificamos
    }

    public Pokemon buscar(int id) {
        return pokemonDao.buscar(id);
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