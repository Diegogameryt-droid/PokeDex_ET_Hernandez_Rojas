package Modelo;

// Subclase de Pokemon para ejemplares estándar
public class PokemonEstandar extends Pokemon {
    private static final double BASE_IIP = 100.0;
    private static final double FACTOR_PESO = 1.5;

    private EtapaEvolutiva etapaEvolutiva;
    private MetodoEvolucion metodoEvolucion;

    // Calza con los 8 parámetros del constructor de Pokemon
    public PokemonEstandar(Integer id, int numeroPokedex, String nombre,
                           String tipoPrimario, String tipoSecundario,
                           String generacion, double altura, double peso,
                           EtapaEvolutiva etapaEvolutiva, MetodoEvolucion metodoEvolucion) {
        super(id, numeroPokedex, nombre, tipoPrimario, tipoSecundario, generacion, altura, peso);
        setEtapaEvolutiva(etapaEvolutiva);
        setMetodoEvolucion(metodoEvolucion);
    }

    @Override
    public double calcularIIP() {
        return BASE_IIP + (getPeso() * FACTOR_PESO) + etapaEvolutiva.getBonoIip(); // 100 + (peso * 1.5) + bono
    }

    @Override
    public String evaluarNivelContencion() {
        double iip = calcularIIP();
        if (iip >= 600.0) return "Crítico";
        if (iip >= 300.0) return "Reforzado";
        return "Estándar";
    }

    @Override
    public String generarFichaTecnica() {
        String tipos = "Ninguno".equals(getTipoSecundario())
                ? getTipoPrimario()
                : getTipoPrimario() + " / " + getTipoSecundario(); // Evita mostrar "/ Ninguno"

        return String.format(
                "[%s] %s | Estándar | Gen: %s | Tipos: %s | %.2f m, %.2f kg | %s (%s) | IIP: %.2f | %s | %s",
                getCodigoPokedex(), getNombre(), getGeneracion(), tipos,
                getAltura(), getPeso(), etapaEvolutiva, metodoEvolucion,
                calcularIIP(), evaluarNivelContencion(), getEstado()
        );
    }

    public EtapaEvolutiva getEtapaEvolutiva() {
        return etapaEvolutiva;
    }

    public void setEtapaEvolutiva(EtapaEvolutiva etapaEvolutiva) {
        if (etapaEvolutiva == null) {
            throw new IllegalArgumentException("La etapa evolutiva es obligatoria.");
        }
        this.etapaEvolutiva = etapaEvolutiva;
    }

    public MetodoEvolucion getMetodoEvolucion() {
        return metodoEvolucion;
    }

    public void setMetodoEvolucion(MetodoEvolucion metodoEvolucion) {
        if (metodoEvolucion == null) {
            throw new IllegalArgumentException("El método de evolución es obligatorio.");
        }
        this.metodoEvolucion = metodoEvolucion;
    }
}