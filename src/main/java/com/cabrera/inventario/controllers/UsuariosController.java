package com.cabrera.inventario.controllers;

import com.cabrera.inventario.services.UsuarioService;
import com.cabrera.inventario.models.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

// Administra las cuentas registradas en el sistema
public class UsuariosController {

    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colUsuario;
    @FXML private TableColumn<Usuario, String> colRol;
    @FXML private TableColumn<Usuario, Boolean> colActivo;

    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private ComboBox<String> cmbRol;
    @FXML private CheckBox chkActivo;

    private final UsuarioService usuarioService = new UsuarioService();

    private Usuario usuarioActual;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idUsuario"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("nombreUsuario"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        colActivo.setCellValueFactory(new PropertyValueFactory<>("activo"));

        cmbRol.setItems(FXCollections.observableArrayList("ADMIN", "OPERADOR"));
        chkActivo.setSelected(true);

        cargarTabla();

        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldItem, newItem) -> {
                    if (newItem != null) {
                        llenarFormulario(newItem);
                    }
                }
        );
    }

    // Recibe el usuario que inició sesión
    public void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    // Carga los usuarios registrados
    private void cargarTabla() {
        ObservableList<Usuario> lista = FXCollections.observableArrayList(
                usuarioService.obtenerTodos()
        );

        tablaUsuarios.setItems(lista);
    }

    // Muestra los datos del usuario seleccionado
    private void llenarFormulario(Usuario usuario) {
        txtNombre.setText(usuario.getNombreCompleto());
        txtUsuario.setText(usuario.getNombreUsuario());
        cmbRol.setValue(usuario.getRol());
        chkActivo.setSelected(usuario.isActivo());
    }

    // Limpia el formulario
    private void limpiarFormulario() {
        txtNombre.clear();
        txtUsuario.clear();
        cmbRol.setValue(null);
        chkActivo.setSelected(true);
        tablaUsuarios.getSelectionModel().clearSelection();
    }

    // Guarda los cambios del usuario seleccionado
    @FXML
    void guardarUsuario(ActionEvent event) {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta("Advertencia",
                    "Seleccione un usuario para modificar.",
                    Alert.AlertType.WARNING);
            return;
        }

        String nombre = txtNombre.getText() == null
                ? "" : txtNombre.getText().trim();

        String username = txtUsuario.getText() == null
                ? "" : txtUsuario.getText().trim();

        String rol = cmbRol.getValue();

        if (nombre.isEmpty() || username.isEmpty() || rol == null) {
            mostrarAlerta("Validación",
                    "Complete todos los campos.",
                    Alert.AlertType.WARNING);
            return;
        }

        // Se conserva el hash de la contraseña original
        Usuario usuario = new Usuario(
                seleccionado.getIdUsuario(),
                nombre,
                username,
                seleccionado.getContrasena(),
                rol,
                chkActivo.isSelected()
        );

        if (usuarioService.actualizar(usuario)) {
            mostrarAlerta("Éxito",
                    "Usuario actualizado correctamente.",
                    Alert.AlertType.INFORMATION);

            limpiarFormulario();
            cargarTabla();
        } else {
            mostrarAlerta("Error",
                    "No se pudo actualizar el usuario.",
                    Alert.AlertType.ERROR);
        }
    }

    // Limpia la selección
    @FXML
    void nuevoUsuario(ActionEvent event) {
        limpiarFormulario();
    }

    // Elimina el usuario seleccionado
    @FXML
    void eliminarUsuario(ActionEvent event) {
        Usuario seleccionado = tablaUsuarios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta("Advertencia",
                    "Seleccione un usuario antes de eliminar.",
                    Alert.AlertType.WARNING);
            return;
        }

        if (usuarioActual != null
                && seleccionado.getIdUsuario() == usuarioActual.getIdUsuario()) {
            mostrarAlerta("Advertencia",
                    "No puedes eliminar la cuenta con la que has iniciado sesión.",
                    Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Desea eliminar al usuario: "
                        + seleccionado.getNombreUsuario() + "?"
        );

        if (confirmacion.showAndWait().isPresent()
                && confirmacion.getResult().getButtonData().isDefaultButton()) {

            if (usuarioService.eliminar(seleccionado.getIdUsuario())) {
                mostrarAlerta("Éxito",
                        "Usuario eliminado correctamente.",
                        Alert.AlertType.INFORMATION);

                limpiarFormulario();
                cargarTabla();
            } else {
                mostrarAlerta("Error",
                        "No se pudo eliminar. El usuario puede tener movimientos asociados.",
                        Alert.AlertType.ERROR);
            }
        }
    }

    // Cierra la ventana actual
    @FXML
    void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                .getScene().getWindow();

        stage.close();
    }

    // Muestra mensajes al usuario
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}