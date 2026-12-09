package Dao;
import Modelo.Pokemon;
import java.util.List;

public interface PokemonDao {
    void guardar(Pokemon pokemon);
    void actualizar(Pokemon pokemon);
    void eliminar(int id);
    Pokemon buscar(int id);
    List<Pokemon> listar();
}
//hola papu
//aparecen sin uso porque por ahora solo deje definidas las firmas de los metodos
//en las interfaces, todavia no creo las clases que las implementan ni las llamo en el codigo