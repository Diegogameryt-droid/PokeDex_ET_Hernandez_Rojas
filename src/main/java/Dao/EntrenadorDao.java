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
