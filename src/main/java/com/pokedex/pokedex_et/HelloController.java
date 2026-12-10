package com.pokedex.pokedex_et;

import Modelo.Pokemon;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import Repository.PokemonRepository;

import java.util.stream.Collectors;

public class HelloController {

    @FXML
    private Label welcomeText;

    private PokemonRepository pokemonRepository;

    // Método que llama HelloApplication para inyectar el repositorio conectado a MySQL
    public void setPokemonRepository(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
        if (pokemonRepository != null) {
            welcomeText.setText("Pokémon cargados: " + pokemonRepository.getPokemons().size());
        }
    }

    @FXML
    protected void onHelloButtonClick() {
        if (pokemonRepository == null) {
            welcomeText.setText("Repositorio no conectado.");
            return;
        }
        String resumen = pokemonRepository.getPokemons().stream()
                .map(p -> p.getCodigoPokedex() + " - " + p.getNombre())
                .collect(Collectors.joining(", "));
        welcomeText.setText(resumen.isEmpty() ? "Sin Pokémon en BD." : resumen);
    }
}