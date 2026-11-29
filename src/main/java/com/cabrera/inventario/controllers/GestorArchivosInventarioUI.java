package com.cabrera.inventario.controllers;

import com.cabrera.inventario.dao.MovimientoInventarioDAOImpl;
import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.models.Producto;
import com.cabrera.inventario.models.Usuario;
import com.cabrera.inventario.util.ServicioArchivosInventario;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

// Gestiona los diálogos y resultados visuales de importación y exportación
final class GestorArchivosInventarioUI {

    // DAO que proporciona los productos que serán exportados
    private final ProductoDAO productoDAO;
    // Servicio encargado de leer y escribir los formatos de inventario
    private final ServicioArchivosInventario servicioArchivos;
    // Tabla usada para obtener la ventana propietaria de los diálogos de archivo
    private final TableView<Producto> tablaProductos;
    // Proveedor que entrega el usuario autenticado al registrar los movimientos importados
    private final Supplier<Usuario> obtenerUsuarioActual;
    // Comprobación centralizada del permiso administrativo requerido para importar
    private final BooleanSupplier requiereAdministrador;

    // Recibe las dependencias de interfaz, datos y permisos para gestionar archivos
    GestorArchivosInventarioUI(
            ProductoDAO productoDAO,
            ServicioArchivosInventario servicioArchivos,
            TableView<Producto> tablaProductos,
            Supplier<Usuario> obtenerUsuarioActual,
            BooleanSupplier requiereAdministrador) {
        // Guardamos el DAO que consultará los productos actuales
        this.productoDAO = productoDAO;
        // Guardamos el servicio que realiza las operaciones de lectura y escritura
        this.servicioArchivos = servicioArchivos;
        // Guardamos la tabla para asociar los diálogos a la ventana correcta
        this.tablaProductos = tablaProductos;
        // Guardamos el proveedor para consultar la sesión vigente cuando se importe
        this.obtenerUsuarioActual = obtenerUsuarioActual;
        // Guardamos la validación de permisos del controlador principal
        this.requiereAdministrador = requiereAdministrador;
    }

    // Exporta el inventario al formato elegido en el selector de archivos
    void exportar() {
        // Preparamos el selector con los formatos de exportación disponibles
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar inventario");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivo CSV", "*.csv"),
                new FileChooser.ExtensionFilter("Archivo JSON", "*.json")
        );
        // Proponemos un nombre inicial para el archivo de inventario.
        selector.setInitialFileName("inventario.csv");
        // Mostramos el selector asociado a la ventana del inventario.
        File archivo = selector.showSaveDialog(obtenerVentana());
        // Si el usuario cancela, no se realiza ninguna operación.
        if (archivo == null) {
            return;
        }

        // Obtenemos la extensión correspondiente al filtro seleccionado.
        String extension = selector.getSelectedExtensionFilter().getExtensions().get(0).substring(1);
        // Añadimos o corregimos la extensión si el nombre no termina con la elegida.
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(extension)) {
            String nombre = archivo.getName();
            int punto = nombre.lastIndexOf('.');
            if (punto >= 0) {
                nombre = nombre.substring(0, punto);
            }
            archivo = new File(archivo.getParentFile(), nombre + extension);
        }

        // Escribimos los productos actuales y mostramos el resultado al usuario
        try {
            servicioArchivos.exportar(Path.of(archivo.toURI()), productoDAO.obtenerTodos());
            mostrarAlerta("Exportación completada", "El inventario se guardó correctamente.",
                    Alert.AlertType.INFORMATION);
        } catch (IOException excepcion) {
            // Informamos el error de escritura o acceso al archivo seleccionado
            mostrarAlerta("Error de exportación", excepcion.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Importa un archivo de inventario y devuelve si se seleccionó un archivo para procesar
    boolean importar() {
        // Solo los usuarios autorizados pueden importar cambios al inventario
        if (!requiereAdministrador.getAsBoolean()) {
            return false;
        }

        // Configuramos el selector para permitir archivos CSV o JSON
        FileChooser selector = new FileChooser();
        selector.setTitle("Importar inventario");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos CSV y JSON", "*.csv", "*.json"),
                new FileChooser.ExtensionFilter("Archivo CSV", "*.csv"),
                new FileChooser.ExtensionFilter("Archivo JSON", "*.json")
        );
        // Mostramos el selector asociado a la ventana del inventario
        File archivo = selector.showOpenDialog(obtenerVentana());
        // Devolvemos false cuando se cancela; no hay cambios que deban reflejarse en la tabla
        if (archivo == null) {
            return false;
        }

        // Leemos el archivo, actualizamos el catálogo y registramos los movimientos con el usuario actual
        try {
            ServicioArchivosInventario.ResultadoImportacion resultado = servicioArchivos.importar(
                    Path.of(archivo.toURI()),
                    productoDAO,
                    new MovimientoInventarioDAOImpl(),
                    obtenerUsuarioActual.get()
            );
            // Resumimos cuántos productos se agregaron y cuántos se actualizaron
            mostrarAlerta("Importación completada",
                    "Productos nuevos: " + resultado.productosNuevos()
                            + "\nProductos actualizados: " + resultado.productosActualizados(),
                    Alert.AlertType.INFORMATION);
        } catch (IOException excepcion) {
            // Mostramos el error; el controlador principal recargará la tabla porque se intentó importar
            mostrarAlerta("Error de importación", excepcion.getMessage(), Alert.AlertType.ERROR);
        }
        // Devolvemos true si se eligió un archivo, incluso si su procesamiento terminó en error
        return true;
    }

    // Obtiene la ventana principal para asociarla a los selectores de archivo
    private Window obtenerVentana() {
        return tablaProductos.getScene().getWindow();
    }

    // Muestra un mensaje modal reutilizable para las operaciones con archivos
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        // Creamos una alerta del tipo indicado para comunicar el resultado
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        // Dejamos el encabezado vacío y mostramos el mensaje en el contenido principal
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        // Esperamos a que el usuario cierre la alerta antes de continuar
        alerta.showAndWait();
    }
}
