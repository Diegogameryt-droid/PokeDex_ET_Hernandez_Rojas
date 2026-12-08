package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Entrenador {
    public static final int MAX_POKEMON = 6; // Tope máximo de Pokémon asociados por entrenador
    private static final String REGEX_LICENCIA = "^ENT-\\d{4}$"; // Exige "ENT-" seguido de 4 dígitos
    private static final String REGEX_TELEFONO = "^\\d{9}$"; // Exige exactamente 9 dígitos numéricos

    private final String codigoLicencia; // final: una vez creado el entrenador, su licencia no cambia
    private String nombreCompleto;
    private RegionOrigen regionOrigen;
    private String telefonoContacto;
    private final List<Pokemon> pokemonAsociados; // Relación 1:N desde el lado del entrenador

    // Constructor: valida todo desde el inicio para evitar objetos en estado inválido
    public Entrenador(String codigoLicencia, String nombreCompleto,
                      RegionOrigen regionOrigen, String telefonoContacto) {
        if (codigoLicencia == null || !codigoLicencia.trim().matches(REGEX_LICENCIA)) {
            throw new IllegalArgumentException(
                    "El código de licencia debe tener el formato ENT-NNNN (ej: ENT-0421).");
        }
        this.codigoLicencia = codigoLicencia.trim();
        setNombreCompleto(nombreCompleto); // Reutiliza el setter para centralizar la validación
        setRegionOrigen(regionOrigen);
        setTelefonoContacto(telefonoContacto);
        this.pokemonAsociados = new ArrayList<>();
    }

    // Asocia un Pokémon respetando el límite operativo del equipo y evitando duplicados en la lista
    public void agregarPokemon(Pokemon pokemon) {
        if (pokemon == null) {
            throw new IllegalArgumentException("El Pokémon no puede ser nulo.");
        }
        if (pokemonAsociados.size() >= MAX_POKEMON) {
            throw new IllegalStateException(
                    "El entrenador ya alcanzó el máximo de " + MAX_POKEMON + " Pokémon asociados.");
        }
        if (!pokemonAsociados.contains(pokemon)) {
            pokemonAsociados.add(pokemon);
        }
    }

    public void quitarPokemon(Pokemon pokemon) {
        pokemonAsociados.remove(pokemon);
    }

    public String getCodigoLicencia() {
        return codigoLicencia;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    // Valida que no sea null ni quede vacío tras quitar espacios en blanco
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public RegionOrigen getRegionOrigen() {
        return regionOrigen;
    }

    public void setRegionOrigen(RegionOrigen regionOrigen) {
        if (regionOrigen == null) {
            throw new IllegalArgumentException("La región de origen es obligatoria.");
        }
        this.regionOrigen = regionOrigen;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    // Se guarda como String para conservar ceros iniciales y validar exactamente 9 dígitos
    public void setTelefonoContacto(String telefonoContacto) {
        if (telefonoContacto == null || !telefonoContacto.trim().matches(REGEX_TELEFONO)) {
            throw new IllegalArgumentException(
                    "El teléfono de contacto debe tener exactamente 9 dígitos.");
        }
        this.telefonoContacto = telefonoContacto.trim();
    }

    // Devuelve una vista de solo lectura para proteger la lista interna contra modificaciones externas
    public List<Pokemon> getPokemonAsociados() {
        return Collections.unmodifiableList(pokemonAsociados);
    }

    // Dos entrenadores se consideran iguales si comparten el mismo código de licencia único
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entrenador that)) return false;
        return Objects.equals(codigoLicencia, that.codigoLicencia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoLicencia);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + codigoLicencia + ")";
    }
}