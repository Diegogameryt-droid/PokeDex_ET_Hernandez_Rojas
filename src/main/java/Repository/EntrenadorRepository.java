package Repository;

import Dao.EntrenadorDao;
import Modelo.Entrenador;
import com.pokedex.pokedex_et.excepciones.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Objects;

public class EntrenadorRepository {

    private final EntrenadorDao entrenadorDao;
    private final ObservableList<Entrenador> entrenadores;
    private final ObservableList<Entrenador> entrenadoresSoloLectura;

    public EntrenadorRepository(EntrenadorDao entrenadorDao) {
        if (entrenadorDao == null) {
            throw new IllegalArgumentException("El EntrenadorDao no puede ser nulo.");
        }
        this.entrenadorDao = entrenadorDao;
        this.entrenadores = FXCollections.observableArrayList();
        this.entrenadoresSoloLectura = FXCollections.unmodifiableObservableList(this.entrenadores);
    }

    public ObservableList<Entrenador> getEntrenadores() {
        return entrenadoresSoloLectura;
    }

    public void cargarDesdeBD() {
        List<Entrenador> desdeBd = entrenadorDao.listar();
        entrenadores.setAll(desdeBd);
    }

    public void guardar(Entrenador entrenador) {
        if (entrenador == null) {
            throw new PersistenciaException("No se puede guardar un entrenador nulo.");
        }
        entrenadorDao.guardar(entrenador);
        if (!entrenadores.contains(entrenador)) {
            entrenadores.add(entrenador);
        }
    }

    public void actualizar(Entrenador entrenador) {
        if (entrenador == null) {
            throw new PersistenciaException("No se puede actualizar un entrenador nulo.");
        }
        entrenadorDao.actualizar(entrenador);
        int index = entrenadores.indexOf(entrenador);
        if (index >= 0) {
            entrenadores.set(index, entrenador);
        } else {
            cargarDesdeBD();
        }
    }

    public void eliminar(int id) {
        Entrenador previo = entrenadorDao.buscar(id);
        entrenadorDao.eliminar(id);
        if (previo != null) {
            entrenadores.removeIf(e -> Objects.equals(e, previo));
        } else {
            cargarDesdeBD();
        }
    }

    public Entrenador buscar(int id) {
        return entrenadorDao.buscar(id);
    }
}