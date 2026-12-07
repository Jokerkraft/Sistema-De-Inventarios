
package com.cabrera.inventario.dao;

import com.cabrera.inventario.models.Usuario;

// Extiende el CRUD generico con consultas especificas de usuarios.
public interface UsuarioDAO extends DaoGenerico<Usuario> {

    Usuario obtenerPorUsername(String username);

    boolean actualizarContrasena(int idUsuario, String nuevaContrasena);

}
