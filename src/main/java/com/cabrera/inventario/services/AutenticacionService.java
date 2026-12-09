package com.cabrera.inventario.services;

import com.cabrera.inventario.dao.UsuarioDAO;
import com.cabrera.inventario.dao.UsuarioDAOImp;
import com.cabrera.inventario.models.Usuario;
import com.cabrera.inventario.security.BCryptPasswordHasher;
import com.cabrera.inventario.security.PasswordHasher;
import com.cabrera.inventario.security.SHA1PasswordHasher;

// Se encarga de autenticar usuarios y administrar el hash de sus contrasenas.
public class AutenticacionService {

    private final UsuarioDAO usuarioDAO;
    private final PasswordHasher hasherActual;
    private final PasswordHasher hasherAntiguo;

    public AutenticacionService() {
        this.usuarioDAO = new UsuarioDAOImp();
        this.hasherActual = new BCryptPasswordHasher();
        this.hasherAntiguo = new SHA1PasswordHasher();
    }

    // Permite autenticar cuentas que utilizan SHA-1 o BCrypt.
    public Usuario autenticar(String username, String contrasena) {

        Usuario usuario = usuarioDAO.obtenerPorUsername(username);

        if (usuario == null || !usuario.isActivo()) {
            return null;
        }

        String hashGuardado = usuario.getContrasena();

        if (hashGuardado == null) {
            return null;
        }

        // Los hashes SHA-1 tienen 40 caracteres hexadecimales.
        if (hashGuardado.matches("^[a-fA-F0-9]{40}$")) {

            if (!hasherAntiguo.verificar(contrasena, hashGuardado)) {
                return null;
            }

            // Si la contrasena es correcta, actualiza el hash a BCrypt.
            String nuevoHash = hasherActual.hash(contrasena);
            usuarioDAO.actualizarContrasena(usuario.getIdUsuario(), nuevoHash);

            usuario.setContrasena(nuevoHash);

            return usuario;
        }

        // Para las cuentas nuevas, verifica directamente con BCrypt.
        if (hasherActual.verificar(contrasena, hashGuardado)) {
            return usuario;
        }

        return null;
    }

    // Genera hashes BCrypt para registros y cambios de contrasena.
    public String hashContrasena(String contrasena) {
        return hasherActual.hash(contrasena);
    }
}
