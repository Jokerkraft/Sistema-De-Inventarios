package com.cabrera.inventario.controllers;

import com.cabrera.inventario.dao.*;
import com.cabrera.inventario.models.*;
import com.cabrera.inventario.util.OrdenadorGenerico;
import com.cabrera.inventario.util.ServicioArchivosInventario;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.*;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

// Coordina el inventario principal, los reportes y la navegación a otras ventanas
public class MenuPrincipalController {

    // Controles gráficos
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private Label lblSesion;
    @FXML private Label lblAlertaStock;
    @FXML private TextField txtBuscarCodigo;
    @FXML private Button btnNuevoProducto;
    @FXML private Button btnProveedores;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnImportar;

    // Instanciamos el DAO de productos
    private ProductoDAO productoDAO = new ProductoDAOImpl();
    // Usuario autenticado que realiza operaciones y movimientos de inventario.
    private Usuario usuarioActual;
    // Servicio que centraliza la importación y exportación de archivos.
    private final ServicioArchivosInventario servicioArchivos = new ServicioArchivosInventario();
    private AccionesProductosInventario accionesProductos;
    private GestorArchivosInventarioUI gestorArchivos;
    // Límite configurable para considerar un producto con existencias bajas.
    private static final int UMBRAL_STOCK_BAJO = 5;

    // Método que se ejecuta automáticamente al abrir la ventana
    @FXML
    public void initialize() {
        // Enlazamos las columnas con los atributos exactos de la clase 'Producto'
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockActual"));
        accionesProductos = new AccionesProductosInventario(
                productoDAO, tablaProductos, this::cargarDatosTabla, this::requiereAdministrador);
        gestorArchivos = new GestorArchivosInventarioUI(
                productoDAO, servicioArchivos, tablaProductos, () -> usuarioActual, this::requiereAdministrador);

        //Cargamos los datos desde MySQL a la tabla
        cargarDatosTabla();

        System.out.println("Menú principal inicializado y tabla cargada.");
    }

    // Consulta, ordena y muestra el inventario junto con su alerta de existencias
    private void cargarDatosTabla() {
        // Ordenamos la lista con Comparator para mostrar el inventario por nombre
        List<Producto> listaNormal = OrdenadorGenerico.ordenar(
                productoDAO.obtenerTodos(),
                Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER)
        );

        // Con JavaFX convertirmos "ObservableList" para poder redibujar la tabla
        ObservableList<Producto> listaObservable = FXCollections.observableArrayList(listaNormal);

        // Ingresamos los datos en la vista
        tablaProductos.setItems(listaObservable);
        actualizarAlertaStock(listaNormal);
    }

    // Recibe la sesión autenticada y configura las acciones disponibles por rol
    public void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
        lblSesion.setText(usuario == null
                ? "Sesión no identificada"
                : usuario.getNombreCompleto());

        boolean esAdministrador = usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
        configurarVisibilidadAdministrativa(btnNuevoProducto, esAdministrador);
        configurarVisibilidadAdministrativa(btnProveedores, esAdministrador);
        configurarVisibilidadAdministrativa(btnEliminar, esAdministrador);
        configurarVisibilidadAdministrativa(btnEditar, esAdministrador);
        configurarVisibilidadAdministrativa(btnImportar, esAdministrador);
    }

    private void configurarVisibilidadAdministrativa(Button boton, boolean esAdministrador) {
        boton.setVisible(esAdministrador);
        boton.setManaged(esAdministrador);
    }

    // Actualiza el aviso contando productos bajo el umbral configurado
    private void actualizarAlertaStock(List<Producto> productos) {
        long productosBajos = productos.stream()
                .filter(producto -> producto.getStockActual() <= UMBRAL_STOCK_BAJO)
                .count();
        lblAlertaStock.setText(productosBajos == 0
                ? "Sin alertas de stock bajo"
                : productosBajos + " producto(s) con stock de " + UMBRAL_STOCK_BAJO + " o menos");
    }

    @FXML
    // Abre el formulario de alta y recarga el inventario al cerrar
    void abrirVentanaNuevoProducto(ActionEvent event) {
        if (!requiereAdministrador()) {
            return;
        }
        try {
            // Cargamos el diseño de la nueva ventana
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/cabrera/inventario/views/NuevoProducto.fxml"));
            Parent raiz = cargador.load();

            // Creamos un nuevo escenario para la ventana emergente
            Stage ventanaNuevoProducto = new Stage();
            ventanaNuevoProducto.setTitle("Registrar Producto");
            ventanaNuevoProducto.setScene(new Scene(raiz));

            // Hacemos que sea una ventana modal
            ventanaNuevoProducto.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventanaNuevoProducto.initModality(Modality.APPLICATION_MODAL);
            ventanaNuevoProducto.setResizable(true);

            // Mostramos la ventana
            ventanaNuevoProducto.showAndWait();

            // Cuando el usuario cierre esa ventana emergente, recargamos la tabla
            // por si se guardó un producto nuevo.
            cargarDatosTabla();

        } catch (IOException e) {
            System.err.println("Error al abrir la ventana: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    // Abre la gestión de proveedores si la sesión tiene permisos administrativos
    void abrirVentanaProveedores(ActionEvent event) {
        if (!requiereAdministrador()) {
            return;
        }
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/cabrera/inventario/views/Proveedores.fxml"));
            Parent raiz = cargador.load();

            Stage ventanaProveedores = new Stage();
            ventanaProveedores.setTitle("Proveedores");
            ventanaProveedores.setScene(new Scene(raiz));
            ventanaProveedores.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventanaProveedores.initModality(Modality.APPLICATION_MODAL);
            ventanaProveedores.setResizable(true);
            ventanaProveedores.showAndWait();

        } catch (IOException e) {
            System.err.println("Error al abrir la ventana de proveedores: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    // Abre los movimientos y recarga el stock después de cerrar la ventana
    void abrirVentanaMovimientos(ActionEvent event) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/com/cabrera/inventario/views/Movimientos.fxml"));
            Parent raiz = cargador.load();
            MovimientoController controlador = cargador.getController();
            controlador.setUsuarioActual(usuarioActual);

            Stage ventana = new Stage();
            ventana.setTitle("Movimientos de Inventario");
            ventana.setScene(new Scene(raiz));
            ventana.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setResizable(true);
            ventana.showAndWait();
            cargarDatosTabla();
        } catch (IOException excepcion) {
            mostrarAlerta("Error", "No se pudo abrir la ventana de movimientos: "
                    + excepcion.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    // Guarda el inventario en el formato seleccionado por el usuario
    void exportarInventario(ActionEvent event) {
        gestorArchivos.exportar();
    }

    @FXML
    // Importa el catálogo y registra los cambios de existencias con el usuario actual
    void importarInventario(ActionEvent event) {
        if (gestorArchivos.importar()) {
            cargarDatosTabla();
        }
    }

    // Centraliza la presentación de mensajes para las acciones del menú
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Evita ejecutar tareas administrativas con perfiles sin autorización
    private boolean requiereAdministrador() {
        if (usuarioActual != null && "ADMIN".equalsIgnoreCase(usuarioActual.getRol())) {
            return true;
        }
        mostrarAlerta("Permiso denegado", "Esta acción está disponible únicamente para el rol ADMIN.",
                Alert.AlertType.WARNING);
        return false;
    }

    @FXML
    // Busca el código introducido o escaneado y selecciona el producto encontrado
    void buscarCodigoBarras() {
        accionesProductos.buscarCodigo(txtBuscarCodigo);
    }

    @FXML
    // Regresa al login y limpia el usuario asociado a esta instancia
    void cerrarSesion(ActionEvent event) {
        try {
            // Cargamos la vista del Login nuevamente
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/cabrera/inventario/views/Login.fxml"));
            Parent raiz = cargador.load();

            // Obtenemos la ventana actual y le cambiamos la escena
            Stage ventanaActual = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            ventanaActual.setResizable(true);
            ventanaActual.setScene(new Scene(raiz, 780, 560));
            ventanaActual.setTitle("Inicio de Sesión");
            ventanaActual.centerOnScreen();
            // Confirmamos la operación después de regresar a la pantalla de inicio de sesión.
            mostrarAlerta("Sesión cerrada", "Has cerrado sesión exitosamente.", Alert.AlertType.INFORMATION);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    // Finaliza la aplicación JavaFX
    void salirDelSistema(ActionEvent event) {
        // Cerramos la aplicación de JavaFX por completo
        javafx.application.Platform.exit();
    }

    @FXML
    // Pide confirmación antes de borrar el producto seleccionado
    void eliminarProducto(ActionEvent event) {
        accionesProductos.eliminarSeleccionado();
    }

    @FXML
    // Abre el formulario de edición del producto seleccionado
    void editarProducto(ActionEvent event) {
        accionesProductos.editarSeleccionado();
    }
    @FXML
    void abrirVentanaDashboard(ActionEvent event) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/cabrera/inventario/views/Dashboard.fxml"));
            Parent raiz = cargador.load();

            Stage ventana = new Stage();
            ventana.setTitle("Dashboard de Inventario");
            ventana.setScene(new Scene(raiz));
            ventana.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setResizable(true);
            ventana.showAndWait();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir el Dashboard: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
}