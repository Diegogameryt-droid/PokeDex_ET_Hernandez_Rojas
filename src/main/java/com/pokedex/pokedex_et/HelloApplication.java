package com.pokedex.pokedex_et;

import Dao.EntrenadorDao;
import Dao.EntrenadorDaoJdbc;
import Dao.PokemonDao;
import Dao.PokemonDaoJdbc;
import Repository.EntrenadorRepository;
import Repository.PokemonRepository;
import com.pokedex.pokedex_et.Conexion.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Clase de arranque de JavaFX: conecta BD -> DAO -> Repository -> HelloController
public class HelloApplication extends Application {

    private Connection conexion;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            conexion = ConexionBD.getConnection();

            PokemonDao pokemonDao = new PokemonDaoJdbc(conexion);
            EntrenadorDao entrenadorDao = new EntrenadorDaoJdbc(conexion);

            PokemonRepository pokemonRepository = new PokemonRepository(pokemonDao);
            EntrenadorRepository entrenadorRepository = new EntrenadorRepository(entrenadorDao);

            pokemonRepository.cargarDesdeBD();
            entrenadorRepository.cargarDesdeBD();

            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 900, 520);
            scene.getStylesheets().add(getClass().getResource("estilos.css").toExternalForm());
            HelloController controller = fxmlLoader.getController();
            controller.setRepositorios(pokemonRepository, entrenadorRepository);

            stage.setTitle("PokeDex");
            stage.setScene(scene);
            stage.show();
        } catch (SQLException e) {
            throw new IOException("Error al conectar con la base de datos MySQL.", e);
        }
    }

    @Override
    public void stop() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignored) {
            }
        }
    }
}