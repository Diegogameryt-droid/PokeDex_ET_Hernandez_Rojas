package Modelo;

public enum RegionOrigen {
    KANTO("Kanto"),
    JOHTO("Johto"),
    HOENN("Hoenn");

    private final String etiqueta;

    RegionOrigen(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}