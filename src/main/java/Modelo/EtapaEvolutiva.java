package Modelo;

public enum EtapaEvolutiva {
    PRIMERA_ETAPA("Primera Etapa", 50.0),
    SEGUNDA_ETAPA("Segunda Etapa", 150.0),
    TERCERA_ETAPA("Tercera Etapa", 300.0);

    private final String etiqueta;
    private final double bonoIip;

    EtapaEvolutiva(String etiqueta, double bonoIip) {
        this.etiqueta = etiqueta;
        this.bonoIip = bonoIip;
    }

    public String getEtiqueta() { return etiqueta; }
    public double getBonoIip() { return bonoIip; }

    @Override
    public String toString() { return etiqueta; }
}