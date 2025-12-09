module com.sesothogame.mygame {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires com.google.gson;
    requires org.xerial.sqlitejdbc;
    requires java.sql;

    opens com.sesothogame to javafx.fxml, javafx.graphics;
    opens com.sesothogame.views to javafx.fxml;
    opens com.sesothogame.controllers to javafx.fxml;

    exports com.sesothogame;
    exports com.sesothogame.controllers;
}