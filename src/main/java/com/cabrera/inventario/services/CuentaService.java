
package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.UsuarioDAO;
import com.cabrera.inventario.dao.UsuarioDAOImp;
import com.cabrera.inventario.models.Usuario;

// Gestiona el registro de cuentas y la recuperación de contraseñas.
public class CuentaService {

    private final UsuarioDAO usuarioDAO;
    private final AutenticacionService autenticacionService;

    public CuentaService() {
        this.usuarioDAO = new UsuarioDAOImp();
        this.autenticacionService = new AutenticacionService();
    }

    public CuentaService(
            UsuarioDAO usuarioDAO,
            AutenticacionService autenticacionService) {
        this.usuarioDAO = usuarioDAO;
        this.autenticacionService = autenticacionService;
    }

    // Valida los datos y registra una cuenta nueva.
    public boolean registrarCuenta(
            String nombre,
            String username,
            String contrasena,
            String confirmar) {

        if (nombre == null || username == null
                || contrasena == null || confirmar == null
                || nombre.isBlank() || username.isBlank()
                || contrasena.isBlank()) {
            return false;
        }

        if (contrasena.length() < 6
                || !contrasena.equals(confirmar)) {
            return false;
        }

        String nombreUsuario = username.trim();

        if (usuarioDAO.obtenerPorUsername(nombreUsuario) != null) {
            return false;
        }

        String hash = autenticacionService.hashContrasena(contrasena);

        Usuario nuevo = new Usuario(
                0, nombre.trim(), nombreUsuario, hash, "OPERADOR", true
        );

        return usuarioDAO.crear(nuevo);
    }

    // Verifica la identidad y actualiza la contrasena.
    public boolean restablecerContrasena(
            String username,
            String nombre,
            String nuevaContrasena,
            String confirmar) {

        if (username == null || nombre == null
                || nuevaContrasena == null || confirmar == null
                || username.isBlank() || nombre.isBlank()
                || nuevaContrasena.isBlank()) {
            return false;
        }

        if (nuevaContrasena.length() < 6
                || !nuevaContrasena.equals(confirmar)) {
            return false;
        }

        Usuario usuario = usuarioDAO.obtenerPorUsername(username.trim());

        if (usuario == null
                || !usuario.isActivo()
                || !usuario.getNombreCompleto().equalsIgnoreCase(nombre.trim())) {
            return false;
        }

        String nuevoHash = autenticacionService.hashContrasena(nuevaContrasena);

        return usuarioDAO.actualizarContrasena(
                usuario.getIdUsuario(), nuevoHash
        );
    }
}
