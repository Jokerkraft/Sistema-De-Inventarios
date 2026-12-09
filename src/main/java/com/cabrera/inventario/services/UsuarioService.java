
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

    // Actualiza los datos generales de un usuario.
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

        return usuarioDAO.actualizar(usuario);
    }

    // Elimina un usuario por su identificador.
    public boolean eliminar(int id) {
        if (id <= 0) {
            return false;
        }

        return usuarioDAO.eliminar(id);
    }
}
