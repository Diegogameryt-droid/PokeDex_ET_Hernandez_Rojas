package Mapper;

import Modelo.EtapaEvolutiva;
import Modelo.MetodoEvolucion;
import Modelo.Pokemon;
import Modelo.PokemonEstandar;
import Modelo.PokemonLegendario;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PokemonMapper {

    public Pokemon mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El campo 'tipo' es obligatorio para mapear el Pokémon.");
        }

        Integer id = rs.getObject("id", Integer.class);
        int numeroPokedex = rs.getInt("numero_pokedex");
        String nombre = rs.getString("nombre");
        String tipoPrimario = rs.getString("tipo_primario");
        String tipoSecundario = rs.getString("tipo_secundario");
        String generacion = rs.getString("generacion");
        double altura = rs.getDouble("altura");
        double peso = rs.getDouble("peso");

        return switch (tipo.trim().toUpperCase()) {
            case "ESTANDAR" -> {
                EtapaEvolutiva etapa = parseEtapaEvolutiva(rs.getString("etapa_evolutiva"));
                MetodoEvolucion metodo = parseMetodoEvolucion(rs.getString("metodo_evolucion"));
                yield new PokemonEstandar(
                        id, numeroPokedex, nombre,
                        tipoPrimario, tipoSecundario, generacion,
                        altura, peso, etapa, metodo
                );
            }
            case "LEGENDARIO" -> {
                String categoria = rs.getString("categoria_mitologica");
                String santuario = rs.getString("santuario_aparicion");
                yield new PokemonLegendario(
                        id, numeroPokedex, nombre,
                        tipoPrimario, tipoSecundario, generacion,
                        altura, peso, categoria, santuario
                );
            }
            default -> throw new IllegalArgumentException("Tipo de Pokémon no soportado: " + tipo);
        };
    }

    private EtapaEvolutiva parseEtapaEvolutiva(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("La etapa evolutiva es obligatoria para Pokémon estándar.");
        }
        String limpio = valor.trim();
        for (EtapaEvolutiva e : EtapaEvolutiva.values()) {
            if (e.name().equalsIgnoreCase(limpio) || e.toString().equalsIgnoreCase(limpio)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Etapa evolutiva no válida: " + valor);
    }

    private MetodoEvolucion parseMetodoEvolucion(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El método de evolución es obligatorio para Pokémon estándar.");
        }
        String limpio = valor.trim();
        for (MetodoEvolucion m : MetodoEvolucion.values()) {
            if (m.name().equalsIgnoreCase(limpio) || m.toString().equalsIgnoreCase(limpio)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Método de evolución no válido: " + valor);
    }
}
