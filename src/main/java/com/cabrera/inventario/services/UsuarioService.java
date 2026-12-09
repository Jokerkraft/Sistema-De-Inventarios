
package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.UsuarioDAO;
import com.cabrera.inventario.dao.UsuarioDAOImp;
import com.cabrera.inventario.models.Usuario;

import java.util.List;

// Gestiona las operaciones de administracion de usuarios.
public class UsuarioService {

    private final UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAOImp();
    }

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    // Obtiene todos los usuarios registrados.
    public List<Usuario> obtenerTodos() {
        return usuarioDAO.obtenerTodos();
    }

    // Busca un usuario por su identificador.
    public Usuario obtenerPorId(int id) {
        if (id <= 0) {
            return null;
        }

        return usuarioDAO.obtenerPorId(id);
    }

    public boolean actualizar(Usuario usuario) {
        if (usuario == null
                || usuario.getIdUsuario() <= 0
                || usuario.getNombreCompleto() == null
                || usuario.getNombreCompleto().isBlank()
                || usuario.getNombreUsuario() == null
                || usuario.getNombreUsuario().isBlank()
                || usuario.getRol() == null
                || usuario.getRol().isBlank()) {
            return false;
        }

        Usuario usuarioActual = usuarioDAO.obtenerPorId(usuario.getIdUsuario());

        if (usuarioActual == null) {
            return false;
        }

        String nombreUsuario = usuario.getNombreUsuario().trim();

        Usuario usuarioConMismoNombre = usuarioDAO.obtenerPorUsername(nombreUsuario);

        if (usuarioConMismoNombre != null
                && usuarioConMismoNombre.getIdUsuario() != usuario.getIdUsuario()) {
            return false;
        }

        usuario.setNombreCompleto(usuario.getNombreCompleto().trim());
        usuario.setNombreUsuario(nombreUsuario);

        if ("ADMIN".equals(usuarioActual.getRol()) && usuarioActual.isActivo()) {
            boolean dejaDeSerAdministrador = !"ADMIN".equals(usuario.getRol())
                    || !usuario.isActivo();

            if (dejaDeSerAdministrador && obtenerAdministradoresActivos() <= 1) {
                return false;
            }
        }

        return usuarioDAO.actualizar(usuario);
    }

    private int obtenerAdministradoresActivos() {
        int total = 0;

        for (Usuario usuario : usuarioDAO.obtenerTodos()) {
            if ("ADMIN".equals(usuario.getRol()) && usuario.isActivo()) {
                total++;
            }
        }

        return total;
    }

    // Elimina un usuario por su identificador.
    public boolean eliminar(int id) {
        if (id <= 0) {
            return false;
        }

        Usuario usuario = usuarioDAO.obtenerPorId(id);

        if (usuario == null) {
            return false;
        }

        if ("ADMIN".equals(usuario.getRol()) && usuario.isActivo()
                && obtenerAdministradoresActivos() <= 1) {
            return false;
        }

        return usuarioDAO.eliminar(id);
    }
}
