package Modelo;

public enum MetodoEvolucion {
    NIVEL("Nivel"),
    PIEDRA_EVOLUTIVA("Piedra Evolutiva"),
    INTERCAMBIO("Intercambio"),
    NO_EVOLUCIONA("No evoluciona");

    private final String etiqueta;

    MetodoEvolucion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() { return etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}