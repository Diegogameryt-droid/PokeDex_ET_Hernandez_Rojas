module com.pokedex.pokedex_et {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;

    opens Modelo to javafx.base, javafx.fxml;
    opens com.pokedex.pokedex_et to javafx.fxml;
    opens Repository to javafx.fxml;
    exports com.pokedex.pokedex_et;
    exports Repository;
    exports Modelo;
    exports Dao;
}