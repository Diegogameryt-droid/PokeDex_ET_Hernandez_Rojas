package Modelo;

import com.pokedex.pokedex_et.excepciones.TransicionEstadoException;

public enum EstadoPokemon {
    AVISTADO("Avistado", false),
    CAPTURADO("Capturado", false),
    REGISTRADO("Registrado", true);

    private final String etiqueta;
    private final boolean verificado;

    EstadoPokemon(String etiqueta, boolean verificado) {
        this.etiqueta = etiqueta;
        this.verificado = verificado;
    }

    public EstadoPokemon siguienteEstado() throws TransicionEstadoException {
        return switch (this) {
            case AVISTADO -> CAPTURADO;
            case CAPTURADO -> REGISTRADO;
            case REGISTRADO -> throw new TransicionEstadoException(
                    "El registro ya está en estado 'Registrado' y no puede avanzar más.");
        };
    }

    public boolean puedeAvanzarA(EstadoPokemon destino) {
        if (destino == null) {
            return false;
        }
        return destino.ordinal() == this.ordinal() + 1;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean isVerificado() {
        return verificado;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public boolean puedeTransicionarA(EstadoPokemon nuevoEstado) {
        return puedeAvanzarA(nuevoEstado);
    }
}