package Modelo;
<<<<<<< HEAD
//aqui casi la lío porque deberia haber puesto el extends Pokemon y no lo habia puesto
//no se accede a PokemonLegendario porque aún no instanció ningún objeto de PokemonLegendario en otra parte del codigo
=======
// Aqui casi cometo un gran error porque deberia haber puesto el extends Pokemon y no lo habia puesto
// no se accede a PokemonLegendario porque aún no instanció ningún objeto de PokemonLegendario en otra parte del codigo

>>>>>>> cf728f27569dc9b27e5256de56d2b15b47b83183
public class PokemonLegendario extends Pokemon {
    private String categoriaMitologica;
    private String santuarioAparicion;
    public PokemonLegendario(Integer id, int numeroPokedex, String nombre,
                             String tipoPrimario, String tipoSecundario,
                             String generacion, double altura, double peso,
                             String categoriaMitologica, String santuarioAparicion) {
        super(id, numeroPokedex, nombre, tipoPrimario, tipoSecundario, generacion, altura, peso);
        setCategoriaMitologica(categoriaMitologica);
        setSantuarioAparicion(santuarioAparicion);
    }
    //lo usaré después para leer o mostrar la categoría mitológica del legendario
    public String getCategoriaMitologica() {
        return categoriaMitologica;
    }

    public void setCategoriaMitologica(String categoriaMitologica) {
        if (categoriaMitologica == null || categoriaMitologica.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La categoría mitológica es obligatoria para un Pokémon legendario."
            );
        }
        this.categoriaMitologica = categoriaMitologica.trim();
    }

    //lo usaré después para leer o mostrar el santuario donde aparece
    public String getSantuarioAparicion() {
        return santuarioAparicion;
    }

    public void setSantuarioAparicion(String santuarioAparicion) {
        if (santuarioAparicion == null || santuarioAparicion.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El santuario de aparición es obligatorio para un Pokémon legendario."
            );
        }
        this.santuarioAparicion = santuarioAparicion.trim();
    }

    @Override
    public double calcularIIP() {
        double bonoGeneracion = switch (getGeneracion()) {
            case "Kanto" -> 100.0;
            case "Johto" -> 150.0;
            case "Hoenn" -> 200.0;
            default -> throw new IllegalStateException("Generación no soportada para IIP: " + getGeneracion());
        };
        return 500.0 + (getPeso() * 2.0) + (getAltura() * 40.0) + bonoGeneracion;
    }

    //lo usaré después para obtener y mostrar la ficha técnica formateada del legendario
    @Override
    public String generarFichaTecnica() {
        String tipos = "Ninguno".equals(getTipoSecundario())
                ? getTipoPrimario()
                : getTipoPrimario() + "/" + getTipoSecundario();
        return String.format(
                "[%s] %s | Tipos: %s | Generación: %s | Clasificación: Legendario (%s) | Santuario: %s | Estado: %s | IIP: %.2f",
                getCodigoPokedex(),
                getNombre(),
                tipos,
                getGeneracion(),
                categoriaMitologica,
                santuarioAparicion,
                getEstado().getEtiqueta(),
                calcularIIP()
        );
    }

    //lo usaré después para obtener el nivel de contención según el IIP y su condición legendaria
    @Override
    public String evaluarNivelContencion() {
        double iip = calcularIIP();
        if (iip >= 1200.0) {
            return "Crítico";
        }
        if (iip >= 800.0) {
            return "Reforzado";
        }
        return "Estándar";
    }
}

