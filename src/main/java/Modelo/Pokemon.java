package Modelo;
import java.util.List;
import java.util.Objects;

//actualizacion 17:38 08/12/26 // esto seguira rojito pq aun no creamos la interfaz AnalizablePokedex
public abstract class Pokemon implements AnalizablePokedex {
    private static final String  REGEX_CODIGO_PKX = "^PKX-(00[1-9]|0[1-9][0-9]|[12][0-9]{2}|3[0-7][0-9]|38[0-6])$";
    private static final List<String> TIPOS_VALIDOS = List.of(
            "Normal", "Fuego", "Agua", "Planta", "Eléctrico", "Hielo",
            "Lucha", "Veneno", "Tierra", "Volador", "Psíquico", "Bicho",
            "Roca", "Fantasma", "Dragón", "Siniestro", "Acero"
    );
    private static final List<String> GENERACIONES_VALIDAS = List.of(
            "Kanto", "Johto", "Hoenn"
    );
    //se agregan la información especial para pokemon
    private Integer id;
    private int numeroPokedex;
    private String codigoPokedex;
    private String nombre;
    private String tipoPrimario;
    private String tipoSecundario;
    private String generacion;
    private double altura;
    private double peso;
    private EstadoPokemon estado;

    protected Pokemon(Integer id, int numeroPokedex, String nombre,
                      String tipoPrimario, String tipoSecundario,
                      String generacion, double altura, double peso) {
        setId(id);
        setNumeroPokedex(numeroPokedex);
        setNombre(nombre);
        setTipoPrimario(tipoPrimario);
        setTipoSecundario(tipoSecundario);
        setGeneracion(generacion);
        setAltura(altura);
        setPeso(peso);
        validarCoherenciaNumeroGeneracion(this.numeroPokedex, this.generacion);
        this.estado = EstadoPokemon.AVISTADO;
    }

    private Entrenador entrenador;

    public Entrenador getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(Entrenador entrenador) {
        this.entrenador = entrenador;
    }
    //estos metodos están sin uso solo porque todavía no los llamé en ninguna otra parte del código

    //calcularIIP lo voy a usar cuando calcule o muestre el puntaje en el resto del programa
    public abstract double calcularIIP();
    //getId lo voy a usar después con la base de datos
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El ID de base de datos debe ser un entero positivo o nulo.");
        }
        this.id = id;
    }
    //getNumeroPokedex lo voy a usar después cuando muestre el número de Pokédex en la ficha, en la interfaz o al consultar los datos
    public int getNumeroPokedex() {
        return numeroPokedex;
    }

    public void setNumeroPokedex(int numeroPokedex) {
        if (numeroPokedex < 1 || numeroPokedex > 386) {
            throw new IllegalArgumentException(
                    "El número de Pokédex debe estar entre 1 y 386. Valor recibido: " + numeroPokedex
            );
        }
        this.numeroPokedex = numeroPokedex;
        String codigoFormateado = String.format("PKX-%03d", numeroPokedex);
        if (!codigoFormateado.matches(REGEX_CODIGO_PKX)) {
            throw new IllegalArgumentException(
                    "El código PKX-NNN generado no cumple con el formato válido PKX-001 a PKX-386: " + codigoFormateado
            );
        }
        this.codigoPokedex = codigoFormateado;
    }
//lo usaré después para mostrar o validar el código PKX-NNN.
    public String getCodigoPokedex() {
        return codigoPokedex;
    }
//lo usaré después para mostrar o leer el nombre del Pokémon
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del Pokémon es obligatorio y no puede estar vacío.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > 40) {
            throw new IllegalArgumentException(
                    "El nombre del Pokémon no puede superar los 40 caracteres (actual: " + limpio.length() + ")."
            );
        }
        this.nombre = limpio;
    }
//lo usaré después para mostrar o filtrar por tipo principal
    public String getTipoPrimario() {
        return tipoPrimario;
    }

    public void setTipoPrimario(String tipoPrimario) {
        if (tipoPrimario == null || !TIPOS_VALIDOS.contains(tipoPrimario)) {
            throw new IllegalArgumentException(
                    "Tipo primario inválido (" + tipoPrimario + "). Debe ser uno de: " + TIPOS_VALIDOS
            );
        }
        this.tipoPrimario = tipoPrimario;
    }
//lo usaré después para mostrar o validar el tipo secundario
    public String getTipoSecundario() {
        return tipoSecundario;
    }

    public void setTipoSecundario(String tipoSecundario) {
        if (tipoSecundario == null) {
            throw new IllegalArgumentException("El tipo secundario no puede ser nulo; use 'Ninguno' si no aplica.");
        }
        if (!"Ninguno".equals(tipoSecundario) && !TIPOS_VALIDOS.contains(tipoSecundario)) {
            throw new IllegalArgumentException(
                    "Tipo secundario inválido (" + tipoSecundario + "). Use 'Ninguno' o un tipo de: " + TIPOS_VALIDOS
            );
        }
        if (!"Ninguno".equals(tipoSecundario) && tipoSecundario.equals(this.tipoPrimario)) {
            throw new IllegalArgumentException(
                    "El tipo secundario no puede ser igual al tipo primario (" + this.tipoPrimario + "). Use 'Ninguno'."
            );
        }
        this.tipoSecundario = tipoSecundario;
    }
//lo usaré después para mostrar o validar la generación
    public String getGeneracion() {
        return generacion;
    }

    public void setGeneracion(String generacion) {
        if (generacion == null || !GENERACIONES_VALIDAS.contains(generacion)) {
            throw new IllegalArgumentException(
                    "Generación inválida (" + generacion + "). Debe ser una de: " + GENERACIONES_VALIDAS
            );
        }
        this.generacion = generacion;
    }
//lo usaré después para mostrar o calcular datos con la altura
    public double getAltura() {
        return altura;
    }

    public void setAltura(double altura) {
        if (altura < 0.1 || altura > 20.0) {
            throw new IllegalArgumentException(
                    "La altura debe ser un decimal positivo entre 0.1 y 20.0 metros. Valor recibido: " + altura
            );
        }
        this.altura = altura;
    }
//lo usaré después para mostrar o calcular datos con el peso
    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 0.1 || peso > 1000.0) {
            throw new IllegalArgumentException(
                    "El peso debe ser un decimal positivo entre 0.1 y 1000.0 kg. Valor recibido: " + peso
            );
        }
        this.peso = peso;
    }
//lo usaré después para consultar o mostrar el estado actual
    public EstadoPokemon getEstado() {
        return estado;
    }
//lo usaré después cuando haga pasar un Pokémon al siguiente estado
    public void avanzarEstado(EstadoPokemon nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        if (!this.estado.puedeTransicionarA(nuevoEstado)) {
            throw new IllegalStateException(
                    "Transición de estado no permitida: de " + this.estado + " a " + nuevoEstado
            );
        }
        this.estado = nuevoEstado;
    }

    private void validarCoherenciaNumeroGeneracion(int numero, String gen) {
        String esperada;
        if (numero <= 151) {
            esperada = "Kanto";
        } else if (numero <= 251) {
            esperada = "Johto";
        } else {
            esperada = "Hoenn";
        }
        if (!esperada.equals(gen)) {
            throw new IllegalArgumentException(
                    "El número de Pokédex #" + numero + " corresponde a " + esperada + ", no a " + gen + "."
            );
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pokemon pokemon)) return false;
        return numeroPokedex == pokemon.numeroPokedex && Objects.equals(codigoPokedex, pokemon.codigoPokedex);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroPokedex, codigoPokedex);
    }
}
//aqui habia un error, hice un } demás jejeje pero ahora lo corregí
