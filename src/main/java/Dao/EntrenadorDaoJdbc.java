package Dao;

import Modelo.Entrenador;
import Modelo.RegionOrigen;
import com.pokedex.pokedex_et.excepciones.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC de EntrenadorDao para la tabla entrenador
public class EntrenadorDaoJdbc implements EntrenadorDao {

    private final Connection conexion;

    public EntrenadorDaoJdbc(Connection conexion) {
        if (conexion == null) {
            throw new IllegalArgumentException("La conexión JDBC no puede ser nula.");
        }
        this.conexion = conexion;
    }

    // Lista todos los entrenadores registrados en la base de datos
    @Override
    public List<Entrenador> listar() {
        String sql = "SELECT codigo_licencia, nombre_completo, region_origen, telefono_contacto " +
                "FROM entrenador ORDER BY id_entrenador ASC";

        List<Entrenador> entrenadores = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                entrenadores.add(mapearEntrenador(rs));
            }
            return entrenadores;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los entrenadores desde la base de datos.", e);
        }
    }

    // Busca un entrenador por su id_entrenador en la tabla; retorna null si no existe
    @Override
    public Entrenador buscar(int id) {
        String sql = "SELECT codigo_licencia, nombre_completo, region_origen, telefono_contacto " +
                "FROM entrenador WHERE id_entrenador = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEntrenador(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el entrenador con id " + id + ".", e);
        }
    }

    // Guarda un nuevo entrenador usando ? en todos los campos
    @Override
    public void guardar(Entrenador entrenador) {
        if (entrenador == null) {
            throw new PersistenciaException("No se puede guardar un entrenador nulo.");
        }

        String sql = "INSERT INTO entrenador (codigo_licencia, nombre_completo, region_origen, telefono_contacto) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, entrenador.getCodigoLicencia());
            ps.setString(2, entrenador.getNombreCompleto());
            ps.setString(3, entrenador.getRegionOrigen().toString());
            ps.setString(4, entrenador.getTelefonoContacto());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al guardar el entrenador con licencia " + entrenador.getCodigoLicencia() + ".", e);
        }
    }

    // Actualiza los datos de un entrenador existente usando su codigo_licencia único
    @Override
    public void actualizar(Entrenador entrenador) {
        if (entrenador == null) {
            throw new PersistenciaException("No se puede actualizar un entrenador nulo.");
        }

        String sql = "UPDATE entrenador SET nombre_completo = ?, region_origen = ?, telefono_contacto = ? " +
                "WHERE codigo_licencia = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, entrenador.getNombreCompleto());
            ps.setString(2, entrenador.getRegionOrigen().toString());
            ps.setString(3, entrenador.getTelefonoContacto());
            ps.setString(4, entrenador.getCodigoLicencia());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar el entrenador con licencia " + entrenador.getCodigoLicencia() + ".", e);
        }
    }

    // Elimina un entrenador por su id_entrenador en la tabla
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM entrenador WHERE id_entrenador = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el entrenador con id " + id + ".", e);
        }
    }

    // Reconstruye un objeto Entrenador desde una fila del ResultSet
    private Entrenador mapearEntrenador(ResultSet rs) throws SQLException {
        String codigoLicencia = rs.getString("codigo_licencia");
        String nombreCompleto = rs.getString("nombre_completo");
        RegionOrigen regionOrigen = parsearRegion(rs.getString("region_origen"));
        String telefonoContacto = rs.getString("telefono_contacto");

        try {
            return new Entrenador(codigoLicencia, nombreCompleto, regionOrigen, telefonoContacto);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Datos inválidos al mapear entrenador con licencia " + codigoLicencia + ".", e);
        }
    }

    private RegionOrigen parsearRegion(String textoRegion) {
        if (textoRegion == null || textoRegion.isBlank()) {
            throw new PersistenciaException("La región de origen no puede estar vacía.");
        }
        String limpia = textoRegion.trim();
        for (RegionOrigen region : RegionOrigen.values()) {
            if (region.name().equalsIgnoreCase(limpia) || region.toString().equalsIgnoreCase(limpia)) {
                return region;
            }
        }
        throw new PersistenciaException("Región de origen no válida en BD: " + textoRegion);
    }
}