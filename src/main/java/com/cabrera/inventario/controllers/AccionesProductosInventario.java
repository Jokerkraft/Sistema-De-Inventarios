package com.cabrera.inventario.controllers;

import com.cabrera.inventario.services.NavegacionService;
import com.cabrera.inventario.dao.ProductoDAO;
import com.cabrera.inventario.models.Producto;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.function.BooleanSupplier;

// Agrupa las acciones del catálogo que operan sobre la selección de productos
final class AccionesProductosInventario {

    // DAO utilizado para consultar y modificar los productos del inventario
    private final ProductoDAO productoDAO;
    // Tabla desde la que se obtiene la selección y se muestra el resultado de la búsqueda
    private final TableView<Producto> tablaProductos;
    // Acción del controlador principal para volver a consultar y mostrar el inventario
    private final Runnable recargarInventario;
    // Validación centralizada que permite continuar únicamente a usuarios administradores
    private final BooleanSupplier requiereAdministrador;
    private final NavegacionService navegacionService;

    // Recibe las dependencias necesarias para ejecutar acciones sin duplicar la lógica del menú
    AccionesProductosInventario(
            ProductoDAO productoDAO,
            TableView<Producto> tablaProductos,
            Runnable recargarInventario,
            BooleanSupplier requiereAdministrador, NavegacionService navegacionService) {
        // Conservamos el acceso a la capa de datos de productos
        this.productoDAO = productoDAO;
        // Conservamos la tabla que presenta y selecciona los productos
        this.tablaProductos = tablaProductos;
        // Conservamos la operación de recarga definida por el controlador principal
        this.recargarInventario = recargarInventario;
        // Conservamos la comprobación de permisos definida por el controlador principal
        this.requiereAdministrador = requiereAdministrador;
        // Conservamos el servicio de navegación
        this.navegacionService = new NavegacionService();
    }

    // Busca un producto por código y selecciona su fila en la tabla
    void buscarCodigo(TextField campoCodigo) {
        // Limpiamos espacios al inicio y al final para aceptar el código tal como se escanea
        String codigo = campoCodigo.getText().trim();
        // No consultamos la base de datos si el campo está vacío
        if (codigo.isEmpty()) {
            return;
        }

        // Consultamos el producto usando el código ingresado o escaneado
        Producto producto = productoDAO.obtenerPorCodigo(codigo);
        // Informamos al usuario cuando el código no corresponde a ningún producto
        if (producto == null) {
            mostrarAlerta("Producto no encontrado", "No existe un producto con el código " + codigo + ".",
                    Alert.AlertType.INFORMATION);
            return;
        }

        // Localizamos en la tabla la fila cuyo identificador coincide con el producto encontrado
        for (int indice = 0; indice < tablaProductos.getItems().size(); indice++) {
            if (tablaProductos.getItems().get(indice).getIdProducto() == producto.getIdProducto()) {
                // Seleccionamos y desplazamos la tabla hasta la fila correspondiente
                tablaProductos.getSelectionModel().select(indice);
                tablaProductos.scrollTo(indice);
                break;
            }
        }
        // Limpiamos el campo después de procesar correctamente la búsqueda
        campoCodigo.clear();
    }

    // Elimina el producto seleccionado después de validar permisos y confirmar la operación
    void eliminarSeleccionado() {
        // Impedimos que usuarios sin permisos administrativos modifiquen el catálogo
        if (!requiereAdministrador.getAsBoolean()) {
            return;
        }

        // Obtenemos el producto actualmente seleccionado en la tabla
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        // Solicitamos una selección antes de intentar eliminar un registro
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Por favor, selecciona un producto de la tabla primero.",
                    Alert.AlertType.WARNING);
            return;
        }

        // Pedimos confirmación para evitar una eliminación accidental
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Estás seguro de eliminar: " + seleccionado.getNombre() + "?");

        // Ejecutamos la eliminación únicamente cuando se confirma la acción
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // Si se elimina, actualizamos la tabla para reflejar el cambio.
            if (productoDAO.eliminar(seleccionado.getIdProducto())) {
                recargarInventario.run();
            } else {
                // Explicamos por qué puede no ser posible eliminar un producto relacionado con movimientos
                mostrarAlerta("No se pudo eliminar",
                        "El producto puede tener movimientos o detalles asociados que deben conservarse.",
                        Alert.AlertType.ERROR);
            }
        }
    }


    void editarSeleccionado() {
        // La edición está restringida a usuarios administradores
        if (!requiereAdministrador.getAsBoolean()) {
            return;
        }

        // Obtenemos el producto seleccionado
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    "Selección requerida",
                    "Por favor, selecciona un producto de la tabla primero.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        try {
            navegacionService.abrirVentanaModal(
                    "/com/cabrera/inventario/views/EditarProducto.fxml",
                    "Editar Producto",
                    tablaProductos.getScene().getWindow(),
                    EditarProductoController.class,
                    controlador -> controlador.cargarProducto(seleccionado)
            );

            // Actualizamos la tabla al cerrar el formulario
            recargarInventario.run();

        } catch (IOException excepcion) {
            System.err.println(
                    "Error al abrir ventana de edición: " + excepcion.getMessage()
            );
        }
    }


    // Muestra un mensaje modal reutilizable para las acciones del catálogo
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        // Creamos la alerta con el tipo correspondiente al resultado de la acción
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        // Usamos el contenido como mensaje principal, sin encabezado adicional
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        // Esperamos a que el usuario cierre el mensaje antes de continuar
        alerta.showAndWait();
    }
}
