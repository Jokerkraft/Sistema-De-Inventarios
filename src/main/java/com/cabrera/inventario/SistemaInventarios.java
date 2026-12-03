package com.cabrera.inventario;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Configura y muestra la primera ventana de la aplicación de inventario
public class SistemaInventarios extends Application {

    // Carga el inicio de sesión desde FXML y crea la escena principal
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                SistemaInventarios.class.getResource(
                        "/com/cabrera/inventario/views/Login.fxml"
                )
        );

        // Usa un tamaño inicial amplio para que se vean los campos y enlaces del login
        Scene scene = new Scene(fxmlLoader.load(), 780, 560);

        stage.setTitle("Sistema de Inventarios");
        stage.setScene(scene);
        // Permite minimizar, maximizar y redimensionar sin reducir el login debajo de su mínimo
        stage.setMinWidth(680);
        stage.setMinHeight(520);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.show();
        Platform.runLater(() -> stage.setMaximized(true));
    }
}