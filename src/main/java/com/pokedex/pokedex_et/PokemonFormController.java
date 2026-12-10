package com.pokedex.pokedex_et;

import Modelo.Entrenador;
import Modelo.EstadoPokemon;
import Modelo.EtapaEvolutiva;
import Modelo.MetodoEvolucion;
import Modelo.Pokemon;
import Modelo.PokemonEstandar;
import Modelo.PokemonLegendario;
import Repository.EntrenadorRepository;
import Repository.PokemonRepository;
import com.pokedex.pokedex_et.excepciones.LimiteEquipoEntrenadorException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class PokemonFormController {

    private static final List<String> TIPOS = List.of(
            "Normal", "Fuego", "Agua", "Planta", "Eléctrico", "Hielo",
            "Lucha", "Veneno", "Tierra", "Volador", "Psíquico", "Bicho",
            "Roca", "Fantasma", "Dragón", "Siniestro", "Acero"
    );

    private static final List<String> TIPOS_SECUNDARIOS = List.of(
            "Ninguno", "Normal", "Fuego", "Agua", "Planta", "Eléctrico", "Hielo",
            "Lucha", "Veneno", "Tierra", "Volador", "Psíquico", "Bicho",
            "Roca", "Fantasma", "Dragón", "Siniestro", "Acero"
    );

    private static final List<String> GENERACIONES = List.of("Kanto", "Johto", "Hoenn");

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbSubtipo;
    @FXML private TextField txtNumero;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipoPrimario;
    @FXML private ComboBox<String> cmbTipoSecundario;
    @FXML private ComboBox<String> cmbGeneracion;
    @FXML private TextField txtAltura;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<EstadoPokemon> cmbEstado;
    @FXML private ComboBox<Entrenador> cmbEntrenador;

    @FXML private VBox boxEstandar;
    @FXML private ComboBox<EtapaEvolutiva> cmbEtapa;
    @FXML private ComboBox<MetodoEvolucion> cmbMetodo;

    @FXML private VBox boxLegendario;
    @FXML private TextField txtCategoria;
    @FXML private TextField txtSantuario;

    private PokemonRepository pokemonRepository;
    private EntrenadorRepository entrenadorRepository;
    private Stage stage;
    private Pokemon pokemonEnEdicion;

    @FXML
    public void initialize() {
        cmbSubtipo.setItems(FXCollections.observableArrayList("ESTANDAR", "LEGENDARIO"));
        cmbSubtipo.setValue("ESTANDAR");

        cmbTipoPrimario.setItems(FXCollections.observableArrayList(TIPOS));
        cmbTipoSecundario.setItems(FXCollections.observableArrayList(TIPOS_SECUNDARIOS));
        cmbTipoSecundario.setValue("Ninguno");

        cmbGeneracion.setItems(FXCollections.observableArrayList(GENERACIONES));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPokemon.values()));
        cmbEstado.setValue(EstadoPokemon.AVISTADO);

        cmbEtapa.setItems(FXCollections.observableArrayList(EtapaEvolutiva.values()));
        cmbMetodo.setItems(FXCollections.observableArrayList(MetodoEvolucion.values()));

        cmbSubtipo.valueProperty().addListener((obs, oldVal, nuevoSubtipo) -> cambiarVisibilidadSubtipo(nuevoSubtipo));
        cambiarVisibilidadSubtipo("ESTANDAR");
    }

    public void configurar(PokemonRepository pokemonRepository,
                           EntrenadorRepository entrenadorRepository,
                           Stage stage) {
        this.pokemonRepository = pokemonRepository;
        this.entrenadorRepository = entrenadorRepository;
        this.stage = stage;
        this.pokemonEnEdicion = null;

        if (entrenadorRepository != null) {
            cmbEntrenador.setItems(entrenadorRepository.getEntrenadores());
            if (!entrenadorRepository.getEntrenadores().isEmpty()) {
                cmbEntrenador.getSelectionModel().selectFirst();
            }
        }
    }

    public void configurarEdicion(PokemonRepository pokemonRepository,
                                  EntrenadorRepository entrenadorRepository,
                                  Stage stage,
                                  Pokemon pokemon) {
        configurar(pokemonRepository, entrenadorRepository, stage);
        this.pokemonEnEdicion = pokemon;

        if (pokemon == null) {
            return;
        }

        lblTitulo.setText("Editar Pokémon");
        cmbSubtipo.setDisable(true);
        txtNumero.setDisable(true);

        txtNumero.setText(String.valueOf(pokemon.getNumeroPokedex()));
        txtNombre.setText(pokemon.getNombre());
        cmbTipoPrimario.setValue(pokemon.getTipoPrimario());
        cmbTipoSecundario.setValue(pokemon.getTipoSecundario());
        cmbGeneracion.setValue(pokemon.getGeneracion());
        txtAltura.setText(String.valueOf(pokemon.getAltura()));
        txtPeso.setText(String.valueOf(pokemon.getPeso()));
        cmbEstado.setValue(pokemon.getEstado());

        if (pokemon.getEntrenador() != null && cmbEntrenador.getItems() != null) {
            for (Entrenador e : cmbEntrenador.getItems()) {
                if (e.getCodigoLicencia() != null
                        && e.getCodigoLicencia().equals(pokemon.getEntrenador().getCodigoLicencia())) {
                    cmbEntrenador.setValue(e);
                    break;
                }
            }
        }

        if (pokemon instanceof PokemonLegendario legendario) {
            cmbSubtipo.setValue("LEGENDARIO");
            cambiarVisibilidadSubtipo("LEGENDARIO");
            txtCategoria.setText(legendario.getCategoriaMitologica());
            txtSantuario.setText(legendario.getSantuarioAparicion());
        } else if (pokemon instanceof PokemonEstandar estandar) {
            cmbSubtipo.setValue("ESTANDAR");
            cambiarVisibilidadSubtipo("ESTANDAR");
            cmbEtapa.setValue(estandar.getEtapaEvolutiva());
            cmbMetodo.setValue(estandar.getMetodoEvolucion());
        }
    }

    private void cambiarVisibilidadSubtipo(String subtipo) {
        boolean esLegendario = "LEGENDARIO".equalsIgnoreCase(subtipo);
        boxEstandar.setVisible(!esLegendario);
        boxEstandar.setManaged(!esLegendario);
        boxLegendario.setVisible(esLegendario);
        boxLegendario.setManaged(esLegendario);
    }

    @FXML
    protected void onGuardar() {
        try {
            if (pokemonRepository == null) {
                throw new IllegalStateException("El repositorio de Pokémon no está disponible.");
            }

            int numero = Integer.parseInt(txtNumero.getText().trim());
            String nombre = txtNombre.getText();
            String tipoPrimario = cmbTipoPrimario.getValue();
            String tipoSecundario = cmbTipoSecundario.getValue();
            String generacion = cmbGeneracion.getValue();
            double altura = Double.parseDouble(txtAltura.getText().trim());
            double peso = Double.parseDouble(txtPeso.getText().trim());
            EstadoPokemon estado = cmbEstado.getValue();
            Entrenador entrenador = cmbEntrenador.getValue();

            if (entrenador == null) {
                throw new IllegalArgumentException("Debe seleccionar un entrenador.");
            }

            String subtipo = cmbSubtipo.getValue();
            Pokemon nuevoPokemon;

            if ("LEGENDARIO".equalsIgnoreCase(subtipo)) {
                nuevoPokemon = new PokemonLegendario(
                        null, numero, nombre, tipoPrimario, tipoSecundario,
                        generacion, altura, peso,
                        txtCategoria.getText(), txtSantuario.getText()
                );
            } else {
                EtapaEvolutiva etapa = cmbEtapa.getValue();
                MetodoEvolucion metodo = cmbMetodo.getValue();
                if (etapa == null || metodo == null) {
                    throw new IllegalArgumentException("Seleccione etapa evolutiva y método de evolución.");
                }
                nuevoPokemon = new PokemonEstandar(
                        null, numero, nombre, tipoPrimario, tipoSecundario,
                        generacion, altura, peso, etapa, metodo
                );
            }

            if (estado != null && estado != EstadoPokemon.AVISTADO) {
                if (estado == EstadoPokemon.CAPTURADO) {
                    nuevoPokemon.avanzarEstado(EstadoPokemon.CAPTURADO);
                } else if (estado == EstadoPokemon.REGISTRADO) {
                    nuevoPokemon.avanzarEstado(EstadoPokemon.CAPTURADO);
                    nuevoPokemon.avanzarEstado(EstadoPokemon.REGISTRADO);
                }
            }

            nuevoPokemon.setEntrenador(entrenador);

            if (pokemonEnEdicion != null) {
                nuevoPokemon.setId(pokemonEnEdicion.getId());
                pokemonRepository.actualizar(nuevoPokemon);
            } else {
                pokemonRepository.guardar(nuevoPokemon);
            }

            if (stage != null) {
                stage.close();
            }
        } catch (LimiteEquipoEntrenadorException e) {
            mostrarAlertaError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarAlertaError("Número, altura o peso inválidos. Revise los valores numéricos.");
        } catch (RuntimeException e) {
            mostrarAlertaError(e.getMessage());
        }
    }

    @FXML
    protected void onCancelar() {
        if (stage != null) {
            stage.close();
        }
    }

    private void mostrarAlertaError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de validación o persistencia");
        alert.setHeaderText(null);
        alert.setContentText(mensaje != null && !mensaje.isBlank() ? mensaje : "Ocurrió un error inesperado.");
        alert.showAndWait();
    }
}