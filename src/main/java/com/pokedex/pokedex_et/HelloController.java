package com.pokedex.pokedex_et;

import Modelo.Entrenador;
import Modelo.Pokemon;
import Repository.EntrenadorRepository;
import Repository.PokemonRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class HelloController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pokemon> tablaPokemon;
    @FXML private TableColumn<Pokemon, String> colCodigo;
    @FXML private TableColumn<Pokemon, String> colNombre;
    @FXML private TableColumn<Pokemon, String> colTipo;
    @FXML private TableColumn<Pokemon, String> colGeneracion;
    @FXML private TableColumn<Pokemon, String> colEstado;
    @FXML private TableColumn<Pokemon, String> colIip;
    @FXML private TableColumn<Pokemon, String> colEntrenador;

    private PokemonRepository pokemonRepository;
    private EntrenadorRepository entrenadorRepository;
    private FilteredList<Pokemon> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCodigoPokedex()));

        colNombre.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNombre()));

        colTipo.setCellValueFactory(cell -> {
            Pokemon p = cell.getValue();
            String tipo = "Ninguno".equalsIgnoreCase(p.getTipoSecundario())
                    ? p.getTipoPrimario()
                    : p.getTipoPrimario() + " / " + p.getTipoSecundario();
            return new SimpleStringProperty(tipo);
        });

        colGeneracion.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getGeneracion()));

        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEstado().toString()));

        colIip.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f", cell.getValue().calcularIIP())));

        colEntrenador.setCellValueFactory(cell ->
                new SimpleStringProperty(obtenerNombreEntrenador(cell.getValue())));

        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, valorAnterior, texto) -> aplicarFiltro(texto));
        }
    }

    public void setRepositorios(PokemonRepository pokemonRepository, EntrenadorRepository entrenadorRepository) {
        this.pokemonRepository = pokemonRepository;
        this.entrenadorRepository = entrenadorRepository;

        if (pokemonRepository != null) {
            this.listaFiltrada = new FilteredList<>(pokemonRepository.getPokemons(), p -> true);
            tablaPokemon.setItems(this.listaFiltrada);
            aplicarFiltro(txtBuscar != null ? txtBuscar.getText() : "");
        }
    }

    private void aplicarFiltro(String textoBusqueda) {
        if (listaFiltrada == null) {
            return;
        }
        String filtro = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase();
        listaFiltrada.setPredicate(pokemon -> {
            if (filtro.isEmpty()) {
                return true;
            }
            String codigo = pokemon.getCodigoPokedex() != null ? pokemon.getCodigoPokedex().toLowerCase() : "";
            String nombre = pokemon.getNombre() != null ? pokemon.getNombre().toLowerCase() : "";
            String tipo1 = pokemon.getTipoPrimario() != null ? pokemon.getTipoPrimario().toLowerCase() : "";
            String tipo2 = pokemon.getTipoSecundario() != null ? pokemon.getTipoSecundario().toLowerCase() : "";
            String gen = pokemon.getGeneracion() != null ? pokemon.getGeneracion().toLowerCase() : "";
            String estado = pokemon.getEstado() != null ? pokemon.getEstado().toString().toLowerCase() : "";

            return codigo.contains(filtro)
                    || nombre.contains(filtro)
                    || tipo1.contains(filtro)
                    || tipo2.contains(filtro)
                    || gen.contains(filtro)
                    || estado.contains(filtro);
        });
    }

    private String obtenerNombreEntrenador(Pokemon pokemon) {
        if (entrenadorRepository == null || pokemon == null) {
            return "Sin asignar";
        }
        for (Entrenador e : entrenadorRepository.getEntrenadores()) {
            if (e.getPokemonAsociados().contains(pokemon)) {
                return e.toString();
            }
        }
        return "Asignado en BD";
    }

    @FXML
    protected void onRefrescar() {
        if (pokemonRepository != null) {
            pokemonRepository.cargarDesdeBD();
        }
    }

    @FXML
    protected void onNuevoPokemon() {
        if (pokemonRepository == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("pokemon-form-view.fxml"));
            Parent root = loader.load();

            Stage modalStage = new Stage();
            modalStage.setTitle("Registrar Pokémon");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            if (tablaPokemon.getScene() != null) {
                modalStage.initOwner(tablaPokemon.getScene().getWindow());
            }
            modalStage.setScene(new Scene(root));

            PokemonFormController formController = loader.getController();
            formController.configurar(pokemonRepository, entrenadorRepository, modalStage);

            modalStage.showAndWait();
            tablaPokemon.refresh();
        } catch (IOException e) {
            mostrarAlertaError("No se pudo abrir la ventana del formulario: " + e.getMessage());
        }
    }

    @FXML
    protected void onEditarPokemon() {
        Pokemon seleccionado = tablaPokemon.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlertaAviso("Seleccione un Pokémon de la tabla para editar.");
            return;
        }
        if (pokemonRepository == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("pokemon-form-view.fxml"));
            Parent root = loader.load();

            Stage modalStage = new Stage();
            modalStage.setTitle("Editar Pokémon");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            if (tablaPokemon.getScene() != null) {
                modalStage.initOwner(tablaPokemon.getScene().getWindow());
            }
            modalStage.setScene(new Scene(root));

            PokemonFormController formController = loader.getController();
            formController.configurarEdicion(pokemonRepository, entrenadorRepository, modalStage, seleccionado);

            modalStage.showAndWait();
            tablaPokemon.refresh();
        } catch (IOException e) {
            mostrarAlertaError("No se pudo abrir la ventana de edición: " + e.getMessage());
        }
    }

    @FXML
    protected void onEliminarPokemon() {
        Pokemon seleccionado = tablaPokemon.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlertaAviso("Seleccione un Pokémon de la tabla para eliminar.");
            return;
        }
        if (pokemonRepository == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar a " + seleccionado.getNombre() + "?");
        confirmacion.setContentText("Código: " + seleccionado.getCodigoPokedex());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (seleccionado.getId() != null) {
                    pokemonRepository.eliminar(seleccionado.getId());
                }
                pokemonRepository.getPokemons().remove(seleccionado);
            } catch (RuntimeException e) {
                mostrarAlertaError(e.getMessage());
            }
        }
    }

    private void mostrarAlertaAviso(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAlertaError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje != null && !mensaje.isBlank() ? mensaje : "Ocurrió un error inesperado.");
        alert.showAndWait();
    }
}