package Dao;
import Modelo.Entrenador;
import java.util.List;
public interface EntrenadorDao {
    void guardar(Entrenador entrenador);
    void actualizar(Entrenador entrenador);
    void eliminar(int id);
    Entrenador buscar(int id);
    List<Entrenador> listar();
}
//hola papu aqui aplica lo mismo de PokemonDao para EntrenadorDao
//y bueno me costo entender que era lo mismo de PokemonDao para EntrenadorDao
