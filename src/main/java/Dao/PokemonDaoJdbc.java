package Dao;

import Mapper.PokemonMapper;
import Modelo.EstadoPokemon;
import Modelo.Pokemon;
import Modelo.PokemonEstandar;
import Modelo.PokemonLegendario;
import com.pokedex.pokedex_et.excepciones.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PokemonDaoJdbc implements PokemonDao {

    private final Connection conexion;
    private final PokemonMapper mapper;

    public PokemonDaoJdbc(Connection conexion) {
        this(conexion, new PokemonMapper());
    }

    public PokemonDaoJdbc(Connection conexion, PokemonMapper mapper) {
        if (conexion == null) {
            throw new IllegalArgumentException("La conexión JDBC no puede ser nula.");
        }
        if (mapper == null) {
            throw new IllegalArgumentException("El PokemonMapper no puede ser nulo.");
        }
        this.conexion = conexion;
        this.mapper = mapper;
    }

    @Override
    public List<Pokemon> listar() {
        String sql = "SELECT id_pokemon AS id, id_pokedex, numero_pokedex, nombre, tipo_primario, " +
                "tipo_secundario, generacion, altura, peso, estado, tipo, " +
                "etapa_evolutiva, metodo_evolucion, categoria_mitologica, santuario_aparicion " +
                "FROM pokemon ORDER BY numero_pokedex ASC";

        List<Pokemon> pokemons = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pokemons.add(mapearFila(rs));
            }
            return pokemons;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los Pokémon desde la base de datos.", e);
        }
    }

    @Override
    public void guardar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede guardar un Pokémon nulo.");
        }

        String sql = "INSERT INTO pokemon (id_pokedex, numero_pokedex, nombre, tipo_primario, " +
                "tipo_secundario, generacion, altura, peso, estado, id_entrenador, tipo, " +
                "etapa_evolutiva, metodo_evolucion, categoria_mitologica, santuario_aparicion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pokemon.getCodigoPokedex());
            ps.setInt(2, pokemon.getNumeroPokedex());
            ps.setString(3, pokemon.getNombre());
            ps.setString(4, pokemon.getTipoPrimario());
            ps.setString(5, pokemon.getTipoSecundario());
            ps.setString(6, pokemon.getGeneracion());
            ps.setDouble(7, pokemon.getAltura());
            ps.setDouble(8, pokemon.getPeso());
            ps.setString(9, pokemon.getEstado().toString());
            ps.setInt(10, resolverIdEntrenador(pokemon));

            asignarParametrosSubtipo(ps, pokemon, 11);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pokemon.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al guardar el Pokémon con código " + pokemon.getCodigoPokedex() + ".", e);
        }
    }

    @Override
    public Pokemon buscar(int id) {
        String sql = "SELECT id_pokemon AS id, id_pokedex, numero_pokedex, nombre, tipo_primario, " +
                "tipo_secundario, generacion, altura, peso, estado, tipo, " +
                "etapa_evolutiva, metodo_evolucion, categoria_mitologica, santuario_aparicion " +
                "FROM pokemon WHERE id_pokemon = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el Pokémon con id " + id + ".", e);
        }
    }

    @Override
    public void actualizar(Pokemon pokemon) {
        if (pokemon == null) {
            throw new PersistenciaException("No se puede actualizar un Pokémon nulo.");
        }
        if (pokemon.getId() == null) {
            throw new PersistenciaException("No se puede actualizar un Pokémon sin id de base de datos.");
        }

        String sql = "UPDATE pokemon SET id_pokedex = ?, numero_pokedex = ?, nombre = ?, " +
                "tipo_primario = ?, tipo_secundario = ?, generacion = ?, altura = ?, " +
                "peso = ?, estado = ?, id_entrenador = ?, tipo = ?, etapa_evolutiva = ?, " +
                "metodo_evolucion = ?, categoria_mitologica = ?, santuario_aparicion = ? " +
                "WHERE id_pokemon = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pokemon.getCodigoPokedex());
            ps.setInt(2, pokemon.getNumeroPokedex());
            ps.setString(3, pokemon.getNombre());
            ps.setString(4, pokemon.getTipoPrimario());
            ps.setString(5, pokemon.getTipoSecundario());
            ps.setString(6, pokemon.getGeneracion());
            ps.setDouble(7, pokemon.getAltura());
            ps.setDouble(8, pokemon.getPeso());
            ps.setString(9, pokemon.getEstado().toString());
            ps.setInt(10, resolverIdEntrenador(pokemon));

            asignarParametrosSubtipo(ps, pokemon, 11);
            ps.setInt(16, pokemon.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar el Pokémon con id " + pokemon.getId() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM pokemon WHERE id_pokemon = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el Pokémon con id " + id + ".", e);
        }
    }

    @Override
    public int contarPorEntrenador(int idEntrenador) {
        String sql = "SELECT COUNT(*) FROM pokemon WHERE id_entrenador = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEntrenador);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al contar los Pokémon del entrenador con id " + idEntrenador + ".", e);
        }
    }

    @Override
    public Integer obtenerIdEntrenadorPorLicencia(String codigoLicencia) {
        if (codigoLicencia == null || codigoLicencia.isBlank()) {
            return null;
        }
        String sql = "SELECT id_entrenador FROM entrenador WHERE codigo_licencia = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigoLicencia.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_entrenador");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al buscar el id del entrenador con licencia " + codigoLicencia + ".", e);
        }
    }

    private int resolverIdEntrenador(Pokemon pokemon) throws SQLException {
        if (pokemon.getEntrenador() != null) {
            Integer idPorLicencia = obtenerIdEntrenadorPorLicencia(pokemon.getEntrenador().getCodigoLicencia());
            if (idPorLicencia != null) {
                return idPorLicencia;
            }
        }

        String sql = "SELECT id_entrenador FROM entrenador ORDER BY id_entrenador ASC LIMIT 1";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("id_entrenador");
            }
        }
        throw new PersistenciaException(
                "No existe ningún entrenador en la base de datos para asignar al Pokémon.");
    }

    private void asignarParametrosSubtipo(PreparedStatement ps, Pokemon pokemon, int indiceInicio)
            throws SQLException {
        if (pokemon instanceof PokemonEstandar estandar) {
            ps.setString(indiceInicio, "ESTANDAR");
            ps.setString(indiceInicio + 1, estandar.getEtapaEvolutiva().toString());
            ps.setString(indiceInicio + 2, estandar.getMetodoEvolucion().toString());
            ps.setNull(indiceInicio + 3, Types.VARCHAR);
            ps.setNull(indiceInicio + 4, Types.VARCHAR);
        } else if (pokemon instanceof PokemonLegendario legendario) {
            ps.setString(indiceInicio, "LEGENDARIO");
            ps.setNull(indiceInicio + 1, Types.VARCHAR);
            ps.setNull(indiceInicio + 2, Types.VARCHAR);
            ps.setString(indiceInicio + 3, legendario.getCategoriaMitologica());
            ps.setString(indiceInicio + 4, legendario.getSantuarioAparicion());
        } else {
            throw new PersistenciaException("Subtipo de Pokémon no soportado: " + pokemon.getClass().getName());
        }
    }

    private Pokemon mapearFila(ResultSet rs) throws SQLException {
        try {
            Pokemon pokemon = mapper.mapear(rs);
            EstadoPokemon estadoGuardado = parsearEstado(rs.getString("estado"));
            restaurarEstado(pokemon, estadoGuardado);
            return pokemon;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new PersistenciaException("Error al mapear fila de Pokémon desde ResultSet.", e);
        }
    }

    private EstadoPokemon parsearEstado(String textoEstado) {
        if (textoEstado == null || textoEstado.isBlank()) {
            return EstadoPokemon.AVISTADO;
        }
        String limpio = textoEstado.trim();
        for (EstadoPokemon estado : EstadoPokemon.values()) {
            if (estado.name().equalsIgnoreCase(limpio) || estado.toString().equalsIgnoreCase(limpio)) {
                return estado;
            }
        }
        throw new PersistenciaException("Estado de Pokémon no válido en BD: " + textoEstado);
    }

    private void restaurarEstado(Pokemon pokemon, EstadoPokemon estadoDestino) {
        if (estadoDestino == null) {
            return;
        }
        EstadoPokemon actual = pokemon.getEstado();
        if (actual == estadoDestino) {
            return;
        }
        if (actual == EstadoPokemon.AVISTADO && estadoDestino == EstadoPokemon.CAPTURADO) {
            pokemon.avanzarEstado(EstadoPokemon.CAPTURADO);
        } else if (actual == EstadoPokemon.AVISTADO && estadoDestino == EstadoPokemon.REGISTRADO) {
            pokemon.avanzarEstado(EstadoPokemon.CAPTURADO);
            pokemon.avanzarEstado(EstadoPokemon.REGISTRADO);
        } else if (actual == EstadoPokemon.CAPTURADO && estadoDestino == EstadoPokemon.REGISTRADO) {
            pokemon.avanzarEstado(EstadoPokemon.REGISTRADO);
        }
    }
}