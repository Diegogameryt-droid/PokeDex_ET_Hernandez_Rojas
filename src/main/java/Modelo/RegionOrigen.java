package Modelo;

// Enum con las únicas regiones válidas para el origen de un entrenador
public enum RegionOrigen {
    KANTO("Kanto"), // Constante en mayúsculas por convención Java; texto visible en la ficha/UI
    JOHTO("Johto"),
    HOENN("Hoenn");

    private final String etiqueta; // Guarda el nombre legible tal como pide el enunciado

    RegionOrigen(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta; // Permite que ComboBox/ListView en JavaFX muestren "Kanto", "Johto" o "Hoenn"
    }
}