package Dao;

import Modelo.Pokemon;
import java.util.List;

public interface PokemonDao {
    void guardar(Pokemon pokemon);
    void actualizar(Pokemon pokemon);
    void eliminar(int id);
    Pokemon buscar(int id);
    List<Pokemon> listar();
    int contarPorEntrenador(int idEntrenador);
    Integer obtenerIdEntrenadorPorLicencia(String codigoLicencia);
}