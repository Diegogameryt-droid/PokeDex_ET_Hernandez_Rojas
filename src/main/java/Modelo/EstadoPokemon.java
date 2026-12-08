package Modelo;
//hola papu aqui completamos el enum EstadoPokemon

public enum EstadoPokemon {
    AVISTADO("Avistado"),
    CAPTURADO("Capturado"),
    REGISTRADO("Registrado");

    private final String etiqueta;

    EstadoPokemon(String etiqueta) {
        this.etiqueta = etiqueta;
    }
        public String getEtiqueta() {
            return etiqueta;
        }
        public EstadoPokemon siguienteEstadoPermitido() {
            return switch (this) {
                case AVISTADO -> CAPTURADO;
                case CAPTURADO -> REGISTRADO;
                case REGISTRADO -> null;
            };
        }
        public boolean puedeTransicionarA(EstadoPokemon destino) {
        if (destino == null) {
            return false;
        }
        return siguienteEstadoPermitido() == destino;
    }
}
