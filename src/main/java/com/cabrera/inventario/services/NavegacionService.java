
package com.cabrera.inventario.services;

import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

// Centraliza la apertura de ventanas de la aplicación.
public class NavegacionService {

    // Abre una ventana modal a partir de un archivo FXML.
    public void abrirVentanaModal(
            String rutaFXML,
            String titulo,
            Window ventanaPropietaria) throws IOException {

        FXMLLoader cargador = new FXMLLoader(
                getClass().getResource(rutaFXML)
        );

        Parent raiz = cargador.load();

        Stage ventana = new Stage();
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        ventana.initOwner(ventanaPropietaria);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setResizable(true);

        ventana.showAndWait();
    }

    // Abre una ventana modal y permite configurar su controlador antes de mostrarla.
    public <T> void abrirVentanaModal(
            String rutaFXML,
            String titulo,
            Window ventanaPropietaria,
            Class<T> tipoControlador,
            Consumer<T> configuracion) throws IOException {

        FXMLLoader cargador = new FXMLLoader(
                getClass().getResource(rutaFXML)
        );

        Parent raiz = cargador.load();

        T controlador = tipoControlador.cast(cargador.getController());

        configuracion.accept(controlador);

        Stage ventana = new Stage();
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        ventana.initOwner(ventanaPropietaria);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setResizable(true);

        ventana.showAndWait();
    }
}
