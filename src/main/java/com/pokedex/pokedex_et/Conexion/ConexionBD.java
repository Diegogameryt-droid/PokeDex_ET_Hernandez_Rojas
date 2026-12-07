package com.pokedex.pokedex_et.Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/pokedex";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionBD(){

    }
}
